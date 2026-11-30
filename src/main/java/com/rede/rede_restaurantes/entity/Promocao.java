
package com.rede.rede_restaurantes.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.AssertTrue;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Entidade responsável por representar as promoções
 * cadastradas e disponibilizadas pela rede de restaurantes.
 */
@Entity
@Table(name = "promocao")
@Getter
@Setter
@NoArgsConstructor
public class Promocao {

    // Identificador único da promoção.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Nome da promoção. Não pode ficar vazio.
    @NotBlank(message = "O nome da promoção é obrigatório")
    @Column(nullable = false)
    private String nome;

    // Descrição opcional com detalhes sobre a promoção.
    private String descricao;

    // Tipo de desconto aplicado: percentual ou valor fixo.
    @NotBlank(message = "O tipo de desconto é obrigatório")
    @Column(name = "tipo_desconto", nullable = false)
    private String tipoDesconto;

    // Valor do desconto definido para a promoção.
    @NotNull(message = "O valor do desconto é obrigatório")
    @DecimalMin(value = "0.01", message = "O valor do desconto deve ser maior que zero")
    @Column(name = "valor_desconto", nullable = false, precision = 10, scale = 2)
    private BigDecimal valorDesconto;

    // Data e horário a partir dos quais a promoção pode ser utilizada.
    @NotNull(message = "A data de início é obrigatória")
    @Column(name = "data_inicio", nullable = false)
    private LocalDateTime dataInicio;

    // Data e horário em que a promoção deixa de ser válida.
    @NotNull(message = "A data de fim é obrigatória")
    @Column(name = "data_fim", nullable = false)
    private LocalDateTime dataFim;

    // Indica se a promoção está ativa no sistema.
    // Por padrão, uma nova promoção é cadastrada como ativa.
    @NotNull(message = "O campo ativo é obrigatório")
    @Column(nullable = false)
    private Boolean ativo = true;

    /**
     * Verifica se o tipo de desconto informado é válido.
     * São aceitos apenas os valores PERCENTUAL ou FIXO.
     */
    @AssertTrue(message = "O tipo de desconto deve ser PERCENTUAL ou FIXO")
    public boolean isTipoDescontoValido() {
        return tipoDesconto == null
                || tipoDesconto.equals("PERCENTUAL")
                || tipoDesconto.equals("FIXO");
    }

    /**
     * Verifica se o período da promoção está correto.
     * A data de fim deve ser posterior à data de início.
     */
    @AssertTrue(message = "A data de fim deve ser posterior à data de início")
    public boolean isPeriodoValido() {
        return dataInicio == null
                || dataFim == null
                || dataFim.isAfter(dataInicio);
    }
}
