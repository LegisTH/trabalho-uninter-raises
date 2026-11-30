
package com.rede.rede_restaurantes.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

/**
 * Entidade responsável por relacionar as promoções
 * aos produtos que podem receber os descontos.
 */
@Entity
@Table(
    name = "promocao_produto",
    uniqueConstraints = {
        // Impede que o mesmo produto seja associado duas vezes à mesma promoção.
        @UniqueConstraint(columnNames = {"promocao_id", "produto_id"})
    }
)
@Getter
@Setter
@NoArgsConstructor
public class PromocaoProduto {

    // Identificador único do relacionamento entre promoção e produto.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Identifica a promoção relacionada ao produto.
    @NotNull(message = "A promoção é obrigatória")
    @Column(name = "promocao_id", nullable = false)
    private Long promocaoId;

    // Identifica o produto que participa da promoção.
    @NotNull(message = "O produto é obrigatório")
    @Column(name = "produto_id", nullable = false)
    private Long produtoId;
}
