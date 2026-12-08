package com.mednologyapps.tennisduels

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import kotlinx.coroutines.launch
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.compose.foundation.ScrollState
import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

internal val Ink = Color(0xFF1E1B4B)
internal val Purple = Color(0xFF7C3AED)
private val Violet = Color(0xFF8B5CF6)
private val Slate = Color(0xFF64748B)
private val Rose = Color(0xFFF43F5E)
private val Gold = Color(0xFFF59E0B)
private val Mint = Color(0xFF10B981)
private val Blue = Color(0xFF3B82F6)
private val Peach = Color(0xFFFFE8D6)
private val Pink = Color(0xFFFCE4EC)
private val Lilac = Color(0xFFEDE4FF)
private val Glass = Color.White.copy(alpha = .76f)
private val Brand = Brush.linearGradient(listOf(Purple, Violet))
private val Hero = Brush.linearGradient(listOf(Lilac, Pink.copy(alpha = .52f), Peach))
private val Nunito = FontFamily(
    Font(R.font.nunito_regular, FontWeight.Normal),
    Font(R.font.nunito_bold, FontWeight.Bold),
    Font(R.font.nunito_black, FontWeight.Black),
)

@Composable
private fun Label(
    value: String,
    size: Int = 14,
    color: Color = Ink,
    weight: FontWeight = FontWeight.Bold,
    modifier: Modifier = Modifier,
    lines: Int = Int.MAX_VALUE,
    align: TextAlign? = null,
) {
    Text(value, modifier = modifier, fontSize = size.sp, lineHeight = (size * 1.20).sp,
        fontFamily = Nunito, fontWeight = weight, color = color, maxLines = lines,
        textAlign = align, overflow = TextOverflow.Ellipsis)
}

@Composable
private fun Glyph(id: Int, size: Int = 20, color: Color = Purple) {
    Icon(painterResource(id), contentDescription = null, modifier = Modifier.size(size.dp), tint = color)
}

@Composable
private fun Logo() {
    Image(
        painter = painterResource(R.drawable.rivalia_lockup),
        contentDescription = stringResource(R.string.app_name),
        modifier = Modifier.size(width = 156.dp, height = 36.dp),
        contentScale = ContentScale.Fit,
    )
}

@Composable
private fun Sheet(
    modifier: Modifier = Modifier,
    gradient: Boolean = false,
    radius: Dp = 24.dp,
    content: @Composable BoxScope.() -> Unit,
) {
    val shape = RoundedCornerShape(radius)
    val surface = if (gradient) Modifier.background(Hero) else Modifier.background(Glass)
    Box(modifier.shadow(8.dp, shape, ambientColor = Purple.copy(alpha = .20f), spotColor = Purple.copy(alpha = .20f))
        .clip(shape).then(surface).border(1.dp, Color.White.copy(alpha = .85f), shape), content = content)
}

@Composable
private fun Primary(title: String, enabled: Boolean, action: () -> Unit) {
    Box(Modifier.fillMaxWidth().heightIn(min = 52.dp).shadow(if (enabled) 8.dp else 0.dp, RoundedCornerShape(16.dp))
        .clip(RoundedCornerShape(16.dp)).background(if (enabled) Brand else Brush.horizontalGradient(listOf(
            Purple.copy(alpha = .55f), Violet.copy(alpha = .55f)))).clickable(enabled = enabled, onClick = action),
        contentAlignment = Alignment.Center) {
        Label(title, 16, Color.White, FontWeight.Black, Modifier.padding(8.dp))
    }
}

@Composable
private fun Field(
    label: String,
    placeholder: String,
    value: String,
    onChange: (String) -> Unit,
    icon: Int,
    keyboard: KeyboardType = KeyboardType.Text,
) {
    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
        Label(label)
        BasicTextField(value, onChange, Modifier.fillMaxWidth().semantics { contentDescription = label },
            singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = keyboard),
            textStyle = TextStyle(color = Ink, fontFamily = Nunito, fontSize = 16.sp),
            visualTransformation = if (keyboard == KeyboardType.Password) PasswordVisualTransformation() else VisualTransformation.None,
            cursorBrush = SolidColor(Purple), decorationBox = { input ->
                Row(Modifier.fillMaxWidth().heightIn(min = 50.dp).shadow(3.dp, RoundedCornerShape(16.dp))
                    .background(Color.White, RoundedCornerShape(16.dp)).padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Glyph(icon, 18, Slate.copy(alpha = .70f))
                    Box(Modifier.weight(1f)) {
                        if (value.isEmpty()) Label(placeholder, 16, Slate.copy(alpha = .58f), FontWeight.Normal)
                        input()
                    }
                }
            })
    }
}

@Composable
internal fun TennisDuelsScreen(session: SessionModel) {
    Box(Modifier.fillMaxSize().background(Color(0xFFF4EFFE))) {
        Canvas(Modifier.matchParentSize()) {
            drawRect(Brush.radialGradient(listOf(Lilac, Color.Transparent), Offset.Zero, size.width))
            drawRect(Brush.radialGradient(listOf(Pink.copy(alpha = .85f), Color.Transparent), Offset(size.width, 0f), size.width * 1.35f))
            drawRect(Brush.radialGradient(listOf(Peach, Color.Transparent), Offset(size.width / 2, size.height), size.width))
        }

        Box(Modifier.fillMaxSize().safeDrawingPadding().imePadding(), contentAlignment = Alignment.Center) {
            val account = session.profile
            val player = account?.player
            when {
                player != null -> Dashboard(player, session)
                account != null -> CompletePlayer(session)
                else -> Entry(session)
            }
        }
    }
}

@Composable
private fun Entry(session: SessionModel) {
    var email by rememberSaveable { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmation by remember { mutableStateOf("") }
    var registering by rememberSaveable { mutableStateOf(false) }
    var inputError by remember { mutableStateOf<String?>(null) }
    Column(Modifier.widthIn(max = 448.dp).fillMaxWidth().verticalScroll(rememberScrollState())
        .padding(horizontal = 16.dp, vertical = 28.dp), horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(24.dp)) {
        Column(Modifier.fillMaxWidth().padding(bottom = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Logo()
            Spacer(Modifier.height(16.dp))
            Label(if (registering) "Crea tu cuenta" else "¡Bienvenido de vuelta!", 24, weight = FontWeight.Black,
                align = TextAlign.Center)
            Spacer(Modifier.height(4.dp))
            Label(if (registering) "Paso 1 de 2 · Datos de acceso" else "Inicia sesión para seguir compitiendo",
                14, Slate, align = TextAlign.Center)
        }
        Sheet(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                if (registering) StepBars(1)
                Field("Correo electrónico", "tu@email.com", email, { email = it }, R.drawable.icon_mail, KeyboardType.Email)
                Field("Contraseña", "••••••••", password, { password = it }, R.drawable.icon_lock, KeyboardType.Password)
                if (registering) Field("Confirmar contraseña", "••••••••", confirmation, { confirmation = it },
                    R.drawable.icon_lock, KeyboardType.Password)
                if (!session.isConfigured) Label("Configura la URL de la API para conectar la app.", 13, Slate)
                (inputError ?: session.error)?.let { Label(it, 13, Rose) }
                Primary(if (session.busy) "Cargando…" else if (registering) "Continuar" else "Iniciar sesión",
                    session.isConfigured && !session.busy) {
                    when {
                        email.isBlank() || password.isEmpty() -> inputError = "Ingresa tu correo y contraseña."
                        registering && confirmation != password -> inputError = "Las contraseñas no coinciden."
                        else -> {
                            inputError = null
                            session.enter(email, password, confirmation.takeIf { registering })
                        }
                    }
                }
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
            Label(if (registering) "¿Ya tienes cuenta?" else "¿No tienes cuenta?", 14, Slate)
            TextButton(enabled = !session.busy, onClick = {
                registering = !registering
                confirmation = ""
                inputError = null
            }, contentPadding = PaddingValues(horizontal = 5.dp)) {
                Label(if (registering) "Inicia sesión" else "Regístrate", 14, Purple)
            }
        }
    }
}

@Composable
private fun CompletePlayer(session: SessionModel) {
    var name by rememberSaveable { mutableStateOf("") }
    var surname by rememberSaveable { mutableStateOf("") }
    var phone by rememberSaveable { mutableStateOf("") }
    var gender by rememberSaveable { mutableStateOf("") }
    var country by rememberSaveable { mutableStateOf("PE") }
    var style by rememberSaveable { mutableIntStateOf(0) }
    var choosing by rememberSaveable { mutableStateOf<ProfileChoice?>(null) }
    var query by rememberSaveable { mutableStateOf("") }
    val countries = remember {
        val spanish = Locale("es")
        val order = java.text.Collator.getInstance(spanish)
        Locale.getISOCountries().map { it to Locale("", it).getDisplayCountry(spanish) }
            .sortedWith { left, right -> order.compare(left.second, right.second) }
    }
    val openField = choosing
    BackHandler(enabled = openField != null) { choosing = null }
    if (openField != null) {
        Column(Modifier.widthIn(max = 448.dp).fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            BackLink("Volver al registro") { choosing = null }
            Label(if (openField == ProfileChoice.Country) "Selecciona tu país" else "Estilo de juego", 24, weight = FontWeight.Black)
            if (openField == ProfileChoice.Country) {
                Field("Buscar país", "Ej. Perú", query, { query = it }, R.drawable.icon_mappin)
                val trimmed = query.trim()
                val results = countries.filter {
                    trimmed.isEmpty() || normalSearch(it.second).contains(normalSearch(trimmed)) || it.first.equals(trimmed, true)
                }
                if (results.isEmpty()) Label("No se encontraron países.", 14, Slate)
                LazyColumn(Modifier.weight(1f).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(results, key = { it.first }) { (code, label) ->
                        ProfileOption(label, code, country == code) { country = code; choosing = null }
                    }
                }
            } else {
                Label("Elige el estilo que mejor describe tu juego.", 14, Slate)
                if (session.styles.isEmpty()) {
                    Label(if (session.busy) "Cargando estilos…" else "No se pudieron cargar los estilos.", 14, Slate)
                    if (!session.busy) TextButton(onClick = session::refresh) { Label("Reintentar", 14, Purple) }
                }
                LazyColumn(Modifier.weight(1f).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(session.styles, key = { it.id }) { item ->
                        ProfileOption(item.name, profileStyleDetail(item.name), style == item.id) {
                            style = item.id
                            choosing = null
                        }
                    }
                }
            }
        }
        return
    }
    Column(Modifier.widthIn(max = 448.dp).fillMaxWidth().verticalScroll(rememberScrollState()).padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(20.dp)) {
        Logo()
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Label("Completa tu perfil", 24, weight = FontWeight.Black)
            Label("Paso 2 de 2 · Cuéntanos sobre ti", 14, Slate)
        }
        Sheet(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                StepBars(2)
                Field("Nombre", "Ej. Carlos", name, { name = it }, R.drawable.icon_user)
                Field("Apellidos", "Ej. Pérez Gómez", surname, { surname = it }, R.drawable.icon_user)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    for ((id, label) in listOf("male" to "Masculino", "female" to "Femenino")) {
                        Column(Modifier.weight(1f).clip(RoundedCornerShape(16.dp))
                            .background(Purple.copy(alpha = if (gender == id) .16f else .05f))
                            .clickable { gender = id }.padding(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Avatar(if (id == "female") R.drawable.avatar_female else R.drawable.avatar_male, 56)
                            Label(label, 13)
                        }
                    }
                }
                Field("Teléfono", "Ej. +51 987 654 321", phone, { phone = it }, R.drawable.icon_user, KeyboardType.Phone)
                ProfileSelector("País", countries.firstOrNull { it.first == country }?.second ?: "Selecciona un país",
                    R.drawable.icon_mappin, true) { query = ""; choosing = ProfileChoice.Country }
                ProfileSelector("Estilo de juego", session.styles.firstOrNull { it.id == style }?.name ?: "Selecciona tu estilo",
                    R.drawable.icon_award, session.styles.any { it.id == style }) { choosing = ProfileChoice.Style }
                ErrorState(session)
                Primary(if (session.busy) "Guardando…" else "Finalizar registro",
                    !session.busy && name.isNotBlank() && surname.isNotBlank() && phone.isNotBlank() && gender.isNotEmpty() && session.styles.any { it.id == style }) {
                    session.complete(name, surname, gender, phone, country, style)
                }
            }
        }
        TextButton(onClick = session::logout, enabled = !session.busy) { Label("Cerrar sesión", 14, Purple) }
    }
}

