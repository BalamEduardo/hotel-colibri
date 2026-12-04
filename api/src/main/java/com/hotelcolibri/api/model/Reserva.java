package com.hotelcolibri.api.model;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity 
@Table(name="reservas")
public class Reserva {
    

    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne (optional = false)
    @JoinColumn (name ="habitacion_Id", nullable= false)
    private Habitacion habitacion;

    //esperar a mafer para poder implementar el huesped con su id de la otra tabla
    //update ya quedo :)
    @ManyToOne (optional = false)
    @JoinColumn (name ="huesped", nullable =false)
    private Huesped huesped;


    @Column(name ="fecha_entrada",nullable= false)
    private LocalDate fechaEntrada;

    @Column(name = "fecha_salida", nullable = false)
    private LocalDate fechaSalida;

    @Column(name = "numer_huespedes", nullable = false)
    private Integer numeroHuespedes;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoReserva estado =EstadoReserva.PENDIENTE;

    @Column (name = "total_mxn", nullable=false, precision =10, scale=2)
    private BigDecimal totalMxn;

    @Column (name ="folio_pago")
    private String folio_pago;

    @Column (name= "moneda_pago")
    private String moneda_pago;

    @Column (name="monto_pagado", precision = 10, scale = 2)
    private BigDecimal montoPagado;

    @Column (name ="folio_factura")
    private String folioFactura;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Habitacion getHabitacion() {
        return habitacion;
    }

    public void setHabitacion(Habitacion habitacion) {
        this.habitacion = habitacion;
    }

    public Huesped getHuesped() {
        return huesped;
    }

    public void setHuesped(Huesped huesped) {
        this.huesped = huesped;
    }

    public LocalDate getFechaEntrada() {
        return fechaEntrada;
    }

    public void setFechaEntrada(LocalDate fechaEntrada) {
        this.fechaEntrada = fechaEntrada;
    }

    public LocalDate getFechaSalida() {
        return fechaSalida;
    }

    public void setFechaSalida(LocalDate fechaSalida) {
        this.fechaSalida = fechaSalida;
    }

    public Integer getNumeroHuespedes() {
        return numeroHuespedes;
    }

    public void setNumeroHuespedes(Integer numeroHuespedes) {
        this.numeroHuespedes = numeroHuespedes;
    }

    public EstadoReserva getEstado() {
        return estado;
    }

    public void setEstado(EstadoReserva estado) {
        this.estado = estado;
    }

    public BigDecimal getTotalMxn() {
        return totalMxn;
    }

    public void setTotalMxn(BigDecimal totalMxn) {
        this.totalMxn = totalMxn;
    }

    public String getFolio_pago() {
        return folio_pago;
    }

    public void setFolio_pago(String folio_pago) {
        this.folio_pago = folio_pago;
    }

    public String getMoneda_pago() {
        return moneda_pago;
    }

    public void setMoneda_pago(String moneda_pago) {
        this.moneda_pago = moneda_pago;
    }

    public BigDecimal getMontoPagado() {
        return montoPagado;
    }

    public void setMontoPagado(BigDecimal montoPagado) {
        this.montoPagado = montoPagado;
    }

    public String getFolioFactura() {
        return folioFactura;
    }

    public void setFolioFactura(String folioFactura) {
        this.folioFactura = folioFactura;
    }

    public Reserva(){
        
    }
    
}
