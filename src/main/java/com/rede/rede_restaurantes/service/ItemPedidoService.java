
package com.rede.rede_restaurantes.service;

import com.rede.rede_restaurantes.entity.Estoque;
import com.rede.rede_restaurantes.entity.ItemPedido;
import com.rede.rede_restaurantes.entity.Pedido;
import com.rede.rede_restaurantes.entity.PedidoPromocao;
import com.rede.rede_restaurantes.entity.ProdutoUnidade;
import com.rede.rede_restaurantes.entity.Promocao;
import com.rede.rede_restaurantes.entity.Usuario;

import com.rede.rede_restaurantes.repository.EstoqueRepository;
import com.rede.rede_restaurantes.repository.ItemPedidoRepository;
import com.rede.rede_restaurantes.repository.PedidoRepository;
import com.rede.rede_restaurantes.repository.PedidoPromocaoRepository;
import com.rede.rede_restaurantes.repository.ProdutoUnidadeRepository;
import com.rede.rede_restaurantes.repository.PromocaoRepository;
import com.rede.rede_restaurantes.repository.UsuarioRepository;

import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Optional;

/**
 * Service responsável pelas regras de negócio relacionadas aos itens dos pedidos.
 *
 * Gerencia a inclusão, consulta e exclusão de itens, realizando validações
 * de acesso, disponibilidade de produtos, quantidade em estoque e situação
 * do pedido. Também atualiza os valores e descontos aplicados ao pedido.
 */
@Service
public class ItemPedidoService {

    // Repositório responsável pelo acesso aos itens dos pedidos.
    private final ItemPedidoRepository itemPedidoRepository;

    // Repositório utilizado para consultar e atualizar os pedidos.
    private final PedidoRepository pedidoRepository;

    // Repositório responsável pelos produtos vinculados às unidades.
    private final ProdutoUnidadeRepository produtoUnidadeRepository;

    // Repositório utilizado para consultar os registros de estoque.
    private final EstoqueRepository estoqueRepository;

    // Repositório utilizado para localizar os usuários cadastrados.
    private final UsuarioRepository usuarioRepository;

    // Repositório responsável pelas promoções associadas aos pedidos.
    private final PedidoPromocaoRepository pedidoPromocaoRepository;

    // Repositório utilizado para consultar os dados das promoções.
    private final PromocaoRepository promocaoRepository;

    // Recebe todos os repositórios necessários por injeção de dependência.
    public ItemPedidoService(
            ItemPedidoRepository itemPedidoRepository,
            PedidoRepository pedidoRepository,
            ProdutoUnidadeRepository produtoUnidadeRepository,
            EstoqueRepository estoqueRepository,
            UsuarioRepository usuarioRepository,
            PedidoPromocaoRepository pedidoPromocaoRepository,
            PromocaoRepository promocaoRepository) {

        this.itemPedidoRepository = itemPedidoRepository;
        this.pedidoRepository = pedidoRepository;
        this.produtoUnidadeRepository = produtoUnidadeRepository;
        this.estoqueRepository = estoqueRepository;
        this.usuarioRepository = usuarioRepository;
        this.pedidoPromocaoRepository = pedidoPromocaoRepository;
        this.promocaoRepository = promocaoRepository;
    }

    /**
     * Verifica se o usuário autenticado possui perfil de administrador.
     *
     * @return true se possuir a autoridade ROLE_ADMIN;
     *         caso contrário, retorna false.
     */
    private boolean usuarioEhAdmin() {

        // Recupera as informações de autenticação do usuário atual.
        Authentication autenticacao =
                SecurityContextHolder.getContext().getAuthentication();

        // Verifica se existe autenticação e se ela possui a autoridade ADMIN.
        return autenticacao != null
                && autenticacao.getAuthorities().stream()
                .anyMatch(autoridade ->
                        autoridade.getAuthority().equals("ROLE_ADMIN"));
    }

    /**
     * Recupera os dados do usuário atualmente autenticado.
     *
     * @return usuário correspondente à autenticação atual.
     * @throws AccessDeniedException caso não exista usuário autenticado.
     * @throws EntityNotFoundException caso o usuário não seja encontrado.
     */
    private Usuario usuarioAtual() {

        // Obtém os dados de autenticação da sessão atual.
        Authentication autenticacao =
                SecurityContextHolder.getContext().getAuthentication();

        // Impede a continuidade caso o usuário não esteja autenticado.
        if (autenticacao == null || !autenticacao.isAuthenticated()) {
            throw new AccessDeniedException("Usuário não autenticado");
        }

        // Localiza o usuário pelo e-mail associado à autenticação.
        return usuarioRepository.findByEmail(autenticacao.getName())
                .orElseThrow(() ->
                        new EntityNotFoundException("Usuário não encontrado"));
    }

