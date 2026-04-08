package com.namnyam.routes

import com.namnyam.domain.dto.AddressResponse
import com.namnyam.domain.dto.CreateAddressRequest
import com.namnyam.domain.dto.UpdateAddressRequest
import com.namnyam.domain.model.DeliveryAddress
import com.namnyam.service.AddressService
import com.namnyam.utils.requireUserId
import io.ktor.http.HttpStatusCode
import io.ktor.server.auth.authenticate
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.delete
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.put
import io.ktor.server.routing.route

fun Route.addressRoutes(
    addressService: AddressService = AddressService()
) {
    authenticate("auth-jwt") {
        route("/addresses") {

            get {
                val userId = call.requireUserId()
                val addresses = addressService.getMyAddresses(userId).map { it.toResponse() }
                call.respond(HttpStatusCode.OK, addresses)
            }

            get("/my") {
                val userId = call.requireUserId()
                val addresses = addressService.getMyAddresses(userId).map { it.toResponse() }
                call.respond(HttpStatusCode.OK, addresses)
            }

            post {
                val userId = call.requireUserId()
                val request = call.receive<CreateAddressRequest>()
                val address = addressService.create(userId, request)
                call.respond(HttpStatusCode.Created, address.toResponse())
            }

            put("/{id}") {
                val userId = call.requireUserId()
                val addressId = call.parameters["id"]?.toLongOrNull()
                    ?: throw IllegalArgumentException("Некорректный id адреса")

                val request = call.receive<UpdateAddressRequest>()
                val address = addressService.update(userId, addressId, request)
                call.respond(HttpStatusCode.OK, address.toResponse())
            }

            delete("/{id}") {
                val userId = call.requireUserId()
                val addressId = call.parameters["id"]?.toLongOrNull()
                    ?: throw IllegalArgumentException("Некорректный id адреса")

                addressService.delete(userId, addressId)
                call.respond(HttpStatusCode.OK, mapOf("message" to "Адрес успешно удалён"))
            }
        }
    }
}

private fun DeliveryAddress.toResponse(): AddressResponse {
    return AddressResponse(
        id = id,
        userId = userId,
        title = title,
        addressLine = addressLine,
        entrance = entrance,
        floor = floor,
        apartment = apartment,
        comment = comment,
        isDefault = isDefault
    )
}