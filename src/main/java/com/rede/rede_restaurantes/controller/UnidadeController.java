
package com.rede.rede_restaurantes.controller;

import com.rede.rede_restaurantes.entity.Unidade;
import com.rede.rede_restaurantes.service.UnidadeService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.List;

/**
 * Controller responsável pelo gerenciamento das unidades
 * que fazem parte da rede de restaurantes.
 *
 * Permite consultar, cadastrar, atualizar e excluir unidades.
 */
@RestController
@RequestMapping("/api/unidades")
public class UnidadeController {

    // Serviço responsável pelas operações e regras de negócio das unidades.
    private final UnidadeService unidadeService;

    // Recebe o serviço por injeção de dependência.
    public UnidadeController(UnidadeService unidadeService) {
        this.unidadeService = unidadeService;
    }

    /**
     * Lista todas as unidades cadastradas no sistema.
     *
     * @return lista de unidades da rede de restaurantes.
     */
    @GetMapping
    public List<Unidade> listarTodas() {
        return unidadeService.listarTodas();
    }

    /**
     * Busca uma unidade pelo seu identificador.
     *
     * @param id identificador da unidade.
     * @return unidade encontrada em uma resposta HTTP 200.
     */
    @GetMapping("/{id}")
    public ResponseEntity<Unidade> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(unidadeService.buscarPorId(id));
    }

    /**
     * Cadastra uma nova unidade na rede de restaurantes.
     * Os dados enviados são validados antes de serem salvos.
     * A operação exige que o usuário tenha perfil ADMIN.
     *
     * @param unidade dados da unidade enviados na requisição.
     * @return unidade cadastrada no sistema.
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Unidade criar(@Valid @RequestBody Unidade unidade) {
        return unidadeService.salvar(unidade);
    }

    /**
     * Atualiza os dados de uma unidade já cadastrada.
     * Primeiro busca a unidade existente e depois preserva
     * seu identificador antes de salvar as alterações.
     * A operação exige perfil ADMIN.
     *
     * @param id identificador da unidade que será atualizada.
     * @param unidade novos dados da unidade.
     * @return unidade atualizada em uma resposta HTTP 200.
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Unidade> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody Unidade unidade) {

        // Busca a unidade existente para verificar sua existência
        // e recuperar seu identificador original.
        Unidade unidadeExistente = unidadeService.buscarPorId(id);

        // Mantém o ID da unidade que está sendo atualizada.
        unidade.setId(unidadeExistente.getId());

        return ResponseEntity.ok(unidadeService.salvar(unidade));
    }

    /**
     * Exclui uma unidade pelo seu identificador.
     * A operação exige que o usuário tenha perfil ADMIN.
     *
     * @param id identificador da unidade que será excluída.
     * @return resposta HTTP 204 indicando que a exclusão foi realizada.
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {

        unidadeService.excluir(id);

        return ResponseEntity.noContent().build();
    }
}
