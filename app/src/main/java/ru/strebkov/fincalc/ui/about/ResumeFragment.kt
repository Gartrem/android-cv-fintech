package ru.strebkov.fincalc.ui.about

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import ru.strebkov.fincalc.databinding.FragmentResumeBinding

/** Вкладка с резюме автора приложения. */
class ResumeFragment : Fragment() {

    private var _binding: FragmentResumeBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentResumeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.telegram.setOnClickListener { open("https://t.me/kaloneclare") }
        binding.email.setOnClickListener { open("mailto:guland1969@mail.ru") }
    }

    private fun open(uri: String) {
        runCatching { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(uri))) }
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }
}
