package com.example.model

import android.util.Base64
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.ByteArrayOutputStream
import java.util.zip.Deflater
import java.util.zip.Inflater

@Serializable
data class CutItem(
    val id: Long,
    val label: String,
    val length: String,
    val qty: Int = 1,
    val angle: String = "90° Square",
    val note: String = "",
    val done: Boolean = false
)

@Serializable
data class CrewCutSheet(
    val id: Long,
    val title: String,
    val sourceTool: String = "",
    val foreman: String = "",
    val material: String = "",
    val instructions: String = "",
    val createdAtMillis: Long = System.currentTimeMillis(),
    val isReceived: Boolean = false,
    val cuts: List<CutItem> = emptyList()
)

@Serializable
private data class QrCutPayloadV1(
    @SerialName("t") val title: String,
    @SerialName("s") val sourceTool: String = "",
    @SerialName("f") val foreman: String = "",
    @SerialName("m") val material: String = "",
    @SerialName("i") val instructions: String = "",
    @SerialName("c") val cuts: List<QrCutItemV1> = emptyList()
)

@Serializable
private data class QrCutItemV1(
    @SerialName("l") val label: String,
    @SerialName("n") val length: String,
    @SerialName("q") val qty: Int = 1,
    @SerialName("a") val angle: String = "90° Square",
    @SerialName("o") val note: String = ""
)

object CrewQrCodec {
    const val PREFIX_Z = "MMCUT1Z:"
    const val PREFIX_PLAIN = "MMCUT1:"
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = false
    }

    fun encode(sheet: CrewCutSheet): String {
        val compact = QrCutPayloadV1(
            title = sheet.title.take(80),
            sourceTool = sheet.sourceTool.take(50),
            foreman = sheet.foreman.take(40),
            material = sheet.material.take(90),
            instructions = sheet.instructions.take(500),
            cuts = sheet.cuts.take(40).map {
                QrCutItemV1(
                    label = it.label.take(48),
                    length = it.length.take(28),
                    qty = it.qty.coerceIn(1, 9999),
                    angle = it.angle.take(28),
                    note = it.note.take(80)
                )
            }
        )
        val rawJson = json.encodeToString(compact)
        val rawBytes = rawJson.toByteArray(Charsets.UTF_8)
        val deflated = deflate(rawBytes)
        val b64 = Base64.encodeToString(deflated, Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING)
        val zippedCandidate = PREFIX_Z + b64
        val plainCandidate = PREFIX_PLAIN + rawJson
        return if (zippedCandidate.length < plainCandidate.length) zippedCandidate else plainCandidate
    }

    fun decode(raw: String): CrewCutSheet? {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return null
        val baseId = System.currentTimeMillis()
        return when {
            trimmed.startsWith(PREFIX_Z) -> {
                val b64 = trimmed.removePrefix(PREFIX_Z)
                runCatching {
                    val compressed = Base64.decode(b64, Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING)
                    val inflated = inflate(compressed).toString(Charsets.UTF_8)
                    val p = json.decodeFromString<QrCutPayloadV1>(inflated)
                    payloadToSheet(p, baseId)
                }.getOrNull()
            }
            trimmed.startsWith(PREFIX_PLAIN) -> {
                val body = trimmed.removePrefix(PREFIX_PLAIN)
                runCatching {
                    val p = json.decodeFromString<QrCutPayloadV1>(body)
                    payloadToSheet(p, baseId)
                }.getOrNull()
            }
            trimmed.startsWith("{") -> {
                runCatching {
                    val p = json.decodeFromString<QrCutPayloadV1>(trimmed)
                    payloadToSheet(p, baseId)
                }.getOrNull()
            }
            else -> {
                // Allow scanning any plain-text cut note QR so the crew is never locked out
                CrewCutSheet(
                    id = baseId,
                    title = "Scanned Job Note",
                    sourceTool = "QR Scan",
                    instructions = trimmed.take(800),
                    createdAtMillis = baseId,
                    isReceived = true,
                    cuts = emptyList()
                )
            }
        }
    }

    private fun payloadToSheet(p: QrCutPayloadV1, baseId: Long): CrewCutSheet {
        return CrewCutSheet(
            id = baseId,
            title = p.title.ifBlank { "Foreman Cut Sheet" },
            sourceTool = p.sourceTool,
            foreman = p.foreman,
            material = p.material,
            instructions = p.instructions,
            createdAtMillis = baseId,
            isReceived = true,
            cuts = p.cuts.mapIndexed { idx, c ->
                CutItem(
                    id = baseId + idx + 1L,
                    label = c.label,
                    length = c.length,
                    qty = c.qty.coerceAtLeast(1),
                    angle = c.angle.ifBlank { "90° Square" },
                    note = c.note,
                    done = false
                )
            }
        )
    }

    private fun deflate(input: ByteArray): ByteArray {
        val deflater = Deflater(Deflater.BEST_COMPRESSION)
        deflater.setInput(input)
        deflater.finish()
        val out = ByteArrayOutputStream(input.size)
        val buf = ByteArray(1024)
        while (!deflater.finished()) {
            val count = deflater.deflate(buf)
            out.write(buf, 0, count)
        }
        deflater.end()
        return out.toByteArray()
    }

    private fun inflate(input: ByteArray): ByteArray {
        val inflater = Inflater()
        inflater.setInput(input)
        val out = ByteArrayOutputStream(input.size * 2)
        val buf = ByteArray(1024)
        while (!inflater.finished()) {
            val count = inflater.inflate(buf)
            if (count == 0 && inflater.needsInput()) break
            out.write(buf, 0, count)
        }
        inflater.end()
        return out.toByteArray()
    }
}

