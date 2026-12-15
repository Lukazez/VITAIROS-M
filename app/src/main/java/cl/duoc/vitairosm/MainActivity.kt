package cl.duoc.vitairosm

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import cl.duoc.vitairosm.viewmodel.AuthViewModelFactory
import cl.duoc.vitairosm.model.AppDatabase
import cl.duoc.vitairosm.model.UsuarioRol
import cl.duoc.vitairosm.model.ProfilePhotoRepository
import cl.duoc.vitairosm.ui.screens.ProfilePhotoCard
import cl.duoc.vitairosm.ui.screens.GestionUsuariosScreen
import cl.duoc.vitairosm.viewmodel.ProfilePhotoViewModel
import cl.duoc.vitairosm.ui.screens.ReminderCard
import cl.duoc.vitairosm.ui.screens.WelcomeScreen
import cl.duoc.vitairosm.ui.screens.AuthScreen
import cl.duoc.vitairosm.ui.screens.CheckInScreen
import cl.duoc.vitairosm.ui.screens.ChatScreen
import cl.duoc.vitairosm.ui.screens.HomeScreen
import cl.duoc.vitairosm.ui.screens.ProfesionalesScreen
import cl.duoc.vitairosm.ui.screens.RecursosScreen
import cl.duoc.vitairosm.ui.theme.VITAIROSMTheme
import cl.duoc.vitairosm.viewmodel.AuthViewModel
import cl.duoc.vitairosm.viewmodel.CheckInViewModel
import cl.duoc.vitairosm.viewmodel.HomeViewModel
import cl.duoc.vitairosm.viewmodel.ProfesionalesViewModel
import cl.duoc.vitairosm.viewmodel.RecursosViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            VITAIROSMTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavigation()
                }
            }
        }
    }
}

