package com.mednologyapps.tennisduels

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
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
import androidx.compose.ui.window.Dialog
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
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(36.dp).shadow(6.dp, RoundedCornerShape(12.dp)).background(Brand, RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center) { Glyph(R.drawable.icon_paddle, 20, Color.White) }
        Row {
            Label("Tennis", 20, weight = FontWeight.Black)
            Text("Duels", style = TextStyle(brush = Brush.horizontalGradient(listOf(Purple, Rose)),
                fontSize = 20.sp, fontFamily = Nunito, fontWeight = FontWeight.Black))
        }
    }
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
    val countries = remember {
        val spanish = Locale("es")
        val order = java.text.Collator.getInstance(spanish)
        Locale.getISOCountries().map { it to Locale("", it).getDisplayCountry(spanish) }
            .sortedWith { left, right -> order.compare(left.second, right.second) }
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
                Picker("País", countries.firstOrNull { it.first == country }?.second.orEmpty(), countries, { country = it })
                Picker("Estilo de juego", session.styles.firstOrNull { it.id == style }?.name ?: "Selecciona tu estilo",
                    session.styles.map { it.id to it.name }, { style = it })
                ErrorState(session)
                Primary(if (session.busy) "Guardando…" else "Finalizar registro",
                    !session.busy && name.isNotBlank() && surname.isNotBlank() && phone.isNotBlank() && gender.isNotEmpty() && style > 0) {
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

@Composable
private fun <T> Picker(title: String, selected: String, values: List<Pair<T, String>>, choose: (T) -> Unit) {
    var visible by remember { mutableStateOf(false) }
    Column {
        Label(title)
        TextButton(onClick = { visible = true }, enabled = values.isNotEmpty()) { Label(selected, 14, Purple) }
        DropdownMenu(expanded = visible, onDismissRequest = { visible = false }, modifier = Modifier.heightIn(max = 320.dp)) {
            values.forEach { (value, label) ->
                DropdownMenuItem(text = { Label(label) }, onClick = { choose(value); visible = false })
            }
        }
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

@Composable
private fun Dashboard(player: Player, session: SessionModel) {
    var tab by rememberSaveable { mutableStateOf(Tab.Home) }
    var rival by remember { mutableStateOf<Player?>(null) }
    var menu by remember { mutableStateOf(false) }
    val pending = session.summary?.pending ?: 0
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
                        .clickable { tab = Tab.Duels }.semantics { contentDescription = "Notificaciones de retos" },
                        contentAlignment = Alignment.Center) {
                        Glyph(R.drawable.icon_bell, 22, Ink)
                        Badge(pending, Modifier.align(Alignment.TopEnd).offset(5.dp, (-5).dp))
                    }
                }
            }
            Row(Modifier.fillMaxWidth().background(Glass.copy(alpha = .46f), RoundedCornerShape(16.dp)).padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Segment("YO", R.drawable.icon_user, tab == Tab.Home, Modifier.weight(1f)) { tab = Tab.Home }
                Segment("RIVALES", R.drawable.icon_users, tab == Tab.Ranking || tab == Tab.Challenge,
                    Modifier.weight(1f)) { tab = Tab.Ranking }
            }
        }
        key(tab) {
            Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)) {
                ErrorState(session)
                if (session.busy && session.ranking == null) {
                    CircularProgressIndicator(Modifier.align(Alignment.CenterHorizontally).size(24.dp), color = Purple)
                }
                when (tab) {
                    Tab.Home -> Home(player, session) { tab = it }
                    Tab.Ranking, Tab.Challenge -> RankingScreen(player, session.ranking) { rival = it }
                    Tab.Duels -> Duels(session)
                    Tab.Tournaments -> Unit
                }
            }
        }
        Row(Modifier.fillMaxWidth().background(Glass), verticalAlignment = Alignment.Bottom) {
            Tab.entries.forEach { item ->
                val color = if (item == Tab.Tournaments) Slate.copy(alpha = .52f)
                    else if (item == tab || item == Tab.Challenge) Purple else Slate
                Column(Modifier.weight(1f).heightIn(min = 72.dp).clickable(enabled = item != Tab.Tournaments) { tab = item }
                    .padding(bottom = 8.dp), horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.Bottom)) {
                    if (item == Tab.Challenge) {
                        Box(Modifier.size(49.dp).shadow(9.dp, CircleShape).background(Brand, CircleShape)
                            .border(4.dp, Color.White, CircleShape), contentAlignment = Alignment.Center) {
                            Glyph(item.icon, 26, Color.White)
                        }
                    } else {
                        Box(Modifier.width(46.dp).height(33.dp).background(
                            if (item == tab) Purple.copy(alpha = .10f) else Color.Transparent, RoundedCornerShape(12.dp)),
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
    rival?.let { selected ->
        Dialog(onDismissRequest = { rival = null }) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = { rival = null }) { Label("Cerrar", color = Color.White) }
                Hero(selected, selected.rank)
            }
        }
    }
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
                Label(player.flag, 18)
                Column {
                    rank?.let { Label("#$it", 15, Purple, FontWeight.Black) }
                    Label(player.country, 11, weight = FontWeight.Black, lines = 1)
                }
            }
        }
    }
}

