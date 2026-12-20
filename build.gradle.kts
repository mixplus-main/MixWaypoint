allprojects {
    group = rootProject.property("maven_group")!!

}

subprojects {
    version = "${rootProject.findProperty("mod_version")}-${findProperty("yarn_mappings")}"

    repositories {
        maven {
            url = uri("https://maven.wispforest.io/releases/")
        }

        maven {
            url = uri("https://jitpack.io")
        }
    }

    tasks.withType<JavaCompile>().configureEach {
        options.encoding = "UTF-8"
        options.release.set(21)
    }
}