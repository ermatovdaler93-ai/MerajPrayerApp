package tj.meraj.prayertimes

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class SurahInfo(val number: Int, val arabicName: String, val englishName: String, val verses: Int)
data class QuranAyah(val number: Int, val arabic: String, val tajik: String, val russian: String)

object QuranRepository {
    private fun getJson(path: String): JSONObject {
        val connection = (URL("https://api.alquran.cloud/v1/$path").openConnection() as HttpURLConnection)
        connection.connectTimeout = 12000
        connection.readTimeout = 15000
        connection.setRequestProperty("Accept", "application/json")
        return try {
            JSONObject(connection.inputStream.bufferedReader("UTF-8").use { it.readText() })
        } finally {
            connection.disconnect()
        }
    }

    suspend fun surahs(): List<SurahInfo> = withContext(Dispatchers.IO) {
        val data = getJson("surah").getJSONArray("data")
        (0 until data.length()).map { i ->
            val item = data.getJSONObject(i)
            SurahInfo(item.getInt("number"), item.getString("name"), item.getString("englishName"), item.getInt("numberOfAyahs"))
        }
    }

    suspend fun verses(number: Int): List<QuranAyah> = withContext(Dispatchers.IO) {
        val data = getJson("surah/$number/editions/quran-uthmani,tg.ayati,ru.kuliev").getJSONArray("data")
        val arabic = data.getJSONObject(0).getJSONArray("ayahs")
        val tajik = data.getJSONObject(1).getJSONArray("ayahs")
        val russian = data.getJSONObject(2).getJSONArray("ayahs")
        (0 until arabic.length()).map { i ->
            QuranAyah(
                arabic.getJSONObject(i).getInt("numberInSurah"),
                arabic.getJSONObject(i).getString("text"),
                tajik.getJSONObject(i).getString("text"),
                russian.getJSONObject(i).getString("text")
            )
        }
    }
}
