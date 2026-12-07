package cl.tuapp.dogapp.repository

import androidx.lifecycle.LiveData
import cl.tuapp.dogapp.data.DogApiService
import cl.tuapp.dogapp.model.Cita
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/** Punto único de acceso a los datos (Cloud Firestore y Dog CEO API). */
@Singleton
class CitaRepository @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val firebaseAuth: FirebaseAuth,
    private val apiService: DogApiService
) {

    private val citasCollection = firestore.collection("citas")

    fun obtenerCitas(): LiveData<List<Cita>> = object : LiveData<List<Cita>>() {
        private var listenerRegistration: ListenerRegistration? = null

        override fun onActive() {
            val uid = firebaseAuth.currentUser?.uid.orEmpty()
            if (uid.isBlank()) {
                value = emptyList()
                return
            }

            listenerRegistration = citasCollection
                .whereEqualTo("userId", uid)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) return@addSnapshotListener
                    val citas = snapshot?.documents?.mapNotNull { doc ->
                        doc.toObject(Cita::class.java)?.apply { idDocumento = doc.id }
                    } ?: emptyList()
                    value = citas
                }
        }

        override fun onInactive() {
            listenerRegistration?.remove()
            listenerRegistration = null
        }
    }

    fun obtenerCita(idDocumento: String): LiveData<Cita?> = object : LiveData<Cita?>() {
        private var listenerRegistration: ListenerRegistration? = null

        override fun onActive() {
            if (idDocumento.isBlank()) {
                value = null
                return
            }

            listenerRegistration = citasCollection
                .document(idDocumento)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) return@addSnapshotListener
                    val cita = snapshot?.toObject(Cita::class.java)?.apply {
                        this.idDocumento = snapshot.id
                    }
                    value = cita
                }
        }

        override fun onInactive() {
            listenerRegistration?.remove()
            listenerRegistration = null
        }
    }

    suspend fun insertar(cita: Cita) {
        val docRef = citasCollection.document()
        val citaConDatos = cita.copy(
            idDocumento = docRef.id,
            userId = firebaseAuth.currentUser?.uid.orEmpty()
        )
        docRef.set(citaConDatos).await()
    }

    suspend fun actualizar(cita: Cita) {
        if (cita.idDocumento.isBlank()) return
        citasCollection.document(cita.idDocumento).set(cita).await()
    }

    suspend fun eliminar(cita: Cita) {
        if (cita.idDocumento.isBlank()) return
        citasCollection.document(cita.idDocumento).delete().await()
    }

    // Métodos de ApiRest

    suspend fun obtenerRazas(): List<String> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getAllBreeds()
            if (response.isSuccessful) {
                val breedsMap = response.body()?.message ?: emptyMap()
                val listaRazas = mutableListOf<String>()
                for ((raza, subRazas) in breedsMap) {
                    if (subRazas.isEmpty()) {
                        listaRazas.add(raza)
                    } else {
                        listaRazas.add(raza)
                        subRazas.forEach { sub -> listaRazas.add("$sub $raza") }
                    }
                }
                listaRazas.sorted()
            } else {
                emptyList()
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun obtenerImagenPorRaza(razaSeleccionada: String): String = withContext(Dispatchers.IO) {
        try {
            val partes = razaSeleccionada.trim().lowercase().split(" ")
            val endpointRaza = if (partes.size > 1) "${partes[1]}/${partes[0]}" else partes[0]

            val response = apiService.getRandomImageByBreed(endpointRaza)
            if (response.isSuccessful && !response.body()?.imageUrl.isNullOrEmpty()) {
                response.body()!!.imageUrl
            } else {
                apiService.getRandomDogImage().body()?.imageUrl.orEmpty()
            }
        } catch (e: Exception) {
            ""
        }
    }
}
