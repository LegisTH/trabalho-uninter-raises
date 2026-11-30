
package com.rede.rede_restaurantes.controller;

import com.rede.rede_restaurantes.dto.CriarPedido;
import com.rede.rede_restaurantes.entity.Pedido;
import com.rede.rede_restaurantes.service.PedidoService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller responsável por disponibilizar os endpoints
 * de gerenciamento e consulta dos pedidos realizados
 * nas unidades da rede de restaurantes.
 */
@RestController
@RequestMapping("/api/pedidos")
public class PedidoController {

    // Serviço responsável pelas operações relacionadas aos pedidos.
    private final PedidoService pedidoService;

    // Recebe o serviço por injeção de dependência.
    public PedidoController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    // Lista todos os pedidos cadastrados.
    // Também permite filtrar os resultados pelo canal do pedido,
    // caso o parâmetro canalPedido seja informado.
    @GetMapping
    public List<Pedido> listarTodos(
            @RequestParam(required = false) String canalPedido) {

        if (canalPedido != null && !canalPedido.isBlank()) {
            return pedidoService.listarPorCanal(canalPedido);
        }

        return pedidoService.listarTodos();
    }

    // Busca um pedido pelo seu identificador.
    @GetMapping("/{id}")
    public ResponseEntity<Pedido> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(pedidoService.buscarPorId(id));
    }

    // Lista os pedidos realizados por um usuário específico.
    @GetMapping("/usuario/{usuarioId}")
    public List<Pedido> listarPorUsuario(@PathVariable Long usuarioId) {
        return pedidoService.listarPorUsuario(usuarioId);
    }

    // Lista os pedidos associados a uma unidade da rede.
    @GetMapping("/unidade/{unidadeId}")
    public List<Pedido> listarPorUnidade(@PathVariable Long unidadeId) {
        return pedidoService.listarPorUnidade(unidadeId);
    }

    // Consulta os pedidos de acordo com o status informado na URL.
    @GetMapping("/status/{status}")
    public List<Pedido> listarPorStatus(@PathVariable String status) {
        return pedidoService.listarPorStatus(status);
    }

    // Cria um novo pedido utilizando os dados recebidos no DTO CriarPedido.
    // @Valid verifica os dados informados antes de encaminhá-los ao serviço.
    @PostMapping
    public Pedido criar(@Valid @RequestBody CriarPedido pedido) {
        return pedidoService.salvar(pedido);
    }

    // Atualiza os dados de um pedido existente.
    // Apenas usuários com perfil ADMIN podem realizar esta operação.
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Pedido> atualizar(
            @PathVariable Long id,
            @RequestBody Pedido pedido) {

        return ResponseEntity.ok(pedidoService.atualizar(id, pedido));
    }

    // Exclui um pedido pelo seu identificador.
    // Apenas usuários com perfil ADMIN possuem permissão.
    // Retorna HTTP 204 (No Content) após a exclusão.
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        pedidoService.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
