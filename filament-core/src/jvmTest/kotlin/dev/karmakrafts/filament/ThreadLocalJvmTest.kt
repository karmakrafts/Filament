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

import kotlin.concurrent.atomics.AtomicInt
import kotlin.concurrent.atomics.fetchAndIncrement
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertSame

class ThreadLocalJvmTest {
    @Test
    fun initializerRunsLazilyOnceOnEachAccessingThread() {
        val calls = AtomicInt(0)
        val local = ThreadLocal {
            val _ = calls.fetchAndIncrement()
            Thread.id
        }
        assertEquals(0, calls.load())
        assertEquals(Thread.id, local.value)
        assertEquals(Thread.id, local.value)
        assertEquals(1, calls.load())
        repeat(2) {
            val result = Thread<Triple<ULong, ULong, ULong>> {
                Triple(Thread.id, local.value, local.value)
            }.joinWithResult()
            assertEquals(result.first, result.second)
            assertEquals(result.first, result.third)
        }
        assertEquals(3, calls.load())
        assertEquals(Thread.id, local.value)
    }

    @Test
    fun assignmentBeforeFirstReadSkipsInitializer() {
        val calls = AtomicInt(0)
        val local = ThreadLocal {
            val _ = calls.fetchAndIncrement()
            "initial"
        }
        local.value = "parent"
        assertEquals("parent", local.value)
        val result = Thread<String> {
            local.value = "worker"
            local.value
        }.joinWithResult()
        assertEquals("worker", result)
        assertEquals("parent", local.value)
        assertEquals(0, calls.load())
    }

    @Test
    fun failedInitializationCanBeRetried() {
        val exception = IllegalStateException("Expected failure")
        var calls = 0
        val local = ThreadLocal {
            if (calls++ == 0) throw exception
            42
        }
        assertSame(exception, assertFailsWith<IllegalStateException> { local.value })
        assertEquals(42, local.value)
        assertEquals(42, local.value)
        assertEquals(2, calls)
    }
}