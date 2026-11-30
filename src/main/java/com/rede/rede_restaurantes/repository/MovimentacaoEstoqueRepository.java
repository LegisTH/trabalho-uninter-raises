
package com.rede.rede_restaurantes.repository;

import com.rede.rede_restaurantes.entity.MovimentacaoEstoque;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Repositório responsável pelo acesso aos registros de movimentação de estoque.
 *
 * Permite consultar as movimentações realizadas no estoque dos produtos,
 * incluindo entradas, saídas e os usuários responsáveis pelas operações.
 * Herda do JpaRepository as operações básicas de persistência e consulta.
 */
public interface MovimentacaoEstoqueRepository extends JpaRepository<MovimentacaoEstoque, Long> {

    /**
     * Busca todas as movimentações relacionadas a um registro de estoque específico.
     *
     * @param estoqueId identificador do registro de estoque.
     * @return lista de movimentações associadas ao estoque informado.
     */
    List<MovimentacaoEstoque> findByEstoqueId(Long estoqueId);

    /**
     * Busca todas as movimentações realizadas por um usuário específico.
     *
     * @param usuarioId identificador do usuário responsável pelas movimentações.
     * @return lista de movimentações realizadas pelo usuário informado.
     */
    List<MovimentacaoEstoque> findByUsuarioId(Long usuarioId);
}
