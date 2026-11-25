package com.smartsense.app.domain.usecase

import com.google.firebase.auth.FirebaseUser
import com.smartsense.app.data.repository.SensorRepository
import com.smartsense.app.domain.firebase.AuthRepository
import com.smartsense.app.domain.model.Sensor
import kotlinx.coroutines.flow.Flow
import timber.log.Timber
import javax.inject.Inject

class AccountUseCase @Inject constructor(
    private val repository: SensorRepository,
    private val sharedUseCase: SharedUseCase,
    private val authRepository: AuthRepository
    ) {
    suspend fun unregisterSensor(address: String, uploadSensorData: Boolean):Result<Boolean> = sharedUseCase.unregisterSensor(address,uploadSensorData)
    suspend fun unregisterSensorTankPermanent(address: String) = repository.unregisterSensorTankPermanent(address)

    fun getAllRegisteredSensors(): Flow<List<Sensor>> =
        sharedUseCase.getAllRegisteredSensors()

    suspend fun resetLocalDataForNewAccount()=repository.resetLocalDataForNewAccount()

    /**
     * After a sign-in, push every locally registered sensor and tank to the signed-in
     * account. Sensors paired while signed out (or under another account) are otherwise
     * never uploaded: [SharedUseCase.triggerSync] only runs on pair / remove / tank save.
     * Marking them PENDING makes `uploadPendingChanges` treat them as new for this
     * account; the uploads are merge writes, so re-sending already-synced data is safe.
     * Follows the same rule as the other sync triggers: only when "Upload Sensor Data"
     * is on.
     */
    suspend fun syncLocalDataAfterSignIn(uploadSensorData: Boolean) {
        if (!uploadSensorData) {
            Timber.tag("SyncTrigger").v("ℹ️ Post sign-in sync skipped: Upload disabled.")
            return
        }
        repository.resetLocalDataForNewAccount()
        Timber.tag("SyncTrigger").d("🚀 Sync triggered after sign-in")
        sharedUseCase.triggerSync()
    }


    fun getCurrentUser(): FirebaseUser?{
        return authRepository.getCurrentUser()
    }
}
