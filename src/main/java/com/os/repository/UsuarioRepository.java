package com.os.repository;

import com.os.model.Usuario;
import com.os.model.Role;
import java.util.List;
import java.util.Optional;

public interface UsuarioRepository {
    Usuario salvar(Usuario usuario);
    Optional<Usuario> buscarPorId(Long id);
    Optional<Usuario> buscarPorEmail(String email);
    List<Usuario> buscarTodos();
    void excluirPorId(Long id);
    List<Usuario> buscarPorRole(Role role);
    List<Usuario> buscarAtivosPorRole(Role role);
}