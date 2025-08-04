package com.forumhub.forum.controller;

import com.forumhub.forum.model.Usuario;
import com.forumhub.forum.repository.UsuarioRepository;
import com.forumhub.forum.service.JwtService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private JwtService jwtService;

    // POST /auth/cadastro - Cadastrar novo usuário
    @PostMapping("/cadastro")
    public ResponseEntity<?> cadastrar(@RequestBody Map<String, String> dadosCadastro) {
        try {
            System.out.println("=== CADASTRO DE USUÁRIO ===");
            System.out.println("Dados: " + dadosCadastro);

            // Validar dados
            String nome = dadosCadastro.get("nome");
            String email = dadosCadastro.get("email");
            String senha = dadosCadastro.get("senha");

            if (nome == null || email == null || senha == null) {
                return ResponseEntity.badRequest()
                        .body(Map.of("erro", "Nome, email e senha são obrigatórios"));
            }

            // Verificar se email já existe
            Usuario usuarioExistente = usuarioRepository.findByEmail(email);
            if (usuarioExistente != null) {
                return ResponseEntity.badRequest()
                        .body(Map.of("erro", "Email já cadastrado"));
            }

            // Criar novo usuário
            Usuario novoUsuario = new Usuario();
            novoUsuario.setNome(nome);
            novoUsuario.setEmail(email);
            novoUsuario.setSenha(senha); // Em produção, use BCrypt para criptografar!

            // Salvar no banco
            Usuario usuarioSalvo = usuarioRepository.save(novoUsuario);

            System.out.println("Usuário cadastrado: " + usuarioSalvo.getNome() + " (ID: " + usuarioSalvo.getId() + ")");

            return ResponseEntity.ok(Map.of(
                    "mensagem", "Usuário cadastrado com sucesso!",
                    "usuario", Map.of(
                            "id", usuarioSalvo.getId(),
                            "nome", usuarioSalvo.getNome(),
                            "email", usuarioSalvo.getEmail()
                    )
            ));

        } catch (Exception e) {
            System.out.println("ERRO no cadastro: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.badRequest()
                    .body(Map.of("erro", "Erro ao cadastrar: " + e.getMessage()));
        }
    }

    // POST /auth - Fazer login e receber token JWT
    @PostMapping
    public ResponseEntity<?> login(@RequestBody Map<String, String> dadosLogin) {
        try {
            System.out.println("=== LOGIN COM JWT ===");
            System.out.println("Dados: " + dadosLogin);

            // Pegar email e senha do JSON
            String email = dadosLogin.get("email");
            String senha = dadosLogin.get("senha");

            if (email == null || senha == null) {
                Map<String, String> erro = new HashMap<>();
                erro.put("erro", "Email e senha são obrigatórios");
                return ResponseEntity.badRequest().body(erro);
            }

            // Buscar usuário no banco pelo email
            Usuario usuario = usuarioRepository.findByEmail(email);

            // Verificar se usuário existe e senha está correta
            if (usuario != null && usuario.getSenha().equals(senha)) {
                // Gerar token JWT real
                String tokenJWT = jwtService.gerarToken(usuario.getId(), usuario.getEmail());

                System.out.println("Login OK! Token gerado: " + tokenJWT);

                // Criar resposta de sucesso com JWT
                Map<String, Object> resposta = new HashMap<>();
                resposta.put("token", tokenJWT); // TOKEN JWT REAL!
                resposta.put("tipo", "Bearer");
                resposta.put("usuario", Map.of(
                        "id", usuario.getId(),
                        "nome", usuario.getNome(),
                        "email", usuario.getEmail()
                ));

                return ResponseEntity.ok(resposta);
            }

            // Se chegou aqui, login é inválido
            System.out.println("Login inválido para: " + email);
            Map<String, String> erro = new HashMap<>();
            erro.put("erro", "Email ou senha incorretos");

            return ResponseEntity.status(401).body(erro);

        } catch (Exception e) {
            System.out.println("ERRO no login: " + e.getMessage());
            Map<String, String> erro = new HashMap<>();
            erro.put("erro", "Erro interno: " + e.getMessage());
            return ResponseEntity.badRequest().body(erro);
        }
    }

    // POST /auth/validar - Validar se token ainda é válido
    @PostMapping("/validar")
    public ResponseEntity<?> validarToken(@RequestHeader(value = "Authorization", required = false) String authHeader) {
        try {
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return ResponseEntity.status(401)
                        .body(Map.of("erro", "Token não fornecido"));
            }

            String token = authHeader.replace("Bearer ", "");

            if (!jwtService.validarToken(token)) {
                return ResponseEntity.status(401)
                        .body(Map.of("erro", "Token inválido ou expirado"));
            }

            // Extrair dados do token
            Long usuarioId = jwtService.extrairUsuarioId(token);
            String email = jwtService.extrairEmail(token);

            return ResponseEntity.ok(Map.of(
                    "valido", true,
                    "usuarioId", usuarioId,
                    "email", email,
                    "mensagem", "Token válido"
            ));

        } catch (Exception e) {
            return ResponseEntity.status(401)
                    .body(Map.of("erro", "Token inválido"));
        }
    }
}