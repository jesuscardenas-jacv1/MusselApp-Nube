package cl.aldemar.musselapp.ui.navegacion

import cl.aldemar.musselapp.BuildConfig
import cl.aldemar.musselapp.ui.splash.SplashScreen
import android.app.Activity
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.navigation.NavBackStackEntry
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.foundation.layout.Box
import cl.aldemar.musselapp.ui.muestra.AnimacionMuestraEnviada
import cl.aldemar.musselapp.MusselApplication
import cl.aldemar.musselapp.data.model.CatalogoCultivo
import cl.aldemar.musselapp.data.model.CentroCultivo
import cl.aldemar.musselapp.ui.muestra.ParametrosMuestra
import cl.aldemar.musselapp.ui.detalle.DetalleRoute
import cl.aldemar.musselapp.ui.historial.HistorialRoute
import cl.aldemar.musselapp.ui.login.LoginRoute
import cl.aldemar.musselapp.ui.login.LoginViewModel
import cl.aldemar.musselapp.ui.muestra.BorradorMuestraViewModel
import cl.aldemar.musselapp.ui.muestra.MuestraScreen
import cl.aldemar.musselapp.ui.muestra.VistaPreviaScreen
import cl.aldemar.musselapp.ui.principal.Destino
import cl.aldemar.musselapp.ui.principal.PrincipalRoute
import cl.aldemar.musselapp.ui.revision.RevisionRoute
import cl.aldemar.musselapp.ui.screens.CaptureScreen

/** Grafo de navegación de la app. */
// Transiciones suaves del flujo Muestra → Captura → Vista previa
private val entradaFlujo: AnimatedContentTransitionScope<NavBackStackEntry>.() -> EnterTransition = {
    slideInHorizontally(tween(380)) { it / 4 } + fadeIn(tween(380))
}
private val salidaFlujo: AnimatedContentTransitionScope<NavBackStackEntry>.() -> ExitTransition = {
    fadeOut(tween(220))
}
private val entradaAtras: AnimatedContentTransitionScope<NavBackStackEntry>.() -> EnterTransition = {
    fadeIn(tween(300))
}
private val salidaAtras: AnimatedContentTransitionScope<NavBackStackEntry>.() -> ExitTransition = {
    slideOutHorizontally(tween(320)) { it / 4 } + fadeOut(tween(300))
}

