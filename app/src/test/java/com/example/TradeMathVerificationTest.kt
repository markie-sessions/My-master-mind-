package com.example

import com.example.data.JobsiteWeatherService
import com.example.data.JobsiteWeatherSnapshot
import com.example.model.BuildHousePhase
import com.example.model.BuildHousePlanState
import com.example.model.CrewTimeLog
import com.example.model.Localization
import com.example.model.MaterialEstimator
import com.example.model.PriceBook
import com.example.model.ProgressInvoice
import com.example.model.SavedProject
import com.example.model.StockOptimizer
import com.example.model.TapeMeasureParser
import com.example.model.ToolCutBuilder
import com.example.model.ToolId
import com.example.model.TradeCategory
import com.example.model.TranslatedClassroomLabs
import com.example.model.TranslatedOshaAndDrillsBank
import com.example.model.TranslatedQuizBank
import com.example.model.UserRole
import com.example.model.WorkspaceTab
import com.example.ui.calculators.calculateBuildHousePlan
import com.example.ui.components.TapeSpeechEngine
import com.example.util.CrewCutSpeech
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TradeMathVerificationTest {

    @Test
    fun tapeMeasureParser_handlesFeetInchesFractionsAndInvalidInput() {
        assertEquals(12.5416667, TapeMeasureParser.parseMeasure("12' 6 1/2\"", isFeetField = true)!!, 0.0001)
        assertEquals(7.25, TapeMeasureParser.parseMeasure("7-1/4", isFeetField = false)!!, 0.0001)
        assertEquals(0.75, TapeMeasureParser.parseMeasure("3/4", isFeetField = false)!!, 0.0001)
        assertNull(TapeMeasureParser.parseMeasure("12' 6", isFeetField = false))
        assertEquals(0.0, TapeMeasureParser.parseOrZero("not-a-number", isFeetField = true), 0.0)
    }

    @Test
    fun materialEstimator_supportsAllPriceBookUnitsWithoutDoubleCounting() {
        val pb = PriceBook(
            board = 12.0,
            box = 45.0,
            bundle = 38.0,
            linFt = 3.0,
            door = 350.0,
            window = 400.0,
            pallet = 250.0,
            sqFtFinish = 5.0,
            cabinetLf = 300.0,
            circuit = 150.0
        )

        assertEquals("300", MaterialEstimator.estimateCost("Trim", "100 lin ft baseboard", pb))
        assertEquals("700", MaterialEstimator.estimateCost("Doors", "2 doors prehung", pb))
        assertEquals("3200", MaterialEstimator.estimateCost("Windows", "8 windows Double-Hung", pb))
        assertEquals("750", MaterialEstimator.estimateCost("Sod", "3 pallets fescue sod", pb))
        assertEquals("1500", MaterialEstimator.estimateCost("Flooring", "300 sq ft LVP", pb))
        assertEquals("6000", MaterialEstimator.estimateCost("Kitchen Cabinets", "20 lin ft cabinets", pb))
        assertEquals("1200", MaterialEstimator.estimateCost("Electrical", "8 circuits 20A", pb))

        // Anti-double-counting: boards + lin ft should only price boards
        assertEquals("120", MaterialEstimator.estimateCost("Deck", "10 boards (120 lin ft)", pb))
        // Anti-double-counting: boxes + sq ft should only price boxes
        assertEquals("450", MaterialEstimator.estimateCost("Tile", "10 boxes · 150 sq ft", pb))
        // Anti-double-counting: bundles + pallets should only price bundles
        assertEquals("380", MaterialEstimator.estimateCost("Roofing", "10 bundles · 1 pallet", pb))
    }

    @Test
    fun buildHouseEngine_buildsAllSevenPhasesWithoutTreeWorkAndUsesPriceBook() {
        val state = BuildHousePlanState(
            styleIdx = 2,
            lengthFt = "40",
            widthFt = "32",
            stories = 2,
            ceilFt = "9",
            pitch = "8",
            winCount = "16",
            doorCount = "14",
            hasGarage = true,
            hasPorch = true,
            hasPatio = true,
            hasIsland = true
        )
        val basePb = PriceBook()
        val calc = calculateBuildHousePlan(state, basePb)

        assertTrue(calc.valid)
        assertEquals(2560.0, calc.livingSqFt, 0.01)
        assertEquals(BuildHousePhase.entries, calc.phases.map { it.phase })

        // Verify strictly NO positive tree work appears anywhere in the 7 phases (explicit "no tree clearing work" / "no tree work" disclaimers excluded)
        val bannedTreeTerms = listOf("tree removal", "fell tree", "stump grinding", "stump removal", "cut down tree")
        calc.phases.forEach { phase ->
            val blob = buildString {
                append(phase.phase.fullTitle).append('\n')
                append(phase.drawingTitle).append('\n')
                phase.materialRows.forEach { append(it.first).append(' ').append(it.second).append('\n') }
                phase.basketLines.forEach { append(it.first).append(' ').append(it.second).append('\n') }
                append(phase.inspectionNote)
            }.lowercase()
                .replace("no tree clearing work", "")
                .replace("no tree work", "")
            assertFalse("Unexpected tree clearing task in ${phase.phase}", "tree clearing" in blob)
            bannedTreeTerms.forEach { term ->
                assertFalse("Unexpected tree term '$term' in ${phase.phase}", term in blob)
            }
        }

        // Verify PriceBook updates ripple into Phase 4 & Phase 6 costs
        val higherPb = basePb.copy(door = basePb.door + 100.0, window = basePb.window + 100.0, cabinetLf = basePb.cabinetLf + 100.0)
        val calcHigher = calculateBuildHousePlan(state, higherPb)
        assertTrue(calcHigher.phases[3].estimatedMaterialCost > calc.phases[3].estimatedMaterialCost)
        assertTrue(calcHigher.phases[5].estimatedMaterialCost > calc.phases[5].estimatedMaterialCost)
    }

    @Test
    fun crewTimeLogAndSavedProjectModels_computeLaborAndPreserveDefaults() {
        val log = CrewTimeLog(id = 1L, crewName = "Framing", workers = 3, hours = 8.0, loadedRate = 40.0)
        assertEquals(960.0, log.totalLaborCost, 0.001)

        val invoice = ProgressInvoice(id = 2L, title = "Rough-In Draw", amount = 5000.0)
        val project = SavedProject(id = 10L, name = "Oak Ridge Residence", invoices = listOf(invoice), crewLogs = listOf(log))
        assertEquals("", project.clientName)
        assertNull(project.housePlan)
        assertEquals(1, project.invoices.size)
        assertEquals(960.0, project.crewLogs.sumOf { it.totalLaborCost }, 0.001)
    }

    @Test
    fun localization_coversAllElevenLanguagesForCoreChrome() {
        assertEquals(11, Localization.SUPPORTED_LANGUAGES.size)
        val requiredUiKeys = listOf(
            "HEADER_BADGE", "SEARCH_HINT", "ALL_TRADES_TITLE",
            "SHOW_ALL_TRADES", "SHOW_ROLE_FOCUS",
            "HUB_BASKET", "HUB_QR", "HUB_BID", "HUB_CHECKS", "HUB_CLOUD",
            "ACADEMY_BANNER", "PLANS_BANNER"
        )
        Localization.SUPPORTED_LANGUAGES.forEach { lang ->
            val code = lang.code
            assertTrue("Missing tagline for $code", Localization.tagline(code).isNotBlank())
            WorkspaceTab.entries.forEach { tab ->
                assertTrue("Missing navTab for $code/$tab", Localization.navTab(tab, code).isNotBlank())
            }
            UserRole.entries.forEach { role ->
                assertTrue("Missing roleShort for $code/$role", Localization.roleShort(role, code).isNotBlank())
            }
            TradeCategory.entries.forEach { trade ->
                assertTrue("Missing tradeLabel for $code/$trade", Localization.tradeLabel(trade, code).isNotBlank())
            }
            BuildHousePhase.entries.forEach { phase ->
                assertTrue("Missing housePhaseShort for $code/$phase", Localization.housePhaseShort(phase, code).isNotBlank())
            }
            requiredUiKeys.forEach { key ->
                assertTrue("Missing UI string '$key' for $code", Localization.ui(key, code) != key)
            }
            assertTrue("Missing BUILD_A_HOUSE title for $code", Localization.toolTitle(ToolId.BUILD_A_HOUSE, code).isNotBlank())

            // Verify 11-language OSHA, Code Violation Drills, and Apprentice Quiz banks
            val osha = TranslatedOshaAndDrillsBank.oshaTopics(code)
            assertEquals("OSHA topics count mismatch for $code", 5, osha.size)
            osha.forEach { assertTrue(it.bullets.size == 3 && it.title.isNotBlank()) }

            val drills = TranslatedOshaAndDrillsBank.codeDrills(code)
            assertEquals("Code drills count mismatch for $code", 4, drills.size)
            drills.forEach { assertTrue(it.explanation.isNotBlank() && it.prompt.isNotBlank()) }

            val quizzes = TranslatedQuizBank.questionsFor(code)
            assertEquals("Quiz bank count mismatch for $code", 8, quizzes.size)
            quizzes.forEach { q ->
                assertEquals(4, q.choices.size)
                assertTrue(q.correctIndex in 0..3)
                assertTrue(q.formulaBreakdown.isNotBlank())
            }

            val labs = TranslatedClassroomLabs.labsFor(code)
            assertEquals("Classroom labs count mismatch for $code", 6, labs.size)
            labs.forEach { lab ->
                assertTrue(lab.unitTitle.isNotBlank() && lab.scenarioPrompt.isNotBlank())
                assertEquals(4, lab.problems.size)
            }
            val lab6Text = labs[5].scenarioPrompt + " " + labs[5].problems.joinToString(" ") { "${it.first} ${it.second}" }
            assertTrue("Lab 6 missing 15'-5\" for $code", lab6Text.contains("15'-5\""))
            assertFalse("Lab 6 still has stale 15'-2\" for $code", lab6Text.contains("15'-2\""))
        }
    }

    @Test
    fun crewCutSpeech_parsesVoiceDictatedCuts() {
        val studs = CrewCutSpeech.parseVoiceCutPhrase("Studs 92 5/8 inches qty 14")
        assertEquals(14, studs.qty)
        assertEquals("92 5/8\"", studs.length)
        assertEquals("Studs", studs.label)
        assertEquals("Square 90°", studs.angle)

        val trim = CrewCutSpeech.parseVoiceCutPhrase("12 pieces 8 feet 4 inches crown trim 45 miter")
        assertEquals(12, trim.qty)
        assertEquals("8' 4\"", trim.length)
        assertEquals("45° Miter", trim.angle)
        assertTrue(trim.label.contains("Crown trim", ignoreCase = true))

        val spanishMetric = CrewCutSpeech.parseVoiceCutPhrase("12 piezas 120 cm inglete 45")
        assertEquals(12, spanishMetric.qty)
        assertEquals("120 cm", spanishMetric.length)
        assertEquals("45° Miter", spanishMetric.angle)

        val spokenStud = CrewCutSpeech.formatCutForSpeech(
            com.example.model.CutItem(1L, "Stud", "92 5/8\"", 1, "90°", ""),
            langCode = "en"
        )
        assertFalse("TTS corrupted 'inches' to 'inchesches'", spokenStud.contains("inchesches", ignoreCase = true))
        assertTrue(spokenStud.contains("92 and five eighths inches"))

        val spokenSixteenth = CrewCutSpeech.formatCutForSpeech(
            com.example.model.CutItem(2L, "Shim", "11/16\"", 1, "90°", ""),
            langCode = "en"
        )
        assertTrue("11/16\" should speak as eleven sixteenths: $spokenSixteenth", spokenSixteenth.contains("eleven sixteenths inches"))
    }

    @Test
    fun jobsiteWeatherService_evaluatesGoCautionHoldAccurately() {
        val ideal = JobsiteWeatherSnapshot(
            query = "Austin, TX",
            locationLabel = "Austin, TX",
            tempF = 70,
            minTempF = 55,
            maxTempF = 78,
            windMph = 7,
            windGustMph = 12,
            precipProbPct = 10,
            humidityPct = 45,
            weatherCode = 0,
            updatedAtMillis = 1L
        )
        val idealVerdicts = JobsiteWeatherService.evaluateTradeGoNoGo(ideal, "en", useMetric = false)
        assertTrue(idealVerdicts.all { it.statusCode == "GO" })

        val freezeWindy = ideal.copy(tempF = 31, minTempF = 26, windGustMph = 35, precipProbPct = 70, humidityPct = 90)
        val holdVerdicts = JobsiteWeatherService.evaluateTradeGoNoGo(freezeWindy, "es", useMetric = true)
        assertTrue(holdVerdicts.all { it.statusCode == "HOLD" })

        val coldDry = ideal.copy(tempF = 30, minTempF = 28, humidityPct = 40, precipProbPct = 5)
        val paintColdHold = JobsiteWeatherService.evaluateTradeGoNoGo(coldDry, "en", useMetric = false)
            .first { it.tradeKey == "paint" }
        assertEquals("HOLD", paintColdHold.statusCode)
        assertTrue("Cold dry paint HOLD should show temp: ${paintColdHold.reason}", paintColdHold.reason.contains("30°F"))

        assertEquals("70°F", JobsiteWeatherService.formatTemp(70, useMetric = false))
        assertEquals("21°C", JobsiteWeatherService.formatTemp(70, useMetric = true))
        assertEquals("10 mph", JobsiteWeatherService.formatWind(10, useMetric = false))
        assertEquals("16 km/h", JobsiteWeatherService.formatWind(10, useMetric = true))
    }

    @Test
    fun tapeSpeechEngine_preservesMixedFractionsAfterTens() {
        assertEquals(20.375, TapeSpeechEngine.evaluate("twenty 3 eighths").valueInches!!, 0.0001)
        assertEquals(20.375, TapeSpeechEngine.evaluate("20 3/8").valueInches!!, 0.0001)
        assertEquals(24.0, TapeSpeechEngine.evaluate("twenty four inches").valueInches!!, 0.0001)
        assertEquals(20.5, TapeSpeechEngine.evaluate("twenty one half").valueInches!!, 0.0001)
    }

    @Test
    fun buildHouseEngine_scalesTwoStoryPartitionsWithoutDoubleCounting() {
        val pb = PriceBook()
        val base = BuildHousePlanState(
            styleIdx = 2,
            lengthFt = "40",
            widthFt = "32",
            stories = 1,
            ceilFt = "9",
            pitch = "8",
            winCount = "16",
            doorCount = "14",
            hasGarage = false,
            hasPorch = false,
            hasPatio = false,
            hasIsland = false
        )
        val oneStory = calculateBuildHousePlan(base, pb)
        val twoStory = calculateBuildHousePlan(base.copy(stories = 2), pb)

        val intStuds1 = Regex("\\+(\\d+) int|(\\d+) int").find(
            oneStory.phases[2].materialRows.first { it.first.contains("Partition Studs") }.second
        )!!.groupValues.drop(1).first { it.isNotEmpty() }.toInt()
        val intStuds2 = Regex("\\+(\\d+) int|(\\d+) int").find(
            twoStory.phases[2].materialRows.first { it.first.contains("Partition Studs") }.second
        )!!.groupValues.drop(1).first { it.isNotEmpty() }.toInt()
        assertEquals(intStuds1 * 2.0, intStuds2.toDouble(), 2.0)

        val dry1 = Regex("(\\d+) 4×8 sheets").find(
            oneStory.phases[5].materialRows.first { it.first.contains("Drywall") }.second
        )!!.groupValues[1].toInt()
        val dry2 = Regex("(\\d+) 4×8 sheets").find(
            twoStory.phases[5].materialRows.first { it.first.contains("Drywall") }.second
        )!!.groupValues[1].toInt()
        assertEquals(dry1 * 2.0, dry2.toDouble(), 3.0)
        assertEquals(64, ToolId.entries.size)
    }

    @Test
    fun stockOptimizer_parsesInchAndFeetCutLengths() {
        assertEquals(30.0, StockOptimizer.parseCutLengthInches("30 inches")!!, 0.0001)
        assertEquals(30.0, StockOptimizer.parseCutLengthInches("30 in")!!, 0.0001)
        assertEquals(92.625, StockOptimizer.parseCutLengthInches("92 5/8\"")!!, 0.0001)
        assertEquals(150.0, StockOptimizer.parseCutLengthInches("12' 6\"")!!, 0.0001)
    }

    @Test
    fun toolCutBuilder_parsesRafterAndDeckOutputsAccurately() {
        val rafterOut = "Rafter line length 14.53 ft (174.4 in) — buy 16 ft stock\n" +
            "• Rafters: 62 (31 pairs at 16 in o.c.) · Ridge board: 40 lin ft\n" +
            "• Ceiling joists: 31 at 28 ft · Collar ties: 31"
        val rafterSheet = ToolCutBuilder.fromToolResult("Rafter Framing", rafterOut)
        assertEquals("14.53 ft", rafterSheet.cuts.first { it.label == "Common Rafters" }.length)
        assertEquals(62, rafterSheet.cuts.first { it.label == "Common Rafters" }.qty)
        assertEquals("40 ft", rafterSheet.cuts.first { it.label == "Ridge Board" }.length)
        assertEquals(31, rafterSheet.cuts.first { it.label == "Ceiling Joists" }.qty)

        val deckOut = "Decking: 27 boards at 16 ft (26 rows + waste)\n" +
            "• Joists: 13 2×8 at 16 in o.c., 12 ft long · Ledger: 16 lin ft\n" +
            "• Posts: 8 4×4 or 6×6"
        val deckSheet = ToolCutBuilder.fromToolResult("Deck Builder", deckOut)
        assertEquals(27, deckSheet.cuts.first { it.label == "Decking Boards" }.qty)
        assertEquals(13, deckSheet.cuts.first { it.label == "Deck Joists" }.qty)
        assertEquals("12 ft", deckSheet.cuts.first { it.label == "Deck Joists" }.length)
        assertEquals(8, deckSheet.cuts.first { it.label == "Support Posts (4×4/6×6)" }.qty)
    }
}