    /**
     * Busca um pedido e verifica se o usuário autenticado pode acessá-lo.
     *
     * Administradores podem acessar qualquer pedido.
     * Usuários comuns só podem acessar os próprios pedidos.
     *
     * @param pedidoId identificador do pedido.
     * @return pedido encontrado e autorizado para acesso.
     * @throws EntityNotFoundException caso o pedido não exista.
     * @throws AccessDeniedException caso o usuário não tenha permissão.
     */
    private Pedido verificarAcessoAoPedido(Long pedidoId) {

        // Procura o pedido pelo identificador informado.
        Pedido pedido = pedidoRepository.findById(pedidoId)
                .orElseThrow(() ->
                        new EntityNotFoundException("Pedido não encontrado"));

        // Verifica se o pedido pertence ao usuário autenticado,
        // exceto quando o usuário possui perfil de administrador.
        if (!usuarioEhAdmin()
                && !pedido.getUsuarioId().equals(usuarioAtual().getId())) {

            throw new AccessDeniedException(
                    "Você não tem permissão para acessar este pedido");
        }

        return pedido;
    }

    /**
     * Lista os itens dos pedidos cadastrados.
     *
     * Administradores visualizam todos os itens.
     * Usuários comuns visualizam somente os itens dos próprios pedidos.
     *
     * @return lista de itens permitidos para o usuário autenticado.
     */
    public List<ItemPedido> listarTodos() {

        // Administradores podem visualizar todos os itens cadastrados.
        if (usuarioEhAdmin()) {
            return itemPedidoRepository.findAll();
        }

        // Recupera o identificador do usuário autenticado.
        Long usuarioId = usuarioAtual().getId();

        // Filtra os itens para manter somente aqueles
        // vinculados a pedidos pertencentes ao usuário atual.
        return itemPedidoRepository.findAll().stream()
                .filter(item -> {
                    Optional<Pedido> pedido =
                            pedidoRepository.findById(item.getPedidoId());

                    return pedido.isPresent()
                            && pedido.get().getUsuarioId().equals(usuarioId);
                })
                .toList();
    }

    /**
     * Busca um item de pedido pelo seu identificador.
     *
     * Administradores podem consultar qualquer item.
     * Usuários comuns só podem consultar itens dos próprios pedidos.
     *
     * @param id identificador do item.
     * @return item encontrado ou Optional vazio caso não exista.
     * @throws AccessDeniedException caso o usuário não tenha permissão.
     */
    public Optional<ItemPedido> buscarPorId(Long id) {

        // Procura o item pelo identificador informado.
        Optional<ItemPedido> item = itemPedidoRepository.findById(id);

        // Retorna o resultado se o item não existir
        // ou se o usuário autenticado for administrador.
        if (item.isEmpty() || usuarioEhAdmin()) {
            return item;
        }

        // Verifica se o usuário possui acesso ao pedido
        // ao qual o item está vinculado.
        verificarAcessoAoPedido(item.get().getPedidoId());

        return item;
    }

    /**
     * Lista todos os itens vinculados a um pedido específico.
     *
     * Antes da consulta, verifica se o usuário possui permissão
     * para acessar o pedido informado.
     *
     * @param pedidoId identificador do pedido.
     * @return lista de itens pertencentes ao pedido.
     * @throws EntityNotFoundException caso o pedido não exista.
     * @throws AccessDeniedException caso o usuário não tenha permissão.
     */
    public List<ItemPedido> listarPorPedido(Long pedidoId) {

        // Verifica a existência do pedido e a permissão de acesso.
        verificarAcessoAoPedido(pedidoId);

        // Retorna os itens associados ao pedido informado.
        return itemPedidoRepository.findByPedidoId(pedidoId);
    }

    /**
     * Lista os itens associados a um produto de uma unidade.
     *
     * Administradores visualizam todos os resultados.
     * Usuários comuns visualizam somente os itens dos próprios pedidos.
     *
     * @param produtoUnidadeId identificador do produto vinculado à unidade.
     * @return lista de itens permitidos para o usuário autenticado.
     */
    public List<ItemPedido> listarPorProdutoUnidade(Long produtoUnidadeId) {

        // Recupera os itens associados ao produto da unidade.
        List<ItemPedido> itens =
                itemPedidoRepository.findByProdutoUnidadeId(produtoUnidadeId);

        // Administradores podem visualizar todos os resultados encontrados.
        if (usuarioEhAdmin()) {
            return itens;
        }

        // Recupera o identificador do usuário autenticado.
        Long usuarioId = usuarioAtual().getId();

        // Mantém somente os itens pertencentes aos pedidos do usuário atual.
        return itens.stream()
                .filter(item -> {
                    Optional<Pedido> pedido =
                            pedidoRepository.findById(item.getPedidoId());

                    return pedido.isPresent()
                            && pedido.get().getUsuarioId().equals(usuarioId);
                })
                .toList();
    }

