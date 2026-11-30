
package com.rede.rede_restaurantes.repository;

import com.rede.rede_restaurantes.entity.ConsentimentoFidelidade;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Repositório responsável pelo acesso aos dados dos consentimentos
 * relacionados ao programa de fidelização.
 *
 * Herda do JpaRepository as operações básicas de consulta e persistência
 * da entidade ConsentimentoFidelidade.
 */
public interface ConsentimentoFidelidadeRepository extends JpaRepository<ConsentimentoFidelidade, Long> {

    /**
     * Busca o registro de consentimento de fidelidade de um usuário específico.
     *
     * @param usuarioId identificador do usuário relacionado ao consentimento.
     * @return Optional contendo o consentimento encontrado ou vazio caso não exista.
     */
    Optional<ConsentimentoFidelidade> findByUsuarioId(Long usuarioId);
}
