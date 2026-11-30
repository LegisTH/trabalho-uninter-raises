
package com.rede.rede_restaurantes.controller;

import com.rede.rede_restaurantes.entity.Promocao;
import com.rede.rede_restaurantes.service.PromocaoService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.List;

/**
 * Controller responsável pelo gerenciamento das promoções
 * disponíveis na rede de restaurantes.
 *
 * Permite consultar, pesquisar, cadastrar, atualizar e excluir promoções.
 */
@RestController
@RequestMapping("/api/promocoes")
public class PromocaoController {

    // Serviço responsável pelas operações e regras de negócio das promoções.
    private final PromocaoService promocaoService;

    // Recebe o serviço por injeção de dependência.
    public PromocaoController(PromocaoService promocaoService) {
        this.promocaoService = promocaoService;
    }

    /**
     * Lista todas as promoções cadastradas no sistema.
     *
     * @return lista de promoções.
     */
    @GetMapping
    public List<Promocao> listarTodas() {
        return promocaoService.listarTodas();
    }

    /**
     * Lista somente as promoções que estão ativas.
     *
     * @return lista de promoções ativas.
     */
    @GetMapping("/ativas")
    public List<Promocao> listarAtivas() {
        return promocaoService.listarAtivas();
    }

    /**
     * Busca uma promoção pelo seu identificador.
     *
     * @param id identificador da promoção.
     * @return promoção encontrada em uma resposta HTTP 200.
     */
    @GetMapping("/{id}")
    public ResponseEntity<Promocao> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(promocaoService.buscarPorId(id));
    }

    /**
     * Pesquisa promoções pelo nome informado na requisição.
     *
     * @param nome nome ou parte do nome utilizado na pesquisa.
     * @return lista de promoções que correspondem ao nome informado.
     */
    @GetMapping("/buscar")
    public List<Promocao> buscarPorNome(@RequestParam String nome) {
        return promocaoService.buscarPorNome(nome);
    }

    /**
     * Cadastra uma nova promoção.
     * O ID é definido como nulo para permitir a geração
     * de um novo identificador.
     * A operação exige que o usuário tenha perfil ADMIN.
     *
     * @param promocao dados da promoção enviados na requisição.
     * @return promoção salva no sistema.
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Promocao criar(@Valid @RequestBody Promocao promocao) {
        promocao.setId(null);
        return promocaoService.salvar(promocao);
    }

    /**
     * Atualiza os dados de uma promoção existente.
     * O identificador recebido pela URL é atribuído ao objeto
     * antes de salvar as alterações.
     * A operação exige perfil ADMIN.
     *
     * @param id identificador da promoção que será atualizada.
     * @param promocao novos dados da promoção.
     * @return promoção atualizada em uma resposta HTTP 200.
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Promocao> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody Promocao promocao) {

        // Mantém no objeto o identificador informado na URL.
        promocao.setId(id);

        return ResponseEntity.ok(promocaoService.salvar(promocao));
    }

    /**
     * Exclui uma promoção pelo seu identificador.
     * A operação exige que o usuário tenha perfil ADMIN.
     *
     * @param id identificador da promoção que será excluída.
     * @return resposta HTTP 204 indicando que a exclusão foi realizada.
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        promocaoService.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
