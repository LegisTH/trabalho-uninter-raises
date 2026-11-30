
package com.rede.rede_restaurantes.controller;

import com.rede.rede_restaurantes.entity.Produto;
import com.rede.rede_restaurantes.service.ProdutoService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;

import jakarta.validation.Valid;
import java.util.List;

/**
 * Controller responsável por disponibilizar os endpoints
 * de gerenciamento dos produtos cadastrados no sistema.
 *
 * Permite consultar, pesquisar, cadastrar, atualizar e excluir produtos.
 */
@RestController
@RequestMapping("/api/produtos")
public class ProdutoController {

    // Serviço responsável pelas operações e regras de negócio dos produtos.
    private final ProdutoService produtoService;

    // Recebe o serviço por injeção de dependência.
    public ProdutoController(ProdutoService produtoService) {
        this.produtoService = produtoService;
    }

    /**
     * Retorna todos os produtos cadastrados.
     *
     * @return lista de produtos.
     */
    @GetMapping
    public List<Produto> listarTodos() {
        return produtoService.listarTodos();
    }

    /**
     * Busca um produto pelo seu identificador.
     *
     * @param id identificador do produto.
     * @return produto encontrado em uma resposta HTTP 200.
     */
    @GetMapping("/{id}")
    public ResponseEntity<Produto> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(produtoService.buscarPorId(id));
    }

    /**
     * Pesquisa produtos pelo nome informado na requisição.
     *
     * @param nome nome ou parte do nome utilizado na pesquisa.
     * @return lista de produtos que correspondem ao nome informado.
     */
    @GetMapping("/buscar")
    public List<Produto> buscarPorNome(@RequestParam String nome) {
        return produtoService.buscarPorNome(nome);
    }

    /**
     * Cadastra um novo produto.
     * A operação exige que o usuário tenha perfil ADMIN.
     *
     * @param produto dados do produto enviados no corpo da requisição.
     * @return produto salvo no sistema.
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Produto criar(@Valid @RequestBody Produto produto) {
        return produtoService.salvar(produto);
    }

    /**
     * Atualiza os dados de um produto já cadastrado.
     * Primeiro verifica se o produto existe e depois preserva
     * seu identificador antes de salvar as alterações.
     * A operação exige perfil ADMIN.
     *
     * @param id identificador do produto que será atualizado.
     * @param produto novos dados do produto.
     * @return produto atualizado em uma resposta HTTP 200.
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Produto> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody Produto produto) {

        // Busca o produto existente para verificar sua existência
        // e manter o identificador original durante a atualização.
        Produto produtoExistente = produtoService.buscarPorId(id);
        produto.setId(produtoExistente.getId());

        return ResponseEntity.ok(produtoService.salvar(produto));
    }

    /**
     * Exclui um produto pelo seu identificador.
     * A operação exige que o usuário tenha perfil ADMIN.
     *
     * @param id identificador do produto que será excluído.
     * @return resposta HTTP 204 indicando que a exclusão foi realizada.
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        produtoService.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
