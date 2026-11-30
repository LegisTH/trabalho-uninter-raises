
package com.rede.rede_restaurantes.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

/**
 * Entidade responsável por relacionar os pedidos
 * às promoções aplicadas a eles.
 */
@Entity
@Table(
    name = "pedido_promocao",
    uniqueConstraints = {
        // Impede que a mesma promoção seja vinculada duas vezes ao mesmo pedido.
        @UniqueConstraint(columnNames = {"pedido_id", "promocao_id"})
    }
)
@Getter
@Setter
@NoArgsConstructor
public class PedidoPromocao {

    // Identificador único do relacionamento entre pedido e promoção.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Identifica o pedido que recebeu a promoção.
    @NotNull(message = "O pedido é obrigatório")
    @Positive(message = "O ID do pedido deve ser maior que zero")
    @Column(name = "pedido_id", nullable = false)
    private Long pedidoId;

    // Identifica a promoção aplicada ao pedido.
    @NotNull(message = "A promoção é obrigatória")
    @Positive(message = "O ID da promoção deve ser maior que zero")
    @Column(name = "promocao_id", nullable = false)
    private Long promocaoId;
}
