package cl.duoc.vitairosm.profesionales.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "citas", uniqueConstraints = @UniqueConstraint(
        name = "uk_cita_profesional_fecha_hora",
        columnNames = {"profesional_id", "fecha", "hora"}
))
public class Cita {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "usuario_id", nullable = false)
    private Integer usuarioId;

    @Column(name = "usuario_nombre", nullable = false, length = 90)
    private String usuarioNombre;

    @Column(name = "usuario_correo", nullable = false, length = 150)
    private String usuarioCorreo;

    @Column(name = "profesional_id", nullable = false)
    private Long profesionalId;

    @Column(nullable = false, length = 90)
    private String profesional;

    @Column(nullable = false, length = 100)
    private String especialidad;

    @Column(nullable = false, length = 10)
    private String fecha;

    @Column(nullable = false, length = 5)
    private String hora;

    @Column(nullable = false, length = 300)
    private String motivo;

    @Column(nullable = false, length = 20)
    private String estado = "AGENDADA";

    protected Cita() {}

    public Cita(Integer usuarioId, String usuarioNombre, String usuarioCorreo,
                Long profesionalId, String profesional, String especialidad,
                String fecha, String hora, String motivo) {
        this.usuarioId = usuarioId;
        this.usuarioNombre = usuarioNombre.trim();
        this.usuarioCorreo = usuarioCorreo.trim().toLowerCase();
        this.profesionalId = profesionalId;
        this.profesional = profesional.trim();
        this.especialidad = especialidad.trim();
        this.fecha = fecha.trim();
        this.hora = hora.trim();
        this.motivo = motivo.trim();
    }

    public Long getId() { return id; }
    public Integer getUsuarioId() { return usuarioId; }
    public String getUsuarioNombre() { return usuarioNombre; }
    public String getUsuarioCorreo() { return usuarioCorreo; }
    public Long getProfesionalId() { return profesionalId; }
    public String getProfesional() { return profesional; }
    public String getEspecialidad() { return especialidad; }
    public String getFecha() { return fecha; }
    public String getHora() { return hora; }
    public String getMotivo() { return motivo; }
    public String getEstado() { return estado; }
}
