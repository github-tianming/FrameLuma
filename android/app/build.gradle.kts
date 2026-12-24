import org.gradle.api.artifacts.component.ModuleComponentIdentifier
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.gouying.app"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.gouying.app"
        minSdk = 29
        targetSdk = 36
        versionCode = 1
        versionName = "0.1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            // R8 混淆与资源压缩在 tasks 18.1 开启；当前先保证 release 变体可编译。
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }

    lint {
        abortOnError = true
        warningsAsErrors = false
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.androidx.datastore.preferences)

    testImplementation(libs.junit)
    testImplementation(libs.org.json)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.turbine)
    testImplementation(libs.okhttp)
    testImplementation(libs.okhttp.mockwebserver)

    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.androidx.test.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)

    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}

// ── 依赖审查（tasks 1.6）────────────────────────────────────────────────────
// 构影无服务端、无广告、无埋点：禁止 Google Play 服务、Firebase、广告 / 埋点 / 崩溃上报 SDK。
val bannedDependencyPrefixes = listOf(
    "com.google.android.gms",
    "com.google.firebase",
    "com.google.android.play",
    "com.google.android.ump",
    "com.google.ads",
    "com.google.analytics",
    "com.google.android.datatransport",
    "com.applovin",
    "com.unity3d.ads",
    "com.facebook.ads",
    "com.facebook.appevents",
    "com.crashlytics",
    "com.crashlytics.sdk.android",
    "io.sentry",
    "com.bugsnag",
    "com.microsoft.appcenter",
    "com.tencent.bugly",
    "com.umeng",
    "com.bytedance.applog",
    "com.ca.android",
    "com.adjust.sdk",
    "com.appsflyer",
    "com.mopub",
    "com.vungle",
    "com.ironsource",
    "com.inmobi",
    "com.startapp.sdk",
    "com.chartboost",
)

val auditedConfigurations = listOf(
    "debugCompileClasspath", "debugRuntimeClasspath",
    "releaseCompileClasspath", "releaseRuntimeClasspath",
    "debugUnitTestCompileClasspath", "debugUnitTestRuntimeClasspath",
    "debugAndroidTestCompileClasspath", "debugAndroidTestRuntimeClasspath",
)

val verifyBannedDependencies = tasks.register("verifyBannedDependencies") {
    group = "verification"
    description = "校验已解析依赖不含 Google Play 服务 / Firebase / 广告 / 埋点 / 崩溃上报 SDK"
    doLast {
        val violations = sortedSetOf<String>()
        auditedConfigurations.forEach { name ->
            val configuration = configurations.findByName(name) ?: return@forEach
            configuration.incoming.resolutionResult.allComponents.forEach { component ->
                val id = component.id
                if (id is ModuleComponentIdentifier) {
                    val coordinate = "${id.group}:${id.module}"
                    if (bannedDependencyPrefixes.any { coordinate == it || coordinate.startsWith("$it.") }) {
                        violations += "$name -> $coordinate:${id.version}"
                    }
                }
            }
        }
        if (violations.isNotEmpty()) {
            throw GradleException(
                "发现禁止的依赖（无服务端 / 无 GMS / 无广告埋点要求，见 tasks 1.6）：\n" + violations.joinToString("\n")
            )
        }
        logger.lifecycle("verifyBannedDependencies OK: ${auditedConfigurations.size} 个 classpath 均无禁止依赖")
    }
}

tasks.named("check") {
    dependsOn(verifyBannedDependencies)
}
