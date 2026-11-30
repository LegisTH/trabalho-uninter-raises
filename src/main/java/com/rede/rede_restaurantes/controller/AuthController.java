
package com.rede.rede_restaurantes.controller;

import com.rede.rede_restaurantes.dto.LoginRequest;
import com.rede.rede_restaurantes.dto.LoginResponse;
import com.rede.rede_restaurantes.service.AuthService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controller responsável por disponibilizar os endpoints
 * relacionados à autenticação dos usuários.
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    // Serviço responsável por validar as credenciais e realizar o login.
    private final AuthService authService;

    // Recebe o serviço de autenticação por injeção de dependência.
    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    // Realiza a autenticação do usuário utilizando e-mail e senha.
    // @Valid verifica os dados recebidos antes de executar o login.
    // Retorna a resposta com os dados de autenticação.
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @Valid @RequestBody LoginRequest request) {

        return ResponseEntity.ok(authService.login(request));
    }
}
