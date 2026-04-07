package com.namnyam.database

import com.namnyam.database.tables.DeliveryAddressesTable
import com.namnyam.database.tables.MenuCategoriesTable
import com.namnyam.database.tables.OrderItemsTable
import com.namnyam.database.tables.OrdersTable
import com.namnyam.database.tables.ProductsTable
import com.namnyam.database.tables.RestaurantsTable
import com.namnyam.database.tables.UsersTable
import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import io.ktor.server.application.ApplicationEnvironment
import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.SchemaUtils
import org.jetbrains.exposed.v1.jdbc.transactions.transaction

object DatabaseFactory {

    fun init(environment: ApplicationEnvironment) {
        val config = environment.config.config("database")

        val hikariConfig = HikariConfig().apply {
            driverClassName = config.property("driver").getString()
            jdbcUrl = config.property("url").getString()
            username = config.property("user").getString()
            password = config.property("password").getString()
            maximumPoolSize = config.property("maxPoolSize").getString().toInt()
            isAutoCommit = false
            transactionIsolation = "TRANSACTION_REPEATABLE_READ"
            validate()
        }

        val dataSource = HikariDataSource(hikariConfig)
        val database = Database.connect(dataSource)

        transaction(database) {
            SchemaUtils.create(
                UsersTable,
                RestaurantsTable,
                MenuCategoriesTable,
                ProductsTable,
                DeliveryAddressesTable,
                OrdersTable,
                OrderItemsTable
            )

            exec(
                """
                ALTER TABLE orders
                ADD COLUMN IF NOT EXISTS courier_id BIGINT NULL REFERENCES users(id)
                """.trimIndent()
            )
        }
    }
}