package com.timbo.note.domain

/**
 * Timbo Note is a local-first app. There are no accounts and no sign-in,
 * so every note, folder and chat message belongs to this single local user.
 */
object LocalUser {
    const val ID = "local_user"
    const val DEFAULT_NAME = "You"
}
