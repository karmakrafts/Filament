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

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertSame

class ThreadLocalTest {
    @Test
    fun uninitializedNullableValueIsNull() {
        val local = ThreadLocal<String?>()
        assertNull(local.value)
    }

    @Test
    fun setAndGetValue() {
        val local = ThreadLocal<Int>()
        local.value = 42
        assertEquals(42, local.value)
        local.value = 123
        assertEquals(123, local.value)
    }

    @Test
    fun nullableValueCanBeClearedAndReassigned() {
        val local = ThreadLocal<String?>()
        local.value = "first"
        assertEquals("first", local.value)
        local.value = null
        assertNull(local.value)
        local.value = "second"
        assertEquals("second", local.value)
    }

    @Test
    fun initializerSuppliesAndRetainsValue() {
        var calls = 0
        val initial = Any()
        val local = ThreadLocal {
            calls++
            initial
        }
        assertSame(initial, local.value)
        assertSame(initial, local.value)
        assertEquals(1, calls)
        val replacement = Any()
        local.value = replacement
        assertSame(replacement, local.value)
        assertEquals(1, calls)
    }

    @Test
    fun initializerCanReturnNull() {
        var calls = 0
        val local = ThreadLocal<String?> {
            calls++
            null
        }
        assertNull(local.value)
        assertNull(local.value)
        assertEquals(1, calls)
    }

    @Test
    fun separateInstancesHaveIndependentValues() {
        val first = ThreadLocal { 1 }
        val second = ThreadLocal { 2 }
        assertEquals(1, first.value)
        assertEquals(2, second.value)
        first.value = 3
        assertEquals(3, first.value)
        assertEquals(2, second.value)
    }

    @Test
    fun valuesAreIsolatedBetweenThreads() {
        val local = ThreadLocal<String?>()
        local.value = "parent"
        repeat(2) { index ->
            val result = Thread<Pair<String?, String?>> {
                val before = local.value
                local.value = "worker $index"
                before to local.value
            }.joinWithResult()
            assertEquals(null to "worker $index", result)
            assertEquals("parent", local.value)
        }
    }

    @Test
    fun initializedValueIsNotChangedByAnotherThread() {
        val local = ThreadLocal { "initial" }
        assertEquals("initial", local.value)
        val result = Thread<String> {
            local.value = "worker"
            local.value
        }.joinWithResult()
        assertEquals("worker", result)
        assertEquals("initial", local.value)
    }

    @Test
    fun localPropertyDelegationReadsAndWritesValue() {
        val local = ThreadLocal { 42 }
        var value by local
        assertEquals(42, value)
        value = 123
        assertEquals(123, local.value)
        local.value = 456
        assertEquals(456, value)
        val readOnly by local
        assertEquals(456, readOnly)
    }

    @Test
    fun memberPropertyDelegationIsThreadLocal() {
        val local = ThreadLocal<String?>()
        val owner = object {
            var value by local
        }
        owner.value = "parent"
        val result = Thread<Pair<String?, String?>> {
            val before = owner.value
            owner.value = "worker"
            before to owner.value
        }.joinWithResult()
        assertEquals(null to "worker", result)
        assertEquals("parent", owner.value)
        assertEquals("parent", local.value)
    }
}