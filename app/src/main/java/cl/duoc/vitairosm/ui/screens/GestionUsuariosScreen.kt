package cl.duoc.vitairosm.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cl.duoc.vitairosm.model.UsuarioResumen
import cl.duoc.vitairosm.model.UsuarioRol

@Composable
fun GestionUsuariosScreen(
    usuarios: List<UsuarioResumen>,
    administradorId: Int,
    onVolver: () -> Unit,
    onActualizar: () -> Unit,
    onCambiarRol: (Int, UsuarioRol) -> Unit,
    onEliminarCuenta: (Int) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Administrar cuentas", fontWeight = FontWeight.Bold)
        Text("Cambia roles o elimina cuentas. La cuenta que está administrando no se puede modificar ni borrar.")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = onVolver) { Text("Volver") }
            Button(onClick = onActualizar) { Text("Actualizar lista") }
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(usuarios, key = { it.id }) { usuario ->
                var abierto by remember { mutableStateOf(false) }
                var confirmarEliminar by remember { mutableStateOf(false) }
                if (confirmarEliminar) {
                    AlertDialog(
                        onDismissRequest = { confirmarEliminar = false },
                        title = { Text("Eliminar cuenta") },
                        text = { Text("¿Quieres eliminar la cuenta de ${usuario.nombre} (${usuario.correo})? Esta acción no se puede deshacer.") },
                        confirmButton = {
                            TextButton(onClick = { onEliminarCuenta(usuario.id); confirmarEliminar = false }) {
                                Text("Eliminar")
                            }
                        },
                        dismissButton = { TextButton(onClick = { confirmarEliminar = false }) { Text("Cancelar") } }
                    )
                }
                Card(colors = CardDefaults.cardColors()) {
                    Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(usuario.nombre, fontWeight = FontWeight.SemiBold)
                        Text(usuario.correo)
                        Text("Rol actual: ${UsuarioRol.desde(usuario.rol).etiqueta}")
                        if (usuario.id == administradorId) {
                            Text("No puedes cambiar ni eliminar la cuenta que está administrando.")
                        } else {
                            Row {
                                OutlinedButton(onClick = { abierto = true }) { Text("Cambiar rol") }
                                DropdownMenu(expanded = abierto, onDismissRequest = { abierto = false }) {
                                    UsuarioRol.rolesAsignables.forEach { rol ->
                                        DropdownMenuItem(
                                            text = { Text(rol.etiqueta) },
                                            onClick = { onCambiarRol(usuario.id, rol); abierto = false }
                                        )
                                    }
                                }
                                TextButton(onClick = { confirmarEliminar = true }) {
                                    Text("Eliminar cuenta", color = androidx.compose.material3.MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