@Composable
fun MusselNavHost(
    navController: NavHostController = rememberNavController(),
    loginViewModel: LoginViewModel = viewModel(),
    borradorViewModel: BorradorMuestraViewModel = viewModel(),
) {
    val loginState by loginViewModel.uiState.collectAsStateWithLifecycle()
    val usuario = loginState.usuario
    val borrador by borradorViewModel.borrador.collectAsStateWithLifecycle()
    val guardandoMuestra by borradorViewModel.guardando.collectAsStateWithLifecycle()

    // La sesión decide entre Login y el resto de la app
    LaunchedEffect(usuario != null, loginState.transicionTerminada) {
        val rutaActual = navController.currentDestination?.route
        if (usuario != null && loginState.transicionTerminada && rutaActual == Rutas.LOGIN) {
            navController.navigate(Rutas.PRINCIPAL) {
                popUpTo(Rutas.LOGIN) { inclusive = true }
            }
        } else if (usuario == null && rutaActual != null && rutaActual != Rutas.LOGIN && rutaActual != Rutas.SPLASH) {
            // Una muestra a medio registrar no pasa al siguiente usuario (ni su foto queda guardada)
            borradorViewModel.descartar()
            navController.navigate(Rutas.LOGIN) {
                popUpTo(navController.graph.id) { inclusive = true }
            }
        }
    }

    // Íconos de la barra de estado siempre oscuros: todas las barras superiores son claras.
    // Se vuelve a fijar al cambiar de pantalla porque la cámara a pantalla completa oculta las barras.
    val rutaVisible = navController.currentBackStackEntryAsState().value?.destination?.route
    val view = LocalView.current
    if (!LocalInspectionMode.current) {
        SideEffect {
            rutaVisible // se relee en cada cambio de pantalla
            val window = (view.context as Activity).window
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = true
        }
    }

    fun volver() {
        navController.popBackStack()
    }

    // Cada muestra nueva parte de cero: si se abandonó un registro a medias, no quedan
    // conteo, talla, notas ni foto del intento anterior. Se limpia al ENTRAR al registro
    // (menú, botón principal o Recontar), no al volver atrás desde Captura, para no perder lo hecho.
    fun empezarMuestraNueva() {
        borradorViewModel.actualizarFoto(null) // borra la foto del intento abandonado
        borradorViewModel.limpiar()
    }

    // Menú inferior: funciona como pestañas sobre la Principal, sin apilar pantallas repetidas
    fun navegarDesdeMenu(destino: Destino) {
        if (destino == Destino.NUEVA_MUESTRA) empezarMuestraNueva()
        if (destino == Destino.MUESTRAS) {
            navController.popBackStack(Rutas.PRINCIPAL, inclusive = false)
        } else {
            navController.navigate(destino.ruta) {
                popUpTo(Rutas.PRINCIPAL)
                launchSingleTop = true
            }
        }
    }

    // Un aviso de revisión pidió ir al Historial
    val irAHistorial by cl.aldemar.musselapp.MusselApplication.contenedor.irAHistorial.collectAsStateWithLifecycle()
    LaunchedEffect(irAHistorial) {
        if (irAHistorial) {
            cl.aldemar.musselapp.MusselApplication.contenedor.irAHistorial.value = false
            if (usuario != null && navController.currentDestination?.route != Rutas.LOGIN) {
                navegarDesdeMenu(Destino.HISTORIAL)
            }
        }
    }

    NavHost(navController = navController, startDestination = Rutas.SPLASH) {

        composable(Rutas.SPLASH, exitTransition = { fadeOut(tween(300)) }) {
            SplashScreen(
                alTerminar = {
                    // Sin volver a la animación con el botón Atrás
                    navController.navigate(Rutas.LOGIN) {
                        popUpTo(Rutas.SPLASH) { inclusive = true }
                    }
                },
            )
        }

        composable(Rutas.LOGIN) {
            LoginRoute(viewModel = loginViewModel)
        }

        composable(Rutas.PRINCIPAL) {
            val sesion = usuario ?: return@composable
            PrincipalRoute(
                usuario = sesion,
                centro = loginState.centro,
                onCerrarSesion = loginViewModel::onCerrarSesion,
                onNavegar = ::navegarDesdeMenu,
                // Un doble toque rápido no apila dos Detalle iguales
                onVerMuestra = { id -> navController.navigate(Rutas.detalle(id)) { launchSingleTop = true } },
            )
        }

        // ── Registro de muestra (Jesús Cárdenas) ──────────────────────────
        composable(
            Rutas.MUESTRA,
            arguments = listOf(
                navArgument(Rutas.ARG_RECONTAR) {
                    type = NavType.LongType
                    defaultValue = Rutas.SIN_MUESTRA
                },
            ),
            enterTransition = entradaFlujo,
            exitTransition = salidaFlujo,
            popEnterTransition = entradaAtras,
            popExitTransition = salidaAtras,
        ) { entrada ->
            // Reconteo: se copia la ubicación de la muestra original para no volver a elegirla
            val recontarId = entrada.arguments?.getLong(Rutas.ARG_RECONTAR) ?: Rutas.SIN_MUESTRA
            val original = remember(recontarId) {
                if (recontarId == Rutas.SIN_MUESTRA) null
                else MusselApplication.contenedor.muestraRepository.muestras.value.find { it.id == recontarId }
            }
            MuestraScreen(
                centroInicial = loginState.centro,
                reconteo = original?.let { ParametrosMuestra(it.centroId, it.tren, it.linea, it.profundidadM) },
                codigoReconteo = original?.codigo,
                catalogoDe = { centroId -> MusselApplication.contenedor.catalogoRepository.observar(centroId) },
                onVolver = ::volver,
                onContinuar = { parametros ->
                    borradorViewModel.guardarParametros(parametros)
                    navController.navigate(Rutas.CAPTURA)
                },
            )
        }

        composable(
            Rutas.CAPTURA,
            enterTransition = entradaFlujo,
            exitTransition = salidaFlujo,
            popEnterTransition = entradaAtras,
            popExitTransition = salidaAtras,
        ) {
            CaptureScreen(
                // Al volver desde la Vista previa se ve la foto ya confirmada y se puede continuar
                fotoExistente = borrador.fotoRuta,
                onVolver = ::volver,
                onFotoLista = { ruta ->
                    borradorViewModel.guardarFoto(ruta)
                    navController.navigate(Rutas.VISTA_PREVIA)
                }
            )
        }

        composable(
            Rutas.VISTA_PREVIA,
            enterTransition = entradaFlujo,
            exitTransition = salidaFlujo,
            popEnterTransition = entradaAtras,
            popExitTransition = salidaAtras,
        ) {
            val context = LocalContext.current
            // La posición se lee al llegar aquí, para que esté lista al confirmar
            val ubicacion by borradorViewModel.ubicacion.collectAsStateWithLifecycle()
            LaunchedEffect(Unit) { borradorViewModel.buscarUbicacion() }
            // Trenes y líneas del centro de la muestra, para cuando el operario corrige la ubicación
            val centroBorrador = borrador.parametros?.centroId
            val catalogo by produceState(CatalogoCultivo.porDefecto, centroBorrador) {
                if (centroBorrador != null) {
                    MusselApplication.contenedor.catalogoRepository.observar(centroBorrador).collect { value = it }
                }
            }
            // Código de la muestra recién guardada: mientras no sea null se ve la animación de envío
            var codigoEnviado by remember { mutableStateOf<String?>(null) }
            var avisoEnviado by remember { mutableStateOf<String?>(null) }
            Box {
            VistaPreviaScreen(
                borrador = borrador,
                guardando = guardandoMuestra,
                ubicacion = ubicacion,
                catalogo = catalogo,
                onVolver = ::volver,
                onRepetirFoto = ::volver,
                onFotoCambiada = borradorViewModel::actualizarFoto,
                onParametrosCambiados = borradorViewModel::actualizarParametros,
                onObservacionCambiada = borradorViewModel::actualizarObservacion,
                onConteoCambiado = borradorViewModel::actualizarConteo,
                onTallaCambiada = borradorViewModel::actualizarTalla,
                onCholgasCambiadas = borradorViewModel::actualizarCholgas,
                onTramoCambiado = borradorViewModel::actualizarTramo,
                // Conteo automático (experimental): solo si el interruptor CONTEO_ML está prendido
                detector = if (BuildConfig.CONTEO_ML) MusselApplication.contenedor.detector else null,
                onConteoMlUsado = borradorViewModel::usarConteoMl,
                onConfirmar = {
                    // El guardado vive en el ViewModel; aquí solo se navega con el resultado
                    val operador = usuario ?: return@VistaPreviaScreen
                    // Si se guarda en otro centro, se dice dónde: no aparecerá en el resumen de la sesión
                    // (se calcula antes de guardar, porque al guardar el borrador se limpia)
                    val centroGuardado = borrador.parametros?.centroId
                    // (con la animación basta en el caso normal; el aviso queda solo para otro centro)
                    val mensaje = if (centroGuardado != null && centroGuardado != loginState.centro.id) {
                        val nombre = CentroCultivo.disponibles.find { it.id == centroGuardado }?.nombre ?: centroGuardado
                        "Muestra guardada en $nombre"
                    } else {
                        null
                    }
                    borradorViewModel.confirmar(
                        operador = operador,
                        alGuardar = { codigo ->
                            avisoEnviado = mensaje
                            codigoEnviado = codigo
                        },
                        alFallar = { motivo ->
                            Toast.makeText(context, motivo, Toast.LENGTH_LONG).show()
                        },
                    )
                },
            )
            codigoEnviado?.let { codigo ->
                AnimacionMuestraEnviada(
                    codigo = codigo,
                    alTerminar = {
                        avisoEnviado?.let { Toast.makeText(context, it, Toast.LENGTH_SHORT).show() }
                        navController.popBackStack(Rutas.PRINCIPAL, inclusive = false)
                    },
                )
            }
            }
        }

        // ── Consulta (Ramón Osorio) ───────────────────────────────────────
        composable(Rutas.HISTORIAL) {
            val sesion = usuario ?: return@composable
            HistorialRoute(
                usuario = sesion,
                centro = loginState.centro,
                onNavegar = ::navegarDesdeMenu,
                onVerMuestra = { id -> navController.navigate(Rutas.detalle(id)) { launchSingleTop = true } },
                // Recontar abre Nueva Muestra con la ubicación (centro, tren, línea, estrato) ya elegida
                onRecontar = { id ->
                    empezarMuestraNueva()
                    navController.navigate(Rutas.muestra(recontarId = id))
                },
                onCerrarSesion = loginViewModel::onCerrarSesion,
            )
        }

        // ── Detalle y revisión (Lucas Saldivia) ───────────────────────────
        composable(
            route = Rutas.DETALLE,
            arguments = listOf(navArgument(Rutas.ARG_MUESTRA_ID) { type = NavType.LongType }),
        ) { entrada ->
            val sesion = usuario ?: return@composable
            val muestraId = entrada.arguments?.getLong(Rutas.ARG_MUESTRA_ID) ?: 0L
            DetalleRoute(
                muestraId = muestraId,
                usuario = sesion,
                centro = loginState.centro,
                onVolver = ::volver,
                onCerrarSesion = loginViewModel::onCerrarSesion,
                // Abre Revisión con esta muestra seleccionada (antes abría la primera de la cola)
                onIrARevision = { id -> navController.navigate(Rutas.revision(id)) },
            )
        }

        composable(
            route = Rutas.REVISION,
            arguments = listOf(
                navArgument(Rutas.ARG_MUESTRA_ID) {
                    type = NavType.LongType
                    defaultValue = Rutas.SIN_MUESTRA
                },
            ),
        ) { entrada ->
            val sesion = usuario ?: return@composable
            val muestraId = entrada.arguments?.getLong(Rutas.ARG_MUESTRA_ID) ?: Rutas.SIN_MUESTRA
            RevisionRoute(
                usuario = sesion,
                muestraIdInicial = muestraId.takeIf { it != Rutas.SIN_MUESTRA },
                centro = loginState.centro,
                onVolver = ::volver,
                onNavegar = ::navegarDesdeMenu,
                onCerrarSesion = loginViewModel::onCerrarSesion,
            )
        }
    }
}
