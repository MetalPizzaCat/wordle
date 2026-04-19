package com.metalpizzacat.wordle

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform