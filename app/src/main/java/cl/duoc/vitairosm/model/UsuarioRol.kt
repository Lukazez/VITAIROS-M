package cl.duoc.vitairosm.model

/** Roles de demostración guardados junto a cada cuenta local. */
enum class UsuarioRol(
    val etiqueta: String,
    val puedeRegistrarAnimo: Boolean,
    val puedeUsarChat: Boolean,
    val puedeVerRecursos: Boolean,
    val puedeVerProfesionales: Boolean,
    val puedeAdministrarCatalogo: Boolean,
    val puedeAdministrarProfesionales: Boolean,
    val puedeAdministrarCuentas: Boolean,
    val puedeGestionarCitas: Boolean
) {
    USUARIO("Usuario", true, true, true, true, false, false, false, false),
    ORIENTADOR("Orientador", false, true, true, false, true, false, false, false),
    PROFESIONAL("Profesional", false, false, false, true, false, true, false, true),
    ADMINISTRADOR("Administrador", false, false, false, true, false, true, true, true),
    INVITADO("Invitado", false, false, true, true, false, false, false, false);

    companion object {
        val rolesAsignables = entries.filter { it != INVITADO }
        fun desde(valor: String): UsuarioRol = entries.firstOrNull { it.name == valor } ?: USUARIO
    }
}
