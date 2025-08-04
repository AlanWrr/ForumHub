package com.forumhub.forum.controller;

import com.forumhub.forum.model.Topico;
import com.forumhub.forum.model.Usuario;
import com.forumhub.forum.model.Curso;
import com.forumhub.forum.repository.TopicoRepository;
import com.forumhub.forum.repository.UsuarioRepository;
import com.forumhub.forum.repository.CursoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/topicos")
public class TopicoController {

    @Autowired
    private TopicoRepository topicoRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private CursoRepository cursoRepository;

    // Método para extrair ID do usuário do token (simulação simples)
    private Long extrairUsuarioIdDoToken(String token) {
        // TOKEN SIMPLES: sempre retorna usuário ID 1
        // Em JWT real, faria decode do token
        if ("Bearer bearer-token-19".equals(token)) {
            return 1L; // Usuário padrão
        }
        return null;
    }

    // GET /topicos - Listar todos os tópicos
    @GetMapping
    public ResponseEntity<List<Topico>> listarTopicos() {
        System.out.println("📋 DEBUG: Listando todos os tópicos");
        List<Topico> topicos = topicoRepository.findAll();
        System.out.println("📋 DEBUG: Encontrados " + topicos.size() + " tópicos");
        return ResponseEntity.ok(topicos);
    }

    // POST /topicos - Criar novo tópico COM TOKEN SIMPLES
    @PostMapping
    public ResponseEntity<?> criarTopico(@RequestBody Map<String, Object> dadosTopico,
                                         @RequestHeader(value = "Authorization", required = false) String authHeader) {
        System.out.println("🆕 DEBUG: Criando novo tópico");
        System.out.println("🆕 DEBUG: Dados recebidos: " + dadosTopico);
        System.out.println("🔑 DEBUG: Token recebido: " + authHeader);

        // Verificar token simples
        if (authHeader == null || !authHeader.equals("Bearer bearer-token-19")) {
            System.out.println("❌ DEBUG: Token inválido!");
            return ResponseEntity.status(401)
                    .body(Map.of("erro", "Token necessário: Bearer bearer-token-19"));
        }

        // Validar dados básicos
        if (dadosTopico == null) {
            return ResponseEntity.badRequest()
                    .body(Map.of("erro", "JSON não enviado"));
        }

        String titulo = dadosTopico.get("titulo") != null ?
                dadosTopico.get("titulo").toString() : null;
        String mensagem = dadosTopico.get("mensagem") != null ?
                dadosTopico.get("mensagem").toString() : null;

        if (titulo == null || mensagem == null) {
            return ResponseEntity.badRequest()
                    .body(Map.of("erro", "Título e mensagem são obrigatórios"));
        }

        // Extrair usuário do token
        Long usuarioId = extrairUsuarioIdDoToken(authHeader);
        Optional<Usuario> usuario = usuarioRepository.findById(usuarioId);
        if (usuario.isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("erro", "Usuário não encontrado"));
        }

