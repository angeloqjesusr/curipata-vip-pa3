package com.curipatavip.app.service;

import com.curipatavip.app.dto.OrdenDTO;
import com.curipatavip.app.model.Cliente;
import com.curipatavip.app.model.OrdenTrabajo;
import com.curipatavip.app.model.Vehiculo;
import com.curipatavip.app.repository.ClienteRepository;
import com.curipatavip.app.repository.OrdenTrabajoRepository;
import com.curipatavip.app.repository.VehiculoRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class OrdenTrabajoService {

    private final OrdenTrabajoRepository ordenRepository;
    private final VehiculoRepository vehiculoRepository;
    private final ClienteRepository clienteRepository;

    public OrdenTrabajoService(OrdenTrabajoRepository ordenRepository,
                               VehiculoRepository vehiculoRepository,
                               ClienteRepository clienteRepository) {
        this.ordenRepository = ordenRepository;
        this.vehiculoRepository = vehiculoRepository;
        this.clienteRepository = clienteRepository;
    }

    // READ: Consulta paginada y cacheada en memoria (Spring Cache)
    @Cacheable(value = "ordenesCache", key = "#page + '-' + #size + '-' + (#estado ?: 'ALL') + '-' + (#placa ?: 'NONE')")
    @Transactional(readOnly = true)
    public Page<OrdenDTO> listarOrdenes(int page, int size, String estado, String placa) {
        return ordenRepository.buscarOrdenesOptimizadas(estado, placa, PageRequest.of(page, size));
    }

    @Transactional(readOnly = true)
    public OrdenDTO obtenerPorId(Integer id) {
        return ordenRepository.obtenerDetallePorId(id)
                .orElseThrow(() -> new RuntimeException("Orden no encontrada con ID: " + id));
    }

    // CREATE: Persistencia transaccional en las 3 tablas relacionadas e invalidación de caché
    @CacheEvict(value = "ordenesCache", allEntries = true)
    @Transactional
    public OrdenDTO crearOrden(OrdenDTO dto) {
        Cliente cliente = clienteRepository.findByDni(dto.getDni().trim())
                .orElseGet(Cliente::new);
        cliente.setDni(dto.getDni().trim());
        cliente.setNombreCompleto(dto.getNombreCompleto().trim());
        cliente.setTelefono(dto.getTelefono().trim());
        cliente.setEmail(dto.getEmail() != null ? dto.getEmail().trim() : "");
        cliente = clienteRepository.save(cliente);

        String placaNormalizada = dto.getPlaca().trim().toUpperCase();
        Vehiculo vehiculo = vehiculoRepository.findByPlacaIgnoreCase(placaNormalizada)
                .orElseGet(Vehiculo::new);
        vehiculo.setPlaca(placaNormalizada);
        vehiculo.setMarca(dto.getMarca().trim());
        vehiculo.setModelo(dto.getModelo().trim());
        vehiculo.setAnio(dto.getAnio() != null ? dto.getAnio() : 2024);
        vehiculo.setColor(dto.getColor() != null ? dto.getColor().trim() : "Negro");
        vehiculo.setCliente(cliente);
        vehiculo = vehiculoRepository.save(vehiculo);

        OrdenTrabajo orden = new OrdenTrabajo();
        orden.setCodigoOrden("ORD-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase());
        orden.setServicio(dto.getServicio().trim());
        orden.setCategoria(dto.getCategoria().trim().toUpperCase());
        orden.setPrecio(dto.getPrecio());
        orden.setEstado(dto.getEstado() != null ? dto.getEstado().trim().toUpperCase() : "PENDIENTE");
        orden.setFechaIngreso(LocalDateTime.now());
        orden.setObservaciones(dto.getObservaciones());
        orden.setVehiculo(vehiculo);

        OrdenTrabajo guardada = ordenRepository.save(orden);
        return ordenRepository.obtenerDetallePorId(guardada.getIdOrden()).orElseThrow();
    }

    // UPDATE: Actualiza orden, vehículo y cliente e invalida caché
    @CacheEvict(value = "ordenesCache", allEntries = true)
    @Transactional
    public OrdenDTO actualizarOrden(Integer id, OrdenDTO dto) {
        OrdenTrabajo orden = ordenRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Orden no encontrada con ID: " + id));

        Vehiculo vehiculo = orden.getVehiculo();
        Cliente cliente = vehiculo.getCliente();

        cliente.setDni(dto.getDni().trim());
        cliente.setNombreCompleto(dto.getNombreCompleto().trim());
        cliente.setTelefono(dto.getTelefono().trim());
        cliente.setEmail(dto.getEmail() != null ? dto.getEmail().trim() : "");
        clienteRepository.save(cliente);

        vehiculo.setPlaca(dto.getPlaca().trim().toUpperCase());
        vehiculo.setMarca(dto.getMarca().trim());
        vehiculo.setModelo(dto.getModelo().trim());
        vehiculo.setAnio(dto.getAnio());
        vehiculo.setColor(dto.getColor());
        vehiculoRepository.save(vehiculo);

        orden.setServicio(dto.getServicio().trim());
        orden.setCategoria(dto.getCategoria().trim().toUpperCase());
        orden.setPrecio(dto.getPrecio());
        orden.setEstado(dto.getEstado().trim().toUpperCase());
        orden.setObservaciones(dto.getObservaciones());
        ordenRepository.save(orden);

        return ordenRepository.obtenerDetallePorId(id).orElseThrow();
    }

    // DELETE: Elimina orden e invalida caché
    @CacheEvict(value = "ordenesCache", allEntries = true)
    @Transactional
    public void eliminarOrden(Integer id) {
        if (!ordenRepository.existsById(id)) {
            throw new RuntimeException("No existe la orden con ID: " + id);
        }
        ordenRepository.deleteById(id);
    }
}