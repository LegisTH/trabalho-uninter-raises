
package com.rede.rede_restaurantes.service;

import java.math.BigDecimal;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.rede.rede_restaurantes.dto.RespostaGateway;

/**
 * Service responsável por simular a comunicação com um gateway de pagamento.
 *
 * Realiza uma simulação de processamento de pagamento,
 * permitindo testar os cenários de aprovação e recusa
 * sem utilizar um serviço financeiro externo real.
 */
@Service
public class GatewayPagamentoService {

    /**
     * Processa uma tentativa de pagamento por meio do gateway simulado.
     *
     * O método de pagamento "RECUSADO" provoca uma resposta de recusa.
     * Qualquer outro método informado resulta em uma aprovação simulada.
     *
     * @param metodoPagamento método utilizado para realizar o pagamento.
     * @param valor valor da transação.
     * @return resposta contendo o resultado, o identificador externo
     *         e uma mensagem sobre o processamento.
     */
    public RespostaGateway processarPagamento(String metodoPagamento, BigDecimal valor) {

        // Simulação de recusa para permitir testar os dois cenários.
        // Quando o método informado for "RECUSADO", o pagamento será negado.
        boolean aprovado = !metodoPagamento.equalsIgnoreCase("RECUSADO");

        // Gera um identificador único para representar a transação no gateway.
        String identificadorExterno = "PG-" + UUID.randomUUID();

        // Retorna uma resposta simulando a aprovação do pagamento.
        if (aprovado) {
            return new RespostaGateway(
                    true,
                    identificadorExterno,
                    "APROVADO",
                    "Pagamento aprovado pelo gateway simulado");
        }

        // Retorna uma resposta simulando a recusa do pagamento.
        return new RespostaGateway(
                false,
                identificadorExterno,
                "RECUSADO",
                "Pagamento recusado pelo gateway simulado");
    }
}
