
package com.rede.rede_restaurantes.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Entidade responsável por armazenar e controlar
 * a quantidade disponível de cada produto em uma unidade.
 */
@Entity
@Table(
    name = "estoque",
    uniqueConstraints = {
        // Garante que cada produto da unidade tenha apenas um registro de estoque.
        @UniqueConstraint(columnNames = {"produto_unidade_id"})
    }
)
@Getter
@Setter
@NoArgsConstructor
public class Estoque {

    // Identificador único do registro de estoque.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Identifica o produto vinculado à unidade da rede.
    @NotNull(message = "O produto da unidade é obrigatório")
    @Column(name = "produto_unidade_id", nullable = false)
    private Long produtoUnidadeId;

    // Quantidade disponível atualmente. Não pode ser negativa.
    @NotNull(message = "A quantidade atual é obrigatória")
    @PositiveOrZero(message = "A quantidade atual não pode ser negativa")
    @Column(name = "quantidade_atual", nullable = false)
    private Integer quantidadeAtual;

    // Quantidade mínima definida para o controle do estoque.
    @NotNull(message = "O estoque mínimo é obrigatório")
    @PositiveOrZero(message = "O estoque mínimo não pode ser negativo")
    @Column(name = "estoque_minimo", nullable = false)
    private Integer estoqueMinimo;

    // Data e horário da última atualização do estoque.
    @Column(name = "atualizado_em")
    private LocalDateTime atualizadoEm;

    /**
     * Executado automaticamente antes de inserir ou atualizar
     * o registro no banco de dados.
     * Mantém a data e o horário da última atualização atualizados.
     */
    @PrePersist
    @PreUpdate
    public void atualizarData() {
        atualizadoEm = LocalDateTime.now();
    }
}
