package com.moveup.semicolonltd.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// Extension to create DataStore instance
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_preferences")

/**
 * UserPreferencesManager handles all user data storage using DataStore
 * This class saves and retrieves all user inputs across the app
 */
class UserPreferencesManager(private val context: Context) {

    // --- KEYS FOR ALL USER DATA ---
    
    // SignUp Screen Data
    private object SignUpKeys {
        val FIRST_NAME = stringPreferencesKey("first_name")
        val LAST_NAME = stringPreferencesKey("last_name")
        val NICK_NAME = stringPreferencesKey("nick_name")
        val PHONE_NUMBER = stringPreferencesKey("phone_number")
        val NATIONALITY = stringPreferencesKey("nationality")
        val COUNTRY_CODE = stringPreferencesKey("country_code")
        val SKILL_LEVEL = floatPreferencesKey("skill_level")
        val EMAIL = stringPreferencesKey("email")
        val DATE_OF_BIRTH = stringPreferencesKey("dob")
        val POSITION = stringPreferencesKey("position")
        val LOCATION = stringPreferencesKey("location")
    }
    
    // OTP Data
    private object OTPKeys {
        val OTP_EMAIL = stringPreferencesKey("otp_email")
        val OTP_CODE = stringPreferencesKey("otp_code")
    }
    
    // Sport Selection
    private object SportKeys {
        val SELECTED_SPORT = stringPreferencesKey("selected_sport")
    }
    
    // Role Selection
    private object RoleKeys {
        val SELECTED_ROLE = stringPreferencesKey("selected_role")
    }
    
    // Onboarding
    private object OnboardingKeys {
        val COMPLETED = booleanPreferencesKey("onboarding_completed")
    }

    // Auth Token & User Info
    private object AuthKeys {
        val TOKEN = stringPreferencesKey("auth_token")
        val USER_ID = stringPreferencesKey("user_id")
        val USER_LAT = stringPreferencesKey("user_lat")
        val USER_LNG = stringPreferencesKey("user_lng")
    }

    // Global Settings
    private object SettingsKeys {
        val CURRENCY = stringPreferencesKey("currency")
        val LANGUAGE = stringPreferencesKey("language") // Language code: "en", "ar"
    }

    // --- SAVE METHODS ---
    
    // Save SignUp Data (Step 1)
    // Save SignUp Data (Step 1)
    suspend fun saveSignUpStep1(
        firstName: String,
        lastName: String,
        nickName: String,
        phoneNumber: String,
        nationality: String,
        countryCode: String
    ) {
        context.dataStore.edit { preferences ->
            preferences[SignUpKeys.FIRST_NAME] = firstName
            preferences[SignUpKeys.LAST_NAME] = lastName
            preferences[SignUpKeys.NICK_NAME] = nickName
            preferences[SignUpKeys.PHONE_NUMBER] = phoneNumber
            preferences[SignUpKeys.NATIONALITY] = nationality
            preferences[SignUpKeys.COUNTRY_CODE] = countryCode
        }
    }
    
    // Save SignUp Data (Step 2)
    suspend fun saveSignUpStep2(skillLevel: Float) {
        context.dataStore.edit { preferences ->
            preferences[SignUpKeys.SKILL_LEVEL] = skillLevel
        }
    }
    
    // Save SignUp Data (Step 3)
    suspend fun saveSignUpStep3(
        email: String,
        dob: String,
        position: String,
        location: String
    ) {
        context.dataStore.edit { preferences ->
            preferences[SignUpKeys.EMAIL] = email
            preferences[SignUpKeys.DATE_OF_BIRTH] = dob
            preferences[SignUpKeys.POSITION] = position
            preferences[SignUpKeys.LOCATION] = location
        }
    }
    
    // Save OTP Data
    suspend fun saveOTPEmail(email: String) {
        context.dataStore.edit { preferences ->
            preferences[OTPKeys.OTP_EMAIL] = email
        }
    }
    
    suspend fun saveOTPCode(code: String) {
        context.dataStore.edit { preferences ->
            preferences[OTPKeys.OTP_CODE] = code
        }
    }
    
    // Save Sport Selection
    suspend fun saveSelectedSport(sportId: String) {
        context.dataStore.edit { preferences ->
            preferences[SportKeys.SELECTED_SPORT] = sportId
        }
    }
    
    // Save Role Selection
    suspend fun saveSelectedRole(role: String) {
        context.dataStore.edit { preferences ->
            preferences[RoleKeys.SELECTED_ROLE] = role
        }
    }
    
    // Save Onboarding Completion
    suspend fun saveOnboardingCompleted(completed: Boolean = true) {
        context.dataStore.edit { preferences ->
            preferences[OnboardingKeys.COMPLETED] = completed
        }
    }

    // Save Auth Token
    suspend fun saveAuthToken(token: String) {
        context.dataStore.edit { preferences ->
            preferences[AuthKeys.TOKEN] = token
        }
    }

