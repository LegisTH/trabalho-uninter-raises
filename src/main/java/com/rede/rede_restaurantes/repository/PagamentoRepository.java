
package com.rede.rede_restaurantes.repository;

import com.rede.rede_restaurantes.entity.Pagamento;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * Repositório responsável pelo acesso aos dados dos pagamentos realizados
 * ou solicitados no sistema da rede de restaurantes.
 *
 * Permite consultar pagamentos por pedido, identificadores externos,
 * chaves de idempotência e status, além de verificar a existência
 * de pagamentos em determinadas condições.
 * Herda do JpaRepository as operações básicas de persistência e consulta.
 */
public interface PagamentoRepository extends JpaRepository<Pagamento, Long> {

    /**
     * Busca todos os pagamentos associados a um pedido específico.
     *
     * @param pedidoId identificador do pedido.
     * @return lista de pagamentos relacionados ao pedido informado.
     */
    List<Pagamento> findByPedidoId(Long pedidoId);

    /**
     * Busca um pagamento pelo identificador fornecido pelo serviço externo.
     *
     * @param identificadorExterno identificador do pagamento no serviço externo.
     * @return Optional contendo o pagamento encontrado ou vazio caso não exista.
     */
    Optional<Pagamento> findByIdentificadorExterno(String identificadorExterno);

    /**
     * Busca um pagamento pela sua chave de idempotência.
     *
     * Essa chave permite identificar solicitações repetidas e evitar
     * o processamento duplicado de uma mesma operação de pagamento.
     *
     * @param chaveIdempotencia chave utilizada para identificar a solicitação.
     * @return Optional contendo o pagamento encontrado ou vazio caso não exista.
     */
    Optional<Pagamento> findByChaveIdempotencia(String chaveIdempotencia);

    /**
     * Busca todos os pagamentos que possuem determinado status.
     *
     * @param status situação atual dos pagamentos que serão consultados.
     * @return lista de pagamentos com o status informado.
     */
    List<Pagamento> findByStatus(String status);

    /**
     * Verifica se um pedido possui algum pagamento com um dos status informados.
     *
     * @param pedidoId identificador do pedido.
     * @param status lista de status que serão considerados na verificação.
     * @return true se existir algum pagamento correspondente ou false caso contrário.
     */
    boolean existsByPedidoIdAndStatusIn(
            Long pedidoId,
            List<String> status
    );

    /**
     * Verifica se um pedido possui algum pagamento com um dos status informados,
     * desconsiderando um pagamento específico pelo seu identificador.
     *
     * Esse método é útil em operações de atualização, nas quais o próprio
     * pagamento não deve ser considerado como um registro duplicado.
     *
     * @param pedidoId identificador do pedido.
     * @param status lista de status que serão considerados na verificação.
     * @param id identificador do pagamento que deve ser ignorado.
     * @return true se existir outro pagamento correspondente ou false caso contrário.
     */
    boolean existsByPedidoIdAndStatusInAndIdNot(
            Long pedidoId,
            List<String> status,
            Long id
    );
}
