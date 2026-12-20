package com.example.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.net.URLEncoder
import java.util.concurrent.TimeUnit
import kotlin.random.Random

/**
 * Direct client for the Firebase Realtime Database & Auth backend
 * (project: tournament-bca4a).
 */
class FirebaseRepository {

    companion object {
        private const val API_KEY = "AIzaSyAnt-8501sSWLFupyT3Yn3R2ROyDNRnO9s"
        private const val DB_BASE = "https://tournament-bca4a-default-rtdb.asia-southeast1.firebasedatabase.app"
        private const val AUTH_BASE = "https://identitytoolkit.googleapis.com/v1"
        private const val TOKEN_URL = "https://securetoken.googleapis.com/v1/token?key=$API_KEY"
        private val JSON_MEDIA = "application/json; charset=utf-8".toMediaType()
    }

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .writeTimeout(20, TimeUnit.SECONDS)
        .build()

    @Volatile
    private var currentToken: String? = null

    fun setAuthToken(token: String?) {
        currentToken = token
    }

    private fun dbUrl(path: String, queryParams: Map<String, String> = emptyMap()): String {
        val cleanPath = path.trimStart('/').removeSuffix(".json")
        val params = mutableListOf<String>()
        currentToken?.takeIf { it.isNotBlank() }?.let {
            params.add("auth=${URLEncoder.encode(it, "UTF-8")}")
        }
        queryParams.forEach { (k, v) ->
            params.add("${URLEncoder.encode(k, "UTF-8")}=${URLEncoder.encode(v, "UTF-8")}")
        }
        val queryString = if (params.isEmpty()) "" else "?${params.joinToString("&")}"
        return "$DB_BASE/$cleanPath.json$queryString"
    }

    private suspend fun getJson(path: String, queryParams: Map<String, String> = emptyMap()): String =
        withContext(Dispatchers.IO) {
            val req = Request.Builder().url(dbUrl(path, queryParams)).get().build()
            client.newCall(req).execute().use { res ->
                val body = res.body?.string().orEmpty()
                if (!res.isSuccessful) {
                    throw IllegalStateException(parseFirebaseError(body, res.code))
                }
                body
            }
        }

    private suspend fun putJson(path: String, json: JSONObject): String =
        withContext(Dispatchers.IO) {
            val req = Request.Builder()
                .url(dbUrl(path))
                .put(json.toString().toRequestBody(JSON_MEDIA))
                .build()
            client.newCall(req).execute().use { res ->
                val body = res.body?.string().orEmpty()
                if (!res.isSuccessful) {
                    throw IllegalStateException(parseFirebaseError(body, res.code))
                }
                body
            }
        }

    private suspend fun patchJson(path: String, json: JSONObject): String =
        withContext(Dispatchers.IO) {
            val req = Request.Builder()
                .url(dbUrl(path))
                .patch(json.toString().toRequestBody(JSON_MEDIA))
                .build()
            client.newCall(req).execute().use { res ->
                val body = res.body?.string().orEmpty()
                if (!res.isSuccessful) {
                    throw IllegalStateException(parseFirebaseError(body, res.code))
                }
                body
            }
        }

    private suspend fun postJson(path: String, json: JSONObject): String =
        withContext(Dispatchers.IO) {
            val req = Request.Builder()
                .url(dbUrl(path))
                .post(json.toString().toRequestBody(JSON_MEDIA))
                .build()
            client.newCall(req).execute().use { res ->
                val body = res.body?.string().orEmpty()
                if (!res.isSuccessful) {
                    throw IllegalStateException(parseFirebaseError(body, res.code))
                }
                body
            }
        }

    private fun parseFirebaseError(body: String, code: Int): String {
        return try {
            val obj = JSONObject(body)
            obj.optString("error").takeIf { it.isNotBlank() && !it.startsWith("{") }
                ?: obj.optJSONObject("error")?.optString("message")
                ?: "Server error ($code)"
        } catch (_: Exception) {
            "Server error ($code)"
        }
    }

    private fun friendlyAuthError(raw: String): String = when {
        raw.contains("EMAIL_EXISTS") -> "Email already registered."
        raw.contains("WEAK_PASSWORD") -> "Password must be at least 6 characters."
        raw.contains("INVALID_EMAIL") -> "Invalid email format."
        raw.contains("INVALID_LOGIN_CREDENTIALS") ||
            raw.contains("EMAIL_NOT_FOUND") ||
            raw.contains("INVALID_PASSWORD") -> "Invalid email or password."
        raw.contains("USER_DISABLED") -> "Account has been disabled."
        raw.contains("TOO_MANY_ATTEMPTS") -> "Too many attempts. Please wait and try again."
        else -> raw
    }

    // ==================== AUTH ====================

