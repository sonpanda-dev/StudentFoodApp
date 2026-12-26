package com.example.studentfood.feature.auth.navigation

/**
 * Centralized navigation routes for the Auth feature.
 * Individual screens do not reference each other's routes; they only invoke callbacks.
 */
sealed interface AuthRoute {
    val route: String

    data object Splash : AuthRoute {
        override val route: String = "auth_splash"
    }

    data object Onboarding : AuthRoute {
        override val route: String = "auth_onboarding"
    }

    data object LoginSaved : AuthRoute {
        override val route: String = "auth_login_saved"
    }

    data object Login : AuthRoute {
        const val ARG_REGISTER_MODE: String = "registerMode"
        private const val BASE: String = "auth_login"

        override val route: String = "$BASE?$ARG_REGISTER_MODE={$ARG_REGISTER_MODE}"

        fun createRoute(registerMode: Boolean = false): String =
            "$BASE?$ARG_REGISTER_MODE=$registerMode"
    }

    data object SelectUniversity : AuthRoute {
        override val route: String = "auth_select_university"
    }
}
