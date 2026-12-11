package io.nekohasekai.sagernet.ui.profile

import android.os.Bundle
import androidx.preference.EditTextPreference
import androidx.preference.PreferenceFragmentCompat
import androidx.preference.SwitchPreference
import io.nekohasekai.sagernet.Key
import io.nekohasekai.sagernet.R
import io.nekohasekai.sagernet.database.DataStore
import io.nekohasekai.sagernet.database.preference.EditTextPreferenceModifiers
import io.nekohasekai.sagernet.fmt.shadowquic.ShadowQuicBean
import io.nekohasekai.sagernet.ktx.applyDefaultValues

class ShadowQuicSettingsActivity : ProfileSettingsActivity<ShadowQuicBean>() {

    override fun createEntity() = ShadowQuicBean().applyDefaultValues()

    override fun ShadowQuicBean.init() {
        DataStore.profileName = name
        DataStore.serverAddress = serverAddress
        DataStore.serverPort = serverPort
        DataStore.serverUsername = username
        DataStore.serverPassword = password
        DataStore.serverSNI = serverName
        DataStore.serverCongestionControl = congestionControl
        DataStore.serverZeroRtt = zeroRtt
        DataStore.serverOverStream = overStream
    }

    override fun ShadowQuicBean.serialize() {
        name = DataStore.profileName
        serverAddress = DataStore.serverAddress
        serverPort = DataStore.serverPort
        username = DataStore.serverUsername
        password = DataStore.serverPassword
        serverName = DataStore.serverSNI
        congestionControl = DataStore.serverCongestionControl
        zeroRtt = DataStore.serverZeroRtt
        overStream = DataStore.serverOverStream
    }

    override fun PreferenceFragmentCompat.createPreferences(
        savedInstanceState: Bundle?,
        rootKey: String?,
    ) {
        addPreferencesFromResource(R.xml.shadowquic_preferences)
        findPreference<EditTextPreference>(Key.SERVER_PORT)!!.apply {
            setOnBindEditTextListener(EditTextPreferenceModifiers.Port)
        }
        findPreference<EditTextPreference>(Key.SERVER_PASSWORD)!!.apply {
            summaryProvider = PasswordSummaryProvider
        }
        findPreference<EditTextPreference>(Key.SERVER_CONGESTION_CONTROL)!!.apply {
            setOnBindEditTextListener(EditTextPreferenceModifiers.Monospace)
        }
    }

}
