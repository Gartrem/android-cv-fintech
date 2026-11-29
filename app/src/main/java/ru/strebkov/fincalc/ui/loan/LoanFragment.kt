package ru.strebkov.fincalc.ui.loan

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import dagger.hilt.android.AndroidEntryPoint
import ru.strebkov.fincalc.R
import ru.strebkov.fincalc.databinding.FragmentLoanBinding
import ru.strebkov.fincalc.domain.PaymentType
import ru.strebkov.fincalc.ui.Money

@AndroidEntryPoint
class LoanFragment : Fragment() {

    private var _binding: FragmentLoanBinding? = null
    private val binding get() = _binding!!
    private val viewModel: LoanViewModel by viewModels()
    private val adapter = ScheduleAdapter()

    /** Анимируем графики только на свежий расчёт, а не при восстановлении экрана. */
    private var animateNext = false

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentLoanBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.schedule.layoutManager = LinearLayoutManager(requireContext())
        binding.schedule.adapter = adapter

        binding.calculate.setOnClickListener {
            animateNext = true
            hideKeyboard()
            viewModel.calculate(
                LoanInput(
                    amount = binding.amount.text.toString(),
                    rate = binding.rate.text.toString(),
                    months = binding.months.text.toString(),
                    extra = binding.extra.text.toString(),
                    type = if (binding.typeGroup.checkedButtonId == R.id.typeDiff) PaymentType.DIFFERENTIATED
                    else PaymentType.ANNUITY,
                ),
            )
        }

        viewModel.state.observe(viewLifecycleOwner) { state ->
            binding.error.isVisible = state is LoanState.Error
            binding.resultGroup.isVisible = state is LoanState.Result
            when (state) {
                is LoanState.Error -> binding.error.text = state.message
                is LoanState.Result -> render(state, animateNext)
                LoanState.Idle -> Unit
            }
            animateNext = false
        }
    }

    private fun render(state: LoanState.Result, animate: Boolean) {
        val s = state.shown
        binding.monthly.text = Money.format(s.payments.first().total)
        binding.overpayment.text = getString(R.string.overpayment, Money.format(s.overpayment))
        binding.total.text = getString(R.string.total_paid, Money.format(s.totalPaid))
        binding.donut.setData(state.amount.toDouble(), s.overpayment.toDouble(), animate)

        binding.savingsCard.isVisible = state.early != null
        if (state.early != null) {
            binding.savings.text = "Досрочка сократит срок на ${state.monthsSaved} мес. " +
                "и сэкономит ${Money.format(state.interestSaved)} на процентах"
        }

        binding.balanceChart.setData(
            state.base.payments.map { it.balance.toFloat() },
            state.early?.payments?.map { it.balance.toFloat() }.orEmpty(),
            animate,
        )
        binding.chartLegend.text = if (state.early != null) "— с досрочкой   - - по графику" else "по графику, ${s.payments.size} мес."
        adapter.submitList(s.payments)
        if (animate) binding.root.post { binding.root.smoothScrollTo(0, binding.resultGroup.top) }
    }

    private fun hideKeyboard() {
        val view = requireActivity().currentFocus ?: return
        ViewCompat.getWindowInsetsController(view)?.hide(WindowInsetsCompat.Type.ime())
        view.clearFocus()
    }

    override fun onDestroyView() {
        binding.schedule.adapter = null
        _binding = null
        super.onDestroyView()
    }
}
