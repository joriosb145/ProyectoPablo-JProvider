package cr.ac.utn.jprovider

import android.app.AlertDialog
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.addTextChangedListener
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import cr.ac.utn.jprovider.domain.model.Provider
import cr.ac.utn.jprovider.util.EXTRA_MESSAGE_ID
import cr.ac.utn.jprovider.util.ORDER_STATUS_PENDING
import cr.ac.utn.jprovider.util.util
import cr.ac.utn.jprovider.viewmodel.OrderRequestViewModel
import cr.ac.utn.jprovider.viewmodel.ProviderViewModel
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream

class ProvidersActivity : AppCompatActivity(), OnItemClickListener {

    private val providerViewModel: ProviderViewModel by viewModels {
        ProviderViewModel.Factory(application)
    }

    private val orderRequestViewModel: OrderRequestViewModel by viewModels {
        OrderRequestViewModel.Factory(application)
    }

    private lateinit var providerAdapter: ProviderListAdapter
    private lateinit var etSearch: EditText
    private var allProviders: List<Provider> = emptyList()
    private var selectedProvider: Provider? = null

    private val takePhotoLauncher = registerForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap ->
        val provider = selectedProvider
        if (bitmap != null && provider != null) {
            val photoPath = savePhoto(bitmap, provider.id)
            providerViewModel.updateProvider(provider.copy(photoPath = photoPath)) { success ->
                if (success) {
                    Toast.makeText(this, getString(R.string.msg_photo_saved), Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private val pickPhotoLauncher = registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        val provider = selectedProvider
        if (uri != null && provider != null) {
            val input = contentResolver.openInputStream(uri)
            val bitmap = BitmapFactory.decodeStream(input)
            input?.close()
            if (bitmap != null) {
                val smallBitmap = Bitmap.createScaledBitmap(bitmap, 300, 300 * bitmap.height / bitmap.width, true)
                val photoPath = savePhoto(smallBitmap, provider.id)
                providerViewModel.updateProvider(provider.copy(photoPath = photoPath)) { success ->
                    if (success) {
                        Toast.makeText(this, getString(R.string.msg_photo_saved), Toast.LENGTH_LONG).show()
                    }
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_providers)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        etSearch = findViewById(R.id.etSearch_providers)
        val btnSearch: ImageButton = findViewById(R.id.btnSearch_providers)
        val btnAdd: Button = findViewById(R.id.btnAdd_providers)
        val btnOrders: Button = findViewById(R.id.btnOrders_providers)

        btnAdd.setOnClickListener(View.OnClickListener { view ->
            util.OpenActivity(this, AddProviderActivity::class.java)
        })

        btnOrders.setOnClickListener(View.OnClickListener { view ->
            util.OpenActivity(this, OrdersActivity::class.java)
        })

        btnSearch.setOnClickListener(View.OnClickListener { view ->
            filterProviders()
        })

        etSearch.addTextChangedListener { text ->
            filterProviders()
        }

        val recycler = findViewById<RecyclerView>(R.id.rvProviders_providers)
        providerAdapter = ProviderListAdapter(emptyList(), this)
        recycler.layoutManager = LinearLayoutManager(applicationContext)
        recycler.adapter = providerAdapter

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                providerViewModel.providers.collect { providers ->
                    allProviders = providers
                    filterProviders()
                }
            }
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                orderRequestViewModel.orderRequests.collect { orders ->
                    btnOrders.text = getString(R.string.providers_btn_orders, orders.count { it.status == ORDER_STATUS_PENDING })
                }
            }
        }
    }

    private fun filterProviders() {
        val text = etSearch.text.toString().trim()
        if (text.isBlank()) {
            providerAdapter.updateProviders(allProviders)
        } else {
            providerAdapter.updateProviders(allProviders.filter { it.name.contains(text, ignoreCase = true) })
        }
    }

    override fun onEditClick(provider: Provider) {
        util.OpenActivity(this, AddProviderActivity::class.java, EXTRA_MESSAGE_ID, provider.id.toString())
    }

    override fun onPhotoClick(provider: Provider) {
        selectedProvider = provider
        val options = arrayOf(getString(R.string.photo_option_camera), getString(R.string.photo_option_gallery))
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.photo_dialog_title))
            .setItems(options) { _, which ->
                if (which == 0) {
                    takePhotoLauncher.launch(null)
                } else {
                    pickPhotoLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                }
            }
            .show()
    }

    override fun onDeleteClick(provider: Provider) {
        util.showDialogCondition(this, getString(R.string.dialog_delete_question)) {
            providerViewModel.removeProvider(provider.id) { success ->
                if (success) {
                    Toast.makeText(this, getString(R.string.msg_provider_deleted), Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    override fun onSendRequestClick(provider: Provider) {
        util.OpenActivity(this, SendRequestActivity::class.java, EXTRA_MESSAGE_ID, provider.id.toString())
    }

    private fun savePhoto(bitmap: Bitmap, providerId: Int): String {
        val file = File(filesDir, "provider_$providerId.jpg")
        val output = FileOutputStream(file)
        bitmap.compress(Bitmap.CompressFormat.JPEG, 90, output)
        output.close()
        return file.absolutePath
    }
}