        // Buscar curso padrão (ID 2)
        Optional<Curso> curso = cursoRepository.findById(2L);
        if (curso.isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("erro", "Curso padrão não encontrado"));
        }

        // Criar e salvar tópico
        Topico topico = new Topico(titulo, mensagem, usuario.get(), curso.get());
        Topico topicoSalvo = topicoRepository.save(topico);

        System.out.println("✅ DEBUG: Tópico criado! ID: " + topicoSalvo.getId() + " por usuário: " + usuario.get().getNome());
        return ResponseEntity.ok(topicoSalvo);
    }

    // GET /topicos/{id} - Buscar tópico por ID
    @GetMapping("/{id}")
    public ResponseEntity<?> buscarTopico(@PathVariable Long id) {
        System.out.println("🔍 DEBUG: Buscando tópico ID: " + id);
        Optional<Topico> topico = topicoRepository.findById(id);

        if (topico.isPresent()) {
            System.out.println("✅ DEBUG: Tópico encontrado!");
            return ResponseEntity.ok(topico.get());
        } else {
            System.out.println("❌ DEBUG: Tópico não encontrado!");
            return ResponseEntity.notFound().build();
        }
    }

    // PUT /topicos/{id} - Editar tópico (COM VERIFICAÇÃO DE AUTOR!)
    @PutMapping("/{id}")
    public ResponseEntity<?> atualizarTopico(@PathVariable Long id,
                                             @RequestBody Map<String, Object> dadosTopico,
                                             @RequestHeader(value = "Authorization", required = false) String authHeader) {

        System.out.println("✏️ DEBUG: Atualizando tópico ID: " + id);
        System.out.println("✏️ DEBUG: Dados recebidos: " + dadosTopico);
        System.out.println("🔑 DEBUG: Token recebido: " + authHeader);

        // Verificar token simples
        if (authHeader == null || !authHeader.equals("Bearer bearer-token-19")) {
            System.out.println("❌ DEBUG: Token inválido!");
            return ResponseEntity.status(401)
                    .body(Map.of("erro", "Token necessário: Bearer bearer-token-19"));
        }

        // Verificar se tópico existe
        Optional<Topico> topicoExistente = topicoRepository.findById(id);
        if (topicoExistente.isEmpty()) {
            System.out.println("❌ DEBUG: Tópico não encontrado!");
            return ResponseEntity.notFound().build();
        }

        Topico topico = topicoExistente.get();

        // VERIFICAÇÃO DE AUTOR - Só o autor pode editar!
        Long usuarioId = extrairUsuarioIdDoToken(authHeader);
        if (!topico.getAutor().getId().equals(usuarioId)) {
            System.out.println("🚫 DEBUG: Usuário " + usuarioId + " tentou editar tópico do usuário " + topico.getAutor().getId());
            return ResponseEntity.status(403)
                    .body(Map.of("erro", "Apenas o autor pode editar este tópico"));
        }

        System.out.println("✅ DEBUG: Autor verificado - pode editar!");

        // Atualizar campos
        if (dadosTopico.containsKey("titulo")) {
            topico.setTitulo(dadosTopico.get("titulo").toString());
            System.out.println("📝 DEBUG: Título atualizado");
        }
        if (dadosTopico.containsKey("mensagem")) {
            topico.setMensagem(dadosTopico.get("mensagem").toString());
            System.out.println("📝 DEBUG: Mensagem atualizada");
        }

        Topico topicoAtualizado = topicoRepository.save(topico);
        System.out.println("✅ DEBUG: Tópico atualizado com sucesso!");

        return ResponseEntity.ok(topicoAtualizado);
    }

    // DELETE /topicos/{id} - Deletar tópico (COM VERIFICAÇÃO DE AUTOR!)
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deletarTopico(@PathVariable Long id,
                                           @RequestHeader(value = "Authorization", required = false) String authHeader) {

        System.out.println("🗑️ DEBUG: Tentando deletar tópico ID: " + id);
        System.out.println("🔑 DEBUG: Token recebido: " + authHeader);

        // Verificar token simples
        if (authHeader == null || !authHeader.equals("Bearer bearer-token-19")) {
            System.out.println("❌ DEBUG: Token inválido!");
            return ResponseEntity.status(401)
                    .body(Map.of("erro", "Token necessário: Bearer bearer-token-19"));
        }

        // Verificar se tópico existe
        Optional<Topico> topicoExistente = topicoRepository.findById(id);
        if (topicoExistente.isEmpty()) {
            System.out.println("❌ DEBUG: Tópico ID " + id + " não encontrado!");
            return ResponseEntity.notFound().build();
        }

        Topico topico = topicoExistente.get();

        // VERIFICAÇÃO DE AUTOR
        Long usuarioId = extrairUsuarioIdDoToken(authHeader);
        if (!topico.getAutor().getId().equals(usuarioId)) {
            System.out.println("🚫 DEBUG: Usuário " + usuarioId + " tentou deletar tópico do usuário " + topico.getAutor().getId());
            return ResponseEntity.status(403)
                    .body(Map.of("erro", "Apenas o autor pode deletar este tópico"));
        }

        System.out.println("✅ DEBUG: Autor verificado - pode deletar!");

        topicoRepository.deleteById(id);
        System.out.println("✅ DEBUG: Tópico ID " + id + " deletado com sucesso!");

        return ResponseEntity.ok(Map.of("mensagem", "Tópico deletado com sucesso"));
    }
}