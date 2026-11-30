
package com.rede.rede_restaurantes.service;

import com.rede.rede_restaurantes.entity.PromocaoProduto;
import com.rede.rede_restaurantes.repository.PromocaoProdutoRepository;
import com.rede.rede_restaurantes.repository.PromocaoRepository;
import com.rede.rede_restaurantes.repository.ProdutoRepository;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * Service responsável pelo gerenciamento dos vínculos entre promoções e produtos.
 *
 * Permite consultar, cadastrar e excluir associações,
 * além de verificar a existência da promoção e do produto
 * antes de realizar um cadastro.
 */
@Service
public class PromocaoProdutoService {

    // Repositório responsável pelas operações dos vínculos entre promoções e produtos.
    private final PromocaoProdutoRepository promocaoProdutoRepository;

    // Repositório utilizado para consultar e validar as promoções cadastradas.
    private final PromocaoRepository promocaoRepository;

    // Repositório utilizado para consultar e validar os produtos cadastrados.
    private final ProdutoRepository produtoRepository;

    /**
     * Inicializa o service com os repositórios necessários.
     *
     * @param promocaoProdutoRepository repositório de associações entre promoções e produtos.
     * @param promocaoRepository repositório de promoções.
     * @param produtoRepository repositório de produtos.
     */
    public PromocaoProdutoService(
            PromocaoProdutoRepository promocaoProdutoRepository,
            PromocaoRepository promocaoRepository,
            ProdutoRepository produtoRepository) {

        this.promocaoProdutoRepository = promocaoProdutoRepository;
        this.promocaoRepository = promocaoRepository;
        this.produtoRepository = produtoRepository;
    }

    /**
     * Lista todas as associações entre promoções e produtos.
     *
     * @return lista de associações cadastradas.
     */
    public List<PromocaoProduto> listarTodos() {
        return promocaoProdutoRepository.findAll();
    }

    /**
     * Busca uma associação pelo identificador.
     *
     * @param id identificador da associação.
     * @return Optional contendo a associação, caso seja encontrada.
     */
    public Optional<PromocaoProduto> buscarPorId(Long id) {
        return promocaoProdutoRepository.findById(id);
    }

    /**
     * Lista todos os produtos associados a uma promoção específica.
     *
     * @param promocaoId identificador da promoção.
     * @return lista de associações vinculadas à promoção.
     */
    public List<PromocaoProduto> listarPorPromocao(Long promocaoId) {
        return promocaoProdutoRepository.findByPromocaoId(promocaoId);
    }

    /**
     * Lista todas as promoções associadas a um produto específico.
     *
     * @param produtoId identificador do produto.
     * @return lista de associações vinculadas ao produto.
     */
    public List<PromocaoProduto> listarPorProduto(Long produtoId) {
        return promocaoProdutoRepository.findByProdutoId(produtoId);
    }

    /**
     * Cadastra uma associação entre uma promoção e um produto.
     *
     * Antes de salvar, verifica se os identificadores foram informados
     * e se a promoção e o produto existem no banco de dados.
     *
     * @param promocaoProduto dados da associação que será cadastrada.
     * @return associação salva no banco de dados.
     * @throws EntityNotFoundException caso a promoção ou o produto não exista
     *                                 ou não tenha sido informado.
     */
    public PromocaoProduto salvar(PromocaoProduto promocaoProduto) {

        // Verifica se a promoção foi informada e se existe no banco de dados.
        if (promocaoProduto.getPromocaoId() == null
                || !promocaoRepository.existsById(promocaoProduto.getPromocaoId())) {
            throw new EntityNotFoundException("Promoção não encontrada");
        }

        // Verifica se o produto foi informado e se existe no banco de dados.
        if (promocaoProduto.getProdutoId() == null
                || !produtoRepository.existsById(promocaoProduto.getProdutoId())) {
            throw new EntityNotFoundException("Produto não encontrado");
        }

        // Persiste a associação após validar a promoção e o produto.
        return promocaoProdutoRepository.save(promocaoProduto);
    }

    /**
     * Exclui uma associação entre promoção e produto pelo identificador.
     *
     * @param id identificador da associação que será removida.
     */
    public void excluir(Long id) {

        // Remove o vínculo correspondente ao identificador informado.
        promocaoProdutoRepository.deleteById(id);
    }
}
