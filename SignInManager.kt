package com.example.drivemanager.drive

import android.accounts.Account
import android.content.Context
import android.content.Intent
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.Scope
import com.google.api.client.googleapis.extensions.android.gms.auth.GoogleAccountCredential
import com.google.api.services.drive.DriveScopes

/**
 * Handles Google Sign-In and produces a credential Drive API calls can use.
 * Scope requested: full Drive access (read/write/upload). Narrow this to
 * DriveScopes.DRIVE_READONLY + DriveScopes.DRIVE_FILE if you don't need
 * to touch files the app didn't create.
 */
class SignInManager(private val context: Context) {

    private val driveScope = Scope(DriveScopes.DRIVE)

    val client: GoogleSignInClient by lazy {
        val options = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestEmail()
            .requestScopes(driveScope)
            .build()
        GoogleSignIn.getClient(context, options)
    }

    fun signInIntent(): Intent = client.signInIntent

    fun lastSignedInAccount(): GoogleSignInAccount? =
        GoogleSignIn.getLastSignedInAccount(context)

    fun signOut(onDone: () -> Unit) {
        client.signOut().addOnCompleteListener { onDone() }
    }

    /** Builds a credential Google API Client libraries use to authorize requests. */
    fun credentialFor(account: GoogleSignInAccount): GoogleAccountCredential {
        val credential = GoogleAccountCredential.usingOAuth2(
            context, listOf(DriveScopes.DRIVE)
        )
        credential.selectedAccount = Account(account.email, "com.google")
        return credential
    }
}