@Composable
private fun StepBars(step: Int) {
    Row(Modifier.fillMaxWidth().semantics { contentDescription = "Paso $step de 2" },
        horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        for (index in 1..2) {
            Box(Modifier.weight(1f).height(5.dp).background(
                if (index <= step) Purple else Purple.copy(alpha = .13f), CircleShape))
        }
    }
}

private enum class ProfileChoice { Country, Style }

private fun normalSearch(value: String): String = java.text.Normalizer
    .normalize(value, java.text.Normalizer.Form.NFD).replace(Regex("\\p{M}"), "").lowercase(Locale.ROOT)

private fun profileStyleDetail(name: String): String = when (name.lowercase(Locale.ROOT)) {
    "ofensivo" -> "Tomas la iniciativa y buscas cerrar el punto."
    "defensivo" -> "Priorizas el control y mantienes la pelota en juego."
    "todocancha" -> "Alternas ataque y defensa según el punto."
    "contraatacante" -> "Aprovechas el ataque del rival para responder."
    else -> ""
}

@Composable
private fun ProfileSelector(title: String, value: String, icon: Int, selected: Boolean, open: () -> Unit) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(7.dp)) {
        Label(title)
        Row(Modifier.fillMaxWidth().heightIn(min = 50.dp).shadow(3.dp, RoundedCornerShape(14.dp))
            .clip(RoundedCornerShape(14.dp)).background(Color.White)
            .clickable(onClick = open).semantics { contentDescription = "$title: $value" }.padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Glyph(icon, 17)
            Label(value, 15, if (selected) Ink else Slate, modifier = Modifier.weight(1f))
            Glyph(R.drawable.icon_chevronright, 15, Slate)
        }
    }
}

@Composable
private fun ProfileOption(title: String, detail: String, selected: Boolean, choose: () -> Unit) {
    Row(Modifier.fillMaxWidth().heightIn(min = 47.dp).clip(RoundedCornerShape(12.dp))
        .background(if (selected) Purple.copy(alpha = .09f) else Color.White)
        .clickable(onClick = choose).padding(12.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Label(title, 15, weight = FontWeight.Black)
            if (detail.isNotBlank()) Label(detail, 12, Slate)
        }
        if (selected) Label("✓", 15, Purple, FontWeight.Black)
    }
}

@Composable
private fun ErrorState(session: SessionModel) {
    session.error?.let {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Label(it, 13, Rose, modifier = Modifier.weight(1f))
            TextButton(onClick = session::refresh) { Label("Reintentar", 12, Purple) }
        }
    }
}

@Composable
private fun Avatar(picture: Int, size: Int, modifier: Modifier = Modifier) {
    Image(painterResource(picture), contentDescription = null, modifier.size(size.dp).clip(CircleShape).background(Color.White),
        contentScale = ContentScale.Fit)
}

private enum class Tab(val label: String, val icon: Int) {
    Home("Inicio", R.drawable.icon_home),
    Ranking("Ranking", R.drawable.icon_podium),
    Challenge("Desafiar", R.drawable.icon_paddle),
    Duels("Retos", R.drawable.icon_swords),
    Tournaments("Torneos", R.drawable.icon_trophy),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun Dashboard(player: Player, session: SessionModel) {
    var tab by rememberSaveable { mutableStateOf(Tab.Home) }
    var rival by remember { mutableStateOf<Player?>(null) }
    var menu by remember { mutableStateOf(false) }
    var duelGroup by rememberSaveable { mutableStateOf<DuelGroup?>(null) }
    var reporting by remember { mutableStateOf<Duel?>(null) }
    var decision by remember { mutableStateOf<Pair<Duel, DuelAction>?>(null) }
    var challenge by remember { mutableStateOf(false) }
    var missionRanked by rememberSaveable { mutableStateOf<Boolean?>(null) }
    var sentAt by remember { mutableStateOf<java.time.Instant?>(null) }
    var progressionPage by rememberSaveable { mutableStateOf<ProgressionPage?>(null) }
    var demoMarks by rememberSaveable { mutableStateOf(arrayListOf<String>()) }
    val notices = remember { mutableStateListOf<DuelNotice>() }
    val fingerprints = remember { mutableMapOf<Int, String>() }
    var baseline by remember { mutableStateOf(false) }
    val context = androidx.compose.ui.platform.LocalContext.current
    val lifecycle = androidx.lifecycle.compose.LocalLifecycleOwner.current.lifecycle
    var foreground by remember { mutableStateOf(lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) }
    DisposableEffect(lifecycle) {
        val watcher = LifecycleEventObserver { _, _ -> foreground = lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED) }
        lifecycle.addObserver(watcher)
        onDispose { lifecycle.removeObserver(watcher) }
    }
    fun addNotice(item: DuelNotice) {
        if (notices.none { it.id == item.id }) {
            notices.add(0, item)
            if (notices.size > 100) notices.removeAt(notices.lastIndex)
            DeviceNotices.post(context, item)
        }
    }
    LaunchedEffect(foreground) {
        if (foreground) session.observeDuelChanges()
    }
    LaunchedEffect(foreground) {
        if (foreground) while (true) {
            session.checkForDuelNotices()
            kotlinx.coroutines.delay(25_000)
        }
    }
    LaunchedEffect(session.duels, session.ranking != null) {
        if (session.ranking != null) {
            for (duel in session.duels) {
                val current = DuelNotice.fingerprint(duel)
                val previous = fingerprints.put(duel.id, current)
                if (baseline && previous != current) DuelNotice.incoming(duel, previous)?.let { addNotice(it) }
            }
            baseline = true
        }
    }
    val pending = session.summary?.pending ?: 0
    val showingDetail = rival != null || reporting != null || progressionPage != null
    val baseScroll = rememberSaveable(tab, saver = ScrollState.Saver) { ScrollState(0) }
    fun showTab(route: Tab) {
        missionRanked = null
        rival = null
        reporting = null
        challenge = false
        sentAt = null
        progressionPage = null
        tab = route
    }
    fun openMission(destination: MissionDestination) {
        when (destination) {
            MissionDestination.Ranked -> {
                showTab(Tab.Ranking)
                missionRanked = true
            }
            MissionDestination.Friendly -> {
                showTab(Tab.Ranking)
                missionRanked = false
            }
            MissionDestination.Rivals -> showTab(Tab.Ranking)
            MissionDestination.ActiveDuels -> {
                showTab(Tab.Duels)
                duelGroup = DuelGroup.Active
            }
            MissionDestination.Profile -> showTab(Tab.Home)
        }
    }
    fun openNotice(item: DuelNotice) {
        val index = notices.indexOfFirst { it.id == item.id }
        if (index >= 0) notices[index] = notices[index].copy(read = true)
        val duel = session.duels.firstOrNull { it.id == item.duelId }
        if (duel == null) progressionPage = ProgressionPage.Notices
        else {
            showTab(Tab.Duels)
            duelGroup = if (duel.pending) DuelGroup.Pending else if (duel.done) DuelGroup.History else DuelGroup.Active
        }
    }

