
package com.rede.rede_restaurantes.repository;

import com.rede.rede_restaurantes.entity.Estoque;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Repositório responsável pelo acesso aos dados de estoque dos produtos
 * disponíveis nas unidades da rede de restaurantes.
 *
 * Herda do JpaRepository as operações básicas de consulta e persistência
 * da entidade Estoque.
 */
public interface EstoqueRepository extends JpaRepository<Estoque, Long> {

    /**
     * Busca o registro de estoque associado a um produto de uma unidade específica.
     *
     * @param produtoUnidadeId identificador da associação entre produto e unidade.
     * @return Optional contendo o estoque encontrado ou vazio caso não exista.
     */
    Optional<Estoque> findByProdutoUnidadeId(Long produtoUnidadeId);
}
