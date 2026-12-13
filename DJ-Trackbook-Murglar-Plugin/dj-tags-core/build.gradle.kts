plugins {
    id("murglar-gradle-plugin-core") version "7.1"
}

murglarPlugin {
    id = "dj-trackbook"
    name = "DJ Trackbook"
    version = 1
    type = PluginType.TAGS_PROVIDER
    entryPointClass = "com.openai.djtrackbook.DjTagsProvider"
}
