
package com.rede.rede_restaurantes.service;

import com.rede.rede_restaurantes.entity.Pedido;
import com.rede.rede_restaurantes.entity.PedidoPromocao;
import com.rede.rede_restaurantes.entity.Promocao;
import com.rede.rede_restaurantes.repository.PedidoPromocaoRepository;
import com.rede.rede_restaurantes.repository.PedidoRepository;
import com.rede.rede_restaurantes.repository.PromocaoRepository;

import jakarta.persistence.EntityNotFoundException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Service responsável pelo gerenciamento das associações entre pedidos e promoções.
 *
 * Permite consultar, associar e remover promoções dos pedidos,
 * além de recalcular os descontos e o valor total sempre que
 * uma associação é criada ou removida.
 */
@Service
public class PedidoPromocaoService {

    // Repositório responsável pelas operações com associações entre pedidos e promoções.
    private final PedidoPromocaoRepository pedidoPromocaoRepository;

    // Repositório utilizado para consultar e atualizar os pedidos.
    private final PedidoRepository pedidoRepository;

    // Repositório responsável pela consulta das promoções cadastradas.
    private final PromocaoRepository promocaoRepository;

    /**
     * Inicializa o service com os repositórios necessários.
     *
     * @param pedidoPromocaoRepository repositório de associações entre pedidos e promoções.
     * @param pedidoRepository repositório de pedidos.
     * @param promocaoRepository repositório de promoções.
     */
    public PedidoPromocaoService(
            PedidoPromocaoRepository pedidoPromocaoRepository,
            PedidoRepository pedidoRepository,
            PromocaoRepository promocaoRepository) {

        this.pedidoPromocaoRepository = pedidoPromocaoRepository;
        this.pedidoRepository = pedidoRepository;
        this.promocaoRepository = promocaoRepository;
    }

    /**
     * Lista todas as associações entre pedidos e promoções.
     *
     * @return lista de associações cadastradas.
     */
    public List<PedidoPromocao> listarTodos() {
        return pedidoPromocaoRepository.findAll();
    }

    /**
     * Busca uma associação pelo identificador.
     *
     * @param id identificador da associação.
     * @return associação encontrada ou Optional vazio.
     */
    public Optional<PedidoPromocao> buscarPorId(Long id) {
        return pedidoPromocaoRepository.findById(id);
    }

    /**
     * Lista as promoções associadas a um pedido específico.
     *
     * @param pedidoId identificador do pedido.
     * @return lista de associações vinculadas ao pedido.
     */
    public List<PedidoPromocao> listarPorPedido(Long pedidoId) {
        return pedidoPromocaoRepository.findByPedidoId(pedidoId);
    }

    /**
     * Lista os pedidos associados a uma promoção específica.
     *
     * @param promocaoId identificador da promoção.
     * @return lista de associações vinculadas à promoção.
     */
    public List<PedidoPromocao> listarPorPromocao(Long promocaoId) {
        return pedidoPromocaoRepository.findByPromocaoId(promocaoId);
    }

    /**
     * Associa uma promoção a um pedido.
     *
     * Verifica se o pedido existe e está aguardando pagamento,
     * se a promoção existe, está ativa e dentro do período de validade,
     * e se a associação ainda não foi realizada.
     *
     * Após salvar a associação, recalcula os descontos e o valor total
     * do pedido.
     *
     * @param pedidoPromocao dados da associação que será cadastrada.
     * @return associação salva no banco de dados.
     * @throws IllegalArgumentException caso os dados ou as regras da promoção
     *                                  não sejam atendidos.
     * @throws EntityNotFoundException caso o pedido ou a promoção não exista.
     */
    @Transactional
    public PedidoPromocao salvar(PedidoPromocao pedidoPromocao) {

        // Verifica se o identificador do pedido foi informado.
        if (pedidoPromocao.getPedidoId() == null) {
            throw new IllegalArgumentException("O pedido é obrigatório");
        }

        // Busca o pedido ao qual a promoção será associada.
        Pedido pedido = pedidoRepository.findById(pedidoPromocao.getPedidoId())
                .orElseThrow(() ->
                        new EntityNotFoundException("Pedido não encontrado"));

        // Permite associar promoções somente enquanto o pedido aguarda pagamento.
        if (!"AGUARDANDO_PAGAMENTO".equals(pedido.getStatus())) {
            throw new IllegalArgumentException(
                    "Só é possível associar promoções a pedidos aguardando pagamento");
        }

        // Verifica se o identificador da promoção foi informado.
        if (pedidoPromocao.getPromocaoId() == null) {
            throw new IllegalArgumentException("A promoção é obrigatória");
        }

        // Busca a promoção que será vinculada ao pedido.
        Promocao promocao = promocaoRepository.findById(pedidoPromocao.getPromocaoId())
                .orElseThrow(() ->
                        new EntityNotFoundException("Promoção não encontrada"));

        // Impede a utilização de promoções que estejam inativas.
        if (!Boolean.TRUE.equals(promocao.getAtivo())) {
            throw new IllegalArgumentException("Esta promoção está inativa");
        }

        // Obtém a data e o horário atuais para validar a vigência da promoção.
        LocalDateTime agora = LocalDateTime.now();

        // Verifica se a promoção já começou ou se seu prazo de validade terminou.
        if (agora.isBefore(promocao.getDataInicio())
                || agora.isAfter(promocao.getDataFim())) {
            throw new IllegalArgumentException(
                    "Esta promoção está fora do período de validade");
        }

        // Verifica se a mesma promoção já foi associada ao pedido.
        boolean associacaoDuplicada =
                pedidoPromocaoRepository.existsByPedidoIdAndPromocaoId(
                        pedidoPromocao.getPedidoId(),
                        pedidoPromocao.getPromocaoId());

        // Impede que uma promoção seja aplicada duas vezes ao mesmo pedido.
        if (associacaoDuplicada) {
            throw new IllegalArgumentException(
                    "Esta promoção já está associada a este pedido");
        }

        // Salva a associação entre o pedido e a promoção.
        PedidoPromocao associacaoSalva =
                pedidoPromocaoRepository.save(pedidoPromocao);

        // Recalcula o desconto acumulado e o valor total do pedido.
        atualizarDescontoPedido(pedido);

        return associacaoSalva;
    }

