
package com.rede.rede_restaurantes.controller;

import com.rede.rede_restaurantes.dto.SolicitarPagamento;
import com.rede.rede_restaurantes.entity.Pagamento;
import com.rede.rede_restaurantes.service.PagamentoService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller responsável por disponibilizar os endpoints
 * de consulta e gerenciamento dos pagamentos dos pedidos.
 */
@RestController
@RequestMapping("/api/pagamentos")
public class PagamentoController {

    // Serviço responsável pelas operações relacionadas aos pagamentos.
    private final PagamentoService pagamentoService;

    // Recebe o serviço por injeção de dependência.
    public PagamentoController(PagamentoService pagamentoService) {
        this.pagamentoService = pagamentoService;
    }

    // Lista todos os pagamentos cadastrados.
    @GetMapping
    public List<Pagamento> listarTodos() {
        return pagamentoService.listarTodos();
    }

    // Busca um pagamento pelo seu identificador.
    // Retorna HTTP 404 caso o registro não seja encontrado.
    @GetMapping("/{id}")
    public ResponseEntity<Pagamento> buscarPorId(@PathVariable Long id) {
        return pagamentoService.buscarPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Lista os pagamentos associados a um pedido específico.
    @GetMapping("/pedido/{pedidoId}")
    public List<Pagamento> listarPorPedido(@PathVariable Long pedidoId) {
        return pagamentoService.listarPorPedido(pedidoId);
    }

    // Busca um pagamento pelo identificador fornecido pelo serviço externo.
    // Retorna HTTP 404 caso não encontre um pagamento correspondente.
    @GetMapping("/identificador/{identificador}")
    public ResponseEntity<Pagamento> buscarPorIdentificadorExterno(
            @PathVariable String identificador) {

        return pagamentoService.buscarPorIdentificadorExterno(identificador)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Lista os pagamentos de acordo com o status informado na URL.
    @GetMapping("/status/{status}")
    public List<Pagamento> listarPorStatus(@PathVariable String status) {
        return pagamentoService.listarPorStatus(status);
    }

    // Solicita o processamento de um pagamento para um pedido.
    // Exige que o usuário esteja autenticado.
    // @Valid verifica os dados recebidos antes de encaminhá-los ao serviço.
    @PostMapping("/solicitar")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Pagamento> solicitarPagamento(
            @Valid @RequestBody SolicitarPagamento dados) {

        return ResponseEntity.ok(
                pagamentoService.solicitarPagamento(dados));
    }

    // Cadastra um pagamento diretamente no sistema.
    // Apenas usuários com perfil ADMIN podem realizar esta operação.
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Pagamento criar(@Valid @RequestBody Pagamento pagamento) {
        return pagamentoService.salvar(pagamento);
    }

    // Atualiza os dados de um pagamento existente.
    // Apenas usuários com perfil ADMIN podem executar esta operação.
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Pagamento> atualizar(
            @PathVariable Long id,
            @RequestBody Pagamento pagamento) {

        return ResponseEntity.ok(
                pagamentoService.atualizar(id, pagamento));
    }

    // Exclui um pagamento pelo seu identificador.
    // Apenas usuários com perfil ADMIN possuem permissão.
    // Retorna HTTP 204 (No Content) após a exclusão.
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {

        pagamentoService.excluir(id);

        return ResponseEntity.noContent().build();
    }
}
