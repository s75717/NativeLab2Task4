package com.example.s75717_lab2_task4

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Patterns
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.s75717_lab2_task4.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Exposed dropdown (AutoCompleteTextView)
        val interests = resources.getStringArray(R.array.interests)
        val adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, interests)
        binding.actInterest.setAdapter(adapter)

        // Initially disable button
        binding.btnCreate.isEnabled = false

        // Accessibility content descriptions
        binding.btnCreate.contentDescription = "Create Account Button"
        binding.switchNewsletter.contentDescription = "Newsletter subscription switch"
        binding.seekTextSize.contentDescription = "Adjust preview text size"
        binding.tvPasswordStrength.contentDescription = "Password strength indicator"

        // Dynamic hint based on newsletter switch
        binding.switchNewsletter.setOnCheckedChangeListener { _, isChecked ->
            binding.tilEmail.hint = if (isChecked) "Email for newsletter" else "Email"
            validateForm()
        }

        // TextWatcher for form fields
        val formWatcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                validateForm()
                updatePasswordStrength()
            }
            override fun afterTextChanged(s: Editable?) {}
        }

        binding.edtEmail.addTextChangedListener(formWatcher)
        binding.edtPassword.addTextChangedListener(formWatcher)
        binding.actInterest.addTextChangedListener(formWatcher)

        // Clear interest error when user selects from dropdown
        binding.actInterest.setOnItemClickListener { parent, view, position, id ->
            binding.tilInterest.error = null
            validateForm()
        }

        // SeekBar changes preview text size
        binding.seekTextSize.setOnSeekBarChangeListener(object :
            android.widget.SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: android.widget.SeekBar?, progress: Int, fromUser: Boolean) {
                val size = if (progress < 8) 8 else progress
                binding.tvPreview.textSize = size.toFloat()
            }
            override fun onStartTrackingTouch(seekBar: android.widget.SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: android.widget.SeekBar?) {}
        })

        // Button click
        binding.btnCreate.setOnClickListener {
            val email = binding.edtEmail.text?.toString()?.trim().orEmpty()
            val password = binding.edtPassword.text?.toString().orEmpty()
            val interest = binding.actInterest.text?.toString().orEmpty()
            val newsletter = if (binding.switchNewsletter.isChecked) "Yes" else "No"

            val emailOk = email.isNotEmpty() && Patterns.EMAIL_ADDRESS.matcher(email).matches()
            val passOk = password.length >= 6
            val interestOk = interest.isNotEmpty()

            binding.tilEmail.error = if (emailOk) null else "Invalid email format"
            binding.tilPassword.error = if (passOk) null else "Password too short"
            binding.tilInterest.error = if (interestOk) null else "Please select an interest"

            if (emailOk && passOk && interestOk) {
                binding.tvResult.text = """
                    Account Created
                    Email: $email
                    Interest: $interest
                    Newsletter: $newsletter
                """.trimIndent()
                Toast.makeText(this, "Welcome!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun validateForm() {
        val email = binding.edtEmail.text?.toString()?.trim().orEmpty()
        val password = binding.edtPassword.text?.toString().orEmpty()
        val interest = binding.actInterest.text?.toString().orEmpty()

        val emailOk = email.isNotEmpty() && Patterns.EMAIL_ADDRESS.matcher(email).matches()
        val passOk = password.length >= 6
        val interestOk = interest.isNotEmpty()

        // Show error immediately if interest is empty
        binding.tilInterest.error = if (interestOk) null else "Please select an interest"

        binding.btnCreate.isEnabled = emailOk && passOk && interestOk
    }

    private fun updatePasswordStrength() {
        val pass = binding.edtPassword.text?.toString().orEmpty()
        val strength = when {
            pass.length >= 10 && pass.any { it.isDigit() } && pass.any { !it.isLetterOrDigit() } -> "Strong"
            pass.length >= 6 -> "OK"
            else -> "Weak"
        }
        binding.tvPasswordStrength.text = "Password strength: $strength"
    }
}
