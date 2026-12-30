package com.snotradev.msunclasses.data.network

import com.snotradev.msunclasses.data.local.DataState
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.receiveAsFlow

interface Loader<D>{
    val state: StateFlow<DataState<D>>
    fun reload()
}

class VariableLoader<D, P>(
    initialParam: P? = null,
    stateFlowBuilder: (triggerFlow: Flow<P>) -> StateFlow<DataState<D>>
): Loader<D> {
    private var lastParam = initialParam
    private val trigger = Channel<P>(Channel.CONFLATED).apply {
        initialParam?.let { trySend(it) }
    }
    override val state = stateFlowBuilder(trigger.receiveAsFlow())

    override fun reload() { lastParam?.let {trigger.trySend(it)} }

    fun load(loadParam: P) {
        lastParam = loadParam
        trigger.trySend(loadParam)
    }
}

class SimpleLoader<D>(
    autoLoad: Boolean = false,
    stateFlowBuilder: (triggerFlow: Flow<Unit>) -> StateFlow<DataState<D>>
): Loader<D> {
    private val trigger = Channel<Unit>(Channel.CONFLATED).apply {
        if (autoLoad) trySend(Unit)
    }
    override val state = stateFlowBuilder(trigger.receiveAsFlow())

    override fun reload() { trigger.trySend(Unit) }
}