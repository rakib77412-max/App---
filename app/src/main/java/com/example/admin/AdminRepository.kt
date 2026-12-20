package com.example.admin

import com.example.data.AppSettings
import com.example.data.AuthSession
import com.example.data.GameItem
import com.example.data.NotificationItem
import com.example.data.PromotionItem
import com.example.data.TournamentItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

/**
 * Direct Firebase RTDB & Auth REST client for the Admin Panel
 * matching admin_dbc9ee81.html paths (project: tournament-bca4a).
 */
class AdminRepository {

    companion object {
        private const val API_KEY = "AIzaSyAnt-8501sSWLFupyT3Yn3R2ROyDNRnO9s"
        private const val DB_BASE = "https://tournament-bca4a-default-rtdb.asia-southeast1.firebasedatabase.app"
        private const val AUTH_BASE = "https://identitytoolkit.googleapis.com/v1"
        private val JSON_MEDIA = "application/json; charset=utf-8".toMediaType()
    }

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .writeTimeout(25, TimeUnit.SECONDS)
        .build()

    @Volatile
    private var idToken: String? = null

    fun setAuthToken(token: String?) {
        idToken = token
    }

    private fun dbUrl(path: String): String {
        val clean = path.trimStart('/').removeSuffix(".json")
        val q = idToken?.takeIf { it.isNotBlank() }?.let {
            "?auth=${URLEncoder.encode(it, "UTF-8")}"
        }.orEmpty()
        return "$DB_BASE/$clean.json$q"
    }

    private suspend fun getRaw(path: String): String = withContext(Dispatchers.IO) {
        val req = Request.Builder().url(dbUrl(path)).get().build()
        client.newCall(req).execute().use { res ->
            val body = res.body?.string().orEmpty()
            if (!res.isSuccessful) throw IllegalStateException(parseError(body, res.code))
            body
        }
    }

    private suspend fun putJson(path: String, json: Any): String = withContext(Dispatchers.IO) {
        val req = Request.Builder()
            .url(dbUrl(path))
            .put(json.toString().toRequestBody(JSON_MEDIA))
            .build()
        client.newCall(req).execute().use { res ->
            val body = res.body?.string().orEmpty()
            if (!res.isSuccessful) throw IllegalStateException(parseError(body, res.code))
            body
        }
    }

    private suspend fun patchJson(path: String, json: JSONObject): String = withContext(Dispatchers.IO) {
        val req = Request.Builder()
            .url(dbUrl(path))
            .patch(json.toString().toRequestBody(JSON_MEDIA))
            .build()
        client.newCall(req).execute().use { res ->
            val body = res.body?.string().orEmpty()
            if (!res.isSuccessful) throw IllegalStateException(parseError(body, res.code))
            body
        }
    }

    private suspend fun postJson(path: String, json: JSONObject): String = withContext(Dispatchers.IO) {
        val req = Request.Builder()
            .url(dbUrl(path))
            .post(json.toString().toRequestBody(JSON_MEDIA))
            .build()
        client.newCall(req).execute().use { res ->
            val body = res.body?.string().orEmpty()
            if (!res.isSuccessful) throw IllegalStateException(parseError(body, res.code))
            body
        }
    }

    private suspend fun deleteNode(path: String) = withContext(Dispatchers.IO) {
        val req = Request.Builder().url(dbUrl(path)).delete().build()
        client.newCall(req).execute().use { res ->
            val body = res.body?.string().orEmpty()
            if (!res.isSuccessful) throw IllegalStateException(parseError(body, res.code))
        }
    }

    private fun parseError(body: String, code: Int): String {
        return try {
            val obj = JSONObject(body)
            obj.optString("error").takeIf { it.isNotBlank() && !it.startsWith("{") }
                ?: obj.optJSONObject("error")?.optString("message")
                ?: "Server error ($code)"
        } catch (_: Exception) {
            "Server error ($code)"
        }
    }

    private fun parseObj(raw: String): JSONObject? {
        val trimmed = raw.trim()
        if (trimmed.isEmpty() || trimmed == "null" || !trimmed.startsWith("{")) return null
        return JSONObject(trimmed)
    }

    // ---------------- Auth & Admin Config ----------------
    suspend fun checkAdminConfig(): AdminConfig {
        val obj = parseObj(getRaw("adminConfig")) ?: return AdminConfig()
        return AdminConfig(
            setupComplete = obj.optBoolean("setupComplete", false),
            adminUid = obj.optString("adminUid", "")
        )
    }

