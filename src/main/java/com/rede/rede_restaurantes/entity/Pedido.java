
package com.rede.rede_restaurantes.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.DecimalMin;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Entidade responsável por representar os pedidos realizados
 * pelos usuários nas unidades da rede de restaurantes.
 */
@Entity
@Table(name = "pedido")
@Getter
@Setter
@NoArgsConstructor
public class Pedido {

    // Identificador único do pedido.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Identifica o usuário que realizou o pedido.
    @NotNull(message = "O usuário é obrigatório")
    @Column(name = "usuario_id", nullable = false)
    private Long usuarioId;

    // Identifica a unidade da rede responsável pelo pedido.
    @NotNull(message = "A unidade é obrigatória")
    @Column(name = "unidade_id", nullable = false)
    private Long unidadeId;

    // Canal utilizado para realizar o pedido, como aplicativo ou atendimento presencial.
    @NotBlank(message = "O canal do pedido é obrigatório")
    @Column(name = "canal_pedido", nullable = false)
    private String canalPedido;

    // Soma dos valores dos itens antes da aplicação dos descontos.
    @NotNull(message = "O subtotal é obrigatório")
    @DecimalMin(value = "0.00", message = "O subtotal não pode ser negativo")
    @Column(name = "valor_subtotal", nullable = false, precision = 10, scale = 2)
    private BigDecimal valorSubtotal;

    // Valor total de desconto aplicado ao pedido.
    @NotNull(message = "O desconto é obrigatório")
    @DecimalMin(value = "0.00", message = "O desconto não pode ser negativo")
    @Column(name = "valor_desconto", nullable = false, precision = 10, scale = 2)
    private BigDecimal valorDesconto;

    // Valor final do pedido após a aplicação dos descontos.
    @NotNull(message = "O valor total é obrigatório")
    @DecimalMin(value = "0.00", message = "O valor total não pode ser negativo")
    @Column(name = "valor_total", nullable = false, precision = 10, scale = 2)
    private BigDecimal valorTotal;

    // Observação opcional informada sobre o pedido.
    private String observacao;

    // Data e horário em que o pedido foi criado.
    @Column(name = "feito_em", nullable = false)
    private LocalDateTime feitoEm;

    // Data e horário da última atualização do pedido.
    @Column(name = "atualizado_em")
    private LocalDateTime atualizadoEm;

    // Situação atual do pedido, como COZINHA, PRONTO, ENTREGUE ou CANCELADO.
    @NotBlank(message = "O status do pedido é obrigatório")
    @Column(nullable = false)
    private String status;

    /**
     * Executado automaticamente antes de inserir um novo pedido.
     * Define a data de criação, caso ainda não tenha sido informada,
     * e registra o horário da última atualização.
     */
    @PrePersist
    public void prePersist() {
        LocalDateTime agora = LocalDateTime.now();

        if (feitoEm == null) {
            feitoEm = agora;
        }

        atualizadoEm = agora;
    }

    /**
     * Executado automaticamente antes de atualizar o pedido.
     * Atualiza a data e o horário da última modificação.
     */
    @PreUpdate
    public void preUpdate() {
        atualizadoEm = LocalDateTime.now();
    }
}
