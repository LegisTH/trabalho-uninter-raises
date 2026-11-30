
package com.rede.rede_restaurantes.repository;

import com.rede.rede_restaurantes.entity.Auditoria;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Repositório responsável pelo acesso aos registros de auditoria do sistema.
 *
 * Herda os métodos do JpaRepository para realizar operações de consulta,
 * inserção, atualização e exclusão dos registros de auditoria.
 */
public interface AuditoriaRepository extends JpaRepository<Auditoria, Long> {

    /**
     * Busca todos os registros de auditoria associados a um usuário específico.
     *
     * @param usuarioId identificador do usuário relacionado aos registros.
     * @return lista de registros de auditoria do usuário informado.
     */
    List<Auditoria> findByUsuarioId(Long usuarioId);

    /**
     * Busca registros de auditoria de acordo com a entidade afetada pela operação.
     *
     * @param entidadeAfetada nome da entidade que sofreu alguma alteração.
     * @return lista de registros relacionados à entidade informada.
     */
    List<Auditoria> findByEntidadeAfetada(String entidadeAfetada);
}
