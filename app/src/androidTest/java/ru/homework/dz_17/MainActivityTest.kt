package ru.homework.dz_17

import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.rules.ActivityScenarioRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.hamcrest.CoreMatchers.allOf
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

// ui-тесты: проверяем навигацию по вкладкам и экран «Фильм» без выбора фильма
@RunWith(AndroidJUnit4::class)
class MainActivityTest {

    @get:Rule
    val activityRule = ActivityScenarioRule(MainActivity::class.java)

    // у каждой вкладки два label-view (small и large),
    // невидимый тоже попадает в withText, поэтому отсекаем через isDisplayed()
    private fun tab(textRes: Int) = allOf(withText(textRes), isDisplayed())

    @Test
    fun allTabsVisible() {
        onView(withId(R.id.bottomNav)).check(matches(isDisplayed()))
        onView(tab(R.string.tab_filters)).check(matches(isDisplayed()))
        onView(tab(R.string.tab_catalog)).check(matches(isDisplayed()))
        onView(tab(R.string.tab_movie)).check(matches(isDisplayed()))
    }

    @Test
    fun catalogTab_showsRecyclerView() {
        onView(tab(R.string.tab_catalog)).perform(click())

        // у «Фильтров» свой recycler с тем же id, но он скрыт, поэтому isDisplayed() оставляет только видимый
        onView(allOf(withId(R.id.recycler), isDisplayed()))
            .check(matches(isDisplayed()))
    }

    @Test
    fun filtersTab_showsApplyButton() {
        onView(tab(R.string.tab_filters)).perform(click())

        onView(withId(R.id.applyButton)).check(matches(isDisplayed()))
    }

    @Test
    fun movieTab_withoutSelection_showsPlaceholder() {
        onView(tab(R.string.tab_movie)).perform(click())

        onView(withId(R.id.placeholderText))
            .check(matches(isDisplayed()))
            .check(matches(withText(R.string.select_movie)))
    }
}