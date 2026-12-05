package com.example.security

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "bug_bounty_prefs")

enum class GeminiAuthMode(val label: String) {
    FIREBASE_AI_LOGIC("Firebase AI Logic (Built-in)"),
    USER_API_KEY("Personal Gemini API Key")
}

enum class GeminiKeyTier(val label: String) {
    FREE("Free Tier Key"),
    PAID("Paid / Billing-Enabled Key")
}

enum class GeminiModelOption(
    val id: String,
    val displayName: String,
    val description: String,
    val supportsFirebaseAiLogic: Boolean,
    val supportsRestApi: Boolean
) {
    GEMINI_4_HYDROGEN(
        id = "gemini-4-hydrogen",
        displayName = "Gemini 4 Hydrogen",
        description = "Flagship balanced speed & reasoning (Default)",
        supportsFirebaseAiLogic = true,
        supportsRestApi = true
    ),
    GEMINI_3_5_FLASH_LITE(
        id = "gemini-3.5-flash-lite",
        displayName = "Gemini 3.5 Flash-Lite",
        description = "Ultra-fast responses & high free-tier quota",
        supportsFirebaseAiLogic = true,
        supportsRestApi = true
    ),
    GEMINI_3_8_FLASH(
        id = "gemini-3.8-flash",
        displayName = "Gemini 3.8 Flash",
        description = "Fast multimodal general-use model",
        supportsFirebaseAiLogic = true,
        supportsRestApi = true
    ),
    GEMINI_4_ARGON(
        id = "gemini-4-argon",
        displayName = "Gemini 4 Argon",
        description = "Deep security analysis (Billing recommended)",
        supportsFirebaseAiLogic = true,
        supportsRestApi = true
    ),
    GEMINI_2_5_FLASH_REST(
        id = "gemini-2.5-flash",
        displayName = "Gemini 2.5 Flash (Key Mode)",
        description = "Standard Google AI Studio Free/Paid key model",
        supportsFirebaseAiLogic = false,
        supportsRestApi = true
    )
}

data class AppPreferencesState(
    val darkMode: Boolean = true,
    val authMode: GeminiAuthMode = GeminiAuthMode.FIREBASE_AI_LOGIC,
    val keyTier: GeminiKeyTier = GeminiKeyTier.FREE,
    val selectedModelId: String = GeminiModelOption.GEMINI_4_HYDROGEN.id,
    val hasStoredApiKey: Boolean = false,
    val maskedApiKey: String = ""
)

class SecureApiKeyStore(private val context: Context) {
    private val keyAlias = "bug_bounty_gemini_key_aes"
    private val androidKeyStore = "AndroidKeyStore"

    private object Keys {
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val AUTH_MODE = stringPreferencesKey("gemini_auth_mode")
        val KEY_TIER = stringPreferencesKey("gemini_key_tier")
        val MODEL_ID = stringPreferencesKey("gemini_model_id")
        val ENCRYPTED_KEY = stringPreferencesKey("encrypted_gemini_api_key")
        val KEY_IV = stringPreferencesKey("encrypted_gemini_api_key_iv")
        val KEY_MASK = stringPreferencesKey("masked_gemini_api_key")
    }

