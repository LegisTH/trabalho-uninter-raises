
package com.rede.rede_restaurantes.service;

import com.rede.rede_restaurantes.entity.Categoria;
import com.rede.rede_restaurantes.repository.CategoriaRepository;

import jakarta.persistence.EntityNotFoundException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Service responsável pelas regras de negócio relacionadas às categorias.
 *
 * Gerencia a consulta, o cadastro e a exclusão das categorias
 * utilizadas para organizar os produtos do sistema.
 */
@Service
public class CategoriaService {

    // Repositório responsável pelo acesso aos dados das categorias.
    private final CategoriaRepository categoriaRepository;

    // Recebe o repositório por injeção de dependência.
    public CategoriaService(CategoriaRepository categoriaRepository) {
        this.categoriaRepository = categoriaRepository;
    }

    /**
     * Lista todas as categorias cadastradas no sistema.
     *
     * @return lista contendo todas as categorias.
     */
    public List<Categoria> listarTodas() {
        return categoriaRepository.findAll();
    }

    /**
     * Busca uma categoria pelo seu identificador.
     *
     * @param id identificador da categoria.
     * @return categoria encontrada.
     * @throws EntityNotFoundException caso a categoria não exista.
     */
    public Categoria buscarPorId(Long id) {
        // Procura a categoria pelo ID e lança uma exceção caso não seja encontrada.
        return categoriaRepository.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException("Categoria não encontrada"));
    }

    /**
     * Cadastra uma nova categoria ou salva alterações em uma categoria existente.
     *
     * @param categoria objeto contendo os dados da categoria.
     * @return categoria salva no banco de dados.
     */
    public Categoria salvar(Categoria categoria) {
        return categoriaRepository.save(categoria);
    }

    /**
     * Exclui uma categoria pelo seu identificador.
     *
     * A busca é realizada antes da exclusão para garantir
     * que a categoria exista no banco de dados.
     *
     * @param id identificador da categoria que será excluída.
     * @throws EntityNotFoundException caso a categoria não seja encontrada.
     */
    @Transactional
    public void excluir(Long id) {

        // Recupera a categoria ou interrompe a operação caso ela não exista.
        Categoria categoria = buscarPorId(id);

        // Exclui a categoria encontrada dentro da transação.
        categoriaRepository.delete(categoria);
    }
}
