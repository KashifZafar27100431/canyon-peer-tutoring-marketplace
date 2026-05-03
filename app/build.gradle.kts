plugins {
    alias(libs.plugins.android.application)
    id("com.google.gms.google-services")
}

import org.gradle.api.tasks.javadoc.Javadoc
import org.gradle.external.javadoc.StandardJavadocDocletOptions
import java.util.Properties

android {
    namespace = "com.canyon.tutoring"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.canyon.tutoring"
        minSdk = 26
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        viewBinding = true
    }
}

configurations.all {
    resolutionStrategy {
        force("com.google.protobuf:protobuf-javalite:3.25.3")
    }
}

dependencies {
    // Firebase
    implementation(platform("com.google.firebase:firebase-bom:32.7.4"))
    implementation("com.google.firebase:firebase-auth")
    implementation("com.google.firebase:firebase-firestore")
    implementation("com.google.firebase:firebase-storage")
    implementation("com.google.firebase:firebase-messaging")
    implementation("com.google.protobuf:protobuf-javalite:3.25.3")

    // Android / Material
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("com.google.android.material:material:1.12.0")
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")
    implementation("androidx.core:core:1.13.1")
    implementation("androidx.core:core-splashscreen:1.0.1")

    // Lifecycle / Navigation
    implementation("androidx.lifecycle:lifecycle-viewmodel:2.8.0")
    implementation("androidx.lifecycle:lifecycle-livedata:2.8.0")
    implementation("androidx.navigation:navigation-fragment:2.7.7")
    implementation("androidx.navigation:navigation-ui:2.7.7")
    implementation("androidx.work:work-runtime:2.9.1")

    // UI Extras
    implementation("androidx.recyclerview:recyclerview:1.3.2")
    implementation("androidx.gridlayout:gridlayout:1.0.0")
    implementation("androidx.viewpager2:viewpager2:1.1.0")
    implementation("androidx.swiperefreshlayout:swiperefreshlayout:1.1.0")
    implementation("com.facebook.shimmer:shimmer:0.5.0")
    implementation("de.hdodenhof:circleimageview:3.1.0")
    implementation("com.github.bumptech.glide:glide:4.16.0")
    annotationProcessor("com.github.bumptech.glide:compiler:4.16.0")

    // Test
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.mockito:mockito-core:5.11.0")
    testImplementation("androidx.arch.core:core-testing:2.2.0")
    testImplementation("com.google.truth:truth:1.1.5")
    testImplementation("org.robolectric:robolectric:4.10.3")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.7.0")
    androidTestImplementation("androidx.test.espresso:espresso-intents:3.7.0")
    androidTestImplementation("androidx.test.espresso:espresso-contrib:3.7.0") {
        exclude(group = "com.google.protobuf", module = "protobuf-lite")
    }
    androidTestImplementation("androidx.test:rules:1.7.0")
    androidTestImplementation("androidx.test:runner:1.7.0")
    androidTestImplementation("androidx.test.ext:junit:1.3.0")
    androidTestImplementation("androidx.fragment:fragment-testing:1.6.1")
    debugImplementation("androidx.fragment:fragment-testing-manifest:1.6.1")
    androidTestImplementation("com.google.truth:truth:1.1.5")
    androidTestImplementation(platform("com.google.firebase:firebase-bom:32.7.4"))
    androidTestImplementation("com.google.firebase:firebase-auth")
    androidTestImplementation("com.google.firebase:firebase-firestore")
    androidTestImplementation("com.google.android.gms:play-services-tasks:18.1.0")
    androidTestImplementation("com.google.protobuf:protobuf-javalite:3.25.3")
}

tasks.register<Javadoc>("javadoc") {
    group = "documentation"
    description = "Generates Javadoc for app main Java sources."

    dependsOn("assembleDebug")

    source = fileTree("src/main/java") {
        include("**/*.java")
    }

    source += fileTree(layout.buildDirectory.dir("generated/not_namespaced_r_class_sources/debug/r")) {
        include("**/*.java")
    }
    source += fileTree(layout.buildDirectory.dir("generated/source/buildConfig/debug")) {
        include("**/*.java")
    }
    source += fileTree(layout.buildDirectory.dir("generated/data_binding_base_class_source_out/debug/out")) {
        include("**/*.java")
    }

    val localProperties = Properties().apply {
        rootProject.file("local.properties").inputStream().use { load(it) }
    }
    val sdkDir = localProperties.getProperty("sdk.dir")
    val androidJar = file("$sdkDir/platforms/android-36/android.jar")

    doFirst {
        val dependencyEntries = configurations.getByName("debugCompileClasspath").files.map { artifact ->
            if (artifact.extension == "aar") {
                zipTree(artifact).matching {
                    include("classes.jar")
                    include("libs/*.jar")
                }
            } else {
                files(artifact)
            }
        }

        classpath = files(androidJar) + files(dependencyEntries) +
                files(layout.buildDirectory.dir("intermediates/javac/debug/compileDebugJavaWithJavac/classes")) +
                files(layout.buildDirectory.file("intermediates/compile_and_runtime_r_class_jar/debug/processDebugResources/R.jar")) +
                files(layout.buildDirectory.file("intermediates/compile_r_class_jar/debug/generateDebugRFile/R.jar")) +
                files(layout.buildDirectory.file("intermediates/compile_app_classes_jar/debug/bundleDebugClassesToCompileJar/classes.jar"))
    }
    destinationDir = layout.buildDirectory.dir("docs/javadoc").get().asFile
    isFailOnError = true

    (options as StandardJavadocDocletOptions).apply {
        addStringOption("Xdoclint:none", "-quiet")
        encoding = "UTF-8"
        charSet = "UTF-8"
    }
}
android {
    compileSdk {
        version = release(36)
    }
}
