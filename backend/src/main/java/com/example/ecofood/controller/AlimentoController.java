package com.example.ecofood.controller;

import com.example.ecofood.domain.Alimento;
import com.example.ecofood.service.AlimentoService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class AlimentoController {

    private final AlimentoService service;

    public AlimentoController(AlimentoService service) {
        this.service = service;
    }

    @GetMapping("/usuarios/{idUsuario}/alimentos")
    public List<Alimento> listar(@PathVariable Long idUsuario,
                                @RequestParam(required = false) String estado) {
        return service.listar(idUsuario, estado);
    }

    @PostMapping("/usuarios/{idUsuario}/alimentos")
    @ResponseStatus(HttpStatus.CREATED)
    public Alimento crear(@PathVariable Long idUsuario, @RequestBody Alimento alimento) {
        return service.crear(idUsuario, alimento);
    }

    @GetMapping("/alimentos/{id}")
    public Alimento obtener(@PathVariable Long id) {
        return service.obtener(id);
    }

    @PutMapping("/alimentos/{id}")
    public Alimento actualizar(@PathVariable Long id, @RequestBody Alimento alimento) {
        return service.actualizar(id, alimento);
    }

    @PatchMapping("/alimentos/{id}/consumido")
    public Alimento marcarConsumido(@PathVariable Long id) {
        return service.marcarConsumido(id);
    }

    @DeleteMapping("/alimentos/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        service.eliminar(id);
    }
}