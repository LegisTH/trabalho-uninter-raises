
package com.rede.rede_restaurantes.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.FetchType;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Entidade responsável por relacionar os usuários aos seus papéis
 * e permitir o controle de permissões de acesso ao sistema.
 */
@Entity
@Table(name = "usuario_papel")
@IdClass(UsuarioPapelId.class)
public class UsuarioPapel {

    // Relacionamento com o usuário vinculado ao papel.
    // Faz parte da chave primária composta desta entidade.
    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "senhaHash"})
    private Usuario usuario;

    // Relacionamento com o papel atribuído ao usuário.
    // Também faz parte da chave primária composta.
    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "papel_id", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private Papel papel;

    // Construtor vazio utilizado pelo JPA.
    public UsuarioPapel() {
    }

    // Construtor para criar o vínculo entre um usuário e um papel.
    public UsuarioPapel(Usuario usuario, Papel papel) {
        this.usuario = usuario;
        this.papel = papel;
    }

    // Retorna o usuário relacionado ao papel.
    public Usuario getUsuario() {
        return usuario;
    }

    // Define o usuário relacionado ao papel.
    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    // Retorna o papel atribuído ao usuário.
    public Papel getPapel() {
        return papel;
    }

    // Define o papel atribuído ao usuário.
    public void setPapel(Papel papel) {
        this.papel = papel;
    }
}
