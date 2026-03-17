package ca.uwaterloo

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform
