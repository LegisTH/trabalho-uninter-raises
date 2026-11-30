
package com.rede.rede_restaurantes.entity;

import java.io.Serializable;
import java.util.Objects;

/**
 * Classe responsável por representar a chave primária composta
 * da entidade UsuarioPapel, formada pelo usuário e pelo papel.
 */
public class UsuarioPapelId implements Serializable {

    // Identificador do usuário que compõe a chave primária.
    private Long usuario;

    // Identificador do papel que compõe a chave primária.
    private Long papel;

    // Construtor vazio necessário para o funcionamento do JPA.
    public UsuarioPapelId() {
    }

    // Construtor que recebe os identificadores do usuário e do papel.
    public UsuarioPapelId(Long usuario, Long papel) {
        this.usuario = usuario;
        this.papel = papel;
    }

    /**
     * Compara duas chaves compostas para verificar
     * se possuem os mesmos identificadores de usuário e papel.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof UsuarioPapelId)) return false;

        UsuarioPapelId that = (UsuarioPapelId) o;

        return Objects.equals(usuario, that.usuario)
                && Objects.equals(papel, that.papel);
    }

    /**
     * Gera um código hash com base nos identificadores
     * do usuário e do papel.
     */
    @Override
    public int hashCode() {
        return Objects.hash(usuario, papel);
    }
}