    suspend fun signInAdmin(email: String, password: String): AuthSession = withContext(Dispatchers.IO) {
        val payload = JSONObject()
            .put("email", email.trim())
            .put("password", password)
            .put("returnSecureToken", true)
        val req = Request.Builder()
            .url("$AUTH_BASE/accounts:signInWithPassword?key=$API_KEY")
            .post(payload.toString().toRequestBody(JSON_MEDIA))
            .build()
        client.newCall(req).execute().use { res ->
            val body = res.body?.string().orEmpty()
            if (!res.isSuccessful) throw IllegalStateException(parseError(body, res.code))
            val obj = JSONObject(body)
            val token = obj.getString("idToken")
            setAuthToken(token)
            AuthSession(
                idToken = token,
                refreshToken = obj.optString("refreshToken", ""),
                uid = obj.getString("localId"),
                email = obj.optString("email", email.trim())
            )
        }
    }

    suspend fun setupAdmin(email: String, password: String): AuthSession = withContext(Dispatchers.IO) {
        val payload = JSONObject()
            .put("email", email.trim())
            .put("password", password)
            .put("returnSecureToken", true)
        val req = Request.Builder()
            .url("$AUTH_BASE/accounts:signUp?key=$API_KEY")
            .post(payload.toString().toRequestBody(JSON_MEDIA))
            .build()
        client.newCall(req).execute().use { res ->
            val body = res.body?.string().orEmpty()
            if (!res.isSuccessful) throw IllegalStateException(parseError(body, res.code))
            val obj = JSONObject(body)
            val token = obj.getString("idToken")
            val uid = obj.getString("localId")
            setAuthToken(token)
            putJson(
                "adminConfig",
                JSONObject()
                    .put("setupComplete", true)
                    .put("adminUid", uid)
            )
            AuthSession(
                idToken = token,
                refreshToken = obj.optString("refreshToken", ""),
                uid = uid,
                email = obj.optString("email", email.trim())
            )
        }
    }

    suspend fun claimFirstAdminSession(session: AuthSession) {
        setAuthToken(session.idToken)
        putJson(
            "adminConfig",
            JSONObject()
                .put("setupComplete", true)
                .put("adminUid", session.uid)
        )
    }

    // ---------------- Settings & Theme ----------------
    suspend fun fetchSettings(): AppSettings {
        val obj = parseObj(getRaw("settings")) ?: return AppSettings()
        val themeMap = mutableMapOf<String, String>()
        obj.optJSONObject("theme")?.let { t ->
            t.keys().forEach { k ->
                val v = t.optString(k, "")
                if (v.isNotBlank()) themeMap[k] = v
            }
        }
        return AppSettings(
            appName = obj.optString("appName", "Khelo FreeFire").ifBlank { "Khelo FreeFire" },
            logoUrl = obj.optString("logoUrl", ""),
            minWithdraw = obj.optDouble("minWithdraw", 100.0).let { if (it.isNaN()) 100.0 else it },
            signupBonus = obj.optDouble("signupBonus", 10.0).let { if (it.isNaN()) 10.0 else it },
            referralBonus = obj.optDouble("referralBonus", 5.0).let { if (it.isNaN()) 5.0 else it },
            supportContact = obj.optString("supportContact", "9389660753"),
            bkashNumber = obj.optString("bkashNumber", obj.optString("upiDetails", "01XXXXXXXXX")),
            nagadNumber = obj.optString("nagadNumber", obj.optString("upiDetails", "01XXXXXXXXX")),
            upiDetails = obj.optString("upiDetails", "01XXXXXXXXX"),
            qrCodeUrl = obj.optString("qrCodeUrl", ""),
            telegramHandle = obj.optString("telegramHandle", "khelofreefire_official"),
            telegramUrl = obj.optString("telegramUrl", "https://t.me/khelofreefire_official"),
            policyPrivacy = obj.optString("policyPrivacy", ""),
            policyTerms = obj.optString("policyTerms", ""),
            policyRefund = obj.optString("policyRefund", ""),
            policyFairPlay = obj.optString("policyFairPlay", ""),
            theme = themeMap
        )
    }

    suspend fun saveSettings(s: AppSettings) {
        val json = JSONObject()
            .put("appName", s.appName)
            .put("logoUrl", s.logoUrl)
            .put("minWithdraw", s.minWithdraw)
            .put("signupBonus", s.signupBonus)
            .put("referralBonus", s.referralBonus)
            .put("supportContact", s.supportContact)
            .put("bkashNumber", s.bkashNumber)
            .put("nagadNumber", s.nagadNumber)
            .put("upiDetails", s.upiDetails)
            .put("qrCodeUrl", s.qrCodeUrl)
            .put("telegramHandle", s.telegramHandle)
            .put("telegramUrl", s.telegramUrl)
            .put("policyPrivacy", s.policyPrivacy)
            .put("policyTerms", s.policyTerms)
            .put("policyRefund", s.policyRefund)
            .put("policyFairPlay", s.policyFairPlay)
            .put("lastUpdated", System.currentTimeMillis())
        patchJson("settings", json)
    }

    suspend fun saveTheme(theme: Map<String, String>) {
        val tObj = JSONObject()
        theme.forEach { (k, v) -> tObj.put(k, v) }
        patchJson("settings", JSONObject().put("theme", tObj))
    }