    LaunchedEffect(session.noticeToOpen) {
        val id = session.noticeToOpen ?: return@LaunchedEffect
        val item = notices.firstOrNull { it.id == id }
        if (item == null) progressionPage = ProgressionPage.Notices else openNotice(item)
        session.clearNotice()
    }
    BackHandler(enabled = showingDetail) {
        if (!session.busy) {
            when {
                progressionPage != null -> progressionPage = null
                reporting != null -> reporting = null
                sentAt != null -> { sentAt = null; challenge = false }
                challenge -> challenge = false
                else -> rival = null
            }
        }
    }
    Column(Modifier.widthIn(max = 650.dp).fillMaxSize()) {
        Column(Modifier.fillMaxWidth().background(Glass.copy(alpha = .36f)).padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Logo()
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Box {
                        Box(Modifier.size(44.dp).clickable { menu = true }.semantics { contentDescription = "Mi cuenta" }) {
                            Avatar(player.avatar, 44)
                            Box(Modifier.align(Alignment.BottomEnd).size(12.dp).background(Mint, CircleShape).border(2.dp, Color.White, CircleShape))
                        }
                        DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                            DropdownMenuItem(text = { Label(session.profile?.email.orEmpty()) }, onClick = { menu = false })
                            DropdownMenuItem(text = { Label("Cerrar sesión", color = Rose) }, onClick = { menu = false; session.logout() })
                        }
                    }
                    Box(Modifier.size(40.dp).shadow(3.dp, CircleShape).background(Glass, CircleShape)
                        .clickable { progressionPage = ProgressionPage.Notices }.semantics { contentDescription = "Notificaciones de retos" },
                        contentAlignment = Alignment.Center) {
                        Glyph(R.drawable.icon_bell, 22, Ink)
                        Badge(notices.count { !it.read }, Modifier.align(Alignment.TopEnd).offset(5.dp, (-5).dp))
                    }
                }
            }
            if (tab != Tab.Duels && !showingDetail) Row(Modifier.fillMaxWidth().background(Glass.copy(alpha = .46f), RoundedCornerShape(16.dp)).padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Segment("YO", R.drawable.icon_user, tab == Tab.Home, Modifier.weight(1f)) { tab = Tab.Home }
                Segment("RIVALES", R.drawable.icon_users, tab == Tab.Ranking || tab == Tab.Challenge,
                    Modifier.weight(1f)) { tab = Tab.Ranking }
            }
        }
        val selected = rival
        val result = reporting
        val submitted = sentAt
        val detail = progressionPage
        val routeKey = when {
            detail != null -> "progression-${detail.name}"
            submitted != null && selected != null -> "sent-${selected.id}"
            result != null -> "result-${result.id}"
            selected != null -> if (challenge) "challenge-${selected.id}" else "rival-${selected.id}"
            else -> tab.name
        }
        key(routeKey) {
            val scroll = if (showingDetail) rememberScrollState() else baseScroll
            val refreshScope = rememberCoroutineScope()
            var pulling by remember { mutableStateOf(false) }
            PullToRefreshBox(
                isRefreshing = pulling,
                onRefresh = {
                    if (!pulling && !session.busy) {
                        pulling = true
                        refreshScope.launch {
                            try { session.refreshFromGesture(energyOnly = detail == ProgressionPage.Energy) }
                            finally { pulling = false }
                        }
                    }
                },
                modifier = Modifier.weight(1f).fillMaxWidth(),
            ) {
                Column(Modifier.fillMaxSize().verticalScroll(scroll).padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp)) {
                    when {
                        detail != null -> {
                            BackLink(if (detail == ProgressionPage.Notices) "Volver" else "Volver a Inicio") { progressionPage = null }
                            when (detail) {
                                ProgressionPage.Energy -> EnergyDetails(session)
                                ProgressionPage.Missions -> MissionCatalog(player, session, demoMarks.toSet(),
                                    openDestination = ::openMission) { key ->
                                    if (key !in demoMarks) demoMarks = ArrayList(demoMarks + key)
                                }
                                ProgressionPage.Notices -> NotificationInbox(notices, foreground, { openNotice(it) }, {
                                    for (index in notices.indices) notices[index] = notices[index].copy(read = true)
                                }) { title, body ->
                                    addNotice(DuelNotice(java.util.UUID.randomUUID().toString(), "Prueba · $title", body, null))
                                }
                            }
                        }
                        result != null -> {
                            BackLink("Volver a Retos", !session.busy) { reporting = null }
                            ResultEditor(result, session) { reporting = null }
                        }
                        selected != null && submitted != null -> {
                            ChallengeSent(selected, submitted, {
                                showTab(Tab.Duels)
                                duelGroup = DuelGroup.Active
                            }) { sentAt = null; challenge = false }
                        }
                        selected != null && challenge -> {
                            BackLink("Volver al perfil", !session.busy) { challenge = false }
                            Challenge(player, selected, session, missionRanked) { sentAt = it }
                        }
                        selected != null -> {
                            BackLink(if (tab == Tab.Duels) "Volver a Retos" else "Volver a Rivales") { rival = null }
                            Hero(selected, selected.rank)
                            PlayerDetails(player, selected)
                            if (selected.id != player.id) Primary("Retar 1 vs 1", true) { challenge = true }
                        }
                        else -> {
                            ErrorState(session)
                            if (session.busy && session.ranking == null) {
                                CircularProgressIndicator(Modifier.align(Alignment.CenterHorizontally).size(24.dp), color = Purple)
                            }
                            when (tab) {
                                Tab.Home -> Home(player, session, { showTab(it) }) { progressionPage = it }
                                Tab.Ranking, Tab.Challenge -> RankingScreen(player, session.ranking) { rival = it }
                                Tab.Duels -> Duels(session, duelGroup, { duelGroup = it }, { rival = it }, { reporting = it }) { duel, action ->
                                    if (action == DuelAction.Cancel || action == DuelAction.Reject) decision = duel to action
                                    else session.act(duel, action)
                                }
                                Tab.Tournaments -> Unit
                            }
                        }
                    }
                }
            }
        }
        Row(Modifier.fillMaxWidth().background(Glass), verticalAlignment = Alignment.Bottom) {
            Tab.entries.forEach { item ->
                val active = (if (challenge) Tab.Challenge else tab) == item
                val color = if (item == Tab.Tournaments) Slate.copy(alpha = .52f)
                    else if (active || item == Tab.Challenge) Purple else Slate
                Column(Modifier.weight(1f).heightIn(min = 72.dp).clickable(enabled = item != Tab.Tournaments) { showTab(item) }
                    .padding(bottom = 8.dp), horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.Bottom)) {
                    if (item == Tab.Challenge) {
                        Box(Modifier.size(49.dp).shadow(9.dp, CircleShape).background(Brand, CircleShape)
                            .border(4.dp, Color.White, CircleShape), contentAlignment = Alignment.Center) {
                            Glyph(item.icon, 26, Color.White)
                        }
                    } else {
                        Box(Modifier.width(46.dp).height(33.dp).background(
                            if (active) Purple.copy(alpha = .10f) else Color.Transparent, RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center) {
                            Glyph(item.icon, 23, color)
                            if (item == Tab.Duels) Badge(pending, Modifier.align(Alignment.TopEnd).offset(4.dp, (-4).dp))
                        }
                    }
                    Label(item.label, 11, color, if (item == Tab.Challenge) FontWeight.Black else FontWeight.Bold, lines = 1)
                }
            }
        }
    }
    decision?.let { (duel, action) ->
        val cancel = action == DuelAction.Cancel
        AlertDialog(onDismissRequest = { decision = null },
            title = { Label(if (cancel) "¿Cancelar este reto?" else "¿Rechazar este reto?", 18, weight = FontWeight.Black) },
            confirmButton = { TextButton(onClick = { decision = null; session.act(duel, action) }) {
                Label(if (cancel) "Cancelar reto" else "Rechazar", color = Rose)
            } },
            dismissButton = { TextButton(onClick = { decision = null }) { Label("Volver", color = Purple) } })
    }
}

@Composable
private fun BackLink(title: String, enabled: Boolean = true, back: () -> Unit) {
    Row(Modifier.heightIn(min = 44.dp).clip(CircleShape).background(Color.White.copy(alpha = .85f))
        .clickable(enabled = enabled, onClick = back).padding(horizontal = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
        Label("‹", 18, Purple, FontWeight.Black)
        Label(title, 13, Purple, FontWeight.Black)
    }
}

@Composable
private fun ChallengeSent(selected: Player, sentAt: java.time.Instant, viewDuels: () -> Unit, back: () -> Unit) {
    Sheet(Modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth().padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(13.dp)) {
            Box(Modifier.size(60.dp).background(Mint.copy(alpha = .13f), CircleShape), contentAlignment = Alignment.Center) {
                Label("✓", 26, Mint, FontWeight.Black)
            }
            Label("¡Reto enviado!", 24, weight = FontWeight.Black)
            Label("${selected.name} ya puede ver tu desafío en Mis retos y aceptarlo o rechazarlo.",
                14, Slate, align = TextAlign.Center)
            Label(duelDate(sentAt.atOffset(java.time.ZoneOffset.UTC).toString()), 12, Purple, FontWeight.Black)
            Primary("Ver mis retos", true, viewDuels)
            BackLink("Volver al perfil", back = back)
        }
    }
}

@Composable
private fun PlayerDetails(me: Player, selected: Player) {
    val difference = selected.score - me.score
    val membership = runCatching {
        OffsetDateTime.parse(selected.createdAt).format(DateTimeFormatter.ofPattern("d 'de' MMMM 'de' yyyy", Locale("es", "PE")))
    }.getOrDefault("—")
    Sheet(Modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth().padding(16.dp)) {
            Label("FICHA DEL JUGADOR", 14, weight = FontWeight.Black, modifier = Modifier.padding(bottom = 4.dp))
            PlayerDetail("Rank points", selected.score.toString(), Gold, R.drawable.icon_trophy)
            PlayerDetail("Código", selected.playerCode.ifBlank { "—" }, Purple)
            PlayerDetail("Miembro desde", membership, Mint, R.drawable.icon_calendar, divider = selected.id != me.id)
            if (selected.id != me.id) {
                PlayerDetail("Diferencia contigo", "${if (difference > 0) "+" else ""}$difference pts",
                    Blue, R.drawable.icon_chart, if (difference > 0) Rose else Mint, false)
            }
        }
    }
}

@Composable
private fun PlayerDetail(title: String, value: String, color: Color, icon: Int? = null, valueColor: Color = Ink, divider: Boolean = true) {
    Row(Modifier.fillMaxWidth().padding(vertical = 10.dp), horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(34.dp).background(color.copy(alpha = .12f), RoundedCornerShape(10.dp)), contentAlignment = Alignment.Center) {
            if (icon == null) Label("#", 18, color, FontWeight.Black) else Glyph(icon, 17, color)
        }
        Label(title, 13, modifier = Modifier.weight(1f))
        Label(value, 13, valueColor, FontWeight.Black, Modifier.weight(1f), align = TextAlign.End)
    }
    if (divider) HorizontalDivider(color = Purple.copy(alpha = .07f))
}

@Composable
private fun Segment(name: String, icon: Int, active: Boolean, modifier: Modifier, select: () -> Unit) {
    val shape = RoundedCornerShape(12.dp)
    Row(modifier.heightIn(min = 36.dp).shadow(if (active) 2.dp else 0.dp, shape).clip(shape)
        .background(if (active) Color.White else Color.Transparent).clickable(onClick = select),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)) {
        val color = if (active) Purple else Slate
        Glyph(icon, 17, color)
        Label(name, 14, color, FontWeight.Black, lines = 1)
    }
}

@Composable
private fun Badge(count: Int, modifier: Modifier) {
    if (count > 0) {
        Box(modifier.height(20.dp).widthIn(min = 20.dp).background(Rose, CircleShape)
            .border(1.5.dp, Color.White, CircleShape).padding(horizontal = 4.dp), contentAlignment = Alignment.Center) {
            Label(if (count > 99) "99+" else count.toString(), 10, Color.White, FontWeight.Black)
        }
    }
}

@Composable
private fun Hero(player: Player, rank: Int?) {
    Sheet(Modifier.fillMaxWidth().height(392.dp), gradient = true, radius = 32.dp) {
        BoxWithConstraints(Modifier.fillMaxSize()) {
            Canvas(Modifier.matchParentSize()) {
                val width = size.width
                val height = size.height
                val top = height * .52f
                val court = Path().apply {
                    moveTo(width * .32f, height)
                    lineTo(width * .60f, top)
                    lineTo(width, top)
                    moveTo(width * .46f, (top + height) / 2)
                    lineTo(width, (top + height) / 2)
                }
                drawPath(court, color = Color.White.copy(alpha = .58f), style = Stroke(2.dp.toPx()))
            }
            Image(painterResource(player.figure), contentDescription = null, modifier = Modifier.align(Alignment.BottomEnd)
                .width(maxWidth * .49f).height(maxHeight * .88f).offset(4.dp, 12.dp),
                contentScale = ContentScale.Fit, alignment = Alignment.BottomCenter)
            Column(Modifier.width(maxWidth * .58f).fillMaxHeight().padding(start = 20.dp, bottom = 55.dp, top = 20.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Label(player.name + "\n" + player.surname, 27, weight = FontWeight.Black, lines = 3)
                if (player.style.isNotBlank()) Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Glyph(R.drawable.icon_award, 16)
                    Label(player.style, 14, Purple, FontWeight.Black, lines = 1)
                }
                if (player.playerCode.isNotBlank()) Label(player.playerCode, 12, Purple, FontWeight.Black,
                    Modifier.background(Purple.copy(alpha = .13f), CircleShape).padding(horizontal = 12.dp, vertical = 5.dp))
                Spacer(Modifier.weight(1f))
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Image(painterResource(R.drawable.shield), contentDescription = null, modifier = Modifier.size(94.dp))
                    Column(Modifier.offset(y = (-7).dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Label("LV", 10, Color.White, FontWeight.Black)
                        Label(player.level.toString(), 31, Color.White, FontWeight.Black)
                    }
                }
                player.maxScore?.let { max ->
                    val isMax = player.score > max
                    Label(if (isMax) "¡Nivel máximo!" else "Siguiente nivel: ${player.level + 1}", 12, Slate)
                    LinearProgressIndicator(progress = { ((player.score - player.minScore).toFloat() / (max - player.minScore).coerceAtLeast(1)).coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth().height(7.dp).clip(CircleShape), color = Purple,
                        trackColor = Color.White)
                    Label(if (isMax) player.score.toString() else "${player.score} / ${max + 1}", 16, Purple, FontWeight.Black)
                }
            }
            Row(Modifier.align(Alignment.TopEnd).padding(16.dp).widthIn(max = maxWidth * .37f)
                .shadow(3.dp, RoundedCornerShape(16.dp)).background(Color.White.copy(alpha = .93f), RoundedCornerShape(16.dp))
                .padding(horizontal = 12.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CountryFlag(player, 21)
                Column {
                    rank?.let { Label("#$it", 15, Purple, FontWeight.Black) }
                    Label(player.country, 11, weight = FontWeight.Black, lines = 1)
                }
            }
        }
    }
}

@Composable
private fun Home(player: Player, session: SessionModel, go: (Tab) -> Unit, open: (ProgressionPage) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy((-35).dp)) {
            Hero(player, session.ranking?.position)
            Sheet(Modifier.padding(horizontal = 8.dp).fillMaxWidth()) {
                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Metric("PUNTOS RANK", player.score.toString(), R.drawable.icon_trophy, Gold, Modifier.weight(1f))
                    Box(Modifier.width(1.dp).height(77.dp).background(Purple.copy(alpha = .10f)))
                    Metric("ENERGÍA", session.profile?.energy?.let { "${it.available}/${it.max}" } ?: "—", R.drawable.icon_bolt, Blue, Modifier.weight(1f).clickable { open(ProgressionPage.Energy) })
                    Box(Modifier.width(1.dp).height(77.dp).background(Purple.copy(alpha = .10f)))
                    Metric("RETOS DIARIOS", "Ver 7 retos", R.drawable.icon_calendarcheck, Mint, Modifier.weight(1f).clickable { open(ProgressionPage.Missions) })
                }
            }
        }
        Sheet(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(20.dp)) {
                Row(Modifier.padding(bottom = 8.dp), verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Glyph(R.drawable.icon_activity, 18)
                    Label("ACTIVIDAD TOTAL", 14, weight = FontWeight.Black, modifier = Modifier.weight(1f))
                    Label("Ver ranking ›", 12, Purple, FontWeight.Black, Modifier.clickable { go(Tab.Ranking) }.padding(5.dp))
                }
                val stats = session.summary
                Activity("Partidos ganados", stats?.won?.toString(), R.drawable.icon_trophy, Mint)
                Activity("Retos completados", stats?.completed?.toString(), R.drawable.icon_target, Blue)
                Activity("Tasa de victoria", stats?.winRate?.let { value ->
                    if (value % 1.0 == 0.0) "${value.toInt()}%" else "$value%"
                }, R.drawable.icon_percent, Rose)
                Activity("Puntos ganados en retos", stats?.pointsWon?.toString(), R.drawable.icon_star, Gold)
                Activity("Posición nacional", session.ranking?.position?.let { "#$it" }, R.drawable.icon_medal, Purple)
                val memberSince = runCatching {
                    OffsetDateTime.parse(player.createdAt).format(DateTimeFormatter.ofPattern("d MMM yyyy", Locale("es", "PE")))
                }.getOrNull()
                Activity("Miembro desde", memberSince, R.drawable.icon_calendar, Mint, last = true)
            }
        }
    }
}

