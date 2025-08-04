package com.forumhub.forum.controller;

import com.forumhub.forum.model.Usuario;
import com.forumhub.forum.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/usuarios")
public class UsuarioController {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @PostMapping
    public ResponseEntity<?> cadastrarUsuario(@RequestBody Usuario usuario) {
        try {
            // Verificar se email já existe antes de tentar salvar
            if (usuarioRepository.existsByEmail(usuario.getEmail())) {
                Map<String, String> erro = new HashMap<>();
                erro.put("erro", "Email já cadastrado");
                erro.put("campo", "email");
                erro.put("mensagem", "Este email já está sendo usado por outro usuário");

                return ResponseEntity.badRequest().body(erro);
            }

            System.out.println(">>> Chegou no método cadastrarUsuario!");
            System.out.println("Nome: " + usuario.getNome());
            System.out.println("Email: " + usuario.getEmail());

            // Salvar o usuário
            Usuario usuarioSalvo = usuarioRepository.save(usuario);

            // Retornar sucesso
            return ResponseEntity.status(HttpStatus.CREATED).body(usuarioSalvo);

        } catch (DataIntegrityViolationException e) {
            // Captura erro de violação de integridade (email duplicado)
            Map<String, String> erro = new HashMap<>();
            erro.put("erro", "Email já cadastrado");
            erro.put("mensagem", "Este email já está em uso por outro usuário");

            return ResponseEntity.badRequest().body(erro);

        } catch (Exception e) {
            // Captura outros erros
            Map<String, String> erro = new HashMap<>();
            erro.put("erro", "Erro interno do servidor");
            erro.put("mensagem", e.getMessage());

            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(erro);
        }
    }
}