package ca.uwaterloo.domain

import ca.uwaterloo.createTestModel
import ca.uwaterloo.data.MockAuthRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ModelAuthTest {

    private fun createModel(loggedIn: Boolean = true) = createTestModel(
        authRepository = MockAuthRepository(initiallyLoggedIn = loggedIn),
        scope = CoroutineScope(Dispatchers.Unconfined)
    )

    @Test
    fun loginWithCorrectCredentialsReturnsTrue() = runBlocking {
        val model = createModel(loggedIn = false)
        val result = model.login("test@test.com", "password123")
        assertTrue(result)
    }

    @Test
    fun loginWithWrongPasswordReturnsFalse() = runBlocking {
        val model = createModel(loggedIn = false)
        val result = model.login("test@test.com", "wrongpassword")
        assertFalse(result)
    }

    @Test
    fun loginWithUnknownEmailReturnsFalse() = runBlocking {
        val model = createModel(loggedIn = false)
        val result = model.login("unknown@example.com", "password123")
        assertFalse(result)
    }

    @Test
    fun signUpWithNewEmailReturnsTrue() = runBlocking {
        val model = createModel()
        val result = model.signUp("new@example.com", "password123")
        assertTrue(result)
    }

    @Test
    fun signUpWithExistingEmailReturnsFalse() = runBlocking {
        val model = createModel()
        // test@test.com already exists in MockAuthRepository
        val result = model.signUp("test@test.com", "password123")
        assertFalse(result)
    }

    @Test
    fun resetPasswordWithKnownEmailReturnsTrue() = runBlocking {
        val model = createModel()
        val result = model.resetPassword("test@test.com")
        assertTrue(result)
    }

    @Test
    fun resetPasswordWithUnknownEmailReturnsFalse() = runBlocking {
        val model = createModel()
        val result = model.resetPassword("unknown@example.com")
        assertFalse(result)
    }

    @Test
    fun loginThenSignUpNewUserSucceeds() = runBlocking {
        val model = createModel(loggedIn = false)
        // sign up first
        val signUpResult = model.signUp("brand_new@example.com", "securepass")
        assertTrue(signUpResult)
        // login with new credentials
        val loginResult = model.login("brand_new@example.com", "securepass")
        assertTrue(loginResult)
    }
}
