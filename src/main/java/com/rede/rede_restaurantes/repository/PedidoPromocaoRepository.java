
package com.rede.rede_restaurantes.repository;

import com.rede.rede_restaurantes.entity.PedidoPromocao;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Repositório responsável pelo acesso aos dados das associações
 * entre pedidos e promoções.
 *
 * Permite consultar as promoções aplicadas aos pedidos e verificar
 * a existência de vínculos entre essas entidades.
 * Herda do JpaRepository as operações básicas de persistência e consulta.
 */
public interface PedidoPromocaoRepository extends JpaRepository<PedidoPromocao, Long> {

    /**
     * Busca todas as promoções associadas a um pedido específico.
     *
     * @param pedidoId identificador do pedido.
     * @return lista de associações entre o pedido e suas promoções.
     */
    List<PedidoPromocao> findByPedidoId(Long pedidoId);

    /**
     * Busca todos os pedidos que possuem vínculo com uma promoção específica.
     *
     * @param promocaoId identificador da promoção.
     * @return lista de associações relacionadas à promoção informada.
     */
    List<PedidoPromocao> findByPromocaoId(Long promocaoId);

    /**
     * Verifica se uma promoção específica já está associada a determinado pedido.
     *
     * @param pedidoId identificador do pedido.
     * @param promocaoId identificador da promoção.
     * @return true se a associação existir ou false caso contrário.
     */
    boolean existsByPedidoIdAndPromocaoId(Long pedidoId, Long promocaoId);

    /**
     * Verifica se uma promoção está vinculada a pelo menos um pedido.
     *
     * @param promocaoId identificador da promoção.
     * @return true se existir algum pedido associado à promoção ou false caso contrário.
     */
    boolean existsByPromocaoId(Long promocaoId);
}
