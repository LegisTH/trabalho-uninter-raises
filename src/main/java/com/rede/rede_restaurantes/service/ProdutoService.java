
package com.rede.rede_restaurantes.service;

import com.rede.rede_restaurantes.entity.Produto;
import com.rede.rede_restaurantes.repository.ProdutoRepository;
import com.rede.rede_restaurantes.repository.CategoriaRepository;

import jakarta.persistence.EntityNotFoundException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Service responsável pelo gerenciamento dos produtos cadastrados
 * na rede de restaurantes.
 *
 * Realiza operações de consulta, cadastro e exclusão de produtos,
 * além de verificar a existência da categoria associada.
 */
@Service
public class ProdutoService {

    // Repositório responsável pelas operações de persistência dos produtos.
    private final ProdutoRepository produtoRepository;

    // Repositório utilizado para verificar as categorias cadastradas.
    private final CategoriaRepository categoriaRepository;

    /**
     * Inicializa o service com os repositórios necessários.
     *
     * @param produtoRepository repositório de produtos.
     * @param categoriaRepository repositório de categorias.
     */
    public ProdutoService(
            ProdutoRepository produtoRepository,
            CategoriaRepository categoriaRepository) {
        this.produtoRepository = produtoRepository;
        this.categoriaRepository = categoriaRepository;
    }

    /**
     * Lista todos os produtos cadastrados no sistema.
     *
     * @return lista de produtos encontrados.
     */
    public List<Produto> listarTodos() {
        return produtoRepository.findAll();
    }

    /**
     * Busca um produto pelo seu identificador.
     *
     * @param id identificador do produto.
     * @return produto encontrado.
     * @throws EntityNotFoundException caso o produto não exista.
     */
    public Produto buscarPorId(Long id) {

        // Busca o produto pelo ID e lança uma exceção caso não seja encontrado.
        return produtoRepository.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException("Produto não encontrado"));
    }

    /**
     * Pesquisa produtos pelo nome, permitindo correspondências parciais
     * e ignorando diferenças entre letras maiúsculas e minúsculas.
     *
     * @param nome nome ou parte do nome do produto.
     * @return lista de produtos que correspondem à pesquisa.
     */
    public List<Produto> buscarPorNome(String nome) {
        return produtoRepository.findByNomeContainingIgnoreCase(nome);
    }

    /**
     * Cadastra um novo produto no sistema.
     *
     * Antes de salvar, verifica se uma categoria foi informada
     * e se ela existe no banco de dados.
     *
     * @param produto dados do produto que será cadastrado.
     * @return produto salvo no banco de dados.
     * @throws EntityNotFoundException caso a categoria não seja informada
     *                                 ou não exista.
     */
    public Produto salvar(Produto produto) {

        // Verifica se o produto possui uma categoria válida.
        if (produto.getCategoriaId() == null ||
                !categoriaRepository.existsById(produto.getCategoriaId())) {
            throw new EntityNotFoundException("Categoria não encontrada");
        }

        // Persiste o produto após validar sua categoria.
        return produtoRepository.save(produto);
    }

    /**
     * Exclui um produto pelo identificador.
     *
     * Primeiro verifica se o produto existe e, em seguida,
     * realiza sua exclusão no banco de dados.
     *
     * @param id identificador do produto que será excluído.
     * @throws EntityNotFoundException caso o produto não exista.
     */
    @Transactional
    public void excluir(Long id) {

        // Recupera o produto para garantir que ele existe antes da exclusão.
        Produto produto = buscarPorId(id);

        // Remove o produto do banco de dados.
        produtoRepository.delete(produto);
    }
}
