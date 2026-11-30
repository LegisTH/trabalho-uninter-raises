
package com.rede.rede_restaurantes.service;

import com.rede.rede_restaurantes.dto.CriarPedido;
import com.rede.rede_restaurantes.entity.Estoque;
import com.rede.rede_restaurantes.entity.ItemPedido;
import com.rede.rede_restaurantes.entity.Pedido;
import com.rede.rede_restaurantes.entity.ProdutoUnidade;
import com.rede.rede_restaurantes.entity.Usuario;
import com.rede.rede_restaurantes.repository.EstoqueRepository;
import com.rede.rede_restaurantes.repository.ItemPedidoRepository;
import com.rede.rede_restaurantes.repository.PedidoRepository;
import com.rede.rede_restaurantes.repository.ProdutoUnidadeRepository;
import com.rede.rede_restaurantes.repository.UnidadeRepository;
import com.rede.rede_restaurantes.repository.UsuarioRepository;

import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

/**
 * Service responsável pelo gerenciamento dos pedidos da rede de restaurantes.
 *
 * Realiza a criação, consulta, atualização e exclusão de pedidos,
 * além de controlar o acesso dos usuários aos próprios pedidos
 * e validar as transições de status.
 */
@Service
public class PedidoService {

    // Repositório responsável pelas operações de persistência dos pedidos.
    private final PedidoRepository pedidoRepository;

    // Repositório utilizado para cadastrar e consultar os itens dos pedidos.
    private final ItemPedidoRepository itemPedidoRepository;

    // Repositório responsável pelos produtos disponíveis em cada unidade.
    private final ProdutoUnidadeRepository produtoUnidadeRepository;

    // Repositório utilizado para consultar o estoque dos produtos.
    private final EstoqueRepository estoqueRepository;

    // Repositório responsável pela consulta das unidades da rede.
    private final UnidadeRepository unidadeRepository;

    // Repositório utilizado para localizar os usuários cadastrados.
    private final UsuarioRepository usuarioRepository;

    // Define os canais de pedido aceitos pelo sistema.
    private static final Set<String> CANAIS_VALIDOS =
            Set.of("APP", "TOTEM", "BALCAO", "PICKUP", "WEB");

    /**
     * Inicializa o service com os repositórios necessários.
     *
     * @param pedidoRepository repositório de pedidos.
     * @param itemPedidoRepository repositório de itens dos pedidos.
     * @param produtoUnidadeRepository repositório de produtos por unidade.
     * @param estoqueRepository repositório de estoque.
     * @param unidadeRepository repositório de unidades.
     * @param usuarioRepository repositório de usuários.
     */
    public PedidoService(
            PedidoRepository pedidoRepository,
            ItemPedidoRepository itemPedidoRepository,
            ProdutoUnidadeRepository produtoUnidadeRepository,
            EstoqueRepository estoqueRepository,
            UnidadeRepository unidadeRepository,
            UsuarioRepository usuarioRepository) {

        this.pedidoRepository = pedidoRepository;
        this.itemPedidoRepository = itemPedidoRepository;
        this.produtoUnidadeRepository = produtoUnidadeRepository;
        this.estoqueRepository = estoqueRepository;
        this.unidadeRepository = unidadeRepository;
        this.usuarioRepository = usuarioRepository;
    }

