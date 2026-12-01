package com.rplfeliciano.impressiona3d.data

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import com.rplfeliciano.impressiona3d.editor.ConfiguracaoIA
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

object CofreConfiguracaoIA {
    private const val PREFERENCIAS = "impressiona_ia_segura"
    private const val ALIAS = "impressiona_3d_chave_ia_v1"
    private const val TRANSFORMACAO = "AES/GCM/NoPadding"

    fun carregar(contexto: Context): ConfiguracaoIA {
        val prefs = contexto.getSharedPreferences(PREFERENCIAS, Context.MODE_PRIVATE)
        val endpoint = prefs.getString("endpoint", "https://api.openai.com/v1") ?: "https://api.openai.com/v1"
        val modelo = prefs.getString("modelo", "") ?: ""
        val chave = runCatching {
            val iv = Base64.decode(prefs.getString("chave_iv", null), Base64.NO_WRAP)
            val dados = Base64.decode(prefs.getString("chave_dados", null), Base64.NO_WRAP)
            val cipher = Cipher.getInstance(TRANSFORMACAO)
            cipher.init(Cipher.DECRYPT_MODE, obterOuCriarChave(), GCMParameterSpec(128, iv))
            String(cipher.doFinal(dados), Charsets.UTF_8)
        }.getOrDefault("")
        return ConfiguracaoIA(endpoint, modelo, chave)
    }

    fun salvar(contexto: Context, configuracao: ConfiguracaoIA) {
        val editor = contexto.getSharedPreferences(PREFERENCIAS, Context.MODE_PRIVATE).edit()
            .putString("endpoint", configuracao.enderecoBase.trim())
            .putString("modelo", configuracao.modelo.trim())
        if (configuracao.chaveApi.isBlank()) {
            editor.remove("chave_iv").remove("chave_dados")
        } else {
            val cipher = Cipher.getInstance(TRANSFORMACAO)
            cipher.init(Cipher.ENCRYPT_MODE, obterOuCriarChave())
            val dados = cipher.doFinal(configuracao.chaveApi.toByteArray(Charsets.UTF_8))
            editor.putString("chave_iv", Base64.encodeToString(cipher.iv, Base64.NO_WRAP))
                .putString("chave_dados", Base64.encodeToString(dados, Base64.NO_WRAP))
        }
        editor.apply()
    }

    private fun obterOuCriarChave(): SecretKey {
        val keyStore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        (keyStore.getKey(ALIAS, null) as? SecretKey)?.let { return it }
        val gerador = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        gerador.init(
            KeyGenParameterSpec.Builder(ALIAS, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setRandomizedEncryptionRequired(true)
                .build()
        )
        return gerador.generateKey()
    }
}
