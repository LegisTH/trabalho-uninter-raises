
package com.rede.rede_restaurantes.repository;

import com.rede.rede_restaurantes.entity.Produto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Repositório responsável pelo acesso aos dados dos produtos cadastrados
 * no sistema da rede de restaurantes.
 *
 * Permite pesquisar produtos pelo nome e verificar a existência
 * de produtos cadastrados com determinado nome.
 * Herda do JpaRepository as operações básicas de consulta e persistência.
 */
public interface ProdutoRepository extends JpaRepository<Produto, Long> {

    /**
     * Busca produtos cujo nome contenha o texto informado,
     * ignorando diferenças entre letras maiúsculas e minúsculas.
     *
     * @param nome texto ou parte do nome utilizado na pesquisa.
     * @return lista de produtos que correspondem ao critério informado.
     */
    List<Produto> findByNomeContainingIgnoreCase(String nome);

    /**
     * Verifica se já existe um produto cadastrado com o nome informado.
     *
     * @param nome nome do produto que será verificado.
     * @return true se existir um produto com esse nome ou false caso contrário.
     */
    boolean existsByNome(String nome);
}
