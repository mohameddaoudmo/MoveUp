package com.example.moveup.domain.use_case.home

import com.example.moveup.core.util.Resource
import com.example.moveup.domain.model.HomeData
import com.example.moveup.domain.repository.MatchRepository
import com.example.moveup.domain.repository.PlaygroundRepository
import com.example.moveup.domain.repository.UserRepository
import com.example.moveup.util.LocationHelper
import com.example.moveup.data.local.UserPreferencesManager
import com.example.moveup.domain.repository.Result
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.firstOrNull
import javax.inject.Inject
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import com.example.moveup.data.remote.dto.toDomain

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flatMapLatest

class GetHomeDataUseCase @Inject constructor(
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
                var userProfile: com.example.moveup.domain.model.User? = null
                var userLocation: com.example.moveup.util.LocationCoordinates? = null

                if (!token.isNullOrEmpty()) {
                    val profileResult = userRepository.getProfile("Bearer $token").first { it !is Resource.Loading }
                    if (profileResult is Resource.Success) {
                        val userDto = profileResult.data?.data?.user
                         // Manual mapping from DTO to Domain User if needed, or use existing mapper
                         // Assuming we can get domain User or map it here.
                         // Since getProfile returns DTO, we should map it.
                         // However, getProfile in Repo returns Flow<Resource<ProfileResponseDto>>
                         // We need to map ProfileResponseDto to User?
                         
                         // Let's use the DTO's toDomain if available or manual mapping
                         userDto?.let { dto ->
                            userProfile = com.example.moveup.domain.model.User(
                                id = dto.id,
                                name = "${dto.firstName} ${dto.lastName}",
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
                                        userLocation = com.example.moveup.util.LocationCoordinates(lat, lng)
                                    }
                                }
                            }
                         }
                    }
                }
                
                // 3. Determine Location
                // Use user profile location if available, otherwise device location, otherwise default
                val targetLocation = userLocation ?: if (locationHelper.hasLocationPermission()) {
                    locationHelper.getCurrentLocation() ?: locationHelper.getDefaultLocation()
                } else {
                    locationHelper.getDefaultLocation()
                }

                // 4. Fetch Nearby Data Parallelly
                val nearbyMatchesFlow = matchRepository.getNearbyMatches(targetLocation.latitude, targetLocation.longitude, limit = 5)
                val nearbyPlaygroundsFlow = playgroundRepository.getNearbyPlaygrounds(targetLocation.latitude, targetLocation.longitude, limit = 5)
                
                val upcomingMatchFlow: Flow<Resource<List<com.example.moveup.domain.model.Match>>> = if (userProfile != null) {
                    userRepository.getUpcomingMatches(userProfile.id).map { result ->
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
                    flowOf(Resource.Success(emptyList<com.example.moveup.domain.model.Match>()))
                }
                
                val settingsFlow = userRepository.getSettings()

                combine(
                    nearbyMatchesFlow,
                    nearbyPlaygroundsFlow,
                    upcomingMatchFlow,
                    settingsFlow
                ) { matchesResult, playgroundsResult, upcomingResult, settingsResult ->
                    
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
                    
                    HomeData(
                        userProfile = userProfile,
                        nearbyMatches = matches,
                        nearbyPlaygrounds = playgrounds,
                        upcomingMatch = upcoming,
                        currency = currency
                    )
                }.collect { homeData ->
                    emit(Resource.Success(homeData))
                }
                
            } catch (e: Exception) {
                emit(Resource.Error(e.message ?: "An unexpected error occurred"))
            }
        }
    }
}
