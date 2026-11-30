
package com.rede.rede_restaurantes.service;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Filtro responsável por autenticar as requisições utilizando tokens JWT.
 *
 * Intercepta as requisições HTTP, verifica a presença do cabeçalho
 * Authorization, extrai o token e valida sua autenticidade.
 * Quando o token é válido, registra a autenticação do usuário
 * no contexto de segurança do Spring.
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    // Serviço responsável por gerar, extrair e validar tokens JWT.
    private final JwtService jwtService;

    // Serviço responsável por carregar os dados e as permissões do usuário.
    private final UsuarioDetailsService usuarioDetailsService;

    // Recebe os serviços necessários por injeção de dependência.
    public JwtAuthenticationFilter(
            JwtService jwtService,
            UsuarioDetailsService usuarioDetailsService) {
        this.jwtService = jwtService;
        this.usuarioDetailsService = usuarioDetailsService;
    }

    /**
     * Executa a verificação do token JWT em cada requisição HTTP.
     *
     * Caso exista um token Bearer válido, autentica o usuário
     * e disponibiliza suas informações no contexto de segurança.
     *
     * @param request requisição HTTP recebida.
     * @param response resposta HTTP que será enviada.
     * @param filterChain cadeia de filtros de segurança a ser executada.
     * @throws ServletException caso ocorra um erro no processamento do filtro.
     * @throws IOException caso ocorra um erro de entrada ou saída.
     */
    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        // Recupera o cabeçalho Authorization enviado na requisição.
        final String authorizationHeader =
                request.getHeader("Authorization");

        // Registra informações de diagnóstico sobre a requisição.
        System.out.println("JWT - Requisição: " + request.getRequestURI());
        System.out.println("JWT - Cabeçalho Authorization presente: "
                  + (authorizationHeader != null));

        // Verifica se o cabeçalho existe e utiliza o padrão Bearer.
        // Caso contrário, permite que a requisição continue sem autenticação JWT.
        if (authorizationHeader == null
                || !authorizationHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        // Remove o prefixo "Bearer " para obter somente o token.
        String token = authorizationHeader.substring(7);

        try {
            // Extrai o e-mail do usuário armazenado no token.
            String email = jwtService.extrairEmail(token);

            // Continua a autenticação se o e-mail foi identificado
            // e ainda não existe um usuário autenticado no contexto.
            if (email != null
                    && SecurityContextHolder.getContext()
                            .getAuthentication() == null) {

                // Carrega os dados do usuário e suas permissões pelo e-mail.
                UserDetails usuario =
                        usuarioDetailsService.loadUserByUsername(email);

                // Verifica se o token é válido para o usuário carregado.
                if (jwtService.tokenValido(token, usuario)) {

                    // Cria o objeto de autenticação com os dados e as autoridades
                    // do usuário, sem armazenar uma senha nesta autenticação.
                    UsernamePasswordAuthenticationToken autenticacao =
                            new UsernamePasswordAuthenticationToken(
                                    usuario,
                                    null,
                                    usuario.getAuthorities()
                            );

                    // Associa à autenticação os detalhes da requisição HTTP.
                    autenticacao.setDetails(
                            new WebAuthenticationDetailsSource()
                                    .buildDetails(request)
                    );

                    // Registra o usuário autenticado no contexto de segurança
                    // para que os demais componentes possam identificar
                    // sua identidade e suas permissões.
                    SecurityContextHolder.getContext()
                            .setAuthentication(autenticacao);
                }
            }

        } catch (RuntimeException e) {
           // Registra informações sobre possíveis erros na leitura
           // ou validação do token JWT.
           System.out.println("JWT - Erro: "
             + e.getClass().getSimpleName()
             + " - " + e.getMessage());

           // Limpa o contexto para impedir que uma autenticação inválida
           // permaneça associada à requisição.
           SecurityContextHolder.clearContext();
        }

        // Continua a execução dos próximos filtros e do processamento HTTP.
        filterChain.doFilter(request, response);
    }
}