    /**
     * Remove uma associação entre pedido e promoção.
     *
     * A remoção somente é permitida enquanto o pedido aguarda pagamento.
     * Após excluir a associação, os descontos e o valor total são recalculados.
     *
     * @param id identificador da associação que será removida.
     * @throws EntityNotFoundException caso a associação ou o pedido não exista.
     * @throws IllegalArgumentException caso o pedido não esteja aguardando pagamento.
     */
    @Transactional
    public void excluir(Long id) {

        // Busca a associação que será removida.
        PedidoPromocao pedidoPromocao = pedidoPromocaoRepository.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Associação entre pedido e promoção não encontrada"));

        // Busca o pedido relacionado à associação.
        Pedido pedido = pedidoRepository.findById(pedidoPromocao.getPedidoId())
                .orElseThrow(() ->
                        new EntityNotFoundException("Pedido não encontrado"));

        // Impede a remoção de promoções após o pedido deixar de aguardar pagamento.
        if (!"AGUARDANDO_PAGAMENTO".equals(pedido.getStatus())) {
            throw new IllegalArgumentException(
                    "Só é possível remover promoções de pedidos aguardando pagamento");
        }

        // Exclui a associação entre o pedido e a promoção.
        pedidoPromocaoRepository.delete(pedidoPromocao);

        // Recalcula os valores do pedido considerando as promoções restantes.
        atualizarDescontoPedido(pedido);
    }

    /**
     * Recalcula o desconto total e o valor final de um pedido.
     *
     * Percorre todas as promoções associadas ao pedido, calcula
     * os descontos percentuais ou fixos e limita o desconto total
     * ao valor do subtotal para impedir valores finais negativos.
     *
     * @param pedido pedido que terá seus valores recalculados.
     * @throws EntityNotFoundException caso alguma promoção associada não exista.
     * @throws IllegalArgumentException caso uma promoção possua tipo de desconto inválido.
     */
    private void atualizarDescontoPedido(Pedido pedido) {

        // Recupera todas as promoções atualmente associadas ao pedido.
        List<PedidoPromocao> associacoes =
                pedidoPromocaoRepository.findByPedidoId(pedido.getId());

        // Inicializa o acumulador do desconto total.
        BigDecimal descontoTotal = BigDecimal.ZERO;

        // Percorre todas as associações para calcular os descontos.
        for (PedidoPromocao associacao : associacoes) {

            // Busca os dados da promoção relacionada à associação.
            Promocao promocao = promocaoRepository.findById(associacao.getPromocaoId())
                    .orElseThrow(() ->
                            new EntityNotFoundException("Promoção não encontrada"));

            // Variável que armazenará o desconto calculado para a promoção atual.
            BigDecimal desconto;

            // Calcula o desconto percentual com base no subtotal do pedido.
            if ("PERCENTUAL".equals(promocao.getTipoDesconto())) {

                desconto = pedido.getValorSubtotal()
                        .multiply(promocao.getValorDesconto())
                        .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);

            // Utiliza diretamente o valor configurado para descontos fixos.
            } else if ("FIXO".equals(promocao.getTipoDesconto())) {

                desconto = promocao.getValorDesconto();

            // Rejeita promoções com tipos de desconto não reconhecidos.
            } else {
                throw new IllegalArgumentException("Tipo de desconto inválido");
            }

            // Adiciona o desconto calculado ao acumulador.
            descontoTotal = descontoTotal.add(desconto);
        }

        // Impede que o desconto acumulado ultrapasse o subtotal do pedido.
        if (descontoTotal.compareTo(pedido.getValorSubtotal()) > 0) {
            descontoTotal = pedido.getValorSubtotal();
        }

        // Calcula o valor final após a aplicação dos descontos.
        BigDecimal valorTotal = pedido.getValorSubtotal().subtract(descontoTotal);

        // Atualiza o valor total de descontos registrado no pedido.
        pedido.setValorDesconto(descontoTotal);

        // Atualiza o valor que deverá ser pago pelo pedido.
        pedido.setValorTotal(valorTotal);

        // Persiste os valores recalculados no banco de dados.
        pedidoRepository.save(pedido);
    }
}
