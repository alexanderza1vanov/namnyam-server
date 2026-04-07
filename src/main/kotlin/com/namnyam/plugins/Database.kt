package com.namnyam.plugins

import com.namnyam.database.DatabaseFactory
import io.ktor.server.application.*

fun Application.configureDatabases() {
    DatabaseFactory.init(environment)
}