    suspend fun resetTheme() {
        deleteNode("settings/theme")
    }

    // ---------------- Games ----------------
    suspend fun fetchGames(): List<GameItem> {
        val obj = parseObj(getRaw("games")) ?: return emptyList()
        val list = mutableListOf<GameItem>()
        obj.keys().forEach { id ->
            val g = obj.optJSONObject(id) ?: return@forEach
            list.add(
                GameItem(
                    id = id,
                    name = g.optString("name", "Game"),
                    imageUrl = g.optString("imageUrl", ""),
                    order = g.optInt("order", 0)
                )
            )
        }
        return list.sortedBy { it.name.lowercase() }
    }

    suspend fun saveGame(id: String?, name: String, imageUrl: String) {
        val body = JSONObject()
            .put("name", name.trim())
            .put("imageUrl", imageUrl.trim())
            .put("createdAt", System.currentTimeMillis())
        if (id.isNullOrBlank()) postJson("games", body)
        else patchJson("games/$id", body)
    }

    suspend fun deleteGame(id: String) = deleteNode("games/$id")

    // ---------------- Promotions ----------------
    suspend fun fetchPromotions(): List<PromotionItem> {
        val obj = parseObj(getRaw("promotions")) ?: return emptyList()
        val list = mutableListOf<PromotionItem>()
        obj.keys().forEach { id ->
            val p = obj.optJSONObject(id) ?: return@forEach
            list.add(
                PromotionItem(
                    id = id,
                    imageUrl = p.optString("imageUrl", ""),
                    link = p.optString("link", "")
                )
            )
        }
        return list
    }

    suspend fun savePromotion(id: String?, imageUrl: String, link: String) {
        val body = JSONObject()
            .put("imageUrl", imageUrl.trim())
            .put("link", link.trim())
            .put("createdAt", System.currentTimeMillis())
        if (id.isNullOrBlank()) postJson("promotions", body)
        else patchJson("promotions/$id", body)
    }

    suspend fun deletePromotion(id: String) = deleteNode("promotions/$id")

    // ---------------- Tournaments ----------------
    suspend fun fetchTournaments(): List<TournamentItem> {
        val obj = parseObj(getRaw("tournaments")) ?: return emptyList()
        val list = mutableListOf<TournamentItem>()
        obj.keys().forEach { id ->
            val t = obj.optJSONObject(id) ?: return@forEach
            val tags = mutableListOf<String>()
            val tagsArr = t.optJSONArray("tags")
            if (tagsArr != null) {
                for (i in 0 until tagsArr.length()) {
                    tagsArr.optString(i).takeIf { it.isNotBlank() }?.let { tags.add(it) }
                }
            }
            val regCount = t.optJSONObject("registeredPlayers")?.length() ?: 0
            list.add(
                TournamentItem(
                    id = id,
                    gameId = t.optString("gameId", ""),
                    name = t.optString("name", "Tournament"),
                    bannerUrl = t.optString("bannerUrl", ""),
                    entryFee = t.optDouble("entryFee", 0.0).let { if (it.isNaN()) 0.0 else it },
                    prizePool = t.optDouble("prizePool", 0.0).let { if (it.isNaN()) 0.0 else it },
                    perKillPrize = t.optDouble("perKillPrize", 0.0).let { if (it.isNaN()) 0.0 else it },
                    startTime = t.optLong("startTime", 0L),
                    status = t.optString("status", "upcoming"),
                    maxPlayers = t.optInt("maxPlayers", 0),
                    registeredCount = regCount,
                    mode = t.optString("mode", "Solo"),
                    map = t.optString("map", "Bermuda"),
                    tags = tags,
                    description = t.optString("description", ""),
                    prizeDistribution = t.optString("prizeDistribution", ""),
                    roomId = t.optString("roomId", "").takeUnless { it == "null" }.orEmpty(),
                    roomPassword = t.optString("roomPassword", "").takeUnless { it == "null" }.orEmpty(),
                    showIdPass = t.optBoolean("showIdPass", false)
                )
            )
        }
        return list.sortedByDescending { it.startTime }
    }

