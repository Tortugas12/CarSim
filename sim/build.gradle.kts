plugins {
    alias(libs.plugins.kotlin.jvm)
    `java-test-fixtures`
}

kotlin { jvmToolchain(21) }

dependencies {
    testFixturesApi(libs.junit)
    testFixturesApi(libs.serialization.json)
}
