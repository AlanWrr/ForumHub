package com.forumhub.forum.controller;

import com.forumhub.forum.model.Curso;
import com.forumhub.forum.repository.CursoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/cursos")
public class CursoController {

    @Autowired
    private CursoRepository cursoRepository;

    // POST - Cadastrar novo curso
    @PostMapping
    public ResponseEntity<?> cadastrarCurso(@RequestBody Curso curso) {
        try {
            // Verificar se curso já existe
            if (cursoRepository.existsByNome(curso.getNome())) {
                Map<String, String> erro = new HashMap<>();
                erro.put("erro", "Curso já cadastrado");
                erro.put("campo", "nome");
                erro.put("mensagem", "Já existe um curso com este nome");

                return ResponseEntity.badRequest().body(erro);
            }

            System.out.println(">>> Cadastrando curso: " + curso.getNome());

            // Criar curso com construtor personalizado
            Curso novoCurso = new Curso(curso.getNome(), curso.getDescricao(), curso.getCategoria());
            Curso cursoSalvo = cursoRepository.save(novoCurso);

            return ResponseEntity.status(HttpStatus.CREATED).body(cursoSalvo);

        } catch (DataIntegrityViolationException e) {
            Map<String, String> erro = new HashMap<>();
            erro.put("erro", "Curso já cadastrado");
            erro.put("mensagem", "Nome do curso deve ser único");

            return ResponseEntity.badRequest().body(erro);

        } catch (Exception e) {
            Map<String, String> erro = new HashMap<>();
            erro.put("erro", "Erro interno do servidor");
            erro.put("mensagem", e.getMessage());

            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(erro);
        }
    }

    // GET - Listar todos os cursos
    @GetMapping
    public ResponseEntity<List<Curso>> listarCursos() {
        List<Curso> cursos = cursoRepository.findAll();
        return ResponseEntity.ok(cursos);
    }

    // GET - Buscar curso por ID
    @GetMapping("/{id}")
    public ResponseEntity<?> buscarCursoPorId(@PathVariable Long id) {
        Optional<Curso> curso = cursoRepository.findById(id);

        if (curso.isPresent()) {
            return ResponseEntity.ok(curso.get());
        } else {
            Map<String, String> erro = new HashMap<>();
            erro.put("erro", "Curso não encontrado");
            erro.put("mensagem", "Não existe curso com ID: " + id);

            return ResponseEntity.notFound().build();
        }
    }

    // GET - Buscar cursos por categoria
    @GetMapping("/categoria/{categoria}")
    public ResponseEntity<List<Curso>> buscarCursosPorCategoria(@PathVariable String categoria) {
        List<Curso> cursos = cursoRepository.findByCategoria(categoria);
        return ResponseEntity.ok(cursos);
    }

    // PUT - Atualizar curso
    @PutMapping("/{id}")
    public ResponseEntity<?> atualizarCurso(@PathVariable Long id, @RequestBody Curso cursoAtualizado) {
        try {
            Optional<Curso> cursoExistente = cursoRepository.findById(id);

            if (!cursoExistente.isPresent()) {
                Map<String, String> erro = new HashMap<>();
                erro.put("erro", "Curso não encontrado");
                erro.put("mensagem", "Não existe curso com ID: " + id);

                return ResponseEntity.notFound().build();
            }

            Curso curso = cursoExistente.get();

            // Verificar se o novo nome já existe (apenas se está mudando o nome)
            if (!curso.getNome().equals(cursoAtualizado.getNome()) &&
                    cursoRepository.existsByNome(cursoAtualizado.getNome())) {

                Map<String, String> erro = new HashMap<>();
                erro.put("erro", "Nome já existe");
                erro.put("mensagem", "Já existe um curso com este nome");

                return ResponseEntity.badRequest().body(erro);
            }

            // Atualizar dados
            curso.setNome(cursoAtualizado.getNome());
            curso.setDescricao(cursoAtualizado.getDescricao());
            curso.setCategoria(cursoAtualizado.getCategoria());

            Curso cursoSalvo = cursoRepository.save(curso);
            return ResponseEntity.ok(cursoSalvo);

        } catch (Exception e) {
            Map<String, String> erro = new HashMap<>();
            erro.put("erro", "Erro interno do servidor");
            erro.put("mensagem", e.getMessage());

            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(erro);
        }
    }

    // DELETE - Deletar curso
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deletarCurso(@PathVariable Long id) {
        try {
            Optional<Curso> curso = cursoRepository.findById(id);

            if (!curso.isPresent()) {
                Map<String, String> erro = new HashMap<>();
                erro.put("erro", "Curso não encontrado");
                erro.put("mensagem", "Não existe curso com ID: " + id);

                return ResponseEntity.notFound().build();
            }

            cursoRepository.deleteById(id);

            Map<String, String> sucesso = new HashMap<>();
            sucesso.put("mensagem", "Curso deletado com sucesso");
            sucesso.put("id", id.toString());

            return ResponseEntity.ok(sucesso);

        } catch (Exception e) {
            Map<String, String> erro = new HashMap<>();
            erro.put("erro", "Erro ao deletar curso");
            erro.put("mensagem", e.getMessage());

            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(erro);
        }
    }
}