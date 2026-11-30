package com.curipatavip.app.controller;

import com.curipatavip.app.dto.OrdenDTO;
import com.curipatavip.app.service.OrdenTrabajoService;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/ordenes")
@CrossOrigin(origins = "*")
public class CuripataRestController {

    private final OrdenTrabajoService ordenService;

    public CuripataRestController(OrdenTrabajoService ordenService) {
        this.ordenService = ordenService;
    }

    @GetMapping
    public ResponseEntity listar(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String estado,
            @RequestParam(required = false) String placa) {

        long inicio = System.nanoTime();
        Page<OrdenDTO> resultado = ordenService.listarOrdenes(page, size, estado, placa);
        double duracionMs = (System.nanoTime() - inicio) / 1_000_000.0;

        Map<String, Object> response = new HashMap<>();
        response.put("ordenes", resultado.getContent());
        response.put("paginaActual", resultado.getNumber());
        response.put("totalPaginas", resultado.getTotalPages());
        response.put("totalRegistros", resultado.getTotalElements());
        response.put("tiempoConsultaMs", Math.round(duracionMs * 100.0) / 100.0);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrdenDTO> obtenerPorId(@PathVariable Integer id) {
        return ResponseEntity.ok(ordenService.obtenerPorId(id));
    }

    @PostMapping
    public ResponseEntity<OrdenDTO> crear(@RequestBody OrdenDTO dto) {
        return new ResponseEntity<>(ordenService.crearOrden(dto), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<OrdenDTO> actualizar(@PathVariable Integer id, @RequestBody OrdenDTO dto) {
        return ResponseEntity.ok(ordenService.actualizarOrden(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        ordenService.eliminarOrden(id);
        return ResponseEntity.noContent().build();
    }
}