    /**
     * Cria um novo pedido com os itens informados.
     *
     * Obtém o usuário autenticado, valida o canal e a unidade,
     * verifica a disponibilidade e o estoque dos produtos,
     * calcula os subtotais e salva o pedido.
     *
     * @param dados informações necessárias para criar o pedido.
     * @return pedido criado com seus valores calculados.
     * @throws IllegalArgumentException caso alguma regra de negócio seja violada.
     * @throws EntityNotFoundException caso a unidade, o produto ou o estoque não exista.
     */
    @Transactional
    public Pedido salvar(CriarPedido dados) {

        // Identifica o usuário atualmente autenticado no sistema.
        Usuario usuario = usuarioAtual();

        // Valida se o canal informado pertence à lista de canais permitidos.
        if (dados.canalPedido() == null ||
                !CANAIS_VALIDOS.contains(dados.canalPedido().trim().toUpperCase())) {
            throw new IllegalArgumentException("Canal do pedido inválido");
        }

        // Verifica se a unidade escolhida existe no banco de dados.
        if (!unidadeRepository.existsById(dados.unidadeId())) {
            throw new EntityNotFoundException("Unidade não encontrada");
        }

        // Cria a entidade que representará o novo pedido.
        Pedido pedido = new Pedido();

        // Associa o pedido ao usuário autenticado.
        pedido.setUsuarioId(usuario.getId());

        // Define a unidade responsável pelo atendimento do pedido.
        pedido.setUnidadeId(dados.unidadeId());

        // Armazena o canal em letras maiúsculas para padronização.
        pedido.setCanalPedido(dados.canalPedido().trim().toUpperCase());

        // Registra a observação informada pelo usuário.
        pedido.setObservacao(dados.observacao());

        // Define o status inicial do pedido.
        pedido.setStatus("AGUARDANDO_PAGAMENTO");

        // Inicializa os valores financeiros do pedido.
        pedido.setValorSubtotal(BigDecimal.ZERO);
        pedido.setValorDesconto(BigDecimal.ZERO);
        pedido.setValorTotal(BigDecimal.ZERO);

        // Salva o pedido inicialmente para obter seu identificador.
        pedido = pedidoRepository.save(pedido);

        // Acumulador utilizado para calcular o subtotal de todos os itens.
        BigDecimal subtotalGeral = BigDecimal.ZERO;

        // Percorre os itens enviados na solicitação de criação do pedido.
        for (CriarPedido.Item itemDados : dados.itens()) {

            // Busca o produto vinculado à unidade selecionada.
            ProdutoUnidade produtoUnidade = produtoUnidadeRepository
                    .findById(itemDados.produtoUnidadeId())
                    .orElseThrow(() ->
                            new EntityNotFoundException("Produto da unidade não encontrado"));

            // Garante que o produto pertence à unidade informada no pedido.
            if (!produtoUnidade.getUnidadeId().equals(dados.unidadeId())) {
                throw new IllegalArgumentException(
                        "O produto não pertence à unidade informada");
            }

            // Impede a inclusão de produtos indisponíveis para venda.
            if (!Boolean.TRUE.equals(produtoUnidade.getDisponivel())) {
                throw new IllegalArgumentException(
                        "O produto não está disponível para venda");
            }

            // Busca o registro de estoque correspondente ao produto da unidade.
            Estoque estoque = estoqueRepository
                    .findByProdutoUnidadeId(produtoUnidade.getId())
                    .orElseThrow(() ->
                            new EntityNotFoundException("Estoque do produto não encontrado"));

            // Verifica se a quantidade disponível atende à quantidade solicitada.
            if (estoque.getQuantidadeAtual() < itemDados.quantidade()) {
                throw new IllegalArgumentException(
                        "Estoque insuficiente para o produto da unidade: "
                                + produtoUnidade.getId());
            }

            // Obtém o preço unitário cadastrado para o produto naquela unidade.
            BigDecimal precoUnitario = produtoUnidade.getPreco();

            // Calcula o subtotal do item multiplicando o preço pela quantidade.
            BigDecimal subtotalItem = precoUnitario.multiply(
                    BigDecimal.valueOf(itemDados.quantidade()));

            // Cria a entidade que representa o item dentro do pedido.
            ItemPedido itemPedido = new ItemPedido();

            // Associa o item ao pedido recém-criado.
            itemPedido.setPedidoId(pedido.getId());

            // Identifica o produto comercializado pela unidade.
            itemPedido.setProdutoUnidadeId(produtoUnidade.getId());

            // Registra a quantidade solicitada.
            itemPedido.setQuantidade(itemDados.quantidade());

            // Armazena o preço unitário utilizado no momento da compra.
            itemPedido.setPrecoUnitario(precoUnitario);

            // Registra o subtotal calculado para o item.
            itemPedido.setSubtotal(subtotalItem);

            // Persiste o item no banco de dados.
            itemPedidoRepository.save(itemPedido);

            // Adiciona o subtotal do item ao valor acumulado do pedido.
            subtotalGeral = subtotalGeral.add(subtotalItem);
        }

        // Atualiza o pedido com o subtotal calculado a partir de seus itens.
        pedido.setValorSubtotal(subtotalGeral);

        // Inicialmente, o pedido ainda não possui descontos aplicados.
        pedido.setValorDesconto(BigDecimal.ZERO);

        // Define o valor total inicial como o subtotal dos itens.
        pedido.setValorTotal(subtotalGeral);

        // Salva novamente o pedido com os valores financeiros calculados.
        return pedidoRepository.save(pedido);
    }

