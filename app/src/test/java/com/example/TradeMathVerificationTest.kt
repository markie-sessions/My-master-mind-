package com.example

import com.example.data.JobsiteWeatherService
import com.example.data.JobsiteWeatherSnapshot
import com.example.model.AcademyConstants
import com.example.model.AcademyProgress
import com.example.model.AppCopy
import com.example.model.BasketItem
import com.example.model.BuildHousePhase
import com.example.model.BuildHousePlanState
import com.example.model.ChangeOrderRecord
import com.example.model.CrewTimeLog
import com.example.model.FieldUiCopy
import com.example.model.InviteQrMode
import com.example.model.JobPhotoEntry
import com.example.model.JobsiteChecklists
import com.example.model.Localization
import com.example.model.MaterialEstimator
import com.example.model.Phase1UiCopy
import com.example.model.PriceBook
import com.example.model.ProgressInvoice
import com.example.model.PunchSignOffRecord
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
import com.example.ui.calculators.buildLocalizedStudentLabQrSheet
import com.example.ui.calculators.calculateBuildHousePlan
import com.example.ui.calculators.validateCustomQrPayload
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

    @Test
    fun academyProgress_preventsQuestionFarmingAndGatesCertificateHonesty() {
        // Farming question 0 ten times must not advance rank or certificate eligibility
        var farmed = AcademyProgress(studentName = "Sam Rivera", solvedChallenges = listOf(0, 1, 2, 3))
        repeat(10) { farmed = farmed.recordQuizAttempt(canonicalQuestionIndex = 0, isCorrect = true) }
        assertEquals(1, farmed.uniqueCorrectCount)
        assertEquals(1, farmed.firstAttemptCount)
        assertEquals(0, farmed.rankTier)
        assertFalse(farmed.isCertificateEligible)

        // Getting all 8 unique questions right eventually, but failing 3 on first attempt (62% < 80%) fails eligibility
        var lowAcc = AcademyProgress(studentName = "Sam Rivera", solvedChallenges = listOf(0, 1, 2, 3))
        for (i in 0..7) {
            if (i < 3) lowAcc = lowAcc.recordQuizAttempt(i, false)
            lowAcc = lowAcc.recordQuizAttempt(i, true)
        }
        assertEquals(8, lowAcc.uniqueCorrectCount)
        assertEquals(62, lowAcc.firstAttemptAccuracyPct)
        assertEquals(0, lowAcc.rankTier)
        assertFalse(lowAcc.isCertificateEligible)

        // Passing 7/8 on first attempt (87% >= 80%), solving all 8 unique + 4/4 X-Y, but blank/placeholder name blocks cert
        var validNoName = AcademyProgress(studentName = "Student", solvedChallenges = listOf(0, 1, 2, 3))
        validNoName = validNoName.recordQuizAttempt(0, false)
        for (i in 0..7) validNoName = validNoName.recordQuizAttempt(i, true)
        assertEquals(8, validNoName.uniqueCorrectCount)
        assertEquals(87, validNoName.firstAttemptAccuracyPct)
        assertEquals(2, validNoName.rankTier)
        assertFalse(validNoName.isCertificateEligible)

        // Real student name unlocks certificate eligibility
        val eligible = validNoName.copy(studentName = "Sam Rivera")
        assertTrue(eligible.isCertificateEligible)
    }

    @Test
    fun academyProgress_clearsLegacySeedRosterOnMigrationAndKeepsRealRows() {
        val legacy = AcademyProgress(rosterRows = AcademyConstants.LEGACY_SEED_ROSTER)
        assertTrue(legacy.sanitizedForMigration().rosterRows.isEmpty())

        val realRows = listOf("Alex P.|8/8 (100%)|4/4")
        val real = AcademyProgress(rosterRows = realRows)
        assertEquals(realRows, real.sanitizedForMigration().rosterRows)
        assertTrue(AcademyProgress().rosterRows.isEmpty())
    }

    @Test
    fun oshaAndLabs_verifiedSafetyAndMathAcrossAllElevenLanguages() {
        val allLangs = listOf("en", "es", "fr", "de", "pt", "vi", "zh", "tl", "pl", "it", "ja")
        allLangs.forEach { code ->
            val oshaBlob = TranslatedOshaAndDrillsBank.oshaTopics(code)
                .joinToString("\n") { it.title + " " + it.bullets.joinToString(" ") }
            assertFalse("Stale 24\" found in OSHA ($code)", oshaBlob.contains("24\""))
            assertFalse("Stale 60 cm found in OSHA ($code)", oshaBlob.contains("60 cm"))
            assertFalse("Stale 6\"+ found in OSHA ($code)", oshaBlob.contains("6\"+"))
            assertFalse("Stale 15 cm found in OSHA ($code)", oshaBlob.contains("15 cm"))
            assertFalse("Stale 30 mA found in OSHA ($code)", oshaBlob.contains("30 mA"))
            assertTrue("Missing 4–6 mA / 4-6 mA GFCI trip in OSHA ($code)", oshaBlob.contains("4–6 mA") || oshaBlob.contains("4-6 mA"))
            assertTrue("Missing 1926.701(b) in OSHA ($code)", oshaBlob.contains("1926.701(b)"))
            assertTrue("Missing 1926.1153 in OSHA ($code)", oshaBlob.contains("1926.1153"))

            val drill2 = TranslatedOshaAndDrillsBank.codeDrills(code)[1]
            val drill2Blob = "${drill2.prompt} ${drill2.explanation}"
            assertTrue("Drill 2 missing R602.7 ($code)", drill2Blob.contains("R602.7"))

            val labs = TranslatedClassroomLabs.labsFor(code)
            val lab1Blob = labs[0].scenarioPrompt + " " + labs[0].problems.joinToString(" ") { "${it.first} ${it.second}" }
            assertTrue("Lab 1 missing 11.46/11,46 ($code)", lab1Blob.contains("11.46") || lab1Blob.contains("11,46"))
            assertTrue("Lab 1 missing 13.0/13,0 ($code)", lab1Blob.contains("13.0") || lab1Blob.contains("13,0"))
            assertTrue("Lab 1 missing 759.5/759,5 ($code)", lab1Blob.contains("759.5") || lab1Blob.contains("759,5"))
            assertTrue("Lab 1 missing 819.9/819,9 ($code)", lab1Blob.contains("819.9") || lab1Blob.contains("819,9"))
            assertTrue("Lab 1 missing 41 sticks ($code)", lab1Blob.contains("41"))
            assertTrue("Lab 1 missing 19\" lap ($code)", lab1Blob.contains("19\""))
            assertTrue("Lab 1 missing 25\" lap ($code)", lab1Blob.contains("25\""))
            assertTrue("Lab 1 missing 22\" lap ($code)", lab1Blob.contains("22\""))
            assertTrue("Lab 1 missing 28\" lap ($code)", lab1Blob.contains("28\""))
            assertFalse("Stale 29\" lap found in Lab 1 ($code)", lab1Blob.contains("29\""))

            val lab2Blob = labs[1].scenarioPrompt
            assertTrue("Lab 2 missing 104-5/8\" ($code)", lab2Blob.contains("104-5/8\""))

            val lab3Blob = labs[2].problems.joinToString(" ") { "${it.first} ${it.second}" }
            assertTrue("Lab 3 missing 14' 5-9/16\" ($code)", lab3Blob.contains("14' 5-9/16\""))
            assertTrue("Lab 3 missing 37 bundles ($code)", lab3Blob.contains("37"))

            val lab6Blob = labs[5].problems.joinToString(" ") { "${it.first} ${it.second}" }
            assertTrue("Lab 6 missing 72' rim ($code)", lab6Blob.contains("72'"))
            assertTrue("Lab 6 missing 16' stock ($code)", lab6Blob.contains("16'"))

            // Certificate copy & drill captions exist in all 11 languages
            assertTrue("Missing CERT_TITLE for $code", FieldUiCopy.text("CERT_TITLE", code) != "CERT_TITLE")
            assertTrue("Missing ROSTER_EMPTY_HINT for $code", FieldUiCopy.text("ROSTER_EMPTY_HINT", code) != "ROSTER_EMPTY_HINT")
            assertTrue("Missing QR_TOO_LONG_ERR for $code", FieldUiCopy.text("QR_TOO_LONG_ERR", code) != "QR_TOO_LONG_ERR")
            for (d in 0..3) {
                assertTrue("Missing drillCaption $d for $code", FieldUiCopy.drillCaption(d, code).isNotBlank())
            }
        }
    }

    @Test
    fun studentLabQr_excludesWorkedAnswersAndValidatesCustomLimits() {
        val allLangs = listOf("en", "es", "fr", "de", "pt", "vi", "zh", "tl", "pl", "it", "ja")
        allLangs.forEach { code ->
            val lab1 = TranslatedClassroomLabs.labsFor(code)[0]
            val sheet = buildLocalizedStudentLabQrSheet(
                lab = lab1,
                courseName = "CTE Carpentry 101",
                instructorName = "Coach Rivera",
                langCode = code,
                nowMillis = 1234L
            )
            val combined = buildString {
                append(sheet.title).append(' ')
                append(sheet.instructions).append(' ')
                sheet.cuts.forEach { append(it.label).append(' ').append(it.length).append(' ').append(it.note).append(' ') }
            }
            assertFalse("Student QR leaked 11.46 ($code)", combined.contains("11.46") || combined.contains("11,46"))
            assertFalse("Student QR leaked 13.0 ($code)", combined.contains("13.0") || combined.contains("13,0"))
            assertFalse("Student QR leaked 759.5 ($code)", combined.contains("759.5") || combined.contains("759,5"))
            assertFalse("Student QR leaked 819.9 ($code)", combined.contains("819.9") || combined.contains("819,9"))
            assertFalse("Student QR leaked 762.75 ($code)", combined.contains("762.75") || combined.contains("762,75"))
            assertEquals(4, sheet.cuts.size)
        }

        val items = JobsiteChecklists.defaultItems().associateBy { it.id }
        assertTrue("fin_3 must check water seal", items.getValue("fin_3").text.contains("water seal"))
        assertTrue("frm_2 must cite IRC R602.3.2 24\" min", items.getValue("frm_2").text.contains("24\"") && items.getValue("frm_2").text.contains("R602.3.2"))
        assertTrue("mep_1 must cite NEC 300.4(A)(1)", items.getValue("mep_1").text.contains("300.4(A)(1)"))

        // Valid custom QR returns no issues
        val okIssues = validateCustomQrPayload(
            title = "Period 1 Check",
            foreman = "Coach Rivera",
            course = "CTE Framing",
            scenario = "Show your work.",
            questions = listOf("Find the slope between A(0,2) and B(8,6).")
        )
        assertTrue(okIssues.isEmpty())

        // Oversized question and instructions are flagged instead of silently truncated
        val badIssues = validateCustomQrPayload(
            title = "A".repeat(85),
            foreman = "B".repeat(45),
            course = "C".repeat(95),
            scenario = "D".repeat(420),
            questions = listOf("Q".repeat(130))
        )
        assertEquals(5, badIssues.size)
    }

    @Test
    fun prompt2_buildAHouseValidatesLotScalesTrimUncapsHvacAndListsExclusions() {
        val pb = PriceBook()
        val oneStory = BuildHousePlanState(
            styleIdx = 0,
            lengthFt = "40",
            widthFt = "30",
            stories = 1,
            ceilFt = "9",
            pitch = "6",
            winCount = "10",
            doorCount = "2",
            lotLengthFt = "90",
            lotWidthFt = "100",
            frontSetbackFt = "25",
            climateZoneIdx = 0,
            hasGarage = false,
            hasPorch = false,
            hasPatio = false,
            hasIsland = false
        )
        val c1 = calculateBuildHousePlan(oneStory, pb)
        val c2 = calculateBuildHousePlan(oneStory.copy(stories = 2), pb)
        assertNull(c1.lotValidationError)
        assertTrue(c1.excludedScope.any { it.contains("Stairs", ignoreCase = true) })
        assertTrue(c1.excludedScope.any { it.contains("Septic", ignoreCase = true) })
        assertTrue(c1.excludedScope.any { it.contains("Tree", ignoreCase = true) })
        assertEquals(c1.livingSqFt * c1.tierRatePerSqFt, c1.tierBenchmarkTotal, 0.01)

        // Two-story trim must scale with stories (perimeter * stories + partitions * stories)
        val trim1 = Regex("(\\d+) lin ft baseboard").find(
            c1.phases[5].materialRows.first { it.first.contains("Doors & Interior Trim") }.second
        )!!.groupValues[1].toInt()
        val trim2 = Regex("(\\d+) lin ft baseboard").find(
            c2.phases[5].materialRows.first { it.first.contains("Doors & Interior Trim") }.second
        )!!.groupValues[1].toInt()
        assertTrue("Expected 2-story trim ($trim2) much higher than 1-story ($trim1)", trim2 > trim1 + 250)

        // Invalid tiny lot must flag error instead of silently clamping
        val badLot = calculateBuildHousePlan(
            oneStory.copy(lotLengthFt = "20", lotWidthFt = "30", frontSetbackFt = "25"),
            pb
        )
        assertTrue("Expected lotValidationError on tiny lot", !badLot.lotValidationError.isNullOrBlank())

        // Zero lot dimensions must still produce a validation error cleanly
        val zeroLot = calculateBuildHousePlan(oneStory.copy(lotLengthFt = "0", lotWidthFt = "0"), pb)
        assertTrue("Expected lotValidationError on zero lot", !zeroLot.lotValidationError.isNullOrBlank())

        // Large 2-story cold climate house with neutral 1.0 envelope factor exceeds 120,000 BTU residential class
        assertTrue("Expected uncapped HVAC load > 120k BTU for 2400 sq ft very cold home", c2.heatBtuRaw > 120000.0)
        assertTrue(c2.hvacExceedsResidentialClass)
        val hvacRow = c2.phases[4].materialRows.first { it.first.startsWith("HVAC") }.second
        assertTrue("Expected EXCEEDS 120k warning in HVAC row: $hvacRow", hvacRow.contains("EXCEEDS 120k"))
    }

    @Test
    fun prompt2_tapeSpeechEngineRespectsOperatorPrecedence() {
        assertEquals(14.0, TapeSpeechEngine.evaluate("2\" + 3\" * 4").valueInches!!, 0.0001)
        assertEquals(8.0, TapeSpeechEngine.evaluate("10\" - 4\" / 2").valueInches!!, 0.0001)
        assertEquals(11.0, TapeSpeechEngine.evaluate("2\" + 6 * 3 / 2").valueInches!!, 0.0001)
        assertEquals("Cannot divide by zero", TapeSpeechEngine.evaluate("10\" + 4\" / 0").error)
    }

    @Test
    fun prompt2_allElevenTaglinesAreHonestAboutOfflineVsOnline() {
        val allLangs = listOf("en", "es", "fr", "de", "pt", "vi", "zh", "tl", "pl", "it", "ja")
        allLangs.forEach { code ->
            val tag = Localization.tagline(code)
            assertFalse("Tagline should not claim 100% offline ($code)", tag.contains("100%"))
            assertTrue("Tagline should mention AI ($code): $tag", tag.contains("AI") || tag.contains("IA") || tag.contains("KI"))
            assertTrue("Tagline should be substantive ($code): $tag", tag.length >= 40)
        }
    }

    @Test
    fun prompt2_modelsSupportPunchSignOffsChangeOrdersDeliveriesAndExifSource() {
        val co = ChangeOrderRecord(
            id = 1L,
            number = 3,
            dateLabel = "Dec 22, 2026",
            title = "Add Outlet",
            description = "Add 20A GFCI outlet on patio wall",
            amount = 250.0,
            clientInitials = "JS"
        )
        assertEquals("CO-003", co.displayCode)
        val item = BasketItem(id = 2L, title = "Rebar", text = "20 sticks", vendor = "White Cap", etaLabel = "Tue AM", deliveryNote = "Gate 2")
        assertEquals("White Cap", item.vendor)
        val sign = PunchSignOffRecord(phase = "Final", signerName = "Alex R.", signatureBase64 = "abc", signedDateLabel = "Dec 22")
        val photo = JobPhotoEntry(id = 5L, phaseTag = "Framing", caption = "Straps", timestampLabel = "Captured (EXIF): Dec 20", filePath = "/tmp/a.jpg", timestampSource = "exif_capture")
        val proj = SavedProject(id = 10L, name = "Lot 4", punchSignOffs = listOf(sign), changeOrders = listOf(co), photoLog = listOf(photo))
        assertEquals(1, proj.punchSignOffs.size)
        assertEquals("CO-003", proj.changeOrders.first().displayCode)
        assertEquals("exif_capture", proj.photoLog.first().timestampSource)
    }

    @Test
    fun phase1_copyLocalizedAcross11LanguagesAndModelsPreserveSafeDefaults() {
        val allLangs = listOf("en", "es", "fr", "de", "pt", "vi", "zh", "tl", "pl", "it", "ja")
        allLangs.forEach { code ->
            Phase1UiCopy.ALL_KEYS.forEach { key ->
                val value = Phase1UiCopy.text(key, code)
                assertTrue("Phase1UiCopy missing '$key' for $code", value != key && value.isNotBlank())
                assertFalse("Voice/Phase1 copy must never claim 100% offline ($code/$key)", value.contains("100%"))
            }
            val pinDesc = Phase1UiCopy.pinToolDesc("Rafters", isPinned = false, lang = code)
            assertTrue("Pin desc missing tool title for $code", pinDesc.contains("Rafters"))
        }

        // BasketItem safe defaults for legacy saved jobs
        val defaultNeeded = BasketItem(id = 1L, title = "2x4", text = "20 pcs")
        assertEquals("needed", defaultNeeded.effectiveDeliveryStatus())
        val legacyChecked = BasketItem(id = 2L, title = "OSB", text = "10 sheets", checked = true)
        assertEquals("delivered", legacyChecked.effectiveDeliveryStatus())
        val ordered = BasketItem(id = 3L, title = "Nails", text = "2 boxes", deliveryStatus = "ordered")
        assertEquals("ordered", ordered.effectiveDeliveryStatus())

        // ChangeOrderRecord preserves timestamped initials default & field record
        val legacyCo = ChangeOrderRecord(
            id = 10L,
            number = 1,
            dateLabel = "Dec 23, 2026",
            title = "Deck Beam",
            description = "Upgrade to triple LVL",
            amount = 1200.0
        )
        assertEquals("", legacyCo.initialsTimestampLabel)
        val stampedCo = legacyCo.copy(
            clientInitials = "M.S.",
            initialsTimestampLabel = "Dec 23, 2026 · 9:50 AM",
            status = "approved"
        )
        assertEquals("M.S.", stampedCo.clientInitials)
        assertTrue(stampedCo.initialsTimestampLabel.contains("2026"))
    }

    @Test
    fun phase2FollowUp_certificateCompletionProgressLabelsAndQrInviteModesAreLocalized() {
        val allLangs = listOf("en", "es", "fr", "de", "pt", "vi", "zh", "tl", "pl", "it", "ja")
        allLangs.forEach { code ->
            val certTitle = FieldUiCopy.text("CERT_TITLE", code)
            val certSub = FieldUiCopy.text("CERT_SUBTITLE", code)
            val printCert = FieldUiCopy.text("PRINT_CERT", code)
            assertFalse("CERT_TITLE must not say certified ($code)", certTitle.contains("certified", ignoreCase = true))
            assertFalse("CERT_TITLE must not say proficiency ($code)", certTitle.contains("proficiency", ignoreCase = true))
            assertFalse("CERT_SUBTITLE must not say certified ($code)", certSub.contains("certified", ignoreCase = true))
            assertFalse("CERT_SUBTITLE must not say proficiency ($code)", certSub.contains("proficiency", ignoreCase = true))
            assertFalse("PRINT_CERT must not say certified ($code)", printCert.contains("certified", ignoreCase = true))
            if (code == "en") {
                assertTrue(certTitle.contains("COMPLETION / PROGRESS", ignoreCase = true))
                assertTrue(certSub.contains("Certificate of Completion / Progress", ignoreCase = true))
            }

            // Crew QR Invite & Class QR Invite copy exist and do not claim 100% offline
            val crewTitle = Phase1UiCopy.text("CREW_QR_INVITE_TITLE", code)
            val crewSub = Phase1UiCopy.text("CREW_QR_INVITE_SUB", code)
            val classTitle = Phase1UiCopy.text("CLASS_QR_INVITE_TITLE", code)
            val classSub = Phase1UiCopy.text("CLASS_QR_INVITE_SUB", code)
            assertTrue(crewTitle.isNotBlank() && crewSub.length >= 40)
            assertTrue(classTitle.isNotBlank() && classSub.length >= 40)
            assertFalse(crewSub.contains("100%"))
            assertFalse(classSub.contains("100%"))
        }

        // Verify distinct Crew and Class QR invite modes exist
        assertEquals(3, InviteQrMode.entries.size)
        assertTrue(InviteQrMode.CREW in InviteQrMode.entries)
        assertTrue(InviteQrMode.CLASS in InviteQrMode.entries)
    }

    @Test
    fun localization_allElevenLanguagesCoverToolsSubtitlesAndCalculatorChrome() {
        val allLangs = listOf("en", "es", "fr", "de", "pt", "vi", "zh", "tl", "pl", "it", "ja")
        assertEquals(11, Localization.SUPPORTED_LANGUAGES.size)
        assertEquals(64, ToolId.entries.size)

        val requiredChrome = listOf(
            "Length (ft)",
            "Width (ft)",
            "Thickness (in)",
            "Enter the slab size.",
            "Includes 10% extra for waste and uneven ground.",
            "You need ",
            "Quoted for",
            "Contractor's quantity"
        )

        allLangs.forEach { code ->
            AppCopy.missingKeys(code).also { missing ->
                assertTrue("AppCopy missing ${missing.size} keys for $code: ${missing.take(8)}", missing.isEmpty())
            }

            var translatedTitles = 0
            var translatedSubs = 0
            ToolId.entries.forEach { tool ->
                val title = Localization.toolTitle(tool, code)
                val sub = Localization.toolSub(tool, code)
                assertTrue("Blank title for $code/${tool.name}", title.isNotBlank())
                assertTrue("Blank subtitle for $code/${tool.name}", sub.isNotBlank())
                if (code != "en") {
                    if (title != tool.titleEn) translatedTitles++
                    if (sub != tool.subEn) translatedSubs++
                }
            }
            if (code != "en") {
                assertTrue("Too few translated titles for $code: $translatedTitles/64", translatedTitles >= 50)
                assertEquals("Every tool subtitle must be translated for $code", 64, translatedSubs)
            }

            requiredChrome.forEach { en ->
                val shown = AppCopy.t(en, code)
                assertTrue("Missing chrome '$en' for $code", shown.isNotBlank())
                if (code != "en") {
                    assertTrue("English leak on '$en' for $code -> '$shown'", shown != en)
                }
            }

            // Safety figures stay intact when notes are translated
            val frost = AppCopy.t(
                "Planning checklist, not legal advice — frost depths and permit triggers are set by YOUR local code.",
                code
            )
            assertTrue(frost.isNotBlank())
            val stair = AppCopy.t(
                "IRC baseline: max riser 7¾ in, min tread 10 in (also passes MI). Michigan MRC R311.7.5 (R 408.30519): max riser 8¼ in, min tread 9 in. Both: ⅜ in max variance, 36 in min width, 6'-8\" headroom. Throat under 3½ in is too thin.",
                code
            )
            if (code == "en") {
                assertTrue(stair.contains("7¾"))
                assertTrue(stair.contains("R311.7.5"))
            }
        }
    }
}
