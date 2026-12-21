// 根构建脚本：只声明插件（版本来自 gradle/libs.versions.toml），不在根工程应用（tasks 1.1）
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.compose) apply false
}
