package com.example.data

import android.content.Context
import com.example.R
import com.example.model.ArtifactSpirit
import com.example.model.CultivatorProfile
import com.example.model.EquipmentItem
import com.example.model.EquipmentSlot
import com.example.model.GearRarity
import com.example.model.SpiritCatalog
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class GameRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("Pengguna harus masuk dengan Google sebelum mengakses Firestore.")
    }

    fun observeProfile(userId: String): Flow<CultivatorProfile?> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Sesi akun berubah; menolak pembacaan profil lintas pengguna." }
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) null
                    else snapshot.toObject(
                        CultivatorProfile::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeEquipment(userId: String): Flow<List<EquipmentItem>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Sesi akun berubah; menolak pembacaan perlengkapan lintas pengguna." }
        val path = "users/$uid/equipment"
        emitAll(
            db.collection("users").document(uid).collection("equipment")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        EquipmentItem::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeSpirits(userId: String): Flow<List<ArtifactSpirit>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Sesi akun berubah; menolak pembacaan roh lintas pengguna." }
        val path = "users/$uid/spirits"
        emitAll(
            db.collection("users").document(uid).collection("spirits")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        ArtifactSpirit::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun ensureInitialProfile(userId: String, defaultName: String): Result<Unit> {
        val userPath = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "UID pengguna tidak cocok." }
            val userRef = db.collection("users").document(uid)
            val snapshot = userRef.get().await()
            if (!snapshot.exists()) {
                val safeName = defaultName.trim().ifBlank { "Pandai Besi Lin" }.take(30)
                val initialProfile = CultivatorProfile(
                    userId = uid,
                    cultivatorName = if (safeName.length < 2) "Kultivator" else safeName,
                    realmIndex = 0,
                    realmSubStage = 1,
                    cultivationExp = 0,
                    furnaceLevel = 1,
                    furnaceExp = 0,
                    spiritStones = 260,
                    immortalJades = 35,
                    forgingEssence = 50,
                    currentStage = 1,
                    highestStage = 1,
                    totalForged = 0,
                    autoForgeUnlocked = true
                )
                val starterWeapon = EquipmentItem(
                    id = EquipmentSlot.WEAPON.docId,
                    userId = uid,
                    slot = EquipmentSlot.WEAPON.name,
                    name = "Pedang Besi Retak",
                    rarity = GearRarity.MORTAL.name,
                    level = 1,
                    atkBonus = 14,
                    hpBonus = 24,
                    defBonus = 2,
                    spdBonus = 2,
                    critPercent = 2,
                    lifestealPercent = 0,
                    powerScore = 76
                )
                val starterTemplate = SpiritCatalog.templates[1] // Roh Pedang Bintang born from forge explosion
                val starterSpirit = ArtifactSpirit(
                    id = starterTemplate.templateId,
                    userId = uid,
                    templateId = starterTemplate.templateId,
                    name = starterTemplate.name,
                    title = starterTemplate.title,
                    rarity = starterTemplate.rarity.name,
                    level = 1,
                    atkPercent = starterTemplate.baseAtkPercent,
                    hpPercent = starterTemplate.baseHpPercent,
                    skillName = starterTemplate.skillName,
                    skillDesc = starterTemplate.skillDesc,
                    deployed = true
                )
                val batch = db.batch()
                batch.set(userRef, initialProfile.toCreateMap(uid))
                batch.set(
                    userRef.collection("equipment").document(EquipmentSlot.WEAPON.docId),
                    starterWeapon.toCreateMap(uid)
                )
                batch.set(
                    userRef.collection("spirits").document(starterTemplate.templateId),
                    starterSpirit.toCreateMap(uid)
                )
                batch.commit().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, userPath)
            Result.failure(e)
        }
    }

    suspend fun updateProfile(userId: String, profile: CultivatorProfile): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Sesi akun berubah; menolak penulisan lintas pengguna." }
            db.collection("users").document(uid)
                .update(profile.toUpdateMap())
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun equipItemAndSyncProfile(
        userId: String,
        item: EquipmentItem,
        slotAlreadyEquipped: Boolean,
        updatedProfile: CultivatorProfile
    ): Result<Unit> {
        val slotDocId = item.slotEnum.docId
        val equipPath = "users/$userId/equipment/$slotDocId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Sesi akun berubah; menolak penulisan lintas pengguna." }
            val userRef = db.collection("users").document(uid)
            val equipRef = userRef.collection("equipment").document(slotDocId)

            val batch = db.batch()
            if (slotAlreadyEquipped) {
                batch.update(equipRef, item.toUpdateMap())
            } else {
                val actuallyExists = equipRef.get().await().exists()
                if (actuallyExists) {
                    batch.update(equipRef, item.toUpdateMap())
                } else {
                    batch.set(equipRef, item.toCreateMap(uid))
                }
            }
            batch.update(userRef, updatedProfile.toUpdateMap())
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, equipPath)
            Result.failure(e)
        }
    }

    suspend fun unlockOrUpgradeSpirit(
        userId: String,
        spirit: ArtifactSpirit,
        alreadyUnlocked: Boolean,
        updatedProfile: CultivatorProfile
    ): Result<Unit> {
        val spiritDocId = spirit.templateId
        val spiritPath = "users/$userId/spirits/$spiritDocId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Sesi akun berubah; menolak penulisan lintas pengguna." }
            require(spiritDocId.isNotBlank()) { "Template ID roh tidak boleh kosong." }
            val userRef = db.collection("users").document(uid)
            val spiritRef = userRef.collection("spirits").document(spiritDocId)

            val batch = db.batch()
            if (alreadyUnlocked) {
                batch.update(
                    spiritRef,
                    mapOf(
                        "level" to spirit.level.coerceIn(1, 100),
                        "atkPercent" to spirit.atkPercent.coerceIn(0, 500),
                        "hpPercent" to spirit.hpPercent.coerceIn(0, 500),
                        "deployed" to spirit.deployed,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            } else {
                batch.set(spiritRef, spirit.toCreateMap(uid))
            }
            batch.update(userRef, updatedProfile.toUpdateMap())
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, spiritPath)
            Result.failure(e)
        }
    }

    suspend fun setSpiritDeployed(
        userId: String,
        spiritId: String,
        deployed: Boolean
    ): Result<Unit> {
        val path = "users/$userId/spirits/$spiritId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Sesi akun berubah; menolak penulisan lintas pengguna." }
            require(spiritId.isNotBlank()) { "Spirit ID tidak boleh kosong." }
            db.collection("users").document(uid)
                .collection("spirits").document(spiritId)
                .update(
                    mapOf(
                        "deployed" to deployed,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }
}
