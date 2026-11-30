
package com.rede.rede_restaurantes.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import com.rede.rede_restaurantes.dto.RespostaGateway;
import com.rede.rede_restaurantes.dto.SolicitarPagamento;

import com.rede.rede_restaurantes.entity.Pagamento;
import com.rede.rede_restaurantes.entity.Pedido;
import com.rede.rede_restaurantes.entity.Usuario;

import com.rede.rede_restaurantes.repository.PagamentoRepository;
import com.rede.rede_restaurantes.repository.PedidoRepository;
import com.rede.rede_restaurantes.repository.UsuarioRepository;

import jakarta.persistence.EntityNotFoundException;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Service responsável pelo gerenciamento dos pagamentos dos pedidos.
 *
 * Realiza consultas de pagamentos, solicita o processamento pelo gateway,
 * registra as respostas recebidas e controla o acesso às informações
 * conforme o usuário autenticado.
 *
 * Também integra a aprovação do pagamento com a baixa do estoque
 * e a confirmação do pedido.
 */
@Service
public class PagamentoService {

    // Repositório responsável pelas operações com pagamentos.
    private final PagamentoRepository pagamentoRepository;

    // Repositório responsável pela consulta dos pedidos.
    private final PedidoRepository pedidoRepository;

    // Repositório responsável pela consulta dos usuários.
    private final UsuarioRepository usuarioRepository;

    // Serviço que simula a comunicação com o gateway de pagamento.
    private final GatewayPagamentoService gatewayPagamentoService;

    // Serviço responsável por registrar as saídas dos produtos do estoque.
    private final MovimentacaoEstoqueService movimentacaoEstoqueService;

    // Serviço responsável pelo gerenciamento e confirmação dos pedidos.
    private final PedidoService pedidoService;

    // Conversor utilizado para transformar objetos Java em JSON.
    private final ObjectMapper objectMapper;

    /**
     * Inicializa o service com os repositórios e serviços necessários.
     *
     * @param pagamentoRepository repositório de pagamentos.
     * @param pedidoRepository repositório de pedidos.
     * @param usuarioRepository repositório de usuários.
     * @param gatewayPagamentoService serviço de processamento de pagamentos.
     * @param movimentacaoEstoqueService serviço de movimentações de estoque.
     * @param pedidoService serviço de gerenciamento de pedidos.
     * @param objectMapper conversor de objetos para JSON.
     */
    public PagamentoService(
            PagamentoRepository pagamentoRepository,
            PedidoRepository pedidoRepository,
            UsuarioRepository usuarioRepository,
            GatewayPagamentoService gatewayPagamentoService,
            MovimentacaoEstoqueService movimentacaoEstoqueService,
            PedidoService pedidoService,
            ObjectMapper objectMapper) {

        this.pagamentoRepository = pagamentoRepository;
        this.pedidoRepository = pedidoRepository;
        this.usuarioRepository = usuarioRepository;
        this.gatewayPagamentoService = gatewayPagamentoService;
        this.movimentacaoEstoqueService = movimentacaoEstoqueService;
        this.pedidoService = pedidoService;
        this.objectMapper = objectMapper;
    }

    /**
     * Verifica se o usuário autenticado possui o perfil de administrador.
     *
     * @return true se possuir a autoridade ROLE_ADMIN; caso contrário, false.
     */
    private boolean usuarioEhAdmin() {

        // Recupera as informações de autenticação da requisição atual.
        Authentication autenticacao =
                SecurityContextHolder.getContext().getAuthentication();

        // Verifica se o usuário possui a autoridade de administrador.
        return autenticacao != null
                && autenticacao.getAuthorities().stream()
                .anyMatch(autoridade ->
                        autoridade.getAuthority().equals("ROLE_ADMIN"));
    }

    /**
     * Recupera a entidade do usuário atualmente autenticado.
     *
     * @return usuário correspondente à autenticação atual.
     * @throws AccessDeniedException caso não exista autenticação válida.
     * @throws EntityNotFoundException caso o usuário não seja encontrado.
     */
    private Usuario usuarioAtual() {

        // Obtém os dados de autenticação do contexto de segurança.
        Authentication autenticacao =
                SecurityContextHolder.getContext().getAuthentication();

        // Impede a operação quando não existe um usuário autenticado.
        if (autenticacao == null || !autenticacao.isAuthenticated()) {
            throw new AccessDeniedException("Usuário não autenticado");
        }

        // Localiza o usuário pelo e-mail utilizado na autenticação.
        return usuarioRepository.findByEmail(autenticacao.getName())
                .orElseThrow(() ->
                        new EntityNotFoundException("Usuário não encontrado"));
    }

