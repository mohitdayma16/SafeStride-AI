package com.example.safestride_ai.data.firebase

import android.content.Context
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.example.safestride_ai.model.User

object FirebaseAuthManager {

    fun isConfigured(context: Context): Boolean = FirebaseApp.getApps(context).isNotEmpty()

    fun currentUserEmail(context: Context): String? {
        if (!isConfigured(context)) return null
        return FirebaseAuth.getInstance().currentUser?.email
    }

    fun currentUserId(context: Context): String? {
        if (!isConfigured(context)) return null
        return FirebaseAuth.getInstance().currentUser?.uid
    }

    fun isSignedIn(context: Context): Boolean = currentUserId(context) != null

    fun signIn(
        context: Context,
        email: String,
        password: String,
        onResult: (success: Boolean, message: String) -> Unit
    ) {
        if (!isConfigured(context)) {
            onResult(false, "Firebase is not configured yet. Add google-services.json to enable sign in.")
            return
        }

        FirebaseAuth.getInstance()
            .signInWithEmailAndPassword(email.trim(), password)
            .addOnSuccessListener {
                onResult(true, "Welcome back, ${it.user?.email ?: email}.")
            }
            .addOnFailureListener { error: Exception ->
                onResult(false, error.localizedMessage ?: "Unable to sign in.")
            }
    }

    fun signUp(
        context: Context,
        email: String,
        password: String,
        onResult: (success: Boolean, message: String) -> Unit
    ) {
        if (!isConfigured(context)) {
            onResult(false, "Firebase is not configured yet. Add google-services.json to enable sign up.")
            return
        }

        FirebaseAuth.getInstance()
            .createUserWithEmailAndPassword(email.trim(), password)
            .addOnSuccessListener {
                onResult(true, "Account created for ${it.user?.email ?: email}.")
            }
            .addOnFailureListener { error: Exception ->
                onResult(false, error.localizedMessage ?: "Unable to create account.")
            }
    }

    fun signUpAndSaveUser(
        context: Context,
        name: String,
        phone: String,
        emergencyContact: String,
        email: String,
        password: String,
        action: (Boolean, String) -> Unit
    ) {
        FirebaseAuth.getInstance()
            .createUserWithEmailAndPassword(email.trim(), password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val firebaseUser = FirebaseAuth.getInstance().currentUser
                    if (firebaseUser != null) {
                        val user = User(
                            uid = firebaseUser.uid,
                            name = name,
                            email = email,
                            phone = phone,
                            emergencyContact = emergencyContact
                        )
                        val database = FirebaseDatabase.getInstance().getReference("users")
                        database.child(firebaseUser.uid).setValue(user)
                            .addOnCompleteListener { dbTask ->
                                if (dbTask.isSuccessful) {
                                    action(true, "Sign up successful.")
                                } else {
                                    action(false, dbTask.exception?.message ?: "Sign up successful, but failed to save user data.")
                                }
                            }
                    } else {
                        action(false, "Sign up successful, but failed to get user.")
                    }
                } else {
                    action(false, task.exception?.message ?: "Sign up failed.")
                }
            }
    }

    fun signOut(context: Context) {
        if (isConfigured(context)) {
            FirebaseAuth.getInstance().signOut()
        }
    }
}