    suspend fun saveTournament(item: TournamentItem, tagsCsv: String) {
        val now = System.currentTimeMillis()
        val arr = JSONArray()
        tagsCsv.split(",").map { it.trim() }.filter { it.isNotBlank() }.forEach { arr.put(it) }
        val cleanName = item.name.trim()
        val cleanRoomId = item.roomId.trim()
        val cleanRoomPass = item.roomPassword.trim()

        val json = JSONObject()
            .put("gameId", item.gameId)
            .put("name", cleanName)
            .put("bannerUrl", item.bannerUrl.trim())
            .put("entryFee", item.entryFee)
            .put("prizePool", item.prizePool)
            .put("perKillPrize", item.perKillPrize)
            .put("startTime", if (item.startTime > 0L) item.startTime else now + 86_400_000L)
            .put("status", item.status.ifBlank { "upcoming" })
            .put("maxPlayers", item.maxPlayers)
            .put("mode", item.mode.ifBlank { "Solo" })
            .put("map", item.map.ifBlank { "Bermuda" })
            .put("tags", arr)
            .put("description", item.description.trim())
            .put("prizeDistribution", item.prizeDistribution.trim())
            .put("roomId", cleanRoomId)
            .put("roomPassword", cleanRoomPass)
            .put("showIdPass", item.showIdPass)
            .put("updatedAt", now)

        if (item.id.isBlank()) {
            json.put("createdAt", now)
            postJson("tournaments", json)

            // Automatically send global notification to all users about the new tournament
            val entryText = if (item.entryFee > 0) "৳${item.entryFee.toInt()}" else "FREE"
            runCatching {
                postJson(
                    "notifications",
                    JSONObject()
                        .put("title", "নতুন টুর্নামেন্ট যুক্ত হয়েছে! 🎮")
                        .put("message", "$cleanName • প্রাইজ: ৳${item.prizePool.toInt()} • এন্ট্রি: $entryText")
                        .put("timestamp", now)
                        .put("type", "new_tournament")
                )
            }
        } else {
            val prevObj = runCatching { parseObj(getRaw("tournaments/${item.id}")) }.getOrNull()
            val prevRoomId = prevObj?.optString("roomId", "")?.takeUnless { it == "null" }.orEmpty().trim()
            val prevRoomPass = prevObj?.optString("roomPassword", "")?.takeUnless { it == "null" }.orEmpty().trim()
            val prevShow = prevObj?.optBoolean("showIdPass", false) ?: false

            patchJson("tournaments/${item.id}", json)

            val hasCredentials = cleanRoomId.isNotBlank() || cleanRoomPass.isNotBlank()
            val isVisibleToPlayers = item.showIdPass || item.status.equals("ongoing", ignoreCase = true)
            val credentialsChanged = cleanRoomId != prevRoomId || cleanRoomPass != prevRoomPass
            val newlyRevealed = item.showIdPass && !prevShow
            if (hasCredentials && isVisibleToPlayers && (credentialsChanged || newlyRevealed)) {
                val regPlayers = prevObj?.optJSONObject("registeredPlayers")
                if (regPlayers != null) {
                    val notifTitle = "রুম আইডি ও পাসওয়ার্ড প্রস্তুত! 🔑"
                    val notifMsg = "$cleanName — Room ID: ${cleanRoomId.ifBlank { "-" }} | Pass: ${cleanRoomPass.ifBlank { "-" }}"
                    regPlayers.keys().forEach { playerUid ->
                        runCatching {
                            postJson(
                                "users/$playerUid/notifications",
                                JSONObject()
                                    .put("title", notifTitle)
                                    .put("message", notifMsg)
                                    .put("timestamp", now)
                                    .put("type", "room_id_pass")
                                    .put("tournamentId", item.id)
                            )
                        }
                    }
                }
            }
        }
    }

    suspend fun deleteTournament(id: String) = deleteNode("tournaments/$id")

    suspend fun fetchRegisteredPlayers(
        tournamentId: String,
        usersMap: Map<String, AdminUserItem>
    ): Pair<Boolean, List<RegisteredPlayerItem>> {
        val tObj = parseObj(getRaw("tournaments/$tournamentId")) ?: return false to emptyList()
        val credited = tObj.optBoolean("winningsCredited", false)
        val regObj = tObj.optJSONObject("registeredPlayers") ?: return credited to emptyList()
        val list = mutableListOf<RegisteredPlayerItem>()
        regObj.keys().forEach { uid ->
            val p = regObj.optJSONObject(uid) ?: JSONObject()
            val u = usersMap[uid]
            list.add(
                RegisteredPlayerItem(
                    uid = uid,
                    displayName = u?.displayName ?: p.optString("username", "Player"),
                    email = u?.email ?: "",
                    username = p.optString("username", p.optString("player1Name", "")),
                    gameUid = p.optString("gameUid", ""),
                    teammateUsername = p.optString("teammateUsername", ""),
                    teammateGameUid = p.optString("teammateGameUid", ""),
                    joinedAt = p.optLong("joinedAt", 0L)
                )
            )
        }
        return credited to list
    }

