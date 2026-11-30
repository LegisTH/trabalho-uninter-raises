
package com.rede.rede_restaurantes.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Entidade responsável por registrar as entradas e saídas
 * de produtos no estoque das unidades da rede.
 */
@Entity
@Table(name = "movimentacao_estoque")
@Getter
@Setter
@NoArgsConstructor
public class MovimentacaoEstoque {

    // Identificador único da movimentação de estoque.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Identifica o registro de estoque relacionado à movimentação.
    @NotNull(message = "O estoque é obrigatório")
    @Column(name = "estoque_id", nullable = false)
    private Long estoqueId;

    // Identifica o usuário responsável pela movimentação.
    @NotNull(message = "O usuário é obrigatório")
    @Column(name = "usuario_id", nullable = false)
    private Long usuarioId;

    // Tipo da movimentação realizada, como entrada ou saída.
    @NotBlank(message = "O tipo de movimentação é obrigatório")
    @Column(nullable = false)
    private String tipo;

    // Quantidade de produtos movimentada. Deve ser maior que zero.
    @NotNull(message = "A quantidade é obrigatória")
    @Positive(message = "A quantidade deve ser maior que zero")
    @Column(nullable = false)
    private Integer quantidade;

    // Motivo opcional que explica a movimentação realizada.
    private String motivo;

    // Data e horário em que a movimentação foi registrada.
    @Column(name = "feito_em", nullable = false)
    private LocalDateTime feitoEm;

    /**
     * Executado automaticamente antes de inserir um novo registro.
     * Define a data e o horário atuais caso não tenham sido informados.
     */
    @PrePersist
    public void prePersist() {
        if (feitoEm == null) {
            feitoEm = LocalDateTime.now();
        }
    }
}
