
package com.rede.rede_restaurantes.repository;

import com.rede.rede_restaurantes.entity.ItemPedido;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Repositório responsável pelo acesso aos dados dos itens que compõem os pedidos.
 *
 * Herda do JpaRepository as operações básicas de consulta e persistência
 * da entidade ItemPedido.
 */
public interface ItemPedidoRepository extends JpaRepository<ItemPedido, Long> {

    /**
     * Busca todos os itens pertencentes a um pedido específico.
     *
     * @param pedidoId identificador do pedido.
     * @return lista de itens associados ao pedido informado.
     */
    List<ItemPedido> findByPedidoId(Long pedidoId);

    /**
     * Busca todos os itens de pedidos relacionados a um produto de uma unidade.
     *
     * @param produtoUnidadeId identificador da associação entre produto e unidade.
     * @return lista de itens de pedidos relacionados ao produto da unidade informada.
     */
    List<ItemPedido> findByProdutoUnidadeId(Long produtoUnidadeId);
}
