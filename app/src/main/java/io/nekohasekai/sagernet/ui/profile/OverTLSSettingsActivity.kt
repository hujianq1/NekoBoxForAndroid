package io.nekohasekai.sagernet.ui.profile

import android.os.Bundle
import androidx.preference.EditTextPreference
import androidx.preference.PreferenceFragmentCompat
import androidx.preference.SwitchPreference
import io.nekohasekai.sagernet.Key
import io.nekohasekai.sagernet.R
import io.nekohasekai.sagernet.database.DataStore
import io.nekohasekai.sagernet.database.preference.EditTextPreferenceModifiers
import io.nekohasekai.sagernet.fmt.overtls.OverTLSBean
import io.nekohasekai.sagernet.ktx.applyDefaultValues

class OverTLSSettingsActivity : ProfileSettingsActivity<OverTLSBean>() {

    override fun createEntity() = OverTLSBean().applyDefaultValues()

    override fun OverTLSBean.init() {
        DataStore.profileName = name
        DataStore.serverAddress = serverAddress
        DataStore.serverPort = serverPort
        DataStore.serverPassword = password
        DataStore.serverPath = urlPath
        DataStore.serverSNI = serverDomain
        DataStore.serverCertificates = certificate
        DataStore.serverAllowInsecure = dangerousMode
    }

    override fun OverTLSBean.serialize() {
        name = DataStore.profileName
        serverAddress = DataStore.serverAddress
        serverPort = DataStore.serverPort
        password = DataStore.serverPassword
        urlPath = DataStore.serverPath
        serverDomain = DataStore.serverSNI
        certificate = DataStore.serverCertificates
        dangerousMode = DataStore.serverAllowInsecure
    }

    override fun PreferenceFragmentCompat.createPreferences(
        savedInstanceState: Bundle?,
        rootKey: String?,
    ) {
        addPreferencesFromResource(R.xml.overtls_preferences)
        findPreference<EditTextPreference>(Key.SERVER_PORT)!!.apply {
            setOnBindEditTextListener(EditTextPreferenceModifiers.Port)
        }
        findPreference<EditTextPreference>(Key.SERVER_PASSWORD)!!.apply {
            summaryProvider = PasswordSummaryProvider
        }
        findPreference<EditTextPreference>(Key.SERVER_PATH)!!.apply {
            setOnBindEditTextListener(EditTextPreferenceModifiers.Monospace)
        }
    }

}
