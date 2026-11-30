
package com.rede.rede_restaurantes.controller;

import com.rede.rede_restaurantes.entity.MovimentacaoEstoque;
import com.rede.rede_restaurantes.service.MovimentacaoEstoqueService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import java.util.List;

/**
 * Controller responsável por disponibilizar os endpoints
 * de gerenciamento e consulta das movimentações de estoque.
 */
@RestController
@RequestMapping("/api/movimentacoes-estoque")
public class MovimentacaoEstoqueController {

    // Serviço responsável pelas operações de movimentação do estoque.
    private final MovimentacaoEstoqueService movimentacaoEstoqueService;

    // Recebe o serviço por injeção de dependência.
    public MovimentacaoEstoqueController(
            MovimentacaoEstoqueService movimentacaoEstoqueService) {
        this.movimentacaoEstoqueService = movimentacaoEstoqueService;
    }

    // Lista todas as movimentações de estoque registradas.
    @GetMapping
    public List<MovimentacaoEstoque> listarTodos() {
        return movimentacaoEstoqueService.listarTodos();
    }

    // Busca uma movimentação pelo seu identificador.
    // Retorna HTTP 404 caso o registro não seja encontrado.
    @GetMapping("/{id}")
    public ResponseEntity<MovimentacaoEstoque> buscarPorId(@PathVariable Long id) {
        return movimentacaoEstoqueService.buscarPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Lista as movimentações associadas a um registro de estoque específico.
    @GetMapping("/estoque/{estoqueId}")
    public List<MovimentacaoEstoque> listarPorEstoque(@PathVariable Long estoqueId) {
        return movimentacaoEstoqueService.listarPorEstoque(estoqueId);
    }

    // Consulta as movimentações realizadas por um usuário específico.
    @GetMapping("/usuario/{usuarioId}")
    public List<MovimentacaoEstoque> listarPorUsuario(@PathVariable Long usuarioId) {
        return movimentacaoEstoqueService.listarPorUsuario(usuarioId);
    }

    // Registra uma nova movimentação de estoque.
    // @Valid verifica os dados recebidos antes de salvar.
    // Apenas usuários com perfil ADMIN podem realizar esta operação.
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public MovimentacaoEstoque criar(@Valid @RequestBody MovimentacaoEstoque movimentacao) {
        return movimentacaoEstoqueService.salvar(movimentacao);
    }

    // Atualiza os dados de uma movimentação existente.
    // Verifica se o registro existe e preserva seu identificador.
    // Apenas usuários com perfil ADMIN podem executar esta operação.
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<MovimentacaoEstoque> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody MovimentacaoEstoque movimentacao) {

        return movimentacaoEstoqueService.buscarPorId(id)
                .map(movimentacaoExistente -> {
                    movimentacao.setId(id);
                    return ResponseEntity.ok(movimentacaoEstoqueService.salvar(movimentacao));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // Exclui uma movimentação pelo seu identificador.
    // Verifica a existência do registro antes da exclusão.
    // Apenas usuários com perfil ADMIN possuem permissão.
    // Retorna HTTP 204 após excluir ou HTTP 404 se não encontrar.
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        return movimentacaoEstoqueService.buscarPorId(id)
                .map(movimentacaoExistente -> {
                    movimentacaoEstoqueService.excluir(id);
                    return ResponseEntity.noContent().<Void>build();
                })
                .orElse(ResponseEntity.notFound().build());
    }
}
