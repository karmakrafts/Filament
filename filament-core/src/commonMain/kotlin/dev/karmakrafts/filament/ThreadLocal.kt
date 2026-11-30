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

import kotlin.reflect.KProperty

/**
 * Stores a separate value for each thread accessing the same instance.
 *
 * Assignments on one thread do not change another thread's value. This instance can also
 * be used as a property delegate:
 * ```kotlin
 * var name by ThreadLocal { "unnamed" }
 * ```
 * Values are not copied: storing the same mutable object on multiple threads does not
 * make that object thread-safe.
 *
 * @param T The type of value stored for each thread.
 */
public interface ThreadLocal<T> {
    /**
     * The value associated with the current thread.
     *
     * Reading an uninitialized value is only supported when [T] is nullable, in which
     * case it returns `null`. For non-nullable types, assign a value before reading it
     * or use the factory accepting an initializer, subject to its platform-specific behavior.
     */
    public var value: T

    /**
     * Reads the current thread's [value] for a delegated property.
     *
     * @param thisRef The owner of the delegated property, or `null` for a local property.
     * @param property Metadata for the delegated property.
     * @return The value associated with the current thread.
     */
    public operator fun getValue(thisRef: Any?, property: KProperty<*>): T = value

    /**
     * Updates the current thread's [value] for a delegated property.
     *
     * @param thisRef The owner of the delegated property, or `null` for a local property.
     * @param property Metadata for the delegated property.
     * @param value The value to associate with the current thread.
     */
    public operator fun setValue(thisRef: Any?, property: KProperty<*>, value: T) {
        this.value = value
    }
}

/**
 * Creates thread-local storage without an initializer.
 *
 * Each thread must assign [ThreadLocal.value] before reading it unless [T] is nullable.
 * An uninitialized nullable value is `null`.
 *
 * @param T The type of value stored for each thread.
 * @return A new, independent thread-local storage instance.
 */
public expect fun <T> ThreadLocal(): ThreadLocal<T>

/**
 * Creates thread-local storage with an initial value supplied by [initialValue].
 *
 * On JVM and Android, the initializer runs on each thread when it first reads
 * [ThreadLocal.value], unless that thread has already assigned a value.
 * On Native, it runs immediately on the creating thread and initializes only that
 * thread's value; other threads must assign their own value before reading it
 * unless [T] is nullable.
 *
 * @param T The type of value stored for each thread.
 * @param initialValue Supplies an initial value according to the platform behavior above.
 * @return A new, independent thread-local storage instance.
 */
public expect fun <T> ThreadLocal(initialValue: () -> T): ThreadLocal<T>