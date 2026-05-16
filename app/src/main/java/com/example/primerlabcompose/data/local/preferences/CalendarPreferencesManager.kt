package com.example.primerlabcompose.data.local.preferences

import android.content.Context
import android.content.SharedPreferences
import com.example.primerlabcompose.data.model.BottomNavItem
import com.example.primerlabcompose.data.model.CalendarView
import com.example.primerlabcompose.data.model.MonthYear
import com.example.primerlabcompose.data.model.SimpleDate
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import java.util.Calendar

/**
 * Estado persistido del calendario almacenado en SharedPreferences.
 */
data class CalendarPreferencesState(
    val selectedView: CalendarView,
    val currentMonth: MonthYear,
    val selectedDay: SimpleDate?,
    val selectedNavItem: BottomNavItem
)

/**
 * Administrador de SharedPreferences para el estado liviano de la UI.
 */
class CalendarPreferencesManager @Inject constructor(
    @ApplicationContext context: Context
) {

    private val preferences: SharedPreferences =
        context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)

    fun loadState(): CalendarPreferencesState {
        val calendar = Calendar.getInstance()
        val defaultMonth = calendar.get(Calendar.MONTH)
        val defaultYear = calendar.get(Calendar.YEAR)
        val defaultDay = calendar.get(Calendar.DAY_OF_MONTH)

        val selectedView = preferences.getString(KEY_SELECTED_VIEW, CalendarView.Month.name)
            ?.let(CalendarView::valueOf)
            ?: CalendarView.Month

        val currentMonth = MonthYear(
            month = preferences.getInt(KEY_CURRENT_MONTH, defaultMonth),
            year = preferences.getInt(KEY_CURRENT_YEAR, defaultYear)
        )

        val hasSelectedDay = preferences.contains(KEY_SELECTED_DAY)
        val selectedDay = if (hasSelectedDay) {
            SimpleDate(
                day = preferences.getInt(KEY_SELECTED_DAY, defaultDay),
                month = currentMonth.month,
                year = currentMonth.year
            )
        } else {
            SimpleDate(defaultDay, currentMonth.month, currentMonth.year)
        }

        val selectedNavItem = preferences.getString(KEY_SELECTED_NAV_ITEM, BottomNavItem.CALENDAR.name)
            ?.let { runCatching { BottomNavItem.valueOf(it) }.getOrDefault(BottomNavItem.CALENDAR) }
            ?: BottomNavItem.CALENDAR

        return CalendarPreferencesState(
            selectedView = selectedView,
            currentMonth = currentMonth,
            selectedDay = selectedDay,
            selectedNavItem = selectedNavItem
        )
    }

    fun saveSelectedView(view: CalendarView) {
        preferences.edit().putString(KEY_SELECTED_VIEW, view.name).apply()
    }

    fun saveCurrentMonth(monthYear: MonthYear) {
        preferences.edit()
            .putInt(KEY_CURRENT_MONTH, monthYear.month)
            .putInt(KEY_CURRENT_YEAR, monthYear.year)
            .apply()
    }

    fun saveSelectedDay(date: SimpleDate?) {
        preferences.edit().apply {
            if (date == null) {
                remove(KEY_SELECTED_DAY)
            } else {
                putInt(KEY_SELECTED_DAY, date.day)
            }
        }.apply()
    }

    fun saveSelectedNavItem(item: BottomNavItem) {
        preferences.edit().putString(KEY_SELECTED_NAV_ITEM, item.name).apply()
    }

    companion object {
        private const val PREFERENCES_NAME = "calendar_preferences"
        private const val KEY_SELECTED_VIEW = "selected_view"
        private const val KEY_CURRENT_MONTH = "current_month"
        private const val KEY_CURRENT_YEAR = "current_year"
        private const val KEY_SELECTED_DAY = "selected_day"
        private const val KEY_SELECTED_NAV_ITEM = "selected_nav_item"
    }
}

