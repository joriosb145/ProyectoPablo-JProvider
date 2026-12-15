package cr.ac.utn.jprovider

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import cr.ac.utn.jprovider.util.util
import cr.ac.utn.jprovider.viewmodel.UserViewModel
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private val userViewModel: UserViewModel by viewModels {
        UserViewModel.Factory(application)
    }

    private lateinit var etUsername: EditText
    private lateinit var etPassword: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        etUsername = findViewById(R.id.etUsername_main)
        etPassword = findViewById(R.id.etPassword_main)
        val btnSignIn: Button = findViewById(R.id.btnSignIn_main)

        btnSignIn.setOnClickListener(View.OnClickListener { view ->
            signIn()
        })
    }

    private fun signIn() {
        val username = etUsername.text.toString().trim()
        val password = etPassword.text.toString().trim()

        if (username.isBlank() || password.isBlank()) {
            Toast.makeText(this, getString(R.string.msg_required_fields), Toast.LENGTH_LONG).show()
            return
        }

        lifecycleScope.launch {
            val user = userViewModel.login(username, password)
            if (user != null) {
                Toast.makeText(this@MainActivity, getString(R.string.msg_welcome), Toast.LENGTH_LONG).show()
                etUsername.setText("")
                etPassword.setText("")
                util.OpenActivity(this@MainActivity, ProvidersActivity::class.java)
            } else {
                Toast.makeText(this@MainActivity, getString(R.string.msg_invalid_login), Toast.LENGTH_LONG).show()
            }
        }
    }
}
