package ca.uwaterloo.data

import ca.uwaterloo.domain.AuthRepository

class MockAuthRepository(
    initiallyLoggedIn: Boolean = true
) : AuthRepository {
    private val users = mutableMapOf(
        "test@test.com" to "password123"
    )
    private var loggedInUser: String? = if (initiallyLoggedIn) "mock-user-id" else null

    override suspend fun login(email: String, password: String): Boolean {
        val success = users[email] == password
        if (success) loggedInUser = email
        return success
    }

    override suspend fun signUp(email: String, password: String): Boolean {
        if (users.containsKey(email)) return false
        users[email] = password
        return true
    }

    override suspend fun resetPassword(email: String): Boolean {
        return users.containsKey(email)
    }

    override fun isLoggedIn(): Boolean = loggedInUser != null

    override fun getCurrentUserId(): String? = loggedInUser
}