    suspend fun creditTournamentWinnings(
        tournament: TournamentItem,
        drafts: List<PlayerPayoutDraft>,
        adminUid: String
    ): Pair<Int, Double> {
        val now = System.currentTimeMillis()
        val updates = JSONObject()
        var playersCredited = 0
        var totalCredited = 0.0

        drafts.forEach { d ->
            val uObj = parseObj(getRaw("users/${d.uid}")) ?: return@forEach
            val totalPrize = (d.kills * tournament.perKillPrize) + d.extraAmount
            val history = JSONObject()
                .put("tournamentName", tournament.name)
                .put("rank", d.rank)
                .put("kills", d.kills)
                .put("earnings", totalPrize)
                .put("date", now)
            updates.put("users/${d.uid}/matchHistory/${tournament.id}", history)
            updates.put("users/${d.uid}/totalMatches", uObj.optInt("totalMatches", 0) + 1)
            if (d.rank == 1) {
                updates.put("users/${d.uid}/wonMatches", uObj.optInt("wonMatches", 0) + 1)
            }
            if (totalPrize > 0.0) {
                val newBal = uObj.optDouble("balance", 0.0) + totalPrize
                val newWin = uObj.optDouble("winningCash", 0.0) + totalPrize
                val newEarn = uObj.optDouble("totalEarnings", 0.0) + totalPrize
                updates.put("users/${d.uid}/balance", newBal)
                updates.put("users/${d.uid}/winningCash", newWin)
                updates.put("users/${d.uid}/totalEarnings", newEarn)
                val txKey = "tx_${now}_${d.uid.take(6)}"
                updates.put(
                    "transactions/${d.uid}/$txKey",
                    JSONObject()
                        .put("type", "tournament_winnings")
                        .put("amount", totalPrize)
                        .put("description", "Winnings: ${d.kills} Kills + ৳${d.extraAmount} in ${tournament.name}")
                        .put("timestamp", now)
                        .put("tournamentId", tournament.id)
                        .put("adminUid", adminUid)
                )
                playersCredited++
                totalCredited += totalPrize
            }
        }
        updates.put("tournaments/${tournament.id}/winningsCredited", true)
        updates.put("tournaments/${tournament.id}/status", "result")
        patchJson("", updates)
        return playersCredited to totalCredited
    }

    // ---------------- Users ----------------
    suspend fun fetchUsers(): List<AdminUserItem> {
        val obj = parseObj(getRaw("users")) ?: return emptyList()
        val list = mutableListOf<AdminUserItem>()
        obj.keys().forEach { uid ->
            val u = obj.optJSONObject(uid) ?: return@forEach
            val rankVal = if (u.has("leaderboardRank") && !u.isNull("leaderboardRank")) {
                u.optInt("leaderboardRank", 0).takeIf { it > 0 }
            } else null
            val earnVal = if (u.has("leaderboardDisplayEarnings") && !u.isNull("leaderboardDisplayEarnings")) {
                u.optDouble("leaderboardDisplayEarnings", 0.0).takeIf { !it.isNaN() }
            } else null
            val dep = u.optDouble("depositBalance", 0.0).let { if (it.isNaN()) 0.0 else it }
            val win = u.optDouble("winningCash", 0.0).let { if (it.isNaN()) 0.0 else it }
            val bon = u.optDouble("bonusCash", 0.0).let { if (it.isNaN()) 0.0 else it }
            val bal = u.optDouble("balance", dep + win + bon).let { if (it.isNaN()) dep + win + bon else it }
            list.add(
                AdminUserItem(
                    uid = uid,
                    displayName = u.optString("displayName", "User"),
                    email = u.optString("email", ""),
                    balance = bal,
                    depositBalance = dep,
                    winningCash = win,
                    bonusCash = bon,
                    totalEarnings = u.optDouble("totalEarnings", 0.0).let { if (it.isNaN()) 0.0 else it },
                    referralEarnings = u.optDouble("referralEarnings", 0.0).let { if (it.isNaN()) 0.0 else it },
                    totalMatches = u.optInt("totalMatches", 0),
                    wonMatches = u.optInt("wonMatches", 0),
                    referralCode = u.optString("referralCode", ""),
                    status = u.optString("status", "active"),
                    createdAt = u.optLong("createdAt", 0L),
                    lastLogin = u.optLong("lastLogin", 0L),
                    leaderboardRank = rankVal,
                    leaderboardDisplayEarnings = earnVal
                )
            )
        }
        return list.sortedBy { it.displayName.lowercase() }
    }

    suspend fun updateUserBalance(
        user: AdminUserItem,
        walletType: String, // deposit, winning, bonus
        delta: Double,
        note: String,
        adminUid: String
    ) {
        val now = System.currentTimeMillis()
        val newDep = if (walletType == "deposit") (user.depositBalance + delta).coerceAtLeast(0.0) else user.depositBalance
        val newWin = if (walletType == "winning") (user.winningCash + delta).coerceAtLeast(0.0) else user.winningCash
        val newBon = if (walletType == "bonus") (user.bonusCash + delta).coerceAtLeast(0.0) else user.bonusCash
        val newTotal = newDep + newWin + newBon

        val updates = JSONObject()
            .put("users/${user.uid}/depositBalance", newDep)
            .put("users/${user.uid}/winningCash", newWin)
            .put("users/${user.uid}/bonusCash", newBon)
            .put("users/${user.uid}/balance", newTotal)
            .put(
                "transactions/${user.uid}/admin_$now",
                JSONObject()
                    .put("type", if (delta >= 0) "admin_credit" else "admin_debit")
                    .put("amount", delta)
                    .put("description", note.ifBlank { "Admin adjustment ($walletType)" })
                    .put("timestamp", now)
                    .put("balanceAfter", newTotal)
                    .put("adminUid", adminUid)
            )
        patchJson("", updates)
    }