    /**
     * Busca um pedido e verifica se o usuário atual pode acessá-lo.
     *
     * Administradores podem acessar qualquer pedido.
     * Usuários comuns podem acessar somente seus próprios pedidos.
     *
     * @param pedidoId identificador do pedido.
     * @return pedido encontrado após a verificação de acesso.
     * @throws EntityNotFoundException caso o pedido não exista.
     * @throws AccessDeniedException caso o usuário não tenha permissão.
     */
    private Pedido verificarAcessoAoPedido(Long pedidoId) {

        // Busca o pedido pelo identificador informado.
        Pedido pedido = pedidoRepository.findById(pedidoId)
                .orElseThrow(() ->
                        new EntityNotFoundException("Pedido não encontrado"));

        // Verifica se o usuário é administrador ou proprietário do pedido.
        if (!usuarioEhAdmin()
                && !pedido.getUsuarioId().equals(usuarioAtual().getId())) {

            throw new AccessDeniedException(
                    "Você não tem permissão para acessar este pagamento");
        }

        return pedido;
    }

    /**
     * Converte um objeto Java para uma representação em formato JSON.
     *
     * Utilizado para armazenar os dados enviados ao gateway
     * e as informações recebidas como resposta.
     *
     * @param objeto objeto que será convertido.
     * @return representação JSON do objeto.
     * @throws IllegalStateException caso ocorra um erro na conversão.
     */
    private String converterParaJson(Object objeto) {

        try {
            // Serializa o objeto Java para uma String no formato JSON.
            return objectMapper.writeValueAsString(objeto);
        } catch (JsonProcessingException e) {
            // Informa que ocorreu uma falha durante a conversão.
            throw new IllegalStateException(
                    "Não foi possível gerar o JSON do pagamento", e);
        }
    }

    /**
     * Lista os pagamentos disponíveis para o usuário autenticado.
     *
     * Administradores recebem todos os pagamentos.
     * Usuários comuns recebem apenas os pagamentos relacionados
     * aos seus próprios pedidos.
     *
     * @return lista de pagamentos permitidos ao usuário.
     */
    public List<Pagamento> listarTodos() {

        // Administradores podem consultar todos os registros.
        if (usuarioEhAdmin()) {
            return pagamentoRepository.findAll();
        }

        // Recupera os dados do usuário autenticado.
        Usuario usuario = usuarioAtual();

        // Filtra os pagamentos para retornar somente aqueles
        // vinculados aos pedidos pertencentes ao usuário atual.
        return pagamentoRepository.findAll().stream()
                .filter(pagamento -> {
                    Optional<Pedido> pedido =
                            pedidoRepository.findById(pagamento.getPedidoId());

                    return pedido.isPresent()
                            && pedido.get().getUsuarioId().equals(usuario.getId());
                })
                .toList();
    }

    /**
     * Busca um pagamento pelo identificador.
     *
     * Usuários comuns somente podem consultar pagamentos
     * relacionados aos próprios pedidos.
     *
     * @param id identificador do pagamento.
     * @return pagamento encontrado ou Optional vazio.
     * @throws EntityNotFoundException caso o pedido relacionado não exista.
     * @throws AccessDeniedException caso o usuário não tenha permissão.
     */
    public Optional<Pagamento> buscarPorId(Long id) {

        // Busca o pagamento pelo identificador informado.
        Optional<Pagamento> pagamento = pagamentoRepository.findById(id);

        // Retorna o resultado diretamente se não houver pagamento
        // ou se o usuário possuir perfil de administrador.
        if (pagamento.isEmpty() || usuarioEhAdmin()) {
            return pagamento;
        }

        // Verifica se o usuário pode acessar o pedido relacionado.
        verificarAcessoAoPedido(pagamento.get().getPedidoId());

        return pagamento;
    }

    /**
     * Lista os pagamentos associados a um pedido específico.
     *
     * @param pedidoId identificador do pedido.
     * @return lista de pagamentos relacionados ao pedido.
     * @throws EntityNotFoundException caso o pedido não exista.
     * @throws AccessDeniedException caso o usuário não tenha permissão.
     */
    public List<Pagamento> listarPorPedido(Long pedidoId) {

        // Verifica se o usuário possui autorização para acessar o pedido.
        verificarAcessoAoPedido(pedidoId);

        // Busca os pagamentos vinculados ao pedido.
        return pagamentoRepository.findByPedidoId(pedidoId);
    }