    suspend fun signIn(email: String, password: String): AuthSession = withContext(Dispatchers.IO) {
        val payload = JSONObject()
            .put("email", email)
            .put("password", password)
            .put("returnSecureToken", true)
        val req = Request.Builder()
            .url("$AUTH_BASE/accounts:signInWithPassword?key=$API_KEY")
            .post(payload.toString().toRequestBody(JSON_MEDIA))
            .build()
        client.newCall(req).execute().use { res ->
            val body = res.body?.string().orEmpty()
            if (!res.isSuccessful) {
                throw IllegalStateException(friendlyAuthError(parseFirebaseError(body, res.code)))
            }
            val obj = JSONObject(body)
            val session = AuthSession(
                idToken = obj.getString("idToken"),
                refreshToken = obj.getString("refreshToken"),
                uid = obj.getString("localId"),
                email = obj.optString("email", email)
            )
            currentToken = session.idToken
            session
        }
    }

    suspend fun signUp(
        name: String,
        email: String,
        mobile: String,
        password: String,
        referralCode: String,
        signupBonus: Double
    ): AuthSession = withContext(Dispatchers.IO) {
        val payload = JSONObject()
            .put("email", email)
            .put("password", password)
            .put("returnSecureToken", true)
        val req = Request.Builder()
            .url("$AUTH_BASE/accounts:signUp?key=$API_KEY")
            .post(payload.toString().toRequestBody(JSON_MEDIA))
            .build()
        val session = client.newCall(req).execute().use { res ->
            val body = res.body?.string().orEmpty()
            if (!res.isSuccessful) {
                throw IllegalStateException(friendlyAuthError(parseFirebaseError(body, res.code)))
            }
            val obj = JSONObject(body)
            AuthSession(
                idToken = obj.getString("idToken"),
                refreshToken = obj.getString("refreshToken"),
                uid = obj.getString("localId"),
                email = obj.optString("email", email)
            )
        }
        currentToken = session.idToken

        val now = System.currentTimeMillis()
        val newProfile = JSONObject()
            .put("uid", session.uid)
            .put("displayName", name)
            .put("email", email)
            .put("mobile", mobile)
            .put("depositBalance", 0.0)
            .put("winningCash", 0.0)
            .put("bonusCash", signupBonus)
            .put("totalMatches", 0)
            .put("wonMatches", 0)
            .put("totalEarnings", 0.0)
            .put("referralEarnings", 0.0)
            .put("createdAt", now)
            .put("lastLogin", now)
            .put("lastCheckedNotifications", now)
            .put("referralCode", generateReferralCode())
            .put("status", "active")
            .put("isAdmin", false)

        if (referralCode.isNotBlank()) {
            try {
                val matched = getJson(
                    "users",
                    mapOf(
                        "orderBy" to "\"referralCode\"",
                        "equalTo" to "\"$referralCode\""
                    )
                )
                if (matched != "null" && matched.isNotBlank()) {
                    val obj = JSONObject(matched)
                    val keys = obj.keys()
                    if (keys.hasNext()) {
                        val referrerUid = keys.next()
                        val referrerObj = obj.optJSONObject(referrerUid)
                        val pendingRef = JSONObject()
                            .put("referrerUid", referrerUid)
                            .put("referrerEmail", referrerObj?.optString("email").orEmpty())
                            .put("referredUid", session.uid)
                            .put("referredEmail", email)
                            .put("status", "pending")
                            .put("timestamp", now)
                        postJson("pendingReferrals", pendingRef)
                        newProfile.put("referredBy", referrerUid)
                    }
                }
            } catch (_: Exception) {
                // Non-fatal if referral lookup fails due to index rules
            }
        }

        putJson("users/${session.uid}", newProfile)
        if (signupBonus > 0.0) {
            recordTransaction(session.uid, "signup_bonus", signupBonus, "Welcome Bonus")
        }
        session
    }

    suspend fun refreshSession(session: AuthSession): AuthSession = withContext(Dispatchers.IO) {
        val formBody = "grant_type=refresh_token&refresh_token=${URLEncoder.encode(session.refreshToken, "UTF-8")}"
            .toRequestBody("application/x-www-form-urlencoded".toMediaType())
        val req = Request.Builder().url(TOKEN_URL).post(formBody).build()
        client.newCall(req).execute().use { res ->
            val body = res.body?.string().orEmpty()
            if (!res.isSuccessful) {
                throw IllegalStateException("Session expired")
            }
            val obj = JSONObject(body)
            val refreshed = AuthSession(
                idToken = obj.getString("id_token"),
                refreshToken = obj.getString("refresh_token"),
                uid = obj.optString("user_id", session.uid),
                email = session.email
            )
            currentToken = refreshed.idToken
            refreshed
        }
    }

    suspend fun sendPasswordReset(email: String) = withContext(Dispatchers.IO) {
        val payload = JSONObject()
            .put("requestType", "PASSWORD_RESET")
            .put("email", email)
        val req = Request.Builder()
            .url("$AUTH_BASE/accounts:sendOobCode?key=$API_KEY")
            .post(payload.toString().toRequestBody(JSON_MEDIA))
            .build()
        client.newCall(req).execute().use { res ->
            val body = res.body?.string().orEmpty()
            if (!res.isSuccessful) {
                throw IllegalStateException(friendlyAuthError(parseFirebaseError(body, res.code)))
            }
        }
    }

