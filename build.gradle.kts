allprojects {
    version = rootProject.property("mod_version")!!
    group = rootProject.property("maven_group")!!

}

subprojects {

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