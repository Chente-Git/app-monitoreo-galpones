plugins {
    java
    id("org.springframework.boot") version "4.1.1"
    id("io.spring.dependency-management") version "1.1.7"
}

// Compila para Java 17 (sirve cualquier JDK 17 o superior).
tasks.withType<JavaCompile> {
    options.release.set(17)
    options.encoding = "UTF-8"
}

dependencies {
    implementation("org.springframework.boot:spring-boot-starter-webmvc")    // endpoints REST
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")  // base de datos
    implementation("org.springframework.boot:spring-boot-starter-validation") // validaciones
    implementation("org.springframework.boot:spring-boot-h2console")         // consola web de H2
    runtimeOnly("com.h2database:h2")                                         // base de datos H2
}
