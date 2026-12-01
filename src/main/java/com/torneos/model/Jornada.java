package com.torneos.model;

import java.time.LocalDate;

public class Jornada {

    private int idJornada;
    private int idTorneo;
    private int numero;
    private LocalDate fecha;

    public Jornada(int idJornada, int idTorneo, int numero, LocalDate fecha) {
        this.idJornada = idJornada;
        this.idTorneo = idTorneo;
        this.numero = numero;
        this.fecha = fecha;
    }

    public int getIdJornada() {
        return idJornada;
    }

    public void setIdJornada(int idJornada) {
        this.idJornada = idJornada;
    }

    public int getIdTorneo() {
        return idTorneo;
    }

    public void setIdTorneo(int idTorneo) {
        this.idTorneo = idTorneo;
    }

    public int getNumero() {
        return numero;
    }

    public void setNumero(int numero) {
        this.numero = numero;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }
}