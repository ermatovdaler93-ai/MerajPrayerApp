package tj.meraj.prayertimes

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class SurahInfo(val number: Int, val arabicName: String, val englishName: String, val verses: Int)
data class QuranAyah(val number: Int, val arabic: String, val tajik: String, val russian: String)

object QuranRepository {
    private fun getJson(path: String): JSONObject {
        val connection = URL("https://api.alquran.cloud/v1/" + path).openConnection() as HttpURLConnection
        connection.connectTimeout = 12000
        connection.readTimeout = 15000
        connection.setRequestProperty("Accept", "application/json")
        return try { JSONObject(connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }) }
        finally { connection.disconnect() }
    }

    suspend fun surahs(context: Context): List<SurahInfo> = withContext(Dispatchers.IO) {
        val prefs = context.getSharedPreferences("meraj_quran_cache", Context.MODE_PRIVATE)
        try {
            val data = getJson("surah").getJSONArray("data")
            prefs.edit().putString("surah_list", data.toString()).apply()
            parseSurahs(data)
        } catch (error: Exception) {
            val cached = prefs.getString("surah_list", null) ?: throw error
            parseSurahs(JSONArray(cached))
        }
    }

    private fun parseSurahs(data: JSONArray): List<SurahInfo> =
        (0 until data.length()).map { i ->
            val item = data.getJSONObject(i)
            SurahInfo(item.getInt("number"), item.getString("name"), item.getString("englishName"), item.getInt("numberOfAyahs"))
        }

    suspend fun audioUrls(context: Context, number: Int): List<String> = withContext(Dispatchers.IO) {
        val prefs = context.getSharedPreferences("meraj_quran_cache", Context.MODE_PRIVATE)
        val key = "audio_" + number
        try {
            val ayahs = getJson("surah/" + number + "/ar.alafasy").getJSONObject("data").getJSONArray("ayahs")
            val urls = (0 until ayahs.length()).map { ayahs.getJSONObject(it).getString("audio") }
            prefs.edit().putString(key, JSONArray(urls).toString()).apply()
            urls
        } catch (error: Exception) {
            val raw = prefs.getString(key, null) ?: throw error
            val cached = JSONArray(raw)
            (0 until cached.length()).map { cached.getString(it) }
        }
    }

    suspend fun verses(context: Context, number: Int): List<QuranAyah> = withContext(Dispatchers.IO) {
        val prefs = context.getSharedPreferences("meraj_quran_cache", Context.MODE_PRIVATE)
        val cacheKey = "surah_" + number
        try {
            val data = getJson("surah/" + number + "/editions/quran-uthmani,tg.ayati,ru.kuliev").getJSONArray("data")
            val arabic = data.getJSONObject(0).getJSONArray("ayahs")
            val tajik = data.getJSONObject(1).getJSONArray("ayahs")
            val russian = data.getJSONObject(2).getJSONArray("ayahs")
            val result = (0 until arabic.length()).map { i ->
                QuranAyah(
                    arabic.getJSONObject(i).getInt("numberInSurah"),
                    arabic.getJSONObject(i).getString("text"),
                    tajik.getJSONObject(i).getString("text"),
                    russian.getJSONObject(i).getString("text")
                )
            }
            val packed = JSONArray()
            result.forEach { a ->
                packed.put(JSONObject().put("n", a.number).put("ar", a.arabic).put("tg", a.tajik).put("ru", a.russian))
            }
            prefs.edit().putString(cacheKey, packed.toString()).apply()
            result
        } catch (error: Exception) {
            val raw = prefs.getString(cacheKey, null) ?: throw error
            val data = JSONArray(raw)
            (0 until data.length()).map { i ->
                val a = data.getJSONObject(i)
                QuranAyah(a.getInt("n"), a.getString("ar"), a.getString("tg"), a.getString("ru"))
            }
        }
    }
}
