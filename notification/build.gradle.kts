plugins {
    `java-library`
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.kotlin.spring)
}

dependencies {
    implementation(platform(libs.spring.boot.bom))
    implementation("org.springframework.boot:spring-boot-starter")
    implementation("org.jetbrains.kotlin:kotlin-reflect")
    implementation(libs.ucloud.usms)
    compileOnly(libs.wx.java.mp.starter)

    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testImplementation(libs.wx.java.mp.starter)
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}
