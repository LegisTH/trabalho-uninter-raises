
package com.rede.rede_restaurantes.service;

import com.rede.rede_restaurantes.entity.Papel;
import com.rede.rede_restaurantes.repository.PapelRepository;
import com.rede.rede_restaurantes.repository.UsuarioPapelRepository;

import jakarta.persistence.EntityNotFoundException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Service responsável pelo gerenciamento dos papéis de acesso do sistema.
 *
 * Permite consultar, cadastrar, atualizar e excluir papéis,
 * como ADMIN e USER, utilizados na definição das permissões
 * dos usuários da aplicação.
 *
 * Também verifica se um papel está associado a algum usuário
 * antes de permitir sua exclusão.
 */
@Service
public class PapelService {

    // Repositório responsável pelas operações com os papéis.
    private final PapelRepository papelRepository;

    // Repositório utilizado para verificar os vínculos entre usuários e papéis.
    private final UsuarioPapelRepository usuarioPapelRepository;

    /**
     * Inicializa o service com os repositórios necessários.
     *
     * @param papelRepository repositório de papéis.
     * @param usuarioPapelRepository repositório de associações entre usuários e papéis.
     */
    public PapelService(
            PapelRepository papelRepository,
            UsuarioPapelRepository usuarioPapelRepository) {

        this.papelRepository = papelRepository;
        this.usuarioPapelRepository = usuarioPapelRepository;
    }

    /**
     * Lista todos os papéis cadastrados no sistema.
     *
     * @return lista de papéis encontrados.
     */
    public List<Papel> listarTodos() {
        return papelRepository.findAll();
    }

    /**
     * Busca um papel pelo seu identificador.
     *
     * @param id identificador do papel.
     * @return papel encontrado ou Optional vazio.
     */
    public Optional<Papel> buscarPorId(Long id) {
        return papelRepository.findById(id);
    }

    /**
     * Busca um papel pelo nome.
     *
     * @param nome nome do papel que será pesquisado.
     * @return papel encontrado ou Optional vazio.
     */
    public Optional<Papel> buscarPorNome(String nome) {
        return papelRepository.findByNome(nome);
    }

    /**
     * Cadastra um novo papel ou atualiza um papel existente.
     *
     * Antes de salvar, verifica se o papel informado já existe
     * e se o nome escolhido não está sendo utilizado por outro registro.
     *
     * A operação é transacional para manter a consistência dos dados.
     *
     * @param papel dados do papel que será salvo.
     * @return papel cadastrado ou atualizado.
     * @throws EntityNotFoundException caso seja informada a identificação
     *                                  de um papel que não existe.
     * @throws IllegalArgumentException caso o nome já esteja cadastrado
     *                                  em outro papel.
     */
    @Transactional
    public Papel salvar(Papel papel) {

        // Inicializa a variável que armazenará o papel existente, se houver.
        Papel papelExistente = null;

        // Quando existe um ID, significa que a operação pretende atualizar
        // um papel já cadastrado.
        if (papel.getId() != null) {

            // Busca o papel pelo ID e interrompe a operação caso não exista.
            papelExistente = papelRepository.findById(papel.getId())
                    .orElseThrow(() ->
                            new EntityNotFoundException("Papel não encontrado"));
        }

        // Verifica se já existe algum papel cadastrado com o nome informado.
        Optional<Papel> papelComNome =
                papelRepository.findByNome(papel.getNome());

        // Impede nomes duplicados, permitindo que um papel mantenha
        // seu próprio nome durante uma atualização.
        if (papelComNome.isPresent() &&
                (papelExistente == null ||
                !papelComNome.get().getId().equals(papelExistente.getId()))) {

            throw new IllegalArgumentException(
                    "Este nome de papel já está cadastrado");
        }

        // Salva o papel no banco de dados, realizando cadastro ou atualização.
        return papelRepository.save(papel);
    }

    /**
     * Exclui um papel pelo identificador.
     *
     * A exclusão somente é permitida quando o papel não está
     * associado a nenhum usuário, evitando a remoção de registros
     * que estejam sendo utilizados pelo sistema.
     *
     * @param id identificador do papel que será excluído.
     * @throws EntityNotFoundException caso o papel não exista.
     * @throws IllegalArgumentException caso existam usuários associados ao papel.
     */
    @Transactional
    public void excluir(Long id) {

        // Busca o papel que será excluído.
        Papel papel = papelRepository.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException("Papel não encontrado"));

        // Verifica se existem associações entre o papel e algum usuário.
        if (usuarioPapelRepository.existsByPapel_Id(id)) {
            throw new IllegalArgumentException(
                    "Não é possível excluir um papel associado a usuários");
        }

        // Remove o papel após confirmar que ele não está sendo utilizado.
        papelRepository.delete(papel);
    }
}
