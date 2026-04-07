package com.namnyam

import com.namnyam.plugins.configureDatabases
import com.namnyam.plugins.configureRouting
import com.namnyam.plugins.configureSecurity
import com.namnyam.plugins.configureSerialization
import com.namnyam.plugins.configureStatusPages
import io.ktor.server.application.*

fun main(args: Array<String>) {
    io.ktor.server.netty.EngineMain.main(args)
}

fun Application.module() {
    configureSerialization()
    configureStatusPages()
    configureDatabases()
    configureSecurity()
    configureRouting()
}