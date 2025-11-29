package com.example.transfers

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase

// Model pojedynczej notatki
data class Note(
    val id: String? = null,
    val subject: String? = null,
    val type: String? = null,
    val content: String? = null
)

class MainActivity : ComponentActivity() {

    private lateinit var database: FirebaseDatabase
    private lateinit var notesRef: DatabaseReference

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // KONKRETNY URL Twojej bazy Realtime Database
        database = FirebaseDatabase.getInstance(
            "https://transferss-default-rtdb.firebaseio.com"
        )
        // Gałąź "notes" – tu będą lecieć notatki
        notesRef = database.getReference("notes")

        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize()
                ) {
                    NotesScreen(notesRef = notesRef)
                }
            }
        }
    }
}

@Composable
fun NotesScreen(notesRef: DatabaseReference) {
    var subject by remember { mutableStateOf("") }   // przedmiot
    var type by remember { mutableStateOf("") }      // typ notatki
    var content by remember { mutableStateOf("") }   // treść notatki
    var info by remember { mutableStateOf("") }      // komunikat dla użytkownika

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "Notatki z zajęć (Firebase)")

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = subject,
                onValueChange = { subject = it },
                label = { Text("Przedmiot") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = type,
                onValueChange = { type = it },
                label = { Text("Typ notatki (wykład, ćwiczenia, lab)") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = content,
                onValueChange = { content = it },
                label = { Text("Treść notatki") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    if (subject.isNotBlank() && type.isNotBlank() && content.isNotBlank()) {
                        val newId = notesRef.push().key
                        if (newId != null) {
                            val note = Note(
                                id = newId,
                                subject = subject,
                                type = type,
                                content = content
                            )
                            // zapis z informacją o sukcesie/błędzie
                            notesRef.child(newId).setValue(note) { error, _ ->
                                info = if (error == null) {
                                    "Notatka zapisana w chmurze"
                                } else {
                                    "Błąd zapisu: ${error.message}"
                                }
                            }
                            // opcjonalnie czyścimy treść
                            content = ""
                        } else {
                            info = "Błąd przy generowaniu ID notatki"
                        }
                    } else {
                        info = "Uzupełnij wszystkie pola"
                    }
                }
            ) {
                Text(text = "Zapisz notatkę")
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(text = info)
        }
    }
}
