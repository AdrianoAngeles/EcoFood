package com.example.ecofood.service;

import com.example.ecofood.domain.Alimento;
import com.example.ecofood.repository.AlimentoRepository;
import com.example.ecofood.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class AlimentoService {

    private static final ZoneId ZONA = ZoneId.of("America/Lima");
    private static final int DIAS_POR_VENCER = 30;

    private final AlimentoRepository repo;
    private final UsuarioRepository usuarios;

    public AlimentoService(AlimentoRepository repo, UsuarioRepository usuarios) {
        this.repo = repo;
        this.usuarios = usuarios;
    }

    public List<Alimento> listar(Long idUsuario, String estado) {
        verificarUsuario(idUsuario);
        List<Alimento> lista = repo.findByIdUsuarioOrderByFechaVencimientoAsc(idUsuario);
        lista.forEach(a -> a.setEstado(calcularEstado(a)));
        if (estado != null && !estado.isBlank()) {
            String buscado = estado.trim().toLowerCase();
            lista = lista.stream().filter(a -> a.getEstado().equals(buscado)).toList();
        }
        return lista;
    }

    public Alimento obtener(Long id) {
        Alimento a = repo.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Alimento no encontrado"));
        a.setEstado(calcularEstado(a));
        return a;
    }

    public Alimento crear(Long idUsuario, Alimento datos) {
        verificarUsuario(idUsuario);
        validar(datos);
        Alimento nuevo = new Alimento();
        nuevo.setIdUsuario(idUsuario);
        copiar(datos, nuevo);
        nuevo.setEstado(calcularEstado(nuevo));
        return repo.save(nuevo);
    }

    public Alimento actualizar(Long id, Alimento datos) {
        Alimento existente = obtener(id);
        validar(datos);
        copiar(datos, existente);
        existente.setEstado(calcularEstado(existente));
        return repo.save(existente);
    }

    public Alimento marcarConsumido(Long id) {
        Alimento a = obtener(id);
        a.setEstado("consumido");
        return repo.save(a);
    }

    public void eliminar(Long id) {
        if (!repo.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Alimento no encontrado");
        }
        repo.deleteById(id);
    }

    private void verificarUsuario(Long idUsuario) {
        if (!usuarios.existsById(idUsuario)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado");
        }
    }

    private void copiar(Alimento origen, Alimento destino) {
        destino.setNombre(origen.getNombre().trim());
        destino.setCategoria(origen.getCategoria().trim());
        destino.setCantidad(origen.getCantidad() != null ? origen.getCantidad() : 1);
        destino.setFechaVencimiento(origen.getFechaVencimiento());
        destino.setNota(origen.getNota() == null ? null : origen.getNota().trim());
    }

    private String calcularEstado(Alimento a) {
        if ("consumido".equals(a.getEstado())) return "consumido";
        long dias = ChronoUnit.DAYS.between(LocalDate.now(ZONA), a.getFechaVencimiento());
        if (dias < 0) return "vencido";
        if (dias <= DIAS_POR_VENCER) return "proximo";
        return "vigente";
    }

    private void validar(Alimento a) {
        if (a.getNombre() == null || a.getNombre().isBlank() || a.getNombre().trim().length() > 100) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El nombre es obligatorio (máx. 100 caracteres)");
        }
        if (a.getCategoria() == null || a.getCategoria().isBlank() || a.getCategoria().trim().length() > 50) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La categoría es obligatoria (máx. 50 caracteres)");
        }
        if (a.getCantidad() != null && a.getCantidad() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La cantidad debe ser mayor que cero");
        }
        if (a.getFechaVencimiento() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La fecha de vencimiento es obligatoria (yyyy-MM-dd)");
        }
        if (a.getNota() != null && a.getNota().trim().length() > 255) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La nota admite máximo 255 caracteres");
        }
    }
}