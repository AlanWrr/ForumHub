package com.forumhub.forum.repository;

import com.forumhub.forum.model.Curso;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CursoRepository extends JpaRepository<Curso, Long> {

    // Verificar se curso já existe por nome
    boolean existsByNome(String nome);

    // Buscar curso por nome
    Optional<Curso> findByNome(String nome);

    // Buscar cursos por categoria
    List<Curso> findByCategoria(String categoria);

    // Buscar cursos por nome contendo (busca parcial)
    @Query("SELECT c FROM Curso c WHERE c.nome LIKE %:nome%")
    List<Curso> findByNomeContaining(String nome);

    // Contar tópicos por curso
    @Query("SELECT c.id, COUNT(t) FROM Curso c LEFT JOIN c.topicos t GROUP BY c.id")
    List<Object[]> countTopicosPorCurso();
}