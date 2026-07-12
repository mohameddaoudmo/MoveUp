package com.moveup.semicolonltd.domain.use_case.home

import com.moveup.semicolonltd.core.util.Resource
import com.moveup.semicolonltd.domain.model.HomeData
import com.moveup.semicolonltd.domain.repository.MatchRepository
import com.moveup.semicolonltd.domain.repository.PlaygroundRepository
import com.moveup.semicolonltd.domain.repository.UserRepository
import com.moveup.semicolonltd.util.LocationHelper
import com.moveup.semicolonltd.data.local.UserPreferencesManager
import com.moveup.semicolonltd.domain.repository.Result
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import com.moveup.semicolonltd.data.remote.dto.toDomain

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flatMapLatest
import org.koin.core.annotation.Factory

@Factory
class GetHomeDataUseCase constructor(
    private val matchRepository: MatchRepository,
    private val playgroundRepository: PlaygroundRepository,
    private val userRepository: UserRepository,
    private val userPreferencesManager: UserPreferencesManager,
    private val locationHelper: LocationHelper
) {

    @OptIn(ExperimentalCoroutinesApi::class)
    operator fun invoke(): Flow<Resource<HomeData>> = userPreferencesManager.authToken.flatMapLatest { token ->
        flow {
            emit(Resource.Loading())

            try {
                // 2. Fetch User Profile if logged in
                var userProfile: com.moveup.semicolonltd.domain.model.User? = null
                var userLocation: com.moveup.semicolonltd.util.LocationCoordinates? = null

                if (!token.isNullOrEmpty()) {
                    println("GetHomeDataUseCase: token is present, fetching profile...")
                    val profileResult = userRepository.getProfile("Bearer $token").first { it !is Resource.Loading }
                    println("GetHomeDataUseCase: profileResult: $profileResult")
                    if (profileResult is Resource.Success) {
                        val userDto = profileResult.data?.data?.user
                         // Manual mapping from DTO to Domain User if needed, or use existing mapper
                         // Assuming we can get domain User or map it here.
                         // Since getProfile returns DTO, we should map it.
                         // However, getProfile in Repo returns Flow<Resource<ProfileResponseDto>>
                         // We need to map ProfileResponseDto to User?
                         
                         // Let's use the DTO's toDomain if available or manual mapping
                         userDto?.let { dto ->
                            userProfile = com.moveup.semicolonltd.domain.model.User(
                                id = dto.id,
                                name = listOfNotNull(dto.firstName, dto.lastName).joinToString(" ").ifBlank { dto.name ?: "" },
                                nickName = dto.nickName,
                                email = dto.email,
                                role = dto.role?.name ?: "player",
                                image = dto.image,
                                latitude = dto.latitude?.toDoubleOrNull(),
                                longitude = dto.longitude?.toDoubleOrNull(),
                                // Populate other fields if necessary for HomeData, but primarily we need name/image/location
                            )
                            
                            if (dto.latitude != null && dto.longitude != null) {
                                dto.latitude.toDoubleOrNull()?.let { lat ->
                                    dto.longitude.toDoubleOrNull()?.let { lng ->
                                        userLocation = com.moveup.semicolonltd.util.LocationCoordinates(lat, lng)
                                    }
                                }
                            }
                         }
                    } else if (profileResult is Resource.Error) {
                        println("GetHomeDataUseCase: profile error: ${profileResult.message}")
                        emit(Resource.Error(profileResult.message ?: "Failed to fetch profile"))
                        return@flow
                    }
                } else {
                    println("GetHomeDataUseCase: token is null or empty!")
                }
                
                // 3. Determine Location — priority: profile API > saved login coords > GPS > default
                val savedLat = userPreferencesManager.userLatitude.firstOrNull()
                val savedLng = userPreferencesManager.userLongitude.firstOrNull()
                val savedLocation = if (savedLat != null && savedLng != null) {
                    com.moveup.semicolonltd.util.LocationCoordinates(savedLat, savedLng)
                } else null

                val targetLocation = userLocation ?: savedLocation ?: if (locationHelper.hasLocationPermission()) {
                    locationHelper.getCurrentLocation() ?: locationHelper.getDefaultLocation()
                } else {
                    locationHelper.getDefaultLocation()
                }

                // 4. Fetch Nearby Data Parallelly
                val nearbyMatchesFlow = matchRepository.getNearbyMatches(targetLocation.latitude, targetLocation.longitude, limit = 5)
                val nearbyPlaygroundsFlow = playgroundRepository.getNearbyPlaygrounds(targetLocation.latitude, targetLocation.longitude, limit = 5)
                
                val finalUserProfile = userProfile
                
                val upcomingMatchFlow: Flow<Resource<List<com.moveup.semicolonltd.domain.model.Match>>> = if (finalUserProfile != null) {
                    userRepository.getUpcomingMatches(finalUserProfile.id).map { result ->
                        when(result) {
                            is Resource.Success -> {
                                val matches = result.data?.data?.data?.map { it.toDomain() } ?: emptyList()
                                Resource.Success(matches)
                            }
                            is Resource.Error -> Resource.Error(result.message ?: "Unknown error")
                            is Resource.Loading -> Resource.Loading()
                        }
                    }
                } else {
                    flowOf(Resource.Success(emptyList<com.moveup.semicolonltd.domain.model.Match>()))
                }
                
                val settingsFlow = userRepository.getSettings()

                combine(
                    nearbyMatchesFlow,
                    nearbyPlaygroundsFlow,
                    upcomingMatchFlow,
                    settingsFlow
                ) { matchesResult, playgroundsResult, upcomingResult, settingsResult ->
                    
                    val isMatchesLoading = matchesResult is Result.Loading
                    val isPlaygroundsLoading = playgroundsResult is Result.Loading
                    val isUpcomingLoading = upcomingResult is Resource.Loading
                    
                    if (isMatchesLoading || isPlaygroundsLoading || isUpcomingLoading) {
                        return@combine Resource.Loading<HomeData>()
                    }
                    
                    // Allow upcoming match to fail gracefully without breaking the home screen
                    // if (upcomingResult is Resource.Error) {
                    //    return@combine Resource.Error<HomeData>(upcomingResult.message ?: "Failed to load upcoming match")
                    // }

                    val matches = if (matchesResult is Result.Success) matchesResult.data else null
                    val playgrounds = if (playgroundsResult is Result.Success) playgroundsResult.data else null
                    val upcoming = if (upcomingResult is Resource.Success) upcomingResult.data?.firstOrNull() else null
                    
                    // Handle Settings Side Effect
                    var currency: String? = null
                    if (settingsResult is Resource.Success) {
                        val settingsList = settingsResult.data?.data?.data ?: emptyList()
                        val currencySetting = settingsList.find { it.key == "currency" }
                        if (currencySetting != null) {
                            currency = currencySetting.value?.toString()
                            userPreferencesManager.saveCurrency(currency ?: "EGP")
                        }
                    }
                    
                    Resource.Success(HomeData(
                        userProfile = finalUserProfile,
                        nearbyMatches = matches,
                        nearbyPlaygrounds = playgrounds,
                        upcomingMatch = upcoming,
                        currency = currency
                    ))
                }.collect { resource ->
                    emit(resource)
                }
                
            } catch (e: Exception) {
                println("GetHomeDataUseCase: outer Exception: ${e.message}")
                e.printStackTrace()
                emit(Resource.Error(e.message ?: "An unexpected error occurred"))
            }
        }
    }
}