@Composable
private fun Metric(title: String, value: String, icon: Int, color: Color, modifier: Modifier) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(Modifier.size(36.dp).background(color.copy(alpha = .14f), RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
            Glyph(icon, 20, color)
        }
        Label(title, 10, Slate, FontWeight.Black, lines = 1)
        Label(value, 15, weight = FontWeight.Black)
    }
}

@Composable
private fun Activity(title: String, value: String?, icon: Int, color: Color, last: Boolean = false) {
    Row(Modifier.fillMaxWidth().padding(vertical = 11.dp), verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(Modifier.size(36.dp).background(color.copy(alpha = .12f), RoundedCornerShape(11.dp)), contentAlignment = Alignment.Center) {
            Glyph(icon, 19, color)
        }
        Label(title, modifier = Modifier.weight(1f))
        Label(value ?: "—", 14, if (last) Ink else color, FontWeight.Black)
    }
    if (!last) HorizontalDivider(color = Purple.copy(alpha = .10f))
}

@Composable
private fun RankingScreen(player: Player, board: Ranking?, select: (Player) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Label("Ranking nacional", 24, weight = FontWeight.Black)
            Label("Elige a un rival del ranking para ver su perfil y retarlo 1 vs 1.", 14, Slate)
        }
        if (board != null) {
            Sheet(Modifier.fillMaxWidth()) {
                Column {
                    Row(Modifier.fillMaxWidth().background(Hero).padding(14.dp), verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Avatar(player.avatar, 58)
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Label("TU POSICIÓN", 11, Slate, FontWeight.Black)
                            Label(player.fullName, 16, weight = FontWeight.Black, lines = 1)
                            Label("Nivel ${player.level}", 12, Purple)
                        }
                        Label("#${board.position}", 29, Purple, FontWeight.Black)
                    }
                    Row {
                        PositionStat("PUNTOS", player.score.toString(), Modifier.weight(1f))
                        Box(Modifier.width(1.dp).height(65.dp).background(Purple.copy(alpha = .10f)))
                        val gap = board.entries.firstOrNull()?.let { (it.score - player.score).coerceAtLeast(0) }
                        PositionStat("AL #1", when (gap) {
                            null -> "—"
                            0 -> "¡Eres el líder!"
                            else -> "$gap pts"
                        }, Modifier.weight(1f))
                    }
                }
            }
            if (board.entries.isNotEmpty()) {
                Sheet(Modifier.fillMaxWidth(), gradient = true) {
                    Row(Modifier.padding(12.dp).padding(bottom = 8.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(2, 1, 3).forEach { place ->
                            val entry = board.entries.firstOrNull { it.rank == place }
                            if (entry == null) Spacer(Modifier.weight(1f))
                            else Podium(entry, place, Modifier.weight(1f), select)
                        }
                    }
                }
            }
            if (board.entries.size > 3) {
                Sheet(Modifier.fillMaxWidth()) {
                    Column {
                        val otherPlayers = board.entries.drop(3)
                        otherPlayers.forEachIndexed { index, entry ->
                            val previous = board.entries[index + 2]
                            if ((entry.rank ?: 0) - (previous.rank ?: 0) > 1) {
                                Label("···", 16, Slate, FontWeight.Black, Modifier.fillMaxWidth().padding(5.dp), align = TextAlign.Center)
                            }
                            RankingRow(entry) { select(entry) }
                            if (index != otherPlayers.lastIndex) HorizontalDivider(color = Purple.copy(alpha = .10f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PositionStat(title: String, value: String, modifier: Modifier) {
    Column(modifier.heightIn(min = 61.dp).padding(vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterVertically)) {
        Label(title, 11, Slate, FontWeight.Black)
        Label(value, 16, weight = FontWeight.Black, lines = 1)
    }
}

@Composable
private fun Podium(entry: Player, place: Int, modifier: Modifier, select: (Player) -> Unit) {
    val (medal, color, top) = when (place) {
        1 -> Triple(R.drawable.medal_gold, Gold, 24.dp)
        2 -> Triple(R.drawable.medal_silver, Slate, 39.dp)
        else -> Triple(R.drawable.medal_bronze, Color(0xFFFB923C), 52.dp)
    }
    val shape = RoundedCornerShape(21.dp)
    Box(modifier.padding(top = top).clickable { select(entry) }, contentAlignment = Alignment.TopCenter) {
        Column(Modifier.fillMaxWidth().background(Brush.verticalGradient(listOf(color.copy(alpha = .15f), Glass)), shape)
            .border(1.5.dp, if (entry.current) Purple.copy(alpha = .64f) else Color.White, shape)
            .padding(top = 32.dp, bottom = 14.dp, start = 4.dp, end = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(7.dp)) {
            val diameter = if (place == 1) 62 else 55
            Box {
                Avatar(entry.avatar, diameter, Modifier.border(3.dp, color.copy(alpha = .42f), CircleShape))
                CountryFlag(entry, 15, Modifier.align(Alignment.BottomEnd).background(Color.White, CircleShape).padding(2.dp))
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                Label(entry.shortName, 12, weight = FontWeight.Black, lines = 1, align = TextAlign.Center,
                    modifier = if (entry.current) Modifier.weight(1f, fill = false) else Modifier)
                if (entry.current) SelfBadge()
            }
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                Glyph(R.drawable.icon_star, 15, Gold)
                Label(entry.score.toString(), 14, weight = FontWeight.Black)
            }
        }
        Image(painterResource(medal), null, Modifier.offset(y = (-24).dp).size(48.dp), contentScale = ContentScale.Fit)
    }
}

@Composable
private fun RankingRow(entry: Player, action: () -> Unit) {
    Row(Modifier.fillMaxWidth().clickable(onClick = action).padding(13.dp), verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Box(Modifier.size(32.dp).background(Purple.copy(alpha = .08f), RoundedCornerShape(10.dp)), contentAlignment = Alignment.Center) {
            Label(entry.rank?.toString() ?: "—", 14, Slate, FontWeight.Black)
        }
        Box {
            Avatar(entry.avatar, 46)
            CountryFlag(entry, 14, Modifier.align(Alignment.BottomEnd))
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Label(entry.fullName, 14, weight = FontWeight.Black, lines = 1,
                    modifier = if (entry.current) Modifier.weight(1f, fill = false) else Modifier)
                if (entry.current) SelfBadge()
            }
            if (entry.style.isNotBlank()) Label(entry.style, 12, Slate, lines = 1)
        }
        Label(entry.score.toString(), 14, Purple, FontWeight.Black)
        Label("pts", 10, Slate)
    }
}

@Composable
private fun SelfBadge() {
    Label("Tú", 9, Color.White, FontWeight.Black,
        Modifier.background(Purple, CircleShape).padding(horizontal = 5.dp, vertical = 2.dp))
}

@Composable
private fun CountryFlag(player: Player, width: Int, modifier: Modifier = Modifier) {
    if (player.countryCode.equals("PE", ignoreCase = true)) {
        Row(modifier.size(width.dp, (width * .67f).dp).clip(RoundedCornerShape(2.dp))
            .border(1.dp, Color.Black.copy(alpha = .09f), RoundedCornerShape(2.dp))) {
            for (color in listOf(Color(0xFFCC1429), Color.White, Color(0xFFCC1429))) {
                Box(Modifier.weight(1f).fillMaxHeight().background(color))
            }
        }
    } else {
        val code = player.countryCode.uppercase(Locale.ROOT)
        if (code == "BR") {
            Canvas(modifier.size(width.dp, (width * .67f).dp).clip(RoundedCornerShape(2.dp))) {
                drawRect(Color(0xFF00963B))
                val diamond = Path().apply {
                    moveTo(size.width * .10f, center.y)
                    lineTo(center.x, size.height * .10f)
                    lineTo(size.width * .90f, center.y)
                    lineTo(center.x, size.height * .90f)
                    close()
                }
                drawPath(diamond, Color(0xFFFFDE00))
                drawCircle(Color(0xFF172F82), radius = size.height * .23f)
                val stripe = Path().apply {
                    moveTo(size.width * .36f, size.height * .44f)
                    quadraticTo(size.width * .53f, size.height * .44f, size.width * .64f, size.height * .57f)
                }
                val globe = Path().apply { addOval(androidx.compose.ui.geometry.Rect(center, size.height * .23f)) }
                clipPath(globe) {
                    drawPath(stripe, Color.White, style = Stroke(width = (size.height * .06f).coerceAtLeast(1f)))
                }
            }
        } else if (code in Locale.getISOCountries()) {
            Label(code, (width * .55f).toInt().coerceAtLeast(8), Slate, FontWeight.Black, modifier, 1)
        }
    }
}

private enum class DuelGroup(val title: String, val empty: String, val detail: String) {
    Pending("Pendientes", "Estás al día", "Aquí aparecerán los retos y resultados que requieren tu atención."),
    Active("En curso", "Nada en curso", "Los retos enviados y los partidos programados aparecerán aquí."),
    History("Historial", "Sin historial todavía", "Cuando termines tu primer reto verás aquí el marcador y los puntos.");

    fun matches(duel: Duel) = when (this) {
        Pending -> duel.pending
        Active -> !duel.pending && !duel.done
        History -> duel.done
    }
}

@Composable
private fun Duels(session: SessionModel, group: DuelGroup?, select: (DuelGroup) -> Unit,
    open: (Player) -> Unit, report: (Duel) -> Unit, act: (Duel, DuelAction) -> Unit) {
    val active = group ?: if (session.duels.any(Duel::pending)) DuelGroup.Pending else DuelGroup.Active
    val visible = session.duels.filter(active::matches)
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Label("Mis retos", 24, weight = FontWeight.Black)
            Label("Acepta desafíos, registra resultados y confirma los marcadores de tus rivales.", 14, Slate)
        }
        Row(Modifier.fillMaxWidth().background(Glass, RoundedCornerShape(16.dp)).padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            DuelGroup.entries.forEach { item ->
                val count = session.duels.count(item::matches)
                Row(Modifier.weight(1f).heightIn(min = 39.dp).clip(RoundedCornerShape(12.dp))
                    .background(if (item == active) Color.White else Color.Transparent)
                    .clickable { select(item) }.padding(horizontal = 3.dp), verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally)) {
                    Label(item.title, 12, if (item == active) Purple else Slate, FontWeight.Black, lines = 1)
                    if (count > 0 && item != DuelGroup.History) {
                        val pending = item == DuelGroup.Pending
                        Label(count.toString(), 10, if (pending) Color.White else Purple, FontWeight.Black,
                            Modifier.background(if (pending) Rose else Purple.copy(alpha = .10f), CircleShape)
                                .padding(horizontal = 5.dp, vertical = 2.dp))
                    }
                }
            }
        }
        if (visible.isEmpty() && !session.busy && session.error == null) {
            Sheet(Modifier.fillMaxWidth()) {
                Column(Modifier.fillMaxWidth().padding(25.dp), horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Glyph(R.drawable.icon_swords, 24)
                    Label(active.empty, 16, weight = FontWeight.Black)
                    Label(active.detail, 13, Slate, align = TextAlign.Center)
                }
            }
        }
        visible.forEach { duel -> DuelTile(duel, session.profile?.userId, session.busy, open, { report(duel) }) { act(duel, it) } }
    }
}

private fun duelDate(value: String, relative: Boolean = false): String {
    val date = runCatching { OffsetDateTime.parse(value).atZoneSameInstant(java.time.ZoneId.systemDefault()) }.getOrNull()
        ?: return "—"
    if (relative) {
        val minutes = java.time.Duration.between(date.toInstant(), java.time.Instant.now()).toMinutes().coerceAtLeast(0)
        return when {
            minutes >= 1440 -> "hace ${minutes / 1440} d"
            minutes >= 60 -> "hace ${minutes / 60} h"
            minutes > 0 -> "hace $minutes min"
            else -> "ahora"
        }
    }
    return date.format(DateTimeFormatter.ofPattern("EEE, d MMM · hh:mm a", Locale("es", "PE")))
}

@Composable
private fun DuelTile(duel: Duel, userId: Int?, busy: Boolean, open: (Player) -> Unit,
    report: () -> Unit, act: (DuelAction) -> Unit) {
    val tone = when (duel.status) {
        "completed" -> Mint
        "rejected", "disputed" -> Rose
        "cancelled" -> Slate
        "pending", "reported" -> Gold
        else -> if (duel.pending) Purple else Blue
    }
    val edge = if (duel.pending) Modifier.border(1.6.dp, Purple.copy(alpha = .38f), RoundedCornerShape(24.dp)) else Modifier
    Sheet(Modifier.fillMaxWidth().then(edge)) {
        Column {
            val header = if (duel.pending) Modifier.background(Hero) else Modifier
            Row(Modifier.fillMaxWidth().then(header).padding(15.dp), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Avatar(duel.rival?.avatar ?: R.drawable.avatar_male, 48, Modifier.clickable(enabled = duel.rival != null) {
                    duel.rival?.let(open)
                })
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Label(if (duel.received) "TE RETÓ" else "RETASTE A", 10, Slate, FontWeight.Black)
                    Label(duel.rival?.fullName ?: "Jugador no disponible", 15, weight = FontWeight.Black, lines = 1,
                        modifier = Modifier.clickable(enabled = duel.rival != null) { duel.rival?.let(open) })
                    duel.rival?.let { player ->
                        Row(horizontalArrangement = Arrangement.spacedBy(3.dp), verticalAlignment = Alignment.CenterVertically) {
                            CountryFlag(player, 13)
                            Label("LV ${player.level} · ${player.score} pts", 11, Purple)
                        }
                    }
                }
                Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Label(duel.statusText, 10, tone, FontWeight.Black, Modifier.background(tone.copy(alpha = .13f), CircleShape)
                        .padding(horizontal = 8.dp, vertical = 5.dp), lines = 1)
                    Label(duelDate(duel.updated, true), 9, Slate)
                }
            }
            if (duel.status == "expired") {
                Label(if (duel.ranked) "No se registró un resultado. Ambos perdieron los puntos apostados."
                    else "No se registró un resultado. El duelo no cuenta como jugado.", 13, Rose,
                    modifier = Modifier.padding(14.dp))
            }
            if (duel.status == "completed" && duel.winnerId != null && userId != null) {
                val won = duel.winnerId == userId
                val color = if (won) Mint else Rose
                Row(Modifier.fillMaxWidth().background(color.copy(alpha = .08f)).padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Label(if (won) "Ganaste" else "Perdiste", 14, color, FontWeight.Black)
                    Label(if (!duel.ranked) "Sin puntos" else if (won) "+${duel.pointsWon} pts" else "−${duel.pointsLost} pts",
                        13, color, FontWeight.Black)
                }
            }
            if (duel.games.isNotEmpty()) {
                Column(Modifier.fillMaxWidth().padding(horizontal = 15.dp).padding(top = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Label("MARCADOR", 10, Slate, FontWeight.Black)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        duel.games.forEach { game ->
                            Label(if (duel.received) "${game.challenged}–${game.challenger}" else "${game.challenger}–${game.challenged}",
                                13, weight = FontWeight.Black, modifier = Modifier.weight(1f)
                                    .background(Lilac.copy(alpha = .65f), RoundedCornerShape(8.dp)).padding(6.dp),
                                align = TextAlign.Center)
                        }
                    }
                }
            }
            Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                DuelDetail(R.drawable.icon_clock, "FECHA Y HORA", duelDate(duel.date))
                if (duel.status == "accepted") duel.reportDeadlineAt?.let {
                    DuelDetail(R.drawable.icon_clock, "PLAZO PARA REGISTRAR", duelDate(it))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Top) {
                    DuelDetail(R.drawable.icon_coins, "APUESTA", if (duel.ranked) "${duel.wager} pts" else "Sin puntos", Modifier.weight(1f))
                    DuelDetail(R.drawable.icon_trophy, "MODALIDAD", duel.mode, Modifier.weight(1f))
                }
                DuelDetail(R.drawable.icon_chart, "TIPO", duel.type)
                duel.energyCost?.let { DuelDetail(R.drawable.icon_bolt, "ENERGÍA", it.toString(), subtitle = duel.energyDate.orEmpty()) }
                if (duel.games.isEmpty()) DuelDetail(R.drawable.icon_mappin, "LUGAR", duel.venue, subtitle = duel.address)
            }
            val a = duel.actions
            if (!duel.done && (a.any { it in setOf("accept", "cancel", "report", "confirm", "edit_report") } || duel.status == "accepted")) {
                HorizontalDivider(color = Purple.copy(alpha = .08f))
                if ("accept" in a && duel.energy?.canAfford == false) {
                    Label(duel.energy.reason ?: "No tienes energía suficiente para ese día.", 12, Rose,
                        modifier = Modifier.padding(horizontal = 12.dp))
                }
                Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    when {
                        "accept" in a -> {
                            if ("reject" in a) DuelButton("Rechazar", busy, false) { act(DuelAction.Reject) }
                            DuelButton("Aceptar reto", busy || duel.energy?.canAfford == false) { act(DuelAction.Accept) }
                        }
                        "report" in a -> {
                            Label("¿Ya jugaron? Registra cómo terminó.", 11, Purple, modifier = Modifier.weight(1f))
                            DuelButton("Registrar resultado", busy, icon = R.drawable.icon_pencil, action = report)
                        }
                        "confirm" in a -> {
                            DuelButton("No es correcto", busy, false, action = report)
                            DuelButton("Confirmar", busy) { act(DuelAction.Confirm) }
                        }
                        "edit_report" in a -> {
                            Label("Esperando confirmación del rival", 11, Purple, modifier = Modifier.weight(1f))
                            DuelButton("Editar", busy, false, action = report)
                        }
                        "cancel" !in a -> Label("Podrás registrar el resultado después de jugar.", 11, Purple)
                        else -> Unit
                    }
                }
                if ("cancel" in a) {
                    Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp).padding(bottom = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        val accepted = duel.status == "accepted"
                        Label(if (accepted) "Duelo programado" else "Esperando respuesta del rival", 11, Purple,
                            modifier = Modifier.weight(1f))
                        DuelButton(if (accepted) "Cancelar duelo" else "Cancelar reto", busy, false) { act(DuelAction.Cancel) }
                    }
                }
            }
        }
    }
}

