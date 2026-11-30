
package com.rede.rede_restaurantes.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Entidade responsável por armazenar a carteira de pontos
 * de cada usuário participante do programa de fidelidade para fins de identificar usuários confiáveis.
 */
@Entity
@Table(name = "carteira_pontuacao")
@Getter
@Setter
@NoArgsConstructor
public class CarteiraPontuacao {

    // Identificador único da carteira de pontuação.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Identificador do usuário proprietário da carteira.
    // Cada usuário pode possuir apenas uma carteira.
    @NotNull(message = "O usuário é obrigatório")
    @Column(name = "usuario_id", nullable = false, unique = true)
    private Long usuarioId;

    // Quantidade de pontos disponíveis para a carteira.
    // O saldo começa em zero e não pode ser negativo.
    @NotNull(message = "O saldo é obrigatório")
    @PositiveOrZero(message = "O saldo não pode ser negativo")
    @Column(nullable = false)
    private Integer saldo = 0;

    // Data e horário da última atualização da carteira.
    @Column(name = "atualizado_em")
    private LocalDateTime atualizadoEm;

    /**
     * Executado automaticamente antes de inserir ou atualizar
     * a carteira no banco de dados.
     * Atualiza a data e o horário da última modificação.
     */
    @PrePersist
    @PreUpdate
    public void atualizarData() {
        atualizadoEm = LocalDateTime.now();
    }
}
