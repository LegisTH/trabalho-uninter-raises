
package com.rede.rede_restaurantes.service;

import com.rede.rede_restaurantes.entity.Usuario;
import com.rede.rede_restaurantes.repository.UsuarioRepository;
import com.rede.rede_restaurantes.repository.UnidadeRepository;

import jakarta.persistence.EntityNotFoundException;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Service responsável pelo gerenciamento dos usuários do sistema.
 *
 * Centraliza as operações de consulta, cadastro, atualização e exclusão
 * de usuários, incluindo validações de e-mail, unidade vinculada
 * e proteção das senhas por meio de criptografia.
 */
@Service
public class UsuarioService {

    // Repositório responsável pelas operações de persistência dos usuários.
    private final UsuarioRepository usuarioRepository;

    // Repositório utilizado para verificar a existência das unidades.
    private final UnidadeRepository unidadeRepository;

    // Componente responsável por codificar as senhas antes de armazená-las.
    private final PasswordEncoder passwordEncoder;

    /**
     * Inicializa o service com os repositórios e o codificador de senhas.
     *
     * @param usuarioRepository repositório de usuários.
     * @param unidadeRepository repositório de unidades.
     * @param passwordEncoder componente utilizado para codificar senhas.
     */
    public UsuarioService(
            UsuarioRepository usuarioRepository,
            UnidadeRepository unidadeRepository,
            PasswordEncoder passwordEncoder) {

        this.usuarioRepository = usuarioRepository;
        this.unidadeRepository = unidadeRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Lista todos os usuários cadastrados no sistema.
     *
     * @return lista de usuários encontrados.
     */
    public List<Usuario> listarTodos() {
        return usuarioRepository.findAll();
    }

    /**
     * Busca um usuário pelo seu identificador.
     *
     * @param id identificador do usuário.
     * @return Optional contendo o usuário, caso seja encontrado.
     */
    public Optional<Usuario> buscarPorId(Long id) {
        return usuarioRepository.findById(id);
    }

    /**
     * Busca um usuário pelo endereço de e-mail.
     *
     * @param email endereço de e-mail utilizado na pesquisa.
     * @return Optional contendo o usuário, caso seja encontrado.
     */
    public Optional<Usuario> buscarPorEmail(String email) {
        return usuarioRepository.findByEmail(email);
    }

    /**
     * Cadastra um novo usuário ou atualiza os dados de um usuário existente.
     *
     * Verifica a existência da unidade vinculada, impede a duplicidade
     * de e-mail e codifica a senha antes de armazená-la.
     * Na atualização, preserva a senha quando nenhum novo valor é informado
     * e mantém a data original de criação.
     *
     * @param usuario objeto contendo os dados do usuário.
     * @return usuário salvo no banco de dados.
     * @throws EntityNotFoundException caso a unidade ou o usuário não exista.
     * @throws IllegalArgumentException caso o e-mail já esteja cadastrado
     * ou a senha obrigatória não seja informada no cadastro.
     */
    @Transactional
    public Usuario salvar(Usuario usuario) {

        // Verifica se a unidade informada existe antes de vinculá-la ao usuário.
        if (usuario.getUnidadeId() != null &&
                !unidadeRepository.existsById(usuario.getUnidadeId())) {
            throw new EntityNotFoundException("Unidade não encontrada");
        }

        // Armazena o usuário existente durante uma operação de atualização.
        Usuario usuarioExistente = null;

        // Quando há um ID, verifica se o usuário que será atualizado está cadastrado.
        if (usuario.getId() != null) {
            usuarioExistente = usuarioRepository.findById(usuario.getId())
                    .orElseThrow(() ->
                            new EntityNotFoundException("Usuário não encontrado"));
        }

        // Consulta se já existe outro usuário utilizando o e-mail informado.
        Optional<Usuario> usuarioComEmail =
                usuarioRepository.findByEmail(usuario.getEmail());

        // Impede a utilização de um e-mail já cadastrado por outro usuário.
        if (usuarioComEmail.isPresent() &&
                (usuarioExistente == null ||
                !usuarioComEmail.get().getId().equals(usuarioExistente.getId()))) {
            throw new IllegalArgumentException(
                    "Este e-mail já está cadastrado");
        }

        // Executa as regras específicas para atualização de usuário.
        if (usuarioExistente != null) {

            // Se nenhuma nova senha foi informada, mantém a senha já cadastrada.
            if (usuario.getSenhaHash() == null ||
                    usuario.getSenhaHash().isBlank()) {
                usuario.setSenhaHash(usuarioExistente.getSenhaHash());
            } else {
                // Codifica a nova senha antes de armazená-la.
                usuario.setSenhaHash(
                        passwordEncoder.encode(usuario.getSenhaHash()));
            }

            // Preserva a data original de criação do usuário.
            usuario.setDataCriacao(usuarioExistente.getDataCriacao());

        } else {

            // No cadastro, exige que uma senha seja informada.
            if (usuario.getSenhaHash() == null ||
                    usuario.getSenhaHash().isBlank()) {
                throw new IllegalArgumentException(
                        "A senha do usuário é obrigatória");
            }

            // Codifica a senha para que ela não seja armazenada em texto puro.
            usuario.setSenhaHash(
                    passwordEncoder.encode(usuario.getSenhaHash()));
        }

        // Salva o usuário após a conclusão das validações.
        return usuarioRepository.save(usuario);
    }

    /**
     * Exclui um usuário pelo seu identificador.
     *
     * Primeiro verifica se o usuário existe e, em seguida,
     * solicita sua remoção do banco de dados.
     *
     * @param id identificador do usuário que será excluído.
     * @throws EntityNotFoundException caso o usuário não exista.
     */
    @Transactional
    public void excluir(Long id) {

        // Busca o usuário e interrompe a operação caso ele não exista.
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException("Usuário não encontrado"));

        // Remove o usuário do banco de dados.
        usuarioRepository.delete(usuario);
    }
}
