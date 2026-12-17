package com.cybersabvpn.sabdevz.activities

import android.annotation.SuppressLint
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.ServiceConnection
import android.content.SharedPreferences
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.os.IBinder
import android.os.StrictMode
import android.os.StrictMode.ThreadPolicy
import android.util.Log
import android.view.View
import androidx.activity.viewModels
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.lifecycleScope
import com.cybersabvpn.sabdevz.MainApplication
import com.cybersabvpn.sabdevz.R
import com.cybersabvpn.sabdevz.config.ConfigDataBase
import com.cybersabvpn.sabdevz.config.ConfigUtil
import com.cybersabvpn.sabdevz.config.SettingsConstants
import com.cybersabvpn.sabdevz.config.SettingsConstants.PASSWORD_KEY
import com.cybersabvpn.sabdevz.config.SettingsConstants.SERVER_POSITION
import com.cybersabvpn.sabdevz.config.SettingsConstants.USERNAME_KEY
import com.cybersabvpn.sabdevz.connectivity.DeviceStateReceiver
import com.cybersabvpn.sabdevz.connectivity.deviceRebootReceiver
import com.cybersabvpn.sabdevz.logger.hLogStatus
import com.cybersabvpn.sabdevz.service.SabrinaService
import com.cybersabvpn.sabdevz.service.SabrinaService.InjectorListener
import com.cybersabvpn.sabdevz.service.SabrinaService.MyBinder
import com.cybersabvpn.sabdevz.service.OpenVPNService
import com.cybersabvpn.sabdevz.service.OpenVPNService.ConnectionStats
import com.cybersabvpn.sabdevz.service.OpenVPNService.EventMsg
import com.cybersabvpn.sabdevz.service.OpenVPNService.LogMsg
import com.cybersabvpn.sabdevz.service.OpenVPNService.ProfileList
import com.cybersabvpn.sabdevz.utils.PrefUtil
import com.cybersabvpn.sabdevz.utils.c_01
import com.cybersabvpn.sabdevz.utils.util
import com.cybersabvpn.sabdevz.utils.util.showToastGreen
import com.cybersabvpn.sabdevz.utils.util.showToastRed
import com.cybersabvpn.sabdevz.view.StatisticGraphData
import com.cybersabvpn.sabdevz.view.StatisticGraphData.DataTransferStats
import com.v2ray.ang.AppConfig
import com.v2ray.ang.extension.toast
import com.v2ray.ang.extension.toastError
import com.v2ray.ang.handler.AngConfigManager
import com.v2ray.ang.handler.MigrateManager
import com.v2ray.ang.handler.MmkvManager
import com.v2ray.ang.handler.SpeedtestManager
import com.v2ray.ang.util.MessageUtil
import com.v2ray.ang.viewmodel.MainViewModel
import com.v2ray.ang.viewmodel.SettingsViewModel
import io.michaelrocks.paranoid.Obfuscate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import java.io.IOException
import java.util.Calendar
import java.util.Objects
import java.util.Random


