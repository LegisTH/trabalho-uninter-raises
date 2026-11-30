
package com.rede.rede_restaurantes.repository;

import com.rede.rede_restaurantes.entity.CarteiraPontuacao;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Repositório responsável pelo acesso aos dados das carteiras de pontuação
 * dos usuários no programa de fidelização.
 *
 * Herda do JpaRepository as operações básicas de persistência e consulta
 * da entidade CarteiraPontuacao.
 */
public interface CarteiraPontuacaoRepository extends JpaRepository<CarteiraPontuacao, Long> {

    /**
     * Busca a carteira de pontuação vinculada a um usuário específico.
     *
     * @param usuarioId identificador do usuário proprietário da carteira.
     * @return Optional contendo a carteira encontrada ou vazio caso não exista.
     */
    Optional<CarteiraPontuacao> findByUsuarioId(Long usuarioId);
}
