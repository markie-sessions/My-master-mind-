package com.example.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import kotlin.math.roundToInt

@Serializable
data class HourlyWeatherSlot(
    val hourLabel: String, // e.g. "09:00"
    val tempF: Int,
    val precipProbPct: Int,
    val windMph: Int
)

@Serializable
data class JobsiteWeatherSnapshot(
    val query: String,
    val locationLabel: String,
    val tempF: Int,
    val minTempF: Int,
    val maxTempF: Int,
    val windMph: Int,
    val windGustMph: Int,
    val precipProbPct: Int,
    val humidityPct: Int,
    val weatherCode: Int,
    val updatedAtMillis: Long,
    val isCachedOffline: Boolean = false,
    val hourly: List<HourlyWeatherSlot> = emptyList()
)

data class TradeGoNoGoVerdict(
    val tradeKey: String, // "pour", "paint", "roof"
    val tradeTitle: String,
    val statusCode: String, // "GO", "CAUTION", "HOLD"
    val statusLabel: String,
    val reason: String
)

object JobsiteWeatherService {
    private const val PREFS_NAME = "jobsite_weather_cache"
    private const val KEY_LAST_SNAPSHOT = "last_snapshot"
    private const val KEY_LAST_QUERY = "last_query"
    private const val KEY_USE_METRIC = "use_metric"
    private const val KEY_CREW_PHONE_PREFIX = "crew_phone_"
    private val json = Json { ignoreUnknownKeys = true }

