
package com.rede.rede_restaurantes.controller;

import com.rede.rede_restaurantes.entity.Usuario;
import com.rede.rede_restaurantes.service.UsuarioService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;

import jakarta.validation.Valid;
import java.util.List;

/**
 * Controller responsável pelo gerenciamento dos usuários cadastrados
 * no sistema da rede de restaurantes.
 *
 * Todas as operações deste controller exigem que o usuário autenticado
 * possua perfil ADMIN.
 */
@RestController
@RequestMapping("/api/usuarios")
@PreAuthorize("hasRole('ADMIN')")
public class UsuarioController {

    // Serviço responsável pelas operações e regras de negócio dos usuários.
    private final UsuarioService usuarioService;

    // Recebe o serviço por injeção de dependência.
    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    /**
     * Lista todos os usuários cadastrados no sistema.
     *
     * @return lista de usuários.
     */
    @GetMapping
    public List<Usuario> listarTodos() {
        return usuarioService.listarTodos();
    }

    /**
     * Busca um usuário pelo seu identificador.
     *
     * @param id identificador do usuário.
     * @return usuário encontrado ou HTTP 404 caso não exista.
     */
    @GetMapping("/{id}")
    public ResponseEntity<Usuario> buscarPorId(@PathVariable Long id) {
        return usuarioService.buscarPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Cadastra um novo usuário no sistema.
     * Os dados recebidos são validados antes de serem salvos.
     *
     * @param usuario dados do usuário enviados na requisição.
     * @return usuário cadastrado.
     */
    @PostMapping
    public Usuario criar(@Valid @RequestBody Usuario usuario) {
        return usuarioService.salvar(usuario);
    }

    /**
     * Atualiza os dados de um usuário já cadastrado.
     * Verifica primeiro se o usuário existe e preserva seu identificador
     * antes de salvar as alterações.
     *
     * @param id identificador do usuário que será atualizado.
     * @param usuario novos dados do usuário.
     * @return usuário atualizado ou HTTP 404 caso não exista.
     */
    @PutMapping("/{id}")
    public ResponseEntity<Usuario> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody Usuario usuario) {

        return usuarioService.buscarPorId(id)
                .map(usuarioExistente -> {
                    // Mantém o identificador original do usuário durante a atualização.
                    usuario.setId(usuarioExistente.getId());
                    return ResponseEntity.ok(usuarioService.salvar(usuario));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Exclui um usuário pelo seu identificador.
     *
     * @param id identificador do usuário que será excluído.
     * @return resposta HTTP 204 indicando que a exclusão foi realizada.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {

        usuarioService.excluir(id);

        return ResponseEntity.noContent().build();
    }
}