    /**
     * Busca um pagamento pelo identificador externo retornado pelo gateway.
     *
     * Usuários comuns somente podem consultar pagamentos
     * relacionados aos próprios pedidos.
     *
     * @param identificador identificador externo do pagamento.
     * @return pagamento encontrado ou Optional vazio.
     * @throws EntityNotFoundException caso o pedido relacionado não exista.
     * @throws AccessDeniedException caso o usuário não tenha permissão.
     */
    public Optional<Pagamento> buscarPorIdentificadorExterno(
            String identificador) {

        // Consulta o pagamento utilizando o identificador externo.
        Optional<Pagamento> pagamento =
                pagamentoRepository.findByIdentificadorExterno(identificador);

        // Retorna diretamente quando não há resultado
        // ou quando o usuário é administrador.
        if (pagamento.isEmpty() || usuarioEhAdmin()) {
            return pagamento;
        }

        // Verifica a autorização para acessar o pedido relacionado.
        verificarAcessoAoPedido(pagamento.get().getPedidoId());

        return pagamento;
    }

    /**
     * Lista os pagamentos que possuem determinado status.
     *
     * Esta consulta é restrita aos administradores.
     *
     * @param status situação dos pagamentos que serão consultados.
     * @return lista de pagamentos com o status informado.
     * @throws AccessDeniedException caso o usuário não seja administrador.
     */
    public List<Pagamento> listarPorStatus(String status) {

        // Impede que usuários comuns consultem pagamentos por status.
        if (!usuarioEhAdmin()) {
            throw new AccessDeniedException(
                    "Somente administradores podem consultar pagamentos por status");
        }

        // Busca os pagamentos que correspondem ao status informado.
        return pagamentoRepository.findByStatus(status);
    }

