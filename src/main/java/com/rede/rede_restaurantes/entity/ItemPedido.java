
package com.rede.rede_restaurantes.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Positive;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Entidade responsável por representar cada produto
 * incluído em um pedido realizado no sistema.
 */
@Entity
@Table(name = "item_pedido")
@Getter
@Setter
@NoArgsConstructor
public class ItemPedido {

    // Identificador único do item do pedido.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Identifica o pedido ao qual este item pertence.
    @NotNull(message = "O pedido é obrigatório")
    @Column(name = "pedido_id", nullable = false)
    private Long pedidoId;

    // Identifica o produto vinculado à unidade da rede.
    @NotNull(message = "O produto da unidade é obrigatório")
    @Column(name = "produto_unidade_id", nullable = false)
    private Long produtoUnidadeId;

    // Quantidade do produto solicitada no pedido.
    // Deve ser obrigatoriamente maior que zero.
    @NotNull(message = "A quantidade é obrigatória")
    @Positive(message = "A quantidade deve ser maior que zero")
    @Column(nullable = false)
    private Integer quantidade;

    // Preço de uma unidade do produto no momento do pedido.
    @NotNull(message = "O preço unitário é obrigatório")
    @DecimalMin(value = "0.01", message = "O preço unitário deve ser maior que zero")
    @Column(name = "preco_unitario", nullable = false, precision = 10, scale = 2)
    private BigDecimal precoUnitario;

    // Valor total deste item, considerando quantidade e preço unitário.
    @NotNull(message = "O subtotal é obrigatório")
    @DecimalMin(value = "0.00", message = "O subtotal não pode ser negativo")
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal subtotal;

    // Observação opcional sobre o produto ou seu preparo.
    private String observacao;
}
