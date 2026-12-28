plugins {
    id("dev.brahmkshatriya.echo.wasm") version "1.0.0"
}

echoExtensionRepo {
    packageId = "dev.brahmkshatriya.echo.extension.example"
    version = "1.0.0"
    versionCode = 1
    minEchoVersion = "0.1.0"
    author("Your Name", "https://github.com/your-username")
    repoUrl = "https://github.com/your-username/echo-extension-template"
    license = "GPL-3.0"

    // sharedPermissions {
    //     storage()
    //     credentials()
    // }

    extension("example") {
        name = "Example"
        description = "Starter Kotlin/Wasm extension template for Echo."
        // icon = "icon.png" // optional: place in assets/icon.png
        tags("music", "template")
        // adultContent("no") // "no" (default), "maybe", or "yes"

        permissions {
            // Allowlist only the hosts and capabilities your extension needs.
            // http("api.example.com", "*.cdn.example.com")
            // webSocket("realtime.example.com")
            // tcp("192.168.1.50:6600")
            // udp("239.255.255.250:1900")
            // webView("example.com", "*.example.com")
            storage()
            // credentials()
            // extensions()
        }

        // links {
        //     https("example.com", "www.example.com")
        //     custom("example")
        // }
    }
}
