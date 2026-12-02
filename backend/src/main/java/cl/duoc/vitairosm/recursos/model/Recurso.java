package cl.duoc.vitairosm.recursos.model;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "recursos")
public class Recurso {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 90)
    private String titulo;

    @Column(nullable = false, length = 500)
    private String descripcion;

    @Column(nullable = false, length = 40)
    private String categoria;

    @Column(nullable = false, length = 8)
    private String emoji;

    @Column(nullable = false, length = 30)
    private String duracion;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "recurso_pasos", joinColumns = @JoinColumn(name = "recurso_id"))
    @Column(name = "paso", nullable = false, length = 240)
    @OrderColumn(name = "posicion")
    private List<String> pasos = new ArrayList<>();

    protected Recurso() {}

    public Recurso(String titulo, String descripcion, String categoria, String emoji, String duracion, List<String> pasos) {
        actualizar(titulo, descripcion, categoria, emoji, duracion, pasos);
    }

    public void actualizar(String titulo, String descripcion, String categoria, String emoji, String duracion, List<String> pasos) {
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.categoria = categoria;
        this.emoji = emoji;
        this.duracion = duracion;
        this.pasos = new ArrayList<>(pasos);
    }

    public Long getId() { return id; }
    public String getTitulo() { return titulo; }
    public String getDescripcion() { return descripcion; }
    public String getCategoria() { return categoria; }
    public String getEmoji() { return emoji; }
    public String getDuracion() { return duracion; }
    public List<String> getPasos() { return List.copyOf(pasos); }
}