    suspend fun signInWithGoogleIdToken(
        googleIdToken: String,
        signupBonus: Double
    ): AuthSession = withContext(Dispatchers.IO) {
        val postBody = "id_token=${URLEncoder.encode(googleIdToken, "UTF-8")}&providerId=google.com"
        val payload = JSONObject()
            .put("postBody", postBody)
            .put("requestUri", "http://localhost")
            .put("returnIdpCredential", true)
            .put("returnSecureToken", true)

        val req = Request.Builder()
            .url("$AUTH_BASE/accounts:signInWithIdp?key=$API_KEY")
            .post(payload.toString().toRequestBody(JSON_MEDIA))
            .build()

        val obj = client.newCall(req).execute().use { res ->
            val body = res.body?.string().orEmpty()
            if (!res.isSuccessful) {
                throw IllegalStateException(friendlyAuthError(parseFirebaseError(body, res.code)))
            }
            JSONObject(body)
        }

        val token = obj.getString("idToken")
        val refresh = obj.getString("refreshToken")
        val uid = obj.getString("localId")
        val email = obj.optString("email", "")
        val displayName = obj.optString("displayName", email.substringBefore("@").ifBlank { "Player" })
        val photoUrl = obj.optString("photoUrl", "")
        val isNewUser = obj.optBoolean("isNewUser", false)

        currentToken = token
        val session = AuthSession(
            idToken = token,
            refreshToken = refresh,
            uid = uid,
            email = email
        )

        val existing = runCatching { getJson("users/$uid") }.getOrDefault("null")
        if (isNewUser || existing == "null" || existing.isBlank()) {
            val now = System.currentTimeMillis()
            val newProfile = JSONObject()
                .put("uid", uid)
                .put("displayName", displayName)
                .put("email", email)
                .put("photoURL", photoUrl)
                .put("mobile", "")
                .put("depositBalance", 0.0)
                .put("winningCash", 0.0)
                .put("bonusCash", signupBonus)
                .put("totalMatches", 0)
                .put("wonMatches", 0)
                .put("totalEarnings", 0.0)
                .put("referralEarnings", 0.0)
                .put("createdAt", now)
                .put("lastLogin", now)
                .put("lastCheckedNotifications", now)
                .put("referralCode", generateReferralCode())
                .put("status", "active")
                .put("isAdmin", false)
            putJson("users/$uid", newProfile)
            if (signupBonus > 0.0) {
                recordTransaction(uid, "signup_bonus", signupBonus, "Welcome Bonus")
            }
        } else if (photoUrl.isNotBlank()) {
            runCatching {
                patchJson(
                    "users/$uid",
                    JSONObject()
                        .put("lastLogin", System.currentTimeMillis())
                        .put("photoURL", photoUrl)
                )
            }
        }
        session
    }

    suspend fun registerExternalFirebaseSession(
        session: AuthSession,
        displayName: String,
        photoUrl: String,
        isNewUser: Boolean,
        signupBonus: Double
    ): AuthSession = withContext(Dispatchers.IO) {
        currentToken = session.idToken
        val existing = runCatching { getJson("users/${session.uid}") }.getOrDefault("null")
        if (isNewUser || existing == "null" || existing.isBlank()) {
            val now = System.currentTimeMillis()
            val newProfile = JSONObject()
                .put("uid", session.uid)
                .put("displayName", displayName.ifBlank { session.email.substringBefore("@").ifBlank { "Player" } })
                .put("email", session.email)
                .put("photoURL", photoUrl)
                .put("mobile", "")
                .put("depositBalance", 0.0)
                .put("winningCash", 0.0)
                .put("bonusCash", signupBonus)
                .put("totalMatches", 0)
                .put("wonMatches", 0)
                .put("totalEarnings", 0.0)
                .put("referralEarnings", 0.0)
                .put("createdAt", now)
                .put("lastLogin", now)
                .put("lastCheckedNotifications", now)
                .put("referralCode", generateReferralCode())
                .put("status", "active")
                .put("isAdmin", false)
            putJson("users/${session.uid}", newProfile)
            if (signupBonus > 0.0) {
                recordTransaction(session.uid, "signup_bonus", signupBonus, "Welcome Bonus")
            }
        } else {
            runCatching {
                val patch = JSONObject().put("lastLogin", System.currentTimeMillis())
                if (photoUrl.isNotBlank()) patch.put("photoURL", photoUrl)
                patchJson("users/${session.uid}", patch)
            }
        }
        session
    }

