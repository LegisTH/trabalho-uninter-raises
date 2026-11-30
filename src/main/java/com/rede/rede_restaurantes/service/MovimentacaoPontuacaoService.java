
package com.rede.rede_restaurantes.service;

import com.rede.rede_restaurantes.entity.CarteiraPontuacao;
import com.rede.rede_restaurantes.entity.MovimentacaoPontuacao;
import com.rede.rede_restaurantes.entity.Pedido;
import com.rede.rede_restaurantes.entity.Usuario;

import com.rede.rede_restaurantes.repository.MovimentacaoPontuacaoRepository;
import com.rede.rede_restaurantes.repository.CarteiraPontuacaoRepository;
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
import java.util.Optional;

/**
 * Service responsável pelo gerenciamento das movimentações de pontuação.
 *
 * Permite consultar o histórico de pontos, registrar créditos e débitos
 * e controlar o acesso às movimentações conforme o usuário autenticado.
 *
 * Usuários comuns podem consultar apenas suas próprias movimentações,
 * enquanto administradores possuem acesso a todas as carteiras.
 */
@Service
public class MovimentacaoPontuacaoService {

    // Repositório responsável pelas operações com movimentações de pontuação.
    private final MovimentacaoPontuacaoRepository movimentacaoPontuacaoRepository;

    // Repositório responsável pela consulta e atualização das carteiras.
    private final CarteiraPontuacaoRepository carteiraPontuacaoRepository;

    // Repositório utilizado para consultar os pedidos.
    private final PedidoRepository pedidoRepository;

    // Repositório utilizado para consultar os usuários.
    private final UsuarioRepository usuarioRepository;

