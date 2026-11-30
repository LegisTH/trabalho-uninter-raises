
package com.rede.rede_restaurantes.controller;

import com.rede.rede_restaurantes.entity.ProdutoUnidade;
import com.rede.rede_restaurantes.service.ProdutoUnidadeService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import java.util.List;
import jakarta.validation.Valid;

/**
 * Controller responsável por gerenciar a relação entre produtos e unidades
 * da rede de restaurantes.
 *
 * Permite consultar quais produtos estão disponíveis em cada unidade,
 * além de cadastrar, atualizar e excluir essas associações.
 */
@RestController
@RequestMapping("/api/produtos-unidades")
public class ProdutoUnidadeController {

    // Serviço responsável pelas operações e regras de negócio
    // relacionadas aos produtos vinculados às unidades.
    private final ProdutoUnidadeService produtoUnidadeService;

    // Recebe o serviço por injeção de dependência.
    public ProdutoUnidadeController(ProdutoUnidadeService produtoUnidadeService) {
        this.produtoUnidadeService = produtoUnidadeService;
    }

    /**
     * Lista todas as associações entre produtos e unidades cadastradas.
     *
     * @return lista de produtos vinculados às unidades.
     */
    @GetMapping
    public List<ProdutoUnidade> listarTodas() {
        return produtoUnidadeService.listarTodas();
    }

    /**
     * Busca uma associação pelo seu identificador.
     *
     * @param id identificador da associação.
     * @return associação encontrada ou HTTP 404 caso não exista.
     */
    @GetMapping("/{id}")
    public ResponseEntity<ProdutoUnidade> buscarPorId(@PathVariable Long id) {
        return produtoUnidadeService.buscarPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Lista todos os produtos vinculados a uma unidade específica.
     *
     * @param unidadeId identificador da unidade.
     * @return lista de produtos associados à unidade informada.
     */
    @GetMapping("/unidade/{unidadeId}")
    public List<ProdutoUnidade> listarPorUnidade(@PathVariable Long unidadeId) {
        return produtoUnidadeService.listarPorUnidade(unidadeId);
    }

    /**
     * Busca a associação de um produto com uma unidade específica.
     *
     * @param produtoId identificador do produto.
     * @param unidadeId identificador da unidade.
     * @return associação encontrada ou HTTP 404 caso não exista.
     */
    @GetMapping("/produto/{produtoId}/unidade/{unidadeId}")
    public ResponseEntity<ProdutoUnidade> buscarPorProdutoEUnidade(
            @PathVariable Long produtoId,
            @PathVariable Long unidadeId) {

        return produtoUnidadeService.buscarPorProdutoEUnidade(produtoId, unidadeId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Cadastra a associação de um produto com uma unidade.
     * A operação exige que o usuário tenha perfil ADMIN.
     *
     * @param produtoUnidade dados da associação enviados na requisição.
     * @return associação salva no sistema.
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ProdutoUnidade criar(@Valid @RequestBody ProdutoUnidade produtoUnidade) {
        return produtoUnidadeService.salvar(produtoUnidade);
    }

    /**
     * Atualiza os dados de uma associação entre produto e unidade.
     * Verifica primeiro se o registro existe e, em seguida,
     * mantém seu identificador original.
     * A operação exige perfil ADMIN.
     *
     * @param id identificador da associação que será atualizada.
     * @param produtoUnidade novos dados da associação.
     * @return associação atualizada ou HTTP 404 caso não exista.
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ProdutoUnidade> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody ProdutoUnidade produtoUnidade) {

        return produtoUnidadeService.buscarPorId(id)
                .map(produtoExistente -> {
                    // Preserva o ID do registro que está sendo atualizado.
                    produtoUnidade.setId(id);
                    return ResponseEntity.ok(produtoUnidadeService.salvar(produtoUnidade));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Exclui uma associação entre produto e unidade.
     * Antes da exclusão, verifica se o registro existe.
     * A operação exige perfil ADMIN.
     *
     * @param id identificador da associação que será excluída.
     * @return HTTP 204 se a exclusão ocorrer ou HTTP 404 se não existir.
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        return produtoUnidadeService.buscarPorId(id)
                .map(produtoExistente -> {
                    produtoUnidadeService.excluir(id);
                    return ResponseEntity.noContent().<Void>build();
                })
                .orElse(ResponseEntity.notFound().build());
    }
}
