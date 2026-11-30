
package com.rede.rede_restaurantes.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Entidade responsável por registrar o consentimento do usuário
 * em relação à participação no programa de fidelidade para fins de segurança.
 */
@Entity
@Table(name = "consentimento_fidelidade")
@Getter
@Setter
@NoArgsConstructor
public class ConsentimentoFidelidade {

    // Identificador único do registro de consentimento.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Identificador do usuário relacionado ao consentimento.
    @NotNull(message = "O usuário é obrigatório")
    @Column(name = "usuario_id", nullable = false)
    private Long usuarioId;

    // Informa se o usuário aceitou participar do programa de fidelidade.
    @NotNull(message = "É necessário informar se o consentimento foi aceito")
    @Column(nullable = false)
    private Boolean aceito;

    // Data e horário em que o consentimento foi registrado.
    @Column(name = "data_consentimento")
    private LocalDateTime dataConsentimento;

    // Data e horário da última atualização do registro.
    @Column(name = "atualizado_em")
    private LocalDateTime atualizadoEm;

    /**
     * Executado automaticamente antes de salvar um novo registro.
     * Preenche as datas caso necessário e registra o horário da criação.
     */
    @PrePersist
    public void prePersist() {
        LocalDateTime agora = LocalDateTime.now();

        if (dataConsentimento == null) {
            dataConsentimento = agora;
        }

        atualizadoEm = agora;
    }

    /**
     * Executado automaticamente antes de atualizar o registro.
     * Atualiza a data e o horário da última modificação.
     */
    @PreUpdate
    public void preUpdate() {
        atualizadoEm = LocalDateTime.now();
    }
}