    /**
     * Checks whether the first admin ID has already been configured.
     * Returns Pair(setupComplete, adminUid).
     */
    suspend fun fetchAdminConfig(): Pair<Boolean, String> = withContext(Dispatchers.IO) {
        try {
            val body = getJson("adminConfig")
            if (body == "null" || body.isBlank()) return@withContext (false to "")
            val obj = JSONObject(body)
            obj.optBoolean("setupComplete", false) to obj.optString("adminUid", "")
        } catch (_: Exception) {
            false to ""
        }
    }

    // ==================== SETTINGS ====================

    suspend fun fetchSettings(): AppSettings {
        val body = getJson("settings")
        if (body == "null" || body.isBlank()) return AppSettings()
        val obj = JSONObject(body)
        val themeMap = mutableMapOf<String, String>()
        obj.optJSONObject("theme")?.let { t ->
            val keys = t.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                themeMap[k] = t.optString(k)
            }
        }
        val upi = obj.optString("upiDetails", "01XXXXXXXXX")
        return AppSettings(
            appName = obj.optString("appName", "Khelo FreeFire").ifBlank { "Khelo FreeFire" },
            logoUrl = obj.optString("logoUrl", ""),
            minWithdraw = obj.optDouble("minWithdraw", 100.0).takeIf { !it.isNaN() } ?: 100.0,
            signupBonus = obj.optDouble("signupBonus", 10.0).takeIf { !it.isNaN() } ?: 10.0,
            referralBonus = obj.optDouble("referralBonus", 5.0).takeIf { !it.isNaN() } ?: 5.0,
            supportContact = obj.optString("supportContact", "9389660753").ifBlank { "9389660753" },
            bkashNumber = obj.optString("bkashNumber", "").ifBlank { upi },
            nagadNumber = obj.optString("nagadNumber", "").ifBlank { upi },
            upiDetails = upi,
            qrCodeUrl = obj.optString("qrCodeUrl", ""),
            telegramHandle = obj.optString("telegramHandle", "khelofreefire_official")
                .ifBlank { "khelofreefire_official" },
            telegramUrl = obj.optString("telegramUrl", "https://t.me/khelofreefire_official")
                .ifBlank { "https://t.me/khelofreefire_official" },
            policyPrivacy = obj.optString("policyPrivacy", "Privacy policy content not available yet.")
                .ifBlank { "Privacy policy content not available yet." },
            policyTerms = obj.optString("policyTerms", "Terms and conditions content not available yet.")
                .ifBlank { "Terms and conditions content not available yet." },
            policyRefund = obj.optString("policyRefund", "Refund policy content not available yet.")
                .ifBlank { "Refund policy content not available yet." },
            policyFairPlay = obj.optString("policyFairPlay", "Fair play policy content not available yet.")
                .ifBlank { "Fair play policy content not available yet." },
            theme = themeMap
        )
    }

    // ==================== USER PROFILE ====================

    suspend fun fetchUserProfile(uid: String, fallbackEmail: String = ""): UserProfile {
        val body = getJson("users/$uid")
        if (body == "null" || body.isBlank()) {
            val now = System.currentTimeMillis()
            val profile = JSONObject()
                .put("uid", uid)
                .put("displayName", fallbackEmail.substringBefore("@").ifBlank { "User" })
                .put("email", fallbackEmail)
                .put("depositBalance", 0.0)
                .put("winningCash", 0.0)
                .put("bonusCash", 0.0)
                .put("totalMatches", 0)
                .put("wonMatches", 0)
                .put("totalEarnings", 0.0)
                .put("referralEarnings", 0.0)
                .put("referralCode", generateReferralCode())
                .put("createdAt", now)
                .put("lastLogin", now)
                .put("lastCheckedNotifications", now)
                .put("status", "active")
            putJson("users/$uid", profile)
            return parseUserProfile(uid, profile)
        }
        val obj = JSONObject(body)
        // Update lastLogin timestamp best-effort
        try {
            patchJson("users/$uid", JSONObject().put("lastLogin", System.currentTimeMillis()))
        } catch (_: Exception) {
        }
        return parseUserProfile(uid, obj)
    }

    private fun parseUserProfile(uid: String, obj: JSONObject): UserProfile {
        val joined = mutableSetOf<String>()
        obj.optJSONObject("joinedTournaments")?.let { jt ->
            val keys = jt.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                if (jt.optBoolean(k, false) || jt.opt(k) != null) {
                    joined.add(k)
                }
            }
        }
        val email = obj.optString("email", "")
        val displayName = obj.optString("displayName", "")
            .ifBlank { obj.optString("username", "") }
            .ifBlank { email.substringBefore("@").ifBlank { "User" } }
        return UserProfile(
            uid = uid,
            displayName = displayName,
            username = obj.optString("username", ""),
            email = email,
            photoURL = obj.optString("photoURL", ""),
            gameUid = obj.optString("gameUid", ""),
            depositBalance = obj.optDouble("depositBalance", obj.optDouble("balance", 0.0)).safeDouble(),
            winningCash = obj.optDouble("winningCash", 0.0).safeDouble(),
            bonusCash = obj.optDouble("bonusCash", 0.0).safeDouble(),
            totalEarnings = obj.optDouble("totalEarnings", 0.0).safeDouble(),
            referralEarnings = obj.optDouble("referralEarnings", 0.0).safeDouble(),
            totalMatches = obj.optInt("totalMatches", 0),
            wonMatches = obj.optInt("wonMatches", 0),
            referralCode = obj.optString("referralCode", ""),
            joinedTournaments = joined,
            lastCheckedNotifications = obj.optLong("lastCheckedNotifications", 0L),
            status = obj.optString("status", "active")
        )
    }

    suspend fun updateDisplayName(uid: String, newName: String) {
        patchJson("users/$uid", JSONObject().put("displayName", newName))
    }

    // ==================== HOME: PROMOTIONS, GAMES, TOURNAMENTS ====================

    suspend fun fetchPromotions(): List<PromotionItem> {
        val body = getJson("promotions")
        if (body == "null" || body.isBlank()) return emptyList()
        val obj = JSONObject(body)
        val result = mutableListOf<PromotionItem>()
        val keys = obj.keys()
        while (keys.hasNext()) {
            val id = keys.next()
            val item = obj.optJSONObject(id) ?: continue
            val img = item.optString("imageUrl", "")
            if (img.isNotBlank()) {
                result.add(
                    PromotionItem(
                        id = id,
                        imageUrl = img,
                        link = item.optString("link", "")
                    )
                )
            }
        }
        return result
    }

    suspend fun fetchGamesAndTournaments(): Pair<List<GameItem>, List<TournamentItem>> {
        val tournaments = fetchAllTournaments()
        val countByGame = mutableMapOf<String, Int>()
        tournaments.forEach { t ->
            if (t.gameId.isNotBlank() && (t.status == "upcoming" || t.status == "ongoing")) {
                countByGame[t.gameId] = (countByGame[t.gameId] ?: 0) + 1
            }
        }

        val gamesBody = getJson("games")
        val games = mutableListOf<GameItem>()
        if (gamesBody != "null" && gamesBody.isNotBlank()) {
            val obj = JSONObject(gamesBody)
            val keys = obj.keys()
            while (keys.hasNext()) {
                val id = keys.next()
                val g = obj.optJSONObject(id) ?: continue
                val name = g.optString("name", "")
                val img = g.optString("imageUrl", "")
                if (name.isNotBlank()) {
                    games.add(
                        GameItem(
                            id = id,
                            name = name,
                            imageUrl = img,
                            order = g.optInt("order", 0),
                            matchCount = countByGame[id] ?: 0
                        )
                    )
                }
            }
        }
        games.sortBy { it.order }
        return Pair(games, tournaments)
    }

    suspend fun fetchAllTournaments(): List<TournamentItem> {
        val body = getJson("tournaments")
        if (body == "null" || body.isBlank()) return emptyList()
        val obj = JSONObject(body)
        val result = mutableListOf<TournamentItem>()
        val keys = obj.keys()
        while (keys.hasNext()) {
            val id = keys.next()
            val t = obj.optJSONObject(id) ?: continue
            result.add(parseTournament(id, t))
        }
        return result.sortedBy { it.startTime }
    }

    suspend fun fetchTournament(tournamentId: String): TournamentItem? {
        val body = getJson("tournaments/$tournamentId")
        if (body == "null" || body.isBlank()) return null
        return parseTournament(tournamentId, JSONObject(body))
    }

    private fun parseTournament(id: String, t: JSONObject): TournamentItem {
        val tagsList = mutableListOf<String>()
        when (val rawTags = t.opt("tags")) {
            is JSONArray -> {
                for (i in 0 until rawTags.length()) {
                    val v = rawTags.optString(i)
                    if (v.isNotBlank()) tagsList.add(v)
                }
            }
            is String -> rawTags.split(",").map { it.trim() }.filter { it.isNotBlank() }.let { tagsList.addAll(it) }
        }
        val prizeDistText = when (val pd = t.opt("prizeDistribution")) {
            is JSONObject -> {
                val sb = StringBuilder()
                val pKeys = pd.keys()
                while (pKeys.hasNext()) {
                    val rank = pKeys.next()
                    sb.append("Rank ").append(rank).append(": ৳").append(pd.optString(rank)).append("\n")
                }
                sb.toString().trim()
            }
            is String -> pd.replace("\\n", "\n")
            else -> ""
        }
        val regCount = t.optJSONObject("registeredPlayers")?.length() ?: 0
        return TournamentItem(
            id = id,
            gameId = t.optString("gameId", ""),
            name = t.optString("name", "Tournament"),
            bannerUrl = t.optString("bannerUrl", ""),
            entryFee = t.optDouble("entryFee", 0.0).safeDouble(),
            prizePool = t.optDouble("prizePool", 0.0).safeDouble(),
            perKillPrize = t.optDouble("perKillPrize", 0.0).safeDouble(),
            startTime = t.optLong("startTime", 0L),
            status = t.optString("status", "upcoming"),
            maxPlayers = t.optInt("maxPlayers", 0),
            registeredCount = regCount,
            mode = t.optString("mode", "Solo").ifBlank { "Solo" },
            map = t.optString("map", "Bermuda").ifBlank { "Bermuda" },
            tags = tagsList,
            description = t.optString("description", ""),
            prizeDistribution = prizeDistText,
            roomId = t.optString("roomId", ""),
            roomPassword = t.optString("roomPassword", ""),
            showIdPass = t.optBoolean("showIdPass", false)
        )
    }

    // ==================== JOIN TOURNAMENT ====================

    suspend fun joinTournament(
        uid: String,
        tournament: TournamentItem,
        mode: String,
        players: List<String>
    ): UserProfile {
        val freshProfile = fetchUserProfile(uid)
        if (freshProfile.joinedTournaments.contains(tournament.id)) {
            throw IllegalStateException("আপনি ইতিমধ্যেই এই টুর্নামেন্টে জয়েন করেছেন।")
        }
        val freshTournament = fetchTournament(tournament.id)
            ?: throw IllegalStateException("টুর্নামেন্টটি পাওয়া যায়নি।")
        if (freshTournament.status != "upcoming") {
            throw IllegalStateException("এই টুর্নামেন্টের রেজিস্ট্রেশন বন্ধ হয়ে গেছে।")
        }
        if (freshTournament.maxPlayers > 0 && freshTournament.registeredCount >= freshTournament.maxPlayers) {
            throw IllegalStateException("টুর্নামেন্টটি ফুল হয়ে গেছে।")
        }

        val multiplier = when (mode) {
            "Squad" -> 4
            "Duo" -> 2
            else -> 1
        }
        val totalFee = freshTournament.entryFee * multiplier
        val spendable = freshProfile.depositBalance + freshProfile.winningCash
        if (spendable < totalFee) {
            throw IllegalStateException("পর্যাপ্ত ব্যালেন্স নেই। প্রয়োজন ৳${formatAmount(totalFee)}, আপনার আছে ৳${formatAmount(spendable)}।")
        }

        val deductedDeposit = minOf(freshProfile.depositBalance, totalFee)
        val deductedWinning = totalFee - deductedDeposit
        val newDeposit = freshProfile.depositBalance - deductedDeposit
        val newWinning = freshProfile.winningCash - deductedWinning
        val newTotalBalance = newDeposit + newWinning + freshProfile.bonusCash

        val userPatch = JSONObject()
            .put("depositBalance", newDeposit)
            .put("winningCash", newWinning)
            .put("balance", newTotalBalance)
            .put("username", players.firstOrNull().orEmpty())
            .put("gameUid", players.firstOrNull().orEmpty())
        patchJson("users/$uid", userPatch)
        patchJson("users/$uid/joinedTournaments", JSONObject().put(tournament.id, true))

        val regData = JSONObject()
            .put("joinedAt", System.currentTimeMillis())
            .put("username", players.getOrNull(0).orEmpty())
            .put("gameUid", players.getOrNull(0).orEmpty())
            .put("mode", mode)
        if (mode == "Duo" || mode == "Squad") {
            regData.put("teammateUsername", players.getOrNull(1).orEmpty())
            regData.put("teammateGameUid", players.getOrNull(1).orEmpty())
        }
        if (mode == "Squad") {
            regData.put("player3", players.getOrNull(2).orEmpty())
            regData.put("player4", players.getOrNull(3).orEmpty())
        }
        putJson("tournaments/${tournament.id}/registeredPlayers/$uid", regData)

        recordTransaction(
            uid = uid,
            type = "tournament_join",
            amount = -totalFee,
            description = "Joined: ${freshTournament.name} ($mode)",
            extra = mapOf("tournamentId" to tournament.id)
        )

        return freshProfile.copy(
            depositBalance = newDeposit,
            winningCash = newWinning,
            username = players.firstOrNull().orEmpty(),
            gameUid = players.firstOrNull().orEmpty(),
            joinedTournaments = freshProfile.joinedTournaments + tournament.id
        )
    }

    // ==================== DEPOSIT / WITHDRAW / TRANSACTIONS ====================

    suspend fun submitDepositRequest(
        profile: UserProfile,
        amount: Double,
        method: String,
        targetNumber: String,
        transactionId: String
    ) {
        val payload = JSONObject()
            .put("userId", profile.uid)
            .put("userEmail", profile.email)
            .put("userName", profile.displayName)
            .put("amount", amount)
            .put("paymentMethod", method)
            .put("upiId", targetNumber)
            .put("utr", transactionId)
            .put("status", "pending")
            .put("timestamp", System.currentTimeMillis())
        postJson("deposits", payload)
    }

    suspend fun submitWithdrawRequest(
        profile: UserProfile,
        amount: Double,
        method: String,
        accountNumber: String,
        minWithdraw: Double
    ): UserProfile {
        val fresh = fetchUserProfile(profile.uid)
        if (amount < minWithdraw) {
            throw IllegalStateException("সর্বনিম্ন উত্তোলন ৳${formatAmount(minWithdraw)}।")
        }
        if (amount > fresh.winningCash) {
            throw IllegalStateException("উইনিং ব্যালেন্স অপর্যাপ্ত।")
        }

        val newWinning = fresh.winningCash - amount
        val newBalance = fresh.depositBalance + newWinning + fresh.bonusCash
        patchJson(
            "users/${profile.uid}",
            JSONObject()
                .put("winningCash", newWinning)
                .put("balance", newBalance)
        )

        val wdPayload = JSONObject()
            .put("userId", fresh.uid)
            .put("userName", fresh.displayName)
            .put("userEmail", fresh.email)
            .put("amount", amount)
            .put(
                "methodDetails",
                JSONObject()
                    .put("methodName", method)
                    .put("accountInfo", accountNumber)
            )
            .put("status", "pending")
            .put("requestTimestamp", System.currentTimeMillis())
        val resp = postJson("withdrawals", wdPayload)
        val wdId = try {
            JSONObject(resp).optString("name", "")
        } catch (_: Exception) {
            ""
        }

        recordTransaction(
            uid = fresh.uid,
            type = "withdraw_request",
            amount = -amount,
            description = "Withdrawal via $method to $accountNumber",
            extra = if (wdId.isNotBlank()) mapOf("withdrawalId" to wdId) else emptyMap()
        )
        return fresh.copy(winningCash = newWinning)
    }

    suspend fun fetchTransactions(uid: String): List<TransactionItem> {
        val body = getJson("transactions/$uid")
        if (body == "null" || body.isBlank()) return emptyList()
        val obj = JSONObject(body)
        val result = mutableListOf<TransactionItem>()
        val keys = obj.keys()
        while (keys.hasNext()) {
            val id = keys.next()
            val tx = obj.optJSONObject(id) ?: continue
            result.add(
                TransactionItem(
                    id = id,
                    type = tx.optString("type", "txn"),
                    amount = tx.optDouble("amount", 0.0).safeDouble(),
                    description = tx.optString("description", tx.optString("type", "Transaction")),
                    timestamp = tx.optLong("timestamp", 0L),
                    status = tx.optString("status", "completed")
                )
            )
        }
        return result.sortedByDescending { it.timestamp }
    }

    private suspend fun recordTransaction(
        uid: String,
        type: String,
        amount: Double,
        description: String,
        extra: Map<String, String> = emptyMap()
    ) {
        val tx = JSONObject()
            .put("type", type)
            .put("amount", amount)
            .put("description", description)
            .put("status", "completed")
            .put("timestamp", System.currentTimeMillis())
        extra.forEach { (k, v) -> tx.put(k, v) }
        postJson("transactions/$uid", tx)
    }

    // ==================== LEADERBOARD ====================

    suspend fun fetchLeaderboard(): List<LeaderboardEntry> {
        val body = getJson("users")
        if (body == "null" || body.isBlank()) return emptyList()
        val obj = JSONObject(body)
        val entries = mutableListOf<LeaderboardEntry>()
        val keys = obj.keys()
        while (keys.hasNext()) {
            val uid = keys.next()
            val u = obj.optJSONObject(uid) ?: continue
            val rank = u.optInt("leaderboardRank", 0)
            if (rank > 0) {
                val email = u.optString("email", "")
                val name = u.optString("displayName", "")
                    .ifBlank { email.substringBefore("@").ifBlank { "Player" } }
                val earnings = u.optDouble(
                    "leaderboardDisplayEarnings",
                    u.optDouble("totalEarnings", 0.0)
                ).safeDouble()
                entries.add(
                    LeaderboardEntry(
                        uid = uid,
                        displayName = name,
                        photoURL = u.optString("photoURL", ""),
                        rank = rank,
                        displayEarnings = earnings
                    )
                )
            }
        }
        return entries.sortedBy { it.rank }
    }

    // ==================== NOTIFICATIONS ====================

    suspend fun fetchNotifications(
        uid: String,
        lastChecked: Long,
        joinedTournamentIds: Set<String> = emptySet()
    ): List<NotificationItem> {
        val items = mutableListOf<NotificationItem>()
        try {
            val globalBody = getJson("notifications")
            if (globalBody != "null" && globalBody.isNotBlank()) {
                parseNotificationsInto(
                    obj = JSONObject(globalBody),
                    lastChecked = lastChecked,
                    isPersonal = false,
                    joinedTournamentIds = joinedTournamentIds,
                    out = items
                )
            }
        } catch (_: Exception) {
        }
        try {
            val userBody = getJson("users/$uid/notifications")
            if (userBody != "null" && userBody.isNotBlank()) {
                parseNotificationsInto(
                    obj = JSONObject(userBody),
                    lastChecked = lastChecked,
                    isPersonal = true,
                    joinedTournamentIds = joinedTournamentIds,
                    out = items
                )
            }
        } catch (_: Exception) {
        }
        return items.sortedByDescending { it.timestamp }
    }

    private fun parseNotificationsInto(
        obj: JSONObject,
        lastChecked: Long,
        isPersonal: Boolean,
        joinedTournamentIds: Set<String>,
        out: MutableList<NotificationItem>
    ) {
        val keys = obj.keys()
        while (keys.hasNext()) {
            val id = keys.next()
            val n = obj.optJSONObject(id) ?: continue
            val type = n.optString("type", "")
            val tournamentId = n.optString("tournamentId", "")
            val title = n.optString("title", "Notification")
            val message = n.optString("message", "")
            val isRoomCredentialAlert = type.equals("room_id_pass", ignoreCase = true) ||
                (message.contains("room id", ignoreCase = true) && message.contains("pass", ignoreCase = true))

            // Strict privacy: never expose Room ID/Password notifications globally or to non-joined players
            if (!isPersonal && isRoomCredentialAlert) continue
            if (isPersonal && isRoomCredentialAlert && tournamentId.isNotBlank() && tournamentId !in joinedTournamentIds) {
                continue
            }

            val ts = n.optLong("timestamp", 0L)
            out.add(
                NotificationItem(
                    id = id,
                    title = title,
                    message = message,
                    imageUrl = n.optString("imageUrl", ""),
                    timestamp = ts,
                    isUnread = ts > lastChecked
                )
            )
        }
    }

    suspend fun markNotificationsRead(uid: String): Long {
        val now = System.currentTimeMillis()
        patchJson("users/$uid", JSONObject().put("lastCheckedNotifications", now))
        return now
    }

    // ==================== MATCH HISTORY ====================

    suspend fun fetchMatchHistory(uid: String): List<MatchHistoryItem> {
        val body = getJson("users/$uid/matchHistory")
        if (body == "null" || body.isBlank()) return emptyList()
        val obj = JSONObject(body)
        val result = mutableListOf<MatchHistoryItem>()
        val keys = obj.keys()
        while (keys.hasNext()) {
            val id = keys.next()
            val m = obj.optJSONObject(id) ?: continue
            result.add(
                MatchHistoryItem(
                    id = id,
                    tournamentName = m.optString("tournamentName", "Tournament"),
                    rank = m.optInt("rank", 0),
                    kills = m.optInt("kills", 0),
                    earnings = m.optDouble("earnings", 0.0).safeDouble(),
                    date = m.optLong("date", 0L)
                )
            )
        }
        return result.sortedByDescending { it.date }
    }

    // ==================== TOURNAMENT CHAT ====================

    suspend fun fetchChatMessages(tournamentId: String): List<ChatMessage> {
        val body = getJson("chats/$tournamentId")
        if (body == "null" || body.isBlank()) return emptyList()
        val obj = JSONObject(body)
        val result = mutableListOf<ChatMessage>()
        val keys = obj.keys()
        while (keys.hasNext()) {
            val id = keys.next()
            val c = obj.optJSONObject(id) ?: continue
            val replyObj = c.optJSONObject("replyTo")
            val reply = replyObj?.let {
                ChatReplyTo(
                    originalSenderName = it.optString("originalSenderName", ""),
                    originalMessage = it.optString("originalMessage", "")
                )
            }
            result.add(
                ChatMessage(
                    id = id,
                    uid = c.optString("uid", ""),
                    displayName = c.optString("displayName", "Player"),
                    message = c.optString("message", ""),
                    timestamp = c.optLong("timestamp", 0L),
                    replyTo = reply
                )
            )
        }
        return result.sortedBy { it.timestamp }.takeLast(60)
    }

    suspend fun sendChatMessage(
        tournamentId: String,
        profile: UserProfile,
        message: String,
        replyTo: ChatReplyTo?
    ) {
        val payload = JSONObject()
            .put("uid", profile.uid)
            .put("displayName", profile.displayName)
            .put("message", message)
            .put("timestamp", System.currentTimeMillis())
        if (replyTo != null) {
            payload.put(
                "replyTo",
                JSONObject()
                    .put("originalSenderName", replyTo.originalSenderName)
                    .put("originalMessage", replyTo.originalMessage)
            )
        }
        postJson("chats/$tournamentId", payload)
    }

    private fun generateReferralCode(length: Int = 8): String {
        val chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789"
        return buildString {
            repeat(length) { append(chars[Random.nextInt(chars.length)]) }
        }
    }

    private fun Double.safeDouble(): Double = if (isNaN() || isInfinite()) 0.0 else this

    private fun formatAmount(value: Double): String =
        if (value == value.toLong().toDouble()) value.toLong().toString() else "%.2f".format(value)
}
