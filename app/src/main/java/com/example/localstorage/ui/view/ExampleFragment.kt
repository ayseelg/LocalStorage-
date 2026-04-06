package com.example.localstorage.ui.view

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.example.localstorage.databinding.FragmentExampleBinding
import com.example.localstorage.ui.viewmodel.MainViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ExampleFragment : Fragment() {
    private var _binding: FragmentExampleBinding? = null
    private val binding get() = _binding!!

    // Hilt ile ViewModel otomatik olarak inject edilir
    private val viewModel: MainViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentExampleBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        // Artık viewModel ve repository DI ile otomatik gelir
        viewModel.noteList.observe(viewLifecycleOwner) { notes ->
            // Notları UI'da göster
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
