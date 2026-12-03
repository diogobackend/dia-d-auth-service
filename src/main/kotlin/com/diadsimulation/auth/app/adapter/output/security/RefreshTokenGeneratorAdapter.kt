package com.diadsimulation.auth.app.adapter.output.security

import com.diadsimulation.auth.core.port.output.RefreshTokenGeneratorOutputPort
import org.springframework.stereotype.Component
import java.nio.charset.StandardCharsets.UTF_8
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64

@Component
class RefreshTokenGeneratorAdapter : RefreshTokenGeneratorOutputPort {
    private val secureRandom = SecureRandom()

    override fun generate(): String {
        val bytes = ByteArray(TOKEN_SIZE)
        secureRandom.nextBytes(bytes)

        return Base64
            .getUrlEncoder()
            .withoutPadding()
            .encodeToString(bytes)
    }

    override fun hash(token: String): String {
        val bytes =
            MessageDigest
                .getInstance(HASH_ALGORITHM)
                .digest(token.toByteArray(UTF_8))

        return Base64
            .getUrlEncoder()
            .withoutPadding()
            .encodeToString(bytes)
    }

    private companion object {
        const val TOKEN_SIZE = 32
        const val HASH_ALGORITHM = "SHA-256"
    }
}
