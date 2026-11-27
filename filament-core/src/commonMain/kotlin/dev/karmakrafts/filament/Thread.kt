/*
 * Copyright 2026 Karma Krafts
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package dev.karmakrafts.filament

import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

internal expect fun currentThread(): Thread

@PublishedApi
internal expect fun setThreadName(name: String?)

@PublishedApi
internal expect fun getThreadName(): String

@PublishedApi
internal expect fun getThreadId(): ULong

internal expect fun sleepThread(millis: Long): Long

internal expect fun yieldThread()

internal expect fun spinLoopHintThread()

/**
 * Represents a thread of execution in a multiprocessing environment.
 * This interface provides a cross-platform API for thread management.
 */
public interface Thread {
    public companion object {
        /**
         * Constant representing no CPU affinity.
         */
        public const val NO_AFFINITY: Int = -1

        /**
         * Constant representing the default stack size for new threads.
         */
        public const val DEFAULT_STACK_SIZE: Long = -1L

        /**
         * Gets or sets the name of the current thread.
         * Thread names are useful for debugging and logging purposes.
         */
        public inline var name: String
            get() = getThreadName()
            set(value) {
                setThreadName(value)
            }

        /**
         * Gets the unique identifier of the current thread.
         *
         * @return The thread ID as an unsigned long integer.
         */
        public inline val id: ULong
            get() = getThreadId()

        /**
         * Gets a reference to the current thread.
         *
         * @return A Thread object representing the current thread.
         */
        public fun current(): Thread = currentThread()

        /**
         * Yields the current thread's execution, allowing other threads to execute.
         * This is a hint to the scheduler that the current thread is willing to yield its current use of the CPU.
         */
        public fun yield(): Unit = yieldThread()

        /**
         * Hints that the current thread is busy-waiting in a spin loop.
         * Call this on each iteration while waiting for a condition to change.
         * The runtime or processor may use this hint to improve performance or reduce power consumption.
         * The hint may have no effect on platforms that do not support it.
         *
         * Unlike [yield], this is not a request to the scheduler to let other threads execute.
         * This does not provide synchronization or memory visibility guarantees;
         * the loop must use appropriate atomic operations or other synchronization to observe changes.
         */
        public fun spinLoopHint(): Unit = spinLoopHintThread()

        /**
         * Causes the current thread to sleep for the specified number of milliseconds.
         * The thread will not execute during this time unless interrupted.
         *
         * @param millis The number of milliseconds to sleep.
         * @return The actual time slept in milliseconds, which may differ from the requested time.
         */
        public fun sleep(millis: Long): Long = sleepThread(millis)

        /**
         * Same as [sleep], except that it takes and returns a [Duration] for ease-of-use.
         */
        public fun sleep(duration: Duration): Duration = sleep(duration.inWholeMilliseconds).milliseconds
    }

    /**
     * The CPU affinity of this thread, or [NO_AFFINITY] if none is set.
     */
    public val affinity: Int

    /**
     * True if this thread is running and hasn't been joined.
     */
    public val isAlive: Boolean

    /**
     * True if this thread was detached from the parent thread,
     * meaning it will keep running even if the creating thread terminates.
     */
    public val isDetached: Boolean

    /**
     * Waits for this thread to die.
     * The calling thread will block until this thread has completed its execution.
     */
    public fun join()

    /**
     * Detaches this thread, allowing it to run independently of the parent thread.
     * A detached thread will continue to run even after the parent thread has completed.
     */
    public fun detach()
}

/**
 * Creates and starts a new [Thread].
 *
 * @param affinity The CPU affinity for the new thread. Defaults to [Thread.NO_AFFINITY].
 * @param stackSize The stack size for the new thread in bytes. Defaults to [Thread.DEFAULT_STACK_SIZE].
 * @param detached Whether the thread should be created in a detached state. Defaults to `false`.
 * @param function The block of code to be executed by the thread.
 * @return A new [Thread] instance.
 */
public expect fun Thread(
    affinity: Int = Thread.NO_AFFINITY,
    stackSize: Long = Thread.DEFAULT_STACK_SIZE,
    detached: Boolean = false,
    function: () -> Unit
): Thread
