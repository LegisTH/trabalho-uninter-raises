
package com.rede.rede_restaurantes.service;

import com.rede.rede_restaurantes.entity.ProdutoUnidade;
import com.rede.rede_restaurantes.repository.ProdutoUnidadeRepository;
import com.rede.rede_restaurantes.repository.ProdutoRepository;
import com.rede.rede_restaurantes.repository.UnidadeRepository;

import org.springframework.stereotype.Service;

import jakarta.persistence.EntityNotFoundException;

import java.util.List;
import java.util.Optional;

/**
 * Service responsável pelo gerenciamento dos produtos disponibilizados
 * em cada unidade da rede de restaurantes.
 *
 * Permite consultar, cadastrar e excluir os vínculos entre produtos
 * e unidades, incluindo informações específicas de cada unidade,
 * como preço e disponibilidade.
 */
@Service
public class ProdutoUnidadeService {

    // Repositório responsável pelas operações dos produtos vinculados às unidades.
    private final ProdutoUnidadeRepository produtoUnidadeRepository;

    // Repositório utilizado para verificar a existência dos produtos cadastrados.
    private final ProdutoRepository produtoRepository;

    // Repositório utilizado para verificar a existência das unidades da rede.
    private final UnidadeRepository unidadeRepository;

    /**
     * Inicializa o service com os repositórios necessários.
     *
     * @param produtoUnidadeRepository repositório de produtos por unidade.
     * @param produtoRepository repositório de produtos.
     * @param unidadeRepository repositório de unidades.
     */
    public ProdutoUnidadeService(
            ProdutoUnidadeRepository produtoUnidadeRepository,
            ProdutoRepository produtoRepository,
            UnidadeRepository unidadeRepository) {
        this.produtoUnidadeRepository = produtoUnidadeRepository;
        this.produtoRepository = produtoRepository;
        this.unidadeRepository = unidadeRepository;
    }

    /**
     * Lista todos os produtos vinculados às unidades da rede.
     *
     * @return lista de vínculos entre produtos e unidades.
     */
    public List<ProdutoUnidade> listarTodas() {
        return produtoUnidadeRepository.findAll();
    }

    /**
     * Busca um vínculo entre produto e unidade pelo identificador.
     *
     * @param id identificador do vínculo.
     * @return Optional contendo o vínculo, caso seja encontrado.
     */
    public Optional<ProdutoUnidade> buscarPorId(Long id) {
        return produtoUnidadeRepository.findById(id);
    }

    /**
     * Busca um produto associado a uma unidade específica.
     *
     * Utiliza os identificadores do produto e da unidade
     * para localizar o vínculo correspondente.
     *
     * @param produtoId identificador do produto.
     * @param unidadeId identificador da unidade.
     * @return Optional contendo o vínculo, caso seja encontrado.
     */
    public Optional<ProdutoUnidade> buscarPorProdutoEUnidade(Long produtoId, Long unidadeId) {
        return produtoUnidadeRepository.findByProdutoIdAndUnidadeId(produtoId, unidadeId);
    }

    /**
     * Lista todos os produtos vinculados a uma unidade específica.
     *
     * @param unidadeId identificador da unidade.
     * @return lista de produtos disponibilizados naquela unidade.
     */
    public List<ProdutoUnidade> listarPorUnidade(Long unidadeId) {
        return produtoUnidadeRepository.findByUnidadeId(unidadeId);
    }

    /**
     * Cadastra um vínculo entre um produto e uma unidade.
     *
     * Antes de salvar, verifica se o produto e a unidade informados
     * existem no banco de dados.
     *
     * @param produtoUnidade dados do vínculo que será cadastrado.
     * @return vínculo salvo no banco de dados.
     * @throws EntityNotFoundException caso o produto ou a unidade não exista
     *                                 ou não tenha sido informado.
     */
    public ProdutoUnidade salvar(ProdutoUnidade produtoUnidade) {

        // Verifica se o produto foi informado e se existe no banco de dados.
        if (produtoUnidade.getProdutoId() == null ||
                !produtoRepository.existsById(produtoUnidade.getProdutoId())) {
            throw new EntityNotFoundException("Produto não encontrado");
        }

        // Verifica se a unidade foi informada e se existe no banco de dados.
        if (produtoUnidade.getUnidadeId() == null ||
                !unidadeRepository.existsById(produtoUnidade.getUnidadeId())) {
            throw new EntityNotFoundException("Unidade não encontrada");
        }

        // Salva o vínculo após validar a existência do produto e da unidade.
        return produtoUnidadeRepository.save(produtoUnidade);
    }

    /**
     * Exclui um vínculo entre produto e unidade pelo identificador.
     *
     * @param id identificador do vínculo que será removido.
     */
    public void excluir(Long id) {

        // Remove o registro correspondente ao identificador informado.
        produtoUnidadeRepository.deleteById(id);
    }
}
