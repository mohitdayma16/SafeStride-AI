package com.example.safestride_ai.ui.auth

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.safestride_ai.data.firebase.FirebaseAuthManager
import com.example.safestride_ai.databinding.FragmentSignUpBinding
import com.example.safestride_ai.ui.home.DashboardActivity

class SignUpFragment : Fragment() {

    private var _binding: FragmentSignUpBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSignUpBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.signUpButton.setOnClickListener {
            authenticate()
        }
    }

    private fun authenticate() {
        val name = binding.nameEditText.text?.toString().orEmpty().trim()
        val phone = binding.phoneEditText.text?.toString().orEmpty().trim()
        val emergencyContact = binding.emergencyContactEditText.text?.toString().orEmpty().trim()
        val email = binding.emailEditText.text?.toString().orEmpty().trim()
        val password = binding.passwordEditText.text?.toString().orEmpty()

        if (name.isBlank() || phone.isBlank() || emergencyContact.isBlank() || email.isBlank() || password.length < 6) {
            binding.authStatusText.text = "Please fill all fields and ensure password is at least 6 characters."
            return
        }

        FirebaseAuthManager.signUpAndSaveUser(requireContext(), name, phone, emergencyContact, email, password) { success, message ->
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

