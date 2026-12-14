package br.com.pedroaragoni.inventario.dto;

public record DashboardResumoResponse(
        long totalEquipamentos,
        long equipamentosAtivos,
        long equipamentosInativos,
        long equipamentosOk,
        long equipamentosAtencao,
        long equipamentosCriticos
) {
}