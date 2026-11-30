
package com.rede.rede_restaurantes.controller;

import com.rede.rede_restaurantes.entity.Papel;
import com.rede.rede_restaurantes.service.PapelService;

import jakarta.validation.Valid;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller responsável por disponibilizar os endpoints
 * de gerenciamento dos papéis de acesso dos usuários.
 *
 * Todas as operações desta classe são restritas
 * a usuários que possuem o perfil ADMIN.
 */
@RestController
@RequestMapping("/api/papeis")
@PreAuthorize("hasRole('ADMIN')")
public class PapelController {

    // Serviço responsável pelas operações relacionadas aos papéis.
    private final PapelService papelService;

    // Recebe o serviço por injeção de dependência.
    public PapelController(PapelService papelService) {
        this.papelService = papelService;
    }

    // Lista todos os papéis de acesso cadastrados.
    @GetMapping
    public List<Papel> listarTodos() {
        return papelService.listarTodos();
    }

    // Busca um papel pelo seu identificador.
    // Retorna HTTP 404 caso o registro não seja encontrado.
    @GetMapping("/{id}")
    public ResponseEntity<Papel> buscarPorId(@PathVariable Long id) {
        return papelService.buscarPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Cadastra um novo papel de acesso.
    // @Valid verifica os dados recebidos antes de salvar.
    @PostMapping
    public Papel criar(@Valid @RequestBody Papel papel) {
        return papelService.salvar(papel);
    }

    // Atualiza os dados de um papel existente.
    // Verifica se o registro existe e preserva seu identificador.
    @PutMapping("/{id}")
    public ResponseEntity<Papel> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody Papel papel) {

        return papelService.buscarPorId(id)
                .map(papelExistente -> {
                    papel.setId(id);
                    return ResponseEntity.ok(papelService.salvar(papel));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // Exclui um papel de acesso pelo seu identificador.
    // Retorna HTTP 204 (No Content) após a exclusão.
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        papelService.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
