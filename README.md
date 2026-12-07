# DogApp - Gestión de Citas Veterinarias

Aplicación móvil Android desarrollada en Kotlin para la administración y registro de pacientes y citas veterinarias. Proyecto desarrollado para el curso de DESARROLLO DE APLICACIONES PARA DISPOSITIVOS MÓVILES (Grupo 8).

**Versión 2.0 (Miniproyecto 2):** la app migra a la nube con **Firebase Authentication** para el login y registro de usuarios, y **Cloud Firestore** como base de datos de las citas. Además incorpora inyección de dependencias con **Dagger Hilt** y pruebas unitarias con **JUnit y Mockito**.

## Integrantes
* Juan Jose Majin Montilla - 2040177
* James Calero Hurtado - 2243461
* Jhoan Sebastian Fernandez Velasquez - 2222772
* Juan Pablo Charry Ramirez - 2040579

---

## Funcionalidades (Historias de Usuario)

* **HU 0.1 - Ventana Splash:** pantalla de bienvenida con fondo azul oscuro, ícono animado (Lottie) y el texto "DogApp". Se muestra 5 segundos y luego abre el login; el botón atrás desde el login sale de la app.
* **HU 1.0 - Ventana Login y Registro:** inicio de sesión y registro con email y contraseña numérica de 6 dígitos mediante Firebase Authentication. Los botones se habilitan solo con los campos completos.
* **HU 2.0 - Home Administrador de Citas:** listado de citas obtenido desde Firestore, con imagen de la mascota según su raza.
* **HU 3.0 - Ventana Nueva Cita:** creación de citas con autocompletado de razas (Dog CEO API) y guardado en Firestore.
* **HU 4.0 - Ventana Detalle de la Cita:** detalle completo de la cita desde Firestore, con opciones para eliminar y editar.
* **HU 5.0 - Ventana Editar Cita:** modificación de los datos de la cita y actualización en Firestore.

---

## Arquitectura y Tecnologías

El proyecto sigue una arquitectura **MVVM (Model - View - ViewModel)** desacoplada con el patrón **Repository** e **inyección de dependencias**:

* **Lenguaje:** Kotlin
* **Inyección de dependencias:** Dagger Hilt (`@HiltAndroidApp`, `@AndroidEntryPoint`, `@HiltViewModel`, módulos con `@Provides`)
* **Autenticación:** Firebase Authentication (email y contraseña)
* **Base de datos:** Cloud Firestore
* **Consumo de servicios web:** Retrofit 2 + Gson Converter (Dog CEO REST API)
* **Concurrencia:** Kotlin Coroutines (`viewModelScope`) y `kotlinx-coroutines-play-services` para las tareas de Firebase
* **Navegación:** Jetpack Navigation Component (Single Activity Architecture)
* **Carga de imágenes:** Glide
* **Animaciones:** Lottie
* **Interfaz de usuario:** Material Design Components y DataBinding
* **Procesamiento de anotaciones:** KSP
* **Pruebas unitarias:** JUnit 4, Mockito (mockito-kotlin), `kotlinx-coroutines-test` y `core-testing` (LiveData)



## Requisitos de Ejecución

* **Android Studio:** versión con Android Gradle Plugin 9 o superior (Kotlin integrado)
* **Gradle:** 9.1 o superior
* **JDK:** 17 o 21
* **Min SDK:** 24 (Android 7.0)
* **Target SDK:** 36
* **Firebase:** BoM 34.14.1 (compatible con la versión de Kotlin del proyecto)

---


* **Jira:** [https://correounivalle-team-um21wdjn.atlassian.net/jira/software/projects/SCRUM/boards/1?filter=&groupBy=none&atlOrigin=eyJpIjoiNzZjOWMyOGZjMWY0NGI1YjllMDMxZTczNTExMzE3MmMiLCJwIjoiaiJ9]

