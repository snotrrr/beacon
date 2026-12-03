package com.snotradev.msunclasses.data

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.State
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.snotradev.msunclasses.data.local.DataState
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.SendChannel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlin.collections.plus

class LoaderManager() {
    private val activeLoaders = MutableStateFlow<Set<Loader<*, *>>>(emptySet())

    @OptIn(ExperimentalCoroutinesApi::class)
    fun hasErrorsFlow() = activeLoaders.flatMapLatest { loaders ->
        if (loaders.isEmpty()) return@flatMapLatest flowOf(false)

        val stateFlows = loaders.map { it.stateFlow }
        combine(stateFlows) { stateFlows ->
            stateFlows.any { it is DataState.Failure }
        }
    }

    fun observe(loader: Loader<*, *>) = activeLoaders.update { it + loader }

    fun unObserve(loader: Loader<*, *>) = activeLoaders.update { it - loader }

    fun reloadFailed() = activeLoaders.value.forEach {
        if (it.stateFlow.value is DataState.Failure) it.reload()
    }
}

abstract class Loader<T, R: Any>(
    val stateFlow: StateFlow<DataState<T>>,
    //TODO Создавать триггер внутри лоадера, и передавать все запросы на загрузку через load, иначе не сохраняется ластПарам и не работает перезагрузка запроса
    private val onObserve: (Loader<T, R>) -> Unit,
    private val onUnObserve: (Loader<T, R>) -> Unit
){
    private val loadingTriggersChannel = Channel<R>(Channel.CONFLATED)
    val loadingTriggersFlow = loadingTriggersChannel.receiveAsFlow()

    var lastLoadParam: R? = null
        private set

    protected fun _load(loadParam: R) =
        loadingTriggersChannel.trySend(loadParam).also { if (it.isSuccess) lastLoadParam = loadParam}

    fun reload(){
        val param = lastLoadParam
        if (param != null)
            loadingTriggersChannel.trySend(param)
    }

    @Composable
    fun observeAsStateWithLifecycle(): State<DataState<T>>{
        DisposableEffect(this) {
            onObserve(this@Loader)
            onDispose { onUnObserve(this@Loader) }
        }
        return stateFlow.collectAsStateWithLifecycle()
    }
}

class BasicLoader<T>(
    stateFlow: StateFlow<DataState<T>>,
    onObserve: (Loader<T, Unit>) -> Unit,
    onUnObserve: (Loader<T, Unit>) -> Unit
): Loader<T, Unit>(stateFlow, onObserve, onUnObserve){
    fun load() = _load(Unit)
}

class StatefulLoader<T, R: Any>(
    stateFlow: StateFlow<DataState<T>>,
    onObserve: (Loader<T, R>) -> Unit,
    onUnObserve: (Loader<T, R>) -> Unit
): Loader<T, R>(stateFlow, onObserve, onUnObserve){
    fun load(loadParam: R) = _load(loadParam)
}