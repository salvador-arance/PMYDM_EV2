package com.salvaarance.habitat.model;

import io.realm.RealmObject;
import io.realm.annotations.PrimaryKey;

import java.io.Serializable;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.Objects;

/**
 * Modelo de datos RealmObject que representa un inmueble (alquiler o compra) persistido en BBDD Realm.
 * Implementa Serializable para poder enviarse en Intents entre Actividades.
 */
public class Vivienda extends RealmObject {

    public static final String TIPO_ALQUILER = "Alquiler";
    public static final String TIPO_COMPRA = "Compra";
    @PrimaryKey
    private int id;
    private String titulo;
    private String tipoOperacion; // "Alquiler" o "Compra"
    private double precio;        // €/mes si es alquiler, € total si es compra
    private int habitaciones;
    private int m2;
    private String direccion;
    private String ciudad;
    private double latitud;
    private double longitud;
    private String telefono;
    private String email;
    private String descripcion;
    private int imagenDrawableId; // ID del recurso de imagen

    

    public Vivienda() {
    }

    public Vivienda(int id, String titulo, String tipoOperacion, double precio, int habitaciones, int m2,
                    String direccion, String ciudad, double latitud, double longitud,
                    String telefono, String email, String descripcion, int imagenDrawableId) {
        this.id = id;
        this.titulo = titulo;
        this.tipoOperacion = tipoOperacion;
        this.precio = precio;
        this.habitaciones = habitaciones;
        this.m2 = m2;
        this.direccion = direccion;
        this.ciudad = ciudad;
        this.latitud = latitud;
        this.longitud = longitud;
        this.telefono = telefono;
        this.email = email;
        this.descripcion = descripcion;
        this.imagenDrawableId = imagenDrawableId;
    }

    public Vivienda(int id, String titulo, String tipoOperacion, double precio, int habitaciones, int m2,
                    String direccion, String ciudad, String telefono, String email, String descripcion, int imagenDrawableId) {
        this(id, titulo, tipoOperacion, precio, habitaciones, m2, direccion, ciudad, 40.4168, -3.7038, telefono, email, descripcion, imagenDrawableId);
    }

    // Getters y Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getTipoOperacion() {
        return tipoOperacion;
    }

    public void setTipoOperacion(String tipoOperacion) {
        this.tipoOperacion = tipoOperacion;
    }

    public double getPrecio() {
        return precio;
    }

    public void setPrecio(double precio) {
        this.precio = precio;
    }

    public int getHabitaciones() {
        return habitaciones;
    }

    public void setHabitaciones(int habitaciones) {
        this.habitaciones = habitaciones;
    }

    public int getM2() {
        return m2;
    }

    public void setM2(int m2) {
        this.m2 = m2;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public String getCiudad() {
        return ciudad;
    }

    public void setCiudad(String ciudad) {
        this.ciudad = ciudad;
    }

    public double getLatitud() {
        return latitud;
    }

    public void setLatitud(double latitud) {
        this.latitud = latitud;
    }

    public double getLongitud() {
        return longitud;
    }

    public void setLongitud(double longitud) {
        this.longitud = longitud;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public int getImagenDrawableId() {
        return imagenDrawableId;
    }

    public void setImagenDrawableId(int imagenDrawableId) {
        this.imagenDrawableId = imagenDrawableId;
    }

    public String getPrecioFormateado() {
        String precioTexto = NumberFormat.getInstance(new Locale("es", "ES")).format(precio);
        if (esAlquiler()) {
            return precioTexto + " € / mes";
        } else {
            return precioTexto + "€";
        }
    }

    public boolean esAlquiler() {
        return TIPO_ALQUILER.equalsIgnoreCase(tipoOperacion);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Vivienda vivienda = (Vivienda) o;
        return id == vivienda.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}