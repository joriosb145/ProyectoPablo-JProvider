package cr.ac.utn.jprovider.util

import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import cr.ac.utn.jprovider.R

const val EXTRA_MESSAGE_ID = "cr.ac.utn.jprovider.Id"
const val ORDER_STATUS_PENDING = "PENDING"
const val ORDER_STATUS_RECEIVED = "RECEIVED"
const val ORDER_STATUS_CANCELLED = "CANCELLED"

class util {
    companion object {
        fun OpenActivity(
            context: Context,
            classActivity: Class<*>,
            extraName: String = "",
            value: String? = null
        ) {
            val objIntent = Intent(context, classActivity).apply { putExtra(extraName, value) }
            context.startActivity(objIntent)
        }

        fun showDialogCondition(context: Context, questionText: String, callback: () -> Unit) {
            val dialogBuilder = AlertDialog.Builder(context)
            dialogBuilder.setMessage(questionText)
                .setCancelable(false)
                .setPositiveButton(context.getString(R.string.dialog_yes)) { _, _ -> callback() }
                .setNegativeButton(context.getString(R.string.dialog_no)) { dialog, _ -> dialog.cancel() }

            val alert = dialogBuilder.create()
            alert.setTitle(context.getString(R.string.dialog_title))
            alert.show()
        }
    }
}
