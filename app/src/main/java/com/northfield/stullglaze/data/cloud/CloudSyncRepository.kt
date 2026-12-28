package com.northfield.stullglaze.data.cloud

import android.app.Activity
import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.northfield.stullglaze.BuildConfig
import com.northfield.stullglaze.domain.model.GlazeRecipe
import com.northfield.stullglaze.domain.model.RawMaterial
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

data class CloudSyncState(
    val firebaseAvailable: Boolean = false,
    val signedInUid: String? = null,
    val userEmail: String? = null,
    val userDisplayName: String? = null,
    val isSyncing: Boolean = false,
    val lastSyncEpochMs: Long? = null,
    val statusMessage: String? = null,
)

class CloudSyncRepository(
    private val context: Context,
) {
    private val json = Json { ignoreUnknownKeys = true }
    private val _state = MutableStateFlow(CloudSyncState())
    val state: StateFlow<CloudSyncState> = _state.asStateFlow()

    fun refreshAvailability() {
        val available = runCatching { FirebaseApp.getApps(context).isNotEmpty() }.getOrDefault(false)
        if (!available) {
            _state.update { it.copy(firebaseAvailable = false) }
            return
        }
        val auth = getTenantAuth()
        val user = auth?.currentUser
        _state.update {
            it.copy(
                firebaseAvailable = true,
                signedInUid = user?.uid,
                userEmail = user?.email,
                userDisplayName = user?.displayName,
            )
        }
    }

    suspend fun signInWithGoogle(activity: Activity): Result<Unit> =
        withContext(Dispatchers.IO) {
            if (FirebaseApp.getApps(context).isEmpty()) {
                return@withContext Result.failure(
                    IllegalStateException("Cloud sync is unavailable in offline/CI preview builds."),
                )
            }
            val webClientIdRes =
                context.resources.getIdentifier(
                    "default_web_client_id",
                    "string",
                    context.packageName,
                )
            val serverClientId =
                if (webClientIdRes != 0) context.getString(webClientIdRes) else ""
            if (serverClientId.isBlank()) {
                return@withContext Result.failure(
                    IllegalStateException("Google OAuth web client ID is not configured."),
                )
            }

            runCatching {
                val googleIdOption =
                    GetGoogleIdOption.Builder()
                        .setFilterByAuthorizedAccounts(false)
                        .setServerClientId(serverClientId)
                        .build()
                val request =
                    GetCredentialRequest.Builder()
                        .addCredentialOption(googleIdOption)
                        .build()
                val credentialManager = CredentialManager.create(activity)
                val result = credentialManager.getCredential(activity, request)
                val googleCred = GoogleIdTokenCredential.createFrom(result.credential.data)
                val firebaseCred = GoogleAuthProvider.getCredential(googleCred.idToken, null)
                val auth =
                    getTenantAuth()
                        ?: error("Firebase Auth unavailable")
                val authResult = auth.signInWithCredential(firebaseCred).await()
                val user = authResult.user
                _state.update {
                    it.copy(
                        firebaseAvailable = true,
                        signedInUid = user?.uid,
                        userEmail = user?.email,
                        userDisplayName = user?.displayName,
                        statusMessage = "Signed in as ${user?.email ?: "Studio Member"}",
                    )
                }
            }.onFailure { err ->
                _state.update {
                    it.copy(statusMessage = err.message ?: "Google Sign-In did not complete.")
                }
            }
        }

    fun signOut() {
        getTenantAuth()?.signOut()
        _state.update {
            it.copy(
                signedInUid = null,
                userEmail = null,
                userDisplayName = null,
                statusMessage = "Signed out. Local studio data stays offline on device.",
            )
        }
    }

    suspend fun syncUpAndDown(
        localRecipes: List<GlazeRecipe>,
        localMaterials: List<RawMaterial>,
    ): Result<Pair<List<GlazeRecipe>, List<RawMaterial>>> =
        withContext(Dispatchers.IO) {
            if (FirebaseApp.getApps(context).isEmpty()) {
                return@withContext Result.failure(
                    IllegalStateException("Offline build — recipes remain stored safely in Room."),
                )
            }
            val auth = getTenantAuth()
            val uid = auth?.currentUser?.uid
            if (uid.isNullOrBlank()) {
                return@withContext Result.failure(
                    IllegalStateException("Sign in with Google first to sync across devices."),
                )
            }
            val db =
                getNamedFirestore()
                    ?: return@withContext Result.failure(
                        IllegalStateException("Cloud Firestore unavailable."),
                    )

            _state.update { it.copy(isSyncing = true, statusMessage = null) }
            runCatching {
                val recipesCol =
                    db.collection("users")
                        .document(uid)
                        .collection("records")
                        .document("glaze_recipes")
                        .collection("items")

                localRecipes.forEach { recipe ->
                    val payload =
                        mapOf(
                            "id" to recipe.id,
                            "name" to recipe.name,
                            "updatedAtEpochMs" to recipe.updatedAtEpochMs,
                            "payloadJson" to json.encodeToString(recipe),
                        )
                    recipesCol.document(recipe.id).set(payload, SetOptions.merge()).await()
                }

                val materialsCol =
                    db.collection("users")
                        .document(uid)
                        .collection("records")
                        .document("custom_materials")
                        .collection("items")

                localMaterials.filter { it.isCustom }.forEach { mat ->
                    val payload =
                        mapOf(
                            "id" to mat.id,
                            "name" to mat.name,
                            "payloadJson" to json.encodeToString(mat),
                        )
                    materialsCol.document(mat.id).set(payload, SetOptions.merge()).await()
                }

                val remoteRecipes =
                    recipesCol.limit(250).get().await().documents.mapNotNull { doc ->
                        val raw = doc.getString("payloadJson") ?: return@mapNotNull null
                        if (raw.length > 100_000) return@mapNotNull null
                        runCatching { json.decodeFromString<GlazeRecipe>(raw) }.getOrNull()
                    }
                val remoteMaterials =
                    materialsCol.limit(250).get().await().documents.mapNotNull { doc ->
                        val raw = doc.getString("payloadJson") ?: return@mapNotNull null
                        if (raw.length > 100_000) return@mapNotNull null
                        runCatching { json.decodeFromString<RawMaterial>(raw) }.getOrNull()
                    }

                _state.update {
                    it.copy(
                        isSyncing = false,
                        lastSyncEpochMs = System.currentTimeMillis(),
                        statusMessage = "Synced ${remoteRecipes.size} glaze recipes to cloud binder.",
                    )
                }
                remoteRecipes to remoteMaterials
            }.onFailure { err ->
                _state.update {
                    it.copy(
                        isSyncing = false,
                        statusMessage = err.message ?: "Cloud sync paused (offline).",
                    )
                }
            }
        }

    private fun getTenantAuth(): FirebaseAuth? =
        runCatching {
            FirebaseAuth.getInstance().apply {
                setTenantId(BuildConfig.FIREBASE_TENANT_ID)
            }
        }.getOrNull()

    private fun getNamedFirestore(): FirebaseFirestore? =
        runCatching {
            FirebaseFirestore.getInstance(
                FirebaseApp.getInstance(),
                BuildConfig.FIRESTORE_DATABASE_ID,
            )
        }.getOrNull()
}
