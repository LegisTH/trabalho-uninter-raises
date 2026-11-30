
package com.rede.rede_restaurantes.controller;

import com.rede.rede_restaurantes.entity.CarteiraPontuacao;
import com.rede.rede_restaurantes.service.CarteiraPontuacaoService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller responsável por disponibilizar os endpoints
 * de gerenciamento das carteiras de pontuação dos usuários.
 */
@RestController
@RequestMapping("/api/carteiras-pontuacao")
public class CarteiraPontuacaoController {

    // Serviço responsável pelas operações relacionadas às carteiras de pontuação.
    private final CarteiraPontuacaoService carteiraPontuacaoService;

    // Recebe o serviço por injeção de dependência.
    public CarteiraPontuacaoController(
            CarteiraPontuacaoService carteiraPontuacaoService) {

        this.carteiraPontuacaoService = carteiraPontuacaoService;
    }

    // Lista todas as carteiras de pontuação cadastradas.
    @GetMapping
    public List<CarteiraPontuacao> listarTodos() {
        return carteiraPontuacaoService.listarTodos();
    }

    // Busca uma carteira pelo seu identificador.
    // Se não encontrar, retorna HTTP 404 (Not Found).
    @GetMapping("/{id}")
    public ResponseEntity<CarteiraPontuacao> buscarPorId(
            @PathVariable Long id) {

        return carteiraPontuacaoService.buscarPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Busca a carteira de pontuação vinculada a um usuário.
    // Retorna HTTP 404 caso o usuário não possua uma carteira cadastrada.
    @GetMapping("/usuario/{usuarioId}")
    public ResponseEntity<CarteiraPontuacao> buscarPorUsuario(
            @PathVariable Long usuarioId) {

        return carteiraPontuacaoService.buscarPorUsuario(usuarioId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Cadastra uma nova carteira de pontuação.
    // Apenas usuários com perfil ADMIN podem executar esta operação.
    // @Valid verifica os dados recebidos antes de salvar.
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public CarteiraPontuacao criar(
            @Valid @RequestBody CarteiraPontuacao carteira) {

        return carteiraPontuacaoService.salvar(carteira);
    }

    // Exclui uma carteira de pontuação pelo seu identificador.
    // Apenas usuários com perfil ADMIN possuem permissão.
    // Retorna HTTP 204 (No Content) após a exclusão.
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {

        carteiraPontuacaoService.excluir(id);

        return ResponseEntity.noContent().build();
    }
}