    /**
     * Solicita o processamento de um pagamento pelo gateway.
     *
     * Verifica a propriedade do pedido, a chave de idempotência,
     * o status e o valor do pedido. Depois, envia os dados ao gateway,
     * registra a resposta e, quando o pagamento é aprovado,
     * realiza a baixa do estoque e confirma o pedido.
     *
     * @param dados informações necessárias para solicitar o pagamento.
     * @return registro do pagamento processado.
     * @throws EntityNotFoundException caso o pedido ou usuário não exista.
     * @throws AccessDeniedException caso o usuário não possa pagar o pedido.
     * @throws IllegalArgumentException caso os dados ou o estado do pedido sejam inválidos.
     */
    @Transactional
    @PreAuthorize("isAuthenticated()")
    public Pagamento solicitarPagamento(SolicitarPagamento dados) {

        // Recupera o usuário responsável pela solicitação.
        Usuario usuario = usuarioAtual();

        // Busca o pedido que será pago.
        Pedido pedido = pedidoRepository.findById(dados.getPedidoId())
                .orElseThrow(() ->
                        new EntityNotFoundException("Pedido não encontrado"));

        // Permite o pagamento somente ao proprietário do pedido
        // ou a um administrador.
        if (!pedido.getUsuarioId().equals(usuario.getId())
                && !usuarioEhAdmin()) {

            throw new AccessDeniedException(
                    "Você não tem permissão para pagar este pedido");
        }

        // Verifica se já existe um pagamento com a mesma chave
        // de idempotência, evitando o processamento duplicado.
        Optional<Pagamento> pagamentoExistente =
                pagamentoRepository.findByChaveIdempotencia(
                        dados.getChaveIdempotencia());

        if (pagamentoExistente.isPresent()) {

            Pagamento existente = pagamentoExistente.get();

            // Impede que a mesma chave seja utilizada em outro pedido.
            if (!existente.getPedidoId().equals(pedido.getId())) {
                throw new IllegalArgumentException(
                        "Esta chave de idempotência já foi utilizada em outro pedido");
            }

            // Retorna o pagamento já registrado sem processá-lo novamente.
            return existente;
        }

        // Permite o pagamento somente quando o pedido aguarda pagamento.
        if (!"AGUARDANDO_PAGAMENTO".equals(pedido.getStatus())) {
            throw new IllegalArgumentException(
                    "O pedido não está aguardando pagamento");
        }

        // Verifica se o pedido possui um valor total válido.
        if (pedido.getValorTotal() == null
                || pedido.getValorTotal().signum() <= 0) {

            throw new IllegalArgumentException(
                    "O valor do pedido deve ser maior que zero");
        }

        // Verifica se já existe pagamento pendente ou aprovado
        // associado ao pedido.
        boolean pagamentoExistenteParaPedido =
                pagamentoRepository.existsByPedidoIdAndStatusIn(
                        pedido.getId(),
                        List.of("PENDENTE", "APROVADO"));

        if (pagamentoExistenteParaPedido) {
            throw new IllegalArgumentException(
                    "Já existe um pagamento pendente ou aprovado para este pedido");
        }

        // Monta os dados que serão enviados ao gateway de pagamento.
        Map<String, Object> payloadEnviado = Map.of(
                "pedidoId", pedido.getId(),
                "metodoPagamento", dados.getMetodoPagamento(),
                "valor", pedido.getValorTotal(),
                "chaveIdempotencia", dados.getChaveIdempotencia()
        );

        // Envia o método de pagamento e o valor total ao gateway.
        RespostaGateway resposta =
                gatewayPagamentoService.processarPagamento(
                        dados.getMetodoPagamento(),
                        pedido.getValorTotal());

        // Organiza os dados recebidos na resposta do gateway.
        Map<String, Object> payloadRetorno = Map.of(
                "aprovado", resposta.isAprovado(),
                "identificadorExterno", resposta.getIdentificadorExterno(),
                "status", resposta.getStatus(),
                "mensagem", resposta.getMensagem()
        );

        // Cria uma nova entidade para armazenar os dados do pagamento.
        Pagamento pagamento = new Pagamento();

        // Associa o pagamento ao pedido correspondente.
        pagamento.setPedidoId(pedido.getId());

        // Registra o método de pagamento utilizado.
        pagamento.setMetodoPagamento(dados.getMetodoPagamento());

        // Armazena o valor processado pelo gateway.
        pagamento.setValor(pedido.getValorTotal());

        // Registra a chave utilizada para evitar solicitações duplicadas.
        pagamento.setChaveIdempotencia(dados.getChaveIdempotencia());

        // Armazena o identificador externo retornado pelo gateway.
        pagamento.setIdentificadorExterno(
                resposta.getIdentificadorExterno());

        // Registra o status retornado pelo processamento.
        pagamento.setStatus(resposta.getStatus());

        // Armazena os dados enviados ao gateway em formato JSON.
        pagamento.setPayloadEnviado(converterParaJson(payloadEnviado));

        // Armazena a resposta do gateway em formato JSON.
        pagamento.setPayloadRetorno(converterParaJson(payloadRetorno));

        // Persiste o registro do pagamento no banco de dados.
        pagamento = pagamentoRepository.save(pagamento);

        // Executa as operações posteriores somente quando o pagamento
        // é aprovado pelo gateway.
        if (resposta.isAprovado()) {

            // Registra a saída dos produtos correspondentes ao pedido.
            movimentacaoEstoqueService.registrarSaidaPorPagamento(
                    pedido.getId(),
                    usuario.getId());

            // Atualiza o pedido por meio do serviço responsável.
            pedidoService.confirmarPorPagamento(pedido.getId());
        }

        return pagamento;
    }

    /**
     * Cadastra manualmente um pagamento.
     *
     * A operação é restrita aos administradores e não permite
     * cadastrar diretamente pagamentos com status APROVADO,
     * pois estes devem passar pelo processamento do gateway.
     *
     * @param pagamento dados do pagamento que será cadastrado.
     * @return pagamento salvo no banco de dados.
     * @throws IllegalArgumentException caso os dados sejam inválidos
     *                                  ou já exista pagamento pendente/aprovado.
     * @throws EntityNotFoundException caso o pedido não exista.
     */
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public Pagamento salvar(Pagamento pagamento) {

        // Verifica se o identificador do pedido foi informado.
        if (pagamento.getPedidoId() == null) {
            throw new IllegalArgumentException("O pedido é obrigatório");
        }

        // Busca o pedido associado ao pagamento.
        Pedido pedido = pedidoRepository.findById(pagamento.getPedidoId())
                .orElseThrow(() ->
                        new EntityNotFoundException("Pedido não encontrado"));

        // Confere se o valor informado corresponde ao total do pedido.
        if (pagamento.getValor() == null
                || pedido.getValorTotal() == null
                || pagamento.getValor().compareTo(pedido.getValorTotal()) != 0) {

            throw new IllegalArgumentException(
                    "O valor do pagamento deve ser igual ao valor total do pedido");
        }

        // Impede o cadastro manual de pagamentos aprovados.
        if ("APROVADO".equalsIgnoreCase(pagamento.getStatus())) {
            throw new IllegalArgumentException(
                    "Pagamentos aprovados devem ser processados pelo gateway");
        }

        // Verifica se já existe pagamento pendente ou aprovado para o pedido.
        boolean pagamentoExistente =
                pagamentoRepository.existsByPedidoIdAndStatusIn(
                        pagamento.getPedidoId(),
                        List.of("PENDENTE", "APROVADO"));

        if (pagamentoExistente) {
            throw new IllegalArgumentException(
                    "Já existe um pagamento pendente ou aprovado para este pedido");
        }

        // Salva o pagamento após a validação dos dados.
        return pagamentoRepository.save(pagamento);
    }

