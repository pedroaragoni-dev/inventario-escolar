package br.com.pedroaragoni.inventario.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CarrinhoForm(

        @NotBlank(message = "O nome do carrinho é obrigatório")
        @Size(max = 100, message = "O nome deve possuir no máximo 100 caracteres")
        String nome,

        @NotNull(message = "Selecione uma localização")
        Long localizacaoId,

        @NotNull(message = "Informe a capacidade do carrinho")
        @Min(value = 1, message = "A capacidade deve ser maior que zero")
        Integer capacidadeEquipamentos,

        @NotNull(message = "Informe a quantidade de carregadores")
        @Min(value = 0, message = "A quantidade não pode ser negativa")
        Integer quantidadeCarregadores,

        @Size(max = 2000, message = "As observações devem possuir no máximo 2000 caracteres")
        String observacoes

) {
}