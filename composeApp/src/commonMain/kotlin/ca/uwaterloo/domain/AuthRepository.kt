package ca.uwaterloo.domain


interface AuthRepository {
    suspend fun login(email: String, password: String): Boolean
    suspend fun signUp(email: String, password: String): Boolean
    suspend fun resetPassword(email: String): Boolean
    fun isLoggedIn(): Boolean
    fun getCurrentUserId(): String?
}