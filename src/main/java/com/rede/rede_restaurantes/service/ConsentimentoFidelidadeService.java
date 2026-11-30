
package com.rede.rede_restaurantes.service;

import com.rede.rede_restaurantes.entity.ConsentimentoFidelidade;
import com.rede.rede_restaurantes.entity.Usuario;

import com.rede.rede_restaurantes.repository.ConsentimentoFidelidadeRepository;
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
 * Service responsável pelas regras de negócio relacionadas
 * ao consentimento dos usuários para participar do programa de fidelidade.
 *
 * Controla o registro, a consulta e a atualização da decisão
 * dos usuários sobre o consentimento.
 */
@Service
public class ConsentimentoFidelidadeService {

    // Repositório responsável pelo acesso aos registros de consentimento.
    private final ConsentimentoFidelidadeRepository consentimentoRepository;

    // Repositório utilizado para consultar os usuários cadastrados.
    private final UsuarioRepository usuarioRepository;

    // Recebe os repositórios por injeção de dependência.
    public ConsentimentoFidelidadeService(
            ConsentimentoFidelidadeRepository consentimentoRepository,
            UsuarioRepository usuarioRepository) {

        this.consentimentoRepository = consentimentoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    /**
     * Verifica se o usuário autenticado possui perfil de administrador.
     *
     * @return true se possuir a autoridade ROLE_ADMIN;
     *         caso contrário, retorna false.
     */
    private boolean usuarioEhAdmin() {
        // Recupera os dados de autenticação do usuário atual.
        Authentication autenticacao =
                SecurityContextHolder.getContext().getAuthentication();

        // Verifica se a autenticação existe e possui a autoridade ADMIN.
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
        // Obtém as informações de autenticação da sessão atual.
        Authentication autenticacao =
                SecurityContextHolder.getContext().getAuthentication();

        // Impede o acesso caso não exista uma autenticação válida.
        if (autenticacao == null || !autenticacao.isAuthenticated()) {
            throw new AccessDeniedException("Usuário não autenticado");
        }

        // Localiza o usuário pelo e-mail associado à autenticação.
        return usuarioRepository.findByEmail(autenticacao.getName())
                .orElseThrow(() ->
                        new EntityNotFoundException("Usuário não encontrado"));
    }

    /**
     * Lista todos os registros de consentimento.
     * Operação permitida somente para administradores.
     *
     * @return lista com todos os consentimentos cadastrados.
     */
    @PreAuthorize("hasRole('ADMIN')")
    public List<ConsentimentoFidelidade> listarTodos() {
        return consentimentoRepository.findAll();
    }

    /**
     * Busca um registro de consentimento pelo seu identificador.
     * Administradores podem consultar qualquer registro.
     * Usuários comuns só podem consultar o próprio consentimento.
     *
     * @param id identificador do consentimento.
     * @return consentimento encontrado ou Optional vazio caso não exista.
     * @throws AccessDeniedException caso o usuário tente acessar
     *         o consentimento de outra pessoa.
     */
    public Optional<ConsentimentoFidelidade> buscarPorId(Long id) {

        // Procura o consentimento pelo identificador informado.
        Optional<ConsentimentoFidelidade> consentimento =
                consentimentoRepository.findById(id);

        // Retorna o resultado se não existir registro
        // ou se o usuário autenticado for administrador.
        if (consentimento.isEmpty() || usuarioEhAdmin()) {
            return consentimento;
        }

        // Confere se o consentimento pertence ao usuário autenticado.
        if (!consentimento.get().getUsuarioId()
                .equals(usuarioAtual().getId())) {

            throw new AccessDeniedException(
                    "Você não tem permissão para acessar este consentimento");
        }

        return consentimento;
    }

    /**
     * Busca o consentimento vinculado a um usuário específico.
     * Administradores podem consultar qualquer usuário.
     * Usuários comuns só podem consultar o próprio registro.
     *
     * @param usuarioId identificador do usuário.
     * @return consentimento encontrado ou Optional vazio caso não exista.
     * @throws AccessDeniedException caso o usuário tente consultar
     *         o consentimento de outra pessoa.
     */
    public Optional<ConsentimentoFidelidade> buscarPorUsuario(Long usuarioId) {

        // Verifica se o usuário autenticado tem permissão para realizar a consulta.
        if (!usuarioEhAdmin()
                && !usuarioAtual().getId().equals(usuarioId)) {

            throw new AccessDeniedException(
                    "Você não tem permissão para acessar este consentimento");
        }

        return consentimentoRepository.findByUsuarioId(usuarioId);
    }

    /**
     * Registra o consentimento de um usuário no programa de fidelidade.
     *
     * Administradores podem informar o usuário associado ao registro.
     * Usuários comuns têm o identificador preenchido automaticamente
     * com o próprio usuário autenticado.
     *
     * Também impede registros duplicados e exige que a decisão
     * sobre o consentimento seja informada.
     *
     * @param consentimento dados do consentimento a ser cadastrado.
     * @return registro de consentimento salvo no banco de dados.
     * @throws IllegalArgumentException caso a decisão não seja informada
     *         ou já exista um registro para o usuário.
     * @throws EntityNotFoundException caso o usuário informado pelo administrador
     *         não exista.
     */
    @Transactional
    public ConsentimentoFidelidade salvar(
            ConsentimentoFidelidade consentimento) {

        // Exige que seja informada a decisão do usuário sobre o consentimento.
        if (consentimento.getAceito() == null) {
            throw new IllegalArgumentException(
                    "É necessário informar se o consentimento foi aceito");
        }

        // Administradores podem registrar o consentimento para outro usuário.
        if (usuarioEhAdmin()) {

            // Verifica se o identificador foi informado e se o usuário existe.
            if (consentimento.getUsuarioId() == null
                    || !usuarioRepository.existsById(
                            consentimento.getUsuarioId())) {

                throw new EntityNotFoundException("Usuário não encontrado");
            }

        } else {
            // Para usuários comuns, associa o registro ao próprio usuário autenticado.
            consentimento.setUsuarioId(usuarioAtual().getId());
        }

        // Impede que um usuário tenha mais de um registro de consentimento.
        if (consentimentoRepository
                .findByUsuarioId(consentimento.getUsuarioId()).isPresent()) {

            throw new IllegalArgumentException(
                    "Este usuário já possui um registro de consentimento. "
                    + "Utilize a atualização para alterar sua decisão");
        }

        return consentimentoRepository.save(consentimento);
    }

    /**
     * Atualiza a decisão registrada em um consentimento existente.
     *
     * Administradores podem atualizar qualquer registro.
     * Usuários comuns só podem atualizar o próprio consentimento.
     *
     * @param id identificador do consentimento que será atualizado.
     * @param dados objeto contendo a nova decisão do usuário.
     * @return registro de consentimento atualizado.
     * @throws EntityNotFoundException caso o consentimento não exista.
     * @throws AccessDeniedException caso o usuário tente alterar
     *         o consentimento de outra pessoa.
     * @throws IllegalArgumentException caso a nova decisão não seja informada.
     */
    @Transactional
    public ConsentimentoFidelidade atualizar(
            Long id, ConsentimentoFidelidade dados) {

        // Localiza o registro existente ou lança uma exceção.
        ConsentimentoFidelidade existente =
                consentimentoRepository.findById(id)
                        .orElseThrow(() ->
                                new EntityNotFoundException(
                                        "Consentimento não encontrado"));

        // Verifica se o usuário autenticado pode alterar esse registro.
        if (!usuarioEhAdmin()
                && !existente.getUsuarioId()
                        .equals(usuarioAtual().getId())) {

            throw new AccessDeniedException(
                    "Você não tem permissão para alterar este consentimento");
        }

        // Exige que a nova decisão sobre o consentimento seja informada.
        if (dados.getAceito() == null) {
            throw new IllegalArgumentException(
                    "É necessário informar se o consentimento foi aceito");
        }

        // Atualiza somente a decisão, preservando os demais dados do registro.
        existente.setAceito(dados.getAceito());

        return consentimentoRepository.save(existente);
    }
}
