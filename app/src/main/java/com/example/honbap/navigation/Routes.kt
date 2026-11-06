package com.example.honbap.navigation

object Routes {
    const val ONBOARDING = "onboarding"
    const val GET_STARTED = "get_started"
    const val LOGIN = "login"
    const val REGISTER = "register"

    const val MAIN = "main"
    const val FAVORITE = "com/example/honbap/ui/favorite"
    const val MY_PROFILE = "my_profile"

    @Deprecated("Use MAIN instead", ReplaceWith("MAIN"))
    const val NAV_BAR = "main"
}
