plugins {
    id("murglar-gradle-plugin-android") version "7.1"
}

murglarAndroidPlugin {
    id = "dj-trackbook"
    name = "DJ Trackbook"
    version = 1
    type = PluginType.TAGS_PROVIDER
    entryPointClass = "com.openai.djtrackbook.DjTagsProvider"
}

dependencies {
    implementation(project(":dj-tags-core"))
}
