plugins {
    id("java")
    id("application")
    id("org.openjfx.javafxplugin") version "0.1.0"
}

group = "org.example"
version = "1.0"

repositories {
    mavenCentral()
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

val javafxVersion = "25.0.5"

javafx {
    version = javafxVersion
    modules = listOf("javafx.controls")
}

val jarPlatforms = listOf("win", "linux", "mac-aarch64")
val javafxForJar = ArrayList<Configuration>()

for (platform in jarPlatforms) {
    val config = configurations.create("javafxJar-$platform")
    config.isTransitive = false
    dependencies.add(config.name, "org.openjfx:javafx-base:$javafxVersion:$platform")
    dependencies.add(config.name, "org.openjfx:javafx-graphics:$javafxVersion:$platform")
    dependencies.add(config.name, "org.openjfx:javafx-controls:$javafxVersion:$platform")
    javafxForJar.add(config)
}

dependencies {
    testImplementation(platform("org.junit:junit-bom:5.11.3"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

application {
    mainClass = "fishing.ui.Main"
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
}

tasks.withType<Javadoc>().configureEach {
    options.encoding = "UTF-8"
}

tasks.test {
    useJUnitPlatform()
}

tasks.jar {
    manifest {
        attributes["Main-Class"] = application.mainClass
        attributes["Enable-Native-Access"] = "ALL-UNNAMED"
    }
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
    from({ javafxForJar.flatMap { config -> config.files.map { zipTree(it) } } }) {
        exclude("module-info.class", "META-INF/versions/**", "META-INF/*.SF", "META-INF/*.RSA", "META-INF/*.DSA", "META-INF/MANIFEST.MF")
    }
}

tasks.named<JavaExec>("run") {
    jvmArgs("--enable-native-access=javafx.graphics")
}
