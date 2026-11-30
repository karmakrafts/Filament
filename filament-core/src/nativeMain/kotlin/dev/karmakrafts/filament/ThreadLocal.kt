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

@file:OptIn(ExperimentalNativeApi::class)

package dev.karmakrafts.filament

import kotlin.experimental.ExperimentalNativeApi
import kotlin.native.ref.WeakReference
import kotlin.native.concurrent.ThreadLocal as ThreadLocalMarker

@ThreadLocalMarker
private val tls: HashMap<WeakReference<Any>, Any?> = HashMap()

private class NativeThreadLocal<T>(val ref: Any = Any()) : ThreadLocal<T> {
    private val key: WeakReference<Any> = WeakReference(ref)

    @Suppress("UNCHECKED_CAST")
    override var value: T
        get() = tls[key] as T
        set(value) {
            tls[key] = value
        }
}

private fun cleanDeadRefs() {
    tls -= tls.keys.filter { holder -> holder.get() == null }.toSet()
}

/**
 * Creates independent thread-local storage whose uninitialized value is `null`.
 *
 * @param T The stored value type. Non-nullable values must be assigned before reading.
 * @return A new thread-local storage instance.
 */
public actual fun <T> ThreadLocal(): ThreadLocal<T> {
    cleanDeadRefs()
    return NativeThreadLocal()
}

/**
 * Creates thread-local storage and immediately initializes the creating thread's value.
 *
 * Other threads must assign their own value before reading it unless [T] is nullable.
 * The initializer is not retained or invoked on other threads.
 *
 * @param T The stored value type.
 * @param initialValue Invoked once on the creating thread to obtain its initial value.
 * @return A new thread-local storage instance.
 */
public actual fun <T> ThreadLocal(initialValue: () -> T): ThreadLocal<T> {
    cleanDeadRefs()
    return NativeThreadLocal<T>().apply {
        value = initialValue()
    }
}