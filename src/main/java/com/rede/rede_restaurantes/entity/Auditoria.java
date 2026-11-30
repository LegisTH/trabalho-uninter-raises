
package com.rede.rede_restaurantes.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Entidade responsável por armazenar os registros de auditoria
 * das operações realizadas no sistema para fins de segurança dos usuários e do sistema.
 */
@Entity
@Table(name = "auditoria")
@Getter
@Setter
@NoArgsConstructor
public class Auditoria {

    // Identificador único do registro de auditoria.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Identificador do usuário responsável pela operação.
    private Long usuarioId;

    // Ação realizada dentro do sistema. O campo não pode ficar vazio.
    @NotBlank(message = "A ação da auditoria é obrigatória")
    @Column(nullable = false)
    private String acao;

    // Nome da entidade ou tabela afetada pela operação.
    private String entidadeAfetada;

    // Identificador do registro que sofreu a alteração.
    private Long registroId;

    // Data e horário em que a operação foi feita.
    @Column(name = "feito_em", nullable = false)
    private LocalDateTime feitoEm;

    /**
     * Executado automaticamente antes da inserção no banco de dados.
     * Define a data e o horário atuais caso nenhum valor tenha sido informado.
     */
    @PrePersist
    public void prePersist() {
        if (feitoEm == null) {
            feitoEm = LocalDateTime.now();
        }
    }
}