    val preferencesFlow: Flow<AppPreferencesState> = context.settingsDataStore.data.map { prefs ->
        val mode = prefs[Keys.AUTH_MODE]?.let { raw ->
            enumValues<GeminiAuthMode>().firstOrNull { it.name == raw }
        } ?: GeminiAuthMode.FIREBASE_AI_LOGIC
        val tier = prefs[Keys.KEY_TIER]?.let { raw ->
            enumValues<GeminiKeyTier>().firstOrNull { it.name == raw }
        } ?: GeminiKeyTier.FREE
        val modelId = prefs[Keys.MODEL_ID] ?: GeminiModelOption.GEMINI_4_HYDROGEN.id
        val hasKey = !prefs[Keys.ENCRYPTED_KEY].isNullOrBlank()
        val masked = prefs[Keys.KEY_MASK] ?: ""
        AppPreferencesState(
            darkMode = prefs[Keys.DARK_MODE] ?: true,
            authMode = mode,
            keyTier = tier,
            selectedModelId = modelId,
            hasStoredApiKey = hasKey,
            maskedApiKey = masked
        )
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.DARK_MODE] = enabled }
    }

    suspend fun setAuthMode(mode: GeminiAuthMode) {
        context.settingsDataStore.edit { it[Keys.AUTH_MODE] = mode.name }
    }

    suspend fun setKeyTier(tier: GeminiKeyTier) {
        context.settingsDataStore.edit { it[Keys.KEY_TIER] = tier.name }
    }

    suspend fun setModelId(modelId: String) {
        context.settingsDataStore.edit { it[Keys.MODEL_ID] = modelId }
    }

    suspend fun saveApiKey(rawApiKey: String, tier: GeminiKeyTier) {
        val trimmed = rawApiKey.trim()
        require(trimmed.isNotEmpty()) { "API key cannot be blank." }
        val (cipherBase64, ivBase64) = encrypt(trimmed)
        val masked = if (trimmed.length > 8) {
            "${trimmed.take(4)}••••••••${trimmed.takeLast(4)}"
        } else {
            "••••••••"
        }
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.ENCRYPTED_KEY] = cipherBase64
            prefs[Keys.KEY_IV] = ivBase64
            prefs[Keys.KEY_MASK] = masked
            prefs[Keys.KEY_TIER] = tier.name
            prefs[Keys.AUTH_MODE] = GeminiAuthMode.USER_API_KEY.name
        }
    }

    suspend fun clearApiKey() {
        context.settingsDataStore.edit { prefs ->
            prefs.remove(Keys.ENCRYPTED_KEY)
            prefs.remove(Keys.KEY_IV)
            prefs.remove(Keys.KEY_MASK)
            prefs[Keys.AUTH_MODE] = GeminiAuthMode.FIREBASE_AI_LOGIC.name
        }
    }

    suspend fun readDecryptedApiKey(): String? {
        val prefs = context.settingsDataStore.data.first()
        val cipherB64 = prefs[Keys.ENCRYPTED_KEY] ?: return null
        val ivB64 = prefs[Keys.KEY_IV] ?: return null
        return runCatching { decrypt(cipherB64, ivB64) }.getOrNull()
    }

    private fun getOrCreateSecretKey(): SecretKey {
        val keyStore = KeyStore.getInstance(androidKeyStore).apply { load(null) }
        val existing = keyStore.getKey(keyAlias, null) as? SecretKey
        if (existing != null) return existing

        val keyGenerator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, androidKeyStore)
        val spec = KeyGenParameterSpec.Builder(
            keyAlias,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .build()
        keyGenerator.init(spec)
        return keyGenerator.generateKey()
    }

    private fun encrypt(plaintext: String): Pair<String, String> {
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateSecretKey())
        val encryptedBytes = cipher.doFinal(plaintext.toByteArray(Charsets.UTF_8))
        val cipherB64 = Base64.encodeToString(encryptedBytes, Base64.NO_WRAP)
        val ivB64 = Base64.encodeToString(cipher.iv, Base64.NO_WRAP)
        return cipherB64 to ivB64
    }

    private fun decrypt(cipherB64: String, ivB64: String): String {
        val cipherBytes = Base64.decode(cipherB64, Base64.NO_WRAP)
        val ivBytes = Base64.decode(ivB64, Base64.NO_WRAP)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        val spec = GCMParameterSpec(128, ivBytes)
        cipher.init(Cipher.DECRYPT_MODE, getOrCreateSecretKey(), spec)
        return String(cipher.doFinal(cipherBytes), Charsets.UTF_8)
    }
}
