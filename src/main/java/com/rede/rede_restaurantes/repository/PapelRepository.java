
package com.rede.rede_restaurantes.repository;

import com.rede.rede_restaurantes.entity.Papel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Repositório responsável pelo acesso aos dados dos papéis de acesso
 * utilizados no controle de permissões dos usuários.
 *
 * Herda do JpaRepository as operações básicas de consulta e persistência
 * da entidade Papel.
 */
public interface PapelRepository extends JpaRepository<Papel, Long> {

    /**
     * Busca um papel pelo seu nome.
     *
     * @param nome nome do papel que será pesquisado.
     * @return Optional contendo o papel encontrado ou vazio caso não exista.
     */
    Optional<Papel> findByNome(String nome);

    /**
     * Verifica se já existe um papel cadastrado com o nome informado.
     *
     * @param nome nome do papel que será verificado.
     * @return true se o papel existir ou false caso contrário.
     */
    boolean existsByNome(String nome);
}
