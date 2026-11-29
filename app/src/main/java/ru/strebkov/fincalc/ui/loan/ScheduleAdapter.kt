package ru.strebkov.fincalc.ui.loan

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import ru.strebkov.fincalc.databinding.ItemPaymentBinding
import ru.strebkov.fincalc.domain.Payment
import ru.strebkov.fincalc.ui.Money

class ScheduleAdapter : ListAdapter<Payment, ScheduleAdapter.Holder>(Diff) {

    class Holder(val b: ItemPaymentBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        Holder(ItemPaymentBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val p = getItem(position)
        holder.b.month.text = p.month.toString()
        holder.b.total.text = Money.format(p.total)
        holder.b.split.text = "долг ${Money.format(p.principal)} · % ${Money.format(p.interest)}"
        holder.b.balance.text = Money.format(p.balance)
    }

    private object Diff : DiffUtil.ItemCallback<Payment>() {
        override fun areItemsTheSame(a: Payment, b: Payment) = a.month == b.month
        override fun areContentsTheSame(a: Payment, b: Payment) = a == b
    }
}
