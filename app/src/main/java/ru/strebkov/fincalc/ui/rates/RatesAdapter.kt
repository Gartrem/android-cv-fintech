package ru.strebkov.fincalc.ui.rates

import androidx.core.content.ContextCompat
import ru.strebkov.fincalc.R
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import ru.strebkov.fincalc.databinding.ItemRateBinding
import ru.strebkov.fincalc.domain.Rate
import ru.strebkov.fincalc.ui.Money

class RatesAdapter : ListAdapter<Rate, RatesAdapter.Holder>(Diff) {

    class Holder(val b: ItemRateBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        Holder(ItemRateBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val r = getItem(position)
        holder.b.code.text = r.code
        holder.b.name.text = "${r.nominal} ${r.name}"
        holder.b.value.text = Money.format(r.value) + " ₽"
        val up = r.change >= 0
        holder.b.change.text = (if (up) "▲ " else "▼ ") + Money.format(kotlin.math.abs(r.change))
        holder.b.change.setTextColor(if (up) ContextCompat.getColor(holder.itemView.context, R.color.positive) else ContextCompat.getColor(holder.itemView.context, R.color.negative))
    }

    private object Diff : DiffUtil.ItemCallback<Rate>() {
        override fun areItemsTheSame(a: Rate, b: Rate) = a.code == b.code
        override fun areContentsTheSame(a: Rate, b: Rate) = a == b
    }
}