    suspend fun setUserStatus(uid: String, newStatus: String) {
        patchJson("users/$uid", JSONObject().put("status", newStatus))
    }

    suspend fun deleteUser(uid: String) = deleteNode("users/$uid")

    suspend fun saveLeaderboardChanges(entries: List<Triple<String, Int?, Double?>>) {
        val updates = JSONObject()
        entries.forEach { (uid, rank, earnings) ->
            updates.put("users/$uid/leaderboardRank", rank ?: JSONObject.NULL)
            updates.put("users/$uid/leaderboardDisplayEarnings", earnings ?: JSONObject.NULL)
        }
        patchJson("", updates)
    }

    // ---------------- Notifications ----------------
    suspend fun fetchGlobalNotifications(): List<NotificationItem> {
        val obj = parseObj(getRaw("notifications")) ?: return emptyList()
        val list = mutableListOf<NotificationItem>()
        obj.keys().forEach { id ->
            val n = obj.optJSONObject(id) ?: return@forEach
            list.add(
                NotificationItem(
                    id = id,
                    title = n.optString("title", ""),
                    message = n.optString("message", ""),
                    imageUrl = n.optString("imageUrl", "").takeUnless { it == "null" }.orEmpty(),
                    timestamp = n.optLong("timestamp", 0L)
                )
            )
        }
        return list.sortedByDescending { it.timestamp }
    }

    suspend fun sendGlobalNotification(title: String, message: String, imageUrl: String) {
        val json = JSONObject()
            .put("title", title.trim())
            .put("message", message.trim())
            .put("timestamp", System.currentTimeMillis())
        if (imageUrl.isNotBlank()) json.put("imageUrl", imageUrl.trim())
        postJson("notifications", json)
    }

    suspend fun sendUserNotification(uid: String, title: String, message: String, imageUrl: String) {
        val json = JSONObject()
            .put("title", title.trim())
            .put("message", message.trim())
            .put("timestamp", System.currentTimeMillis())
        if (imageUrl.isNotBlank()) json.put("imageUrl", imageUrl.trim())
        postJson("users/$uid/notifications", json)
    }

    // ---------------- Withdrawals ----------------
    suspend fun fetchWithdrawals(usersMap: Map<String, AdminUserItem>): List<AdminWithdrawalItem> {
        val obj = parseObj(getRaw("withdrawals")) ?: return emptyList()
        val list = mutableListOf<AdminWithdrawalItem>()
        obj.keys().forEach { id ->
            val w = obj.optJSONObject(id) ?: return@forEach
            val uid = w.optString("userId", "")
            list.add(
                AdminWithdrawalItem(
                    id = id,
                    userId = uid,
                    userName = usersMap[uid]?.displayName ?: w.optString("userName", uid.take(8)),
                    amount = w.optDouble("amount", 0.0).let { if (it.isNaN()) 0.0 else it },
                    method = w.optString("method", ""),
                    mobile = w.optString("accountDetails", w.optString("mobile", "")),
                    status = w.optString("status", "pending"),
                    requestedAt = w.optLong("requestedAt", w.optLong("timestamp", 0L)),
                    processedAt = w.optLong("processedAt", 0L),
                    adminNote = w.optString("adminNote", ""),
                    reason = w.optString("reason", "")
                )
            )
        }
        return list.sortedByDescending { it.requestedAt }
    }

    suspend fun processWithdrawal(
        item: AdminWithdrawalItem,
        approve: Boolean,
        noteOrReason: String,
        adminUid: String
    ) {
        val now = System.currentTimeMillis()
        val updates = JSONObject()
            .put("withdrawals/${item.id}/status", if (approve) "completed" else "rejected")
            .put("withdrawals/${item.id}/processedAt", now)
            .put("withdrawals/${item.id}/processedBy", adminUid)

        if (approve) {
            updates.put("withdrawals/${item.id}/adminNote", noteOrReason)
            updates.put(
                "transactions/${item.userId}/wd_$now",
                JSONObject()
                    .put("type", "withdrawal_completed")
                    .put("amount", 0)
                    .put("description", "Withdrawal approved. ID: ${item.id}. Note: $noteOrReason")
                    .put("status", "completed")
                    .put("timestamp", now)
                    .put("adminUid", adminUid)
            )
        } else {
            updates.put("withdrawals/${item.id}/reason", noteOrReason)
            val uObj = parseObj(getRaw("users/${item.userId}"))
            if (uObj != null) {
                val newWin = uObj.optDouble("winningCash", 0.0) + item.amount
                val newBal = uObj.optDouble("balance", 0.0) + item.amount
                updates.put("users/${item.userId}/winningCash", newWin)
                updates.put("users/${item.userId}/balance", newBal)
                updates.put(
                    "transactions/${item.userId}/wdref_$now",
                    JSONObject()
                        .put("type", "withdrawal_refund")
                        .put("amount", item.amount)
                        .put("description", "Refund rejected withdrawal: ${item.id}. Reason: $noteOrReason")
                        .put("status", "completed")
                        .put("timestamp", now)
                        .put("balanceAfter", newBal)
                        .put("adminUid", adminUid)
                )
            }
        }
        patchJson("", updates)
    }