object ToolCutBuilder {
    val ANGLE_PRESETS = listOf(
        "90° Square",
        "45° Miter",
        "22.5° Miter",
        "Plumb + Seat",
        "Bevel 45°",
        "Rip",
        "Check Spec"
    )

    fun fromToolResult(
        toolTitle: String,
        answerPlain: String,
        noteText: String? = null,
        foreman: String = ""
    ): CrewCutSheet {
        val now = System.currentTimeMillis()
        val cuts = mutableListOf<CutItem>()
        var material = ""
        var instructions = buildString {
            append(answerPlain.trim())
            if (!noteText.isNullOrBlank()) {
                append("\nField note: ").append(noteText.trim())
            }
        }

        // Extract smart defaults tailored to specific tools from answerPlain
        when {
            "On The 45" in toolTitle -> {
                val planks = Regex("""Planks:\s*(\d+)\s*at\s*([\d.]+)\s*in""").find(answerPlain)
                val diag = Regex("""Longest run across the room:\s*([\d.]+)\s*ft""").find(answerPlain)
                val plankQty = planks?.groupValues?.get(1)?.toIntOrNull() ?: 1
                val plankLen = planks?.groupValues?.get(2) ?: "48"
                val diagFt = diag?.groupValues?.get(1) ?: ""
                material = "$plankQty planks (${plankLen}\" stock)"
                instructions = "Lay 45° diagonal toward light. Keep 1/4\" expansion gap at every wall. Mark row # on back of corner miters."
                cuts += CutItem(now + 1, "Starter Corner Triangles", "Check corner on floor", 4, "45° Miter", "Snug to 1/4\" spacer")
                cuts += CutItem(now + 2, "Field Planks (full length)", "${plankLen}\"", plankQty, "45° Miter", "Cut both ends 45° as needed")
                if (diagFt.isNotBlank()) {
                    cuts += CutItem(now + 3, "Longest Sight-Line Run", "$diagFt ft total", 1, "45° Miter", "Snap chalk line along diagonal")
                }
            }
            "Flooring Layout" in toolTitle -> {
                val boxes = Regex("""(\d+)\s*boxes""").find(answerPlain)?.groupValues?.get(1) ?: ""
                material = if (boxes.isNotBlank()) "$boxes boxes flooring" else "Flooring planks"
                instructions = "Straight lay with 1/4\" wall expansion gap. Stagger end joints at least 8\" between rows. Use cutoff from end of row to start next row."
                cuts += CutItem(now + 1, "Starter Row Planks", "Full run (less 1/2\")", 1, "90° Square", "Check last row width first")
                cuts += CutItem(now + 2, "End-of-Row Cutoffs", "Measure to wall - 1/4\"", 10, "90° Square", "Carry cutoff >= 8\" to next row")
            }
            "Stair Stringer" in toolTitle -> {
                val risers = Regex("""(\d+)\s*risers\s*at\s*([\d.]+)\s*in""").find(answerPlain)
                val treads = Regex("""(\d+)\s*treads\s*at\s*([\d.]+)\s*in""").find(answerPlain)
                val str = Regex("""Stringers:\s*(\d+)\s*cut from\s*2×12 × (\d+)\s*ft""").find(answerPlain)
                val treadW = Regex("""Tread boards:\s*(\d+)\s*treads × ([\d.'\"\s/]+)\s*in""").find(answerPlain)
                val strQty = str?.groupValues?.get(1)?.toIntOrNull() ?: 3
                val strLen = str?.groupValues?.get(2) ?: "10"
                val riseIn = risers?.groupValues?.get(2) ?: "7.25"
                val treadIn = treads?.groupValues?.get(2) ?: "10.5"
                val treadQty = treads?.groupValues?.get(1)?.toIntOrNull() ?: 5
                val widthIn = treadW?.groupValues?.get(2)?.trim() ?: "36"
                material = "$strQty × 2×12×${strLen}' stringers + $treadQty treads"
                instructions = "Mark framing square at ${riseIn}\" rise × ${treadIn}\" run. Leave min 3.5\" throat. Crown stringers up & verify level first."
                cuts += CutItem(now + 1, "2×12 Stair Stringers", "${strLen}' stock", strQty, "Plumb + Seat", "Notch ${riseIn}\" rise × ${treadIn}\" run")
                cuts += CutItem(now + 2, "Tread Boards", "${widthIn}\"", treadQty, "90° Square", "2×6 or composite treads")
            }
            "Hip, Valley" in toolTitle -> {
                val common = Regex("""Common Rafter:\s*([^\n·]+)""").find(answerPlain)?.groupValues?.get(1)?.trim()
                val hip = Regex("""Hip / Valley Rafter:\s*([^\n·]+)""").find(answerPlain)?.groupValues?.get(1)?.trim()
                val jackBlock = Regex("""Jack cuts[^:]*:\s*([^\n]+)""").find(answerPlain)?.groupValues?.get(1)?.trim()
                val angles = Regex("""Plumb/Seat/Cheek:\s*([^\n]+)""").find(answerPlain)?.groupValues?.get(1)?.trim()
                material = "Hip / Valley Roof Framing"
                instructions = "Angles: ${angles ?: "Check pitch"}. Cut 1 pattern common + 1 hip first to test fit at ridge/king common."
                if (!hip.isNullOrBlank()) {
                    cuts += CutItem(now + 1, "Hip / Valley Rafters", hip, 4, "Plumb + Cheek", "Double bevel/cheek cut at ridge")
                }
                if (!common.isNullOrBlank()) {
                    cuts += CutItem(now + 2, "King Common Rafters", common, 4, "Plumb + Seat", "Check birdsmouth depth")
                }
                if (!jackBlock.isNullOrBlank()) {
                    jackBlock.split(",").map { it.trim() }.filter { it.isNotEmpty() }.forEachIndexed { idx, jLen ->
                        cuts += CutItem(now + 10L + idx, "Jack Rafter #${idx + 1}", jLen, 4, "Plumb + Cheek", "1 pair per corner (4×)")
                    }
                }
            }
            "Rake Wall" in toolTitle || "Square-Up" in toolTitle -> {
                val rakeAngle = Regex("""Rake top-plate angle:\s*([^\n·]+)""").find(answerPlain)?.groupValues?.get(1)?.trim()
                val studBlock = Regex("""Rake stud cuts[^:]*:\s*([^\n]+)""").find(answerPlain)?.groupValues?.get(1)?.trim()
                if (!studBlock.isNullOrBlank()) {
                    material = "Gable Rake Wall Studs"
                    instructions = "Set miter/bevel to ${rakeAngle ?: "roof angle"}. Cut long-point to top plate, square bottom."
                    studBlock.split(",").map { it.trim() }.filter { it.isNotEmpty() }.forEachIndexed { idx, sLen ->
                        cuts += CutItem(now + 10L + idx, "Rake Stud #${idx + 1}", sLen, 2, "Bevel ${rakeAngle ?: ""}".trim(), "Both gable slopes (×2)")
                    }
                } else {
                    material = "Layout & Square-Up"
                    cuts += CutItem(now + 1, "Corner-to-Corner Diagonal", answerPlain.lines().firstOrNull() ?: "See spec", 2, "Check Spec", "Measure both diagonals equal")
                }
            }
            "Equal Spacer" in toolTitle || "Tape-Measure Math" in toolTitle -> {
                val marksBlock = Regex("""Layout marks[^:]*:\s*([^\n]+)""").find(answerPlain)?.groupValues?.get(1)?.trim()
                if (!marksBlock.isNullOrBlank()) {
                    material = "Equal Layout Marks"
                    instructions = "Hook tape at left start edge and pull straight across run — burn zero or pull cleanly to mark each center/edge line."
                    marksBlock.split(",").map { it.trim() }.filter { it.isNotEmpty() }.forEachIndexed { idx, mark ->
                        cuts += CutItem(now + 10L + idx, "Layout Mark #${idx + 1}", mark, 1, "Check Spec", "Pull from left edge")
                    }
                } else {
                    material = "Tape Measurement"
                    cuts += CutItem(now + 1, "Calculated Length", answerPlain.lines().firstOrNull() ?: "See instructions", 1, "90° Square", "")
                }
            }
            "Rafter" in toolTitle -> {
                val rLen = Regex("""Rafter line length\s*([\d.]+)\s*ft""").find(answerPlain)?.groupValues?.get(1)
                val rQty = Regex("""Rafters:\s*(\d+)""").find(answerPlain)?.groupValues?.get(1)?.toIntOrNull()
                val ridge = Regex("""Ridge board:\s*([^\n·]+?)\s*lin ft""").find(answerPlain)?.groupValues?.get(1)?.trim()
                val joists = Regex("""Ceiling joists:\s*(\d+)\s*at\s*([\d.]+)\s*ft""").find(answerPlain)
                material = "Roof framing lumber"
                instructions = "Cut 1st pattern rafter and test fit on plates before gang-cutting the rest. Subtract 1/2 ridge thickness at plumb cut."
                if (rLen != null) {
                    cuts += CutItem(now + 1, "Common Rafters", "$rLen ft", rQty ?: 2, "Plumb + Seat", "Birdsmouth seat over top plate")
                }
                if (ridge != null) {
                    cuts += CutItem(now + 2, "Ridge Board", "$ridge ft", 1, "90° Square", "2× deeper than rafter plumb cut")
                }
                if (joists != null) {
                    cuts += CutItem(
                        now + 3,
                        "Ceiling Joists",
                        "${joists.groupValues[2]} ft",
                        joists.groupValues[1].toIntOrNull() ?: 1,
                        "90° Square",
                        "Clip top corners to match pitch"
                    )
                }
            }
            "Stud Wall" in toolTitle -> {
                val studs = Regex("""(\d+)\s*studs\s*\(([\d.'\"\s/]+)\s*ft\)""").find(answerPlain)
                val plates = Regex("""(\d+)\s*8-ft plate boards""").find(answerPlain)
                val studQty = studs?.groupValues?.get(1)?.toIntOrNull() ?: 10
                val wallH = studs?.groupValues?.get(2)?.trim() ?: "8"
                val plateQty = plates?.groupValues?.get(1)?.toIntOrNull() ?: 4
                material = "$studQty studs + $plateQty plate boards"
                instructions = "If wall height is ${wallH} ft, trim common studs 4 1/2\" shorter for 1 bottom + 2 top plates (e.g. 92 5/8\" for 8' ceiling). Crown all studs same way."
                cuts += CutItem(now + 1, "Common Wall Studs", "$wallH ft (less 4.5\" plates)", studQty, "90° Square", "Check precut 92 5/8\" option")
                cuts += CutItem(now + 2, "Top & Bottom Plates", "8 ft stock", plateQty, "90° Square", "Stagger double top-plate joints by >= 4'")
            }
            "Floor Framing" in toolTitle -> {
                val joists = Regex("""Joists:\s*(\d+)\s*(2×\d+)\s*at\s*(\d+)\s*ft""").find(answerPlain)
                val rim = Regex("""Rim / band board:\s*([\d,]+)\s*lin ft""").find(answerPlain)?.groupValues?.get(1)
                if (joists != null) {
                    val qty = joists.groupValues[1].toIntOrNull() ?: 10
                    val size = joists.groupValues[2]
                    val len = joists.groupValues[3]
                    material = "$qty × $size×${len}'"
                    cuts += CutItem(now + 1, "$size Floor Joists", "$len ft", qty, "90° Square", "Crown UP on every joist")
                }
                if (rim != null) {
                    cuts += CutItem(now + 2, "Rim / Band Joist", "$rim lin ft total", 1, "90° Square", "Cut square to fit perimeter")
                }
                instructions = "Keep crowns UP. Nail 3×16d through rim into each joist end. Glue & screw 3/4\" T&G subfloor."
            }
            "Deck Builder" in toolTitle -> {
                val boards = Regex("""Decking:\s*(\d+)\s*boards\s*at\s*([\d.]+)\s*ft""").find(answerPlain)
                val joists = Regex("""Joists:\s*(\d+)\s*(?:2×\d+\s*)?at\s*[\d.]+\s*in\s*o\.c\.,\s*([\d.]+)\s*ft""").find(answerPlain)
                val posts = Regex("""Posts:\s*(\d+)""").find(answerPlain)?.groupValues?.get(1)?.toIntOrNull()
                if (boards != null) {
                    cuts += CutItem(now + 1, "Decking Boards", "${boards.groupValues[2]} ft", boards.groupValues[1].toIntOrNull() ?: 1, "90° Square", "1/8\" gap between boards")
                }
                if (joists != null) {
                    cuts += CutItem(now + 2, "Deck Joists", "${joists.groupValues[2]} ft", joists.groupValues[1].toIntOrNull() ?: 1, "90° Square", "Hang flush with galvanized hangers")
                }
                if (posts != null) {
                    cuts += CutItem(now + 3, "Support Posts (4×4/6×6)", "Measure post-to-beam", posts, "90° Square", "Plumb & brace before setting beam")
                }
                material = "PT / Composite Deck Package"
                instructions = "Leave 1/8\" gap between deck boards (tight if wet PT). Flash ledger at house & use structural screws."
            }
            else -> {
                val pairs = MaterialEstimator.extractPairs(answerPlain)
                if (pairs.isNotEmpty()) {
                    pairs.take(4).forEachIndexed { idx, qp ->
                        cuts += CutItem(
                            id = now + idx + 1L,
                            label = "$toolTitle — ${qp.unit}",
                            length = "${formatNumber(qp.qty, 1)} ${qp.unit}",
                            qty = 1,
                            angle = "Check Spec",
                            note = "From calculator output"
                        )
                    }
                } else {
                    cuts += CutItem(now + 1, toolTitle, "See instructions", 1, "Check Spec", "")
                }
                material = toolTitle
            }
        }

        return CrewCutSheet(
            id = now,
            title = toolTitle,
            sourceTool = toolTitle,
            foreman = foreman,
            material = material,
            instructions = instructions,
            createdAtMillis = now,
            isReceived = false,
            cuts = cuts
        )
    }
}