    /**
     * Lista os pedidos disponíveis para consulta pelo usuário autenticado.
     *
     * Administradores podem visualizar todos os pedidos.
     * Usuários comuns visualizam somente os próprios pedidos.
     *
     * @return lista de pedidos conforme o nível de acesso.
     */
    public List<Pedido> listarTodos() {

        // Administradores possuem permissão para consultar todos os pedidos.
        if (usuarioEhAdmin()) {
            return pedidoRepository.findAll();
        }

        // Obtém o usuário autenticado para restringir a consulta.
        Usuario usuario = usuarioAtual();

        // Retorna somente os pedidos pertencentes ao usuário.
        return pedidoRepository.findByUsuarioId(usuario.getId());
    }

    /**
     * Busca um pedido pelo identificador.
     *
     * Antes de retornar o pedido, verifica se o usuário possui
     * permissão para acessá-lo.
     *
     * @param id identificador do pedido.
     * @return pedido encontrado.
     * @throws EntityNotFoundException caso o pedido não exista.
     * @throws AccessDeniedException caso o usuário não tenha permissão.
     */
    public Pedido buscarPorId(Long id) {

        // Busca o pedido pelo identificador informado.
        Pedido pedido = pedidoRepository.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException("Pedido não encontrado"));

        // Verifica se o usuário atual pode consultar esse pedido.
        verificarAcesso(pedido);

