package uk.ac.tees.mad.s3623092.util

import java.text.ParsePosition
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object TripDateUtils {

    const val USER_DATE_PATTERN =
        "dd/MM/yyyy"

    const val STORAGE_DATE_PATTERN =
        "yyyy-MM-dd"

    const val DATE_HINT =
        "DD/MM/YYYY"

    fun isValidUserDate(
        value: String
    ): Boolean {
        return parseStrict(
            value = value.trim(),
            pattern = USER_DATE_PATTERN
        ) != null
    }

    fun convertUserDateToStorage(
        value: String
    ): String? {
        val date =
            parseStrict(
                value = value.trim(),
                pattern = USER_DATE_PATTERN
            ) ?: return null

        return formatDate(
            date = date,
            pattern = STORAGE_DATE_PATTERN
        )
    }

    fun convertStorageDateToUser(
        value: String
    ): String {
        val date =
            parseStrict(
                value = value.trim(),
                pattern = STORAGE_DATE_PATTERN
            ) ?: return value

        return formatDate(
            date = date,
            pattern = USER_DATE_PATTERN
        )
    }

    fun isValidDateRange(
        startDate: String,
        endDate: String
    ): Boolean {
        val start =
            parseAnySupportedDate(startDate)

        val end =
            parseAnySupportedDate(endDate)

        return start != null &&
                end != null &&
                !end.before(start)
    }

    fun isTodayOrLater(
        dateValue: String
    ): Boolean {
        val date =
            parseAnySupportedDate(dateValue)
                ?: return false

        val today =
            parseStrict(
                value = currentDate(),
                pattern = STORAGE_DATE_PATTERN
            ) ?: return false

        return !date.before(today)
    }

    fun isCompleted(
        endDate: String
    ): Boolean {
        val tripEndDate =
            parseAnySupportedDate(endDate)
                ?: return false

        val today =
            parseStrict(
                value = currentDate(),
                pattern = STORAGE_DATE_PATTERN
            ) ?: return false

        return tripEndDate.before(today)
    }

    fun isUpcoming(
        endDate: String
    ): Boolean {
        val tripEndDate =
            parseAnySupportedDate(endDate)
                ?: return false

        val today =
            parseStrict(
                value = currentDate(),
                pattern = STORAGE_DATE_PATTERN
            ) ?: return false

        return !tripEndDate.before(today)
    }

    fun compareDates(
        firstDate: String,
        secondDate: String
    ): Int {
        val first =
            parseAnySupportedDate(firstDate)

        val second =
            parseAnySupportedDate(secondDate)

        if (
            first == null &&
            second == null
        ) {
            return 0
        }

        if (first == null) {
            return 1
        }

        if (second == null) {
            return -1
        }

        return first.compareTo(second)
    }

    fun currentDate(): String {
        return formatDate(
            date = Date(),
            pattern = STORAGE_DATE_PATTERN
        )
    }

    private fun parseAnySupportedDate(
        value: String
    ): Date? {
        val cleanValue =
            value.trim()

        return parseStrict(
            value = cleanValue,
            pattern = STORAGE_DATE_PATTERN
        ) ?: parseStrict(
            value = cleanValue,
            pattern = USER_DATE_PATTERN
        )
    }

    private fun parseStrict(
        value: String,
        pattern: String
    ): Date? {
        if (value.isBlank()) {
            return null
        }

        val expectedPattern =
            when (pattern) {
                USER_DATE_PATTERN ->
                    Regex("""\d{2}/\d{2}/\d{4}""")

                STORAGE_DATE_PATTERN ->
                    Regex("""\d{4}-\d{2}-\d{2}""")

                else ->
                    return null
            }

        if (!expectedPattern.matches(value)) {
            return null
        }

        val formatter =
            SimpleDateFormat(
                pattern,
                Locale.UK
            ).apply {
                isLenient = false
            }

        val position =
            ParsePosition(0)

        val parsedDate =
            formatter.parse(
                value,
                position
            )

        return if (
            parsedDate != null &&
            position.index == value.length
        ) {
            parsedDate
        } else {
            null
        }
    }

    private fun formatDate(
        date: Date,
        pattern: String
    ): String {
        return SimpleDateFormat(
            pattern,
            Locale.UK
        ).format(date)
    }
}