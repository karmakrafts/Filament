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

@file:OptIn(ExperimentalForeignApi::class)

package dev.karmakrafts.filament

import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.alloc
import kotlinx.cinterop.nativeHeap
import kotlinx.cinterop.ptr
import platform.posix.pthread_rwlock_init
import platform.posix.pthread_rwlock_rdlock
import platform.posix.pthread_rwlock_t
import platform.posix.pthread_rwlock_tryrdlock
import platform.posix.pthread_rwlock_trywrlock
import platform.posix.pthread_rwlock_unlock
import platform.posix.pthread_rwlock_wrlock

private value class AndroidSharedMutex(
    val handle: BoxedSharedMutexHandle
) : SharedMutex {
    override val writeLockable: Lockable
        get() = WriteLockable(this)

    override fun lockWrite() {
        val handle = handle.value
        check(handle is AndroidSharedMutexHandle) { "Handle is not an AndroidSharedMutexHandle" }
        pthread_rwlock_wrlock(handle.value.ptr)
    }

    override fun tryLockWrite(): Boolean {
        val handle = handle.value
        check(handle is AndroidSharedMutexHandle) { "Handle is not an AndroidSharedMutexHandle" }
        return pthread_rwlock_trywrlock(handle.value.ptr) == 0
    }

    override fun unlockWrite() {
        val handle = handle.value
        check(handle is AndroidSharedMutexHandle) { "Handle is not an AndroidSharedMutexHandle" }
        pthread_rwlock_unlock(handle.value.ptr)
    }

    override fun lock() {
        val handle = handle.value
        check(handle is AndroidSharedMutexHandle) { "Handle is not an AndroidSharedMutexHandle" }
        pthread_rwlock_rdlock(handle.value.ptr)
    }

    override fun tryLock(): Boolean {
        val handle = handle.value
        check(handle is AndroidSharedMutexHandle) { "Handle is not an AndroidSharedMutexHandle" }
        return pthread_rwlock_tryrdlock(handle.value.ptr) == 0
    }

    override fun unlock() {
        val handle = handle.value
        check(handle is AndroidSharedMutexHandle) { "Handle is not an AndroidSharedMutexHandle" }
        pthread_rwlock_unlock(handle.value.ptr)
    }
}

public actual fun SharedMutex(): SharedMutex =
    AndroidSharedMutex(BoxedSharedMutexHandle(AndroidSharedMutexHandle(nativeHeap.alloc<pthread_rwlock_t> {
        pthread_rwlock_init(ptr, null)
    })))