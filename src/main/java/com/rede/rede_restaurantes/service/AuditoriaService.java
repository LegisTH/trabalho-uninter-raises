
package com.rede.rede_restaurantes.service;

import com.rede.rede_restaurantes.entity.Auditoria;
import com.rede.rede_restaurantes.repository.AuditoriaRepository;
import com.rede.rede_restaurantes.repository.UsuarioRepository;

import jakarta.persistence.EntityNotFoundException;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Service responsável pelas regras de negócio relacionadas à auditoria.
 *
 * Gerencia os registros das operações realizadas no sistema,
 * permitindo consultar e armazenar informações sobre as alterações.
 *
 * Todas as operações desta classe exigem perfil ADMIN.
 */
@Service
@PreAuthorize("hasRole('ADMIN')")
public class AuditoriaService {

    // Repositório responsável pelo acesso aos registros de auditoria.
    private final AuditoriaRepository auditoriaRepository;

    // Repositório utilizado para verificar a existência dos usuários.
    private final UsuarioRepository usuarioRepository;

    // Recebe os repositórios por injeção de dependência.
    public AuditoriaService(
            AuditoriaRepository auditoriaRepository,
            UsuarioRepository usuarioRepository) {

        this.auditoriaRepository = auditoriaRepository;
        this.usuarioRepository = usuarioRepository;
    }

    /**
     * Consulta todos os registros de auditoria armazenados.
     *
     * @return lista com todos os registros de auditoria.
     */
    public List<Auditoria> listarTodas() {
        return auditoriaRepository.findAll();
    }

    /**
     * Busca os registros de auditoria relacionados a um usuário.
     * Antes da consulta, verifica se o usuário existe no sistema.
     *
     * @param usuarioId identificador do usuário.
     * @return lista de registros de auditoria do usuário informado.
     * @throws EntityNotFoundException caso o usuário não seja encontrado.
     */
    public List<Auditoria> listarPorUsuario(Long usuarioId) {

        // Verifica se existe um usuário com o identificador informado.
        if (!usuarioRepository.existsById(usuarioId)) {
            throw new EntityNotFoundException("Usuário não encontrado");
        }

        return auditoriaRepository.findByUsuarioId(usuarioId);
    }

    /**
     * Busca registros de auditoria pelo tipo de entidade afetada.
     *
     * @param entidadeAfetada nome da entidade relacionada ao registro.
     * @return lista de registros correspondentes à entidade informada.
     */
    public List<Auditoria> listarPorEntidade(String entidadeAfetada) {
        return auditoriaRepository.findByEntidadeAfetada(entidadeAfetada);
    }

    /**
     * Salva um novo registro de auditoria.
     * Verifica se o usuário associado existe e define automaticamente
     * a data e o horário do registro antes de armazená-lo.
     *
     * @param auditoria dados do registro de auditoria.
     * @return registro de auditoria salvo no banco de dados.
     * @throws EntityNotFoundException caso o usuário informado não exista.
     */
    @Transactional
    public Auditoria salvar(Auditoria auditoria) {

        // Se houver um usuário associado, verifica se ele está cadastrado.
        if (auditoria.getUsuarioId() != null
                && !usuarioRepository.existsById(auditoria.getUsuarioId())) {
            throw new EntityNotFoundException("Usuário não encontrado");
        }

        // A data e o horário são definidos pelo próprio sistema.
        auditoria.setFeitoEm(LocalDateTime.now());

        return auditoriaRepository.save(auditoria);
    }
}
