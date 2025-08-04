package com.forumhub.forum.repository;

import com.forumhub.forum.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    // Método para verificar se email já existe
    boolean existsByEmail(String email);

    // Método para buscar usuário por email (útil para login depois)
    Usuario findByEmail(String email);
}