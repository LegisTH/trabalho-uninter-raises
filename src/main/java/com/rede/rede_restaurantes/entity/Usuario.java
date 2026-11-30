
package com.rede.rede_restaurantes.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Entidade responsável por representar os usuários cadastrados
 * no sistema da rede de restaurantes.
 */
@Entity
@Table(name = "usuario")
@Getter
@Setter
@NoArgsConstructor
public class Usuario {

    // Identificador único do usuário no banco de dados.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Identifica a unidade à qual o usuário está vinculado, quando houver.
    @Column(name = "unidade_id")
    private Long unidadeId;

    // Nome completo do usuário. Não pode ficar vazio.
    @NotBlank(message = "O nome do usuário é obrigatório")
    @Column(nullable = false)
    private String nome;

    // E-mail utilizado para identificar o usuário no sistema.
    // Deve possuir formato válido e não pode se repetir.
    @NotBlank(message = "O e-mail do usuário é obrigatório")
    @Email(message = "O e-mail informado é inválido")
    @Column(nullable = false, unique = true)
    private String email;

    // Armazena o hash da senha do usuário.
    // A senha recebida na requisição pode ser escrita neste campo,
    // mas seu conteúdo não é incluído nas respostas JSON.
    @JsonProperty(value = "senha", access = JsonProperty.Access.WRITE_ONLY)
    @Column(name = "senha_hash", nullable = false)
    private String senhaHash;

    // Indica se o usuário está ativo e pode acessar o sistema.
    // Por padrão, um novo usuário é cadastrado como ativo.
    @NotNull(message = "O status do usuário é obrigatório")
    @Column(nullable = false)
    private Boolean ativo = true;

    // Data e horário em que o cadastro do usuário foi criado.
    @Column(name = "data_criacao", nullable = false)
    private LocalDateTime dataCriacao;

    /**
     * Executado automaticamente antes de inserir um novo usuário.
     * Define a data e o horário atuais caso ainda não tenham sido informados.
     */
    @PrePersist
    public void prePersist() {
        if (dataCriacao == null) {
            dataCriacao = LocalDateTime.now();
        }
    }
}
