package com.rplfeliciano.impressiona3d.editor

/**
 * Estimativa transparente de custo de uma impressão.
 *
 * Os valores de consumo de filamento e duração devem vir do fatiador.
 * O consumo elétrico é aproximado pela potência média informada pelo usuário.
 */
data class EntradasCustoImpressao(
    val filamentoGramas: Double,
    val precoRoloPorKg: Double,
    val desperdicioPercentual: Double = 0.0,
    val duracaoHoras: Double,
    val potenciaMediaWatts: Double,
    val tarifaEnergiaPorKwh: Double
)

data class ResultadoCustoImpressao(
    val filamentoComDesperdicioGramas: Double,
    val custoFilamento: Double,
    val energiaKwh: Double,
    val custoEnergia: Double,
    val custoTotal: Double
)

sealed class ErroCustoImpressao(val mensagem: String) {
    data object FilamentoInvalido : ErroCustoImpressao("Informe uma quantidade de filamento maior que zero.")
    data object PrecoRoloInvalido : ErroCustoImpressao("Informe um preço de rolo válido.")
    data object DesperdicioInvalido : ErroCustoImpressao("O desperdício deve ficar entre 0% e 100%.")
    data object DuracaoInvalida : ErroCustoImpressao("Informe uma duração válida.")
    data object PotenciaInvalida : ErroCustoImpressao("Informe a potência média da impressora.")
    data object TarifaInvalida : ErroCustoImpressao("Informe uma tarifa de energia válida.")
}

/**
 * Calcula custos a partir de dados fornecidos pelo usuário/fatiador.
 * Não tenta deduzir gramas ou tempo apenas pela geometria 3D.
 */
fun calcularCustoImpressao(
    entradas: EntradasCustoImpressao
): Result<ResultadoCustoImpressao> {
    if (!entradas.filamentoGramas.isFinite() || entradas.filamentoGramas <= 0.0) {
        return Result.failure(IllegalArgumentException(ErroCustoImpressao.FilamentoInvalido.mensagem))
    }
    if (!entradas.precoRoloPorKg.isFinite() || entradas.precoRoloPorKg < 0.0) {
        return Result.failure(IllegalArgumentException(ErroCustoImpressao.PrecoRoloInvalido.mensagem))
    }
    if (!entradas.desperdicioPercentual.isFinite() ||
        entradas.desperdicioPercentual !in 0.0..100.0
    ) {
        return Result.failure(IllegalArgumentException(ErroCustoImpressao.DesperdicioInvalido.mensagem))
    }
    if (!entradas.duracaoHoras.isFinite() || entradas.duracaoHoras < 0.0) {
        return Result.failure(IllegalArgumentException(ErroCustoImpressao.DuracaoInvalida.mensagem))
    }
    if (!entradas.potenciaMediaWatts.isFinite() || entradas.potenciaMediaWatts < 0.0) {
        return Result.failure(IllegalArgumentException(ErroCustoImpressao.PotenciaInvalida.mensagem))
    }
    if (!entradas.tarifaEnergiaPorKwh.isFinite() || entradas.tarifaEnergiaPorKwh < 0.0) {
        return Result.failure(IllegalArgumentException(ErroCustoImpressao.TarifaInvalida.mensagem))
    }

    val filamento = entradas.filamentoGramas * (1.0 + entradas.desperdicioPercentual / 100.0)
    val custoFilamento = filamento / 1000.0 * entradas.precoRoloPorKg
    val energiaKwh = entradas.duracaoHoras * entradas.potenciaMediaWatts / 1000.0
    val custoEnergia = energiaKwh * entradas.tarifaEnergiaPorKwh

    return Result.success(
        ResultadoCustoImpressao(
            filamentoComDesperdicioGramas = filamento,
            custoFilamento = custoFilamento,
            energiaKwh = energiaKwh,
            custoEnergia = custoEnergia,
            custoTotal = custoFilamento + custoEnergia
        )
    )
}
