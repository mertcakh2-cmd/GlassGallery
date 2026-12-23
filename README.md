# GlassGallery

An Android photo gallery with a Liquid Glass-inspired interface and a Rust backend.

## Features
- Android photo picker
- Gallery grid
- People collections with manually assigned names
- Place organization
- Search interface
- Rust JNI backend
- Local-first privacy design

## Technology
- Kotlin
- Jetpack Compose
- Rust
- JNI
- rust-glass research/integration

## Liquid Glass
Framework: https://github.com/MasterKPG/rust-glass

The upstream framework currently documents desktop platforms.
The Android interface uses native Compose while Android compatibility
of rust-glass is investigated.

## Privacy
Photos are selected using Android's system photo picker.
No automatic biometric identification is performed.
