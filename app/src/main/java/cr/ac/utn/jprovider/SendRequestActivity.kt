package cr.ac.utn.jprovider

import android.app.DatePickerDialog
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.view.View
import android.widget.Button
import android.widget.DatePicker
import android.widget.EditText
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import cr.ac.utn.jprovider.domain.model.OrderRequest
import cr.ac.utn.jprovider.util.EXTRA_MESSAGE_ID
import cr.ac.utn.jprovider.viewmodel.OrderRequestViewModel
import cr.ac.utn.jprovider.viewmodel.ProviderViewModel
import kotlinx.coroutines.launch
import java.util.Calendar

class SendRequestActivity : AppCompatActivity(),
    DatePickerDialog.OnDateSetListener {

    private val providerViewModel: ProviderViewModel by viewModels {
        ProviderViewModel.Factory(application)
    }

    private val orderRequestViewModel: OrderRequestViewModel by viewModels {
        OrderRequestViewModel.Factory(application)
    }

    private lateinit var tvProviderName: TextView
    private lateinit var tvProviderContact: TextView
    private lateinit var tvProviderEmail: TextView
    private lateinit var tvProviderPhone: TextView
    private lateinit var tvProviderAddress: TextView
    private lateinit var etSubject: EditText
    private lateinit var tvDueDate: TextView
    private lateinit var etMessage: EditText
    private lateinit var tvAttachmentName: TextView
    private var providerId: Int = 0
    private var dueDay: Int = 0
    private var dueMonth: Int = 0
    private var dueYear: Int = 0
    private var attachmentUri: String = ""

    private val pickFileLauncher = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            attachmentUri = uri.toString()
            tvAttachmentName.text = getFileName(uri)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_sendrequest)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        tvProviderName = findViewById(R.id.tvProviderName_sendrequest)
        tvProviderContact = findViewById(R.id.tvProviderContact_sendrequest)
        tvProviderEmail = findViewById(R.id.tvProviderEmail_sendrequest)
        tvProviderPhone = findViewById(R.id.tvProviderPhone_sendrequest)
        tvProviderAddress = findViewById(R.id.tvProviderAddress_sendrequest)
        etSubject = findViewById(R.id.etSubject_sendrequest)
        tvDueDate = findViewById(R.id.tvDueDate_sendrequest)
        etMessage = findViewById(R.id.etMessage_sendrequest)
        tvAttachmentName = findViewById(R.id.tvAttachmentName_sendrequest)

        val btnDueDate: ImageButton = findViewById(R.id.btnDueDate_sendrequest)
        val btnUpload: Button = findViewById(R.id.btnUpload_sendrequest)
        val btnSend: Button = findViewById(R.id.btnSend_sendrequest)
        val btnCancel: Button = findViewById(R.id.btnCancel_sendrequest)
        val btnClear: Button = findViewById(R.id.btnClear_sendrequest)

        resetDate()

        btnDueDate.setOnClickListener(View.OnClickListener { view ->
            showDatePickerDialog()
        })

        btnUpload.setOnClickListener(View.OnClickListener { view ->
            pickFileLauncher.launch(arrayOf("application/pdf", "image/*"))
        })

        btnSend.setOnClickListener(View.OnClickListener { view ->
            sendRequest()
        })

        btnClear.setOnClickListener(View.OnClickListener { view ->
            cleanScreen()
        })

        btnCancel.setOnClickListener(View.OnClickListener { view ->
            finish()
        })

        providerId = intent.getStringExtra(EXTRA_MESSAGE_ID)?.toIntOrNull() ?: 0
        if (providerId > 0) {
            loadProvider(providerId)
        }
    }

    override fun onDateSet(view: DatePicker?, year: Int, month: Int, dayOfMonth: Int) {
        dueDay = dayOfMonth
        dueMonth = month + 1
        dueYear = year
        tvDueDate.text = getDateFormatString(dayOfMonth, dueMonth, year)
    }

    private fun loadProvider(id: Int) {
        lifecycleScope.launch {
            val provider = providerViewModel.getProviderById(id)
            if (provider != null) {
                tvProviderName.text = provider.name
                tvProviderContact.text = provider.contactPerson
                tvProviderEmail.text = provider.email
                tvProviderPhone.text = provider.phoneNumber
                tvProviderAddress.text = provider.address
            }
        }
    }

    private fun resetDate() {
        val calendar = Calendar.getInstance()
        dueYear = calendar.get(Calendar.YEAR)
        dueMonth = calendar.get(Calendar.MONTH) + 1
        dueDay = calendar.get(Calendar.DAY_OF_MONTH)
    }

    private fun showDatePickerDialog() {
        val datePickerDialog = DatePickerDialog(this, this, dueYear, dueMonth - 1, dueDay)
        datePickerDialog.show()
    }

    private fun getDateFormatString(dayOfMonth: Int, monthValue: Int, yearValue: Int): String {
        return "${if (dayOfMonth < 10) "0" else ""}$dayOfMonth/${if (monthValue < 10) "0" else ""}$monthValue/$yearValue"
    }

    private fun getFileName(uri: Uri): String {
        var name = ""
        val cursor = contentResolver.query(uri, null, null, null, null)
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (index >= 0) {
                    name = cursor.getString(index)
                }
            }
            cursor.close()
        }
        return name
    }

    private fun cleanScreen() {
        resetDate()
        etSubject.setText("")
        tvDueDate.text = ""
        etMessage.setText("")
        tvAttachmentName.text = ""
        attachmentUri = ""
    }

    private fun isValidationData(): Boolean {
        return providerId > 0
                && etSubject.text.toString().trim().isNotBlank()
                && tvDueDate.text.toString().trim().isNotBlank()
    }

    private fun sendRequest() {
        if (!isValidationData()) {
            Toast.makeText(this, getString(R.string.msg_required_fields), Toast.LENGTH_LONG).show()
            return
        }

        if (attachmentUri.isBlank()) {
            Toast.makeText(this, getString(R.string.msg_attachment_required), Toast.LENGTH_LONG).show()
            return
        }

        val orderRequest = OrderRequest(
            providerId = providerId,
            subject = etSubject.text.toString().trim(),
            dueDate = tvDueDate.text.toString(),
            message = etMessage.text.toString().trim(),
            attachmentName = tvAttachmentName.text.toString(),
            attachmentUri = attachmentUri
        )

        orderRequestViewModel.saveOrderRequest(orderRequest) { success ->
            if (success) {
                Toast.makeText(this, getString(R.string.msg_request_sent), Toast.LENGTH_LONG).show()
                finish()
            }
        }
    }
}