// se conecta todas las pantallas y definimos los caminos por donde navega el usuario
@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val context = LocalContext.current
    val db = AppDatabase.getInstance(context)
    val authViewModel: AuthViewModel = viewModel(factory = AuthViewModelFactory())
    val rolActual = UsuarioRol.desde(authViewModel.usuarioLogueado?.rol.orEmpty())

    // mapa de navegacion con animaciones suaves de entrada y salida
    NavHost(
        navController = navController,
        startDestination = "welcome",
        enterTransition = { fadeIn(animationSpec = tween(400)) },
        exitTransition = { fadeOut(animationSpec = tween(300)) },
        popEnterTransition = { fadeIn(animationSpec = tween(400)) },
        popExitTransition = { fadeOut(animationSpec = tween(300)) }
    ) {

        composable("welcome") {
            WelcomeScreen(
                onContinue = {
                    navController.navigate("auth") { popUpTo("welcome") { inclusive = true } }
                },
                onInvitado = {
                    authViewModel.iniciarComoInvitado()
                    navController.navigate("home") { popUpTo("welcome") { inclusive = true } }
                }
            )
        }

        // inicio de sesion
        composable("auth") {
            AuthScreen(
                viewModel = authViewModel,
                onLoginExitoso = {
                    navController.navigate("home") {
                        popUpTo("auth") { inclusive = true }
                    }
                }
            )
        }

        // pantalla principal o panel de control
        composable("home") {
            val usuarioId = authViewModel.usuarioLogueado?.id
            if (usuarioId == null) {
                LaunchedEffect(Unit) {
                    navController.navigate("auth") {
                        popUpTo(navController.graph.id) { inclusive = true }
                        launchSingleTop = true
                    }
                }
                return@composable
            }
            val homeViewModel: HomeViewModel = viewModel(
                key = "home_$usuarioId",
                factory = object : ViewModelProvider.Factory {
                    @Suppress("UNCHECKED_CAST")
                    override fun <T : ViewModel> create(modelClass: Class<T>): T {
                        return HomeViewModel(db.registroDao(), usuarioId) as T
                    }
                }
            )

            val historial by homeViewModel.historial.collectAsState()
            val profileViewModel: ProfilePhotoViewModel? = if (rolActual == UsuarioRol.INVITADO) null else viewModel(
                key = "profile_$usuarioId",
                factory = object : ViewModelProvider.Factory {
                    @Suppress("UNCHECKED_CAST")
                    override fun <T : ViewModel> create(modelClass: Class<T>): T =
                        ProfilePhotoViewModel(ProfilePhotoRepository(context.applicationContext), usuarioId) as T
                }
            )

            HomeScreen(
                nombreUsuario = authViewModel.usuarioLogueado?.nombre.orEmpty(),
                correoUsuario = authViewModel.usuarioLogueado?.correo.orEmpty(),
                rolUsuario = rolActual,
                fotoPerfil = profileViewModel?.let { model -> { ProfilePhotoCard(model) } },
                recordatorio = if (rolActual == UsuarioRol.INVITADO) null else { { ReminderCard() } },
                mensajeError = homeViewModel.mensajeError,
                borrando = homeViewModel.borrando,
                onVolver = {
                    authViewModel.cerrarSesion()
                    navController.navigate(if (rolActual == UsuarioRol.INVITADO) "welcome" else "auth") {
                        popUpTo("home") { inclusive = true }
                    }
                },
                onRegistrar = { navController.navigate("checkin") },
                onIrAlChat = { navController.navigate("chat") },
                onIrARecursos = { navController.navigate("recursos") },
                onIrAProfesionales = { navController.navigate("profesionales") },
                onIrACitas = { navController.navigate("profesionales") },
                historialRegistros = historial,
                onBorrarRegistro = { id -> homeViewModel.borrarRegistro(id) },
                onActualizarPerfil = authViewModel::actualizarPerfil,
                onAdministrarCuentas = { navController.navigate("usuarios") }
            )
        }

        // registrar el estado de animo
        composable("checkin") {
            if (!rolActual.puedeRegistrarAnimo) {
                LaunchedEffect(Unit) { navController.popBackStack() }
                return@composable
            }
            val usuarioId = authViewModel.usuarioLogueado?.id
            if (usuarioId == null) {
                LaunchedEffect(Unit) {
                    navController.navigate("auth") {
                        popUpTo(navController.graph.id) { inclusive = true }
                        launchSingleTop = true
                    }
                }
                return@composable
            }
            val checkInViewModel: CheckInViewModel = viewModel(
                key = "checkin_$usuarioId",
                factory = object : ViewModelProvider.Factory {
                    @Suppress("UNCHECKED_CAST")
                    override fun <T : ViewModel> create(modelClass: Class<T>): T {
                        return CheckInViewModel(db.registroDao(), usuarioId) as T
                    }
                }
            )

            CheckInScreen(
                viewModel = checkInViewModel,
                onVolver = { navController.popBackStack() }
            )
        }

        // bloque del chat de orientacion
        composable("chat") {
            if (!rolActual.puedeUsarChat) {
                LaunchedEffect(Unit) { navController.popBackStack() }
                return@composable
            }
            ChatScreen(
                onVolver = { navController.popBackStack() }
            )
        }

        // biblioteca de recursos y consejos
        composable("recursos") {
            if (!rolActual.puedeVerRecursos) {
                LaunchedEffect(Unit) { navController.popBackStack() }
                return@composable
            }
            val recursosViewModel: RecursosViewModel = viewModel(
                factory = object : ViewModelProvider.Factory {
                    @Suppress("UNCHECKED_CAST")
                    override fun <T : ViewModel> create(modelClass: Class<T>): T = RecursosViewModel() as T
                }
            )
            RecursosScreen(
                viewModel = recursosViewModel,
                puedeAdministrarCatalogo = rolActual.puedeAdministrarCatalogo,
                onVolver = { navController.popBackStack() }
            )
        }

        // catalogo de profesionales
        composable("profesionales") {
            if (!rolActual.puedeVerProfesionales) {
                LaunchedEffect(Unit) { navController.popBackStack() }
                return@composable
            }
            val profesionalesViewModel: ProfesionalesViewModel = viewModel(
                factory = object : ViewModelProvider.Factory {
                    @Suppress("UNCHECKED_CAST")
                    override fun <T : ViewModel> create(modelClass: Class<T>): T = ProfesionalesViewModel() as T
                }
            )
            val todasLasCitas by profesionalesViewModel.citas.collectAsState()
            val usuarioActual = authViewModel.usuarioLogueado
            val usuarioIdParaCitas = if (rolActual.puedeGestionarCitas) null else usuarioActual?.id
            val citasGuardadas = if (rolActual.puedeGestionarCitas) todasLasCitas else {
                todasLasCitas.filter { it.usuarioId == usuarioActual?.id }
            }
            val profesionales by profesionalesViewModel.profesionales.collectAsState()
            val cargandoProfesionales = profesionalesViewModel.cargandoCatalogo
            val errorProfesionales = profesionalesViewModel.errorCatalogo

            LaunchedEffect(profesionalesViewModel) {
                profesionalesViewModel.cargarProfesionales()
                profesionalesViewModel.cargarCitas(usuarioIdParaCitas)
            }

            ProfesionalesScreen(
                onVolver = { navController.popBackStack() },
                listaProfesionales = profesionales,
                cargandoProfesionales = cargandoProfesionales,
                errorProfesionales = errorProfesionales,
                onActualizarProfesionales = profesionalesViewModel::cargarProfesionales,
                onActualizarCitas = { profesionalesViewModel.cargarCitas(usuarioIdParaCitas) },
                errorCitas = profesionalesViewModel.errorCitas,
                mensajeCitas = profesionalesViewModel.mensajeCitas,
                cargandoCitas = profesionalesViewModel.cargandoCitas,
                guardandoCita = profesionalesViewModel.guardandoCita,
                citasGuardadas = citasGuardadas,
                onAgendarCita = { nuevaCita ->
                    val usuario = authViewModel.usuarioLogueado
                    profesionalesViewModel.agendarCita(nuevaCita.copy(
                        usuarioId = usuario?.id,
                        usuarioNombre = usuario?.nombre.orEmpty(),
                        usuarioCorreo = usuario?.correo.orEmpty(),
                        profesionalId = nuevaCita.profesionalId
                    ))
                },
                onCancelarCita = { cita -> profesionalesViewModel.eliminarCita(cita) },
                puedeAdministrarProfesionales = rolActual.puedeAdministrarProfesionales,
                puedeAgendarCitas = rolActual == UsuarioRol.USUARIO,
                puedeGestionarCitas = rolActual.puedeGestionarCitas,
                guardandoCatalogo = profesionalesViewModel.guardandoCatalogo,
                onGuardarProfesional = profesionalesViewModel::guardarProfesional,
                onEliminarProfesional = profesionalesViewModel::eliminarProfesional
            )
        }

        composable("usuarios") {
            val administradorId = authViewModel.usuarioLogueado?.id
            if (!rolActual.puedeAdministrarCuentas || administradorId == null) {
                LaunchedEffect(Unit) { navController.popBackStack() }
                return@composable
            }
            val usuarios = authViewModel.cuentas
            LaunchedEffect(administradorId) { authViewModel.cargarCuentas() }
            val scope = rememberCoroutineScope()
            GestionUsuariosScreen(
                usuarios = usuarios,
                administradorId = administradorId,
                onVolver = { navController.popBackStack() },
                onActualizar = authViewModel::cargarCuentas,
                onCambiarRol = { id, rol -> scope.launch { authViewModel.cambiarRolUsuario(id, rol) } },
                onEliminarCuenta = { id -> scope.launch { authViewModel.eliminarCuentaUsuario(id) } }
            )
        }
    }
}
