package cr.ac.utn.jprovider

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import cr.ac.utn.jprovider.domain.model.Provider
import cr.ac.utn.jprovider.util.EXTRA_MESSAGE_ID
import cr.ac.utn.jprovider.util.util
import cr.ac.utn.jprovider.viewmodel.ProviderViewModel
import kotlinx.coroutines.launch

class AddProviderActivity : AppCompatActivity() {

    private val providerViewModel: ProviderViewModel by viewModels {
        ProviderViewModel.Factory(application)
    }

    private lateinit var etId: EditText
    private lateinit var etName: EditText
    private lateinit var etContact: EditText
    private lateinit var etEmail: EditText
    private lateinit var etPhone: EditText
    private lateinit var etAddress: EditText
    private lateinit var btnDelete: Button
    private var isEditMode: Boolean = false
    private var currentPhotoPath: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_addprovider)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        etId = findViewById(R.id.etId_addprovider)
        etName = findViewById(R.id.etName_addprovider)
        etContact = findViewById(R.id.etContact_addprovider)
        etEmail = findViewById(R.id.etEmail_addprovider)
        etPhone = findViewById(R.id.etPhone_addprovider)
        etAddress = findViewById(R.id.etAddress_addprovider)
        btnDelete = findViewById(R.id.btnDelete_addprovider)

        val btnSave: Button = findViewById(R.id.btnSave_addprovider)
        val btnCancel: Button = findViewById(R.id.btnCancel_addprovider)
        val btnClear: Button = findViewById(R.id.btnClear_addprovider)
        val btnMap: ImageButton = findViewById(R.id.btnMap_addprovider)

        btnDelete.isVisible = isEditMode

        val providerId = intent.getStringExtra(EXTRA_MESSAGE_ID)?.toIntOrNull()
        if (providerId != null) {
            etId.setText(providerId.toString())
            loadProvider(providerId)
        } else {
            loadNextId()
        }

        btnSave.setOnClickListener(View.OnClickListener { view ->
            if (isEditMode) {
                util.showDialogCondition(this, getString(R.string.dialog_update_question)) { saveProvider() }
            } else {
                saveProvider()
            }
        })

        btnDelete.setOnClickListener(View.OnClickListener { view ->
            util.showDialogCondition(this, getString(R.string.dialog_delete_question)) { deleteProvider() }
        })

        btnMap.setOnClickListener(View.OnClickListener { view ->
            openMap()
        })

        btnClear.setOnClickListener(View.OnClickListener { view ->
            cleanScreen()
        })

        btnCancel.setOnClickListener(View.OnClickListener { view ->
            finish()
        })
    }

    private fun openMap() {
        val address = etAddress.text.toString().trim()
        val url = "https://www.openstreetmap.org/search?query=" + Uri.encode(address)
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        try {
            startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this, getString(R.string.msg_map_not_available), Toast.LENGTH_LONG).show()
        }
    }

    private fun loadNextId() {
        lifecycleScope.launch {
            etId.setText(providerViewModel.getNextProviderId().toString())
        }
    }

    private fun loadProvider(id: Int) {
        lifecycleScope.launch {
            val provider = providerViewModel.getProviderById(id)
            if (provider != null) {
                isEditMode = true
                etName.setText(provider.name)
                etContact.setText(provider.contactPerson)
                etEmail.setText(provider.email)
                etPhone.setText(provider.phoneNumber)
                etAddress.setText(provider.address)
                currentPhotoPath = provider.photoPath
                btnDelete.isVisible = true
            } else {
                Toast.makeText(this@AddProviderActivity, getString(R.string.msg_provider_not_found), Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun cleanScreen() {
        isEditMode = false
        etName.setText("")
        etContact.setText("")
        etEmail.setText("")
        etPhone.setText("")
        etAddress.setText("")
        currentPhotoPath = null
        btnDelete.isVisible = false
        loadNextId()
    }

    private fun isValidationData(): Boolean {
        return etName.text.toString().trim().isNotBlank()
                && etContact.text.toString().trim().isNotBlank()
                && etEmail.text.toString().trim().isNotBlank()
                && etPhone.text.toString().trim().isNotBlank()
    }

    private fun saveProvider() {
        if (!isValidationData()) {
            Toast.makeText(this, getString(R.string.msg_required_fields), Toast.LENGTH_LONG).show()
            return
        }

        val id = etId.text.toString().trim().toIntOrNull() ?: 0

        val provider = Provider(
            if (isEditMode) id else 0,
            etName.text.toString().trim(),
            etContact.text.toString().trim(),
            etEmail.text.toString().trim(),
            etPhone.text.toString().trim(),
            etAddress.text.toString().trim(),
            if (isEditMode) currentPhotoPath else null
        )

        if (!isEditMode) {
            providerViewModel.saveProvider(provider) { success ->
                if (success) {
                    Toast.makeText(this, getString(R.string.msg_provider_saved), Toast.LENGTH_LONG).show()
                    cleanScreen()
                }
            }
        } else {
            providerViewModel.updateProvider(provider) { success ->
                if (success) {
                    Toast.makeText(this, getString(R.string.msg_provider_updated), Toast.LENGTH_LONG).show()
                    cleanScreen()
                } else {
                    Toast.makeText(this, getString(R.string.msg_provider_not_found), Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun deleteProvider() {
        val id = etId.text.toString().trim().toIntOrNull() ?: 0
        if (id <= 0) return

        providerViewModel.removeProvider(id) { success ->
            if (success) {
                Toast.makeText(this, getString(R.string.msg_provider_deleted), Toast.LENGTH_LONG).show()
                cleanScreen()
            }
        }
    }
}
