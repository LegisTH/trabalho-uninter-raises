
package com.rede.rede_restaurantes.controller;

import com.rede.rede_restaurantes.entity.Estoque;
import com.rede.rede_restaurantes.service.EstoqueService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import java.util.List;

/**
 * Controller responsável por disponibilizar os endpoints
 * de gerenciamento e consulta do estoque dos produtos.
 */
@RestController
@RequestMapping("/api/estoques")
public class EstoqueController {

    // Serviço responsável pelas operações relacionadas ao estoque.
    private final EstoqueService estoqueService;

    // Recebe o serviço por injeção de dependência.
    public EstoqueController(EstoqueService estoqueService) {
        this.estoqueService = estoqueService;
    }

    // Lista todos os registros de estoque cadastrados.
    @GetMapping
    public List<Estoque> listarTodos() {
        return estoqueService.listarTodos();
    }

    // Busca um registro de estoque pelo seu identificador.
    // Retorna HTTP 404 caso o registro não seja encontrado.
    @GetMapping("/{id}")
    public ResponseEntity<Estoque> buscarPorId(@PathVariable Long id) {
        return estoqueService.buscarPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Consulta o estoque associado a um produto em uma unidade específica.
    // Retorna HTTP 404 caso não exista um registro correspondente.
    @GetMapping("/produto-unidade/{produtoUnidadeId}")
    public ResponseEntity<Estoque> buscarPorProdutoUnidade(
            @PathVariable Long produtoUnidadeId) {
        return estoqueService.buscarPorProdutoUnidade(produtoUnidadeId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Cadastra um novo registro de estoque.
    // Apenas usuários com perfil ADMIN podem realizar esta operação.
    // @Valid verifica os dados recebidos antes de salvar.
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Estoque criar(@Valid @RequestBody Estoque estoque) {
        return estoqueService.salvar(estoque);
    }

    // Atualiza os dados de um registro de estoque existente.
    // Primeiro verifica se o registro existe e preserva seu identificador.
    // Apenas usuários com perfil ADMIN podem executar esta operação.
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Estoque> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody Estoque estoque) {

        return estoqueService.buscarPorId(id)
                .map(estoqueExistente -> {
                    estoque.setId(id);
                    return ResponseEntity.ok(estoqueService.salvar(estoque));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // Exclui um registro de estoque pelo seu identificador.
    // Verifica a existência antes de realizar a exclusão.
    // Apenas usuários com perfil ADMIN possuem permissão.
    // Retorna HTTP 204 após a exclusão ou HTTP 404 se não encontrar.
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        return estoqueService.buscarPorId(id)
                .map(estoqueExistente -> {
                    estoqueService.excluir(id);
                    return ResponseEntity.noContent().<Void>build();
                })
                .orElse(ResponseEntity.notFound().build());
    }
}
