package com.diadsimulation.auth.core.port.input

interface LogoutInputPort {
    fun execute(refreshToken: String)
}
