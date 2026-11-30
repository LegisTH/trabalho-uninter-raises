
package com.rede.rede_restaurantes.controller;

import com.rede.rede_restaurantes.entity.ItemPedido;
import com.rede.rede_restaurantes.service.ItemPedidoService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller responsável por disponibilizar os endpoints
 * de gerenciamento e consulta dos itens que compõem os pedidos.
 */
@RestController
@RequestMapping("/api/itens-pedido")
public class ItemPedidoController {

    // Serviço responsável pelas operações relacionadas aos itens dos pedidos.
    private final ItemPedidoService itemPedidoService;

    // Recebe o serviço por injeção de dependência.
    public ItemPedidoController(ItemPedidoService itemPedidoService) {
        this.itemPedidoService = itemPedidoService;
    }

    // Lista todos os itens de pedidos cadastrados.
    @GetMapping
    public List<ItemPedido> listarTodos() {
        return itemPedidoService.listarTodos();
    }

    // Busca um item de pedido pelo seu identificador.
    // Retorna HTTP 404 caso o registro não seja encontrado.
    @GetMapping("/{id}")
    public ResponseEntity<ItemPedido> buscarPorId(@PathVariable Long id) {
        return itemPedidoService.buscarPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Lista todos os itens vinculados a um pedido específico.
    @GetMapping("/pedido/{pedidoId}")
    public List<ItemPedido> listarPorPedido(@PathVariable Long pedidoId) {
        return itemPedidoService.listarPorPedido(pedidoId);
    }

    // Lista os itens associados a um produto disponibilizado em uma unidade.
    @GetMapping("/produto-unidade/{produtoUnidadeId}")
    public List<ItemPedido> listarPorProdutoUnidade(
            @PathVariable Long produtoUnidadeId) {

        return itemPedidoService.listarPorProdutoUnidade(produtoUnidadeId);
    }

    // Cadastra um novo item de pedido.
    // Apenas usuários com perfil ADMIN podem realizar esta operação.
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ItemPedido criar(@RequestBody ItemPedido itemPedido) {
        return itemPedidoService.salvar(itemPedido);
    }

    // Atualiza os dados de um item de pedido existente.
    // Primeiro verifica se o item existe e preserva seu identificador.
    // Apenas usuários com perfil ADMIN podem executar esta operação.
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ItemPedido> atualizar(
            @PathVariable Long id,
            @RequestBody ItemPedido itemPedido) {

        return itemPedidoService.buscarPorId(id)
                .map(itemExistente -> {
                    itemPedido.setId(id);
                    return ResponseEntity.ok(
                            itemPedidoService.salvar(itemPedido));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // Exclui um item de pedido pelo seu identificador.
    // Verifica se o registro existe antes de realizar a exclusão.
    // Apenas usuários com perfil ADMIN possuem permissão.
    // Retorna HTTP 204 após a exclusão ou HTTP 404 se não encontrar.
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {

        if (itemPedidoService.buscarPorId(id).isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        itemPedidoService.excluir(id);

        return ResponseEntity.noContent().build();
    }
}
