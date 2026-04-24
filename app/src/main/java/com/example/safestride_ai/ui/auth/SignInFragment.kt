package com.example.safestride_ai.ui.auth

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.safestride_ai.data.firebase.FirebaseAuthManager
import com.example.safestride_ai.databinding.FragmentSignInBinding
import com.example.safestride_ai.ui.home.DashboardActivity

class SignInFragment : Fragment() {

    private var _binding: FragmentSignInBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSignInBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.signInButton.setOnClickListener {
            authenticate()
        }
    }

    private fun authenticate() {
        val email = binding.emailEditText.text?.toString().orEmpty().trim()
        val password = binding.passwordEditText.text?.toString().orEmpty()

        if (email.isBlank() || password.length < 6) {
            binding.authStatusText.text = "Enter a valid email and at least 6 characters for the password."
            return
        }

        FirebaseAuthManager.signIn(requireContext(), email, password) { success, message ->
            binding.authStatusText.text = message
            if (success) {
                val intent = Intent(requireActivity(), DashboardActivity::class.java)
                startActivity(intent)
                requireActivity().finish()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

