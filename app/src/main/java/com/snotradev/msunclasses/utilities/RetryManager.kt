package com.snotradev.msunclasses.utilities

import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class RetryManager() {
    private val hasToRetryByContextMutableStateFlow = MutableStateFlow(false)
    val hasToRetryByContextStateFlow = hasToRetryByContextMutableStateFlow.asStateFlow()

    private val toRetryBackStack = mutableMapOf<String, () -> Unit>()
    private val toRetryByContext = object {
        var contextID = ""
        val map = mutableMapOf<String, () -> Unit>()
    }

    fun setContext(contextID: String, previousToBackStack: Boolean){
        if (contextID != toRetryByContext.contextID) {
            if (previousToBackStack) toRetryBackStack += toRetryByContext.map
            toRetryByContext.contextID = contextID
            toRetryByContext.map.clear()
            hasToRetryByContextMutableStateFlow.value = false
        }
        Log.d("DEBUG", "Retry Manager: new context $contextID, toRetryBackStack size ${toRetryBackStack.size}, previousToBackStack is $previousToBackStack")
    }

    fun addBlock(blockID: String, block: () -> Unit){
        Log.d("DEBUG", "Retry Manager: block $blockID added to context")
        hasToRetryByContextMutableStateFlow.value = true
        toRetryByContext.map[blockID] = block
    }

    fun removeBlockFromContext(blockID: String){
        Log.d("DEBUG", "Retry Manager: block $blockID removed from context")
        toRetryByContext.map.remove(blockID)
        if (toRetryByContext.map.isEmpty()){
            hasToRetryByContextMutableStateFlow.value = false
        }
    }

    fun removeAllFromContext(){
        Log.d("DEBUG", "Retry Manager: all blocks was removed from context")
        toRetryByContext.map.clear()
        hasToRetryByContextMutableStateFlow.value = false
    }

    fun clearBackStack(){
        Log.d("DEBUG", "Retry Manager: all blocks was removed from backstack - size ${toRetryBackStack.size}")
        toRetryBackStack.clear()
    }

    fun invokeAll(){
        hasToRetryByContextMutableStateFlow.value = false
        toRetryBackStack += toRetryByContext.map
        toRetryBackStack.forEach { (_, block) -> block() }
        toRetryBackStack.clear()
        Log.d("DEBUG", "Retry Manager: Invoked all. toRetryBackStack size ${toRetryBackStack.size}, toRetryByContext size ${toRetryByContext.map.size}")
    }
}