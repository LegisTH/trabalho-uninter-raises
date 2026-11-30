
package com.rede.rede_restaurantes.service;

import com.rede.rede_restaurantes.entity.MovimentacaoEstoque;
import com.rede.rede_restaurantes.entity.Estoque;
import com.rede.rede_restaurantes.entity.ItemPedido;
import com.rede.rede_restaurantes.entity.Pedido;

import com.rede.rede_restaurantes.repository.MovimentacaoEstoqueRepository;
import com.rede.rede_restaurantes.repository.EstoqueRepository;
import com.rede.rede_restaurantes.repository.UsuarioRepository;
import com.rede.rede_restaurantes.repository.ItemPedidoRepository;
import com.rede.rede_restaurantes.repository.PedidoRepository;

import jakarta.persistence.EntityNotFoundException;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Service responsável pelo gerenciamento das movimentações de estoque.
 *
 * Permite consultar movimentações, registrar entradas e saídas de produtos
 * e realizar automaticamente a baixa do estoque após a aprovação
 * do pagamento de um pedido.
 *
 * Por padrão, os métodos desta classe exigem o perfil ADMIN.
 */
@Service
@PreAuthorize("hasRole('ADMIN')")
public class MovimentacaoEstoqueService {

    // Repositório responsável pelas operações de movimentação de estoque.
    private final MovimentacaoEstoqueRepository movimentacaoEstoqueRepository;

    // Repositório responsável pela consulta e atualização do estoque.
    private final EstoqueRepository estoqueRepository;

    // Repositório utilizado para verificar a existência dos usuários.
    private final UsuarioRepository usuarioRepository;

    // Repositório responsável pela consulta dos itens dos pedidos.
    private final ItemPedidoRepository itemPedidoRepository;

    // Repositório responsável pela consulta dos pedidos.
    private final PedidoRepository pedidoRepository;

    /**
     * Inicializa o service com os repositórios necessários.
     *
     * @param movimentacaoEstoqueRepository repositório de movimentações de estoque.
     * @param estoqueRepository repositório de estoque.
     * @param usuarioRepository repositório de usuários.
     * @param itemPedidoRepository repositório de itens dos pedidos.
     * @param pedidoRepository repositório de pedidos.
     */
    public MovimentacaoEstoqueService(
            MovimentacaoEstoqueRepository movimentacaoEstoqueRepository,
            EstoqueRepository estoqueRepository,
            UsuarioRepository usuarioRepository,
            ItemPedidoRepository itemPedidoRepository,
            PedidoRepository pedidoRepository) {

        this.movimentacaoEstoqueRepository = movimentacaoEstoqueRepository;
        this.estoqueRepository = estoqueRepository;
        this.usuarioRepository = usuarioRepository;
        this.itemPedidoRepository = itemPedidoRepository;
        this.pedidoRepository = pedidoRepository;
    }

    /**
     * Lista todas as movimentações de estoque cadastradas.
     *
     * @return lista de movimentações de estoque.
     */
    public List<MovimentacaoEstoque> listarTodos() {
        return movimentacaoEstoqueRepository.findAll();
    }

    /**
     * Busca uma movimentação de estoque pelo identificador.
     *
     * @param id identificador da movimentação.
     * @return movimentação encontrada ou Optional vazio.
     */
    public Optional<MovimentacaoEstoque> buscarPorId(Long id) {
        return movimentacaoEstoqueRepository.findById(id);
    }

    /**
     * Lista as movimentações relacionadas a um registro de estoque.
     *
     * @param estoqueId identificador do estoque.
     * @return lista de movimentações vinculadas ao estoque informado.
     */
    public List<MovimentacaoEstoque> listarPorEstoque(Long estoqueId) {
        return movimentacaoEstoqueRepository.findByEstoqueId(estoqueId);
    }

    /**
     * Lista as movimentações realizadas por determinado usuário.
     *
     * @param usuarioId identificador do usuário.
     * @return lista de movimentações realizadas pelo usuário.
     */
    public List<MovimentacaoEstoque> listarPorUsuario(Long usuarioId) {
        return movimentacaoEstoqueRepository.findByUsuarioId(usuarioId);
    }