    /**
     * Adiciona um item a um pedido existente.
     *
     * Verifica a existência e o acesso ao pedido, sua situação,
     * a disponibilidade do produto, a unidade correspondente
     * e a quantidade disponível em estoque.
     *
     * Calcula o preço unitário e o subtotal do item antes de salvá-lo.
     * Depois da inclusão, atualiza os valores do pedido.
     *
     * @param itemPedido dados do item que será adicionado.
     * @return item salvo no banco de dados.
     * @throws EntityNotFoundException caso o pedido, produto ou estoque não exista.
     * @throws AccessDeniedException caso o usuário não tenha acesso ao pedido.
     * @throws IllegalArgumentException caso alguma regra de negócio seja violada.
     */
    @Transactional
    public ItemPedido salvar(ItemPedido itemPedido) {

        // Verifica se foi informado o identificador do pedido.
        if (itemPedido.getPedidoId() == null) {
            throw new EntityNotFoundException("Pedido não encontrado");
        }

        // Localiza o pedido e verifica se o usuário pode acessá-lo.
        Pedido pedido = verificarAcessoAoPedido(itemPedido.getPedidoId());

        // Permite alterações somente enquanto o pedido aguarda pagamento.
        validarPedidoEmAberto(pedido);

        // Verifica se foi informado o produto vinculado à unidade.
        if (itemPedido.getProdutoUnidadeId() == null) {
            throw new EntityNotFoundException(
                    "Produto da unidade não encontrado");
        }

        // Busca o produto associado à unidade ou lança uma exceção.
        ProdutoUnidade produtoUnidade = produtoUnidadeRepository
                .findById(itemPedido.getProdutoUnidadeId())
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Produto da unidade não encontrado"));

        // Confere se o produto pertence à mesma unidade do pedido.
        if (!produtoUnidade.getUnidadeId().equals(pedido.getUnidadeId())) {
            throw new IllegalArgumentException(
                    "O produto não pertence à unidade do pedido");
        }

        // Impede a inclusão de produtos que estejam indisponíveis para venda.
        if (!Boolean.TRUE.equals(produtoUnidade.getDisponivel())) {
            throw new IllegalArgumentException(
                    "O produto não está disponível para venda");
        }

        // Verifica se a quantidade informada é válida e maior que zero.
        if (itemPedido.getQuantidade() == null
                || itemPedido.getQuantidade() <= 0) {
            throw new IllegalArgumentException(
                    "A quantidade deve ser maior que zero");
        }

        // Localiza o registro de estoque correspondente ao produto da unidade.
        Estoque estoque = estoqueRepository
                .findByProdutoUnidadeId(produtoUnidade.getId())
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Estoque do produto não encontrado"));

        // Verifica se existe quantidade suficiente para atender ao pedido.
        if (estoque.getQuantidadeAtual() < itemPedido.getQuantidade()) {
            throw new IllegalArgumentException(
                    "Estoque insuficiente para o produto");
        }

        // Obtém o preço atual do produto vinculado à unidade.
        BigDecimal precoUnitario = produtoUnidade.getPreco();

        // Calcula o subtotal multiplicando o preço pela quantidade solicitada.
        BigDecimal subtotal = precoUnitario.multiply(
                BigDecimal.valueOf(itemPedido.getQuantidade()));

        // Registra no item o preço unitário utilizado no pedido.
        itemPedido.setPrecoUnitario(precoUnitario);

        // Registra o subtotal calculado para o item.
        itemPedido.setSubtotal(subtotal);

        // Salva o item de pedido no banco de dados.
        ItemPedido itemSalvo = itemPedidoRepository.save(itemPedido);

        // Recalcula o subtotal, os descontos e o valor total do pedido.
        atualizarValoresPedido(pedido);

        return itemSalvo;
    }

