package com.example.studymate1v2;

public class Tarea {
    private String id, titulo, descripcion, fechaLimite, userId, fechaCreacion;
    private boolean completada; // ✅ NUEVO campo

    public Tarea() { }

    public Tarea(String id, String titulo, String descripcion, String fechaLimite, String userId, String fechaCreacion) {
        this.id = id;
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.fechaLimite = fechaLimite;
        this.userId = userId;
        this.fechaCreacion = fechaCreacion;
        this.completada = false; // por defecto
    }

    // Getters
    public String getId() { return id; }
    public String getTitulo() { return titulo; }
    public String getDescripcion() { return descripcion; }
    public String getFechaLimite() { return fechaLimite; }
    public String getUserId() { return userId; }
    public String getFechaCreacion() { return fechaCreacion; }
    public boolean isCompletada() { return completada; }

    // Setters (añade este para actualizar)
    public void setCompletada(boolean completada) { this.completada = completada; }
}
