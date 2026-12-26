package com.codeleet.toodoo.data

/** How the user uses the app. */
sealed interface Mode {
    /** Not chosen: the start screen. */
    data object None : Mode

    /** With an account: the list is on the server. */
    data class Account(val session: Session) : Mode

    /**
     * Without an account: the list is only on this phone and the app sends
     * nothing. [since] is when the user started it (epoch ms), so a new start
     * gets a new list screen.
     */
    data class Local(val since: Long) : Mode
}

/** The mode for what the session store holds. If both are set, local wins: then nothing is sent. */
internal fun modeOf(session: Session?, localSince: Long?): Mode = when {
    localSince != null -> Mode.Local(localSince)
    session != null -> Mode.Account(session)
    else -> Mode.None
}
