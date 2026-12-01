package com.rplfeliciano.impressiona3d.editor

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

private val FundoCalculadora = Color(0xFF1C2938)
private val CianoCalculadora = Color(0xFF36D6E8)
private val TextoCalculadora = Color(0xFFF5F5FA)
private val SecundarioCalculadora = Color(0xFFA7ADBD)
private val AlertaCalculadora = Color(0xFFFFB36B)

@Composable
fun CalculadoraCustosSection() {
    val context = LocalContext.current
    val preferences = remember(context) {
        context.getSharedPreferences("impressiona3d_calculadora_custos", Context.MODE_PRIVATE)
    }

    var gramas by remember(context) { mutableStateOf(preferences.getString("gramas", "100") ?: "100") }
    var precoKg by remember(context) { mutableStateOf(preferences.getString("preco_kg", "80") ?: "80") }
    var desperdicio by remember(context) { mutableStateOf(preferences.getString("desperdicio", "5") ?: "5") }
    var horas by remember(context) { mutableStateOf(preferences.getString("horas", "2") ?: "2") }
    var potencia by remember(context) { mutableStateOf(preferences.getString("potencia", "120") ?: "120") }
    var tarifa by remember(context) { mutableStateOf(preferences.getString("tarifa", "0,90") ?: "0,90") }

    SideEffect {
        preferences.edit()
            .putString("gramas", gramas)
            .putString("preco_kg", precoKg)
            .putString("desperdicio", desperdicio)
            .putString("horas", horas)
            .putString("potencia", potencia)
            .putString("tarifa", tarifa)
            .apply()
    }

    fun numero(valor: String): Double? =
        valor.trim().replace(",", ".").toDoubleOrNull()?.takeIf { it.isFinite() }

    val entradas = listOf(gramas, precoKg, desperdicio, horas, potencia, tarifa).map(::numero)
    val resultado = if (entradas.all { it != null }) {
        calcularCustoImpressao(
            EntradasCustoImpressao(
                filamentoGramas = entradas[0]!!,
                precoRoloPorKg = entradas[1]!!,
                desperdicioPercentual = entradas[2]!!,
                duracaoHoras = entradas[3]!!,
                potenciaMediaWatts = entradas[4]!!,
                tarifaEnergiaPorKwh = entradas[5]!!
            )
        ).getOrNull()
    } else null

    val erro = when {
        entradas.any { it == null } -> "Preencha todos os campos com números válidos."
        entradas[0]!! <= 0.0 -> "A quantidade de filamento precisa ser maior que zero."
        entradas[1]!! < 0.0 || entradas[3]!! < 0.0 || entradas[4]!! < 0.0 || entradas[5]!! < 0.0 ->
            "Preço, duração, potência e tarifa não podem ser negativos."
        entradas[2]!! !in 0.0..100.0 -> "O desperdício deve ficar entre 0% e 100%."
        else -> null
    }

    fun moeda(valor: Double): String =
        String.format(Locale("pt", "BR"), "R$ %.2f", valor)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = FundoCalculadora)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().background(FundoCalculadora).padding(13.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Text("CALCULADORA DE CUSTOS", color = CianoCalculadora, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.1.sp)
            Text(
                "Informe os dados do fatiador ou uma estimativa sua. Os valores ficam salvos neste aparelho.",
                color = SecundarioCalculadora,
                fontSize = 11.sp,
                lineHeight = 15.sp
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CampoCusto("Filamento (g)", gramas, Modifier.weight(1f)) { gramas = it }
                CampoCusto("Preço do rolo (R$/kg)", precoKg, Modifier.weight(1f)) { precoKg = it }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CampoCusto("Desperdício (%)", desperdicio, Modifier.weight(1f)) { desperdicio = it }
                CampoCusto("Duração (horas)", horas, Modifier.weight(1f)) { horas = it }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CampoCusto("Potência média (W)", potencia, Modifier.weight(1f)) { potencia = it }
                CampoCusto("Energia (R$/kWh)", tarifa, Modifier.weight(1f)) { tarifa = it }
            }

            if (resultado != null) {
                Text("RESULTADO ESTIMADO", color = CianoCalculadora, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                LinhaResultadoCusto("Filamento com desperdício", String.format(Locale("pt", "BR"), "%.1f g", resultado.filamentoComDesperdicioGramas))
                LinhaResultadoCusto("Custo do filamento", moeda(resultado.custoFilamento))
                LinhaResultadoCusto("Energia consumida", String.format(Locale("pt", "BR"), "%.2f kWh", resultado.energiaKwh))
                LinhaResultadoCusto("Custo de energia", moeda(resultado.custoEnergia))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("CUSTO TOTAL", color = TextoCalculadora, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text(moeda(resultado.custoTotal), color = CianoCalculadora, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                }
            } else {
                Text(erro ?: "Confira os dados informados.", color = AlertaCalculadora, fontSize = 11.sp)
            }
            Text(
                "A potência média é uma aproximação. O consumo real varia durante o aquecimento e a impressão. Não inclui mão de obra, desgaste, embalagem ou manutenção.",
                color = SecundarioCalculadora,
                fontSize = 10.sp,
                lineHeight = 14.sp
            )
        }
    }
}

@Composable
private fun CampoCusto(
    titulo: String,
    valor: String,
    modifier: Modifier,
    alterar: (String) -> Unit
) {
    OutlinedTextField(
        value = valor,
        onValueChange = { novo -> alterar(novo.filter { it.isDigit() || it == ',' || it == '.' }) },
        label = { Text(titulo, fontSize = 10.sp) },
        modifier = modifier,
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
    )
}

@Composable
private fun LinhaResultadoCusto(rotulo: String, valor: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(rotulo, color = SecundarioCalculadora, fontSize = 11.sp)
        Text(valor, color = TextoCalculadora, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
    }
}