    /**
     * Registra uma nova movimentação de estoque.
     *
     * Valida o estoque, o usuário responsável, a quantidade e o tipo
     * da movimentação. Em seguida, atualiza a quantidade disponível
     * e salva o registro da movimentação.
     *
     * A operação é transacional para manter a atualização do estoque
     * e o registro da movimentação na mesma transação.
     *
     * @param movimentacao dados da movimentação a ser registrada.
     * @return movimentação salva.
     * @throws EntityNotFoundException caso o estoque ou usuário não exista.
     * @throws IllegalArgumentException caso os dados da movimentação sejam inválidos.
     */
    @Transactional
    public MovimentacaoEstoque salvar(MovimentacaoEstoque movimentacao) {

        // Verifica se foi informado o identificador do estoque.
        if (movimentacao.getEstoqueId() == null) {
            throw new EntityNotFoundException("Estoque não encontrado");
        }

        // Busca o estoque correspondente ao identificador informado.
        Estoque estoque = estoqueRepository.findById(movimentacao.getEstoqueId())
                .orElseThrow(() ->
                        new EntityNotFoundException("Estoque não encontrado"));

        // Verifica se o usuário responsável foi informado e está cadastrado.
        if (movimentacao.getUsuarioId() == null
                || !usuarioRepository.existsById(movimentacao.getUsuarioId())) {
            throw new EntityNotFoundException("Usuário não encontrado");
        }

        // Impede movimentações com quantidade nula, zero ou negativa.
        if (movimentacao.getQuantidade() == null
                || movimentacao.getQuantidade() <= 0) {
            throw new IllegalArgumentException(
                    "A quantidade deve ser maior que zero");
        }

        // Obtém o tipo da movimentação para definir a operação no estoque.
        String tipo = movimentacao.getTipo();

        // Verifica se o tipo da movimentação foi informado.
        if (tipo == null) {
            throw new IllegalArgumentException(
                    "Tipo de movimentação inválido");
        }

        // ENTRADA: adiciona a quantidade informada ao estoque atual.
        if (tipo.equalsIgnoreCase("ENTRADA")) {

            estoque.setQuantidadeAtual(
                    Math.addExact(
                            estoque.getQuantidadeAtual(),
                            movimentacao.getQuantidade()));

        // SAIDA: verifica a disponibilidade e subtrai a quantidade do estoque.
        } else if (tipo.equalsIgnoreCase("SAIDA")) {

            // Impede que a quantidade disponível fique negativa.
            if (estoque.getQuantidadeAtual() < movimentacao.getQuantidade()) {
                throw new IllegalArgumentException(
                        "Estoque insuficiente para realizar a saída");
            }

            estoque.setQuantidadeAtual(
                    estoque.getQuantidadeAtual() - movimentacao.getQuantidade());

        // Rejeita qualquer tipo diferente de ENTRADA ou SAIDA.
        } else {
            throw new IllegalArgumentException(
                    "Tipo de movimentação deve ser ENTRADA ou SAIDA");
        }

        // Persiste a nova quantidade disponível no estoque.
        estoqueRepository.save(estoque);

        // Registra a movimentação realizada.
        return movimentacaoEstoqueRepository.save(movimentacao);
    }

    /**
     * Registra automaticamente a saída dos produtos do estoque
     * após a aprovação do pagamento de um pedido.
     *
     * Verifica o pedido, o usuário responsável e os itens comprados.
     * Para cada item, confere a disponibilidade, atualiza a quantidade
     * do estoque e registra uma movimentação do tipo SAIDA.
     *
     * @param pedidoId identificador do pedido pago.
     * @param usuarioId identificador do usuário associado ao pedido.
     * @throws EntityNotFoundException caso o pedido, usuário ou estoque não exista.
     * @throws IllegalArgumentException caso o usuário não corresponda ao pedido
     *                                  ou o estoque seja insuficiente.
     */
    @Transactional
    @PreAuthorize("isAuthenticated()")
    public void registrarSaidaPorPagamento(Long pedidoId, Long usuarioId) {

        // Busca o pedido relacionado ao pagamento aprovado.
        Pedido pedido = pedidoRepository.findById(pedidoId)
                .orElseThrow(() ->
                        new EntityNotFoundException("Pedido não encontrado"));

        // Confere se o pedido pertence ao usuário informado.
        if (!pedido.getUsuarioId().equals(usuarioId)) {
            throw new IllegalArgumentException(
                    "O usuário não corresponde ao pedido");
        }

        // Verifica se o usuário responsável existe no banco de dados.
        if (!usuarioRepository.existsById(usuarioId)) {
            throw new EntityNotFoundException("Usuário não encontrado");
        }

        // Recupera todos os itens associados ao pedido.
        List<ItemPedido> itens = itemPedidoRepository.findByPedidoId(pedidoId);

        // Percorre os itens para realizar a baixa individual de cada produto.
        for (ItemPedido item : itens) {

            // Localiza o estoque correspondente ao produto daquela unidade.
            Estoque estoque = estoqueRepository
                    .findByProdutoUnidadeId(item.getProdutoUnidadeId())
                    .orElseThrow(() ->
                            new EntityNotFoundException(
                                    "Estoque do produto não encontrado"));

            // Verifica se existe quantidade suficiente para atender ao pedido.
            if (estoque.getQuantidadeAtual() < item.getQuantidade()) {
                throw new IllegalArgumentException(
                        "Estoque insuficiente para o produto da unidade "
                                + item.getProdutoUnidadeId());
            }

            // Subtrai do estoque a quantidade correspondente ao item comprado.
            estoque.setQuantidadeAtual(
                    estoque.getQuantidadeAtual() - item.getQuantidade());

            // Salva a quantidade atualizada do estoque.
            estoqueRepository.save(estoque);

            // Cria um registro para documentar a saída do produto.
            MovimentacaoEstoque movimentacao = new MovimentacaoEstoque();

            // Associa a movimentação ao estoque correspondente.
            movimentacao.setEstoqueId(estoque.getId());

            // Identifica o usuário relacionado à operação.
            movimentacao.setUsuarioId(usuarioId);

            // Define o tipo da movimentação como saída.
            movimentacao.setTipo("SAIDA");

            // Informa a quantidade retirada do estoque.
            movimentacao.setQuantidade(item.getQuantidade());

            // Registra o motivo da movimentação, vinculando-a ao pedido.
            movimentacao.setMotivo(
                    "Saída referente ao pagamento aprovado do pedido " + pedidoId);

            // Persiste o registro da movimentação de saída.
            movimentacaoEstoqueRepository.save(movimentacao);
        }
    }

    /**
     * Exclui uma movimentação de estoque pelo identificador.
     *
     * @param id identificador da movimentação que será excluída.
     */
    public void excluir(Long id) {
        movimentacaoEstoqueRepository.deleteById(id);
    }
}
