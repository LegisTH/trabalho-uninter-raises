
package com.rede.rede_restaurantes.controller;

import com.rede.rede_restaurantes.entity.UsuarioPapel;
import com.rede.rede_restaurantes.service.UsuarioPapelService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller responsável por gerenciar as associações entre usuários e papéis.
 *
 * Permite consultar os papéis vinculados aos usuários,
 * associar novos papéis e remover associações existentes.
 *
 * Todas as operações exigem que o usuário autenticado
 * possua perfil ADMIN.
 */
@RestController
@RequestMapping("/api/usuarios-papeis")
@PreAuthorize("hasRole('ADMIN')")
public class UsuarioPapelController {

    // Serviço responsável pelas operações e regras de negócio
    // relacionadas às associações entre usuários e papéis.
    private final UsuarioPapelService usuarioPapelService;

    // Recebe o serviço por injeção de dependência.
    public UsuarioPapelController(UsuarioPapelService usuarioPapelService) {
        this.usuarioPapelService = usuarioPapelService;
    }

    /**
     * Lista todas as associações entre usuários e papéis cadastradas.
     *
     * @return lista de associações encontradas.
     */
    @GetMapping
    public List<UsuarioPapel> listarTodos() {
        return usuarioPapelService.listarTodos();
    }

    /**
     * Busca todos os papéis associados a um usuário específico.
     *
     * @param usuarioId identificador do usuário.
     * @return lista de papéis vinculados ao usuário informado.
     */
    @GetMapping("/usuario/{usuarioId}")
    public List<UsuarioPapel> buscarPorUsuario(
            @PathVariable Long usuarioId) {

        return usuarioPapelService.buscarPorUsuario(usuarioId);
    }

    /**
     * Associa um papel a um usuário.
     * Os identificadores do usuário e do papel são recebidos pela URL.
     *
     * @param usuarioId identificador do usuário que receberá o papel.
     * @param papelId identificador do papel que será associado.
     * @return associação criada entre o usuário e o papel.
     */
    @PostMapping("/usuario/{usuarioId}/papel/{papelId}")
    public UsuarioPapel associar(
            @PathVariable Long usuarioId,
            @PathVariable Long papelId) {

        return usuarioPapelService.associar(usuarioId, papelId);
    }

    /**
     * Remove a associação entre um usuário e um papel.
     *
     * @param usuarioId identificador do usuário.
     * @param papelId identificador do papel que será removido.
     * @return resposta HTTP 204 indicando que a remoção foi realizada.
     */
    @DeleteMapping("/usuario/{usuarioId}/papel/{papelId}")
    public ResponseEntity<Void> remover(
            @PathVariable Long usuarioId,
            @PathVariable Long papelId) {

        usuarioPapelService.remover(usuarioId, papelId);

        return ResponseEntity.noContent().build();
    }
}
