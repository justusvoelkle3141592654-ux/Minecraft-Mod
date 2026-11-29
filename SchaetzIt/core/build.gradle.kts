plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.kotlin.serialization)
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}
kotlin { compilerOptions { jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17) } }

// The question database lives in /questions at the project root. Every *.json file there is
// packaged automatically under /questions/ together with a generated index.txt
// (no code change needed to add questions).
val questionsDir = rootProject.file("questions")
val questionIndex = tasks.register("questionIndex") {
    val out = layout.buildDirectory.dir("generated/questionIndex")
    inputs.dir(questionsDir)
    outputs.dir(out)
    doLast {
        val names = questionsDir.listFiles { f -> f.extension == "json" }!!.map { it.name }.sorted()
        val dir = out.get().asFile.resolve("questions").apply { mkdirs() }
        dir.resolve("index.txt").writeText(names.joinToString("\n"))
    }
}
sourceSets { main { resources.srcDir(questionIndex) } }
tasks.processResources { from(questionsDir) { into("questions"); include("*.json") } }

dependencies {
    api(libs.kotlinx.serialization.json)
    testImplementation(kotlin("test"))
    testImplementation(libs.junit)
}

tasks.test {
    useJUnit()
    maxHeapSize = "2g"
    // The 10,000-game simulation is long; run it with -PwithSimulation or the "simulate" task.
    if (!project.hasProperty("withSimulation")) exclude("**/SimulationTest*")
    testLogging { events("failed") }
}

tasks.register<Test>("simulate") {
    description = "Runs the 10,000-game AI simulation and writes docs/SIMULATION.md"
    testClassesDirs = sourceSets.test.get().output.classesDirs
    classpath = sourceSets.test.get().runtimeClasspath
    useJUnit()
    maxHeapSize = "2g"
    include("**/SimulationTest*")
    systemProperty("simulation.report", rootProject.file("docs/SIMULATION.md").absolutePath)
}
