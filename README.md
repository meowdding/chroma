# Chroma

TODO: write text

### Adding the library to your project

```kotlin
repositories {
    <...>
    maven("https://maven.teamresourceful.com/repository/maven-public/")
}

dependencies {
    implementation("me.owdding:chroma:<chroma-version>") {
        capabilities { requireCapabilities("me.owdding:chroma-<minecraft-version>:<chroma-version>") }
    }
}
```
