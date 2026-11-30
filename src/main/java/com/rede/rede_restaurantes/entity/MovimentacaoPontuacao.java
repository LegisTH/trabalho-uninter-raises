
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
 * Entidade responsável por registrar as movimentações
 * de pontos realizadas no programa de fidelidade.
 */
@Entity
@Table(name = "movimentacao_pontuacao")
@Getter
@Setter
@NoArgsConstructor
public class MovimentacaoPontuacao {

    // Identificador único da movimentação de pontos.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Identifica a carteira de pontuação relacionada à movimentação.
    @NotNull(message = "A carteira é obrigatória")
    @Column(name = "carteira_id", nullable = false)
    private Long carteiraId;

    // Identifica o pedido relacionado à movimentação, quando houver.
    @Column(name = "pedido_id")
    private Long pedidoId;

    // Tipo da movimentação, como crédito ou débito de pontos.
    @NotBlank(message = "O tipo de movimentação é obrigatório")
    @Column(nullable = false)
    private String tipo;

    // Quantidade de pontos movimentada. Deve ser maior que zero.
    @NotNull(message = "A quantidade de pontos é obrigatória")
    @Positive(message = "A quantidade de pontos deve ser maior que zero")
    @Column(nullable = false)
    private Integer quantidade;

    // Descrição opcional para explicar o motivo da movimentação.
    private String descricao;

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
