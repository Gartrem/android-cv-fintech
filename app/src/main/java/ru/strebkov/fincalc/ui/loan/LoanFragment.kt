package ru.strebkov.fincalc.ui.loan

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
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

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentLoanBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.schedule.layoutManager = LinearLayoutManager(requireContext())
        binding.schedule.adapter = adapter

        binding.calculate.setOnClickListener {
            val type = if (binding.typeGroup.checkedButtonId == R.id.typeDiff) PaymentType.DIFFERENTIATED
            else PaymentType.ANNUITY
            viewModel.calculate(
                binding.amount.text.toString(),
                binding.rate.text.toString(),
                binding.months.text.toString(),
                type,
            )
        }

        viewModel.state.observe(viewLifecycleOwner) { state ->
            binding.error.isVisible = state is LoanState.Error
            binding.resultGroup.isVisible = state is LoanState.Result
            when (state) {
                is LoanState.Error -> binding.error.text = state.message
                is LoanState.Result -> render(state, animate = savedInstanceState == null)
                LoanState.Idle -> Unit
            }
        }
    }

    private fun render(state: LoanState.Result, animate: Boolean) {
        val s = state.schedule
        binding.monthly.text = getString(R.string.monthly_payment, Money.format(s.payments.first().total))
        binding.overpayment.text = getString(R.string.overpayment, Money.format(s.overpayment))
        binding.total.text = getString(R.string.total_paid, Money.format(s.totalPaid))
        binding.donut.setData(state.amount.toDouble(), s.overpayment.toDouble(), animate)
        adapter.submitList(s.payments)
    }

    override fun onDestroyView() {
        binding.schedule.adapter = null
        _binding = null
        super.onDestroyView()
    }
}
