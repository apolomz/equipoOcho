package cl.tuapp.dogapp.model

/**
 * Modelo de datos para cada cita médica almacenada en Cloud Firestore (colección "citas").
 * Incluye valores por defecto para que Firestore genere el constructor vacío al deserializar.
 */
data class Cita(
    var idDocumento: String = "",
    val userId: String = "",
    val nombreMascota: String = "",
    val raza: String = "",
    val nombrePropietario: String = "",
    val telefono: String = "",
    val sintoma: String = "",
    val urlImagen: String = ""
)
