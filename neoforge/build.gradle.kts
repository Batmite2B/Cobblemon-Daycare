plugins {
    java
    id("net.neoforged.moddev") version "2.0.149"
}
base { archivesName.set("Cobblemon-Daycare-neoforge") }
java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(21))
    withSourcesJar()
}
sourceSets {
    main {
        java.srcDir(rootProject.file("common/src/main/java"))
        resources.srcDir(rootProject.file("common/src/main/resources"))
    }
    test {
        java.srcDir(rootProject.file("src/test/java"))
        compileClasspath += sourceSets.main.get().compileClasspath
        runtimeClasspath += sourceSets.main.get().runtimeClasspath
    }
}
neoForge {
    enable {
        version = "21.1.268"
        isDisableRecompilation = providers.gradleProperty("neoBinaryArtifacts").map(String::toBoolean).getOrElse(true)
    }
    runs {
        create("client") { client() }
        create("server") { server(); programArgument("--nogui") }
    }
    val daycare = mods.create("cobblemondaycare") { sourceSet(sourceSets.main.get()) }
    unitTest {
        enable()
        testedMod.set(daycare)
    }
}
repositories {
    mavenCentral()
    maven("https://cursemaven.com") { content { includeGroup("curse.maven") } }
    maven("https://thedarkcolour.github.io/KotlinForForge/")
}
dependencies {
    val localJar = providers.gradleProperty("cobblemonNeoForgeJar").orNull
    implementation(if (localJar == null) "curse.maven:cobblemon-687131:9341850" else files(rootProject.file(localJar)))
    implementation("thedarkcolour:kotlinforforge-neoforge:5.10.0")
    testImplementation("org.junit.jupiter:junit-jupiter-api:5.10.0")
    testRuntimeOnly("org.junit.jupiter:junit-jupiter-engine:5.10.0")
}
tasks.processResources {
    inputs.property("version", project.version)
    filesMatching("META-INF/neoforge.mods.toml") { expand("version" to project.version) }
}
tasks.test {
    useJUnitPlatform()
    systemProperty("daycare.test.root", rootProject.projectDir.absolutePath)
}
