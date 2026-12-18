package com.sergeyholopov.bugborder.support

import org.springframework.security.crypto.password.PasswordEncoder

class TestPasswordEncoder : PasswordEncoder {
    override fun encode(rawPassword: CharSequence?): String? = rawPassword?.let { "encoded:$it" }

    override fun matches(rawPassword: CharSequence?, encodedPassword: String?): Boolean =
        rawPassword != null && encodedPassword == "encoded:$rawPassword"
}
