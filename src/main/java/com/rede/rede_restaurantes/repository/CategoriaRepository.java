
package com.rede.rede_restaurantes.repository;

import com.rede.rede_restaurantes.entity.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repositório responsável pelo acesso aos dados das categorias de produtos.
 *
 * Herda do JpaRepository as operações básicas de consulta e persistência
 * da entidade Categoria.
 */
public interface CategoriaRepository extends JpaRepository<Categoria, Long> {

    /**
     * Verifica se já existe uma categoria cadastrada com o nome informado.
     *
     * @param nome nome da categoria que será verificado.
     * @return true se a categoria existir ou false caso contrário.
     */
    boolean existsByNome(String nome);
}