@Composable
private fun DuelDetail(icon: Int, title: String, value: String, modifier: Modifier = Modifier, subtitle: String = "") {
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(9.dp)) {
        Box(Modifier.size(33.dp).background(Purple.copy(alpha = .08f), RoundedCornerShape(8.dp)), contentAlignment = Alignment.Center) {
            Glyph(icon, 17)
        }
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Label(title, 10, Slate, FontWeight.Black)
            Label(value.ifBlank { "—" }, 13, weight = FontWeight.Black)
            if (subtitle.isNotBlank()) Label(subtitle, 11, Slate)
        }
    }
}

@Composable
private fun DuelButton(title: String, busy: Boolean, primary: Boolean = true, icon: Int? = null, action: () -> Unit) {
    val shape = RoundedCornerShape(11.dp)
    val color = if (primary) Color.White else Purple
    val surface = if (primary) Modifier.background(Brand) else Modifier.background(Color.White)
    Row(Modifier.heightIn(min = 40.dp).clip(shape).then(surface).clickable(enabled = !busy, onClick = action)
        .padding(horizontal = 10.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        if (icon != null) Glyph(icon, 14, color)
        Label(title, 12, color, FontWeight.Black, align = TextAlign.Center)
    }
}

@Composable
private fun ResultEditor(duel: Duel, session: SessionModel, close: () -> Unit) {
    val count = duel.setsToWin.coerceIn(1, 3)
    val mine = remember(duel.id) {
        mutableStateListOf<String>().apply {
            repeat(count * 2 - 1) { index ->
                val raw = duel.games.getOrNull(index)
                add(raw?.let { if (duel.received) it.challenged.toString() else it.challenger.toString() }.orEmpty())
            }
        }
    }
    val theirs = remember(duel.id) {
        mutableStateListOf<String>().apply {
            repeat(count * 2 - 1) { index ->
                val raw = duel.games.getOrNull(index)
                add(raw?.let { if (duel.received) it.challenger.toString() else it.challenged.toString() }.orEmpty())
            }
        }
    }
    val games = resultGames(mine, theirs, duel.received, count)
    Sheet(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Label("Registrar resultado", 22, weight = FontWeight.Black)
                Label("Completa los sets jugados. Cada set se gana a 11 con dos puntos de diferencia.", 13, Slate)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Label("Set", 12, modifier = Modifier.width(32.dp))
                    Label("Tú", 12, modifier = Modifier.weight(1f), align = TextAlign.Center)
                    Label(duel.rival?.name ?: "Rival", 12, modifier = Modifier.weight(1f), align = TextAlign.Center)
                }
                repeat(count * 2 - 1) { index ->
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Label((index + 1).toString(), 13, modifier = Modifier.width(32.dp))
                        ScoreField(mine[index], { mine[index] = it }, "Tus puntos en set ${index + 1}", Modifier.weight(1f))
                        ScoreField(theirs[index], { theirs[index] = it }, "Puntos del rival en set ${index + 1}", Modifier.weight(1f))
                    }
                }
                session.error?.let { Label(it, 13, Rose) }
                Primary(if (session.busy) "Guardando…" else "Enviar resultado", games != null && !session.busy) {
                    games?.let { session.report(duel, it, close) }
                }
            }
        }
}

