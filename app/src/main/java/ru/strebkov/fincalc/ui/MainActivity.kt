package ru.strebkov.fincalc.ui

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import dagger.hilt.android.AndroidEntryPoint
import ru.strebkov.fincalc.R
import ru.strebkov.fincalc.databinding.ActivityMainBinding
import ru.strebkov.fincalc.ui.about.ResumeFragment
import ru.strebkov.fincalc.ui.loan.LoanFragment
import ru.strebkov.fincalc.ui.rates.RatesFragment

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_loan -> show(TAG_LOAN) { LoanFragment() }
                R.id.nav_rates -> show(TAG_RATES) { RatesFragment() }
                R.id.nav_resume -> show(TAG_RESUME) { ResumeFragment() }
            }
            true
        }
        if (savedInstanceState == null) binding.bottomNav.selectedItemId = R.id.nav_resume
    }

    /** Переключает вкладки через show/hide, чтобы не терять состояние фрагментов. */
    private fun show(tag: String, factory: () -> Fragment) {
        val fm = supportFragmentManager
        val tx = fm.beginTransaction().setReorderingAllowed(true)
        fm.fragments.forEach { if (it.tag != tag) tx.hide(it) }
        val existing = fm.findFragmentByTag(tag)
        if (existing == null) tx.add(R.id.container, factory(), tag) else tx.show(existing)
        tx.commit()
    }

    private companion object {
        const val TAG_LOAN = "loan"
        const val TAG_RATES = "rates"
        const val TAG_RESUME = "resume"
    }
}
