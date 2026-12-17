package com.homemadefood.app.ui.courier

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.homemadefood.app.data.model.*
import com.homemadefood.app.data.repository.CourierRepository
import com.homemadefood.app.data.repository.CourierApiException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

data class CourierUiState(val busy: Boolean = false, val error: String? = null,
    val availability: CourierAvailability? = null, val tasks: List<CourierTask> = emptyList(),
    val details: Map<Long, DeliveryDetails> = emptyMap())

class CourierViewModel(private val repo: CourierRepository = CourierRepository()) : ViewModel() {
    private val mutable = MutableStateFlow(CourierUiState())
    val state = mutable.asStateFlow()
    private val mutex = Mutex()
    private suspend fun load(heartbeat: Boolean = false) {
        val availability = if (heartbeat) repo.heartbeat() else repo.availability()
        val tasks = repo.tasks()
        val details = tasks.filter { it.status == "Accepted" }.associate { it.id to repo.task(it.id) }
        mutable.value = CourierUiState(availability = availability, tasks = tasks, details = details)
    }
    private fun run(block: suspend () -> Unit) { viewModelScope.launch { mutex.withLock {
        mutable.value = mutable.value.copy(busy = true, error = null)
        try { block() }
        catch (e: CancellationException) { throw e }
        catch (e: Exception) {
            if (e is CourierApiException && e.status in listOf(401, 403)) {
                mutable.value = CourierUiState(error = e.message)
                return@withLock
            }
            // Refresh versions after a conflict or a committed failed-code attempt.
            try { load() }
            catch (cancel: CancellationException) { throw cancel }
            catch (refreshError: Exception) {
                if (refreshError is CourierApiException && refreshError.status in listOf(401, 403)) {
                    mutable.value = CourierUiState(error = refreshError.message)
                    return@withLock
                }
            }
            mutable.value = mutable.value.copy(error = e.message ?: "Bağlantı kurulamadı.")
        }
        finally { mutable.value = mutable.value.copy(busy = false) }
    } } }
    fun refresh(heartbeat: Boolean = false) = run { load(heartbeat) }
    fun availability(online: Boolean, available: Boolean) = run {
        val current = repo.availability()
        repo.online(online, available, current.version); load()
    }
    fun respond(id: Long, accept: Boolean) = run { repo.respond(id, accept); load() }
    fun step(id: Long, action: String, code: String?) = run {
        val details = repo.task(id)
        repo.step(id, action, details.version, code); load()
    }
    fun startReturn(id: Long, reason: String) = run {
        val details = repo.task(id)
        repo.startReturn(id, details.version, reason); load()
    }
}
