package com.example.chumbil_exam5.viewmodel

import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import com.example.chumbil_exam5.model.Event

class EventViewModel : ViewModel() {

    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()
    private val _events = MutableStateFlow<List<Event>>(emptyList())
    val events: StateFlow<List<Event>> = _events

    private val _currentEvent = MutableStateFlow<Event?>(null)
    val currentEvent: StateFlow<Event?> = _currentEvent

    private val _message = MutableStateFlow("")
    val message: StateFlow<String> = _message

    private val _currentUserId = MutableStateFlow("")
    val currentUserId: StateFlow<String> = _currentUserId

    private val _isLoggedIn = MutableStateFlow(false)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn

    private val _currentUserEmail = MutableStateFlow("")
    val currentUserEmail: StateFlow<String> = _currentUserEmail


    private var eventsListener: ListenerRegistration? = null

    init {
        checkCurrentUser()
    }

    private fun checkCurrentUser() {
        val currentUser = auth.currentUser
        if (currentUser != null) {
            _currentUserId.value = currentUser.uid
            _currentUserEmail.value = currentUser.email ?: ""
            _isLoggedIn.value = true
            listenToUserEvents()
        } else {
            _isLoggedIn.value = false
        }
    }


    private fun listenToUserEvents() {
        val userId = _currentUserId.value
        if (userId.isEmpty()) return

        // Remover listener anterior si existe
        eventsListener?.remove()

        // Crear nuevo listener
        eventsListener = firestore.collection("events")
            .whereEqualTo("userId", userId)
            .addSnapshotListener { snapshot, exception ->
                if (exception != null) {
                    _message.value = "Error al cargar eventos: ${exception.message}"
                    return@addSnapshotListener
                }

                if (snapshot != null) {
                    val eventsList = snapshot.documents.mapNotNull { doc ->
                        try {
                            Event(
                                id = doc.id,
                                title = doc.getString("title") ?: "",
                                date = doc.getLong("date") ?: 0L,
                                description = doc.getString("description") ?: "",
                                userId = doc.getString("userId") ?: ""
                            )
                        } catch (e: Exception) {
                            null
                        }
                    }
                    _events.value = eventsList
                }
            }
    }

    fun createEvent(title: String, date: Long, description: String) {
        if (title.isBlank()) {
            _message.value = "El título es obligatorio"
            return
        }

        val userId = _currentUserId.value
        if (userId.isEmpty()) {
            _message.value = "Debes estar logueado"
            return
        }

        val newEvent = mapOf(
            "title" to title,
            "date" to date,
            "description" to description,
            "userId" to userId,
            "createdAt" to System.currentTimeMillis()
        )

        firestore.collection("events")
            .add(newEvent)
            .addOnSuccessListener {
                _message.value = "Evento creado exitosamente"
            }
            .addOnFailureListener { e ->
                _message.value = "Error al crear evento: ${e.message}"
            }
    }

    fun getEventsForCurrentUser(): List<Event> {
        return _events.value.filter { it.userId == _currentUserId.value }
    }

    fun updateEvent(id: String, title: String, date: Long, description: String) {
        if (title.isBlank()) {
            _message.value = "El título es obligatorio"
            return
        }

        val updateData = mapOf(
            "title" to title,
            "date" to date,
            "description" to description,
            "updatedAt" to System.currentTimeMillis()
        )

        firestore.collection("events")
            .document(id)
            .update(updateData)
            .addOnSuccessListener {
                _currentEvent.value = null
                _message.value = "Evento actualizado exitosamente"
            }
            .addOnFailureListener { e ->
                _message.value = "Error al actualizar: ${e.message}"
            }
    }

    fun deleteEvent(id: String) {
        firestore.collection("events")
            .document(id)
            .delete()
            .addOnSuccessListener {
                _message.value = "Evento eliminado exitosamente"
            }
            .addOnFailureListener { e ->
                _message.value = "Error al eliminar: ${e.message}"
            }
    }


    fun setEventForEditing(event: Event) {
        _currentEvent.value = event
    }

    fun clearCurrentEvent() {
        _currentEvent.value = null
    }

    fun clearMessage() {
        _message.value = ""
    }

    fun registerUser(email: String, password: String, confirmPassword: String) {
        _message.value = ""

        if (email.isBlank() || password.isBlank() || confirmPassword.isBlank()) {
            _message.value = "Todos los campos son obligatorios"
            return
        }

        if (!email.contains("@")) {
            _message.value = "Email inválido"
            return
        }

        if (password.length < 6) {
            _message.value = "La contraseña debe tener al menos 6 caracteres"
            return
        }

        if (password != confirmPassword) {
            _message.value = "Las contraseñas no coinciden"
            return
        }


        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val user = task.result?.user
                    if (user != null) {
                        _currentUserId.value = user.uid
                        _currentUserEmail.value = user.email ?: ""
                        _isLoggedIn.value = true
                        _message.value = "Registro exitoso"
                        listenToUserEvents()
                    }
                } else {
                    _message.value = "Error en registro: ${task.exception?.message}"
                }
            }
    }

    fun loginUser(email: String, password: String) {
        _message.value = ""

        if (email.isBlank() || password.isBlank()) {
            _message.value = "Email y contraseña son requeridos"
            return
        }

        if (!email.contains("@")) {
            _message.value = "Email inválido"
            return
        }

        if (password.length < 6) {
            _message.value = "La contraseña debe tener al menos 6 caracteres"
            return
        }

        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val user = task.result?.user
                    if (user != null) {
                        _currentUserId.value = user.uid
                        _currentUserEmail.value = user.email ?: ""
                        _isLoggedIn.value = true
                        _message.value = "Sesión iniciada correctamente"
                        listenToUserEvents()
                    }
                } else {
                    _message.value = "Error: ${task.exception?.message}"
                }
            }
    }

    fun logout() {
        auth.signOut()
        _currentUserId.value = ""
        _currentUserEmail.value = ""
        _isLoggedIn.value = false
        _events.value = emptyList()
        _currentEvent.value = null
        _message.value = ""
        eventsListener?.remove()
        eventsListener = null
    }

    override fun onCleared() {
        super.onCleared()
        eventsListener?.remove()
    }
}