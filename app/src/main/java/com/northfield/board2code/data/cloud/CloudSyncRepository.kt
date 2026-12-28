package com.northfield.board2code.data.cloud

import android.annotation.SuppressLint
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
import com.northfield.board2code.BuildConfig
import com.northfield.board2code.R
import com.northfield.board2code.data.local.BoardDao
import com.northfield.board2code.data.local.BoardEntity
import com.northfield.board2code.data.local.BoardJsonMapper
import com.northfield.board2code.domain.BoardDocument
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

data class CloudAuthState(
    val isFirebaseConfigured: Boolean = false,
    val uid: String? = null,
    val email: String? = null,
    val displayName: String? = null,
    val lastSyncedAtMillis: Long = 0L,
    val isSyncing: Boolean = false,
    val statusNote: String? = null,
) {
    val isSignedIn: Boolean get() = !uid.isNullOrBlank()
}

/**
 * Tenant-scoped Identity Platform Auth + Named Cloud Firestore sync repository.
 * Strictly optional: degrades cleanly when Firebase config is absent or device is offline.
 */
class CloudSyncRepository(
    context: Context,
    private val boardDao: BoardDao,
) {
    private val appContext = context.applicationContext
    private val _authState = MutableStateFlow(CloudAuthState())
    val authState: StateFlow<CloudAuthState> = _authState.asStateFlow()

    init {
        refreshAuthSnapshot()
    }

    fun refreshAuthSnapshot() {
        val firebaseReady = FirebaseApp.getApps(appContext).isNotEmpty()
        if (!firebaseReady) {
            _authState.update { it.copy(isFirebaseConfigured = false, uid = null) }
            return
        }
        val auth = getTenantAuth()
        val user = auth?.currentUser
        _authState.update {
            it.copy(
                isFirebaseConfigured = true,
                uid = user?.uid,
                email = user?.email,
                displayName = user?.displayName,
            )
        }
    }

    @SuppressLint("DiscouragedApi")
    suspend fun signInWithGoogle(activity: Activity): Result<Unit> =
        withContext(Dispatchers.Main) {
            if (FirebaseApp.getApps(appContext).isEmpty()) {
                return@withContext Result.failure(IllegalStateException("Firebase not provisioned"))
            }
            val clientIdRes =
                appContext.resources.getIdentifier("default_web_client_id", "string", appContext.packageName)
            val webClientId = if (clientIdRes != 0) appContext.getString(clientIdRes) else ""
            if (webClientId.isBlank()) {
                return@withContext Result.failure(
                    IllegalStateException(appContext.getString(R.string.cloud_web_client_missing)),
                )
            }
            runCatching {
                val credentialManager = CredentialManager.create(activity)
                val googleIdOption =
                    GetGoogleIdOption.Builder()
                        .setFilterByAuthorizedAccounts(false)
                        .setServerClientId(webClientId)
                        .build()
                val request =
                    GetCredentialRequest.Builder()
                        .addCredentialOption(googleIdOption)
                        .build()
                val result = credentialManager.getCredential(activity, request)
                val tokenCred = GoogleIdTokenCredential.createFrom(result.credential.data)
                val firebaseCred = GoogleAuthProvider.getCredential(tokenCred.idToken, null)
                val auth = requireNotNull(getTenantAuth())
                auth.signInWithCredential(firebaseCred).await()
                refreshAuthSnapshot()
            }
        }

    fun signOut() {
        getTenantAuth()?.signOut()
        refreshAuthSnapshot()
    }

    suspend fun syncAllBoards(localBoards: List<BoardDocument>): Result<Int> =
        withContext(Dispatchers.IO) {
            val user = getTenantAuth()?.currentUser
            val db = getNamedFirestore()
            if (user == null || db == null) {
                return@withContext Result.failure(IllegalStateException("Sign in to sync cloud workspace"))
            }
            _authState.update { it.copy(isSyncing = true, statusNote = null) }
            val result =
                runCatching {
                    val uid = user.uid
                    val collection =
                        db.collection("users")
                            .document(uid)
                            .collection("records")
                            .document("diagram_captures")
                            .collection("items")

                    val now = System.currentTimeMillis()
                    localBoards.forEach { board ->
                        val entity = BoardJsonMapper.toEntity(board, syncedAtMillis = now)
                        collection.document(board.id).set(entityToMap(entity), SetOptions.merge()).await()
                        boardDao.upsertBoard(entity)
                    }

                    val remoteSnapshot = collection.get().await()
                    var mergedCount = 0
                    remoteSnapshot.documents.forEach { doc ->
                        val remoteEntity = mapToEntity(doc.id, doc.data ?: emptyMap())
                        if (remoteEntity != null) {
                            val local = boardDao.getBoardById(remoteEntity.id)
                            if (local == null || remoteEntity.updatedAtMillis > local.updatedAtMillis) {
                                boardDao.upsertBoard(remoteEntity)
                                mergedCount++
                            }
                        }
                    }
                    _authState.update {
                        it.copy(
                            isSyncing = false,
                            lastSyncedAtMillis = now,
                            statusNote = "Synced ${localBoards.size} boards",
                        )
                    }
                    localBoards.size + mergedCount
                }.onFailure { err ->
                    _authState.update {
                        it.copy(isSyncing = false, statusNote = err.localizedMessage)
                    }
                }
            result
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

    private fun entityToMap(entity: BoardEntity): Map<String, Any?> =
        mapOf(
            "id" to entity.id,
            "title" to entity.title,
            "mode" to entity.mode,
            "quadJson" to entity.quadJson,
            "nodesJson" to entity.nodesJson,
            "edgesJson" to entity.edgesJson,
            "tableJson" to entity.tableJson,
            "mermaidTheme" to entity.mermaidTheme,
            "sourcePreset" to entity.sourcePreset,
            "glareRemovalEnabled" to entity.glareRemovalEnabled,
            "customOverridesJson" to entity.customOverridesJson,
            "updatedAtMillis" to entity.updatedAtMillis,
            "syncedAtMillis" to entity.syncedAtMillis,
        )

    private fun mapToEntity(
        docId: String,
        data: Map<String, Any>,
    ): BoardEntity? {
        val title = data["title"] as? String ?: return null
        return BoardEntity(
            id = (data["id"] as? String) ?: docId,
            title = title,
            mode = (data["mode"] as? String) ?: "FLOWCHART",
            quadJson = (data["quadJson"] as? String) ?: "{}",
            nodesJson = (data["nodesJson"] as? String) ?: "[]",
            edgesJson = (data["edgesJson"] as? String) ?: "[]",
            tableJson = (data["tableJson"] as? String) ?: "{}",
            mermaidTheme = (data["mermaidTheme"] as? String) ?: "BLUEPRINT",
            sourcePreset = data["sourcePreset"] as? String,
            sourceImagePath = null,
            glareRemovalEnabled = (data["glareRemovalEnabled"] as? Boolean) ?: true,
            customOverridesJson = (data["customOverridesJson"] as? String) ?: "{}",
            updatedAtMillis = (data["updatedAtMillis"] as? Number)?.toLong() ?: 0L,
            syncedAtMillis = (data["syncedAtMillis"] as? Number)?.toLong() ?: 0L,
        )
    }
}
