package cr.ac.utn.jprovider

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import cr.ac.utn.jprovider.domain.model.OrderRequest
import cr.ac.utn.jprovider.util.ORDER_STATUS_CANCELLED
import cr.ac.utn.jprovider.util.ORDER_STATUS_PENDING
import cr.ac.utn.jprovider.util.ORDER_STATUS_RECEIVED
import cr.ac.utn.jprovider.util.util
import cr.ac.utn.jprovider.viewmodel.OrderRequestViewModel
import cr.ac.utn.jprovider.viewmodel.ProviderViewModel
import kotlinx.coroutines.launch

class OrdersActivity : AppCompatActivity(), OnOrderClickListener {

    private val orderRequestViewModel: OrderRequestViewModel by viewModels {
        OrderRequestViewModel.Factory(application)
    }

    private val providerViewModel: ProviderViewModel by viewModels {
        ProviderViewModel.Factory(application)
    }

    private lateinit var orderAdapter: OrderListAdapter
    private lateinit var tvEmpty: TextView
    private lateinit var btnPending: Button
    private lateinit var btnReceived: Button
    private lateinit var btnCancelled: Button
    private var allOrders: List<OrderRequest> = emptyList()
    private var selectedStatus: String = ORDER_STATUS_PENDING

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_orders)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        tvEmpty = findViewById(R.id.tvEmpty_orders)
        btnPending = findViewById(R.id.btnPending_orders)
        btnReceived = findViewById(R.id.btnReceived_orders)
        btnCancelled = findViewById(R.id.btnCancelled_orders)
        val btnBack: Button = findViewById(R.id.btnBack_orders)

        btnPending.setOnClickListener(View.OnClickListener { view ->
            selectStatus(ORDER_STATUS_PENDING)
        })

        btnReceived.setOnClickListener(View.OnClickListener { view ->
            selectStatus(ORDER_STATUS_RECEIVED)
        })

        btnCancelled.setOnClickListener(View.OnClickListener { view ->
            selectStatus(ORDER_STATUS_CANCELLED)
        })

        btnBack.setOnClickListener(View.OnClickListener { view ->
            finish()
        })

        val recycler = findViewById<RecyclerView>(R.id.rvOrders_orders)
        orderAdapter = OrderListAdapter(emptyList(), emptyMap(), this)
        recycler.layoutManager = LinearLayoutManager(applicationContext)
        recycler.adapter = orderAdapter

        selectStatus(ORDER_STATUS_PENDING)

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                orderRequestViewModel.orderRequests.collect { orders ->
                    allOrders = orders
                    filterOrders()
                }
            }
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                providerViewModel.providers.collect { providers ->
                    orderAdapter.updateProviderNames(providers.associate { it.id to it.name })
                }
            }
        }
    }

    private fun selectStatus(status: String) {
        selectedStatus = status
        btnPending.alpha = if (status == ORDER_STATUS_PENDING) 1f else 0.5f
        btnReceived.alpha = if (status == ORDER_STATUS_RECEIVED) 1f else 0.5f
        btnCancelled.alpha = if (status == ORDER_STATUS_CANCELLED) 1f else 0.5f
        filterOrders()
    }

    private fun filterOrders() {
        val orders = allOrders.filter { it.status == selectedStatus }
        orderAdapter.updateOrders(orders)
        tvEmpty.isVisible = orders.isEmpty()
    }

    override fun onCompleteClick(orderRequest: OrderRequest) {
        util.showDialogCondition(this, getString(R.string.dialog_complete_question)) {
            orderRequestViewModel.changeStatus(orderRequest.id, ORDER_STATUS_RECEIVED) { success ->
                if (success) {
                    Toast.makeText(this, getString(R.string.msg_order_completed), Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    override fun onCancelOrderClick(orderRequest: OrderRequest) {
        util.showDialogCondition(this, getString(R.string.dialog_cancel_order_question)) {
            orderRequestViewModel.changeStatus(orderRequest.id, ORDER_STATUS_CANCELLED) { success ->
                if (success) {
                    Toast.makeText(this, getString(R.string.msg_order_cancelled), Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}
