package app.orbithome

import android.app.Activity
import android.app.role.RoleManager
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.drawable.Drawable
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.util.Base64
import android.view.View
import android.webkit.JavascriptInterface
import android.webkit.WebView
import android.webkit.WebViewClient
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream

/**
 * Orbit Home: a tiny, ad-free home launcher.
 * The whole UI is a WebView showing assets/index.html (a 3D sphere of apps).
 * No internet permission is requested, so the app cannot load ads or send data anywhere.
 */
class MainActivity : Activity() {

    private lateinit var web: WebView
    @Volatile private var cached: String? = null

    private val pkgReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            cached = null
            web.post { web.evaluateJavascript("window.reloadApps && reloadApps()", null) }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Let the phone's own wallpaper show through the transparent page.
        window.decorView.systemUiVisibility =
            View.SYSTEM_UI_FLAG_LAYOUT_STABLE or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
        window.statusBarColor = Color.TRANSPARENT

        web = WebView(this)
        web.setBackgroundColor(Color.TRANSPARENT)
        web.isLongClickable = false
        web.isVerticalScrollBarEnabled = false
        web.isHorizontalScrollBarEnabled = false
        web.settings.javaScriptEnabled = true
        web.settings.domStorageEnabled = true         // remembers the sphere-size slider
        web.settings.allowFileAccess = true          // needed for file:///android_asset
        web.settings.allowContentAccess = false
        web.addJavascriptInterface(Bridge(), "Android")
        web.webViewClient = WebViewClient()
        setContentView(web)
        web.loadUrl("file:///android_asset/index.html")

        val f = IntentFilter().apply {
            addAction(Intent.ACTION_PACKAGE_ADDED)
            addAction(Intent.ACTION_PACKAGE_REMOVED)
            addDataScheme("package")
        }
        registerReceiver(pkgReceiver, f)
    }

    override fun onResume() {
        super.onResume()
        // Re-check whether we are the default home app (hides/shows the banner).
        web.evaluateJavascript("window.checkDefault && checkDefault()", null)
    }

    private fun amDefaultHome(): Boolean {
        val i = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
        val ri = packageManager.resolveActivity(i, PackageManager.MATCH_DEFAULT_ONLY)
        return ri?.activityInfo?.packageName == packageName
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        // Home button pressed while already home: close any open overlay.
        web.evaluateJavascript("window.goHome && goHome()", null)
    }

    @Deprecated("Launchers do nothing on Back; we only close the overlay.")
    override fun onBackPressed() {
        web.evaluateJavascript("window.onBack && onBack()", null)
    }

    override fun onDestroy() {
        try { unregisterReceiver(pkgReceiver) } catch (_: Exception) {}
        super.onDestroy()
    }

    inner class Bridge {

        @JavascriptInterface
        fun getApps(): String {
            cached?.let { return it }
            val pm = packageManager
            val query = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
            val rows = ArrayList<JSONObject>()
            val seen = HashSet<String>()
            for (ri in pm.queryIntentActivities(query, 0)) {
                val pkg = ri.activityInfo.packageName
                val cls = ri.activityInfo.name
                if (pkg == packageName) continue
                val id = "$pkg/$cls"
                if (!seen.add(id)) continue
                val o = JSONObject()
                o.put("id", id)
                o.put("label", ri.loadLabel(pm).toString())
                o.put("icon", iconToDataUrl(ri.loadIcon(pm)))
                rows.add(o)
            }
            rows.sortBy { it.getString("label").lowercase() }
            val arr = JSONArray()
            rows.forEach { arr.put(it) }
            val s = arr.toString()
            cached = s
            return s
        }

        @JavascriptInterface
        fun getFavs(): String =
            getSharedPreferences("orbit", MODE_PRIVATE).getString("favs", "") ?: ""

        @JavascriptInterface
        fun setFavs(json: String) {
            getSharedPreferences("orbit", MODE_PRIVATE).edit().putString("favs", json).apply()
        }

        @JavascriptInterface
        fun isDefault(): Boolean = amDefaultHome()

        /** Asks Android to make Orbit Home the default home app. */
        @JavascriptInterface
        fun makeDefault() {
            runOnUiThread {
                try {
                    if (Build.VERSION.SDK_INT >= 29) {
                        val rm = getSystemService(RoleManager::class.java)
                        if (rm != null && rm.isRoleAvailable(RoleManager.ROLE_HOME) &&
                            !rm.isRoleHeld(RoleManager.ROLE_HOME)
                        ) {
                            startActivityForResult(rm.createRequestRoleIntent(RoleManager.ROLE_HOME), 42)
                            return@runOnUiThread
                        }
                    }
                    startActivity(Intent(Settings.ACTION_HOME_SETTINGS))
                } catch (_: Exception) {
                    try {
                        startActivity(Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS))
                    } catch (_: Exception) {
                    }
                }
            }
        }

        @JavascriptInterface
        fun launch(id: String) {
            runOnUiThread {
                try {
                    val parts = id.split("/", limit = 2)
                    val i = Intent(Intent.ACTION_MAIN)
                        .addCategory(Intent.CATEGORY_LAUNCHER)
                        .setComponent(ComponentName(parts[0], parts[1]))
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
                    startActivity(i)
                } catch (_: Exception) {
                    // app was removed or cannot be opened; ignore
                }
            }
        }
    }

    private fun iconToDataUrl(d: Drawable): String {
        val size = 80
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        d.setBounds(0, 0, size, size)
        d.draw(c)
        val bos = ByteArrayOutputStream()
        bmp.compress(Bitmap.CompressFormat.PNG, 100, bos)
        bmp.recycle()
        return "data:image/png;base64," + Base64.encodeToString(bos.toByteArray(), Base64.NO_WRAP)
    }
}
