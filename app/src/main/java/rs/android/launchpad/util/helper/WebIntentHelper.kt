package rs.android.launchpad.util.helper


import android.content.Context
import android.content.Intent
import android.net.Uri

class WebIntentHelper {
    companion object {
        fun openWebPage(context: Context, url: String) {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            context.startActivity(intent)
        }
    }
}