private fun resultGames(mine: List<String>, theirs: List<String>, received: Boolean, needed: Int): List<Game>? {
    var myWins = 0
    var rivalWins = 0
    val result = mutableListOf<Game>()
    for (index in 0 until needed * 2 - 1) {
        val me = mine[index].toIntOrNull() ?: return null
        val them = theirs[index].toIntOrNull() ?: return null
        val game = if (received) Game(them, me) else Game(me, them)
        if (!game.valid) return null
        result += game
        if (me > them) myWins++ else rivalWins++
        if (myWins == needed || rivalWins == needed) return result
    }
    return null
}

@Composable
private fun ScoreField(value: String, change: (String) -> Unit, label: String, modifier: Modifier) {
    BasicTextField(value, { if (it.length <= 2 && it.all(Char::isDigit)) change(it) },
        modifier.background(Color.White, RoundedCornerShape(8.dp)).padding(10.dp)
            .semantics { contentDescription = label }, singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        textStyle = TextStyle(color = Ink, fontFamily = Nunito, fontWeight = FontWeight.Black, textAlign = TextAlign.Center))
}

@Composable
private fun Challenge(player: Player, rival: Player, session: SessionModel, preferredRanked: Boolean?,
    done: (java.time.Instant) -> Unit) {
    var options by remember(rival.id) { mutableStateOf<Pair<Int, Catalog>?>(null) }
    var failure by remember(rival.id) { mutableStateOf<String?>(null) }
    var reload by remember { mutableIntStateOf(0) }
    var mode by remember { mutableIntStateOf(0) }
    var type by remember { mutableIntStateOf(0) }
    var venue by remember { mutableIntStateOf(0) }
    var wager by remember { mutableStateOf("") }
    var quote by remember { mutableStateOf<EnergyBalance?>(null) }
    var energyError by remember { mutableStateOf<String?>(null) }
    var checkingEnergy by remember { mutableStateOf(false) }
    var retryEnergy by remember { mutableIntStateOf(0) }
    var date by remember { mutableStateOf(java.time.ZonedDateTime.now().plusHours(1).withSecond(0).withNano(0)) }
    val context = androidx.compose.ui.platform.LocalContext.current

    LaunchedEffect(rival.id, reload) {
        failure = null
        try {
            val loaded = session.challengeOptions(rival)
            if (type == 0 && preferredRanked != null) {
                val catalog = loaded.second
                type = catalog.types.firstOrNull { it.code == if (preferredRanked) "ranked" else "friendly" }?.id ?: 0
            }
            if (wager.isEmpty()) wager = loaded.second.minWager?.toString().orEmpty()
            options = loaded
        } catch (cancelled: kotlinx.coroutines.CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            failure = "No se pudo cargar la información del reto."
        }
    }

    val zoneId = options?.second?.energyTimezone ?: session.profile?.energy?.timezone
    val zone = zoneId?.let { runCatching { java.time.ZoneId.of(it) }.getOrNull() }
    val scheduled = zone?.let { date.withZoneSameInstant(it) } ?: date
    val day = zone?.let { scheduled.toLocalDate().toString() }
    val lifecycle = androidx.lifecycle.compose.LocalLifecycleOwner.current.lifecycle
    var active by remember(lifecycle) { mutableStateOf(lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) }
    DisposableEffect(lifecycle) {
        val observer = LifecycleEventObserver { _, _ -> active = lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED) }
        lifecycle.addObserver(observer)
        onDispose { lifecycle.removeObserver(observer) }
    }
    LaunchedEffect(day, active, retryEnergy, session.duels, session.profile?.energy) {
        if (!active || day == null) return@LaunchedEffect
        checkingEnergy = true
        energyError = null
        quote = null
        try {
            quote = session.energy(day)
        } catch (cancelled: kotlinx.coroutines.CancellationException) {
            throw cancelled
        } catch (error: Exception) {
            energyError = (error as? ApiError)?.message ?: "No se pudo consultar la energía para ese día."
        } finally {
            checkingEnergy = false
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Label("Retar 1 vs 1", 24, weight = FontWeight.Black)
            Label("Configura los detalles del partido y envía tu desafío.", 14, Slate)
        }
        Sheet(Modifier.fillMaxWidth(), gradient = true, radius = 26.dp) {
            Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Challenger(player, "TÚ", Modifier.weight(1f))
                Box(Modifier.padding(top = 40.dp).size(42.dp).background(Color.White, CircleShape)
                    .border(2.dp, Purple.copy(alpha = .12f), CircleShape), contentAlignment = Alignment.Center) {
                    Label("VS", 14, Purple, FontWeight.Black)
                }
                Challenger(rival, "RIVAL", Modifier.weight(1f))
            }
        }
        val loaded = options
        if (loaded == null) {
            val error = failure
            if (error != null) {
                Sheet(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp)) {
                        Label(error, 13, Rose)
                        TextButton(onClick = { reload++ }) { Label("Reintentar", 13, Purple) }
                    }
                }
            } else CircularProgressIndicator(Modifier.size(24.dp).align(Alignment.CenterHorizontally), color = Purple)
        } else {
            val (rivalId, catalog) = loaded
            val selectedType = catalog.types.firstOrNull { it.id == type }
            val ranked = selectedType?.ranked == true
            val cap = maxOf(catalog.minWagerCap, minOf(player.score, rival.score))
            val minimum = catalog.minWager
            val score = if (ranked) wager.toIntOrNull() else 0
            val validWager = !ranked || (minimum != null && score != null && score >= minimum && score <= cap)
            val energy = quote?.takeIf { !checkingEnergy && it.date == day }
            val cost = selectedType?.energyCost
            val affordable = cost != null && energy != null && cost <= energy.available
            if (ranked && score != null && score > 0) {
                Sheet(Modifier.fillMaxWidth()) {
                    Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        MatchPoints("SI GANAS", "+$score pts", Mint, Modifier.weight(1f))
                        Box(Modifier.width(1.dp).height(36.dp).background(Purple.copy(alpha = .10f)))
                        MatchPoints("SI PIERDES", "−$score pts", Rose, Modifier.weight(1f))
                    }
                }
            } else if (type > 0 && !ranked) {
                Sheet(Modifier.fillMaxWidth()) {
                    Label("El resultado se registra sin mover puntos.", 13, Slate,
                        modifier = Modifier.padding(14.dp))
                }
            }
            Sheet(Modifier.fillMaxWidth()) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(13.dp)) {
                    ChallengeSection("1", "TIPO DE PARTIDA")
                    catalog.types.forEach { option ->
                        val chosen = type == option.id
                        val shape = RoundedCornerShape(13.dp)
                        Row(Modifier.fillMaxWidth().heightIn(min = 52.dp).clip(shape)
                            .background(if (chosen) Purple.copy(alpha = .08f) else Color.White)
                            .border(1.dp, if (chosen) Purple else Slate.copy(alpha = .10f), shape)
                            .clickable { type = option.id }.padding(9.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(36.dp).background(Purple.copy(alpha = .09f), RoundedCornerShape(10.dp)),
                                contentAlignment = Alignment.Center) {
                                Glyph(if (option.ranked) R.drawable.icon_chart else R.drawable.icon_users, 18)
                            }
                            Column(Modifier.weight(1f)) {
                                Label(option.name, 14, weight = FontWeight.Black)
                                option.energyCost?.let {
                                    Label(if (it == 0) "Sin costo de energía" else "Costo de energía: $it", 11, Slate)
                                }
                            }
                            RadioButton(selected = chosen, onClick = null, modifier = Modifier.padding(end = 6.dp))
                        }
                    }
                    ChallengeSection("2", "DETALLES")
                    var expanded by remember { mutableIntStateOf(0) }
                    ChallengeChoice("Modalidad", R.drawable.icon_trophy, catalog.modes, mode, expanded == 1,
                        { expanded = if (expanded == 1) 0 else 1 }) { mode = it; expanded = 0 }
                    ChallengeChoice("Ubicación / Club", R.drawable.icon_mappin, catalog.venues, venue, expanded == 2,
                        { expanded = if (expanded == 2) 0 else 2 }) { venue = it; expanded = 0 }
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        FieldCaption("Fecha y hora", R.drawable.icon_clock)
                        Row(Modifier.fillMaxWidth().heightIn(min = 46.dp).clip(RoundedCornerShape(12.dp))
                            .background(Color.White).clickable {
                                android.app.DatePickerDialog(context, { _, year, month, day ->
                                    val picked = java.time.LocalDate.of(year, month + 1, day)
                                    android.app.TimePickerDialog(context, { _, hour, minute ->
                                        val time = java.time.LocalTime.of(hour, minute)
                                        date = java.time.ZonedDateTime.of(picked, time, scheduled.zone)
                                    }, scheduled.hour, scheduled.minute, false).show()
                                }, scheduled.year, scheduled.monthValue - 1, scheduled.dayOfMonth).apply {
                                    datePicker.minDate = java.time.LocalDate.now(scheduled.zone)
                                        .atStartOfDay(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli()
                                }.show()
                            }.padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                            val format = java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")
                            Label(scheduled.format(format), 14)
                            Glyph(R.drawable.icon_calendar, 16, Slate)
                        }
                    }
                    if (ranked) {
                        Field("Apuesta (pts)", "0", wager, { wager = it }, R.drawable.icon_coins, KeyboardType.Number)
                        if (minimum != null) Label("Apuesta de $minimum a $cap pts.", 11, Slate)
                    }
                    when {
                        zone == null -> Label("El servidor aún no proporciona la configuración de energía.", 12, Rose)
                        energy != null -> {
                            Label("Energía para ${energy.date}: ${energy.available}/${energy.max} · ${zone.id}", 13, Blue, FontWeight.Black)
                            if (cost != null && cost > energy.available) {
                                Label("Energía insuficiente para ese día. Necesitas $cost.", 12, Rose)
                            }
                        }
                        energyError != null -> {
                            Label(energyError.orEmpty(), 12, Rose)
                            TextButton(onClick = { retryEnergy++ }) { Label("Reintentar consulta de energía", 12, Purple) }
                        }
                        else -> Label("Consultando energía…", 12, Slate)
                    }
                    session.error?.let { Label(it, 13, Rose) }
                    Primary(if (session.busy) "Enviando…" else "Enviar reto",
                        !session.busy && mode > 0 && venue > 0 && type > 0 &&
                        date.toInstant().isAfter(java.time.Instant.now()) && validWager && affordable) {
                        score?.let {
                            val scheduled = date.toInstant()
                            session.challenge(rivalId, mode, venue, type, scheduled, it) { done(scheduled) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Challenger(player: Player, caption: String, modifier: Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(5.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Label(caption, 10, Slate, FontWeight.Black)
        Box(contentAlignment = Alignment.BottomCenter) {
            Avatar(player.avatar, 63)
            Label("LV ${player.level}", 9, Color.White, FontWeight.Black,
                Modifier.background(Purple, CircleShape).padding(horizontal = 7.dp, vertical = 3.dp))
        }
        Label(player.fullName, 13, weight = FontWeight.Black, lines = 2, align = TextAlign.Center)
        if (player.style.isNotBlank()) Label(player.style, 11, Purple)
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
            CountryFlag(player, 13)
            Label("${player.score} pts", 11, Slate)
        }
    }
}

@Composable
private fun MatchPoints(title: String, value: String, color: Color, modifier: Modifier) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Label(title, 10, Slate, FontWeight.Black)
        Label(value, 16, color, FontWeight.Black)
    }
}

@Composable
private fun ChallengeSection(number: String, title: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(24.dp).background(Purple.copy(alpha = .09f), RoundedCornerShape(7.dp)),
            contentAlignment = Alignment.Center) { Label(number, 11, Purple, FontWeight.Black) }
        Label(title, 13, weight = FontWeight.Black)
    }
}

