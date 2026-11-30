
package com.rede.rede_restaurantes.controller;

import com.rede.rede_restaurantes.entity.ConsentimentoFidelidade;
import com.rede.rede_restaurantes.service.ConsentimentoFidelidadeService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller responsável por disponibilizar os endpoints
 * de gerenciamento dos consentimentos do programa de fidelidade.
 */
@RestController
@RequestMapping("/api/consentimentos-fidelidade")
public class ConsentimentoFidelidadeController {

    // Serviço responsável pelas operações relacionadas aos consentimentos.
    private final ConsentimentoFidelidadeService consentimentoFidelidadeService;

    // Recebe o serviço por injeção de dependência.
    public ConsentimentoFidelidadeController(
            ConsentimentoFidelidadeService consentimentoFidelidadeService) {

        this.consentimentoFidelidadeService = consentimentoFidelidadeService;
    }

    // Lista todos os consentimentos cadastrados.
    // Apenas usuários com perfil ADMIN podem consultar esta listagem.
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<ConsentimentoFidelidade> listarTodos() {
        return consentimentoFidelidadeService.listarTodos();
    }

    // Busca um consentimento pelo seu identificador.
    // Retorna HTTP 404 caso o registro não seja encontrado.
    @GetMapping("/{id}")
    public ResponseEntity<ConsentimentoFidelidade> buscarPorId(
            @PathVariable Long id) {

        return consentimentoFidelidadeService.buscarPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Consulta o consentimento associado a um usuário específico.
    // Retorna HTTP 404 caso não exista um registro para esse usuário.
    @GetMapping("/usuario/{usuarioId}")
    public ResponseEntity<ConsentimentoFidelidade> buscarPorUsuario(
            @PathVariable Long usuarioId) {

        return consentimentoFidelidadeService.buscarPorUsuario(usuarioId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Registra um novo consentimento no programa de fidelidade.
    @PostMapping
    public ConsentimentoFidelidade criar(
            @RequestBody ConsentimentoFidelidade consentimento) {

        return consentimentoFidelidadeService.salvar(consentimento);
    }

    // Atualiza os dados de um consentimento existente.
    // O identificador do registro é informado pela URL.
    @PutMapping("/{id}")
    public ResponseEntity<ConsentimentoFidelidade> atualizar(
            @PathVariable Long id,
            @RequestBody ConsentimentoFidelidade consentimento) {

        return ResponseEntity.ok(
                consentimentoFidelidadeService.atualizar(id, consentimento));
    }
}
