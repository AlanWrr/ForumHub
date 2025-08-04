package com.forumhub.forum.repository;

import com.forumhub.forum.model.Topico;
import com.forumhub.forum.model.Usuario;
import com.forumhub.forum.model.Curso;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TopicoRepository extends JpaRepository<Topico, Long> {

    // Buscar tópicos por autor
    List<Topico> findByAutor(Usuario autor);

    // Buscar tópicos por curso
    List<Topico> findByCurso(Curso curso);

    // Buscar tópicos por título contendo
    List<Topico> findByTituloContainingIgnoreCase(String titulo);

    // Buscar tópicos por status
    @Query("SELECT t FROM Topico t WHERE t.status = :status")
    List<Topico> findByStatus(String status);

    // Verificar se já existe tópico com mesmo título e mensagem (evitar duplicatas)
    boolean existsByTituloAndMensagem(String titulo, String mensagem);

    // Buscar tópicos ordenados por data de criação (mais recentes primeiro)
    @Query("SELECT t FROM Topico t ORDER BY t.dataCriacao DESC")
    List<Topico> findAllOrderByDataCriacaoDesc();

    // Buscar tópicos por curso ordenados por data
    @Query("SELECT t FROM Topico t WHERE t.curso = :curso ORDER BY t.dataCriacao DESC")
    List<Topico> findByCursoOrderByDataCriacaoDesc(Curso curso);
}