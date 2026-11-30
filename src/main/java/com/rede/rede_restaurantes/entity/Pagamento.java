
package com.rede.rede_restaurantes.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.DecimalMin;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Entidade responsável por armazenar os dados dos pagamentos
 * realizados ou solicitados para os pedidos do sistema.
 */
@Entity
@Table(name = "pagamento")
@Getter
@Setter
@NoArgsConstructor
public class Pagamento {

    // Identificador único do pagamento.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Identifica o pedido ao qual o pagamento está relacionado.
    @NotNull(message = "O pedido é obrigatório")
    @Column(name = "pedido_id", nullable = false)
    private Long pedidoId;

    // Código de identificação fornecido pelo serviço externo de pagamento.
    @Column(name = "identificador_externo")
    private String identificadorExterno;

    // Chave utilizada para evitar o processamento duplicado de uma solicitação.
    @Column(name = "chave_idempotencia", unique = true)
    private String chaveIdempotencia;

    // Método utilizado para realizar o pagamento.
    @NotBlank(message = "O método de pagamento é obrigatório")
    @Column(name = "metodo_pagamento", nullable = false)
    private String metodoPagamento;

    // Situação atual do pagamento, como pendente, aprovado ou recusado.
    @NotBlank(message = "O status do pagamento é obrigatório")
    @Column(nullable = false)
    private String status;

    // Valor monetário do pagamento. Deve ser maior que zero.
    @NotNull(message = "O valor do pagamento é obrigatório")
    @DecimalMin(value = "0.01", message = "O valor do pagamento deve ser maior que zero")
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal valor;

    // Dados enviados ao serviço externo de pagamento, armazenados em JSONB.
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "payload_enviado", columnDefinition = "jsonb")
    private String payloadEnviado;

    // Dados retornados pelo serviço externo de pagamento, armazenados em JSONB.
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "payload_retorno", columnDefinition = "jsonb")
    private String payloadRetorno;

    // Data e horário em que o pagamento foi registrado.
    @Column(name = "feito_em")
    private LocalDateTime feitoEm;

    // Data e horário da última atualização do pagamento.
    @Column(name = "atualizado_em")
    private LocalDateTime atualizadoEm;

    /**
     * Executado automaticamente antes de inserir um novo pagamento.
     * Define a data de criação, caso ainda não tenha sido informada,
     * e registra o horário da última atualização.
     */
    @PrePersist
    public void prePersist() {
        if (feitoEm == null) {
            feitoEm = LocalDateTime.now();
        }

        atualizadoEm = LocalDateTime.now();
    }

    /**
     * Executado automaticamente antes de atualizar um pagamento.
     * Atualiza a data e o horário da última modificação.
     */
    @PreUpdate
    public void preUpdate() {
        atualizadoEm = LocalDateTime.now();
    }
}