    /**
     * Inicializa o service com os repositórios necessários.
     *
     * @param movimentacaoPontuacaoRepository repositório de movimentações de pontuação.
     * @param carteiraPontuacaoRepository repositório de carteiras de pontuação.
     * @param pedidoRepository repositório de pedidos.
     * @param usuarioRepository repositório de usuários.
     */
    public MovimentacaoPontuacaoService(
            MovimentacaoPontuacaoRepository movimentacaoPontuacaoRepository,
            CarteiraPontuacaoRepository carteiraPontuacaoRepository,
            PedidoRepository pedidoRepository,
            UsuarioRepository usuarioRepository) {

        this.movimentacaoPontuacaoRepository = movimentacaoPontuacaoRepository;
        this.carteiraPontuacaoRepository = carteiraPontuacaoRepository;
        this.pedidoRepository = pedidoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    /**
     * Verifica se o usuário autenticado possui o perfil de administrador.
     *
     * @return true se o usuário possuir a autoridade ROLE_ADMIN;
     *         caso contrário, false.
     */
    private boolean usuarioEhAdmin() {

        // Recupera os dados de autenticação da requisição atual.
        Authentication autenticacao =
                SecurityContextHolder.getContext().getAuthentication();

        // Verifica se existe autenticação e se ela contém a autoridade de administrador.
        return autenticacao != null
                && autenticacao.getAuthorities().stream()
                        .anyMatch(autoridade ->
                                autoridade.getAuthority().equals("ROLE_ADMIN"));
    }

    /**
     * Recupera o usuário atualmente autenticado.
     *
     * @return entidade do usuário autenticado.
     * @throws AccessDeniedException caso não exista um usuário autenticado.
     * @throws EntityNotFoundException caso o usuário não seja encontrado no banco.
     */
    private Usuario usuarioAtual() {

        // Obtém as informações de autenticação do contexto de segurança.
        Authentication autenticacao =
                SecurityContextHolder.getContext().getAuthentication();

        // Impede o acesso quando não existe uma autenticação válida.
        if (autenticacao == null || !autenticacao.isAuthenticated()) {
            throw new AccessDeniedException("Usuário não autenticado");
        }

        // Busca o usuário pelo e-mail utilizado na autenticação.
        return usuarioRepository.findByEmail(autenticacao.getName())
                .orElseThrow(() ->
                        new EntityNotFoundException("Usuário não encontrado"));
    }

    /**
     * Verifica se o usuário atual pode acessar determinada carteira.
     *
     * Administradores possuem acesso a qualquer carteira.
     * Usuários comuns podem acessar somente a própria carteira.
     *
     * @param carteiraId identificador da carteira que será consultada.
     * @throws EntityNotFoundException caso a carteira não exista.
     * @throws AccessDeniedException caso o usuário não tenha permissão.
     */
    private void verificarAcessoCarteira(Long carteiraId) {

        // Administradores não possuem restrição de acesso às carteiras.
        if (usuarioEhAdmin()) {
            return;
        }

        // Busca a carteira pelo identificador informado.
        CarteiraPontuacao carteira = carteiraPontuacaoRepository
                .findById(carteiraId)
                .orElseThrow(() ->
                        new EntityNotFoundException("Carteira não encontrada"));

        // Confere se a carteira pertence ao usuário autenticado.
        if (!carteira.getUsuarioId().equals(usuarioAtual().getId())) {
            throw new AccessDeniedException(
                    "Você não tem permissão para acessar esta carteira");
        }
    }

    /**
     * Verifica se o usuário atual pode acessar determinado pedido.
     *
     * Administradores podem acessar qualquer pedido.
     * Usuários comuns podem acessar somente os próprios pedidos.
     *
     * @param pedidoId identificador do pedido que será consultado.
     * @throws EntityNotFoundException caso o pedido não exista.
     * @throws AccessDeniedException caso o usuário não tenha permissão.
     */
    private void verificarAcessoPedido(Long pedidoId) {

        // Administradores possuem acesso a todos os pedidos.
        if (usuarioEhAdmin()) {
            return;
        }

        // Busca o pedido pelo identificador informado.
        Pedido pedido = pedidoRepository.findById(pedidoId)
                .orElseThrow(() ->
                        new EntityNotFoundException("Pedido não encontrado"));

        // Verifica se o pedido pertence ao usuário autenticado.
        if (!pedido.getUsuarioId().equals(usuarioAtual().getId())) {
            throw new AccessDeniedException(
                    "Você não tem permissão para acessar este pedido");
        }
    }

    /**
     * Lista as movimentações de pontuação disponíveis para o usuário.
     *
     * Administradores recebem todas as movimentações.
     * Usuários comuns recebem somente as movimentações de suas carteiras.
     *
     * @return lista de movimentações permitidas ao usuário autenticado.
     */
    public List<MovimentacaoPontuacao> listarTodos() {

        // Retorna todas as movimentações quando o usuário é administrador.
        if (usuarioEhAdmin()) {
            return movimentacaoPontuacaoRepository.findAll();
        }

        // Recupera o identificador do usuário autenticado.
        Long usuarioId = usuarioAtual().getId();

        // Filtra as movimentações para manter apenas as relacionadas
        // às carteiras pertencentes ao usuário atual.
        return movimentacaoPontuacaoRepository.findAll().stream()
                .filter(movimentacao -> {
                    CarteiraPontuacao carteira =
                            carteiraPontuacaoRepository
                                    .findById(movimentacao.getCarteiraId())
                                    .orElse(null);

                    return carteira != null
                            && carteira.getUsuarioId().equals(usuarioId);
                })
                .toList();
    }

    /**
     * Busca uma movimentação de pontuação pelo identificador.
     *
     * Usuários comuns somente podem consultar movimentações
     * vinculadas às próprias carteiras.
     *
     * @param id identificador da movimentação.
     * @return movimentação encontrada ou Optional vazio.
     * @throws EntityNotFoundException caso a carteira não exista.
     * @throws AccessDeniedException caso o usuário não tenha permissão.
     */
    public Optional<MovimentacaoPontuacao> buscarPorId(Long id) {

        // Busca a movimentação pelo identificador informado.
        Optional<MovimentacaoPontuacao> movimentacao =
                movimentacaoPontuacaoRepository.findById(id);

        // Retorna o resultado diretamente quando não existe registro
        // ou quando o usuário possui perfil de administrador.
        if (movimentacao.isEmpty() || usuarioEhAdmin()) {
            return movimentacao;
        }

        // Verifica se o usuário pode acessar a carteira relacionada
        // à movimentação encontrada.
        verificarAcessoCarteira(movimentacao.get().getCarteiraId());

        return movimentacao;
    }

    /**
     * Lista as movimentações vinculadas a uma carteira específica.
     *
     * Antes da consulta, verifica se o usuário possui permissão
     * para acessar a carteira informada.
     *
     * @param carteiraId identificador da carteira.
     * @return lista de movimentações da carteira.
     * @throws EntityNotFoundException caso a carteira não exista.
     * @throws AccessDeniedException caso o usuário não tenha permissão.
     */
    public List<MovimentacaoPontuacao> listarPorCarteira(Long carteiraId) {

        // Confere se o usuário pode acessar a carteira solicitada.
        verificarAcessoCarteira(carteiraId);

        // Retorna todas as movimentações associadas à carteira.
        return movimentacaoPontuacaoRepository.findByCarteiraId(carteiraId);
    }

    /**
     * Lista as movimentações de pontuação associadas a um pedido.
     *
     * Verifica se o usuário autenticado é o proprietário do pedido
     * ou se possui perfil de administrador.
     *
     * @param pedidoId identificador do pedido.
     * @return lista de movimentações relacionadas ao pedido.
     * @throws EntityNotFoundException caso o pedido não exista.
     * @throws AccessDeniedException caso o usuário não tenha permissão.
     */
    public List<MovimentacaoPontuacao> listarPorPedido(Long pedidoId) {

        // Verifica se o usuário possui autorização para acessar o pedido.
        verificarAcessoPedido(pedidoId);

        // Busca as movimentações vinculadas ao pedido.
        return movimentacaoPontuacaoRepository.findByPedidoId(pedidoId);
    }

    /**
     * Registra uma movimentação de pontuação na carteira.
     *
     * Permite adicionar pontos por meio de créditos ou descontá-los
     * por meio de débitos, atualizando o saldo da carteira.
     *
     * Somente administradores podem executar esta operação.
     *
     * @param movimentacao dados da movimentação que será registrada.
     * @return movimentação salva no banco de dados.
     * @throws IllegalArgumentException caso os dados informados sejam inválidos.
     * @throws EntityNotFoundException caso a carteira ou o pedido não exista.
     */
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public MovimentacaoPontuacao salvar(
            MovimentacaoPontuacao movimentacao) {

        // Verifica se o identificador da carteira foi informado.
        if (movimentacao.getCarteiraId() == null) {
            throw new IllegalArgumentException(
                    "A carteira é obrigatória");
        }

        // Busca a carteira que receberá a movimentação.
        CarteiraPontuacao carteira = carteiraPontuacaoRepository
                .findById(movimentacao.getCarteiraId())
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Carteira de pontuação não encontrada"));

        // Caso exista um pedido associado, verifica se ele está cadastrado.
        if (movimentacao.getPedidoId() != null
                && !pedidoRepository.existsById(movimentacao.getPedidoId())) {

            throw new EntityNotFoundException("Pedido não encontrado");
        }

        // Impede o registro de quantidades nulas, zero ou negativas.
        if (movimentacao.getQuantidade() == null
                || movimentacao.getQuantidade() <= 0) {

            throw new IllegalArgumentException(
                    "A quantidade de pontos deve ser maior que zero");
        }

        // Verifica se o tipo da movimentação foi informado corretamente.
        if (movimentacao.getTipo() == null
                || movimentacao.getTipo().isBlank()) {

            throw new IllegalArgumentException(
                    "O tipo de movimentação é obrigatório");
        }

        // Remove espaços extras e padroniza o tipo em letras maiúsculas.
        String tipo = movimentacao.getTipo().trim().toUpperCase();

        // Define a operação que será realizada no saldo da carteira.
        switch (tipo) {

            // CREDITO: adiciona pontos ao saldo atual.
            case "CREDITO":
                carteira.setSaldo(Math.addExact(
                        carteira.getSaldo(),
                        movimentacao.getQuantidade()));
                break;

            // DEBITO: desconta pontos do saldo atual.
            case "DEBITO":

                // Verifica se a carteira possui saldo suficiente.
                if (carteira.getSaldo() < movimentacao.getQuantidade()) {
                    throw new IllegalArgumentException(
                            "Saldo de pontos insuficiente para realizar o débito");
                }

                // Subtrai a quantidade de pontos solicitada.
                carteira.setSaldo(
                        carteira.getSaldo() - movimentacao.getQuantidade());
                break;

            // Rejeita tipos de movimentação diferentes dos permitidos.
            default:
                throw new IllegalArgumentException(
                        "Tipo de movimentação inválido. Use CREDITO ou DEBITO");
        }

        // Armazena o tipo padronizado na entidade da movimentação.
        movimentacao.setTipo(tipo);

        // Salva o saldo atualizado da carteira.
        carteiraPontuacaoRepository.save(carteira);

        // Registra a movimentação de pontuação no banco de dados.
        return movimentacaoPontuacaoRepository.save(movimentacao);
    }

    /**
     * Exclui uma movimentação de pontuação e ajusta o saldo da carteira.
     *
     * Antes de remover o registro, realiza o estorno correspondente:
     * créditos são descontados do saldo e débitos são devolvidos.
     *
     * Somente administradores podem executar esta operação.
     *
     * @param id identificador da movimentação que será excluída.
     * @throws EntityNotFoundException caso a movimentação ou carteira não exista.
     * @throws IllegalArgumentException caso não seja possível realizar o estorno.
     */
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public void excluir(Long id) {

        // Busca a movimentação que será excluída.
        MovimentacaoPontuacao movimentacao =
                movimentacaoPontuacaoRepository.findById(id)
                        .orElseThrow(() ->
                                new EntityNotFoundException(
                                        "Movimentação de pontuação não encontrada"));

        // Recupera a carteira relacionada à movimentação.
        CarteiraPontuacao carteira = carteiraPontuacaoRepository
                .findById(movimentacao.getCarteiraId())
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Carteira de pontuação não encontrada"));

        // Se a movimentação for um crédito, remove os pontos anteriormente adicionados.
        if ("CREDITO".equalsIgnoreCase(movimentacao.getTipo())) {

            // Impede o estorno caso o saldo atual seja insuficiente.
            if (carteira.getSaldo() < movimentacao.getQuantidade()) {
                throw new IllegalArgumentException(
                        "Não é possível excluir esta movimentação: "
                        + "o saldo atual é insuficiente para estornar o crédito");
            }

            // Subtrai do saldo os pontos referentes ao crédito excluído.
            carteira.setSaldo(
                    carteira.getSaldo() - movimentacao.getQuantidade());

        // Se a movimentação for um débito, devolve os pontos descontados.
        } else if ("DEBITO".equalsIgnoreCase(movimentacao.getTipo())) {

            // Adiciona novamente ao saldo a quantidade debitada anteriormente.
            carteira.setSaldo(Math.addExact(
                    carteira.getSaldo(),
                    movimentacao.getQuantidade()));
        }

        // Persiste o saldo atualizado após o estorno.
        carteiraPontuacaoRepository.save(carteira);

        // Remove o registro da movimentação do banco de dados.
        movimentacaoPontuacaoRepository.delete(movimentacao);
    }
}
