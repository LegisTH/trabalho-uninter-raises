
package com.rede.rede_restaurantes.service;

import com.rede.rede_restaurantes.entity.Estoque;
import com.rede.rede_restaurantes.repository.EstoqueRepository;
import com.rede.rede_restaurantes.repository.ProdutoUnidadeRepository;

import jakarta.persistence.EntityNotFoundException;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * Service responsável pelas regras de negócio relacionadas ao estoque.
 *
 * Gerencia a consulta, o cadastro e a exclusão dos registros de estoque
 * dos produtos vinculados às unidades da rede de restaurantes.
 *
 * Todas as operações desta classe exigem perfil de administrador.
 */
@Service
@PreAuthorize("hasRole('ADMIN')")
public class EstoqueService {

    // Repositório responsável pelo acesso aos registros de estoque.
    private final EstoqueRepository estoqueRepository;

    // Repositório utilizado para verificar os produtos vinculados às unidades.
    private final ProdutoUnidadeRepository produtoUnidadeRepository;

    // Recebe os repositórios por injeção de dependência.
    public EstoqueService(
            EstoqueRepository estoqueRepository,
            ProdutoUnidadeRepository produtoUnidadeRepository) {

        this.estoqueRepository = estoqueRepository;
        this.produtoUnidadeRepository = produtoUnidadeRepository;
    }

    /**
     * Lista todos os registros de estoque cadastrados.
     *
     * @return lista contendo todos os registros de estoque.
     */
    public List<Estoque> listarTodos() {
        return estoqueRepository.findAll();
    }

    /**
     * Busca um registro de estoque pelo seu identificador.
     *
     * @param id identificador do registro de estoque.
     * @return Optional contendo o estoque encontrado ou vazio caso não exista.
     */
    public Optional<Estoque> buscarPorId(Long id) {
        return estoqueRepository.findById(id);
    }

    /**
     * Busca o registro de estoque associado a um produto de uma unidade.
     *
     * @param produtoUnidadeId identificador do vínculo entre produto e unidade.
     * @return Optional contendo o estoque encontrado ou vazio caso não exista.
     */
    public Optional<Estoque> buscarPorProdutoUnidade(Long produtoUnidadeId) {
        return estoqueRepository.findByProdutoUnidadeId(produtoUnidadeId);
    }

    /**
     * Cadastra um novo registro de estoque ou salva alterações em um existente.
     *
     * Antes de salvar, verifica se o produto vinculado à unidade
     * está cadastrado no sistema.
     *
     * @param estoque objeto contendo os dados do estoque.
     * @return registro de estoque salvo no banco de dados.
     * @throws EntityNotFoundException caso o produto da unidade não exista.
     */
    public Estoque salvar(Estoque estoque) {

        // Verifica se foi informado um vínculo válido entre produto e unidade.
        if (estoque.getProdutoUnidadeId() == null
                || !produtoUnidadeRepository.existsById(
                        estoque.getProdutoUnidadeId())) {
            throw new EntityNotFoundException(
                    "Produto da unidade não encontrado");
        }

        return estoqueRepository.save(estoque);
    }

    /**
     * Exclui um registro de estoque pelo seu identificador.
     *
     * @param id identificador do registro de estoque que será excluído.
     */
    public void excluir(Long id) {
        estoqueRepository.deleteById(id);
    }
}
