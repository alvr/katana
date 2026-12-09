package dev.alvr.katana.core.common.di

// the Android actual is a typealias to `android.content.Context`, so this cannot be an interface
@Suppress("AbstractClassCanBeInterface") expect abstract class PlatformContext
