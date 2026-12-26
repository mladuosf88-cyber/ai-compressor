package com.app.ai_compressor.pipeline

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit

class AgentScheduler(private val scope:CoroutineScope,private val maxParallel:Int=2,private val onError:(String,Throwable)->Unit={_,_->}) {
    data class Task(val agentName:String,val itemId:String,val execute:suspend()->Unit)
    private val semaphore=Semaphore(maxParallel); private val tasks=Channel<Task>(Channel.UNLIMITED)
    init { scope.launch { for(task in tasks) semaphore.withPermit { launch { try{task.execute()}catch(t:Throwable){onError("${task.agentName}@${task.itemId}",t)} } } } }
    suspend fun submit(task:Task)=tasks.send(task)
    fun close(){tasks.close()}
}
