package com.moveup.semicolonltd.presentation.navigation

/** KMP-safe percent-encoding for URL query values (spaces → %20, & → %26, etc.) */
private fun String.encodeForUrl(): String = this
    .replace("%", "%25")
    .replace(" ", "%20")
    .replace("&", "%26")
    .replace("=", "%3D")
    .replace("+", "%2B")
    .replace("?", "%3F")
    .replace("#", "%23")

sealed class Screen(val route: String) {
    data object Splash : Screen("splash_screen")
    data object Onboarding : Screen("onboarding_screen")
    data object RoleSelection : Screen("role_selection_screen")
    data object Login : Screen("login_screen")
    data object SignUp : Screen("sign_up_screen")
    data object OtpVerification : Screen("otp_verification_screen/{email}?fromLogin={fromLogin}&fromForgetPassword={fromForgetPassword}") {
        fun createRoute(email: String, fromLogin: Boolean = false, fromForgetPassword: Boolean = false) = "otp_verification_screen/$email?fromLogin=$fromLogin&fromForgetPassword=$fromForgetPassword"
    }
    data object AuthSuccess : Screen("auth_success_screen")
    data object PickSport : Screen("pick_sport_screen?showBottomBar={showBottomBar}&isGuest={isGuest}") {
        fun createRoute(showBottomBar: Boolean = false, isGuest: Boolean = false) = "pick_sport_screen?showBottomBar=$showBottomBar&isGuest=$isGuest"
    }
    data object PlayerHome : Screen("player_home_screen?isGuest={isGuest}") {
        fun createRoute(isGuest: Boolean = false) = "player_home_screen?isGuest=$isGuest"
    }
    data object Home : Screen("home_screen?isGuest={isGuest}") { // Playground Home
        fun createRoute(isGuest: Boolean = false) = "home_screen?isGuest=$isGuest"
    }
    data object Users : Screen("users_screen")
    data object UserDetail : Screen("user_detail_screen/{userId}") {
        fun createRoute(userId: Int) = "user_detail_screen/$userId"
    }
    data object MatchDetails : Screen("match_details_screen/{gameId}?isGuest={isGuest}") {
        fun createRoute(gameId: String, isGuest: Boolean = false) = "match_details_screen/$gameId?isGuest=$isGuest"
    }
    data object AddMatch : Screen("add_match_screen?duplicateId={duplicateId}&isEdit={isEdit}") {
        fun createRoute(duplicateId: String? = null, isEdit: Boolean = false) = "add_match_screen?duplicateId=$duplicateId&isEdit=$isEdit"
    }
    data object AllMatches : Screen("all_matches_screen")
    data object AllPlaygrounds : Screen("all_playgrounds_screen")
    data object MyPlaygrounds : Screen("my_playgrounds_screen")
    data object PlayerProfile : Screen("player_profile_screen?name={name}&image={image}&userId={userId}") {
        fun createRoute(name: String, image: String?, userId: Int? = null) = 
            "player_profile_screen?name=${name.encodeForUrl()}&image=${(image ?: "").encodeForUrl()}&userId=${userId?.toString() ?: ""}"
    }
    data object LineUp : Screen("line_up_screen/{matchId}?isGuest={isGuest}") {
        fun createRoute(matchId: String, isGuest: Boolean = false) = "line_up_screen/$matchId?isGuest=$isGuest"
    }
    data object Settings : Screen("settings_screen")
    data object PlayerProfileEdit : Screen("player_profile_edit_screen?name={name}&image={image}") {
        fun createRoute(name: String, image: String?) = "player_profile_edit_screen?name=${name.encodeForUrl()}&image=${(image ?: "").encodeForUrl()}"
    }
    
    // Forget Password Flow
    data object ForgetPassword : Screen("forget_password_screen")
    data object VerifyResetCode : Screen("verify_reset_code_screen/{email}") {
        fun createRoute(email: String) = "verify_reset_code_screen/$email"
    }
    data object NewPassword : Screen("new_password_screen/{email}/{otp}") {
        fun createRoute(email: String, otp: String) = "new_password_screen/$email/$otp"
    }
    data object PasswordResetSuccess : Screen("password_reset_success_screen")
    
    data object Map : Screen("map_screen")
    data object Search : Screen("search_screen?initialTab={initialTab}") {
        fun createRoute(initialTab: String = "matches") = "search_screen?initialTab=$initialTab"
    }
    data object PlaygroundDetails : Screen("playground_details_screen/{playgroundId}") {
        fun createRoute(playgroundId: String) = "playground_details_screen/$playgroundId"
    }
    data object Notifications : Screen("notifications_screen")
    data object Wallet : Screen("wallet_screen")
    data object TopUp : Screen("top_up_screen")
    data object Withdraw : Screen("withdraw_screen")
    data object AddPlayground : Screen("add_playground_screen?playgroundId={playgroundId}") {
        fun createRoute(playgroundId: String? = null) = "add_playground_screen?playgroundId=$playgroundId"
    }
    data object AddPlaygroundMaster : Screen("add_playground_master_screen?playgroundId={playgroundId}") {
        fun createRoute(playgroundId: String? = null) = "add_playground_master_screen?playgroundId=$playgroundId"
    }
    data object ContactUs : Screen("contact_us_screen")
    data object Languages : Screen("languages_screen")
    data object Matches : Screen("matches_screen")
    data object PlaygroundMasterMatches : Screen("playground_master_matches_screen")
    data object PrivacyPolicy : Screen("privacy_policy_screen")
    data object Reviews : Screen("reviews_screen/{type}/{id}") {
        fun createRoute(type: String, id: String) = "reviews_screen/$type/$id"
    }
    data object AllReviews : Screen("all_reviews_screen/{type}/{id}") {
        fun createRoute(type: String, id: String) = "all_reviews_screen/$type/$id"
    }
    data object Info : Screen("info_screen/{type}") {
        fun createRoute(type: String) = "info_screen/$type"
    }
    data object PlaygroundMasterDashboard : Screen("playground_master_dashboard/{playgroundId}") {
        fun createRoute(playgroundId: String) = "playground_master_dashboard/$playgroundId"
    }
    data object PendingVerification : Screen("pending_verification_screen")

    data object FullScreenMap : Screen("map_screen/{lat}/{lng}/{title}") {
        fun createRoute(lat: String, lng: String, title: String) = "map_screen/$lat/$lng/$title"
    }

}



