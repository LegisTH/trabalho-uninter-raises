
package com.rede.rede_restaurantes.repository;

import com.rede.rede_restaurantes.entity.MovimentacaoPontuacao;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Repositório responsável pelo acesso aos registros de movimentação
 * de pontos do programa de fidelização.
 *
 * Permite consultar o histórico de pontos acumulados ou utilizados
 * pelos usuários, além de relacionar movimentações aos pedidos.
 * Herda do JpaRepository as operações básicas de persistência e consulta.
 */
public interface MovimentacaoPontuacaoRepository extends JpaRepository<MovimentacaoPontuacao, Long> {

    /**
     * Busca todas as movimentações de pontos associadas a uma carteira específica.
     *
     * @param carteiraId identificador da carteira de pontuação.
     * @return lista de movimentações vinculadas à carteira informada.
     */
    List<MovimentacaoPontuacao> findByCarteiraId(Long carteiraId);

    /**
     * Busca todas as movimentações de pontos relacionadas a um pedido específico.
     *
     * @param pedidoId identificador do pedido.
     * @return lista de movimentações vinculadas ao pedido informado.
     */
    List<MovimentacaoPontuacao> findByPedidoId(Long pedidoId);
}
