// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    alias(libs.plugins.android.application) apply false
    id("com.google.gms.google-services") version "4.4.0" apply false
}

tasks.register("javadoc") {
    group = "documentation"
    description = "Generates Javadoc for the app module."
    dependsOn(":app:javadoc")
}