    suspend fun saveUserId(userId: String) {
        context.dataStore.edit { preferences ->
            preferences[AuthKeys.USER_ID] = userId
        }
    }

    suspend fun saveUserLocation(latitude: Double, longitude: Double) {
        context.dataStore.edit { preferences ->
            preferences[AuthKeys.USER_LAT] = latitude.toString()
            preferences[AuthKeys.USER_LNG] = longitude.toString()
        }
    }
    
    // --- RETRIEVE METHODS (as Flow) ---
    
    val firstName: Flow<String> = context.dataStore.data.map { it[SignUpKeys.FIRST_NAME] ?: "" }
    val lastName: Flow<String> = context.dataStore.data.map { it[SignUpKeys.LAST_NAME] ?: "" }
    val nickName: Flow<String> = context.dataStore.data.map { it[SignUpKeys.NICK_NAME] ?: "" }
    val phoneNumber: Flow<String> = context.dataStore.data.map { it[SignUpKeys.PHONE_NUMBER] ?: "" }
    val nationality: Flow<String> = context.dataStore.data.map { it[SignUpKeys.NATIONALITY] ?: "" }
    val countryCode: Flow<String> = context.dataStore.data.map { it[SignUpKeys.COUNTRY_CODE] ?: "" }
    val skillLevel: Flow<Float> = context.dataStore.data.map { it[SignUpKeys.SKILL_LEVEL] ?: 1f }
    val email: Flow<String> = context.dataStore.data.map { it[SignUpKeys.EMAIL] ?: "" }
    val dateOfBirth: Flow<String> = context.dataStore.data.map { it[SignUpKeys.DATE_OF_BIRTH] ?: "" }
    val position: Flow<String> = context.dataStore.data.map { it[SignUpKeys.POSITION] ?: "" }
    val location: Flow<String> = context.dataStore.data.map { it[SignUpKeys.LOCATION] ?: "" }
    
    val otpEmail: Flow<String> = context.dataStore.data.map { it[OTPKeys.OTP_EMAIL] ?: "" }
    val otpCode: Flow<String> = context.dataStore.data.map { it[OTPKeys.OTP_CODE] ?: "" }
    
    val selectedSport: Flow<String> = context.dataStore.data.map { it[SportKeys.SELECTED_SPORT] ?: "" }
    val selectedRole: Flow<String> = context.dataStore.data.map { it[RoleKeys.SELECTED_ROLE] ?: "" }
    
    val isOnboardingCompleted: Flow<Boolean> = context.dataStore.data.map { it[OnboardingKeys.COMPLETED] ?: false }
    
    val authToken: Flow<String?> = context.dataStore.data.map { it[AuthKeys.TOKEN] }
    val userId: Flow<String?> = context.dataStore.data.map { it[AuthKeys.USER_ID] }
    val userLatitude: Flow<Double?> = context.dataStore.data.map { it[AuthKeys.USER_LAT]?.toDoubleOrNull() }
    val userLongitude: Flow<Double?> = context.dataStore.data.map { it[AuthKeys.USER_LNG]?.toDoubleOrNull() }
    val currency: Flow<String?> = context.dataStore.data.map { it[SettingsKeys.CURRENCY] }
    val language: Flow<String> = context.dataStore.data.map { it[SettingsKeys.LANGUAGE] ?: "en" } // Default to English

    suspend fun saveCurrency(currency: String) {
        context.dataStore.edit { preferences ->
            preferences[SettingsKeys.CURRENCY] = currency
        }
    }

    // Save Language
    suspend fun saveLanguage(languageCode: String) {
        context.dataStore.edit { preferences ->
            preferences[SettingsKeys.LANGUAGE] = languageCode
        }
    }
    
    // --- CLEAR METHODS ---
    
    suspend fun clearAllData() {
        context.dataStore.edit { it.clear() }
    }
    
    suspend fun clearSignUpData() {
        context.dataStore.edit { preferences ->
            preferences.remove(SignUpKeys.FIRST_NAME)
            preferences.remove(SignUpKeys.LAST_NAME)
            preferences.remove(SignUpKeys.NICK_NAME)
            preferences.remove(SignUpKeys.PHONE_NUMBER)
            preferences.remove(SignUpKeys.NATIONALITY)
            preferences.remove(SignUpKeys.COUNTRY_CODE)
            preferences.remove(SignUpKeys.SKILL_LEVEL)
            preferences.remove(SignUpKeys.EMAIL)
            preferences.remove(SignUpKeys.DATE_OF_BIRTH)
            preferences.remove(SignUpKeys.POSITION)
            preferences.remove(SignUpKeys.LOCATION)
        }
    }

    suspend fun clearAuthToken() {
        context.dataStore.edit { preferences ->
            preferences.remove(AuthKeys.TOKEN)
            preferences.remove(AuthKeys.USER_ID)
        }
    }
}
