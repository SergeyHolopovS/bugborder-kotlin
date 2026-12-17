package com.sergeyholopov.bugborder.user.infrastructure.security

import com.sergeyholopov.bugborder.user.domain.repository.UserRepository
import com.sergeyholopov.bugborder.share.exceptions.UserNotFoundException
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.userdetails.User
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.security.core.userdetails.UserDetailsService
import org.springframework.security.core.userdetails.UsernameNotFoundException
import org.springframework.stereotype.Service

@Service
class DatabaseUserDetailsService(
    private val userRepository: UserRepository,
) : UserDetailsService {

    override fun loadUserByUsername(username: String): UserDetails {
        val user = try {
            userRepository.findByEmail(username)
        } catch (_: UserNotFoundException) {
            throw UsernameNotFoundException("User with email $username was not found")
        }

        return User(
            user.email,
            user.passwordHash,
            listOf(SimpleGrantedAuthority("ROLE_${user.type.name}")),
        )
    }
}
