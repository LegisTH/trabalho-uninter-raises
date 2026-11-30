
package com.rede.rede_restaurantes.controller;

import com.rede.rede_restaurantes.entity.MovimentacaoPontuacao;
import com.rede.rede_restaurantes.service.MovimentacaoPontuacaoService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller responsável por disponibilizar os endpoints
 * de consulta e gerenciamento das movimentações de pontuação
 * realizadas no programa de fidelidade.
 */
@RestController
@RequestMapping("/api/movimentacoes-pontuacao")
public class MovimentacaoPontuacaoController {

    // Serviço responsável pelas operações de movimentação de pontos.
    private final MovimentacaoPontuacaoService movimentacaoPontuacaoService;

    // Recebe o serviço por injeção de dependência.
    public MovimentacaoPontuacaoController(
            MovimentacaoPontuacaoService movimentacaoPontuacaoService) {

        this.movimentacaoPontuacaoService = movimentacaoPontuacaoService;
    }

    // Lista todas as movimentações de pontuação cadastradas.
    @GetMapping
    public List<MovimentacaoPontuacao> listarTodos() {
        return movimentacaoPontuacaoService.listarTodos();
    }

    // Busca uma movimentação pelo seu identificador.
    // Retorna HTTP 404 caso o registro não seja encontrado.
    @GetMapping("/{id}")
    public ResponseEntity<MovimentacaoPontuacao> buscarPorId(
            @PathVariable Long id) {

        return movimentacaoPontuacaoService.buscarPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Lista as movimentações vinculadas a uma carteira de pontuação.
    @GetMapping("/carteira/{carteiraId}")
    public List<MovimentacaoPontuacao> listarPorCarteira(
            @PathVariable Long carteiraId) {

        return movimentacaoPontuacaoService.listarPorCarteira(carteiraId);
    }

    // Consulta as movimentações de pontos relacionadas a um pedido específico.
    @GetMapping("/pedido/{pedidoId}")
    public List<MovimentacaoPontuacao> listarPorPedido(
            @PathVariable Long pedidoId) {

        return movimentacaoPontuacaoService.listarPorPedido(pedidoId);
    }

    // Registra uma nova movimentação de pontuação.
    // @Valid verifica os dados recebidos antes de salvar.
    // Apenas usuários com perfil ADMIN podem realizar esta operação.
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public MovimentacaoPontuacao criar(
            @Valid @RequestBody MovimentacaoPontuacao movimentacao) {

        return movimentacaoPontuacaoService.salvar(movimentacao);
    }

    // Exclui uma movimentação de pontuação pelo seu identificador.
    // Apenas usuários com perfil ADMIN podem executar esta operação.
    // Retorna HTTP 204 (No Content) após a exclusão.
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {

        movimentacaoPontuacaoService.excluir(id);

        return ResponseEntity.noContent().build();
    }
}
