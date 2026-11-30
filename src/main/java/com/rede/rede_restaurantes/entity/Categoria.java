
package com.rede.rede_restaurantes.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

/**
 * Entidade responsável por representar as categorias
 * utilizadas para organizar os produtos do sistema.
 */
@Entity
@Table(name = "categoria")
@Getter
@Setter
@NoArgsConstructor
public class Categoria {

    // Identificador único da categoria no banco de dados.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Nome da categoria. Não pode ser nulo nem conter apenas espaços.
    @NotBlank(message = "O nome da categoria é obrigatório")
    @Column(nullable = false)
    private String nome;

    // Descrição opcional para fornecer mais detalhes sobre a categoria.
    private String descricao;

    // Indica se a categoria está ativa e pode ser utilizada no sistema.
    // Por padrão, uma nova categoria é criada como ativa.
    @NotNull(message = "O status da categoria é obrigatório")
    @Column(nullable = false)
    private Boolean ativo = true;
}
