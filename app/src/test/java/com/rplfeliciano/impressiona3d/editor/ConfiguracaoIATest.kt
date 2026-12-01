package com.rplfeliciano.impressiona3d.editor

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ConfiguracaoIATest {
    @Test fun exigeEndpointSeguroModeloEChave() {
        assertFalse(ConfiguracaoIA().configurada)
        assertFalse(ConfiguracaoIA("http://servidor.local/v1","modelo","chave").configurada)
        assertFalse(ConfiguracaoIA("https://api.exemplo.com/v1","modelo","").configurada)
        assertTrue(ConfiguracaoIA("https://api.exemplo.com/v1","modelo","chave").configurada)
    }
}
