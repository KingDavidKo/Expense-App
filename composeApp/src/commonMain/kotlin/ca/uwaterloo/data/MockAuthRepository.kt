package ca.uwaterloo.data

import ca.uwaterloo.domain.AuthRepository

class MockAuthRepository : AuthRepository {
    private val users = mutableMapOf(
        "test@test.com" to "password123"
    )

    override suspend fun login(email: String, password: String): Boolean {
        return users[email] == password
    }

    override suspend fun signUp(email: String, password: String): Boolean {
        if (users.containsKey(email)) return false
        users[email] = password
        return true
    }

    override suspend fun resetPassword(email: String): Boolean {
        return users.containsKey(email)
    }
}