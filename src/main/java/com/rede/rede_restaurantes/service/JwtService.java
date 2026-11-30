
package com.rede.rede_restaurantes.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;

/**
 * Service responsável pelo gerenciamento dos tokens JWT.
 *
 * Realiza a geração de tokens para usuários autenticados,
 * a extração de informações armazenadas nos tokens
 * e a validação de sua autenticidade e prazo de validade.
 */
@Service
public class JwtService {

    // Chave criptográfica utilizada para assinar e verificar os tokens JWT.
    private final SecretKey secretKey;

    /**
     * Inicializa o serviço utilizando a chave secreta configurada
     * nas propriedades da aplicação.
     *
     * @param secret chave secreta codificada em Base64.
     */
    public JwtService(@Value("${app.jwt.secret}") String secret) {

        // Decodifica a chave Base64 e cria a chave criptográfica
        // utilizada na assinatura e validação dos tokens.
        this.secretKey = Keys.hmacShaKeyFor(
                Decoders.BASE64.decode(secret)
        );
    }

    /**
     * Gera um token JWT para o usuário informado.
     *
     * O token armazena o nome de usuário como identificador
     * e possui validade de uma hora a partir da geração.
     *
     * @param usuario dados do usuário autenticado.
     * @return token JWT assinado e pronto para utilização.
     */
    public String gerarToken(UserDetails usuario) {

        // Obtém o horário atual em milissegundos.
        long tempoAtual = System.currentTimeMillis();

        // Monta, assina e retorna o token JWT.
        return Jwts.builder()
                // Define o identificador do usuário no token.
                .subject(usuario.getUsername())

                // Registra a data e o horário de emissão do token.
                .issuedAt(new Date(tempoAtual))

                // Define a expiração do token para uma hora após sua emissão.
                .expiration(new Date(tempoAtual + 1000 * 60 * 60))

                // Assina o token utilizando a chave secreta configurada.
                .signWith(secretKey)

                // Finaliza a construção e gera o token no formato compacto.
                .compact();
    }

    /**
     * Extrai o e-mail ou nome de usuário armazenado no token JWT.
     *
     * Durante a leitura, verifica a assinatura do token
     * utilizando a chave secreta configurada.
     *
     * @param token token JWT que será analisado.
     * @return identificador do usuário armazenado no campo subject.
     * @throws JwtException caso o token seja inválido ou não possa ser analisado.
     */
    public String extrairEmail(String token) {

        // Analisa o token, verifica sua assinatura e recupera suas informações.
        Claims claims = Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();

        // Retorna o identificador do usuário armazenado no subject.
        return claims.getSubject();
    }

    /**
     * Verifica se um token pertence ao usuário informado
     * e se ainda está dentro do prazo de validade.
     *
     * @param token token JWT que será validado.
     * @param usuario dados do usuário que deve corresponder ao token.
     * @return true se o token for válido; caso contrário, false.
     */
    public boolean tokenValido(String token, UserDetails usuario) {

        try {
            // Recupera o identificador do usuário armazenado no token.
            String email = extrairEmail(token);

            // Confere se o identificador corresponde ao usuário informado
            // e se o token ainda não expirou.
            return email.equals(usuario.getUsername())
                    && !tokenExpirado(token);

        } catch (JwtException | IllegalArgumentException e) {
            // Considera inválidos os tokens que apresentarem erros
            // durante a leitura ou validação.
            return false;
        }
    }

    /**
     * Verifica se o token JWT ultrapassou sua data de expiração.
     *
     * @param token token JWT que será verificado.
     * @return true se o token estiver expirado; caso contrário, false.
     */
    private boolean tokenExpirado(String token) {

        // Recupera as informações armazenadas no token,
        // verificando sua assinatura.
        Claims claims = Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();

        // Compara a data de expiração com o horário atual.
        return claims.getExpiration().before(new Date());
    }
}
