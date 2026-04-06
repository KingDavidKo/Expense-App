package ca.uwaterloo.data

import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class MockAuthRepositoryTest { // test aggregation for mock repos

    @Test
    fun loginWithValidCredentialsReturnsTrue() = runBlocking {
        val repo = MockAuthRepository()
        assertTrue(repo.login("test@test.com", "password123"))
    }

    @Test
    fun loginWithWrongPasswordReturnsFalse() = runBlocking {
        val repo = MockAuthRepository()
        assertFalse(repo.login("test@test.com", "wrong"))
    }

    @Test
    fun loginWithUnknownEmailReturnsFalse() = runBlocking {
        val repo = MockAuthRepository()
        assertFalse(repo.login("nobody@test.com", "password123"))
    }

    @Test
    fun isLoggedInReturnsTrueWhenInitiallyLoggedIn() {
        val repo = MockAuthRepository(initiallyLoggedIn = true)
        assertTrue(repo.isLoggedIn())
    }

    @Test
    fun isLoggedInReturnsFalseWhenNotInitiallyLoggedIn() {
        val repo = MockAuthRepository(initiallyLoggedIn = false)
        assertFalse(repo.isLoggedIn())
    }

    @Test
    fun loginSetsLoggedInState() = runBlocking {
        val repo = MockAuthRepository(initiallyLoggedIn = false)
        assertFalse(repo.isLoggedIn())

        repo.login("test@test.com", "password123")
        assertTrue(repo.isLoggedIn())
    }

    @Test
    fun failedLoginDoesNotSetLoggedInState() = runBlocking {
        val repo = MockAuthRepository(initiallyLoggedIn = false)
        repo.login("test@test.com", "wrong")
        assertFalse(repo.isLoggedIn())
    }

    @Test
    fun signUpWithNewEmailReturnsTrue() = runBlocking {
        val repo = MockAuthRepository()
        assertTrue(repo.signUp("new@example.com", "password"))
    }

    @Test
    fun signUpWithExistingEmailReturnsFalse() = runBlocking {
        val repo = MockAuthRepository()
        assertFalse(repo.signUp("test@test.com", "password"))
    }

    @Test
    fun signUpThenLoginWithNewCredentialsSucceeds() = runBlocking {
        val repo = MockAuthRepository(initiallyLoggedIn = false)
        repo.signUp("new@example.com", "newpass")
        val loginResult = repo.login("new@example.com", "newpass")
        assertTrue(loginResult)
    }

    @Test
    fun resetPasswordWithKnownEmailReturnsTrue() = runBlocking {
        val repo = MockAuthRepository()
        assertTrue(repo.resetPassword("test@test.com"))
    }

    @Test
    fun resetPasswordWithUnknownEmailReturnsFalse() = runBlocking {
        val repo = MockAuthRepository()
        assertFalse(repo.resetPassword("unknown@example.com"))
    }

    @Test
    fun getCurrentUserIdReturnsNullWhenNotLoggedIn() {
        val repo = MockAuthRepository(initiallyLoggedIn = false)
        assertNull(repo.getCurrentUserId())
    }

    @Test
    fun getCurrentUserIdReturnsValueWhenLoggedIn() {
        val repo = MockAuthRepository(initiallyLoggedIn = true)
        assertNotNull(repo.getCurrentUserId())
    }
}
