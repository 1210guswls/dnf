// 루트 수준 build.gradle.kts 예시
plugins {
    alias(libs.plugins.androidApplication) apply false
    alias(libs.plugins.kotlinCompose) apply false
    alias(libs.plugins.hilt) apply false
    alias(libs.plugins.ksp) apply false
    // ❌ 기존에 있던 alias(libs.plugins.kotlinAndroid) apply false 가 있다면 과감히 삭제!
}