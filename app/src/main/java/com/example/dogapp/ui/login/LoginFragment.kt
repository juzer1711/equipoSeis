package com.example.dogapp.ui.login

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.navOptions
import com.example.dogapp.R
import com.example.dogapp.databinding.FragmentLoginBinding
import com.example.dogapp.viewmodel.LoginViewModel
import dagger.hilt.android.AndroidEntryPoint

// HU-1: presenta el formulario; delega la autenticación al ViewModel.
@AndroidEntryPoint
class LoginFragment : Fragment() {

    // El Fragment puede sobrevivir a su vista; el binding solo existe entre sus callbacks.
    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!

    private val viewModel: LoginViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLoginBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Data Binding observa autenticando; los listeners entregan las acciones al ViewModel.
        binding.lifecycleOwner = viewLifecycleOwner
        binding.viewModel = viewModel

        binding.editEmail.doAfterTextChanged {
            actualizarCamposCompletos()
        }

        binding.editPassword.doAfterTextChanged {
            actualizarCamposCompletos()
        }

        actualizarCamposCompletos()

        binding.btnLogin.setOnClickListener {
            viewModel.iniciarSesion(
                binding.editEmail.text.toString(),
                binding.editPassword.text.toString()
            )
        }

        binding.tvRegistro.setOnClickListener {
            viewModel.registrarUsuario(
                binding.editEmail.text.toString(),
                binding.editPassword.text.toString()
            )
        }

        // Observa solo mientras existe la vista y consume cada mensaje antes de presentarlo.
        viewModel.error.observe(viewLifecycleOwner) { mensaje ->
            if (mensaje != null) {
                viewModel.consumirError()
                Toast.makeText(
                    requireContext(),
                    mensaje,
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        viewModel.autenticado.observe(viewLifecycleOwner) { correcto ->
            if (correcto) {
                viewModel.consumirIngreso()

                findNavController().navigate(
                    R.id.homeFragment,
                    null,
                    navOptions {
                        popUpTo(R.id.loginFragment) {
                            // Atrás desde Home no vuelve al formulario ya autenticado.
                            inclusive = true
                        }
                    }
                )
            }
        }
    }

    override fun onViewStateRestored(savedInstanceState: Bundle?) {
        super.onViewStateRestored(savedInstanceState)
        // Android ya restauró los campos; recalcula la habilitación de las acciones.
        actualizarCamposCompletos()
    }

    private fun actualizarCamposCompletos() {
        binding.camposCompletos =
            !binding.editEmail.text.isNullOrBlank() &&
                    !binding.editPassword.text.isNullOrBlank()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
