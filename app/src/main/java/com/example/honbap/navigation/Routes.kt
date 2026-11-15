package com.example.honbap.navigation

import android.net.Uri
import com.example.honbap.data.model.Place
import com.google.gson.Gson

object Routes {
    const val ONBOARDING = "onboarding"
    const val GET_STARTED = "get_started"
    const val LOGIN = "login"
    const val REGISTER = "register"

    const val MAIN = "main"
    const val FAVORITE = "com/example/honbap/ui/favorite"
    const val MY_PROFILE = "my_profile"

    const val DETAIL = "detail/{place}"

    fun detail(place: Place): String =
        "detail/" + Uri.encode(Gson().toJson(place))

    const val WRITE_REVIEW = "write_review/{place}"

    fun writeReview(place: Place): String =
        "write_review/" + Uri.encode(Gson().toJson(place))

    @Deprecated("Use MAIN instead", ReplaceWith("MAIN"))
    const val NAV_BAR = "main"
}
