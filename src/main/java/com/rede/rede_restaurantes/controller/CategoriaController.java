
package com.rede.rede_restaurantes.controller;

import com.rede.rede_restaurantes.entity.Categoria;
import com.rede.rede_restaurantes.service.CategoriaService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;

import jakarta.validation.Valid;

import java.util.List;

/**
 * Controller responsável por disponibilizar os endpoints
 * de consulta e gerenciamento das categorias de produtos.
 */
@RestController
@RequestMapping("/api/categorias")
public class CategoriaController {

    // Serviço responsável pelas operações relacionadas às categorias.
    private final CategoriaService categoriaService;

    // Recebe o serviço por injeção de dependência.
    public CategoriaController(CategoriaService categoriaService) {
        this.categoriaService = categoriaService;
    }

    // Lista todas as categorias cadastradas.
    @GetMapping
    public List<Categoria> listarTodas() {
        return categoriaService.listarTodas();
    }

    // Busca uma categoria pelo seu identificador.
    // Retorna HTTP 200 (OK) com os dados encontrados.
    @GetMapping("/{id}")
    public ResponseEntity<Categoria> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(categoriaService.buscarPorId(id));
    }

    // Cadastra uma nova categoria.
    // Apenas usuários com perfil ADMIN podem realizar esta operação.
    // @Valid verifica os dados recebidos antes de salvar.
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Categoria criar(@Valid @RequestBody Categoria categoria) {
        return categoriaService.salvar(categoria);
    }

    // Atualiza os dados de uma categoria existente.
    // Primeiro busca o registro para confirmar sua existência
    // e preservar o identificador original.
    // Apenas usuários com perfil ADMIN podem executar esta operação.
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Categoria> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody Categoria categoria) {

        Categoria categoriaExistente = categoriaService.buscarPorId(id);

        categoria.setId(categoriaExistente.getId());

        return ResponseEntity.ok(categoriaService.salvar(categoria));
    }

    // Exclui uma categoria pelo seu identificador.
    // Apenas usuários com perfil ADMIN possuem permissão.
    // Retorna HTTP 204 (No Content) após a exclusão.
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {

        categoriaService.excluir(id);

        return ResponseEntity.noContent().build();
    }
}
