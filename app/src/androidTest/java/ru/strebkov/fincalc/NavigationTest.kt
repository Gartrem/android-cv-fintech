package ru.strebkov.fincalc

import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.closeSoftKeyboard
import androidx.test.espresso.action.ViewActions.scrollTo
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Test
import org.junit.runner.RunWith
import ru.strebkov.fincalc.ui.MainActivity

/** UI-тест: стартовый экран — резюме, расчёт кредита показывает итоги. */
@RunWith(AndroidJUnit4::class)
class NavigationTest {

    @Test
    fun opensOnResume_andCalculatesLoan() {
        ActivityScenario.launch(MainActivity::class.java).use {
            onView(withText("Артём Стребков")).check(matches(isDisplayed()))

            onView(withId(R.id.nav_loan)).perform(click())
            onView(withId(R.id.calculate)).perform(closeSoftKeyboard(), scrollTo(), click())
            onView(withId(R.id.monthly)).perform(scrollTo()).check(matches(isDisplayed()))
        }
    }
}
