
package com.rede.rede_restaurantes.controller;

import com.rede.rede_restaurantes.entity.PedidoPromocao;
import com.rede.rede_restaurantes.service.PedidoPromocaoService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.List;

/**
 * Controller responsável por gerenciar as promoções
 * associadas aos pedidos dos clientes.
 *
 * Disponibiliza operações para consultar, cadastrar
 * e excluir os vínculos entre pedidos e promoções.
 */
@RestController
@RequestMapping("/api/pedidos-promocoes")
public class PedidoPromocaoController {

    // Serviço que concentra as regras de negócio relacionadas às promoções dos pedidos.
    private final PedidoPromocaoService pedidoPromocaoService;

    // Recebe o serviço por injeção de dependência.
    public PedidoPromocaoController(PedidoPromocaoService pedidoPromocaoService) {
        this.pedidoPromocaoService = pedidoPromocaoService;
    }

    /**
     * Lista todos os registros de promoções associados aos pedidos.
     *
     * @return lista de vínculos entre pedidos e promoções.
     */
    @GetMapping
    public List<PedidoPromocao> listarTodos() {
        return pedidoPromocaoService.listarTodos();
    }

    /**
     * Busca um vínculo entre pedido e promoção pelo seu identificador.
     *
     * @param id identificador do registro.
     * @return registro encontrado ou resposta HTTP 404 caso não exista.
     */
    @GetMapping("/{id}")
    public ResponseEntity<PedidoPromocao> buscarPorId(@PathVariable Long id) {
        return pedidoPromocaoService.buscarPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Lista todas as promoções associadas a um pedido específico.
     *
     * @param pedidoId identificador do pedido.
     * @return lista de promoções vinculadas ao pedido informado.
     */
    @GetMapping("/pedido/{pedidoId}")
    public List<PedidoPromocao> listarPorPedido(@PathVariable Long pedidoId) {
        return pedidoPromocaoService.listarPorPedido(pedidoId);
    }

    /**
     * Lista todos os pedidos que possuem uma determinada promoção associada.
     *
     * @param promocaoId identificador da promoção.
     * @return lista de vínculos encontrados para a promoção.
     */
    @GetMapping("/promocao/{promocaoId}")
    public List<PedidoPromocao> listarPorPromocao(@PathVariable Long promocaoId) {
        return pedidoPromocaoService.listarPorPromocao(promocaoId);
    }

    /**
     * Cadastra uma associação entre um pedido e uma promoção.
     * O acesso é permitido somente a usuários com perfil ADMIN.
     *
     * @param pedidoPromocao dados do vínculo enviados na requisição.
     * @return registro salvo no banco de dados.
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public PedidoPromocao criar(
            @Valid @RequestBody PedidoPromocao pedidoPromocao) {

        // Define o ID como nulo para que o banco gere um novo identificador.
        pedidoPromocao.setId(null);

        return pedidoPromocaoService.salvar(pedidoPromocao);
    }

    /**
     * Exclui uma associação entre pedido e promoção pelo identificador.
     * A operação exige que o usuário tenha perfil ADMIN.
     *
     * @param id identificador do vínculo que será excluído.
     * @return resposta HTTP 204 indicando que a exclusão foi realizada.
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {

        pedidoPromocaoService.excluir(id);

        return ResponseEntity.noContent().build();
    }
}
