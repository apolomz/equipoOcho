package cl.tuapp.dogapp.repository

import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton
/** HU 1.0: única puerta de entrada a Firebase Authentication. */
@Singleton
class AuthRepository @Inject constructor(
    private val firebaseAuth: FirebaseAuth
){
    /** Criterios 10 y 11: true si Firebase encuentra al usuario con ese email y password. */
    suspend fun login(email: String, password: String): Boolean{
        return try {
            firebaseAuth.signInWithEmailAndPassword(email,password).await()
            true
        } catch (e: Exception){
            false
        }
    }
    /** Criterios 14 y 15: true si el registro fue exitoso; false si el email ya existe u otro error. */
    suspend fun registrar(email: String, password: String): Boolean{
        return try {
            firebaseAuth.createUserWithEmailAndPassword(email,password).await()
            true
        }catch (e: Exception){
            false
        }
    }
}