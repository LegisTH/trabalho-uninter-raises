
package com.rede.rede_restaurantes.service;

import com.rede.rede_restaurantes.entity.CarteiraPontuacao;
import com.rede.rede_restaurantes.entity.Usuario;
import com.rede.rede_restaurantes.repository.CarteiraPontuacaoRepository;
import com.rede.rede_restaurantes.repository.UsuarioRepository;

import jakarta.persistence.EntityNotFoundException;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * Service responsável pelas regras de negócio da carteira de pontuação.
 *
 * Gerencia a consulta, o cadastro e a exclusão das carteiras
 * utilizadas pelos usuários no programa de fidelidade.
 * Também controla o acesso de acordo com o perfil do usuário autenticado.
 */
@Service
public class CarteiraPontuacaoService {

    // Repositório responsável pelo acesso aos dados das carteiras de pontuação.
    private final CarteiraPontuacaoRepository carteiraPontuacaoRepository;

    // Repositório utilizado para consultar os dados dos usuários.
    private final UsuarioRepository usuarioRepository;

    // Recebe os repositórios por injeção de dependência.
    public CarteiraPontuacaoService(
            CarteiraPontuacaoRepository carteiraPontuacaoRepository,
            UsuarioRepository usuarioRepository) {

        this.carteiraPontuacaoRepository = carteiraPontuacaoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    /**
     * Verifica se o usuário autenticado possui perfil de administrador.
     *
     * @return true se o usuário possuir a autoridade ROLE_ADMIN;
     *         caso contrário, retorna false.
     */
    private boolean usuarioEhAdmin() {
        // Recupera as informações de autenticação da sessão atual.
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
     * @throws EntityNotFoundException caso o usuário não seja encontrado no banco.
     */
    private Usuario usuarioAtual() {
        // Obtém os dados de autenticação do usuário atual.
        Authentication autenticacao =
                SecurityContextHolder.getContext().getAuthentication();

        // Impede a continuidade caso não exista uma autenticação válida.
        if (autenticacao == null || !autenticacao.isAuthenticated()) {
            throw new AccessDeniedException("Usuário não autenticado");
        }

        // Localiza o usuário no banco utilizando o e-mail da autenticação.
        return usuarioRepository.findByEmail(autenticacao.getName())
                .orElseThrow(() ->
                        new EntityNotFoundException("Usuário não encontrado"));
    }

    /**
     * Lista as carteiras de pontuação disponíveis para consulta.
     * Administradores podem visualizar todas as carteiras.
     * Usuários comuns visualizam somente a própria carteira.
     *
     * @return lista de carteiras permitidas para o usuário autenticado.
     */
    public List<CarteiraPontuacao> listarTodos() {

        // Administradores possuem acesso à lista completa.
        if (usuarioEhAdmin()) {
            return carteiraPontuacaoRepository.findAll();
        }

        // Recupera o identificador do usuário autenticado.
        Long usuarioId = usuarioAtual().getId();

        // Filtra os resultados para retornar somente as carteiras
        // pertencentes ao usuário atual.
        return carteiraPontuacaoRepository.findAll().stream()
                .filter(carteira ->
                        carteira.getUsuarioId().equals(usuarioId))
                .toList();
    }

    /**
     * Busca uma carteira pelo seu identificador.
     * Administradores podem acessar qualquer carteira.
     * Usuários comuns só podem acessar a própria carteira.
     *
     * @param id identificador da carteira.
     * @return carteira encontrada ou Optional vazio caso não exista.
     * @throws AccessDeniedException caso o usuário tente acessar
     *         a carteira de outra pessoa.
     */
    public Optional<CarteiraPontuacao> buscarPorId(Long id) {

        // Procura a carteira pelo identificador informado.
        Optional<CarteiraPontuacao> carteira =
                carteiraPontuacaoRepository.findById(id);

        // Retorna o resultado se a carteira não existir
        // ou se o usuário autenticado for administrador.
        if (carteira.isEmpty() || usuarioEhAdmin()) {
            return carteira;
        }

        // Verifica se a carteira pertence ao usuário autenticado.
        if (!carteira.get().getUsuarioId().equals(usuarioAtual().getId())) {
            throw new AccessDeniedException(
                    "Você não tem permissão para acessar esta carteira");
        }

        return carteira;
    }

    /**
     * Busca a carteira de pontuação vinculada a um usuário específico.
     * Administradores podem consultar qualquer usuário.
     * Usuários comuns só podem consultar a própria carteira.
     *
     * @param usuarioId identificador do usuário.
     * @return carteira encontrada ou Optional vazio caso não exista.
     * @throws AccessDeniedException caso o usuário tente consultar
     *         a carteira de outra pessoa.
     */
    public Optional<CarteiraPontuacao> buscarPorUsuario(Long usuarioId) {

        // Verifica se o usuário autenticado tem permissão para consultar
        // a carteira solicitada.
        if (!usuarioEhAdmin()
                && !usuarioAtual().getId().equals(usuarioId)) {

            throw new AccessDeniedException(
                    "Você não tem permissão para acessar esta carteira");
        }

        return carteiraPontuacaoRepository.findByUsuarioId(usuarioId);
    }

    /**
     * Cadastra uma nova carteira de pontuação.
     * Verifica se o usuário informado existe e inicia o saldo em zero.
     * A operação exige perfil ADMIN.
     *
     * @param carteira dados da carteira que será cadastrada.
     * @return carteira salva no banco de dados.
     * @throws EntityNotFoundException caso o usuário associado não exista.
     */
    @PreAuthorize("hasRole('ADMIN')")
    public CarteiraPontuacao salvar(CarteiraPontuacao carteira) {

        // Verifica se foi informado um usuário válido para a carteira.
        if (carteira.getUsuarioId() == null
                || !usuarioRepository.existsById(carteira.getUsuarioId())) {

            throw new EntityNotFoundException("Usuário não encontrado");
        }

        // Inicializa o saldo da nova carteira com zero pontos.
        carteira.setSaldo(0);

        return carteiraPontuacaoRepository.save(carteira);
    }

    /**
     * Exclui uma carteira de pontuação pelo seu identificador.
     * Antes da exclusão, verifica se a carteira existe.
     * A operação exige perfil ADMIN.
     *
     * @param id identificador da carteira que será excluída.
     * @throws EntityNotFoundException caso a carteira não seja encontrada.
     */
    @PreAuthorize("hasRole('ADMIN')")
    public void excluir(Long id) {

        // Impede a exclusão caso a carteira não esteja cadastrada.
        if (!carteiraPontuacaoRepository.existsById(id)) {
            throw new EntityNotFoundException("Carteira não encontrada");
        }

        carteiraPontuacaoRepository.deleteById(id);
    }
}
