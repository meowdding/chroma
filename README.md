<h1 align="center">Minecraft Chroma</h1>

<div align="center">

![Version](https://img.shields.io/maven-metadata/v?metadataUrl=https%3A%2F%2Fmaven.teamresourceful.com%2Frepository%2Fmaven-public%2Fme%2Fowdding%2Fchroma%2Fmaven-metadata.xml&strategy=highestVersion&filter=4.*&style=for-the-badge&label=Version)

</div>

Allows you to render Components, `graphics.fill` & textures with each having their own colors, directions, speed, and Chroma width.

### Using the Library

```kotlin
repositories {
    maven("https://maven.teamresourceful.com/repository/maven-public/")
}

dependencies {
    // You can find the newest version at the top
    implementation("me.owdding:chroma:<chroma-version>") {
        capabilities { requireCapabilities("me.owdding:chroma-<minecraft-version>:<chroma-version>") }
    }
}
```

### Minecraft Versions

Currently, the only supported Minecraft Versions are `26.1 (26.1.x)`, `26.2`, `26.3`, and `26.4 (26.4.x)` with future (back)-ports planned.

### Documentation

TODO: for whenever we decided onto the file structure
