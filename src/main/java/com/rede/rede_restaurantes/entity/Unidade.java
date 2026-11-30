
package com.rede.rede_restaurantes.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Entidade responsável por representar as unidades
 * que fazem parte da rede de restaurantes.
 */
@Entity
@Table(name = "unidade")
@Getter
@Setter
@NoArgsConstructor
public class Unidade {

    // Identificador único da unidade no banco de dados.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Nome da unidade. Não pode ficar vazio.
    @NotBlank(message = "O nome da unidade é obrigatório")
    @Column(nullable = false)
    private String nome;

    // Endereço onde a unidade está localizada.
    private String endereco;

    // Telefone de contato da unidade.
    private String telefone;

    // Indica se a unidade está ativa e em funcionamento no sistema.
    // Por padrão, uma nova unidade é cadastrada como ativa.
    @NotNull(message = "O status da unidade é obrigatório")
    @Column(nullable = false)
    private Boolean ativo = true;
}