@Composable
private fun Home(player: Player, session: SessionModel, go: (Tab) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy((-35).dp)) {
            Hero(player, session.ranking?.position)
            Sheet(Modifier.padding(horizontal = 8.dp).fillMaxWidth()) {
                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Metric("RANK POINTS", player.score.toString(), R.drawable.icon_trophy, Gold, Modifier.weight(1f))
                    Box(Modifier.width(1.dp).height(77.dp).background(Purple.copy(alpha = .10f)))
                    Metric("ENERGÍA", "—", R.drawable.icon_bolt, Blue, Modifier.weight(1f))
                    Box(Modifier.width(1.dp).height(77.dp).background(Purple.copy(alpha = .10f)))
                    Metric("RETO DIARIO", "—", R.drawable.icon_calendarcheck, Mint, Modifier.weight(1f))
                }
            }
        }
        Sheet(Modifier.fillMaxWidth()) {
            Row(Modifier.padding(horizontal = 8.dp, vertical = 20.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Quick("Ranking nacional", Tab.Ranking, Purple, Modifier.weight(1f), go)
                Quick("Buscar rival", Tab.Challenge, Blue, Modifier.weight(1f), go)
                Quick("Mis retos", Tab.Duels, Color(0xFFFF6D30), Modifier.weight(1f), go)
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
private fun Quick(title: String, tab: Tab, color: Color, modifier: Modifier, go: (Tab) -> Unit) {
    Column(modifier.clickable { go(tab) }, horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(Modifier.size(50.dp).shadow(6.dp, CircleShape).background(color, CircleShape)
            .border(3.dp, Color.White, CircleShape), contentAlignment = Alignment.Center) {
            Glyph(tab.icon, 25, Color.White)
        }
        Label(title, 11, weight = FontWeight.Black, lines = 2, align = TextAlign.Center)
    }
}

@Composable
private fun RankingScreen(player: Player, board: Ranking?, select: (Player) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Label("Ranking nacional", 24, weight = FontWeight.Black)
            Label("Elige a un rival del ranking para ver su perfil.", 14, Slate)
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
                Label(entry.flag, 12, modifier = Modifier.align(Alignment.BottomEnd).background(Color.White, CircleShape).padding(2.dp))
            }
            Label(entry.shortName, 12, weight = FontWeight.Black, lines = 1, align = TextAlign.Center)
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
            Label(entry.flag, 12, modifier = Modifier.align(Alignment.BottomEnd))
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Label(entry.fullName, 14, weight = FontWeight.Black, lines = 1)
            if (entry.style.isNotBlank()) Label(entry.style, 12, Slate, lines = 1)
        }
        Label(entry.score.toString(), 14, Purple, FontWeight.Black)
        Label("pts", 10, Slate)
    }
}

@Composable
private fun Duels(session: SessionModel) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Label("Mis retos", 24, weight = FontWeight.Black)
        if (session.duels.isEmpty() && !session.busy && session.error == null) {
            Sheet(Modifier.fillMaxWidth()) {
                Column(Modifier.fillMaxWidth().padding(26.dp), horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Glyph(R.drawable.icon_swords, 24)
                    Label("Aún no tienes retos", 16, weight = FontWeight.Black)
                }
            }
        }
        session.duels.forEach { duel ->
            Sheet(Modifier.fillMaxWidth()) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Avatar(duel.rival?.avatar ?: R.drawable.avatar_male, 45)
                    Column(Modifier.weight(1f)) {
                        Label(duel.rival?.fullName ?: "Rival", 15, weight = FontWeight.Black)
                        if (duel.venue.isNotBlank()) Label(duel.venue, 12, Slate)
                    }
                    Label(duel.status, 12, Purple, FontWeight.Black)
                }
            }
        }
    }
}
