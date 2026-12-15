package cl.duoc.vitairosm

import cl.duoc.vitairosm.model.UsuarioRol
import org.junit.Assert.*
import org.junit.Test

class UsuarioRolTest {
    @Test fun cadaRolMuestraPermisosDistintos() {
        assertTrue(UsuarioRol.USUARIO.puedeRegistrarAnimo)
        assertTrue(UsuarioRol.USUARIO.puedeUsarChat)
        assertFalse(UsuarioRol.ORIENTADOR.puedeRegistrarAnimo)
        assertTrue(UsuarioRol.ORIENTADOR.puedeUsarChat)
        assertFalse(UsuarioRol.PROFESIONAL.puedeUsarChat)
        assertTrue(UsuarioRol.PROFESIONAL.puedeVerProfesionales)
        assertTrue(UsuarioRol.PROFESIONAL.puedeAdministrarProfesionales)
        assertFalse(UsuarioRol.PROFESIONAL.puedeAdministrarCuentas)
        assertTrue(UsuarioRol.ORIENTADOR.puedeAdministrarCatalogo)
        assertFalse(UsuarioRol.ADMINISTRADOR.puedeAdministrarCatalogo)
        assertTrue(UsuarioRol.ADMINISTRADOR.puedeAdministrarCuentas)
        assertTrue(UsuarioRol.ADMINISTRADOR.puedeGestionarCitas)
        assertTrue(UsuarioRol.PROFESIONAL.puedeGestionarCitas)
        assertFalse(UsuarioRol.USUARIO.puedeGestionarCitas)
    }

    @Test fun rolDesconocidoSeTrataComoUsuarioBasico() {
        assertEquals(UsuarioRol.USUARIO, UsuarioRol.desde("INVALIDO"))
        UsuarioRol.entries.forEach { assertEquals(it, UsuarioRol.desde(it.name)) }
    }

    @Test fun invitadoSoloConsultaCatalogosYNoSePuedeAsignarComoCuenta() {
        assertFalse(UsuarioRol.INVITADO.puedeRegistrarAnimo)
        assertFalse(UsuarioRol.INVITADO.puedeUsarChat)
        assertTrue(UsuarioRol.INVITADO.puedeVerRecursos)
        assertTrue(UsuarioRol.INVITADO.puedeVerProfesionales)
        assertFalse(UsuarioRol.INVITADO.puedeAdministrarCatalogo)
        assertFalse(UsuarioRol.INVITADO.puedeAdministrarProfesionales)
        assertFalse(UsuarioRol.INVITADO.puedeAdministrarCuentas)
        assertFalse(UsuarioRol.INVITADO.puedeGestionarCitas)
        assertFalse(UsuarioRol.INVITADO in UsuarioRol.rolesAsignables)
    }
}
