
package com.rede.rede_restaurantes.service;

import com.rede.rede_restaurantes.dto.LoginRequest;
import com.rede.rede_restaurantes.dto.LoginResponse;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

/**
 * Service responsável por realizar a autenticação dos usuários.
 *
 * Recebe as credenciais de acesso, verifica se são válidas
 * e gera um token JWT para permitir o acesso aos recursos protegidos da API.
 */
@Service
public class AuthService {

    // Componente responsável por validar as credenciais do usuário.
    private final AuthenticationManager authenticationManager;

    // Serviço responsável pela geração dos tokens JWT.
    private final JwtService jwtService;

    // Recebe os componentes necessários por injeção de dependência.
    public AuthService(
            AuthenticationManager authenticationManager,
            JwtService jwtService) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    /**
     * Realiza o login de um usuário utilizando e-mail e senha.
     * Após validar as credenciais, gera um token JWT para autenticação.
     *
     * @param request dados de login contendo e-mail e senha.
     * @return resposta contendo o token JWT e o tipo de autenticação.
     */
    public LoginResponse login(LoginRequest request) {

        // Envia o e-mail e a senha para o Spring Security validar
        // as credenciais informadas pelo usuário.
        Authentication authentication =
                authenticationManager.authenticate(
                        new UsernamePasswordAuthenticationToken(
                                request.email(),
                                request.senha()
                        )
                );

        // Recupera os dados do usuário autenticado.
        UserDetails usuario = (UserDetails) authentication.getPrincipal();

        // Gera um token JWT utilizando as informações do usuário.
        String token = jwtService.gerarToken(usuario);

        // Retorna o token junto com o tipo de autenticação Bearer.
        return new LoginResponse(token, "Bearer");
    }
}
