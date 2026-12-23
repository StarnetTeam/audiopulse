plugins { id("com.android.application"); id("org.jetbrains.kotlin.android") }

val unpackAudioPulseAssets by tasks.registering(Sync::class) {
    from(zipTree(layout.projectDirectory.file("src/main/assets/audiopulse_assets.zip")))
    into(layout.buildDirectory.dir("generated/res/audiopulse"))
}

android { namespace = "com.audiopulse.play"; compileSdk = 35
    defaultConfig { applicationId = "com.audiopulse.play"; minSdk = 28; targetSdk = 35; versionCode = 2; versionName = "0.2.0-overlay" }
    buildTypes { release { isMinifyEnabled = false; proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro") } }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
    kotlinOptions { jvmTarget = "17" }
    sourceSets["main"].res.srcDir(layout.buildDirectory.dir("generated/res/audiopulse"))
}

tasks.named("preBuild").configure { dependsOn(unpackAudioPulseAssets) }

dependencies {
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("androidx.recyclerview:recyclerview:1.3.2")
    implementation("org.jsoup:jsoup:1.18.3")
}
