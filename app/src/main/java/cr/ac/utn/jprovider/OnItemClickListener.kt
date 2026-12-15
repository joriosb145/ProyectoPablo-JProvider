package cr.ac.utn.jprovider

import cr.ac.utn.jprovider.domain.model.Provider

interface OnItemClickListener {
    fun onEditClick(provider: Provider)
    fun onPhotoClick(provider: Provider)
    fun onDeleteClick(provider: Provider)
    fun onSendRequestClick(provider: Provider)
}
