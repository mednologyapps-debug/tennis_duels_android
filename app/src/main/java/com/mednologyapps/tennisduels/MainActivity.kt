package com.mednologyapps.tennisduels

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private val session by viewModels<SessionModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        session.openNotice(intent.getStringExtra(DeviceNotices.EXTRA_NOTICE))
        enableEdgeToEdge()
        setContent {
            MaterialTheme(colorScheme = lightColorScheme(primary = Purple, onSurface = Ink)) {
                TennisDuelsScreen(session)
            }
        }
    }
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        session.openNotice(intent.getStringExtra(DeviceNotices.EXTRA_NOTICE))
    }

}

internal class SessionModel : ViewModel() {
    private val api = TennisApi(BuildConfig.API_BASE_URL)
    private var token: String? = null
    val isConfigured = api.isConfigured

    var profile by mutableStateOf<Profile?>(null)
        private set
    var busy by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set
    var styles by mutableStateOf<List<Choice>>(emptyList())
        private set
    var ranking by mutableStateOf<Ranking?>(null)
        private set
    var summary by mutableStateOf<Summary?>(null)
        private set
    var duels by mutableStateOf<List<Duel>>(emptyList())
        private set

    var noticeToOpen by mutableStateOf<String?>(null)
        private set

    fun openNotice(id: String?) {
        if (id != null) noticeToOpen = id
    }

    fun clearNotice() {
        noticeToOpen = null
    }

    fun enter(email: String, password: String, confirmation: String?) = runRequest {
        val newToken = if (confirmation == null) api.login(email.trim(), password)
        else api.register(email.trim(), password, confirmation)

        try {
            profile = api.profile(newToken)
            token = newToken
        } catch (failure: Exception) {
            if (failure is CancellationException) throw failure
            viewModelScope.launch { runCatching { api.logout(newToken) } }
            throw failure
        }
        load(newToken, reuseProfile = true)
    }

    fun complete(name: String, surname: String, gender: String, phone: String, country: String, style: Int) {
        val active = token ?: return
        runRequest {
            api.complete(active, name.trim(), surname.trim(), gender, phone, country, style)
            profile = api.profile(active)
            load(active, reuseProfile = true)
        }
    }

    fun refresh() {
        val active = token ?: return
        runRequest { load(active) }
    }

    fun refreshEnergy() {
        viewModelScope.launch { refreshFromGesture(energyOnly = true) }
    }

    suspend fun refreshFromGesture(energyOnly: Boolean = false) {
        val active = token ?: return
        performRequest {
            if (energyOnly) profile = api.profile(active) else load(active)
        }
    }

    private suspend fun load(active: String, reuseProfile: Boolean = false) = coroutineScope {
        if (profile?.player == null) {
            styles = api.styles(active)
        } else {
            val latestDuels = async { api.duels(active) }
            val latestRanking = async { api.ranking(active) }
            val latestSummary = async { api.summary(active) }
            val latestProfile = if (reuseProfile) null else async { api.profile(active) }
            ranking = latestRanking.await()
            duels = latestDuels.await()
            summary = latestSummary.await()
            latestProfile?.let { profile = it.await() }
        }
    }

    fun act(duel: Duel, action: DuelAction) {
        val active = token ?: return
        runRequest {
            api.transition(duel.id, action, active)
            load(active)
        }
    }

    fun report(duel: Duel, games: List<Game>, done: () -> Unit) {
        val active = token ?: return
        runRequest {
            api.report(duel.id, games, active)
            done()
            load(active)
        }
    }

    suspend fun challengeOptions(player: Player): Pair<Int, Catalog> {
        val active = token ?: throw ApiError("Tu sesión expiró.")
        val rivalId = api.rival(player.uuid, active).userId ?: throw ApiError("Rival no disponible.")
        return rivalId to api.catalog(active)
    }

    fun challenge(rival: Int, mode: Int, venue: Int, type: Int, date: java.time.Instant, wager: Int, done: () -> Unit) {
        val active = token ?: return
        runRequest {
            api.createDuel(rival, mode, venue, type, date, wager, active)
            done()
            load(active)
        }
    }

    suspend fun energy(day: String): EnergyBalance {
        val active = token ?: throw ApiError("Tu sesión expiró.")
        return api.energy(active, day)
    }

    suspend fun observeDuelChanges() {
        val active = token ?: return
        val userId = profile?.userId ?: return
        val url = BuildConfig.REVERB_URL.trim()
        val uri = runCatching { java.net.URI(url) }.getOrNull()
        if (uri?.scheme != "wss" || uri.host == null || uri.userInfo != null) return
        while (token == active) {
            try {
                api.watchDuelChanges(url, userId, active) { checkForDuelNotices() }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                // Foreground polling continues while the connection is unavailable.
            }
            kotlinx.coroutines.delay(10_000)
        }
    }

    suspend fun checkForDuelNotices() {
        val active = token ?: return
        if (ranking == null || busy) return
        val reference = duels
        val profileEnergy = profile?.energy
        try {
            val updated = api.duels(active)
            val account = api.profile(active)
            if (token != active || busy || duels !== reference || profile?.energy != profileEnergy) return
            duels = updated
            profile = account
            if (updated != reference) {
                val latestSummary = api.summary(active)
                if (token == active && !busy && duels === updated) summary = latestSummary
            }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            // The foreground observer retries without interrupting the current screen.
        }
    }

    fun logout() {
        val active = token ?: return
        runRequest {
            try {
                api.logout(active)
            } catch (failure: ApiError) {
                if (failure.status != 401) throw failure
            }
            clearSession()
        }
    }

    private fun clearSession() {
        token = null
        profile = null
        ranking = null
        summary = null
        duels = emptyList()
        styles = emptyList()
    }

    private fun runRequest(action: suspend () -> Unit) {
        viewModelScope.launch { performRequest(action) }
    }

    private suspend fun performRequest(action: suspend () -> Unit) {
        if (busy) return
        busy = true
        error = null
        try {
            action()
        } catch (failure: CancellationException) {
            throw failure
        } catch (failure: ApiError) {
            if (failure.status == 401 && token != null) clearSession()
            error = failure.message
        } catch (_: Exception) {
            error = "No pudimos conectar con Rivalia. Inténtalo de nuevo."
        } finally {
            busy = false
        }
    }
}
