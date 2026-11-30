
package com.rede.rede_restaurantes.controller;

import com.rede.rede_restaurantes.entity.PromocaoProduto;
import com.rede.rede_restaurantes.service.PromocaoProdutoService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import java.util.List;

/**
 * Controller responsável por gerenciar as associações entre promoções e produtos.
 *
 * Permite consultar quais produtos participam de cada promoção,
 * além de cadastrar, atualizar e excluir essas associações.
 */
@RestController
@RequestMapping("/api/promocoes-produtos")
public class PromocaoProdutoController {

    // Serviço responsável pelas operações e regras de negócio
    // relacionadas às associações entre promoções e produtos.
    private final PromocaoProdutoService promocaoProdutoService;

    // Recebe o serviço por injeção de dependência.
    public PromocaoProdutoController(PromocaoProdutoService promocaoProdutoService) {
        this.promocaoProdutoService = promocaoProdutoService;
    }

    /**
     * Lista todas as associações entre promoções e produtos cadastradas.
     *
     * @return lista de associações encontradas.
     */
    @GetMapping
    public List<PromocaoProduto> listarTodos() {
        return promocaoProdutoService.listarTodos();
    }

    /**
     * Busca uma associação pelo seu identificador.
     *
     * @param id identificador da associação.
     * @return associação encontrada ou HTTP 404 caso não exista.
     */
    @GetMapping("/{id}")
    public ResponseEntity<PromocaoProduto> buscarPorId(@PathVariable Long id) {
        return promocaoProdutoService.buscarPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Lista todos os produtos associados a uma promoção específica.
     *
     * @param promocaoId identificador da promoção.
     * @return lista de produtos vinculados à promoção informada.
     */
    @GetMapping("/promocao/{promocaoId}")
    public List<PromocaoProduto> listarPorPromocao(@PathVariable Long promocaoId) {
        return promocaoProdutoService.listarPorPromocao(promocaoId);
    }

    /**
     * Lista todas as promoções associadas a um produto específico.
     *
     * @param produtoId identificador do produto.
     * @return lista de promoções vinculadas ao produto informado.
     */
    @GetMapping("/produto/{produtoId}")
    public List<PromocaoProduto> listarPorProduto(@PathVariable Long produtoId) {
        return promocaoProdutoService.listarPorProduto(produtoId);
    }

    /**
     * Cadastra uma nova associação entre uma promoção e um produto.
     * A operação exige que o usuário tenha perfil ADMIN.
     *
     * @param promocaoProduto dados da associação enviados na requisição.
     * @return associação salva no sistema.
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public PromocaoProduto criar(@Valid @RequestBody PromocaoProduto promocaoProduto) {
        return promocaoProdutoService.salvar(promocaoProduto);
    }

    /**
     * Atualiza uma associação entre promoção e produto.
     * Primeiro verifica se o registro existe e, em seguida,
     * preserva seu identificador antes de salvar as alterações.
     * A operação exige perfil ADMIN.
     *
     * @param id identificador da associação que será atualizada.
     * @param promocaoProduto novos dados da associação.
     * @return associação atualizada ou HTTP 404 caso não exista.
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PromocaoProduto> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody PromocaoProduto promocaoProduto) {

        return promocaoProdutoService.buscarPorId(id)
                .map(promocaoExistente -> {
                    // Mantém o ID original do registro que será atualizado.
                    promocaoProduto.setId(id);
                    return ResponseEntity.ok(promocaoProdutoService.salvar(promocaoProduto));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Exclui uma associação entre promoção e produto.
     * Antes da exclusão, verifica se o registro existe.
     * A operação exige perfil ADMIN.
     *
     * @param id identificador da associação que será excluída.
     * @return HTTP 204 se a exclusão ocorrer ou HTTP 404 se não existir.
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        return promocaoProdutoService.buscarPorId(id)
                .map(promocaoExistente -> {
                    promocaoProdutoService.excluir(id);
                    return ResponseEntity.noContent().<Void>build();
                })
                .orElse(ResponseEntity.notFound().build());
    }
}
