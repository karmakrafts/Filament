## [Unreleased]

### Added

- `ThreadLocal` wrapper type for a common way to express TLS through kTLS module
- `Thread.spinLoopHint()` for more efficient spin loops compared to `Thread.yield()` if applicable
- `Processor.vendor` exposes the human-readable CPU vendor name
- `Processor.model` exposes the human-readable CPU model name
- `Processor.ticksSupported` to determine whether the CPU has a timestamp counter
- `Processor.ticks` to get the timestamp counter of the CPU

### Fixed

- Flakey multithreaded dispatch test in `ExecutorDispatcherTest`
- Broken return code comparison in some native `Mutex` and `SharedMutex` implementations

### Changed

- **BREAKING**: Renamed `ThreadWithResult.joinWithResult` to `ThreadWithResult.joinWithResult`
- Updated to Gradle 9.9.3
- Updated to AGP 9.5.3
- Updated to Kotlin 2.5.0-RC2
- Updated to kotlinx.io 0.9.3
- Updated to Dokka 2.3.0
- Updated to Karma Conventions 1.23.0.329-SNAPSHOT
- Updated to kotlinx.serialization 1.13.0
- Updated to OSHI 7.8.0
- Improved test coverage across public API

## [2.3.0]

### Changed

- Updated to Gradle 9.8.1
- Updated to Kotlin 2.4.21
- Updated to AGP 9.4.1
- Updated to Karma Conventions 1.21.1
- Updated to JNA 5.19.1
- Switched to NMCP publishing

## [2.2.0]

### Changed

- Downgraded to Gradle 9.4.1 because IDEA compatibility regression
- Updated Kotlin to 2.4.0
- Updated kotlinx.coroutines to 1.11.0
- Updated Karma Conventions to 1.17.0
- Updated Android Gradle to 9.2.1
- Updated JNA to 5.19.0

## [2.1.1]

### Changed

- Updated Kotlin to 2.3.21
- Updated Gradle to 9.5.0
- Updated Karma Conventions to 1.16.1
- Updated Android Gradle to 9.2.0
- Updated Dokka to 2.2.0

## [2.1.0]

### Changed

- Updated Kotlin to 2.3.20
- Updated Karma Conventions to 1.15.0

## [2.0.0]

### Added

- Convenience overload for `Thread.sleep` which accepts and returns a `Duration`
- Thread affinity support for Kotlin/Native on Linux
- Thread affinity support for Kotlin/Native on Windows
- Thread affinity support for Kotlin/Native on macOS
- Support for custom thread stack sizes
- Threads may return a result when explicitly typed during creation

### Changed

- Updated Karma Conventions to 1.14.0
- Updated Android Gradle to 9.1.0
- Updated Gradle to 9.4.0

## [1.7.2]

### Changed

- Updated Karma Conventions to 1.12.5
- Updated Android Gradle to 9.0.1
- Documentation now links to external sources

## [1.7.1]

### Fixed

- Fixed wrong repository URL in changelog update CI task

## [1.7.0]

### Added

- Added CHANGELOG.md and automatic release notes

### Changed

- Updated to Kotlin 2.3.20-Beta2
- Updated to Gradle 9.3.1
- Updated Karma Conventions to 1.10.16