package cl.duoc.vitairosm.profesionales.model;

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
@Table(name = "profesionales")
public class Profesional {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 90)
    private String nombre;

    @Column(nullable = false, length = 100)
    private String especialidad;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "profesional_horarios", joinColumns = @JoinColumn(name = "profesional_id"))
    @Column(name = "hora", nullable = false, length = 5)
    @OrderColumn(name = "posicion")
    private List<String> horarios = new ArrayList<>();

    protected Profesional() {}

    public Profesional(String nombre, String especialidad, List<String> horarios) {
        actualizar(nombre, especialidad, horarios);
    }

    public void actualizar(String nombre, String especialidad, List<String> horarios) {
        this.nombre = nombre.trim();
        this.especialidad = especialidad.trim();
        this.horarios = new ArrayList<>(horarios);
    }

    public Long getId() { return id; }
    public String getNombre() { return nombre; }
    public String getEspecialidad() { return especialidad; }
    public List<String> getHorarios() { return List.copyOf(horarios); }
}
