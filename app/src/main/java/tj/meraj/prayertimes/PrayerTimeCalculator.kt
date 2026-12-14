package tj.meraj.prayertimes

import com.batoulapps.adhan.CalculationMethod
import com.batoulapps.adhan.Coordinates
import com.batoulapps.adhan.data.DateComponents
import com.batoulapps.adhan.Madhab
import com.batoulapps.adhan.Prayer
import com.batoulapps.adhan.PrayerTimes
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

data class PrayerTimeEntry(
    val prayer: Prayer,
    val titleTg: String,
    val titleRu: String,
    val time: Date
)

object PrayerTimeCalculator {
    private const val DUSHANBE_LATITUDE = 38.5598
    private const val DUSHANBE_LONGITUDE = 68.7870
    private const val TIME_ZONE = "Asia/Dushanbe"

    fun calculate(date: Date = Date()): List<PrayerTimeEntry> {
        val calendar = Calendar.getInstance(TimeZone.getTimeZone(TIME_ZONE)).apply {
            time = date
        }
        val components = DateComponents(
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH) + 1,
                calendar.get(Calendar.DAY_OF_MONTH)
            )
        val coordinates = Coordinates(DUSHANBE_LATITUDE, DUSHANBE_LONGITUDE)
        val parameters = CalculationMethod.KARACHI.parameters.apply {
            madhab = Madhab.HANAFI
        }
        val times = PrayerTimes(coordinates, components, parameters)
        return listOf(
            PrayerTimeEntry(Prayer.FAJR, "Бомдод", "Фаджр", times.fajr),
            PrayerTimeEntry(Prayer.DHUHR, "Пешин", "Зухр", times.dhuhr),
            PrayerTimeEntry(Prayer.ASR, "Аср", "Аср", times.asr),
            PrayerTimeEntry(Prayer.MAGHRIB, "Шом", "Магриб", times.maghrib),
            PrayerTimeEntry(Prayer.ISHA, "Хуфтан", "Иша", times.isha)
        )
    }

    fun format(date: Date, locale: Locale = Locale.getDefault()): String {
        val formatter = SimpleDateFormat("HH:mm", locale)
        formatter.timeZone = TimeZone.getTimeZone(TIME_ZONE)
        return formatter.format(date)
    }
}
