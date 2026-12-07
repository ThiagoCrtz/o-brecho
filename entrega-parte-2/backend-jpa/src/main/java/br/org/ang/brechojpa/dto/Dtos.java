package br.org.ang.brechojpa.dto;

import br.org.ang.brechojpa.domain.MetodoPagamento;
import br.org.ang.brechojpa.domain.Perfil;
import br.org.ang.brechojpa.domain.StatusProduto;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Contrato HTTP do backend. Os records de entrada carregam as validações
 * (Bean Validation) e os records de saída evitam expor entidades e ciclos JPA.
 * Textos opcionais devem ser enviados como "" (string vazia), nunca null.
 */
public final class Dtos {
    private Dtos() {}

    // ---------- Categoria ----------
    public record CategoriaIn(
            @NotBlank(message = "Informe o nome da categoria.")
            @Size(max = 120, message = "O nome deve ter no máximo 120 caracteres.")
            String nome,
            @NotNull(message = "Envie a descrição (use string vazia se não houver).")
            @Size(max = 500, message = "A descrição deve ter no máximo 500 caracteres.")
            String descricao) {}

    public record CategoriaOut(UUID id, String nome, String descricao) {}

    // ---------- Cliente ----------
    public record ClienteIn(
            @NotBlank(message = "Informe o nome do cliente.")
            @Size(max = 120, message = "O nome deve ter no máximo 120 caracteres.")
            String nome,
            @NotBlank(message = "Informe o telefone.")
            @Pattern(regexp = "[0-9()+ .-]{8,25}",
                    message = "Telefone inválido: use de 8 a 25 caracteres entre números, espaço, +, ( ), ponto ou hífen.")
            String telefone,
            @Email(message = "E-mail inválido.")
            @Size(max = 254, message = "O e-mail deve ter no máximo 254 caracteres.")
            String email,
            @NotNull(message = "Envie as observações (use string vazia se não houver).")
            @Size(max = 1000, message = "As observações devem ter no máximo 1000 caracteres.")
            String observacoes) {}

    public record ClienteOut(UUID id, String nome, String telefone, String email,
                             String observacoes, boolean ativo) {}

    // ---------- Funcionário ----------
    public record FuncionarioIn(
            @NotBlank(message = "Informe o nome do funcionário.")
            @Size(max = 120, message = "O nome deve ter no máximo 120 caracteres.")
            String nome,
            @NotNull(message = "Informe o perfil (ADMINISTRADOR, ATENDENTE ou TRIAGEM).")
            Perfil perfil,
            // Opcional: criação assume true; atualização mantém o valor atual quando omitido.
            Boolean ativo) {}

    public record FuncionarioOut(UUID id, String nome, Perfil perfil, boolean ativo) {}

    // ---------- Doação / Peça ----------
    public record ProdutoDados(
            @NotBlank(message = "Informe o nome da peça.")
            @Size(max = 120, message = "O nome deve ter no máximo 120 caracteres.")
            String nome,
            @NotNull(message = "Envie a descrição (use string vazia se não houver).")
            @Size(max = 1000, message = "A descrição deve ter no máximo 1000 caracteres.")
            String descricao,
            @NotNull(message = "Envie o tamanho (use string vazia se não houver).")
            @Size(max = 30, message = "O tamanho deve ter no máximo 30 caracteres.")
            String tamanho,
            @NotNull(message = "Envie a marca (use 'Sem marca' se não houver).")
            @Size(max = 80, message = "A marca deve ter no máximo 80 caracteres.")
            String marca,
            @NotBlank(message = "Informe a condição da peça (NOVO, BOM, REGULAR ou RUIM).")
            @Size(max = 30, message = "A condição deve ter no máximo 30 caracteres.")
            String condicao,
            @NotNull(message = "Envie as observações (use string vazia se não houver).")
            @Size(max = 1000, message = "As observações devem ter no máximo 1000 caracteres.")
            String observacoes) {}

    public record DoacaoIn(
            @NotBlank(message = "Informe a origem da doação.")
            @Size(max = 160, message = "A origem deve ter no máximo 160 caracteres.")
            String origem,
            @NotNull(message = "Envie as observações (use string vazia se não houver).")
            @Size(max = 1000, message = "As observações devem ter no máximo 1000 caracteres.")
            String observacoes,
            @NotNull(message = "Informe o funcionário que recebeu a doação.")
            UUID recebidaPorId,
            @NotEmpty(message = "Informe ao menos uma peça na doação.")
            @Size(max = 100, message = "Uma doação aceita no máximo 100 peças.")
            List<@NotNull(message = "Peça inválida.") @Valid ProdutoDados> produtos) {}

    public record DoacaoUpdate(
            @NotBlank(message = "Informe a origem da doação.")
            @Size(max = 160, message = "A origem deve ter no máximo 160 caracteres.")
            String origem,
            @NotNull(message = "Envie as observações (use string vazia se não houver).")
            @Size(max = 1000, message = "As observações devem ter no máximo 1000 caracteres.")
            String observacoes) {}

    public record ProdutoIn(
            @NotNull(message = "Informe a doação da peça.")
            UUID doacaoId,
            @NotNull(message = "Informe os dados da peça.")
            @Valid ProdutoDados dados) {}

    public record ProdutoOut(UUID id, UUID doacaoId, String nome, String descricao, String tamanho,
                             String marca, String condicao, UUID categoriaId, String categoria,
                             BigDecimal preco, StatusProduto status, String localizacao,
                             String observacoes) {}

    public record DoacaoOut(UUID id, String origem, String observacoes, Instant recebidaEm,
                            UUID recebidaPorId, List<ProdutoOut> produtos) {}

    // ---------- Triagem ----------
    public record AprovarIn(
            @NotNull(message = "Informe a categoria da peça.")
            UUID categoriaId,
            @NotNull(message = "Informe o preço.")
            @DecimalMin(value = "0.01", message = "O preço deve ser maior que zero.")
            @Digits(integer = 10, fraction = 2, message = "Use no máximo 10 dígitos inteiros e 2 decimais.")
            BigDecimal preco,
            @NotBlank(message = "Informe a localização da peça.")
            @Size(max = 120, message = "A localização deve ter no máximo 120 caracteres.")
            String localizacao) {}

    public record MotivoIn(
            @NotBlank(message = "Informe a justificativa.")
            @Size(max = 1000, message = "A justificativa deve ter no máximo 1000 caracteres.")
            String motivo) {}

    public record LocalizacaoIn(
            @NotBlank(message = "Informe a localização.")
            @Size(max = 120, message = "A localização deve ter no máximo 120 caracteres.")
            String localizacao) {}

    // ---------- Venda ----------
    public record VendaIn(
            @NotNull(message = "Informe o cliente.")
            UUID clienteId,
            @NotNull(message = "Informe o funcionário responsável.")
            UUID funcionarioId,
            @NotEmpty(message = "Informe ao menos uma peça na venda.")
            @Size(max = 100, message = "Uma venda aceita no máximo 100 peças.")
            List<@NotNull(message = "Peça inválida.") UUID> produtoIds,
            @NotNull(message = "Informe a forma de pagamento.")
            MetodoPagamento metodo) {}

    public record ItemOut(UUID id, UUID produtoId, String produto,
                          BigDecimal precoOriginal, BigDecimal precoUnitario) {}

    public record PagamentoOut(UUID id, MetodoPagamento metodo, BigDecimal valor, Instant pagoEm) {}

    public record VendaOut(UUID id, UUID clienteId, String cliente, UUID funcionarioId,
                           Instant criadaEm, BigDecimal total, List<ItemOut> itens,
                           PagamentoOut pagamento) {}
}
