package com.grimorio.api.controller;

import com.grimorio.api.model.Usuario;
import com.grimorio.api.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    private final UsuarioRepository usuarioRepository;

    public AuthController(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @GetMapping
    public List<Usuario> listarUsuarios() {
        List<Usuario> usuarios = usuarioRepository.findAll();
        usuarios.forEach(u -> {
            u.setSenha(null);
            u.setRespostaSecreta(null);
        });
        return usuarios;
    }

    @DeleteMapping("/limpar-usuarios")
    public ResponseEntity<?> limparUsuarios() {
        usuarioRepository.deleteAll();
        return ResponseEntity.ok(Map.of("mensagem", "Todos os usuários foram removidos com sucesso."));
    }

    @PostMapping("/cadastrar")
    public ResponseEntity<?> cadastrar(@RequestBody Usuario novoUsuario) {
        if (novoUsuario.getLogin() == null || novoUsuario.getLogin().isBlank() ||
            novoUsuario.getSenha() == null || novoUsuario.getSenha().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("erro", "Preencha login e senha."));
        }

        String loginLimpo = novoUsuario.getLogin().trim().toLowerCase();
        if (usuarioRepository.findByLogin(loginLimpo).isPresent()) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("erro", "Este login já está em uso."));
        }

        novoUsuario.setLogin(loginLimpo);
        if (novoUsuario.getNome() == null || novoUsuario.getNome().isBlank()) {
            novoUsuario.setNome(novoUsuario.getLogin());
        }
        if (novoUsuario.getPapel() == null ||
            (!novoUsuario.getPapel().equals("MESTRE") && !novoUsuario.getPapel().equals("JOGADOR"))) {
            novoUsuario.setPapel("JOGADOR");
        }
        if (novoUsuario.getRespostaSecreta() != null) {
            novoUsuario.setRespostaSecreta(novoUsuario.getRespostaSecreta().trim().toLowerCase());
        }

        Usuario salvo = usuarioRepository.save(novoUsuario);
        salvo.setSenha(null);
        salvo.setRespostaSecreta(null);
        return ResponseEntity.ok(salvo);
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> credenciais) {
        String login = credenciais.getOrDefault("login", "").trim().toLowerCase();
        String senha = credenciais.getOrDefault("senha", "");

        Optional<Usuario> usuarioOpt = usuarioRepository.findByLogin(login);
        if (usuarioOpt.isEmpty() || !usuarioOpt.get().getSenha().equals(senha)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("erro", "Login ou senha inválidos."));
        }

        Usuario usuario = usuarioOpt.get();
        String papelEscolhido = credenciais.get("papel");
        if (papelEscolhido != null && (papelEscolhido.equals("MESTRE") || papelEscolhido.equals("JOGADOR"))) {
            usuario.setPapel(papelEscolhido);
            usuarioRepository.save(usuario);
        }

        usuario.setSenha(null);
        usuario.setRespostaSecreta(null);
        return ResponseEntity.ok(usuario);
    }

    @PutMapping("/perfil/{id}")
    public ResponseEntity<?> atualizarPerfil(@PathVariable Long id, @RequestBody Map<String, String> dados) {
        Optional<Usuario> usuarioOpt = usuarioRepository.findById(id);
        if (usuarioOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("erro", "Usuário não encontrado."));
        }

        Usuario usuario = usuarioOpt.get();

        if (dados.containsKey("nome") && dados.get("nome") != null && !dados.get("nome").isBlank()) {
            usuario.setNome(dados.get("nome").trim());
        }

        if (dados.containsKey("senha") && dados.get("senha") != null && !dados.get("senha").isBlank()) {
            usuario.setSenha(dados.get("senha"));
        }

        if (dados.containsKey("avatarUrl")) {
            usuario.setAvatarUrl(dados.get("avatarUrl"));
        }

        if (dados.containsKey("perguntaSecreta") && dados.get("perguntaSecreta") != null && !dados.get("perguntaSecreta").isBlank()) {
            usuario.setPerguntaSecreta(dados.get("perguntaSecreta").trim());
        }

        if (dados.containsKey("respostaSecreta") && dados.get("respostaSecreta") != null && !dados.get("respostaSecreta").isBlank()) {
            usuario.setRespostaSecreta(dados.get("respostaSecreta").trim().toLowerCase());
        }

        Usuario atualizado = usuarioRepository.save(usuario);
        atualizado.setSenha(null);
        atualizado.setRespostaSecreta(null);
        return ResponseEntity.ok(atualizado);
    }

    @GetMapping("/pergunta/{login}")
    public ResponseEntity<?> buscarPergunta(@PathVariable String login) {
        Optional<Usuario> usuarioOpt = usuarioRepository.findByLogin(login.trim().toLowerCase());
        if (usuarioOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("erro", "Login não encontrado."));
        }
        String pergunta = usuarioOpt.get().getPerguntaSecreta();
        if (pergunta == null || pergunta.isBlank()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("erro", "Esta conta não cadastrou pergunta secreta."));
        }
        return ResponseEntity.ok(Map.of("perguntaSecreta", pergunta));
    }

    @PostMapping("/redefinir-senha")
    public ResponseEntity<?> redefinirSenha(@RequestBody Map<String, String> dados) {
        String login = dados.getOrDefault("login", "").trim().toLowerCase();
        String resposta = dados.getOrDefault("respostaSecreta", "").trim().toLowerCase();
        String novaSenha = dados.getOrDefault("novaSenha", "");

        if (login.isBlank() || resposta.isBlank() || novaSenha.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("erro", "Preencha todos os campos."));
        }

        Optional<Usuario> usuarioOpt = usuarioRepository.findByLogin(login);
        if (usuarioOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("erro", "Usuário não encontrado."));
        }

        Usuario usuario = usuarioOpt.get();
        if (usuario.getRespostaSecreta() == null || !usuario.getRespostaSecreta().equals(resposta)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("erro", "Resposta secreta incorreta."));
        }

        usuario.setSenha(novaSenha);
        usuarioRepository.save(usuario);
        return ResponseEntity.ok(Map.of("mensagem", "Senha alterada com sucesso! Já pode entrar."));
    }
}