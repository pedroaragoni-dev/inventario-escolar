package br.com.pedroaragoni.inventario.dto;

public record DashboardLocalizacaoResponse(
        Long localizacaoId,
        String nome,
        long quantidade
) {
}