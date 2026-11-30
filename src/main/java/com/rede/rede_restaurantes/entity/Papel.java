
package com.rede.rede_restaurantes.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

/**
 * Entidade responsável por representar os papéis
 * e níveis de acesso dos usuários no sistema.
 */
@Entity
@Table(name = "papel")
@Getter
@Setter
@NoArgsConstructor
public class Papel {

    // Identificador único do papel no banco de dados.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Nome do papel, como ADMINISTRADOR, CLIENTE ou COZINHEIRO.
    // Não pode ficar vazio e deve ser único no sistema.
    @NotBlank(message = "O nome do papel é obrigatório")
    @Column(nullable = false, unique = true)
    private String nome;
}
