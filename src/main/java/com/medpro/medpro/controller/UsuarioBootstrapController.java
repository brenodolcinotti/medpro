package com.medpro.medpro.controller;

import com.medpro.medpro.model.dto.DadosCadastroUsuarioBootstrap;
import com.medpro.medpro.model.entity.Usuario;
import com.medpro.medpro.repository.UsuarioRepository;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

/**
 * Cria apenas o primeiro usuário da instalação. Depois que existir um usuário,
 * a rota retorna 409 e não permite cadastros públicos adicionais.
 */
@RestController
@RequestMapping("/usuarios")
public class UsuarioBootstrapController {
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioBootstrapController(UsuarioRepository usuarioRepository,
                                      PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @PostMapping("/bootstrap")
    @Transactional
    public ResponseEntity<?> criarPrimeiroUsuario(
            @RequestBody @Valid DadosCadastroUsuarioBootstrap dados) {
        if (usuarioRepository.count() > 0) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(java.util.Map.of("mensagem",
                            "O acesso inicial já foi criado. Solicite uma conta a um administrador."));
        }

        String login = dados.login().trim().toLowerCase(java.util.Locale.ROOT);
        if (usuarioRepository.findByLogin(login).isPresent()) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(java.util.Map.of("mensagem", "Este e-mail já está cadastrado."));
        }

        Usuario usuario = new Usuario(null, login, passwordEncoder.encode(dados.senha()));
        usuarioRepository.save(usuario);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(java.util.Map.of("mensagem", "Acesso inicial criado. Faça login para continuar."));
    }
}
