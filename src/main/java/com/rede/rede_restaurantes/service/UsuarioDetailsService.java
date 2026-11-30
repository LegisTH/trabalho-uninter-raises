
package com.rede.rede_restaurantes.service;

import com.rede.rede_restaurantes.entity.Usuario;
import com.rede.rede_restaurantes.entity.UsuarioPapel;
import com.rede.rede_restaurantes.repository.UsuarioRepository;
import com.rede.rede_restaurantes.repository.UsuarioPapelRepository;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.List;

/**
 * Service responsável por localizar usuários e fornecer seus dados
 * de autenticação ao Spring Security.
 *
 * Também carrega os papéis associados ao usuário para que o Spring Security
 * possa identificar suas permissões durante a autenticação e autorização.
 */
@Service
public class UsuarioDetailsService implements UserDetailsService {

    // Repositório responsável pela consulta dos dados dos usuários.
    private final UsuarioRepository usuarioRepository;

    // Repositório responsável pela consulta dos papéis associados aos usuários.
    private final UsuarioPapelRepository usuarioPapelRepository;

    /**
     * Inicializa o service com os repositórios necessários.
     *
     * @param usuarioRepository repositório de usuários.
     * @param usuarioPapelRepository repositório de associação entre usuários e papéis.
     */
    public UsuarioDetailsService(
            UsuarioRepository usuarioRepository,
            UsuarioPapelRepository usuarioPapelRepository) {
        this.usuarioRepository = usuarioRepository;
        this.usuarioPapelRepository = usuarioPapelRepository;
    }

    /**
     * Localiza um usuário pelo e-mail e carrega suas informações
     * de autenticação e seus papéis de acesso.
     *
     * Esse método é utilizado pelo Spring Security durante o processo
     * de autenticação.
     *
     * @param email e-mail utilizado como identificador de login.
     * @return objeto UserDetails com os dados necessários para autenticação.
     * @throws UsernameNotFoundException caso o usuário não seja encontrado.
     */
    @Override
    public UserDetails loadUserByUsername(String email)
            throws UsernameNotFoundException {

        // Busca o usuário pelo e-mail informado durante o login.
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException(
                        "Usuário não encontrado"));

        // Recupera todos os papéis vinculados ao usuário.
        List<UsuarioPapel> papeis =
                usuarioPapelRepository.findByUsuarioEmail(email);

        // Converte os papéis cadastrados em autoridades reconhecidas pelo Spring Security.
        // O prefixo ROLE_ identifica as funções utilizadas nas regras de autorização.
        List<SimpleGrantedAuthority> authorities = papeis.stream()
                .map(usuarioPapel -> new SimpleGrantedAuthority(
                        "ROLE_" + usuarioPapel.getPapel().getNome()))
                .toList();

        // Monta o objeto de usuário utilizado pelo Spring Security.
        return User.builder()
                // Define o e-mail como nome de usuário para autenticação.
                .username(usuario.getEmail())

                // Informa o hash da senha armazenada, utilizado na comparação durante o login.
                .password(usuario.getSenhaHash())

                // Desabilita a autenticação quando o usuário não está ativo.
                .disabled(!Boolean.TRUE.equals(usuario.getAtivo()))

                // Define os papéis e as autoridades disponíveis para o usuário.
                .authorities(authorities)
                .build();
    }
}