    /**
     * Atualiza as informações de um pagamento existente.
     *
     * Permite alterar o status e os dados de integração,
     * respeitando as regras de consistência dos pagamentos.
     * A operação é restrita aos administradores.
     *
     * @param id identificador do pagamento que será atualizado.
     * @param dados novos dados do pagamento.
     * @return pagamento atualizado.
     * @throws EntityNotFoundException caso o pagamento não exista.
     * @throws IllegalArgumentException caso o status seja inválido
     *                                  ou viole as regras de pagamento.
     */
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public Pagamento atualizar(Long id, Pagamento dados) {

        // Busca o pagamento que será atualizado.
        Pagamento pagamento = pagamentoRepository.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException("Pagamento não encontrado"));

        // Verifica se o novo status foi informado corretamente.
        if (dados.getStatus() == null || dados.getStatus().isBlank()) {
            throw new IllegalArgumentException(
                    "O status do pagamento é obrigatório");
        }

        // Impede que um pagamento seja aprovado manualmente
        // quando ainda não possui esse status.
        if ("APROVADO".equalsIgnoreCase(dados.getStatus())
                && !"APROVADO".equals(pagamento.getStatus())) {

            throw new IllegalArgumentException(
                    "Pagamentos aprovados devem ser processados pelo gateway");
        }

        // Verifica se a alteração para PENDENTE ou APROVADO
        // causaria outro pagamento ativo para o mesmo pedido.
        if (dados.getStatus().equals("PENDENTE")
                || dados.getStatus().equals("APROVADO")) {

            boolean outroPagamento =
                    pagamentoRepository.existsByPedidoIdAndStatusInAndIdNot(
                            pagamento.getPedidoId(),
                            List.of("PENDENTE", "APROVADO"),
                            id
                    );

            if (outroPagamento) {
                throw new IllegalArgumentException(
                        "Já existe outro pagamento pendente ou aprovado para este pedido");
            }
        }

        // Atualiza o status do pagamento.
        pagamento.setStatus(dados.getStatus());

        // Atualiza o identificador externo do gateway.
        pagamento.setIdentificadorExterno(
                dados.getIdentificadorExterno());

        // Atualiza os dados enviados ao gateway.
        pagamento.setPayloadEnviado(dados.getPayloadEnviado());

        // Atualiza os dados recebidos como resposta do gateway.
        pagamento.setPayloadRetorno(dados.getPayloadRetorno());

        // Persiste as alterações realizadas.
        return pagamentoRepository.save(pagamento);
    }

    /**
     * Exclui um pagamento pelo identificador.
     *
     * Pagamentos aprovados não podem ser excluídos,
     * preservando o registro de operações financeiras concluídas.
     *
     * A operação é restrita aos administradores.
     *
     * @param id identificador do pagamento que será excluído.
     * @throws EntityNotFoundException caso o pagamento não exista.
     * @throws IllegalArgumentException caso o pagamento esteja aprovado.
     */
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public void excluir(Long id) {

        // Busca o pagamento que será removido.
        Pagamento pagamento = pagamentoRepository.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException("Pagamento não encontrado"));

        // Impede a exclusão de pagamentos que já foram aprovados.
        if ("APROVADO".equals(pagamento.getStatus())) {
            throw new IllegalArgumentException(
                    "Não é permitido excluir um pagamento aprovado");
        }

        // Remove o pagamento do banco de dados.
        pagamentoRepository.delete(pagamento);
    }
}
