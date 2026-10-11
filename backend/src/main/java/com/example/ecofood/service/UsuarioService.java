package com.example.ecofood.service;

import com.example.ecofood.domain.Usuario;
import com.example.ecofood.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class UsuarioService {

    private final UsuarioRepository repo;

    public UsuarioService(UsuarioRepository repo) {
        this.repo = repo;
    }

    public Usuario obtener(Long id) {
        return repo.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
    }

    public Usuario crear(Usuario datos) {
        validar(datos);
        if (repo.existsByCorreo(datos.getCorreo().trim())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un usuario con ese correo");
        }
        Usuario nuevo = new Usuario();
        copiar(datos, nuevo);
        return repo.save(nuevo);
    }

    public Usuario actualizar(Long id, Usuario datos) {
        Usuario existente = obtener(id);
        validar(datos);
        if (repo.existsByCorreoAndIdNot(datos.getCorreo().trim(), id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un usuario con ese correo");
        }
        copiar(datos, existente);
        return repo.save(existente);
    }

    private void copiar(Usuario origen, Usuario destino) {
        destino.setNombre(origen.getNombre().trim());
        destino.setCorreo(origen.getCorreo().trim());
        destino.setPreferenciaNotificaciones(
                origen.getPreferenciaNotificaciones() != null ? origen.getPreferenciaNotificaciones() : true);
    }

    private void validar(Usuario u) {
        if (u.getNombre() == null || u.getNombre().isBlank() || u.getNombre().trim().length() > 100) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El nombre es obligatorio (máx. 100 caracteres)");
        }
        if (u.getCorreo() == null || !u.getCorreo().trim().matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")
                || u.getCorreo().trim().length() > 100) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Correo inválido");
        }
    }
}