    // ---------------- Deposits ----------------
    suspend fun fetchDeposits(usersMap: Map<String, AdminUserItem>): List<AdminDepositItem> {
        val obj = parseObj(getRaw("deposits")) ?: return emptyList()
        val list = mutableListOf<AdminDepositItem>()
        obj.keys().forEach { id ->
            val d = obj.optJSONObject(id) ?: return@forEach
            val uid = d.optString("userId", "")
            list.add(
                AdminDepositItem(
                    id = id,
                    userId = uid,
                    userName = usersMap[uid]?.displayName ?: d.optString("userName", uid.take(8)),
                    amount = d.optDouble("amount", 0.0).let { if (it.isNaN()) 0.0 else it },
                    method = d.optString("method", ""),
                    targetNumber = d.optString("targetNumber", ""),
                    transactionId = d.optString("transactionId", d.optString("utr", "")),
                    status = d.optString("status", "pending"),
                    requestedAt = d.optLong("requestedAt", d.optLong("timestamp", 0L)),
                    processedAt = d.optLong("processedAt", 0L)
                )
            )
        }
        return list.sortedByDescending { it.requestedAt }
    }

    suspend fun processDeposit(item: AdminDepositItem, approve: Boolean, adminUid: String) {
        val now = System.currentTimeMillis()
        val updates = JSONObject()
            .put("deposits/${item.id}/status", if (approve) "completed" else "rejected")
            .put("deposits/${item.id}/processedAt", now)
            .put("deposits/${item.id}/processedBy", adminUid)

        if (approve) {
            val uObj = parseObj(getRaw("users/${item.userId}"))
                ?: throw IllegalStateException("User ${item.userId} not found.")
            val newDep = uObj.optDouble("depositBalance", 0.0) + item.amount
            val win = uObj.optDouble("winningCash", 0.0)
            val bon = uObj.optDouble("bonusCash", 0.0)
            val newTotal = newDep + win + bon
            updates.put("users/${item.userId}/depositBalance", newDep)
            updates.put("users/${item.userId}/balance", newTotal)
            updates.put(
                "transactions/${item.userId}/dep_$now",
                JSONObject()
                    .put("type", "deposit_completed")
                    .put("amount", item.amount)
                    .put("description", "Deposit (${item.method})")
                    .put("status", "completed")
                    .put("timestamp", now)
                    .put("balanceAfter", newTotal)
                    .put("adminUid", adminUid)
            )
        }
        patchJson("", updates)
    }

    // ---------------- Referrals ----------------
    suspend fun fetchReferrals(usersMap: Map<String, AdminUserItem>): List<AdminReferralItem> {
        val obj = parseObj(getRaw("pendingReferrals")) ?: return emptyList()
        val list = mutableListOf<AdminReferralItem>()
        obj.keys().forEach { id ->
            val r = obj.optJSONObject(id) ?: return@forEach
            val refUid = r.optString("referrerUid", "")
            val newUid = r.optString("newUserUid", "")
            list.add(
                AdminReferralItem(
                    id = id,
                    referrerUid = refUid,
                    referrerName = usersMap[refUid]?.displayName ?: refUid.take(8),
                    newUserUid = newUid,
                    newUserName = usersMap[newUid]?.displayName ?: newUid.take(8),
                    status = r.optString("status", "pending"),
                    bonusAmount = r.optDouble("bonusAmount", 0.0).let { if (it.isNaN()) 0.0 else it },
                    timestamp = r.optLong("timestamp", r.optLong("creditedAt", 0L))
                )
            )
        }
        return list.sortedByDescending { it.timestamp }
    }

    suspend fun creditReferral(item: AdminReferralItem, bonusAmount: Double, adminUid: String) {
        val now = System.currentTimeMillis()
        val uObj = parseObj(getRaw("users/${item.referrerUid}"))
            ?: throw IllegalStateException("Referrer not found.")
        val newBal = uObj.optDouble("balance", 0.0) + bonusAmount
        val newBon = uObj.optDouble("bonusCash", 0.0) + bonusAmount
        val newRef = uObj.optDouble("referralEarnings", 0.0) + bonusAmount
        val updates = JSONObject()
            .put("users/${item.referrerUid}/balance", newBal)
            .put("users/${item.referrerUid}/bonusCash", newBon)
            .put("users/${item.referrerUid}/referralEarnings", newRef)
            .put("pendingReferrals/${item.id}/status", "credited")
            .put("pendingReferrals/${item.id}/creditedAt", now)
            .put("pendingReferrals/${item.id}/bonusAmount", bonusAmount)
            .put(
                "transactions/${item.referrerUid}/ref_$now",
                JSONObject()
                    .put("type", "referral_bonus")
                    .put("amount", bonusAmount)
                    .put("description", "Referral Bonus Credited")
                    .put("timestamp", now)
                    .put("balanceAfter", newBal)
                    .put("adminUid", adminUid)
                    .put("referralId", item.id)
            )
        patchJson("", updates)
    }

