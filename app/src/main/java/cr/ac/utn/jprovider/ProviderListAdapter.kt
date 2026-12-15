package cr.ac.utn.jprovider

import android.graphics.BitmapFactory
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import cr.ac.utn.jprovider.domain.model.Provider

class ProviderListAdapter(
    private var providers: List<Provider>,
    val itemClickListener: OnItemClickListener
) : RecyclerView.Adapter<ProviderViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProviderViewHolder {
        val itemView = LayoutInflater.from(parent.context)
            .inflate(R.layout.activity_provider_item, parent, false)
        return ProviderViewHolder(itemView)
    }

    override fun onBindViewHolder(holder: ProviderViewHolder, position: Int) {
        val item = providers[position]
        holder.bind(item, itemClickListener)
    }

    override fun getItemCount(): Int {
        return providers.size
    }

    fun updateProviders(newProviders: List<Provider>) {
        this.providers = newProviders
        notifyDataSetChanged()
    }
}

class ProviderViewHolder(view: View) : RecyclerView.ViewHolder(view) {
    val imgPhoto: ImageView = view.findViewById(R.id.imgPhoto_item)
    val tvName: TextView = view.findViewById(R.id.tvName_item)
    val tvEmail: TextView = view.findViewById(R.id.tvEmail_item)
    val btnEdit: Button = view.findViewById(R.id.btnEdit_item)
    val btnPhoto: Button = view.findViewById(R.id.btnPhoto_item)
    val btnDelete: Button = view.findViewById(R.id.btnDelete_item)
    val btnSendRequest: Button = view.findViewById(R.id.btnSendRequest_item)

    fun bind(provider: Provider, itemClickListener: OnItemClickListener) {
        tvName.text = provider.name
        tvEmail.text = provider.email
        if (provider.photoPath != null) {
            imgPhoto.setImageBitmap(BitmapFactory.decodeFile(provider.photoPath))
        } else {
            imgPhoto.setImageResource(android.R.drawable.ic_menu_camera)
        }
        btnEdit.setOnClickListener {
            itemClickListener.onEditClick(provider)
        }
        btnPhoto.setOnClickListener {
            itemClickListener.onPhotoClick(provider)
        }
        btnDelete.setOnClickListener {
            itemClickListener.onDeleteClick(provider)
        }
        btnSendRequest.setOnClickListener {
            itemClickListener.onSendRequestClick(provider)
        }
    }
}
