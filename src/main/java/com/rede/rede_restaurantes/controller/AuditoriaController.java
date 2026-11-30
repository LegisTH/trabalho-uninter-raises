
package com.rede.rede_restaurantes.controller;

import com.rede.rede_restaurantes.entity.Auditoria;
import com.rede.rede_restaurantes.service.AuditoriaService;

import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;

/**
 * Controller responsável por disponibilizar os endpoints
 * de consulta e cadastro dos registros de auditoria.
 *
 * Todas as operações desta classe são restritas
 * a usuários que possuem o perfil ADMIN.
 */
@RestController
@RequestMapping("/api/auditorias")
@PreAuthorize("hasRole('ADMIN')")
public class AuditoriaController {

    // Serviço responsável por executar as operações de auditoria.
    private final AuditoriaService auditoriaService;

    // Recebe o serviço pelo construtor, utilizando injeção de dependência.
    public AuditoriaController(AuditoriaService auditoriaService) {
        this.auditoriaService = auditoriaService;
    }

    // Lista todos os registros de auditoria cadastrados.
    @GetMapping
    public List<Auditoria> listarTodas() {
        return auditoriaService.listarTodas();
    }

    // Consulta os registros de auditoria associados a um usuário específico.
    @GetMapping("/usuario/{usuarioId}")
    public List<Auditoria> listarPorUsuario(
            @PathVariable Long usuarioId) {

        return auditoriaService.listarPorUsuario(usuarioId);
    }

    // Consulta os registros de auditoria de uma entidade específica.
    @GetMapping("/entidade/{entidadeAfetada}")
    public List<Auditoria> listarPorEntidade(
            @PathVariable String entidadeAfetada) {

        return auditoriaService.listarPorEntidade(entidadeAfetada);
    }

    // Cria um novo registro de auditoria.
    // @Valid aplica as validações definidas na entidade recebida.
    @PostMapping
    public Auditoria criar(@Valid @RequestBody Auditoria auditoria) {
        return auditoriaService.salvar(auditoria);
    }
}
