plugins {
    id("java")
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

group = "ru.voit"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    testImplementation(platform("org.junit:junit-bom:5.9.1"))
    testImplementation("org.junit.jupiter:junit-jupiter")

    // Selenium WebDriver
    testImplementation("org.seleniumhq.selenium:selenium-java:4.20.0")

    // WebDriverManager — автоматически скачивает chromedriver
    testImplementation("io.github.bonigarcia:webdrivermanager:5.8.0")
}

tasks.test {
    useJUnitPlatform()
}