    /**
     * Exclui um item de um pedido existente.
     *
     * Verifica a existência do item, o acesso ao pedido associado
     * e se o pedido ainda permite alterações.
     * Após a exclusão, recalcula os valores do pedido.
     *
     * @param id identificador do item que será excluído.
     * @throws EntityNotFoundException caso o item ou pedido não exista.
     * @throws AccessDeniedException caso o usuário não tenha permissão.
     * @throws IllegalArgumentException caso o pedido não esteja aguardando pagamento.
     */
    @Transactional
    public void excluir(Long id) {

        // Localiza o item que será excluído.
        ItemPedido item = itemPedidoRepository.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException("Item do pedido não encontrado"));

        // Recupera o pedido associado e verifica a permissão de acesso.
        Pedido pedido = verificarAcessoAoPedido(item.getPedidoId());

        // Confere se o pedido ainda permite alterações nos seus itens.
        validarPedidoEmAberto(pedido);

        // Exclui o item do pedido.
        itemPedidoRepository.delete(item);

        // Atualiza os valores do pedido após a exclusão.
        atualizarValoresPedido(pedido);
    }

    /**
     * Verifica se um pedido está em situação que permite alterações nos itens.
     *
     * @param pedido pedido que será validado.
     * @throws IllegalArgumentException caso o pedido não esteja aguardando pagamento.
     */
    private void validarPedidoEmAberto(Pedido pedido) {

        // Permite alterações somente para pedidos aguardando pagamento.
        if (!"AGUARDANDO_PAGAMENTO".equals(pedido.getStatus())) {
            throw new IllegalArgumentException(
                    "Só é permitido alterar itens de pedidos aguardando pagamento");
        }
    }

    /**
     * Recalcula os valores financeiros de um pedido.
     *
     * Soma os subtotais dos itens, calcula os descontos das promoções
     * associadas e atualiza o subtotal, o desconto total e o valor final.
     *
     * Os descontos podem ser percentuais ou valores fixos.
     * O desconto total é limitado ao subtotal geral do pedido.
     *
     * @param pedido pedido que terá seus valores recalculados.
     * @throws EntityNotFoundException caso alguma promoção associada não exista.
     * @throws IllegalArgumentException caso o tipo de desconto seja inválido.
     */
    private void atualizarValoresPedido(Pedido pedido) {

        // Recupera todos os itens atualmente vinculados ao pedido.
        List<ItemPedido> itens =
                itemPedidoRepository.findByPedidoId(pedido.getId());

        // Soma os subtotais dos itens para obter o valor bruto do pedido.
        BigDecimal subtotalGeral = itens.stream()
                .map(ItemPedido::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Inicializa o acumulador de descontos.
        BigDecimal descontoTotal = BigDecimal.ZERO;

        // Recupera as associações entre o pedido e suas promoções.
        List<PedidoPromocao> associacoes =
                pedidoPromocaoRepository.findByPedidoId(pedido.getId());

        // Percorre todas as promoções associadas ao pedido.
        for (PedidoPromocao associacao : associacoes) {

            // Busca os dados da promoção associada.
            Promocao promocao = promocaoRepository
                    .findById(associacao.getPromocaoId())
                    .orElseThrow(() ->
                            new EntityNotFoundException("Promoção não encontrada"));

            // Variável que armazenará o desconto calculado para a promoção atual.
            BigDecimal desconto;

            // Calcula o desconto quando a promoção utiliza percentual.
            if ("PERCENTUAL".equals(promocao.getTipoDesconto())) {

                desconto = subtotalGeral
                        .multiply(promocao.getValorDesconto())
                        .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);

            // Utiliza diretamente o valor informado quando o desconto é fixo.
            } else if ("FIXO".equals(promocao.getTipoDesconto())) {

                desconto = promocao.getValorDesconto();

            // Impede o processamento de promoções com tipo desconhecido.
            } else {
                throw new IllegalArgumentException("Tipo de desconto inválido");
            }

            // Adiciona o desconto calculado ao total acumulado.
            descontoTotal = descontoTotal.add(desconto);
        }

        // Impede que os descontos ultrapassem o valor total dos produtos.
        if (descontoTotal.compareTo(subtotalGeral) > 0) {
            descontoTotal = subtotalGeral;
        }

        // Calcula o valor final após a aplicação dos descontos.
        BigDecimal valorTotal = subtotalGeral.subtract(descontoTotal);

        // Atualiza o subtotal bruto do pedido.
        pedido.setValorSubtotal(subtotalGeral);

        // Atualiza o valor total dos descontos aplicados.
        pedido.setValorDesconto(descontoTotal);

        // Atualiza o valor final que deverá ser pago.
        pedido.setValorTotal(valorTotal);

        // Persiste os valores recalculados no banco de dados.
        pedidoRepository.save(pedido);
    }
}
