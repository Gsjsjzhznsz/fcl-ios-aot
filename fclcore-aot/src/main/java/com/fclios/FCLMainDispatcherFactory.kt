package com.fclios

import android.os.Handler
import android.os.Looper
import kotlinx.coroutines.InternalCoroutinesApi
import kotlinx.coroutines.MainCoroutineDispatcher
import kotlinx.coroutines.Runnable
import kotlinx.coroutines.internal.MainDispatcherFactory
import kotlin.coroutines.CoroutineContext

@OptIn(InternalCoroutinesApi::class)
class FCLMainDispatcherFactory : MainDispatcherFactory {
    override val loadPriority: Int = 100

    override fun createDispatcher(allFactories: List<MainDispatcherFactory>): MainCoroutineDispatcher {
        return FCLMainDispatcher
    }

    override fun hintOnError(): String = "FCL iOS MainLooper Dispatcher"
}

private object FCLMainDispatcher : MainCoroutineDispatcher() {
    private val handler = Handler(Looper.getMainLooper())

    override val immediate: MainCoroutineDispatcher get() = this

    override fun dispatch(context: CoroutineContext, block: Runnable) {
        handler.post(block)
    }

    override fun toString(): String = "FCLMainDispatcher"
}
