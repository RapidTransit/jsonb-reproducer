plugins {
    application
}

// -Pjsonb=3.16 or -Pjsonb=3.17
val jsonb = providers.gradleProperty("jsonb").getOrElse("3.17")

repositories {
    mavenCentral()
}

dependencies {
    implementation("io.avaje:avaje-jsonb:$jsonb")
    annotationProcessor("io.avaje:avaje-jsonb-generator:$jsonb")
}

application {
    mainClass = "repro.Main"
}

// Prints the lines of the generated adapter that read the three properties.
tasks.register("showGenerated") {
    dependsOn("compileJava")
    val generated = layout.buildDirectory.file("generated/sources/annotationProcessor/java/main/repro/OrderJsonAdapter.java")
    doLast {
        generated.get().asFile.readLines()
            .filter { it.contains("_val\$") && it.contains("=") && it.contains("eader") }
            .forEach { println(it.trim()) }
    }
}