@Obfuscate
abstract class OpenVPNClientBase : AppCompatActivity(), SettingsConstants, InjectorListener,
    OpenVPNService.EventReceiver {
    private val mainViewModel: MainViewModel by viewModels()
    private val settingsViewModel: SettingsViewModel by viewModels()
    protected var pref: SharedPreferences? = null
    protected var editor: SharedPreferences.Editor? = null
    protected var dPrefs: SharedPreferences? = null
    protected var dEditor: SharedPreferences.Editor? = null
    private var injector: SabrinaService? = null
    protected var config: ConfigUtil? = null
    private var mBoundService: OpenVPNService? = null
    protected var serverData: ConfigDataBase? = null
    protected var networkData: ConfigDataBase? = null
    protected var upDateBytes: DataTransferStats? = null
    val isRunning by lazy { MutableLiveData<Boolean>() }
    val updateTestResultAction by lazy { MutableLiveData<String>() }
    private var mDeviceRebootReceiver: deviceRebootReceiver? = null
    private var mDeviceStateReceiver: DeviceStateReceiver? = null
    var ping = ""
    private val mConnection: ServiceConnection = object : ServiceConnection {
        override fun onServiceConnected(className: ComponentName, service: IBinder) {
            this@OpenVPNClientBase.mBoundService = (service as OpenVPNService.LocalBinder).service
            Log.d(TAG, "CLIBASE: onServiceConnected: $mBoundService")
            mBoundService!!.client_attach(this@OpenVPNClientBase)
            this@OpenVPNClientBase.post_bind()
        }

        override fun onServiceDisconnected(className: ComponentName) {
            Log.d(TAG, "CLIBASE: onServiceDisconnected")
            this@OpenVPNClientBase.mBoundService = null
        }
    }
    private val mInjectorConnection: ServiceConnection = object : ServiceConnection {
        override fun onServiceConnected(p1: ComponentName, p2: IBinder) {
            injector = (p2 as MyBinder).service
            injector!!.setInjectorListener(this@OpenVPNClientBase)
        }

        override fun onServiceDisconnected(p1: ComponentName) {
            injector = null
        }
    }


    public override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val builder = ThreadPolicy.Builder()
        StrictMode.setThreadPolicy(builder.permitAll().build())
        pref = MainApplication.getPrivateSharedPreferences()
        editor = pref!!.edit()
        dPrefs = MainApplication.getDefaultSharedPreferences()
        dEditor = dPrefs!!.edit()
        config = ConfigUtil.getInstance(this@OpenVPNClientBase)
        serverData = ConfigDataBase(this@OpenVPNClientBase, "mServerData")
        networkData = ConfigDataBase(this@OpenVPNClientBase, "mNetwrokData")
        upDateBytes = StatisticGraphData.getStatisticData().dataTransferStats
    }

    private fun d(str: String?): String {
        if (str == null || str.isEmpty()) return ""
        val dec = c_01.decrypt(str)
        return if (dec == null || dec.isEmpty()) str else dec
    }

    protected fun doBindService() {
        bindService(
            Intent(this, OpenVPNService::class.java).setAction(OpenVPNService.ACTION_BIND),
            this.mConnection,
            BIND_AUTO_CREATE
        )
        bindService(Intent(this, SabrinaService::class.java), mInjectorConnection, BIND_AUTO_CREATE)
        register_connectivity_receiver()
    }

    protected fun doUnbindService() {
        Log.d(TAG, "CLIBASE: doUnbindService")
        if (this.mBoundService != null) {
            unbindService(this.mConnection)
            this.mBoundService = null
        }
        if (injector != null) {
            unbindService(mInjectorConnection)
            injector = null
        }
        unregister_connectivity_receiver()
    }

    override fun startOpenVPN() {
        // TODO: Implement this method
    }

    protected fun get_connection_stats(): ConnectionStats? {
        if (this.mBoundService != null) {
            return mBoundService!!._connection_stats
        }
        return null
    }

    @RequiresApi(Build.VERSION_CODES.P)
    @SuppressLint("DefaultLocale")
    protected fun get_gui_version(name: String): String {
        var versionName = "2.9"
        var versionCode = 29
        try {
            val pi = packageManager.getPackageInfo(packageName, 0)
            versionName = pi.versionName.toString()
            versionCode = pi.longVersionCode.toInt()
        } catch (e: java.lang.Exception) {
            addlogInfo("cannot obtain version info: $e")
        }
        return String.format("%s %s-%d", name, versionName, versionCode)
    }


    protected fun submitConnectIntent(
        profile_name: String,
        server: String?,
        vpn_proto: String?,
        ipv6: String?,
        conn_timeout: String?,
        username: String?,
        password: String?,
        cache_password: Boolean,
        pk_password: String?,
        response: String?,
        epki_alias: String?,
        compression_mode: String?,
        proxy_name: String?,
        proxy_username: String?,
        proxy_password: String?,
        proxy_allow_creds_dialog: Boolean,
        gui_version: String?
    ) {
        val prefix = OpenVPNService.INTENT_PREFIX
        val intent =
            Intent(this, OpenVPNService::class.java).setAction(OpenVPNService.ACTION_CONNECT)
                .putExtra("$prefix.PROFILE", profile_name)
                .putExtra("$prefix.GUI_VERSION", gui_version)
                .putExtra("$prefix.PROXY_NAME", proxy_name)
                .putExtra("$prefix.PROXY_USERNAME", proxy_username)
                .putExtra("$prefix.PROXY_PASSWORD", proxy_password)
                .putExtra("$prefix.PROXY_ALLOW_CREDS_DIALOG", proxy_allow_creds_dialog)
                .putExtra("$prefix.SERVER", server)
                .putExtra("$prefix.PROTO", vpn_proto)
                .putExtra("$prefix.IPv6", ipv6)
                .putExtra("$prefix.CONN_TIMEOUT", conn_timeout)
                .putExtra("$prefix.USERNAME", username)
                .putExtra("$prefix.PASSWORD", password)
                .putExtra("$prefix.CACHE_PASSWORD", cache_password)
                .putExtra("$prefix.PK_PASSWORD", pk_password)
                .putExtra("$prefix.RESPONSE", response).putExtra("$prefix.EPKI_ALIAS", epki_alias)
                .putExtra("$prefix.COMPRESSION_MODE", compression_mode)
        if (this.mBoundService != null) {
            mBoundService!!.client_attach(this)
        }
        startService(intent)
        Log.d(TAG, "CLI: submitConnectIntent: $profile_name")
    }

    protected fun submitDisconnectIntent() {
        startService(
            Intent(this@OpenVPNClientBase, SabrinaService::class.java).setAction(
                SabrinaService.STOP_SERVICE
            ).putExtra("stateSTOP_SERVICE", resString(R.string.state_disconnected))
        )
    }

    protected fun submitReloadProfileIntent(profile_content: String) {
        val prefix = OpenVPNService.INTENT_PREFIX
        startService(
            Intent(this@OpenVPNClientBase, OpenVPNService::class.java).setAction(
                OpenVPNService.ACTION_REFRESH_PROFILE
            ).putExtra("$prefix.CONTENT", profile_content)
        )
    }

    protected fun resolveExternalPkiAlias(prof: OpenVPNService.Profile?, next_action: EpkiPost) {
        if (prof == null || !prof.need_external_pki_alias()) {
            next_action.post_dispatch(null)
        } else {
            next_action.post_dispatch("DISABLE_CLIENT_CERT")
        }
    }

    protected fun addlogInfo(msg: String) {
        hLogStatus.logInfo(msg)
    }

    protected open fun post_bind() {}
    override fun event(ev: EventMsg) {
    }

    override fun log(lm: LogMsg) {
    }

    protected fun resString(res_id: Int): String {
        return resources.getString(res_id)
    }

    interface EpkiPost {
        fun post_dispatch(str: String?)
    }

    protected fun profile_list(): ProfileList? {
        if (this.mBoundService != null) {
            try {
                return mBoundService!!._profile_list
            } catch (_: IOException) {
            }
        }
        return null
    }


    protected fun loadServerArrayDragaPosition(): Boolean {
        try {
            val j1 = JSONArray()
            val j2 = JSONArray()
            val j3 = JSONArray()
            val j4 = JSONArray()
            val j5 = JSONArray()
            val j6 = JSONArray()
            val j7 = JSONArray()
            val j8 = JSONArray()
            val j9 = JSONArray()
            val j10 = JSONArray()
            val jarr = JSONArray(serverData!!.data)
            for (i in 0 until jarr.length()) {
                if (jarr.getJSONObject(i).getInt("serverType") == 0) {
                    j1.put(jarr.getJSONObject(i))
                }
                if (jarr.getJSONObject(i).getInt("serverType") == 4) {
                    j2.put(jarr.getJSONObject(i))
                }
                if (jarr.getJSONObject(i).getInt("serverType") == 1) {
                    j3.put(jarr.getJSONObject(i))
                }
                if (jarr.getJSONObject(i).getInt("serverType") == 2) {
                    j4.put(jarr.getJSONObject(i))
                }
                if (jarr.getJSONObject(i).getInt("serverType") == 3) {
                    if (jarr.getJSONObject(i).getInt("V2rayType") == 0) {
                        j5.put(jarr.getJSONObject(i))
                    }
                }
                if (jarr.getJSONObject(i).getInt("serverType") == 3) {
                    if (jarr.getJSONObject(i).getInt("V2rayType") == 1) {
                        j6.put(jarr.getJSONObject(i))
                    }
                }
                if (jarr.getJSONObject(i).getInt("serverType") == 3) {
                    if (jarr.getJSONObject(i).getInt("V2rayType") == 2) {
                        j7.put(jarr.getJSONObject(i))
                    }
                }

                if (jarr.getJSONObject(i).getInt("serverType") == 3) {
                    if (jarr.getJSONObject(i).getInt("V2rayType") == 3) {
                        j8.put(jarr.getJSONObject(i))
                    }
                }
                if (jarr.getJSONObject(i).getInt("serverType") == 3) {
                    if (jarr.getJSONObject(i).getInt("V2rayType") == 4) {
                        j9.put(jarr.getJSONObject(i))
                    }
                }
                if (jarr.getJSONObject(i).getInt("serverType") == 3) {
                    if (jarr.getJSONObject(i).getInt("V2rayType") == 5) {
                        j10.put(jarr.getJSONObject(i))
                    }
                }

            }
            editor!!.putString(SettingsConstants.SERVER_TYPE_V2RAY, j5.toString()).apply()
            editor!!.putString(SettingsConstants.SERVER_TYPE_CDN_V2RAY, j6.toString()).apply()
            editor!!.putString(SettingsConstants.SERVER_TYPE_SSL_V2RAY, j7.toString()).apply()
            editor!!.putString(SettingsConstants.SERVER_TYPE_PROXY_V2RAY, j8.toString()).apply()
            editor!!.putString(SettingsConstants.SERVER_TYPE_XHTTP_V2RAY, j9.toString()).apply()
            editor!!.putString(SettingsConstants.SERVER_TYPE_WEBSOCKET_V2RAY, j10.toString()).apply()
            editor!!.putString(SettingsConstants.SERVER_TYPE_DNS, j4.toString()).apply()
            editor!!.putString(SettingsConstants.SERVER_TYPE_SSH, j3.toString()).apply()
            editor!!.putString(SettingsConstants.SERVER_TYPE_UDP_HYSTERIA_V1, j2.toString()).apply()
            editor!!.putString(SettingsConstants.SERVER_TYPE_OVPN, j1.toString()).apply()
            return true
        } catch (e: JSONException) {
            util.showToast("Error-2!", e.message)
            return false
        }
    }

    protected fun serverArrayDragaPosition(): JSONArray {
        try {
            val jar = JSONArray()
            if (pref!!.getInt(SettingsConstants.manual_tunnel_radio_key, 0) == 0) {
                val jarr1 = JSONArray(pref!!.getString(SettingsConstants.SERVER_TYPE_OVPN, "[]"))
                for (i in 0 until jarr1.length()) {
                    if (jarr1.getJSONObject(i).getInt("serverType") == 0) {
                        jar.put(jarr1.getJSONObject(i))
                    }
                }
            } else if (pref!!.getInt(SettingsConstants.manual_tunnel_radio_key, 0) == 2) {
                val jarr2 = JSONArray(pref!!.getString(SettingsConstants.SERVER_TYPE_SSH, "[]"))
                for (i in 0 until jarr2.length()) {
                    if (jarr2.getJSONObject(i).getInt("serverType") == 1) {
                        jar.put(jarr2.getJSONObject(i))
                    }
                }
            } else if (pref!!.getInt(SettingsConstants.manual_tunnel_radio_key, 0) == 3) {
                val jarr3 = JSONArray(pref!!.getString(SettingsConstants.SERVER_TYPE_DNS, "[]"))
                for (i in 0 until jarr3.length()) {
                    if (jarr3.getJSONObject(i).getInt("serverType") == 2) {
                        jar.put(jarr3.getJSONObject(i))
                    }
                }
            } else if (pref!!.getInt(SettingsConstants.manual_tunnel_radio_key, 0) == 1) {
                val jarr4 =
                    JSONArray(pref!!.getString(SettingsConstants.SERVER_TYPE_UDP_HYSTERIA_V1, "[]"))
                for (i in 0 until jarr4.length()) {
                    if (jarr4.getJSONObject(i).getInt("serverType") == 4) {
                        jar.put(jarr4.getJSONObject(i))
                    }
                }
            } else if (pref!!.getInt(SettingsConstants.manual_tunnel_radio_key, 0) == 4) {
                val jarr5 = JSONArray(pref!!.getString(SettingsConstants.SERVER_TYPE_V2RAY, "[]"))
                for (i in 0 until jarr5.length()) {
                    if (jarr5.getJSONObject(i).getInt("serverType") == 3) {
                        if (jarr5.getJSONObject(i).getInt("V2rayType") == 0) {
                            jar.put(jarr5.getJSONObject(i))
                        }
                    }
                }
            } else if (pref!!.getInt(SettingsConstants.manual_tunnel_radio_key, 0) == 5) {
                val jarr6 =
                    JSONArray(pref!!.getString(SettingsConstants.SERVER_TYPE_CDN_V2RAY, "[]"))
                for (i in 0 until jarr6.length()) {
                    if (jarr6.getJSONObject(i).getInt("serverType") == 3) {
                        if (jarr6.getJSONObject(i).getInt("V2rayType") == 1) {
                            jar.put(jarr6.getJSONObject(i))
                        }
                    }
                }
            } else if (pref!!.getInt(SettingsConstants.manual_tunnel_radio_key, 0) == 6) {
                val jarr7 =
                    JSONArray(pref!!.getString(SettingsConstants.SERVER_TYPE_SSL_V2RAY, "[]"))
                for (i in 0 until jarr7.length()) {
                    if (jarr7.getJSONObject(i).getInt("serverType") == 3) {
                        if (jarr7.getJSONObject(i).getInt("V2rayType") == 2) {
                            jar.put(jarr7.getJSONObject(i))
                        }
                    }
                }
            } else if (pref!!.getInt(SettingsConstants.manual_tunnel_radio_key, 0) == 7) {
                val jarr8 = JSONArray(pref!!.getString(SettingsConstants.SERVER_TYPE_PROXY_V2RAY, "[]"))
                for (i in 0 until jarr8.length()) {
                    if (jarr8.getJSONObject(i).getInt("serverType") == 3) {
                        if (jarr8.getJSONObject(i).getInt("V2rayType") == 3) {
                            jar.put(jarr8.getJSONObject(i))
                        }
                    }
                }
            } else if (pref!!.getInt(SettingsConstants.manual_tunnel_radio_key, 0) == 8) {
                val jarr9 =
                    JSONArray(pref!!.getString(SettingsConstants.SERVER_TYPE_XHTTP_V2RAY, "[]"))
                for (i in 0 until jarr9.length()) {
                    if (jarr9.getJSONObject(i).getInt("serverType") == 3) {
                        if (jarr9.getJSONObject(i).getInt("V2rayType") == 4) {
                            jar.put(jarr9.getJSONObject(i))
                        }
                    }
                }
            } else if (pref!!.getInt(SettingsConstants.manual_tunnel_radio_key, 0) == 9) {
                val jarr10 =
                    JSONArray(pref!!.getString(SettingsConstants.SERVER_TYPE_WEBSOCKET_V2RAY, "[]"))
                for (i in 0 until jarr10.length()) {
                    if (jarr10.getJSONObject(i).getInt("serverType") == 3) {
                        if (jarr10.getJSONObject(i).getInt("V2rayType") == 5) {
                            jar.put(jarr10.getJSONObject(i))
                        }
                    }
                }
            }
            if (jar.length() >= 2) {
                editor!!.putBoolean("show_random_layout", true).apply()
            } else {
                editor!!.putBoolean("show_random_layout", false).apply()
            }
            return jar
        } catch (e: JSONException) {
            editor!!.putBoolean("isRandom", false).apply()
            editor!!.putBoolean("show_random_layout", false).apply()
            util.showToast("Error-3!", e.message)
        }
        return JSONArray("[]")
    }

    protected fun addOrEditedServers(): JSONArray {
        try {
            val jar = JSONArray()
            val jar0 = JSONArray()
            val jarr1 = JSONArray(pref!!.getString(SettingsConstants.SERVER_TYPE_OVPN, "[]"))
            val jarr2 = JSONArray(pref!!.getString(SettingsConstants.SERVER_TYPE_SSH, "[]"))
            val jarr3 = JSONArray(pref!!.getString(SettingsConstants.SERVER_TYPE_DNS, "[]"))
            val jarr4 = JSONArray(pref!!.getString(SettingsConstants.SERVER_TYPE_UDP_HYSTERIA_V1, "[]"))
            val jarr5 = JSONArray(pref!!.getString(SettingsConstants.SERVER_TYPE_V2RAY, "[]"))
            val jarr6 = JSONArray(pref!!.getString(SettingsConstants.SERVER_TYPE_CDN_V2RAY, "[]"))
            val jarr7 = JSONArray(pref!!.getString(SettingsConstants.SERVER_TYPE_SSL_V2RAY, "[]"))
            val jarr8 = JSONArray(pref!!.getString(SettingsConstants.SERVER_TYPE_PROXY_V2RAY, "[]"))
            val jarr9 = JSONArray(pref!!.getString(SettingsConstants.SERVER_TYPE_XHTTP_V2RAY, "[]"))
            val jarr10 = JSONArray(pref!!.getString(SettingsConstants.SERVER_TYPE_WEBSOCKET_V2RAY, "[]"))
            for (i in 0 until jarr1.length()) {
                jar.put(jarr1.getJSONObject(i))
            }
            for (i in 0 until jarr2.length()) {
                jar.put(jarr2.getJSONObject(i))
            }
            for (i in 0 until jarr3.length()) {
                jar.put(jarr3.getJSONObject(i))
            }
            for (i in 0 until jarr4.length()) {
                jar.put(jarr4.getJSONObject(i))
            }
            for (i in 0 until jarr5.length()) {
                jar.put(jarr5.getJSONObject(i))
            }
            for (i in 0 until jarr6.length()) {
                jar.put(jarr6.getJSONObject(i))
            }
            for (i in 0 until jarr7.length()) {
                jar.put(jarr7.getJSONObject(i))
            }
            for (i in 0 until jarr8.length()) {
                jar.put(jarr8.getJSONObject(i))
            }
            for (i in 0 until jarr9.length()) {
                jar.put(jarr9.getJSONObject(i))
            }
            for (i in 0 until jarr10.length()) {
                jar.put(jarr10.getJSONObject(i))
            }

            for (i in 0 until jar.length()) {
                if (jar.getJSONObject(i).has("isAddOrEdited") && jar.getJSONObject(i)
                        .getBoolean("isAddOrEdited")
                ) {
                    jar0.put(jar.getJSONObject(i))
                }
            }
            return jar0
        } catch (e: JSONException) {
            util.showToast("Error-4!", e.message)
        }
        return JSONArray("[]")
    }

    protected fun addOrEditedNetwork(): JSONArray {
        try {
            val jar = JSONArray()
            val jar0 = JSONArray()
            val jarr1 = JSONArray(pref!!.getString(SettingsConstants.LOAD_UDP_TWEAKS_KEY, "[]"))
            val jarr2 = JSONArray(pref!!.getString(SettingsConstants.LOAD_DNS_TWEAKS_KEY, "[]"))
            val jarr3 = JSONArray(pref!!.getString(SettingsConstants.LOAD_V2RAY_TWEAKS_KEY, "[]"))
            val jarr5 = JSONArray(pref!!.getString(SettingsConstants.LOAD_V2RAY_CDN_TWEAKS_KEY, "[]"))
            val jarr6 = JSONArray(pref!!.getString(SettingsConstants.LOAD_V2RAY_SSL_TWEAKS_KEY, "[]"))
            val jarr4 = JSONArray(pref!!.getString(SettingsConstants.LOAD_OVPN_SSH_TWEAKS_KEY, "[]"))
            val jarr7 = JSONArray(pref!!.getString(SettingsConstants.LOAD_V2RAY_PROXY_TWEAKS_KEY, "[]"))
            val jarr8 = JSONArray(pref!!.getString(SettingsConstants.LOAD_V2RAY_XHTTP_TWEAKS_KEY, "[]"))
            val jarr9 = JSONArray(pref!!.getString(SettingsConstants.LOAD_V2RAY_WEBSOCKET_TWEAKS_KEY, "[]"))
            for (i in 0 until jarr1.length()) {
                jar.put(jarr1.getJSONObject(i))
            }
            for (i in 0 until jarr2.length()) {
                jar.put(jarr2.getJSONObject(i))
            }
            for (i in 0 until jarr3.length()) {
                jar.put(jarr3.getJSONObject(i))
            }
            for (i in 0 until jarr4.length()) {
                jar.put(jarr4.getJSONObject(i))
            }
            for (i in 0 until jarr5.length()) {
                jar.put(jarr5.getJSONObject(i))
            }
            for (i in 0 until jarr6.length()) {
                jar.put(jarr6.getJSONObject(i))
            }
            for (i in 0 until jarr7.length()) {
                jar.put(jarr7.getJSONObject(i))
            }
            for (i in 0 until jarr8.length()) {
                jar.put(jarr8.getJSONObject(i))
            }
            for (i in 0 until jarr9.length()) {
                jar.put(jarr9.getJSONObject(i))
            }
            for (i in 0 until jar.length()) {
                if (jar.getJSONObject(i).has("isAddOrEdited") && jar.getJSONObject(i)
                        .getBoolean("isAddOrEdited")
                ) {
                    jar0.put(jar.getJSONObject(i))
                }
            }
            return jar0
        } catch (e: JSONException) {
            util.showToast("Error-5!", e.message)
        }
        return JSONArray("[]")
    }

    protected fun loadNetworkArrayDragaPosition(): Boolean {
        try {
            val j1 = JSONArray()
            val jarr = JSONArray(networkData!!.data)
            for (i in 0 until jarr.length()) {
                j1.put(jarr.getJSONObject(i))
            }
            editor!!.putString(SettingsConstants.LOAD_ALL_TWEAKS_KEY, j1.toString()).apply()
            return true
        } catch (e: JSONException) {
            util.showToast("Error-12!", e.message)
            return false
        }
    }


    protected fun networkArrayDragaPosition(): JSONArray {
        try {
            val jar = JSONArray()
            val jarr = JSONArray(pref!!.getString(SettingsConstants.LOAD_ALL_TWEAKS_KEY, "[]"))
            for (i in 0 until jarr.length()) {
                jar.put(jarr.getJSONObject(i))
            }
            // jar = JsonUtils.sort(jar, JsonUtils.getComparator(this, "FLAG", 1))
            return jar
        } catch (e: JSONException) {
            util.showToast("Error-13!", e.message)
        }
        return JSONArray("[]")

    }

    private fun getNetworkType(js: JSONObject): String {
        try {
            if (js.getInt("proto_spin") == 0) {
                return "HTTP"
            } else if (js.getInt("proto_spin") == 1) {
                return "UDP"
            } else if (js.getInt("proto_spin") == 2) {
                return "SLOWDNS"
            } else if (js.getInt("proto_spin") == 3) {
                return "SSL"
            } else if (js.getInt("proto_spin") == 4) {
                return "SSL+PAYLOAD"
            } else if (js.getInt("proto_spin") == 5) {
                return "SSL+PROXY"
            } else if (js.getInt("proto_spin") == 6) {
                return "V2ray/Xray"
            }
        } catch (e: Exception) {
            util.showToast("getNetworkType", e.message)
        }
        return ""
    }

    private fun getTokenHost(sjs: JSONObject, pjs: JSONObject): String? {
        try {
            config!!.socketTYPE = pjs.getString("server_type")
            if (pjs.getString("server_type") == "cf") {
                return sjs.getString("ServerIP")
            } else if (pjs.getString("server_type") == "ws") {
                return sjs.getString("ServerCloudFront")
            } else if (pjs.getString("server_type") == "http") {
                return sjs.getString("ServerHTTP")
            }
            config!!.socketTYPE = "cf"
            util.showToast("Oppss!", "Server error")
            return null
        } catch (e: Exception) {
            util.showToast("getServerType", e.message)
        }
        return null
    }

    private fun getServerType(sjs: JSONObject, pjs: JSONObject): String? {
        return getTokenHost(sjs, pjs)
    }

    private fun t(): String {
        if (pref!!.getInt(SettingsConstants.manual_tunnel_radio_key, 0) == 0) {
            return SettingsConstants.SERVER_TYPE_OVPN
        } else if (pref!!.getInt(SettingsConstants.manual_tunnel_radio_key, 0) == 2) {
            return SettingsConstants.SERVER_TYPE_SSH
        } else if (pref!!.getInt(SettingsConstants.manual_tunnel_radio_key, 0) == 3) {
            return SettingsConstants.SERVER_TYPE_DNS
        } else if (pref!!.getInt(SettingsConstants.manual_tunnel_radio_key, 0) == 4) {
            return SettingsConstants.SERVER_TYPE_V2RAY
        } else if (pref!!.getInt(SettingsConstants.manual_tunnel_radio_key, 0) == 5) {
            return SettingsConstants.SERVER_TYPE_CDN_V2RAY
        } else if (pref!!.getInt(SettingsConstants.manual_tunnel_radio_key, 0) == 6) {
            return SettingsConstants.SERVER_TYPE_SSL_V2RAY
        } else if (pref!!.getInt(SettingsConstants.manual_tunnel_radio_key, 0) == 7) {
            return SettingsConstants.SERVER_TYPE_PROXY_V2RAY
        } else if (pref!!.getInt(SettingsConstants.manual_tunnel_radio_key, 0) == 8) {
            return SettingsConstants.SERVER_TYPE_XHTTP_V2RAY
        } else if (pref!!.getInt(SettingsConstants.manual_tunnel_radio_key, 0) == 9) {
            return SettingsConstants.SERVER_TYPE_WEBSOCKET_V2RAY
        } else if (pref!!.getInt(SettingsConstants.manual_tunnel_radio_key, 0) == 1) {
            return SettingsConstants.SERVER_TYPE_UDP_HYSTERIA_V1
        }
        return SettingsConstants.SERVER_TYPE_OVPN
    }

    protected fun reLoad_Configs(): Boolean {
        try {
            val mRandomServerIndex: Int
            val jarr1 = serverArrayDragaPosition()
            val jarr2 = networkArrayDragaPosition()
            if (jarr1.length() == 0 || jarr2.length() == 0) {
                editor!!.putBoolean("isRandom", false).apply()
                return false
            }
            var sPos = pref!!.getInt(SERVER_POSITION, 0)
            if (sPos >= jarr1.length()) {
                sPos = Math.max(0, jarr1.length() - 1)
                editor!!.putInt(SERVER_POSITION, sPos).apply()
            }
            mRandomServerIndex = if (pref!!.getBoolean("isRandom", false)) {
                Random().nextInt(jarr1.length())
            } else {
                sPos
            }
            val s_js = jarr1.getJSONObject(mRandomServerIndex)
            val p_js = jarr2.getJSONObject(pref!!.getInt(SettingsConstants.NETWORK_POSITION, 0))
            val serType = t()
            val netType = getNetworkType(p_js)
            config!!.serverType = serType
            val mHost = getServerType(s_js, p_js)
            config!!.setIsQueryMode(false)
            editor!!.putString(
                "Server_message",
                if (s_js.has("Server_msg")) s_js.getString("Server_msg") else ""
            ).apply()
            editor!!.putBoolean(SettingsConstants.CONFIG_EXP_KEY, isConfigXpired(s_js)).apply()
            if (serType == SettingsConstants.SERVER_TYPE_UDP_HYSTERIA_V1) {
                if (mHost!!.isEmpty()) return false
                config!!.serverName = s_js.getString("Name")
                config!!.setServerHost(mHost)
                config!!.udpConfig = p_js.getString("NetworkPayload")
                config!!.configIsAutoLogIn = s_js.getBoolean("AutoLogIn")
                if (s_js.getBoolean("AutoLogIn")) {
                    config!!.user = s_js.getString("Username")
                    config!!.setUserPass(s_js.getString("Password"))
                } else {
                    val user = pref!!.getString("_screenUsername_key", "")
                    val pass = pref!!.getString("_screenPassword_key", "")
                    config!!.user = if (user!!.isEmpty()) "" else c_01.encrypt(user)
                    config!!.setUserPass(if (pass!!.isEmpty()) "" else c_01.encrypt(pass))
                }
                editor!!.putString(
                    SettingsConstants.SERVER_WEB_RENEW_KEY,
                    if (s_js.has("server_web_renew")) s_js.getString("server_web_renew") else ""
                ).apply()
                editor!!.putString("IPHunter_pName", p_js.getString("Name")).apply()
                config!!.payloadName = p_js.getString("Name")
                return true
            }
            if (serType == SettingsConstants.SERVER_TYPE_V2RAY ||
                serType == SettingsConstants.SERVER_TYPE_CDN_V2RAY ||
                serType == SettingsConstants.SERVER_TYPE_SSL_V2RAY ||
                serType == SettingsConstants.SERVER_TYPE_PROXY_V2RAY ||
                serType == SettingsConstants.SERVER_TYPE_XHTTP_V2RAY ||
                serType == SettingsConstants.SERVER_TYPE_WEBSOCKET_V2RAY ) {

                config!!.serverName = s_js.getString("Name")
                val userAccount: String
                val passAccount: String
                if (s_js.getBoolean("AutoLogIn")) {
                    userAccount = s_js.getString("Username")
                    passAccount = s_js.getString("Password")
                } else {
                    val u = pref!!.getString("_screenUsername_key", "") ?: ""
                    val p = pref!!.getString("_screenPassword_key", "") ?: ""
                    userAccount = u
                    passAccount = p
                }
                val rawV2ray = s_js.getString("ServerCloudFront")
                val decryptedV2ray = d(rawV2ray)
                val accountString = "$userAccount-$passAccount"
                val injectedV2ray = decryptedV2ray
                    .replace("[sabkey]", accountString)
                    .replace("[fixid]", accountString)
                config!!.setConfigV2ray(c_01.encrypt(injectedV2ray))
                if (s_js.has("V2rayID")) {
                    config!!.setV2rayID(d(s_js.getString("V2rayID")))
                } else {
                    config!!.setV2rayID("")
                }

                if (p_js.has("SquidProxy")) {
                    editor!!.putString(SettingsConstants.CUS_V2RAY_KEY, p_js.getString("SquidProxy")).apply()
                } else {
                    editor!!.putString(SettingsConstants.CUS_V2RAY_KEY, "").apply()
                }

                config!!.configIsAutoLogIn = s_js.getBoolean("AutoLogIn")
                config!!.configIsCusV2ray = p_js.getBoolean("UseCustomV2ray")

                if (p_js.has("NetworkPayload")) {
                    editor!!.putString(SettingsConstants.SNI_V2RAY_KEY, p_js.getString("NetworkPayload")).apply()
                } else {
                    editor!!.putString(SettingsConstants.SNI_V2RAY_KEY, "").apply()
                }
                if (s_js.getBoolean("AutoLogIn")) {
                    config!!.setUser(s_js.getString("Username"))
                    config!!.setUserPass(s_js.getString("Password"))
                } else {
                    val user = pref!!.getString("_screenUsername_key", "")
                    val pass = pref!!.getString("_screenPassword_key", "")
                    config!!.setUser(if (user!!.isEmpty()) "" else c_01.encrypt(user))
                    config!!.setUserPass(if (pass!!.isEmpty()) "" else c_01.encrypt(pass))
                }

                config!!.payloadName = p_js.getString("Name")
                editor!!.putString(
                    SettingsConstants.SERVER_WEB_RENEW_KEY,
                    if (s_js.has("server_web_renew")) s_js.getString("server_web_renew") else ""
                ).apply()
                return true
            }
            if (serType == SettingsConstants.SERVER_TYPE_DNS) {
                config!!.serverName = s_js.getString("Name")
                config!!.setServerHost(c_01.encrypt("127.0.0.1"))
                config!!.setServerPort("2222")
                config!!.setDNSpublicKey(s_js.getString("ServerCloudFront"))
                config!!.setDNSnameServer(s_js.getString("ServerIP"))
                config!!.setDNSaddress(p_js.getString("NetworkPayload"))
                config!!.configIsAutoLogIn = s_js.getBoolean("AutoLogIn")
                if (s_js.getBoolean("AutoLogIn")) {
                    config!!.setUser(s_js.getString("Username"))
                    config!!.setUserPass(s_js.getString("Password"))
                } else {
                    val user = pref!!.getString("_screenUsername_key", "")
                    val pass = pref!!.getString("_screenPassword_key", "")
                    config!!.setUser(if (user!!.isEmpty()) "" else c_01.encrypt(user))
                    config!!.setUserPass(if (pass!!.isEmpty()) "" else c_01.encrypt(pass))
                }
                editor!!.putString("IPHunter_pName", p_js.getString("Name")).apply()
                config!!.payloadName = p_js.getString("Name")
                editor!!.putString(
                    SettingsConstants.SERVER_WEB_RENEW_KEY,
                    if (s_js.has("server_web_renew")) s_js.getString("server_web_renew") else ""
                ).apply()
                return true
            }
            if (serType == SettingsConstants.SERVER_TYPE_OVPN) {
                if (s_js.has("MultiCert")) {
                    config!!.ovpnCert =
                        if (s_js.getBoolean("MultiCert")) s_js.getString("ovpnCertificate") else pref!!.getString(
                            SettingsConstants.OPEN_VPN_CERT,
                            ""
                        )
                } else {
                    config!!.ovpnCert = pref!!.getString(SettingsConstants.OPEN_VPN_CERT, "")
                }
            }
            if (netType == "HTTP") {
                if (mHost!!.isEmpty()) return false
                val useDefProxy: Boolean = p_js.getBoolean("UseDefProxy")
                val serverProxyHost: String =
                    if (generateServerProxy(s_js)) s_js.getString("ProxyHost") else mHost
                val serverProxyPort: String =
                    if (!generateServerProxyPort(s_js)) s_js.getString("ProxyPort") else p_js.getString(
                        "SquidPort"
                    ).ifEmpty { "80" }
                val proxy: String = p_js.getString("SquidProxy").ifEmpty { serverProxyHost }
                val SquidProxy: String = if (useDefProxy) serverProxyHost else proxy
                val front_query = p_js.getString("NetworkFrontQuery")
                val b_query = p_js.getString("NetworkBackQuery")
                val port = p_js.getString("SquidPort").ifEmpty { serverProxyPort }
                val SquidPort = if (useDefProxy) serverProxyPort else port
                config!!.setPaylodType(SettingsConstants.PAYLOAD_TYPE_HTTP_PROXY)
                config!!.autoReplace =
                    if (p_js.has("AutoReplace")) p_js.getBoolean("AutoReplace") else false
                config!!.setServerHost(mHost)
                config!!.setProxyHost(SquidProxy)
                config!!.setPayload(p_js.getString("NetworkPayload"))
                if (front_query.isEmpty() && b_query.isEmpty()) {
                    config!!.setIsQueryMode(false)
                } else if (b_query.isNotEmpty()) {
                    config!!.setIsQueryMode(true)
                    config!!.setBackQuery(b_query)
                    config!!.setFrontQuery("")
                } else if (front_query.isNotEmpty()) {
                    config!!.setIsQueryMode(true)
                    config!!.setFrontQuery(front_query)
                    config!!.setBackQuery("")
                }
                config!!.setProxyPort(SquidPort)
                if (s_js.getString("TcpPort").contains(":")) {
                    val split = s_js.getString("TcpPort").split(":")[0]
                    config!!.setServerPort(split)
                } else {
                    config!!.setServerPort(s_js.getString("TcpPort"))
                }
                if (p_js.getString("Name").contains("Direct") || p_js.getString("Name")
                        .contains("direct")
                ) {
                    if (serType == SettingsConstants.SERVER_TYPE_OVPN) {
                        if (p_js.getString("NetworkPayload").isEmpty()) {
                            config!!.setPaylodType(SettingsConstants.PAYLOAD_TYPE_DIRECT)
                        } else {
                            config!!.setPaylodType(SettingsConstants.PAYLOAD_TYPE_DIRECT_PAYLOAD)
                        }
                    }
                    if (serType == SettingsConstants.SERVER_TYPE_SSH) {
                        if (p_js.getString("NetworkPayload").isEmpty()) {
                            config!!.setPaylodType(SettingsConstants.PAYLOAD_TYPE_DIRECT)
                        } else {
                            config!!.setPaylodType(SettingsConstants.PAYLOAD_TYPE_DIRECT_PAYLOAD)
                            if (s_js.getString("TcpPort").contains(":")) {
                                val split = s_js.getString("TcpPort").split(":")[1]
                                config!!.setServerPort(split)
                            } else {
                                config!!.setServerPort(s_js.getString("TcpPort"))
                            }
                        }
                    }
                }
            }
            if (netType == "SSL") {
                if (mHost!!.isEmpty()) return false
                val sslPort = p_js.getString("SSLPort").ifEmpty { s_js.getString("SSLPort") }
                config!!.setPaylodType(SettingsConstants.PAYLOAD_TYPE_SSL)
                config!!.setSni(p_js.getString("SSLSNI"))
                config!!.setServerHost(mHost)
                config!!.setServerPort(sslPort)
            }
            if (netType == "SSL+PAYLOAD") {
                if (mHost!!.isEmpty()) return false
                config!!.setPaylodType(SettingsConstants.PAYLOAD_TYPE_SSL_PAYLOAD)
                val sslPort = p_js.getString("SSLPort").ifEmpty { s_js.getString("SSLPort") }
                config!!.setSni(p_js.getString("SSLSNI"))
                config!!.setPayload(p_js.getString("NetworkPayload"))
                config!!.setServerHost(mHost)
                config!!.setServerPort(sslPort)
            }
            if (netType == "SSL+PROXY") {
                if (mHost!!.isEmpty()) return false
                config!!.setPaylodType(SettingsConstants.PAYLOAD_TYPE_SSL_PROXY)
                val useDefProxy: Boolean = p_js.getBoolean("UseDefProxy")
                val serverProxyHost: String =
                    if (generateServerProxy(s_js)) s_js.getString("ProxyHost") else mHost
                val serverProxyPort: String =
                    if (generateServerProxyPort(s_js)) s_js.getString("ProxyPort") else p_js.getString(
                        "SquidPort"
                    ).ifEmpty { "80" }
                val proxy: String = p_js.getString("SquidProxy").ifEmpty { serverProxyHost }
                val SquidProxy: String = if (useDefProxy) serverProxyHost else proxy
                val port = p_js.getString("SquidPort").ifEmpty { serverProxyPort }
                val SquidPort = if (useDefProxy) serverProxyPort else port
                val sslPort = p_js.getString("SSLPort").ifEmpty { s_js.getString("SSLPort") }
                config!!.setSni(p_js.getString("SSLSNI"))
                config!!.setPayload(p_js.getString("NetworkPayload"))
                config!!.setServerHost(mHost)
                config!!.setServerPort(sslPort)
                config!!.setProxyHost(SquidProxy)
                config!!.setProxyPort(SquidPort)
                config!!.autoReplace =
                    if (p_js.has("AutoReplace")) p_js.getBoolean("AutoReplace") else false
            }
            if (serType == SettingsConstants.SERVER_TYPE_OVPN) {
                if (config!!.ovpnCert.contains("http-proxy-option")) {
                    config!!.setServerPort(
                        if (s_js.getString("TcpPort").contains(":")) s_js.getString("TcpPort")
                            .split(":")[0] else s_js.getString("TcpPort")
                    )
                }
                if (config!!.ovpnCert.contains("proto udp")) {
                    if (mHost!!.isEmpty()) return false
                    config!!.setPaylodType(SettingsConstants.PAYLOAD_TYPE_OVPN_UDP)
                    config!!.setServerHost(mHost)
                    if (s_js.getString("TcpPort").contains(":")) {
                        val port = s_js.getString("TcpPort").split(":")[1]
                        config!!.setServerPort(port)
                    } else {
                        config!!.setServerPort("53")
                    }
                }
            }
            config!!.serverName = s_js.getString("Name")
            config!!.payloadName = p_js.getString("Name")
            if (s_js.getBoolean("AutoLogIn")) {
                config!!.setUser(s_js.getString("Username"))
                config!!.setUserPass(s_js.getString("Password"))
            } else {
                val user = pref!!.getString("_screenUsername_key", "")
                val pass = pref!!.getString("_screenPassword_key", "")
                config!!.setUser(if (user!!.isEmpty()) "" else c_01.encrypt(user))
                config!!.setUserPass(if (pass!!.isEmpty()) "" else c_01.encrypt(pass))
            }
            editor!!.putString(
                SettingsConstants.SERVER_WEB_RENEW_KEY,
                if (s_js.has("server_web_renew")) s_js.getString("server_web_renew") else ""
            ).apply()
            editor!!.putString("IPHunter_pName", p_js.getString("Name")).apply()
            config!!.configIsAutoLogIn = s_js.getBoolean("AutoLogIn")
            //if (p_js.has("Info") && !p_js.getString("Info").isEmpty()) {
            //    editor!!.putString("Network_info", p_js.getString("Info")).apply()
            //}
            return true
        } catch (_: Exception) {
            //editor!!.putBoolean("isRandom", false).apply
            editor?.putInt(SERVER_POSITION, 0)
            //  editor?.putInt(NETWORK_POSITION,0)
            // util.showToast("Error-7!", e.message)

            return false
        }
    }

    private fun generateServerProxy(js: JSONObject): Boolean {
        try {
            if (js.has("ProxyHost")) {
                val host = d(js.getString("ProxyHost"))
                return host.isNotEmpty()
            }
            return false
        } catch (_: Exception) {
            return false
        }
    }

    private fun generateServerProxyPort(js: JSONObject): Boolean {
        try {
            if (js.has("ProxyPort")) {
                val port = d(js.getString("ProxyPort"))
                return port.isNotEmpty()
            }
            return false
        } catch (_: Exception) {
            return false
        }
    }

    private fun isConfigXpired(js: JSONObject): Boolean {
        try {
            if (js.has("Server_exp_box")) {
                val mValidade: Long = js.getString("Server_exp").split("-")[0].toLong()
                if (mValidade > 0 && isValidadeExpirou(mValidade)) {
                    return true
                }
                return false
            } else {
                return false
            }
        } catch (_: Exception) {
            return false
        }
    }

    private fun isValidadeExpirou(validadeDateMillis: Long): Boolean {
        if (validadeDateMillis == 0L) {
            return false
        }
        val date_atual = Calendar.getInstance().time.time
        if (date_atual >= validadeDateMillis) {
            return true
        }
        return false
    }

    private fun importBatchConfig(server: String?): Boolean {
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val (count, countSub) = AngConfigManager.importBatchConfig(
                    server,
                    mainViewModel.subscriptionId,
                    true
                )
                delay(500L)
                withContext(Dispatchers.Main) {
                    if (count > 0) {
                        mainViewModel.reloadServerList()
                    } else {
                        toastError(R.string.toast_failure)
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    toastError(R.string.toast_failure)
                }
                Log.e(AppConfig.TAG, "Failed to import batch config", e)
            }
        }
        return true
    }


    protected fun loadV2rayConfig() {
        try {
            val isTiktokFix = pref!!.getBoolean(SettingsConstants.TIKTOK_FIX_KEY, true)
            MmkvManager.encodeSettings(AppConfig.PREF_TIKTOK_FIX, isTiktokFix)
            var conFigID = ""
            if (config!!.getSecureString(SettingsConstants.CONFIG_V2RAY_ID).isNotEmpty()) {
                conFigID = c_01.decodeID(d(config!!.getSecureString(SettingsConstants.CONFIG_V2RAY_ID)))
            }
            var conFigSNI = ""
            if (config!!.getSecureString(SettingsConstants.SNI_V2RAY_KEY).isNotEmpty()) {
                conFigSNI = d(config!!.getSecureString(SettingsConstants.SNI_V2RAY_KEY))
            }
            var conFig = if (config!!.configIsCusV2ray) {
                d(config!!.getSecureString(SettingsConstants.CUS_V2RAY_KEY))
            } else {
                d(config!!.getSecureString(SettingsConstants.CONFIG_V2RAY))
            }
            val user = config!!.getSecureString(USERNAME_KEY)
            val pass = config!!.getSecureString(PASSWORD_KEY)
            val rawUser = d(user)
            val rawPass = d(pass)
            val accountReplacement = "$rawUser-$rawPass"

            conFig = conFig
                .replace("[sabkey]", accountReplacement)
                .replace("[fixid]", accountReplacement)
                .replace("[sabid]", conFigID)
                .replace("[fixhost]", conFigSNI)
                .replace("[sabhost]", conFigSNI)

            if (!importBatchConfig(conFig)) {
                addlogInfo("<font color='red'><b>V2RAY config failure!</b>")
                hLogStatus.updateStateString(hLogStatus.VPN_DISCONNECTED, resString(R.string.state_disconnected))
            }

        } catch (e: Exception) {
            hLogStatus.updateStateString(hLogStatus.VPN_DISCONNECTED, getString(R.string.state_disconnected))
            addlogInfo("Error: ${e.message}")
        }
    }


    protected fun loadV2RaySetups() {
        v2rayRegisterUnregisterReceiver(true)
        settingsViewModel.startListenPreferenceChange()
        mainViewModel.startListenBroadcast()
        mainViewModel.initAssets(assets)
        migrateLegacy()
    }

    private fun migrateLegacy() {
        lifecycleScope.launch(Dispatchers.IO) {
            val result = MigrateManager.migrateServerConfig2Profile()
            launch(Dispatchers.Main) {
                if (result) {
                    toast(getString(R.string.migration_success))
                    mainViewModel.reloadServerList()
                }
            }

        }
    }

    protected fun reloadV2RAY() {
        mainViewModel.reloadServerList()
    }


    protected fun removeServer(): Boolean {
        return try {
            mainViewModel.clearV2rayServers()
            mainViewModel.reloadServerList()
            true
        } catch (ex: Exception) {
            addlogInfo("<font color = #FF9600>error! $ex")
            false
        }
    }

    protected fun clearAllTestDelay() {
        if (config?.serverType.equals(SettingsConstants.SERVER_TYPE_V2RAY)) {
            mainViewModel.clearAllTestDelay()
        }
    }

    @SuppressLint("NewApi")
    protected fun v2rayRegisterUnregisterReceiver(register: Boolean) {
        when (register) {
            true -> {
                ContextCompat.registerReceiver(
                    this@OpenVPNClientBase,
                    mMsgReceiver,
                    IntentFilter(AppConfig.BROADCAST_ACTION_ACTIVITY),
                    ContextCompat.RECEIVER_NOT_EXPORTED
                )
                MessageUtil.sendMsg2Service(
                    this@OpenVPNClientBase,
                    AppConfig.MSG_REGISTER_CLIENT,
                    ""
                )
            }

            false -> {
                unregisterReceiver(mMsgReceiver)
            }
        }
    }

    private val mMsgReceiver = object : BroadcastReceiver() {
        override fun onReceive(ctx: Context?, intent: Intent?) {
            when (intent?.getIntExtra("key", 0)) {
                AppConfig.MSG_STATE_RUNNING -> {
                    isRunning.value = true
                }

                AppConfig.MSG_STATE_NOT_RUNNING -> {
                    isRunning.value = false
                }

                AppConfig.MSG_STATE_START_SUCCESS -> {
                    hLogStatus.logInfo(String.format("<b>%s %s</b>","SAB DEVZ V2RAY ",SpeedtestManager.getLibVersion()))
                    hLogStatus.logInfo("Starting VPN Service")
                    hLogStatus.logInfo("Checking connection.")
                    isRunning.value = true
                }

                AppConfig.MSG_STATE_START_FAILURE -> {
                    val mServer_type: String = config!!.serverType
                    updateTestResultAction.value = intent.getStringExtra("content")
                    hLogStatus.logInfo(mServer_type + " " + Objects.toString(updateTestResultAction.value))
                    hLogStatus.logInfo(mServer_type + " " + ctx?.resources?.getString(R.string.toast_services_failure))
                    startService(
                        Intent(
                            ctx,
                            SabrinaService::class.java
                        ).setAction(SabrinaService.STOP_SERVICE)
                    )
                    isRunning.value = false
                }

                AppConfig.MSG_STATE_STOP_SUCCESS -> {
                    if (isRunning.value == true) {
                        hLogStatus.logInfo(config!!.serverType + " " + ctx?.resources?.getString(R.string.state_disconnected))
                        hLogStatus.logInfo("<b>VPNService stopped</b>")
                    }
                    isRunning.value = false
                }

                AppConfig.MSG_MEASURE_DELAY_SUCCESS -> {
                    updateTestResultAction.value = intent.getStringExtra("content")
                    val result_value: String = Objects.toString(updateTestResultAction.value)
                    val connection = if (result_value.length >= 6) {
                        result_value.takeLast(6)
                    } else {
                        result_value
                    }
                    ping = connection
                    hLogStatus.logInfo("<b>" + config!!.serverType + "</b> " + result_value)
                    if (hLogStatus.isTunnelActive() && isRunning.value == true) {
                        if (result_value.contains("Fail to detect internet connection")) {
                            hLogStatus.updateStateString(hLogStatus.VPN_DISCONNECTED, ctx?.resources?.getString(R.string.state_disconnected))
                            showToastRed("Handshake", result_value)
                        } else {
                            hLogStatus.updateStateString(hLogStatus.VPN_CONNECTED, ctx?.resources?.getString(R.string.state_connected))
                            hLogStatus.logInfo("<font color = #68B86B>VPNService Connected")
                            showToastGreen("Handshake", result_value)
                        }
                    }
                }
            }
        }
    }

    companion object {
        private const val TAG = "OpenVPNClientBase"
    }

    protected fun init_default_preferences(oEditor: PrefUtil, vEditor: SharedPreferences.Editor) {
        oEditor.set_string("pref_vpn_proxy_address", "127.0.0.1:8989")
        oEditor.set_string("vpn_proto", "adaptive")
        oEditor.set_string("ipv6", "default")
        oEditor.set_string("conn_timeout", "15")
        oEditor.set_string("compression_mode", "yes")
        oEditor.set_string("tls_version_min_override", "default")
        oEditor.set_boolean("google_dns_fallback", true)
        oEditor.set_boolean("autostart_finish_on_connect", true)
        vEditor.putBoolean(AppConfig.PREF_SPEED_ENABLED, false)
        vEditor.putBoolean(AppConfig.PREF_SNIFFING_ENABLED, false)
        vEditor.putBoolean(AppConfig.PREF_PER_APP_PROXY, false)
        vEditor.putBoolean(AppConfig.PREF_LOCAL_DNS_ENABLED, false)
        vEditor.putBoolean(AppConfig.PREF_FAKE_DNS_ENABLED, false)
        vEditor.putString(AppConfig.PREF_LOCAL_DNS_PORT, AppConfig.PORT_LOCAL_DNS)
        vEditor.putString(AppConfig.PREF_VPN_DNS, AppConfig.DNS_VPN)
        vEditor.putString(AppConfig.PREF_ROUTING_DOMAIN_STRATEGY, "IPIfNonMatch")
        vEditor.putString(AppConfig.PREF_ROUTING_RULESET, "0")
        vEditor.putBoolean(AppConfig.PREF_PREFER_IPV6, false)
        vEditor.putBoolean(AppConfig.PREF_ALLOW_INSECURE, true)
        vEditor.putString(AppConfig.PREF_SOCKS_PORT, AppConfig.PORT_SOCKS)
        vEditor.putString(AppConfig.HTTP, AppConfig.HTTP)
        vEditor.putString(AppConfig.PREF_REMOTE_DNS, AppConfig.DNS_VPN)
        vEditor.putString(AppConfig.PREF_DOMESTIC_DNS, AppConfig.DNS_DIRECT)
        vEditor.putString(AppConfig.PREF_LOGLEVEL, "warning")
        vEditor.putString(AppConfig.PREF_MODE, "VPN")
        vEditor.putBoolean(AppConfig.PREF_CONFIRM_REMOVE, false)
        vEditor.putBoolean(AppConfig.PREF_START_SCAN_IMMEDIATE, false)
        vEditor.putString(AppConfig.PREF_LANGUAGE, "auto")
        vEditor.commit()
    }

    private fun register_connectivity_receiver() {
        try {
            mDeviceRebootReceiver = deviceRebootReceiver()
            mDeviceStateReceiver = DeviceStateReceiver(this@OpenVPNClientBase)
            val filter = IntentFilter()
            filter.addAction("android.intent.action.SCREEN_ON")
            filter.addAction("android.intent.action.SCREEN_OFF")
            registerReceiver(mDeviceRebootReceiver, filter)
            mDeviceStateReceiver!!.register()
        } catch (_: Exception) {
        }
    }

    private fun unregister_connectivity_receiver() {
        try {
            if (mDeviceRebootReceiver != null) {
                unregisterReceiver(mDeviceRebootReceiver)
            }
            if (mDeviceStateReceiver != null) {
                mDeviceStateReceiver!!.unregister()
            }
        } catch (_: Exception) {
        }
    }


}
