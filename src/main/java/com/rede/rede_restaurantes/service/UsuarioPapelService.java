
package com.rede.rede_restaurantes.service;

import com.rede.rede_restaurantes.entity.Papel;
import com.rede.rede_restaurantes.entity.Usuario;
import com.rede.rede_restaurantes.entity.UsuarioPapel;
import com.rede.rede_restaurantes.entity.UsuarioPapelId;

import com.rede.rede_restaurantes.repository.PapelRepository;
import com.rede.rede_restaurantes.repository.UsuarioRepository;
import com.rede.rede_restaurantes.repository.UsuarioPapelRepository;

import jakarta.persistence.EntityNotFoundException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Service responsável pelo gerenciamento dos papéis associados aos usuários.
 *
 * Permite consultar associações, vincular papéis a usuários e remover
 * vínculos existentes, controlando as relações entre usuários e permissões.
 */
@Service
public class UsuarioPapelService {

    // Repositório responsável pelas operações sobre as associações entre usuários e papéis.
    private final UsuarioPapelRepository usuarioPapelRepository;

    // Repositório utilizado para consultar os usuários cadastrados.
    private final UsuarioRepository usuarioRepository;

    // Repositório utilizado para consultar os papéis disponíveis no sistema.
    private final PapelRepository papelRepository;

    /**
     * Inicializa o service com os repositórios necessários.
     *
     * @param usuarioPapelRepository repositório das associações entre usuários e papéis.
     * @param usuarioRepository repositório de usuários.
     * @param papelRepository repositório de papéis.
     */
    public UsuarioPapelService(
            UsuarioPapelRepository usuarioPapelRepository,
            UsuarioRepository usuarioRepository,
            PapelRepository papelRepository) {

        this.usuarioPapelRepository = usuarioPapelRepository;
        this.usuarioRepository = usuarioRepository;
        this.papelRepository = papelRepository;
    }

    /**
     * Lista todas as associações entre usuários e papéis cadastradas.
     *
     * @return lista de associações encontradas.
     */
    public List<UsuarioPapel> listarTodos() {
        return usuarioPapelRepository.findAll();
    }

    /**
     * Busca os papéis associados a um usuário específico.
     *
     * @param usuarioId identificador do usuário.
     * @return lista de papéis vinculados ao usuário.
     * @throws EntityNotFoundException caso o usuário não exista.
     */
    public List<UsuarioPapel> buscarPorUsuario(Long usuarioId) {

        // Verifica se o usuário informado está cadastrado no sistema.
        if (!usuarioRepository.existsById(usuarioId)) {
            throw new EntityNotFoundException("Usuário não encontrado");
        }

        // Retorna todas as associações de papéis pertencentes ao usuário informado.
        return usuarioPapelRepository.findByUsuario_Id(usuarioId);
    }

    /**
     * Associa um papel a um usuário.
     *
     * Verifica a existência do usuário e do papel e impede a criação
     * de uma associação duplicada.
     *
     * @param usuarioId identificador do usuário.
     * @param papelId identificador do papel que será associado.
     * @return associação criada entre o usuário e o papel.
     * @throws EntityNotFoundException caso o usuário ou o papel não exista.
     * @throws IllegalArgumentException caso a associação já exista.
     */
    @Transactional
    public UsuarioPapel associar(Long usuarioId, Long papelId) {

        // Busca o usuário pelo ID e interrompe a operação caso não exista.
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() ->
                        new EntityNotFoundException("Usuário não encontrado"));

        // Busca o papel pelo ID e interrompe a operação caso não exista.
        Papel papel = papelRepository.findById(papelId)
                .orElseThrow(() ->
                        new EntityNotFoundException("Papel não encontrado"));

        // Verifica se o usuário já possui o papel solicitado.
        if (usuarioPapelRepository
                .existsByUsuario_IdAndPapel_Id(usuarioId, papelId)) {

            // Impede que a mesma associação seja cadastrada mais de uma vez.
            throw new IllegalArgumentException(
                    "Este usuário já possui esse papel");
        }

        // Cria a entidade que representa o vínculo entre o usuário e o papel.
        UsuarioPapel usuarioPapel = new UsuarioPapel(usuario, papel);

        // Salva a associação no banco de dados.
        return usuarioPapelRepository.save(usuarioPapel);
    }

    /**
     * Remove a associação entre um usuário e um papel.
     *
     * Utiliza a chave composta formada pelos identificadores do usuário
     * e do papel para localizar o vínculo que será removido.
     *
     * @param usuarioId identificador do usuário.
     * @param papelId identificador do papel.
     * @throws EntityNotFoundException caso a associação não exista.
     */
    @Transactional
    public void remover(Long usuarioId, Long papelId) {

        // Monta a chave composta que identifica unicamente a associação.
        UsuarioPapelId id = new UsuarioPapelId(usuarioId, papelId);

        // Busca a associação utilizando a chave composta.
        UsuarioPapel associacao = usuarioPapelRepository.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Associação entre usuário e papel não encontrada"));

        // Exclui o vínculo entre o usuário e o papel.
        usuarioPapelRepository.delete(associacao);
    }
}
