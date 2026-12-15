package cr.ac.utn.jprovider

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageButton
import android.widget.TextView
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import cr.ac.utn.jprovider.domain.model.OrderRequest
import cr.ac.utn.jprovider.util.ORDER_STATUS_CANCELLED
import cr.ac.utn.jprovider.util.ORDER_STATUS_PENDING
import cr.ac.utn.jprovider.util.ORDER_STATUS_RECEIVED

interface OnOrderClickListener {
    fun onCompleteClick(orderRequest: OrderRequest)
    fun onCancelOrderClick(orderRequest: OrderRequest)
}

class OrderListAdapter(
    private var orders: List<OrderRequest>,
    private var providerNames: Map<Int, String>,
    val orderClickListener: OnOrderClickListener
) : RecyclerView.Adapter<OrderViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrderViewHolder {
        val itemView = LayoutInflater.from(parent.context)
            .inflate(R.layout.activity_order_item, parent, false)
        return OrderViewHolder(itemView)
    }

    override fun onBindViewHolder(holder: OrderViewHolder, position: Int) {
        val item = orders[position]
        holder.bind(item, providerNames[item.providerId] ?: "", orderClickListener)
    }

    override fun getItemCount(): Int {
        return orders.size
    }

    fun updateOrders(newOrders: List<OrderRequest>) {
        this.orders = newOrders
        notifyDataSetChanged()
    }

    fun updateProviderNames(newProviderNames: Map<Int, String>) {
        this.providerNames = newProviderNames
        notifyDataSetChanged()
    }
}

class OrderViewHolder(view: View) : RecyclerView.ViewHolder(view) {
    val tvSubject: TextView = view.findViewById(R.id.tvSubject_orderitem)
    val tvProvider: TextView = view.findViewById(R.id.tvProvider_orderitem)
    val tvDueDate: TextView = view.findViewById(R.id.tvDueDate_orderitem)
    val tvAttachment: TextView = view.findViewById(R.id.tvAttachment_orderitem)
    val tvStatus: TextView = view.findViewById(R.id.tvStatus_orderitem)
    val btnComplete: Button = view.findViewById(R.id.btnComplete_orderitem)
    val btnCancel: ImageButton = view.findViewById(R.id.btnCancel_orderitem)

    fun bind(orderRequest: OrderRequest, providerName: String, orderClickListener: OnOrderClickListener) {
        val context = itemView.context
        tvSubject.text = orderRequest.subject
        tvProvider.text = context.getString(R.string.orders_label_provider, providerName)
        tvDueDate.text = context.getString(R.string.orders_label_dueDate, orderRequest.dueDate)
        tvAttachment.text = context.getString(R.string.orders_label_attachment, orderRequest.attachmentName)

        val statusText = when (orderRequest.status) {
            ORDER_STATUS_RECEIVED -> context.getString(R.string.orders_tab_received)
            ORDER_STATUS_CANCELLED -> context.getString(R.string.orders_tab_cancelled)
            else -> context.getString(R.string.orders_tab_pending)
        }
        tvStatus.text = context.getString(R.string.orders_label_status, statusText)

        val isPending = orderRequest.status == ORDER_STATUS_PENDING
        btnComplete.isVisible = isPending
        btnCancel.isVisible = isPending

        btnComplete.setOnClickListener {
            orderClickListener.onCompleteClick(orderRequest)
        }
        btnCancel.setOnClickListener {
            orderClickListener.onCancelOrderClick(orderRequest)
        }
    }
}
