package com.curipatavip.app.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class OrdenDTO {
    private Integer idOrden;
    private String codigoOrden;
    private String servicio;
    private String categoria;
    private BigDecimal precio;
    private String estado;
    private LocalDateTime fechaIngreso;
    private String observaciones;
    private String placa;
    private String marca;
    private String modelo;
    private Integer anio;
    private String color;
    private String dni;
    private String nombreCompleto;
    private String telefono;
    private String email;

    public OrdenDTO() {}

    public OrdenDTO(Integer idOrden, String codigoOrden, String servicio, String categoria,
                    BigDecimal precio, String estado, LocalDateTime fechaIngreso, String observaciones,
                    String placa, String marca, String modelo, Integer anio, String color,
                    String dni, String nombreCompleto, String telefono, String email) {
        this.idOrden = idOrden;
        this.codigoOrden = codigoOrden;
        this.servicio = servicio;
        this.categoria = categoria;
        this.precio = precio;
        this.estado = estado;
        this.fechaIngreso = fechaIngreso;
        this.observaciones = observaciones;
        this.placa = placa;
        this.marca = marca;
        this.modelo = modelo;
        this.anio = anio;
        this.color = color;
        this.dni = dni;
        this.nombreCompleto = nombreCompleto;
        this.telefono = telefono;
        this.email = email;
    }

    public Integer getIdOrden() { return idOrden; }
    public void setIdOrden(Integer idOrden) { this.idOrden = idOrden; }
    public String getCodigoOrden() { return codigoOrden; }
    public void setCodigoOrden(String codigoOrden) { this.codigoOrden = codigoOrden; }
    public String getServicio() { return servicio; }
    public void setServicio(String servicio) { this.servicio = servicio; }
    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }
    public BigDecimal getPrecio() { return precio; }
    public void setPrecio(BigDecimal precio) { this.precio = precio; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public LocalDateTime getFechaIngreso() { return fechaIngreso; }
    public void setFechaIngreso(LocalDateTime fechaIngreso) { this.fechaIngreso = fechaIngreso; }
    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String observaciones) { this.observaciones = observaciones; }
    public String getPlaca() { return placa; }
    public void setPlaca(String placa) { this.placa = placa; }
    public String getMarca() { return marca; }
    public void setMarca(String marca) { this.marca = marca; }
    public String getModelo() { return modelo; }
    public void setModelo(String modelo) { this.modelo = modelo; }
    public Integer getAnio() { return anio; }
    public void setAnio(Integer anio) { this.anio = anio; }
    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }
    public String getDni() { return dni; }
    public void setDni(String dni) { this.dni = dni; }
    public String getNombreCompleto() { return nombreCompleto; }
    public void setNombreCompleto(String nombreCompleto) { this.nombreCompleto = nombreCompleto; }
    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
}