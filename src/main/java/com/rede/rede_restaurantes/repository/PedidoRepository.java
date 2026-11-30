
package com.rede.rede_restaurantes.repository;

import com.rede.rede_restaurantes.entity.Pedido;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Repositório responsável pelo acesso aos dados dos pedidos realizados
 * na rede de restaurantes.
 *
 * Permite consultar pedidos por usuário, unidade, status e canal de pedido.
 * Também herda do JpaRepository as operações básicas de persistência,
 * consulta, atualização e exclusão.
 */
public interface PedidoRepository extends JpaRepository<Pedido, Long> {

    /**
     * Busca todos os pedidos realizados por um usuário específico.
     *
     * @param usuarioId identificador do usuário que realizou os pedidos.
     * @return lista de pedidos associados ao usuário informado.
     */
    List<Pedido> findByUsuarioId(Long usuarioId);

    /**
     * Busca todos os pedidos registrados em uma unidade específica da rede.
     *
     * @param unidadeId identificador da unidade.
     * @return lista de pedidos associados à unidade informada.
     */
    List<Pedido> findByUnidadeId(Long unidadeId);

    /**
     * Busca todos os pedidos que possuem determinado status.
     *
     * @param status situação atual dos pedidos que serão consultados.
     * @return lista de pedidos com o status informado.
     */
    List<Pedido> findByStatus(String status);

    /**
     * Busca todos os pedidos realizados por um determinado canal.
     *
     * Permite consultar pedidos de acordo com sua origem, como atendimento
     * presencial ou pedido realizado por meio de uma plataforma digital.
     *
     * @param canalPedido canal utilizado para realizar o pedido.
     * @return lista de pedidos registrados pelo canal informado.
     */
    List<Pedido> findByCanalPedido(String canalPedido);
}
