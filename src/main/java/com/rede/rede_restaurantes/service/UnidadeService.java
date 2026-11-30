
package com.rede.rede_restaurantes.service;

import com.rede.rede_restaurantes.entity.Unidade;
import com.rede.rede_restaurantes.repository.UnidadeRepository;

import jakarta.persistence.EntityNotFoundException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Service responsável pelo gerenciamento das unidades da rede de restaurantes.
 *
 * Centraliza as operações de consulta, cadastro, atualização e exclusão
 * das unidades, utilizando o repositório para acessar o banco de dados.
 */
@Service
public class UnidadeService {

    // Repositório responsável pelas operações de persistência das unidades.
    private final UnidadeRepository unidadeRepository;

    /**
     * Inicializa o service com o repositório de unidades.
     *
     * @param unidadeRepository repositório utilizado para acessar os dados das unidades.
     */
    public UnidadeService(UnidadeRepository unidadeRepository) {
        this.unidadeRepository = unidadeRepository;
    }

    /**
     * Lista todas as unidades cadastradas no sistema.
     *
     * @return lista de unidades encontradas.
     */
    public List<Unidade> listarTodas() {
        return unidadeRepository.findAll();
    }

    /**
     * Busca uma unidade pelo seu identificador.
     *
     * @param id identificador da unidade.
     * @return unidade encontrada.
     * @throws EntityNotFoundException caso a unidade não exista.
     */
    public Unidade buscarPorId(Long id) {

        // Consulta a unidade pelo ID e lança uma exceção caso não seja encontrada.
        return unidadeRepository.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException("Unidade não encontrada"));
    }

    /**
     * Salva uma unidade no banco de dados.
     *
     * O método permite cadastrar uma nova unidade ou atualizar uma existente,
     * dependendo da presença do identificador no objeto recebido.
     *
     * @param unidade objeto contendo os dados da unidade.
     * @return unidade salva no banco de dados.
     */
    public Unidade salvar(Unidade unidade) {

        // Persiste os dados da unidade utilizando o repositório.
        return unidadeRepository.save(unidade);
    }

    /**
     * Exclui uma unidade pelo seu identificador.
     *
     * Primeiro verifica se a unidade existe e, em seguida, realiza a exclusão.
     *
     * @param id identificador da unidade que será excluída.
     * @throws EntityNotFoundException caso a unidade não exista.
     */
    @Transactional
    public void excluir(Long id) {

        // Busca a unidade e confirma sua existência antes da exclusão.
        Unidade unidade = buscarPorId(id);

        // Remove a unidade do banco de dados.
        unidadeRepository.delete(unidade);
    }
}
