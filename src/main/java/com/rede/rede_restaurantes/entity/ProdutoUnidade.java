
package com.rede.rede_restaurantes.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Entidade responsável por relacionar os produtos às unidades
 * e armazenar informações específicas dessa relação.
 */
@Entity
@Table(
    name = "produto_unidade",
    uniqueConstraints = {
        // Impede que o mesmo produto seja cadastrado duas vezes na mesma unidade.
        @UniqueConstraint(columnNames = {"produto_id", "unidade_id"})
    }
)
@Getter
@Setter
@NoArgsConstructor
public class ProdutoUnidade {

    // Identificador único do vínculo entre produto e unidade.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Identifica o produto disponibilizado na unidade.
    @NotNull(message = "O produto é obrigatório")
    @Column(name = "produto_id", nullable = false)
    private Long produtoId;

    // Identifica a unidade da rede onde o produto é oferecido.
    @NotNull(message = "A unidade é obrigatória")
    @Column(name = "unidade_id", nullable = false)
    private Long unidadeId;

    // Preço do produto na unidade. Deve ser maior que zero.
    @NotNull(message = "O preço é obrigatório")
    @DecimalMin(value = "0.01", message = "O preço deve ser maior que zero")
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal preco;

    // Indica se o produto está disponível para venda nesta unidade.
    // Por padrão, o produto é cadastrado como disponível.
    @Column(nullable = false)
    private Boolean disponivel = true;
}
