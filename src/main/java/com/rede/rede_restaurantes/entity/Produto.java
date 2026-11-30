
package com.rede.rede_restaurantes.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

/**
 * Entidade responsável por representar os produtos
 * cadastrados no catálogo da rede de restaurantes.
 */
@Entity
@Table(name = "produto")
@Getter
@Setter
@NoArgsConstructor
public class Produto {

    // Identificador único do produto.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Identifica a categoria à qual o produto pertence.
    @NotNull(message = "A categoria do produto é obrigatória")
    @Column(name = "categoria_id", nullable = false)
    private Long categoriaId;

    // Nome do produto. Não pode ficar vazio.
    @NotBlank(message = "O nome do produto é obrigatório")
    @Column(nullable = false)
    private String nome;

    // Descrição opcional com informações adicionais sobre o produto.
    private String descricao;

    // Indica se o produto está ativo e disponível para utilização no sistema.
    // Por padrão, um novo produto é cadastrado como ativo.
    @NotNull(message = "O status do produto é obrigatório")
    @Column(nullable = false)
    private Boolean ativo = true;
}
