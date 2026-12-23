# Rust Glass Android status

The Android application currently uses Jetpack Compose for its UI and a Rust
JNI library for the native engine bridge.

The upstream rust-glass crate is a GPU Liquid Glass framework, but its
published platform list does not currently list Android as a tested platform.
Its normal run() entry point is not an Android Activity integration.

Do not claim that the Android app uses the rust-glass renderer until an
Android-specific Winit event loop, Android Activity glue, GPU surface lifecycle,
and Android-compatible clipboard/URL handling have been implemented and tested.

Gallery functionality:
- Android system photo picker
- Persistent URI library
- Favorites
- Albums using user labels
- Manual people labels
- Place labels
- EXIF camera/date/dimension/GPS metadata when available
- Rust JNI shared library
