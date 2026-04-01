package ca.uwaterloo.data


import ca.uwaterloo.domain.AuthRepository
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email

class SupabaseAuthRepository : AuthRepository {

    override suspend fun login(email: String, password: String): Boolean {
        return try {
            SupabaseClient.client.auth.signInWith(Email) {
                this.email = email
                this.password = password
            }
            true
        } catch (e: Exception) {
            println("SUPABASE LOGIN ERROR: ${e.message}")
            false
        }
    }

    override suspend fun signUp(email: String, password: String): Boolean {
        return try {
            SupabaseClient.client.auth.signUpWith(Email) {
                this.email = email
                this.password = password
            }
            true
        } catch (e: Exception) {
            println("SUPABASE SIGNUP ERROR: ${e.message}")
            false
        }
    }

    override suspend fun resetPassword(email: String): Boolean {
        return try {
            SupabaseClient.client.auth.resetPasswordForEmail(email)
            true
        } catch (e: Exception) {
            println("SUPABASE RESET PASSWORD ERROR: ${e.message}")
            false
        }
    }

    override fun isLoggedIn(): Boolean {
        return SupabaseClient.client.auth.currentSessionOrNull() != null
    }

    override fun getCurrentUserId(): String? {
        return SupabaseClient.client.auth.currentUserOrNull()?.id
    }
}