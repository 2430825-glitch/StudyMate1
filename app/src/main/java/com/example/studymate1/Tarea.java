package com.example.studymate1;

public class Tarea{
    private String id, titulo, descripcion, fechaLimite, userId, fechaCreacion;

    // Constructor vacío requerido por Firebase
    public Tarea() { }

    // Constructor completo
    public Tarea(String id, String titulo, String descripcion, String fechaLimite, String userId, String fechaCreacion) {
        this.id = id;
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.fechaLimite = fechaLimite;
        this.userId = userId;
        this.fechaCreacion = fechaCreacion;
    }

    // Getters
    public String getId() { return id; }
    public String getTitulo() { return titulo; }
    public String getDescripcion() { return descripcion; }
    public String getFechaLimite() { return fechaLimite; }
    public String getUserId() { return userId; }
    public String getFechaCreacion() { return fechaCreacion; }
}
