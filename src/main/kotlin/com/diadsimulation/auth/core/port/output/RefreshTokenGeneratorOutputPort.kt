package com.diadsimulation.auth.core.port.output

interface RefreshTokenGeneratorOutputPort {
    fun generate(): String

    fun hash(token: String): String
}