    fun loadLastQuery(context: Context): String =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_LAST_QUERY, "") ?: ""

    fun saveLastQuery(context: Context, query: String) {
        if (query.isBlank()) return
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_LAST_QUERY, query.trim())
            .apply()
    }

    fun loadUseMetric(context: Context, langCode: String): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        if (!prefs.contains(KEY_USE_METRIC)) {
            return langCode != "en"
        }
        return prefs.getBoolean(KEY_USE_METRIC, false)
    }

    fun saveUseMetric(context: Context, useMetric: Boolean) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_USE_METRIC, useMetric)
            .apply()
    }

    fun loadCrewPhone(context: Context, projectId: Long): String =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString("$KEY_CREW_PHONE_PREFIX$projectId", "") ?: ""

    fun saveCrewPhone(context: Context, projectId: Long, phone: String) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString("$KEY_CREW_PHONE_PREFIX$projectId", phone.trim())
            .apply()
    }

    fun loadCachedSnapshot(context: Context): JobsiteWeatherSnapshot? {
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_LAST_SNAPSHOT, null) ?: return null
        return runCatching {
            json.decodeFromString<JobsiteWeatherSnapshot>(raw).copy(isCachedOffline = true)
        }.getOrNull()
    }

    private fun saveCachedSnapshot(context: Context, snapshot: JobsiteWeatherSnapshot) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_LAST_SNAPSHOT, json.encodeToString(snapshot.copy(isCachedOffline = false)))
            .apply()
    }

    fun formatTemp(tempF: Int, useMetric: Boolean): String =
        if (useMetric) "${((tempF - 32) * 5.0 / 9.0).roundToInt()}°C" else "${tempF}°F"

    fun formatWind(windMph: Int, useMetric: Boolean): String =
        if (useMetric) "${(windMph * 1.60934).roundToInt()} km/h" else "$windMph mph"

    suspend fun fetchWeatherForLocation(
        context: Context,
        rawQuery: String,
        langCode: String = "en"
    ): Result<JobsiteWeatherSnapshot> = withContext(Dispatchers.IO) {
        val cleanInput = rawQuery.trim()
        if (cleanInput.isBlank()) {
            return@withContext Result.failure(IllegalArgumentException(localizedError("empty", langCode)))
        }

        val attemptQueries = buildList {
            add(cleanInput)
            val zipMatch = Regex("""\b\d{5}\b""").find(cleanInput)?.value
            if (zipMatch != null && zipMatch !in this) add(zipMatch)
            val afterComma = cleanInput.substringAfter(",", "").trim()
            if (afterComma.isNotBlank()) {
                val cityToken = afterComma.substringBefore(",").trim()
                if (cityToken.isNotBlank() && cityToken !in this) add(cityToken)
            }
            val firstWord = cleanInput.substringBefore(",").trim()
            if (firstWord.isNotBlank() && firstWord !in this) add(firstWord)
        }

        try {
            var geoLat: Double? = null
            var geoLon: Double? = null
            var resolvedLabel = cleanInput

            for (q in attemptQueries) {
                val encoded = URLEncoder.encode(q, "UTF-8")
                val geoJson = httpGet(
                    "https://geocoding-api.open-meteo.com/v1/search?name=$encoded&count=1&language=${URLEncoder.encode(langCode, "UTF-8")}&format=json"
                )
                if (geoJson != null) {
                    val obj = JSONObject(geoJson)
                    val results = obj.optJSONArray("results")
                    if (results != null && results.length() > 0) {
                        val first = results.getJSONObject(0)
                        geoLat = first.getDouble("latitude")
                        geoLon = first.getDouble("longitude")
                        val city = first.optString("name", q)
                        val admin1 = first.optString("admin1", "")
                        val country = first.optString("country_code", "")
                        resolvedLabel = listOf(city, admin1.ifBlank { country })
                            .filter { it.isNotBlank() }
                            .joinToString(", ")
                        break
                    }
                }
            }

            if (geoLat == null || geoLon == null) {
                val cached = loadCachedSnapshot(context)
                return@withContext if (cached != null && cached.query.equals(cleanInput, ignoreCase = true)) {
                    Result.success(cached)
                } else {
                    Result.failure(IllegalStateException(localizedError("not_found", langCode)))
                }
            }

            val forecastUrl = "https://api.open-meteo.com/v1/forecast" +
                "?latitude=$geoLat&longitude=$geoLon" +
                "&current=temperature_2m,relative_humidity_2m,wind_speed_10m,weather_code" +
                "&hourly=temperature_2m,precipitation_probability,wind_speed_10m" +
                "&daily=temperature_2m_min,temperature_2m_max,wind_gusts_10m_max,precipitation_probability_max" +
                "&temperature_unit=fahrenheit&wind_speed_unit=mph&timezone=auto&forecast_days=2"

            val forecastJson = httpGet(forecastUrl)
                ?: throw IllegalStateException(localizedError("offline", langCode))

            val root = JSONObject(forecastJson)
            val current = root.getJSONObject("current")
            val currentTimeStr = current.optString("time", "") // e.g. "2026-12-20T17:45"
            val currentHourPrefix = currentTimeStr.take(13) // "2026-12-20T17"
            val daily = root.getJSONObject("daily")
            val hourlyObj = root.optJSONObject("hourly")

            val tempF = current.optDouble("temperature_2m", 68.0).roundToInt()
            val humidityPct = current.optDouble("relative_humidity_2m", 50.0).roundToInt()
            val windMph = current.optDouble("wind_speed_10m", 6.0).roundToInt()
            val weatherCode = current.optInt("weather_code", 0)

            val minTempF = daily.optJSONArray("temperature_2m_min")?.optDouble(0, tempF.toDouble())?.roundToInt() ?: tempF
            val maxTempF = daily.optJSONArray("temperature_2m_max")?.optDouble(0, tempF.toDouble())?.roundToInt() ?: tempF
            val windGustMph = daily.optJSONArray("wind_gusts_10m_max")?.optDouble(0, windMph.toDouble())?.roundToInt() ?: windMph
            val precipProbPct = daily.optJSONArray("precipitation_probability_max")?.optDouble(0, 0.0)?.roundToInt() ?: 0

            val hourlySlots = buildList {
                if (hourlyObj != null) {
                    val times = hourlyObj.optJSONArray("time")
                    val temps = hourlyObj.optJSONArray("temperature_2m")
                    val precips = hourlyObj.optJSONArray("precipitation_probability")
                    val winds = hourlyObj.optJSONArray("wind_speed_10m")
                    if (times != null && temps != null && precips != null && winds != null) {
                        var startIdx = 0
                        if (currentHourPrefix.length == 13) {
                            for (i in 0 until times.length()) {
                                if (times.optString(i, "").startsWith(currentHourPrefix)) {
                                    startIdx = i
                                    break
                                }
                            }
                        }
                        val endIdx = (startIdx + 12).coerceAtMost(times.length())
                        for (i in startIdx until endIdx) {
                            val rawT = times.optString(i, "")
                            val hh = rawT.substringAfter("T", "").take(2)
                            val hourLbl = if (hh.isNotBlank()) "${hh}h" else "+${i - startIdx}h"
                            add(
                                HourlyWeatherSlot(
                                    hourLabel = hourLbl,
                                    tempF = temps.optDouble(i, tempF.toDouble()).roundToInt(),
                                    precipProbPct = precips.optInt(i, 0).coerceIn(0, 100),
                                    windMph = winds.optDouble(i, windMph.toDouble()).roundToInt()
                                )
                            )
                        }
                    }
                }
            }

            val snapshot = JobsiteWeatherSnapshot(
                query = cleanInput,
                locationLabel = resolvedLabel,
                tempF = tempF,
                minTempF = minTempF,
                maxTempF = maxTempF,
                windMph = windMph,
                windGustMph = windGustMph,
                precipProbPct = precipProbPct.coerceIn(0, 100),
                humidityPct = humidityPct.coerceIn(0, 100),
                weatherCode = weatherCode,
                updatedAtMillis = System.currentTimeMillis(),
                isCachedOffline = false,
                hourly = hourlySlots
            )
            saveLastQuery(context, cleanInput)
            saveCachedSnapshot(context, snapshot)
            Result.success(snapshot)
        } catch (t: Throwable) {
            val cached = loadCachedSnapshot(context)
            if (cached != null) {
                Result.success(cached)
            } else {
                Result.failure(IllegalStateException(localizedError("offline", langCode), t))
            }
        }
    }

    private fun localizedError(code: String, langCode: String): String = when (code) {
        "empty" -> when (langCode) {
            "es" -> "Ingresa ciudad o código postal"
            "fr" -> "Saisissez une ville ou un code postal"
            "de" -> "Stadt oder PLZ eingeben"
            "pt" -> "Digite cidade ou CEP"
            "vi" -> "Nhập thành phố hoặc mã bưu chính"
            "zh" -> "请输入城市或邮编"
            "tl" -> "Ilagay ang lungsod o ZIP"
            "pl" -> "Wpisz miasto lub kod pocztowy"
            "it" -> "Inserisci città o CAP"
            "ja" -> "都市名または郵便番号を入力"
            else -> "Enter a city or ZIP code"
        }
        "not_found" -> when (langCode) {
            "es" -> "Ubicación no encontrada — prueba ciudad o CP"
            "fr" -> "Lieu introuvable — essayez ville ou code postal"
            "de" -> "Ort nicht gefunden — Stadt oder PLZ prüfen"
            "pt" -> "Local não encontrado — tente cidade ou CEP"
            "vi" -> "Không tìm thấy — thử nhập tên thành phố"
            "zh" -> "未找到该地点，请尝试城市名或邮编"
            "tl" -> "Hindi mahanap — subukan ang lungsod o ZIP"
            "pl" -> "Nie znaleziono — wpisz miasto lub kod"
            "it" -> "Località non trovata — prova città o CAP"
            "ja" -> "場所が見つかりません。都市名をお試しください"
            else -> "Location not found — try City or ZIP"
        }
        else -> when (langCode) {
            "es" -> "Sin conexión con el servidor del clima"
            "fr" -> "Serveur météo hors ligne"
            "de" -> "Wetterserver nicht erreichbar"
            "pt" -> "Servidor de clima indisponível"
            "vi" -> "Không kết nối được máy chủ thời tiết"
            "zh" -> "暂时无法连接天气服务器"
            "tl" -> "Hindi maabot ang weather server"
            "pl" -> "Brak połączenia z serwerem pogody"
            "it" -> "Server meteo non raggiungibile"
            "ja" -> "天気サーバーに接続できません"
            else -> "Weather server unreachable"
        }
    }

    private fun httpGet(urlStr: String): String? {
        val conn = (URL(urlStr).openConnection() as? HttpURLConnection) ?: return null
        return try {
            conn.requestMethod = "GET"
            conn.connectTimeout = 6000
            conn.readTimeout = 6000
            if (conn.responseCode in 200..299) {
                conn.inputStream.bufferedReader().use { it.readText() }
            } else {
                null
            }
        } finally {
            conn.disconnect()
        }
    }

    fun weatherConditionLabel(code: Int, langCode: String = "en"): String = when (code) {
        0 -> when (langCode) {
            "es" -> "Despejado"; "fr" -> "Dégagé"; "de" -> "Klar"; "pt" -> "Limpo"
            "vi" -> "Quang đãng"; "zh" -> "晴朗"; "tl" -> "Maaliwalas"; "pl" -> "Bezchmurnie"
            "it" -> "Sereno"; "ja" -> "快晴"; else -> "Clear"
        }
        1, 2 -> when (langCode) {
            "es" -> "Poco nublado"; "fr" -> "Peu nuageux"; "de" -> "Leicht bewölkt"; "pt" -> "Pouco nublado"
            "vi" -> "Ít mây"; "zh" -> "少云"; "tl" -> "Bahagyang maulap"; "pl" -> "Małe zachmurzenie"
            "it" -> "Poco nuvoloso"; "ja" -> "晴れ時々曇"; else -> "Mostly Clear"
        }
        3 -> when (langCode) {
            "es" -> "Nublado"; "fr" -> "Couvert"; "de" -> "Bedeckt"; "pt" -> "Nublado"
            "vi" -> "Nhiều mây"; "zh" -> "阴天"; "tl" -> "Maulap"; "pl" -> "Pochmurno"
            "it" -> "Nuvoloso"; "ja" -> "曇り"; else -> "Overcast"
        }
        45, 48 -> when (langCode) {
            "es" -> "Niebla"; "fr" -> "Brouillard"; "de" -> "Nebel"; "pt" -> "Neblina"
            "vi" -> "Sương mù"; "zh" -> "有雾"; "tl" -> "Hamog"; "pl" -> "Mgła"
            "it" -> "Nebbia"; "ja" -> "霧"; else -> "Fog"
        }
        51, 53, 55, 61, 63, 65, 80, 81, 82 -> when (langCode) {
            "es" -> "Lluvia"; "fr" -> "Pluie"; "de" -> "Regen"; "pt" -> "Chuva"
            "vi" -> "Mưa"; "zh" -> "降雨"; "tl" -> "Ulan"; "pl" -> "Deszcz"
            "it" -> "Pioggia"; "ja" -> "雨"; else -> "Rain"
        }
        71, 73, 75, 77, 85, 86 -> when (langCode) {
            "es" -> "Nieve"; "fr" -> "Neige"; "de" -> "Schnee"; "pt" -> "Neve"
            "vi" -> "Tuyết"; "zh" -> "降雪"; "tl" -> "Niyebe"; "pl" -> "Śnieg"
            "it" -> "Neve"; "ja" -> "雪"; else -> "Snow"
        }
        95, 96, 99 -> when (langCode) {
            "es" -> "Tormenta"; "fr" -> "Orage"; "de" -> "Gewitter"; "pt" -> "Tempestade"
            "vi" -> "Giông bão"; "zh" -> "雷暴"; "tl" -> "Bagyo"; "pl" -> "Burza"
            "it" -> "Temporale"; "ja" -> "雷雨"; else -> "Storms"
        }
        else -> when (langCode) {
            "es" -> "Parcialmente nublado"; "fr" -> "Variable"; "de" -> "Wechselhaft"; "pt" -> "Parcialmente nublado"
            "vi" -> "Mây rải rác"; "zh" -> "多云"; "tl" -> "Pamin-minsan maulap"; "pl" -> "Częściowo pochm."
            "it" -> "Parz. nuvoloso"; "ja" -> "薄曇り"; else -> "Partly Cloudy"
        }
    }

    private fun statusText(code: String, langCode: String): String = when (code) {
        "HOLD" -> when (langCode) {
            "es" -> "ESPERAR"; "fr" -> "ATTENTE"; "de" -> "STOPP"; "pt" -> "PARAR"
            "vi" -> "TẠM HOÃN"; "zh" -> "暂缓"; "tl" -> "TIGIL"; "pl" -> "STOP"
            "it" -> "FERMO"; "ja" -> "中止"; else -> "HOLD"
        }
        "CAUTION" -> when (langCode) {
            "es" -> "PRECAUCIÓN"; "fr" -> "PRUDENCE"; "de" -> "VORSICHT"; "pt" -> "ATENÇÃO"
            "vi" -> "CẨN TRỌNG"; "zh" -> "注意"; "tl" -> "INGAT"; "pl" -> "UWAGA"
            "it" -> "CAUTELA"; "ja" -> "注意"; else -> "CAUTION"
        }
        else -> when (langCode) {
            "es" -> "OK"; "fr" -> "OK"; "de" -> "FREI"; "pt" -> "OK"
            "vi" -> "ĐẠT"; "zh" -> "适宜"; "tl" -> "OK"; "pl" -> "OK"
            "it" -> "OK"; "ja" -> "可"; else -> "GO"
        }
    }

    fun evaluateTradeGoNoGo(
        snapshot: JobsiteWeatherSnapshot,
        langCode: String,
        useMetric: Boolean = false
    ): List<TradeGoNoGoVerdict> {
        val pourTitle = when (langCode) {
            "es" -> "Colado Concreto"; "fr" -> "Béton / Dalle"; "de" -> "Betonieren"; "pt" -> "Concretagem"
            "vi" -> "Đổ Bê Tông"; "zh" -> "混凝土浇筑"; "tl" -> "Buhos Konkreto"; "pl" -> "Betonowanie"
            "it" -> "Getto Calcestruzzo"; "ja" -> "コンクリート打設"; else -> "Concrete Pour"
        }
        val paintTitle = when (langCode) {
            "es" -> "Pintura Exterior"; "fr" -> "Peinture Ext."; "de" -> "Außenanstrich"; "pt" -> "Pintura Ext."
            "vi" -> "Sơn Ngoại Thất"; "zh" -> "外墙涂刷"; "tl" -> "Pintura sa Labas"; "pl" -> "Malowanie Zewn."
            "it" -> "Pittura Esterna"; "ja" -> "外壁塗装"; else -> "Exterior Paint"
        }
        val roofTitle = when (langCode) {
            "es" -> "Techo / Vigas"; "fr" -> "Toiture / Charp."; "de" -> "Dach / Binder"; "pt" -> "Telhado / Tes."
            "vi" -> "Mái / Vì Kèo"; "zh" -> "屋面与桁架"; "tl" -> "Bubong / Trusses"; "pl" -> "Dach / Więźba"
            "it" -> "Tetto / Capriate"; "ja" -> "屋根・トラス"; else -> "Roof & Trusses"
        }

        val lowStr = formatTemp(snapshot.minTempF, useMetric)
        val highStr = formatTemp(snapshot.maxTempF, useMetric)
        val nowStr = formatTemp(snapshot.tempF, useMetric)
        val gustStr = formatWind(snapshot.windGustMph, useMetric)
        val windStr = formatWind(snapshot.windMph, useMetric)

        val pour = when {
            snapshot.minTempF < 32 || snapshot.tempF < 35 ->
                Triple("HOLD", reasonFreeze(lowStr, langCode), pourTitle)
            snapshot.precipProbPct >= 60 ->
                Triple("HOLD", reasonRain(snapshot.precipProbPct, langCode), pourTitle)
            snapshot.tempF > 90 || snapshot.precipProbPct >= 30 || snapshot.tempF < 45 ->
                Triple("CAUTION", "$nowStr · ${snapshot.precipProbPct}% ${rainWord(langCode)}", pourTitle)
            else ->
                Triple("GO", "$lowStr–$highStr · ${idealWord(langCode)}", pourTitle)
        }

        val paint = when {
            snapshot.tempF < 42 || snapshot.humidityPct >= 85 || snapshot.precipProbPct >= 50 ->
                Triple("HOLD", "$nowStr · ${snapshot.humidityPct}% RH · ${snapshot.precipProbPct}% ${rainWord(langCode)}", paintTitle)
            snapshot.tempF < 50 || snapshot.humidityPct >= 75 || snapshot.precipProbPct >= 25 ->
                Triple("CAUTION", "$nowStr · ${snapshot.humidityPct}% RH", paintTitle)
            else ->
                Triple("GO", "$nowStr · ${snapshot.humidityPct}% RH · ${idealWord(langCode)}", paintTitle)
        }

        val roof = when {
            snapshot.windGustMph >= 30 || snapshot.windMph >= 22 || snapshot.precipProbPct >= 55 ->
                Triple("HOLD", "$gustStr · ${snapshot.precipProbPct}% ${rainWord(langCode)}", roofTitle)
            snapshot.windGustMph >= 20 || snapshot.precipProbPct >= 30 ->
                Triple("CAUTION", "$windStr ($gustStr)", roofTitle)
            else ->
                Triple("GO", "$windStr ($gustStr) · ${idealWord(langCode)}", roofTitle)
        }

        return listOf(
            TradeGoNoGoVerdict("pour", pour.third, pour.first, statusText(pour.first, langCode), pour.second),
            TradeGoNoGoVerdict("paint", paint.third, paint.first, statusText(paint.first, langCode), paint.second),
            TradeGoNoGoVerdict("roof", roof.third, roof.first, statusText(roof.first, langCode), roof.second)
        )
    }

    private fun rainWord(lang: String) = when (lang) {
        "es" -> "lluvia"; "fr" -> "pluie"; "de" -> "Regen"; "pt" -> "chuva"
        "vi" -> "mưa"; "zh" -> "降雨"; "tl" -> "ulan"; "pl" -> "deszcz"
        "it" -> "pioggia"; "ja" -> "降水"; else -> "rain"
    }

    private fun idealWord(lang: String) = when (lang) {
        "es" -> "ventana ideal"; "fr" -> "fenêtre idéale"; "de" -> "gutes Fenster"; "pt" -> "janela ideal"
        "vi" -> "điều kiện tốt"; "zh" -> "适宜施工"; "tl" -> "magandang lagay"; "pl" -> "dobre okno"
        "it" -> "finestra ideale"; "ja" -> "好条件"; else -> "ideal window"
    }

    private fun reasonFreeze(low: String, lang: String) = when (lang) {
        "es" -> "Riesgo helada ($low)"
        "fr" -> "Risque gel ($low)"
        "de" -> "Frostgefahr ($low)"
        "pt" -> "Risco geada ($low)"
        "vi" -> "Nguy cơ đóng băng ($low)"
        "zh" -> "结冰风险 ($low)"
        "tl" -> "Lamig / freeze ($low)"
        "pl" -> "Ryzyko mrozu ($low)"
        "it" -> "Rischio gelo ($low)"
        "ja" -> "凍結注意 ($low)"
        else -> "Freeze risk ($low low)"
    }

    private fun reasonRain(pct: Int, lang: String) = when (lang) {
        "es" -> "$pct% riesgo de lluvia"
        "fr" -> "$pct% risque pluie"
        "de" -> "$pct% Regenrisiko"
        "pt" -> "$pct% risco chuva"
        "vi" -> "$pct% nguy cơ mưa"
        "zh" -> "$pct% 降雨风险"
        "tl" -> "$pct% ulan"
        "pl" -> "$pct% ryzyka deszczu"
        "it" -> "$pct% rischio pioggia"
        "ja" -> "降水確率 $pct%"
        else -> "$pct% rain risk"
    }
}
