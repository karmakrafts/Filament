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

@file:JvmName("ThreadLocalImpl")

package dev.karmakrafts.filament

import java.lang.ThreadLocal as JThreadLocal

@JvmInline
private value class JvmThreadLocal<T>(val delegate: JThreadLocal<T> = JThreadLocal()) : ThreadLocal<T> {
    override var value: T
        get() = delegate.get()
        set(value) {
            delegate.set(value)
        }
}

/**
 * Creates independent thread-local storage whose uninitialized value is `null`.
 *
 * @param T The stored value type. Non-nullable values must be assigned before reading.
 * @return A new thread-local storage instance.
 */
public actual fun <T> ThreadLocal(): ThreadLocal<T> = JvmThreadLocal()

/**
 * Creates thread-local storage initialized lazily and independently on each thread.
 *
 * Assigning a value before the first read prevents initialization on that thread.
 *
 * @param T The stored value type.
 * @param initialValue Invoked on the accessing thread on its first read.
 * @return A new thread-local storage instance.
 */
public actual fun <T> ThreadLocal(initialValue: () -> T): ThreadLocal<T> =
    JvmThreadLocal(JThreadLocal.withInitial(initialValue))