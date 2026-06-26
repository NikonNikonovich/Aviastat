plugins {
    java
    application
}

group = "com.example"
version = "0.1.0"

application {
    mainClass.set("com.example.aviastat.AviaStatApp")
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

tasks.jar {
    archiveBaseName.set("aviastat")
    archiveVersion.set("")
    manifest {
        attributes["Main-Class"] = "com.example.aviastat.AviaStatApp"
    }
}

tasks.withType<JavaCompile> {
    options.encoding = "UTF-8"
}