@Composable
private fun FieldCaption(title: String, icon: Int) {
    Row(horizontalArrangement = Arrangement.spacedBy(7.dp), verticalAlignment = Alignment.CenterVertically) {
        Glyph(icon, 16)
        Label(title, 13, weight = FontWeight.Black)
    }
}

@Composable
private fun ChallengeChoice(title: String, icon: Int, options: List<Choice>, selected: Int, expanded: Boolean,
    toggle: () -> Unit, choose: (Int) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        FieldCaption(title, icon)
        val value = options.firstOrNull { it.id == selected }?.name ?: "Selecciona"
        Row(Modifier.fillMaxWidth().heightIn(min = 46.dp).clip(RoundedCornerShape(12.dp)).background(Color.White)
            .clickable(onClick = toggle).semantics { contentDescription = "$title: $value" }.padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Label(value, 14)
            Label(if (expanded) "⌃" else "⌄", 16, Slate)
        }
        if (expanded) options.forEach { option ->
            Row(Modifier.fillMaxWidth().heightIn(min = 44.dp).clip(RoundedCornerShape(10.dp))
                .background(Purple.copy(alpha = .06f)).clickable { choose(option.id) }.padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Label(option.name, 13)
                if (option.id == selected) Label("✓", 14, Purple)
            }
        }
    }
}

private enum class ProgressionPage { Energy, Missions, Notices }
@Composable
private fun EnergyDetails(session: SessionModel) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Label("Energía diaria", 24, weight = FontWeight.Black)
        val energy = session.profile?.energy
        if (energy != null) {
            Sheet(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Label("${energy.available}/${energy.max} disponibles", 20, Blue, FontWeight.Black)
                    Label("Pendiente: ${energy.pending} · Reservada: ${energy.reserved} · Consumida: ${energy.consumed}", 14, Slate)
                    Label("Se renueva a medianoche (${energy.timezone}).", 13, Slate)
                }
            }
        } else {
            Label("No se pudo consultar la energía.", 14, Slate)
        }
        session.error?.let { Label(it, 13, Rose) }
        Row(Modifier.heightIn(min = 44.dp).clip(CircleShape).background(Purple.copy(alpha = .09f))
            .clickable(enabled = !session.busy, role = Role.Button, onClick = session::refreshEnergy)
            .padding(horizontal = 14.dp), horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Label("↻", 17, Purple, FontWeight.Black, Modifier.clearAndSetSemantics {})
            Label("Actualizar energía", 13, Purple, FontWeight.Black)
        }
        Label("Consulta tu saldo actual. La energía se repone automáticamente.", 12, Slate)
    }
}

private enum class MissionDestination { Ranked, Friendly, Rivals, ActiveDuels, Profile }

private enum class MissionBoard(val label: String) { Daily("Diarios"), Milestones("Hitos") }

private enum class MissionStatus(val label: String) {
    Complete("Completado"),
    Pending("Pendiente"),
    Unavailable("Validación pendiente"),
}

private data class Mission(val id: String, val title: String, val detail: String, val points: Int, val status: MissionStatus) {
    val cardTitle: String
        get() = when (id) {
            "H03" -> "Primer duelo"
            "H01" -> "Verifica tu celular"
            "H02" -> "Estilo de juego"
            else -> title
        }
}