        return pedido;
    }

    /**
     * Lista os pedidos de um usuário específico.
     *
     * Administradores podem consultar qualquer usuário.
     * Usuários comuns somente podem consultar seus próprios pedidos.
     *
     * @param usuarioId identificador do usuário.
     * @return lista de pedidos do usuário informado.
     * @throws AccessDeniedException caso um usuário comum tente consultar
     *                                pedidos de outra pessoa.
     */
    public List<Pedido> listarPorUsuario(Long usuarioId) {

        // Administradores podem consultar os pedidos de qualquer usuário.
        if (usuarioEhAdmin()) {
            return pedidoRepository.findByUsuarioId(usuarioId);
        }

        // Identifica o usuário autenticado.
        Usuario usuario = usuarioAtual();

        // Impede que usuários comuns consultem pedidos de terceiros.
        if (!usuario.getId().equals(usuarioId)) {
            throw new AccessDeniedException(
                    "Você não tem permissão para consultar pedidos de outro usuário");
        }

        // Retorna os pedidos pertencentes ao próprio usuário.
        return pedidoRepository.findByUsuarioId(usuarioId);
    }

    /**
     * Lista os pedidos realizados em uma unidade específica.
     *
     * Administradores consultam diretamente todos os pedidos da unidade.
     * Usuários comuns visualizam somente seus pedidos daquela unidade.
     *
     * @param unidadeId identificador da unidade.
     * @return lista de pedidos associados à unidade.
     */
    public List<Pedido> listarPorUnidade(Long unidadeId) {

        // Administradores podem consultar todos os pedidos da unidade.
        if (usuarioEhAdmin()) {
            return pedidoRepository.findByUnidadeId(unidadeId);
        }

        // Obtém o usuário autenticado.
        Usuario usuario = usuarioAtual();

        // Busca os pedidos do usuário e mantém somente os da unidade solicitada.
        return pedidoRepository.findByUsuarioId(usuario.getId())
                .stream()
                .filter(pedido -> pedido.getUnidadeId().equals(unidadeId))
                .toList();
    }

    /**
     * Lista os pedidos de acordo com o status informado.
     *
     * Administradores consultam diretamente pelo status.
     * Usuários comuns visualizam somente os próprios pedidos com esse status.
     *
     * @param status situação atual dos pedidos que serão consultados.
     * @return lista de pedidos encontrados.
     */
    public List<Pedido> listarPorStatus(String status) {

        // Administradores podem consultar pedidos de qualquer usuário pelo status.
        if (usuarioEhAdmin()) {
            return pedidoRepository.findByStatus(status);
        }

        // Identifica o usuário autenticado.
        Usuario usuario = usuarioAtual();

        // Filtra os pedidos do próprio usuário pelo status informado.
        return pedidoRepository.findByUsuarioId(usuario.getId())
                .stream()
                .filter(pedido -> pedido.getStatus().equalsIgnoreCase(status))
                .toList();
    }

    /**
     * Lista os pedidos de acordo com o canal de realização.
     *
     * Caso o canal não seja informado, utiliza a listagem geral.
     * Também valida se o canal pertence à lista de valores permitidos.
     *
     * @param canalPedido canal utilizado para realizar o pedido.
     * @return lista de pedidos encontrados.
     * @throws IllegalArgumentException caso o canal seja inválido.
     */
    public List<Pedido> listarPorCanal(String canalPedido) {

        // Quando o canal não é informado, retorna a listagem geral permitida ao usuário.
        if (canalPedido == null || canalPedido.isBlank()) {
            return listarTodos();
        }

        // Padroniza o canal informado para letras maiúsculas.
        String canal = canalPedido.trim().toUpperCase();

        // Verifica se o canal informado está entre os canais aceitos pelo sistema.
        if (!CANAIS_VALIDOS.contains(canal)) {
            throw new IllegalArgumentException("Canal do pedido inválido");
        }

        // Administradores podem consultar pedidos de todos os usuários pelo canal.
        if (usuarioEhAdmin()) {
            return pedidoRepository.findByCanalPedido(canal);
        }

        // Obtém o usuário autenticado.
        Usuario usuario = usuarioAtual();

        // Filtra os pedidos do próprio usuário pelo canal informado.
        return pedidoRepository.findByUsuarioId(usuario.getId())
                .stream()
                .filter(pedido -> pedido.getCanalPedido().equalsIgnoreCase(canal))
                .toList();
    }

    /**
     * Atualiza informações de um pedido existente.
     *
     * Permite alterar o status, desde que a transição seja válida,
     * e atualizar a observação do pedido.
     *
     * @param id identificador do pedido que será atualizado.
     * @param dados objeto contendo os novos dados do pedido.
     * @return pedido atualizado.
     * @throws EntityNotFoundException caso o pedido não exista.
     * @throws IllegalArgumentException caso a transição de status não seja permitida.
     */
    @Transactional
    public Pedido atualizar(Long id, Pedido dados) {

        // Busca o pedido que será atualizado.
        Pedido pedido = pedidoRepository.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException("Pedido não encontrado"));

        // Atualiza o status somente quando um novo valor foi informado.
        if (dados.getStatus() != null) {

            // Verifica se a mudança de status respeita o fluxo permitido.
            validarTransicaoStatus(pedido.getStatus(), dados.getStatus());

            // Aplica o novo status ao pedido.
            pedido.setStatus(dados.getStatus());
        }

        // Atualiza a observação somente quando um novo valor foi informado.
        if (dados.getObservacao() != null) {
            pedido.setObservacao(dados.getObservacao());
        }

        // Persiste as alterações realizadas no pedido.
        return pedidoRepository.save(pedido);
    }

    /**
     * Confirma um pedido após a aprovação do pagamento.
     *
     * A confirmação somente ocorre quando o pedido está
     * aguardando pagamento.
     *
     * @param pedidoId identificador do pedido que será confirmado.
     * @return pedido com o status atualizado.
     * @throws EntityNotFoundException caso o pedido não exista.
     * @throws IllegalArgumentException caso o pedido não esteja aguardando pagamento.
     */
    @Transactional
    public Pedido confirmarPorPagamento(Long pedidoId) {

        // Busca o pedido relacionado ao pagamento.
        Pedido pedido = pedidoRepository.findById(pedidoId)
                .orElseThrow(() ->
                        new EntityNotFoundException("Pedido não encontrado"));

        // Garante que somente pedidos aguardando pagamento possam ser confirmados.
        if (!"AGUARDANDO_PAGAMENTO".equals(pedido.getStatus())) {
            throw new IllegalArgumentException(
                    "O pedido não está aguardando pagamento");
        }

        // Atualiza o status após a confirmação do pagamento.
        pedido.setStatus("CONFIRMADO");

        // Salva o pedido com o novo status.
        return pedidoRepository.save(pedido);
    }

    /**
     * Exclui um pedido e seus respectivos itens.
     *
     * Primeiro remove os itens vinculados ao pedido e, em seguida,
     * remove o próprio pedido.
     *
     * @param id identificador do pedido que será excluído.
     * @throws EntityNotFoundException caso o pedido não exista.
     */
    @Transactional
    public void excluir(Long id) {

        // Busca o pedido que será removido.
        Pedido pedido = pedidoRepository.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException("Pedido não encontrado"));

        // Remove todos os itens associados ao pedido.
        itemPedidoRepository.deleteAll(
                itemPedidoRepository.findByPedidoId(id));

        // Remove o registro principal do pedido.
        pedidoRepository.delete(pedido);
    }

    /**
     * Valida se uma mudança de status do pedido é permitida.
     *
     * Define as transições possíveis entre os estados do pedido,
     * impedindo mudanças que não respeitem o fluxo operacional.
     *
     * @param atual status atual do pedido.
     * @param novo novo status solicitado.
     * @throws IllegalArgumentException caso a transição não seja permitida.
     */
    private void validarTransicaoStatus(String atual, String novo) {

        // Define as transições de status permitidas para cada situação.
        boolean permitida = switch (atual) {
            case "AGUARDANDO_PAGAMENTO" -> novo.equals("CANCELADO");
            case "PENDENTE" -> novo.equals("CONFIRMADO") || novo.equals("CANCELADO");
            case "CONFIRMADO" -> novo.equals("EM_PREPARACAO") || novo.equals("CANCELADO");
            case "EM_PREPARACAO" -> novo.equals("PRONTO") || novo.equals("CANCELADO");
            case "PRONTO" -> novo.equals("ENTREGUE") || novo.equals("CANCELADO");
            default -> false;
        };

        // Impede a alteração quando a transição não estiver prevista nas regras.
        if (!permitida) {
            throw new IllegalArgumentException(
                    "Transição de status não permitida: "
                            + atual + " para " + novo);
        }
    }

    /**
     * Verifica se o usuário autenticado possui acesso a determinado pedido.
     *
     * Administradores possuem acesso geral.
     * Usuários comuns somente podem acessar pedidos próprios.
     *
     * @param pedido pedido cujo acesso será verificado.
     * @throws AccessDeniedException caso o usuário não tenha permissão.
     */
    private void verificarAcesso(Pedido pedido) {

        // Administradores não precisam passar pela verificação de propriedade.
        if (usuarioEhAdmin()) {
            return;
        }

        // Obtém os dados do usuário autenticado.
        Usuario usuario = usuarioAtual();

        // Compara o proprietário do pedido com o usuário da sessão.
        if (!pedido.getUsuarioId().equals(usuario.getId())) {
            throw new AccessDeniedException(
                    "Você não tem permissão para acessar este pedido");
        }
    }

    /**
     * Verifica se o usuário autenticado possui o papel de administrador.
     *
     * Consulta as autoridades presentes na autenticação atual
     * e procura pela autoridade ROLE_ADMIN.
     *
     * @return true se o usuário for administrador; caso contrário, false.
     */
    private boolean usuarioEhAdmin() {

        // Recupera os dados de autenticação armazenados no contexto de segurança.
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        // Verifica se existe autenticação e se ela contém a autoridade de administrador.
        return authentication != null &&
                authentication.getAuthorities().stream()
                        .anyMatch(authority ->
                                authority.getAuthority().equals("ROLE_ADMIN"));
    }

    /**
     * Recupera o usuário atualmente autenticado.
     *
     * Utiliza o e-mail presente na autenticação para localizar
     * o cadastro correspondente no banco de dados.
     *
     * @return entidade do usuário autenticado.
     * @throws AccessDeniedException caso não exista autenticação válida.
     * @throws EntityNotFoundException caso o usuário autenticado não seja encontrado.
     */
    private Usuario usuarioAtual() {

        // Obtém as informações da autenticação atual.
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        // Impede operações quando não existe uma autenticação válida.
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new AccessDeniedException("Usuário não autenticado");
        }

        // Localiza o usuário no banco utilizando o e-mail da autenticação.
        return usuarioRepository.findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new EntityNotFoundException("Usuário autenticado não encontrado"));
    }
}