    // ---------------- Helpers ----------------
    suspend fun addDemoData(): List<String> {
        val added = mutableListOf<String>()
        val existingGames = fetchGames()
        var demoGameId = existingGames.firstOrNull()?.id
        if (existingGames.isEmpty()) {
            val res = postJson(
                "games",
                JSONObject()
                    .put("name", "Free Fire")
                    .put("imageUrl", "")
                    .put("createdAt", System.currentTimeMillis())
            )
            demoGameId = JSONObject(res).optString("name", "")
            added.add("Game")
        }
        if (fetchPromotions().isEmpty()) {
            postJson(
                "promotions",
                JSONObject()
                    .put("imageUrl", "")
                    .put("link", "https://t.me/khelofreefire_official")
                    .put("createdAt", System.currentTimeMillis())
            )
            added.add("Promotion")
        }
        if (fetchTournaments().isEmpty() && !demoGameId.isNullOrBlank()) {
            postJson(
                "tournaments",
                JSONObject()
                    .put("gameId", demoGameId)
                    .put("name", "Weekend FreeFire Clash")
                    .put("startTime", System.currentTimeMillis() + 86_400_000L)
                    .put("status", "upcoming")
                    .put("mode", "Squad")
                    .put("entryFee", 20)
                    .put("prizePool", 500)
                    .put("perKillPrize", 10)
                    .put("maxPlayers", 48)
                    .put("tags", JSONArray().put("Bermuda").put("Squad"))
                    .put("description", "No hacks or emulators allowed. Join 10 minutes before start.")
                    .put("showIdPass", false)
                    .put("createdAt", System.currentTimeMillis())
            )
            added.add("Tournament")
        }
        return added
    }

    fun computeDailySignups(users: List<AdminUserItem>): List<Pair<String, Int>> {
        val labelFmt = SimpleDateFormat("MMM d", Locale.US)
        val result = mutableListOf<Pair<String, Int>>()
        for (i in 6 downTo 0) {
            val cal = Calendar.getInstance()
            cal.add(Calendar.DAY_OF_YEAR, -i)
            cal.set(Calendar.HOUR_OF_DAY, 0)
            cal.set(Calendar.MINUTE, 0)
            cal.set(Calendar.SECOND, 0)
            cal.set(Calendar.MILLISECOND, 0)
            val start = cal.timeInMillis
            val end = start + 86_400_000L - 1L
            val count = users.count { it.createdAt in start..end }
            result.add(labelFmt.format(Date(start)) to count)
        }
        return result
    }

    fun computeAnalytics(
        users: List<AdminUserItem>,
        deposits: List<AdminDepositItem>,
        tournaments: List<TournamentItem>,
        rawTourneyCounts: Map<String, Int>
    ): AdminAnalytics {
        val userMap = users.associateBy { it.uid }
        val spendMap = mutableMapOf<String, Double>()
        deposits.filter { it.status == "completed" }.forEach { d ->
            spendMap[d.userId] = (spendMap[d.userId] ?: 0.0) + d.amount
        }
        val topSpenders = spendMap.entries
            .sortedByDescending { it.value }
            .take(10)
            .mapNotNull { (uid, amt) -> userMap[uid]?.let { it to amt } }

        val mostActive = rawTourneyCounts.entries
            .sortedByDescending { it.value }
            .take(10)
            .mapNotNull { (uid, cnt) -> userMap[uid]?.let { it to cnt } }

        val fifteenDaysAgo = System.currentTimeMillis() - (15L * 86_400_000L)
        val inactive = users.filter { it.lastLogin == 0L || it.lastLogin < fifteenDaysAgo }
            .take(20)

        return AdminAnalytics(topSpenders = topSpenders, mostActive = mostActive, inactiveUsers = inactive)
    }

    suspend fun fetchPlayerParticipationCounts(): Map<String, Int> {
        val obj = parseObj(getRaw("tournaments")) ?: return emptyMap()
        val counts = mutableMapOf<String, Int>()
        obj.keys().forEach { tid ->
            val reg = obj.optJSONObject(tid)?.optJSONObject("registeredPlayers") ?: return@forEach
            reg.keys().forEach { uid ->
                counts[uid] = (counts[uid] ?: 0) + 1
            }
        }
        return counts
    }
}