@Composable
private fun MissionCatalog(player: Player, session: SessionModel, marked: Set<String>,
    openDestination: (MissionDestination) -> Unit, simulate: (String) -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val claims = remember(context, player.id) {
        context.getSharedPreferences("tennisduels.demo.claims.${player.id}", android.content.Context.MODE_PRIVATE)
    }
    var claimed by remember(claims) { mutableStateOf(claims.all.mapValues { it.value as? Int ?: 0 }) }
    var detailId by rememberSaveable { mutableStateOf<String?>(null) }
    val zone = remember { java.time.ZoneId.of("America/Lima") }
    val date by produceState(initialValue = java.time.LocalDate.now(zone), key1 = zone) {
        while (true) {
            value = java.time.LocalDate.now(zone)
            kotlinx.coroutines.delay(60_000)
        }
    }

    val today = session.duels.filter { duel ->
        duel.status == "completed" && runCatching {
            OffsetDateTime.parse(duel.completedAt).atZoneSameInstant(zone).toLocalDate() == date
        }.getOrDefault(false)
    }
    val rivals = today.mapNotNull { it.rival?.id }.toSet().size
    val currentUser = session.profile?.userId
    val rankedWin = currentUser != null && today.any { it.ranked && it.winnerId == currentUser }
    fun status(done: Boolean?) = when {
        done == true -> MissionStatus.Complete
        done == false -> MissionStatus.Pending
        else -> MissionStatus.Unavailable
    }
    val daily = listOf(
        Mission("D01", "Completa un duelo rankeado", "Termina un duelo rankeado y confirma el resultado.", 15, status(today.any { it.ranked })),
        Mission("D02", "Completa un duelo amistoso", "Termina un amistoso y confirma el resultado.", 15, status(today.any { it.typeCode == "friendly" })),
        Mission("D04", "Entrena durante 20 minutos", "Registra un entrenamiento de al menos 20 minutos.", 15, status(null)),
        Mission("D08", "Agrega un nuevo amigo", "La primera solicitud de amistad entre ambas cuentas debe estar aceptada.", 5, status(null)),
        Mission("D09", "Completa un partido sin abandonar", "Termina un partido confirmado y sin sanción.", 15, status(null)),
        Mission("D10", "Gana un duelo rankeado", "Tu victoria debe quedar confirmada.", 15, status(rankedWin)),
        Mission("D11", "Juega contra 2 rivales diferentes", "${minOf(2, rivals)}/2 rivales en duelos confirmados.", 15, status(rivals >= 2)),
    )
    val played = (session.summary?.completed ?: 0) > 0 || session.duels.any { it.status == "completed" }
    val unique = listOf(
        Mission("H03", "Completa tu primer duelo", "Confirma el resultado de tu primer partido.", 15, status(played)),
        Mission("H01", "Verifica tu número de celular", "Confirma tu número con un código de verificación.", 15, status(null)),
        Mission("H02", "Elige tu estilo de juego", "Guarda un estilo válido en tu perfil.", 25, status(player.style.isNotBlank())),
    )

    var board by rememberSaveable { mutableStateOf(MissionBoard.Daily) }
    val isDaily = board == MissionBoard.Daily
    val current = if (isDaily) daily else unique
    val period = if (isDaily) date.toString() else "único"
    val complete = current.count { it.status == MissionStatus.Complete }
    val tested = current.count { "$period-${it.id}" in marked }

    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Label(if (isDaily) "Retos diarios" else "Hitos", 26, Ink, FontWeight.Black,
            Modifier.semantics { heading() })
        Row(Modifier.fillMaxWidth().background(Glass.copy(alpha = .50f), RoundedCornerShape(16.dp))
            .padding(4.dp).selectableGroup(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            MissionBoard.entries.forEach { option ->
                val chosen = board == option
                Box(Modifier.weight(1f).heightIn(min = 48.dp).clip(RoundedCornerShape(12.dp))
                    .background(if (chosen) Color.White else Color.Transparent)
                    .selectable(selected = chosen, role = Role.Tab, onClick = { board = option })
                    .padding(horizontal = 8.dp, vertical = 8.dp), contentAlignment = Alignment.Center) {
                    Label(option.label, 14, if (chosen) Purple else Slate, FontWeight.Black)
                }
            }
        }
        MissionProgress(current.size, complete, tested, claimed.values.sum(), isDaily)
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val columns = if (maxWidth >= 312.dp && LocalDensity.current.fontScale < 1.3f) 2 else 1
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                current.chunked(columns).forEach { row ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        row.forEach { mission ->
                            val key = "$period-${mission.id}"
                            val redeemed = key in claimed
                            val unlocked = redeemed || mission.status == MissionStatus.Complete || key in marked
                            val destination = when (mission.id) {
                                "D01", "D10" -> MissionDestination.Ranked
                                "D02" -> MissionDestination.Friendly
                                "D09" -> MissionDestination.ActiveDuels
                                "D11", "H03" -> MissionDestination.Rivals
                                "H02" -> MissionDestination.Profile.takeIf { player.style.isNotBlank() }
                                else -> null
                            }
                            MissionCard(mission, unlocked, redeemed, columns == 2, Modifier.weight(1f),
                                openLabel = if (destination == null) "Ver detalle" else "Ir a la actividad",
                                openDetails = {
                                    if (destination == null) detailId = mission.id else openDestination(destination)
                                }) {
                                if (unlocked && !claims.contains(key)) {
                                    claims.edit().putInt(key, mission.points).apply()
                                    claimed = claimed + (key to mission.points)
                                }
                            }
                        }
                        if (row.size < columns) Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
        session.error?.let { Label(it, 13, Rose) }
    }
    current.firstOrNull { it.id == detailId }?.let { mission ->
        val key = "$period-${mission.id}"
        androidx.compose.ui.window.Dialog(
            onDismissRequest = { detailId = null },
            properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false),
        ) {
            Surface(Modifier.fillMaxSize(), color = Color.White) {
                Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp)) {
                    BackLink("Volver") { detailId = null }
                    Label(mission.title, 24, Ink, FontWeight.Black, Modifier.semantics { heading() })
                    Label(mission.detail, 15, Slate, FontWeight.Normal)
                    Label("Esta función aún no está disponible en la app.", 13, Slate)
                    if (mission.status != MissionStatus.Complete && key !in marked && key !in claimed) {
                        Primary("Simular finalización", true) {
                            simulate(key)
                            detailId = null
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MissionProgress(total: Int, complete: Int, tested: Int, points: Int, daily: Boolean) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(Modifier.clearAndSetSemantics { contentDescription = "$complete de $total completados" },
            horizontalArrangement = Arrangement.spacedBy(7.dp), verticalAlignment = Alignment.CenterVertically) {
            Label("$complete de $total", 18, Purple, FontWeight.Black)
            Label("completados", 14)
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            repeat(total) { index ->
                val tint = if (index < complete) Purple else Lilac
                Box(Modifier.weight(1f).height(6.dp).background(tint, CircleShape))
            }
        }
        Label(if (daily) "Se renuevan a medianoche (Lima)" else "Se completan una sola vez", 12, Slate, FontWeight.Normal)
        if (tested > 0 || points > 0) {
            Label("Prueba: $tested de $total simulados · $points pts canjeados", 12, Slate)
        }
    }
}

@Composable
private fun MissionCard(mission: Mission, unlocked: Boolean, claimed: Boolean, compact: Boolean,
    modifier: Modifier, openLabel: String, openDetails: () -> Unit, claim: () -> Unit) {
    val shape = RoundedCornerShape(20.dp)
    val canClaim = unlocked && !claimed
    Column(modifier.clip(shape).background(Color.White).border(1.dp, Lilac, shape).padding(9.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(Modifier.fillMaxWidth().clickable(role = Role.Button, onClickLabel = openLabel, onClick = openDetails)
            .semantics {
                contentDescription = "${mission.title}, ${if (unlocked) "Completado" else mission.status.label}, ${mission.points} puntos"
            }) {
            Column(Modifier.fillMaxWidth()) {
                Box(Modifier.fillMaxWidth().padding(top = 14.dp).clearAndSetSemantics {}) {
                    if (mission.id.startsWith("H")) {
                        MilestoneIllustration(mission.id, unlocked)
                    } else {
                        MissionIllustration(mission.id, unlocked)
                    }
                }
                Box(Modifier.fillMaxWidth().padding(top = 6.dp).heightIn(min = 36.dp).clearAndSetSemantics {},
                    contentAlignment = Alignment.Center) {
                    Text(mission.cardTitle, color = Ink, fontFamily = Nunito, fontWeight = FontWeight.Black,
                        fontSize = 14.sp, lineHeight = 17.sp, maxLines = if (compact) 2 else Int.MAX_VALUE,
                        minLines = if (compact) 2 else 1, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center)
                }
            }
            Box(Modifier.align(Alignment.TopEnd).size(34.dp).background(if (unlocked) Lilac else Color(0xFFEBEBEB), CircleShape)
                .clearAndSetSemantics {}, contentAlignment = Alignment.Center) {
                Label(mission.points.toString(), 14, if (unlocked) Purple else Slate, FontWeight.Black)
            }
        }
        Box(Modifier.fillMaxWidth().heightIn(min = 48.dp).clip(RoundedCornerShape(12.dp))
            .background(if (canClaim) Purple else Color(0xFFE8E8E8))
            .clickable(enabled = canClaim, role = Role.Button, onClick = claim).padding(horizontal = 4.dp, vertical = 4.dp),
            contentAlignment = Alignment.Center) {
            Label(if (claimed) "Canjeados" else "Canjear puntos", 13, if (canClaim) Color.White else Slate, FontWeight.Black,
                align = TextAlign.Center)
        }
    }
}

@Composable
private fun MilestoneIllustration(id: String, unlocked: Boolean) {
    Canvas(Modifier.fillMaxWidth().height(124.dp)) {
        val factor = minOf(size.width, size.height) / 120f
        val origin = Offset((size.width - 120 * factor) / 2, (size.height - 120 * factor) / 2)
        fun color(argb: Long): Color {
            val paint = Color(argb)
            if (unlocked) return paint
            val gray = .22f * paint.red + .70f * paint.green + .08f * paint.blue
            return Color(gray, gray, gray)
        }
        fun ellipse(x: Float, y: Float, w: Float, h: Float, argb: Long) {
            drawOval(color(argb), origin + Offset(x * factor, y * factor), Size(w * factor, h * factor))
        }
        fun rounded(x: Float, y: Float, w: Float, h: Float, r: Float, argb: Long) {
            drawRoundRect(color(argb), origin + Offset(x * factor, y * factor), Size(w * factor, h * factor),
                CornerRadius(r * factor))
        }
        fun path(points: List<Offset>, closed: Boolean) = Path().apply {
            val first = origin + points.first() * factor
            moveTo(first.x, first.y)
            points.drop(1).forEach { point ->
                val current = origin + point * factor
                lineTo(current.x, current.y)
            }
            if (closed) close()
        }
        fun polygon(argb: Long, points: List<Offset>) {
            drawPath(path(points, true), color(argb))
        }
        fun stroke(argb: Long, width: Float, points: List<Offset>) {
            drawPath(path(points, false), color(argb), style = Stroke(width * factor))
        }

        when (id) {
            "H03" -> {
                polygon(0xFF492194, listOf(Offset(19f, 10f), Offset(48f, 10f), Offset(72f, 49f), Offset(47f, 59f)))
                polygon(0xFF712ADE, listOf(Offset(69f, 10f), Offset(101f, 10f), Offset(74f, 59f), Offset(49f, 59f)))
                polygon(0xFF9E61F0, listOf(Offset(77f, 10f), Offset(90f, 10f), Offset(65f, 53f), Offset(58f, 48f)))
                polygon(0xFF8851D9, listOf(Offset(25f, 10f), Offset(35f, 10f), Offset(59f, 51f), Offset(51f, 55f)))
                rounded(45f, 51f, 30f, 10f, 4f, 0xFF9C6216)
                stroke(0xFFD18B29, 2.0f, listOf(Offset(29f, 99f), Offset(20f, 88f), Offset(15f, 74f), Offset(16f, 64f)))
                stroke(0xFFD18B29, 2.0f, listOf(Offset(91f, 99f), Offset(100f, 88f), Offset(105f, 74f), Offset(104f, 64f)))
                ellipse(12f, 62f, 7f, 12f, 0xFFE9A836)
                ellipse(10f, 73f, 7f, 12f, 0xFFE9A836)
                ellipse(15f, 84f, 7f, 12f, 0xFFE9A836)
                ellipse(21f, 91f, 7f, 12f, 0xFFE9A836)
                ellipse(101f, 62f, 7f, 12f, 0xFFE9A836)
                ellipse(103f, 73f, 7f, 12f, 0xFFE9A836)
                ellipse(98f, 84f, 7f, 12f, 0xFFE9A836)
                ellipse(92f, 91f, 7f, 12f, 0xFFE9A836)
                ellipse(30f, 54f, 60f, 57f, 0xFFB5791F)
                ellipse(31f, 54f, 58f, 53f, 0xFFFFC147)
                ellipse(37f, 59f, 46f, 44f, 0xFFFFE890)
                ellipse(41f, 63f, 38f, 36f, 0xFFF6B635)
                polygon(0xFFA86C18, listOf(Offset(54f, 78f), Offset(59f, 83f), Offset(51f, 93f), Offset(46f, 93f), Offset(46f, 88f)))
                ellipse(52f, 68f, 18f, 17f, 0xFFB9791D)
                ellipse(68f, 85f, 8f, 8f, 0xFFAB6B19)
            }
            "H01" -> {
                rounded(38f, 14f, 47f, 89f, 11f, 0xFF393455)
                rounded(42f, 18f, 39f, 81f, 8f, 0xFFE0D8F4)
                polygon(0xFFEBE7F9, listOf(Offset(42f, 30f), Offset(80f, 18f), Offset(80f, 39f), Offset(42f, 63f)))
                rounded(53f, 23f, 17f, 4f, 2f, 0xFF423B65)
                polygon(0xFFFFFFFF, listOf(Offset(75f, 52f), Offset(96f, 59f), Offset(95f, 75f), Offset(90f, 86f), Offset(76f, 94f), Offset(62f, 86f), Offset(56f, 75f), Offset(56f, 59f)))
                polygon(0xFF8B4AFA, listOf(Offset(75f, 56f), Offset(92f, 62f), Offset(91f, 74f), Offset(87f, 83f), Offset(76f, 90f), Offset(65f, 83f), Offset(60f, 74f), Offset(60f, 62f)))
                ellipse(72f, 65f, 8f, 8f, 0xFFFFFFFF)
                rounded(74f, 69f, 4f, 10f, 1f, 0xFFFFFFFF)
            }
            "H02" -> {
                ellipse(58f, 45f, 51f, 51f, 0xFFAD83F1)
                ellipse(64f, 51f, 39f, 39f, 0xFFEEE4FE)
                ellipse(70f, 57f, 27f, 27f, 0xFFB993F3)
                ellipse(76f, 63f, 15f, 15f, 0xFFF5EFFF)
                ellipse(80f, 67f, 7f, 7f, 0xFF8552CF)
                polygon(0xFF492393, listOf(Offset(34f, 63f), Offset(41f, 69f), Offset(25f, 88f), Offset(18f, 88f), Offset(16f, 83f)))
                ellipse(23f, 21f, 52f, 51f, 0xFF5928AD)
                ellipse(24f, 21f, 49f, 47f, 0xFF8F45F0)
                ellipse(29f, 24f, 39f, 37f, 0xFFA46AF4)
                ellipse(35f, 29f, 27f, 24f, 0xFF9A57F2)
                ellipse(63f, 88f, 15f, 15f, 0xFFC1ACE8)
                ellipse(62f, 87f, 14f, 13f, 0xFFF8F3FE)
            }
        }
    }
}

@Composable
private fun MissionIllustration(id: String, unlocked: Boolean) {
    val warm = Color(0xFFAD4F33)
    val teal = Color(0xFF0D7861)
    val (icon, color) = when (id) {
        "D01" -> R.drawable.icon_paddle to Purple
        "D02" -> R.drawable.icon_users to teal
        "D04" -> R.drawable.icon_clock to warm
        "D08" -> R.drawable.icon_user to teal
        "D09" -> R.drawable.icon_calendarcheck to Purple
        "D10" -> R.drawable.icon_trophy to warm
        "D11" -> R.drawable.icon_swords to Purple
        else -> R.drawable.icon_medal to Purple
    }
    Box(Modifier.fillMaxWidth().height(124.dp), contentAlignment = Alignment.Center) {
        Glyph(icon, 62, if (unlocked) color else Color(0xFF777983))
    }
}

@Composable
private fun NotificationInbox(notices: List<DuelNotice>, foreground: Boolean, open: (DuelNotice) -> Unit,
    readAll: () -> Unit, simulate: (String, String) -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    var enabled by remember { mutableStateOf(DeviceNotices.enabled(context)) }
    var requested by rememberSaveable { mutableStateOf(false) }
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        enabled = DeviceNotices.enabled(context)
    }
    LaunchedEffect(foreground) {
        if (foreground) enabled = DeviceNotices.enabled(context)
    }
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Label("Notificaciones", 24, weight = FontWeight.Black)
        Sheet(Modifier.fillMaxWidth()) {
            Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Label("Avisos del celular", 15, weight = FontWeight.Black)
                Label("Actívalos para probar los avisos de Rivalia en el sistema.", 13, Slate)
                if (enabled) {
                    Label("Avisos activados", 13, Mint, FontWeight.Black)
                } else {
                    TextButton(onClick = {
                        if (!requested && android.os.Build.VERSION.SDK_INT >= 33 &&
                            context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) !=
                            android.content.pm.PackageManager.PERMISSION_GRANTED) {
                            requested = true
                            permission.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            context.startActivity(android.content.Intent(android.provider.Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                                .putExtra(android.provider.Settings.EXTRA_APP_PACKAGE, context.packageName))
                        }
                    }) { Label(if (requested) "Abrir ajustes" else "Activar avisos del celular", 13, Purple, FontWeight.Black) }
                }
            }
        }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Label("Bandeja", 17, weight = FontWeight.Black, modifier = Modifier.weight(1f))
            if (notices.any { !it.read }) {
                TextButton(onClick = readAll) { Label("Marcar todo como leído", 12, Purple, FontWeight.Black) }
            }
        }
        if (notices.isEmpty()) Label("Aquí verás los avisos sobre tus retos y resultados.", 14, Slate)
        notices.forEach { item ->
            Sheet(Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).clickable { open(item) }) {
                Row(Modifier.fillMaxWidth().padding(13.dp), verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Glyph(R.drawable.icon_bell, 17, if (item.read) Slate else Purple)
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Label(item.title, 14, weight = FontWeight.Black)
                        Label(item.message, 13, Slate)
                        Label(duelDate(item.time.atOffset(java.time.ZoneOffset.UTC).toString(), true), 11, Slate)
                    }
                    if (!item.read) Box(Modifier.padding(top = 5.dp).size(8.dp).background(Purple, CircleShape))
                }
            }
        }
        Label("Probar notificaciones", 17, weight = FontWeight.Black)
        Label("Cada prueba aparece en la bandeja. Con permiso activo, el aviso del celular se envía en tres segundos.", 13, Slate)
        DuelNotice.samples.forEach { (title, message) ->
            Row(Modifier.fillMaxWidth().heightIn(min = 46.dp).clip(RoundedCornerShape(12.dp)).background(Color.White)
                .clickable { simulate(title, message) }.padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                Glyph(R.drawable.icon_bolt, 17)
                Label(title, 14, weight = FontWeight.Black)
            }
        }
    }
}
