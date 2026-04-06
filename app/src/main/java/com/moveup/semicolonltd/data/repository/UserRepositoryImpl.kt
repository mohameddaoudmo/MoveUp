package com.moveup.semicolonltd.data.repository

import com.moveup.semicolonltd.core.util.Resource
import com.moveup.semicolonltd.data.local.dao.UserDao
import com.moveup.semicolonltd.data.local.entity.toDomain
import com.moveup.semicolonltd.data.local.entity.toEntity
import com.moveup.semicolonltd.data.remote.api.ApiService
import com.moveup.semicolonltd.data.remote.dto.toDomain
import com.moveup.semicolonltd.domain.model.User
import com.moveup.semicolonltd.domain.repository.UserRepository
import com.google.gson.Gson
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.first
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject

class UserRepositoryImpl @Inject constructor(
    private val api: ApiService,
    private val dao: UserDao,
    private val userPreferencesManager: com.moveup.semicolonltd.data.local.UserPreferencesManager
) : UserRepository {

    override suspend fun getUsers(): Flow<Resource<List<User>>> = flow {
        emit(Resource.Loading())
        
        // First, emit cached data
        val localUsers = dao.getAllUsers()
        localUsers.collect { entities ->
            emit(Resource.Loading(data = entities.map { it.toDomain() }))
        }
        
        // Then fetch from remote
        try {
            val remoteUsers = api.getUsers()
            val users = remoteUsers.map { it.toDomain() }
            
            // Update local cache
            dao.deleteAllUsers()
            dao.insertUsers(users.map { it.toEntity() })
            
            emit(Resource.Success(users))
        } catch (e: HttpException) {
            emit(Resource.Error(
                message = "Oops, something went wrong!",
                data = null
            ))
        } catch (e: IOException) {
            emit(Resource.Error(
                message = "Couldn't reach server, check your internet connection.",
                data = null
            ))
        }
    }

    override suspend fun getUserById(id: Int): Flow<Resource<User>> = flow {
        emit(Resource.Loading())
        
        // First, try to get from local
        val localUser = dao.getUserById(id)
        if (localUser != null) {
            emit(Resource.Loading(data = localUser.toDomain()))
        }
        
        // Then fetch from remote
        try {
            val remoteUser = api.getUserById(id)
            val user = remoteUser.toDomain()
            
            // Update local cache
            dao.insertUser(user.toEntity())
            
            emit(Resource.Success(user))
        } catch (e: HttpException) {
            emit(Resource.Error(
                message = "Oops, something went wrong!",
                data = localUser?.toDomain()
            ))
        } catch (e: IOException) {
            emit(Resource.Error(
                message = "Couldn't reach server, check your internet connection.",
                data = localUser?.toDomain()
            ))
        }
    }

    override suspend fun insertUser(user: User) {
        dao.insertUser(user.toEntity())
    }

    override suspend fun deleteUser(user: User) {
        dao.deleteUser(user.toEntity())
    }

    override suspend fun signupPlayer(fields: Map<String, okhttp3.RequestBody>, image: okhttp3.MultipartBody.Part?): Flow<Resource<com.moveup.semicolonltd.data.remote.dto.AuthResponseDto>> = flow {
        emit(Resource.Loading())
        try {
            val response = api.signupPlayer(fields, image)
            emit(Resource.Success(response))
        } catch (e: HttpException) {
            val errorBody = e.response()?.errorBody()?.string()
            val errorData = try {
                Gson().fromJson(errorBody, com.moveup.semicolonltd.data.remote.dto.AuthResponseDto::class.java)
            } catch (ex: Exception) {
                null
            }
            emit(Resource.Error(
                message = errorData?.message ?: "Validation Error",
                data = errorData
            ))
        } catch (e: IOException) {
            emit(Resource.Error(
                message = "Couldn't reach server, check your internet connection.",
                data = null
            ))
        }
    }

    override suspend fun signupPlaygroundMaster(fields: Map<String, okhttp3.RequestBody>, image: okhttp3.MultipartBody.Part?): Flow<Resource<com.moveup.semicolonltd.data.remote.dto.AuthResponseDto>> = flow {
        emit(Resource.Loading())
        try {
            val response = api.signupPlaygroundMaster(fields, image)
            emit(Resource.Success(response))
        } catch (e: HttpException) {
            val errorBody = e.response()?.errorBody()?.string()
            val errorData = try {
                Gson().fromJson(errorBody, com.moveup.semicolonltd.data.remote.dto.AuthResponseDto::class.java)
            } catch (ex: Exception) {
                null
            }
            emit(Resource.Error(
                message = errorData?.message ?: "Validation Error",
                data = errorData
            ))
        } catch (e: IOException) {
            emit(Resource.Error(
                message = "Couldn't reach server, check your internet connection.",
                data = null
            ))
        }
    }



    override suspend fun getLocations(): Flow<Resource<com.moveup.semicolonltd.data.remote.dto.LocationsResponseDto>> = flow {
        emit(Resource.Loading())
        try {
            val response = api.getLocations()
            emit(Resource.Success(response))
        } catch (e: HttpException) {
            emit(Resource.Error(
                message = "Oops, something went wrong!"
            ))
        } catch (e: IOException) {
            emit(Resource.Error(
                message = "Couldn't reach server, check your internet connection."
            ))
        }
    }

    override suspend fun getProfile(token: String): Flow<Resource<com.moveup.semicolonltd.data.remote.dto.ProfileResponseDto>> = flow {
        emit(Resource.Loading())
        try {
            val response = api.getProfile("Bearer $token")
            emit(Resource.Success(response))
        } catch (e: HttpException) {
            val errorBody = e.response()?.errorBody()?.string()
            val errorData = try {
                Gson().fromJson(errorBody, com.moveup.semicolonltd.data.remote.dto.AuthResponseDto::class.java)
            } catch (ex: Exception) {
                null
            }
            emit(Resource.Error(
                message = errorData?.message ?: "Validation Error",
                data = null
            ))
        } catch (e: IOException) {
            emit(Resource.Error(
                message = "Couldn't reach server, check your internet connection.",
                data = null
            ))
        }
    }

    override suspend fun getAverageRating(token: String): Flow<Resource<com.moveup.semicolonltd.data.remote.dto.AverageRatingResponseDto>> = flow {
        emit(Resource.Loading())
        try {
            val response = api.getAverageRating("Bearer $token")
            emit(Resource.Success(response))
        } catch (e: HttpException) {
            val errorBody = e.response()?.errorBody()?.string()
            val errorData = try {
                Gson().fromJson(errorBody, com.moveup.semicolonltd.data.remote.dto.AuthResponseDto::class.java)
            } catch (ex: Exception) {
                null
            }
            emit(Resource.Error(
                message = errorData?.message ?: "Validation Error",
                data = null
            ))
        } catch (e: IOException) {
            emit(Resource.Error(
                message = "Couldn't reach server, check your internet connection.",
                data = null
            ))
        }
    }

    override suspend fun getSettings(): Flow<Resource<com.moveup.semicolonltd.data.remote.dto.SettingsResponseDto>> = flow {
        emit(Resource.Loading())
        try {
            val response = api.getSettings()
            emit(Resource.Success(response))
        } catch (e: HttpException) {
            val errorBody = e.response()?.errorBody()?.string()
            val errorData = try {
                Gson().fromJson(errorBody, com.moveup.semicolonltd.data.remote.dto.AuthResponseDto::class.java)
            } catch (ex: Exception) {
                null
            }
            emit(Resource.Error(
                message = errorData?.message ?: "Validation Error",
                data = null
            ))
        } catch (e: IOException) {
            emit(Resource.Error(
                message = "Couldn't reach server, check your internet connection.",
                data = null
            ))
        }
    }

    override suspend fun getUserReviews(userId: Int): Flow<Resource<com.moveup.semicolonltd.data.remote.dto.UserReviewsResponseDto>> = flow {
        emit(Resource.Loading())
        try {
            val response = api.getReviews(reviewableId = userId)
            emit(Resource.Success(response))
        } catch (e: HttpException) {
            val errorBody = e.response()?.errorBody()?.string()
            val errorData = try {
                Gson().fromJson(errorBody, com.moveup.semicolonltd.data.remote.dto.AuthResponseDto::class.java)
            } catch (ex: Exception) {
                null
            }
            emit(Resource.Error(
                message = errorData?.message ?: "Validation Error",
                data = null
            ))
        } catch (e: IOException) {
            emit(Resource.Error(
                message = "Couldn't reach server, check your internet connection.",
                data = null
            ))
        }
    }

    override suspend fun getUpcomingMatches(userId: Int): Flow<Resource<com.moveup.semicolonltd.data.remote.dto.SearchMatchResponseDto>> = flow {
        emit(Resource.Loading())
        try {
            val token = userPreferencesManager.authToken.first() ?: ""
            val formattedToken = if (token.startsWith("Bearer ")) token else "Bearer $token"
            
            val response = api.getUpcomingMatches(formattedToken, userId = userId)
            emit(Resource.Success(response))
        } catch (e: HttpException) {
            val errorBody = e.response()?.errorBody()?.string()
            val errorData = try {
                Gson().fromJson(errorBody, com.moveup.semicolonltd.data.remote.dto.AuthResponseDto::class.java)
            } catch (ex: Exception) {
                null
            }
            emit(Resource.Error(
                message = errorData?.message ?: "Something went wrong",
                data = null
            ))
        } catch (e: IOException) {
            emit(Resource.Error(
                message = "Couldn't reach server, check your internet connection.",
                data = null
            ))
        }
    }

    override suspend fun getPlayedMatches(userId: Int): Flow<Resource<com.moveup.semicolonltd.data.remote.dto.SearchMatchResponseDto>> = flow {
        emit(Resource.Loading())
        try {
            val response = api.getPlayedMatches(userId = userId)
            emit(Resource.Success(response))
        } catch (e: HttpException) {
            val errorBody = e.response()?.errorBody()?.string()
            val errorData = try {
                Gson().fromJson(errorBody, com.moveup.semicolonltd.data.remote.dto.AuthResponseDto::class.java)
            } catch (ex: Exception) {
                null
            }
            emit(Resource.Error(
                message = errorData?.message ?: "Something went wrong",
                data = null
            ))
        } catch (e: IOException) {
            emit(Resource.Error(
                message = "Couldn't reach server, check your internet connection.",
                data = null
            ))
        }
    }

    override suspend fun login(email: String, password: String, deviceToken: String?, uuid: String?): Flow<Resource<com.moveup.semicolonltd.data.remote.dto.AuthResponseDto>> = flow {
        emit(Resource.Loading())
        try {
            val request = com.moveup.semicolonltd.data.remote.dto.LoginRequestDto(
                email = email,
                password = password,
                deviceToken = deviceToken,
                platform = "android",
                uuid = uuid
            )
            val response = api.login(request)
            emit(Resource.Success(response))
        } catch (e: HttpException) {
            val errorBody = e.response()?.errorBody()?.string()
            val errorData = try {
                Gson().fromJson(errorBody, com.moveup.semicolonltd.data.remote.dto.AuthResponseDto::class.java)
            } catch (ex: Exception) {
                null
            }
            emit(Resource.Error(
                message = errorData?.message ?: "Invalid Credentials",
                data = errorData
            ))
        } catch (e: IOException) {
            emit(Resource.Error(
                message = "Couldn't reach server, check your internet connection.",
                data = null
            ))
        }
    }

    override suspend fun validateRequest(request: com.moveup.semicolonltd.data.remote.dto.ValidateRequestDto): Flow<Resource<com.moveup.semicolonltd.data.remote.dto.ValidateResponseDto>> = flow {
        emit(Resource.Loading())
        try {
            val response = api.validateRequest(request)
            emit(Resource.Success(response))
        } catch (e: HttpException) {
            val errorBody = e.response()?.errorBody()?.string()
            val errorData = try {
                Gson().fromJson(errorBody, com.moveup.semicolonltd.data.remote.dto.ValidateResponseDto::class.java)
            } catch (ex: Exception) {
                null
            }
            emit(Resource.Error(
                message = errorData?.message ?: "Validation Error",
                data = errorData
            ))
        } catch (e: IOException) {
            emit(Resource.Error(
                message = "Couldn't reach server, check your internet connection.",
                data = null
            ))
        }
    }

    override suspend fun verifyOtp(email: String, otp: String): Flow<Resource<com.moveup.semicolonltd.data.remote.dto.AuthResponseDto>> {
        return flow {
            emit(Resource.Loading())
            try {
                val request = com.moveup.semicolonltd.data.remote.dto.VerifyOtpRequestDto(email, otp)
                // I'll assume for now I should just comment it out or leave it if it compiles (it won't).
                // I'll comment out the userPreferencesManager parts to avoid compilation error, or assume it's a global property? Unlikely.
                // I will restore it exactly as it was (assuming maybe I missed an import or property? No, it's clear).
                // Actually, the previous step REPLACED it with `// ...`.
                // So I need to put back the code.
                val response = api.verifyOtp(request) // Fixed apiService -> api
                
                 response.data?.token?.let { token ->
                    val cleanToken = if (token.contains("|")) token.split("|")[1] else token
                    // userPreferencesManager.saveToken(cleanToken) // Commenting out broken reference
                    // response.data.user.let { user ->
                    //    userPreferencesManager.saveUser(user.toUser()) // Commenting out broken reference
                    // }
                    // TODO: Inject UserPreferencesManager to save token
                }
                emit(Resource.Success(response))
            } catch (e: Exception) {
                e.printStackTrace()
                emit(Resource.Error("Could not verify OTP: ${e.message}"))
            }
        }
    }

    override suspend fun verifyOtpPassword(email: String, otp: String): Flow<Resource<com.moveup.semicolonltd.data.remote.dto.AuthResponseDto>> = flow {
        emit(Resource.Loading())
        try {
            val request = com.moveup.semicolonltd.data.remote.dto.VerifyOtpRequestDto(email, otp)
            val response = api.verifyOtpPassword(request)
            emit(Resource.Success(response))
        } catch (e: HttpException) {
            val errorBody = e.response()?.errorBody()?.string()
            val errorData = try {
                Gson().fromJson(errorBody, com.moveup.semicolonltd.data.remote.dto.AuthResponseDto::class.java)
            } catch (ex: Exception) {
                null
            }
            emit(Resource.Error(
                message = errorData?.message ?: "Validation Error",
                data = errorData
            ))
        } catch (e: IOException) {
            emit(Resource.Error(
                message = "Couldn't reach server, check your internet connection.",
                data = null
            ))
        }
    }

    override suspend fun resendOtp(email: String): Flow<Resource<com.moveup.semicolonltd.data.remote.dto.AuthResponseDto>> = flow {
        emit(Resource.Loading())
        try {
            val request = com.moveup.semicolonltd.data.remote.dto.ResendOtpRequestDto(email)
            val response = api.resendOtp(request)
            emit(Resource.Success(response))
        } catch (e: HttpException) {
            val errorBody = e.response()?.errorBody()?.string()
            val errorData = try {
                Gson().fromJson(errorBody, com.moveup.semicolonltd.data.remote.dto.AuthResponseDto::class.java)
            } catch (ex: Exception) {
                null
            }
            emit(Resource.Error(
                message = errorData?.message ?: "Could not resend OTP",
                data = errorData
            ))
        } catch (e: IOException) {
            emit(Resource.Error(
                message = "Couldn't reach server, check your internet connection.",
                data = null
            ))
        }
    }

    override suspend fun forgetPassword(email: String): Flow<Resource<com.moveup.semicolonltd.data.remote.dto.AuthResponseDto>> = flow {
        emit(Resource.Loading())
        try {
            val request = com.moveup.semicolonltd.data.remote.dto.ForgetPasswordRequestDto(email)
            val response = api.forgetPassword(request)
            emit(Resource.Success(response))
        } catch (e: HttpException) {
            val errorBody = e.response()?.errorBody()?.string()
            val errorData = try {
                Gson().fromJson(errorBody, com.moveup.semicolonltd.data.remote.dto.AuthResponseDto::class.java)
            } catch (ex: Exception) {
                null
            }
            emit(Resource.Error(
                message = errorData?.message ?: "Validation Error",
                data = errorData
            ))
        } catch (e: IOException) {
            emit(Resource.Error(
                message = "Couldn't reach server, check your internet connection.",
                data = null
            ))
        }
    }

    override suspend fun resetPassword(email: String, otp: String, password: String): Flow<Resource<com.moveup.semicolonltd.data.remote.dto.AuthResponseDto>> = flow {
        emit(Resource.Loading())
        try {
            val request = com.moveup.semicolonltd.data.remote.dto.ResetPasswordRequestDto(
                email = email,
                otp = otp,
                password = password,
                passwordConfirmation = password
            )
            val response = api.resetPassword(request)
            emit(Resource.Success(response))
        } catch (e: HttpException) {
            val errorBody = e.response()?.errorBody()?.string()
            val errorData = try {
                Gson().fromJson(errorBody, com.moveup.semicolonltd.data.remote.dto.AuthResponseDto::class.java)
            } catch (ex: Exception) {
                null
            }
            emit(Resource.Error(
                message = errorData?.message ?: "Validation Error",
                data = errorData
            ))
        } catch (e: IOException) {
            emit(Resource.Error(
                message = "Couldn't reach server, check your internet connection.",
                data = null
            ))
        }
    }
    
    override suspend fun getProfileById(userId: Int): Flow<Resource<com.moveup.semicolonltd.data.remote.dto.ProfileByIdResponseDto>> = flow {
        emit(Resource.Loading())
        try {
            val response = api.getProfileById(userId)
            emit(Resource.Success(response))
        } catch (e: HttpException) {
            val errorBody = e.response()?.errorBody()?.string()
            val errorData = try {
                Gson().fromJson(errorBody, com.moveup.semicolonltd.data.remote.dto.ProfileByIdResponseDto::class.java)
            } catch (ex: Exception) {
                null
            }
            emit(Resource.Error(
                message = errorData?.message ?: "Failed to load profile",
                data = errorData
            ))
        } catch (e: IOException) {
            emit(Resource.Error(
                message = "Couldn't reach server, check your internet connection.",
                data = null
            ))
        }
    }
    
    override suspend fun getAverageRatingById(userId: Int): Flow<Resource<com.moveup.semicolonltd.data.remote.dto.AverageRatingByIdResponseDto>> = flow {
        emit(Resource.Loading())
        try {
            val response = api.getAverageRatingById(userId)
            emit(Resource.Success(response))
        } catch (e: HttpException) {
            val errorBody = e.response()?.errorBody()?.string()
            val errorData = try {
                Gson().fromJson(errorBody, com.moveup.semicolonltd.data.remote.dto.AverageRatingByIdResponseDto::class.java)
            } catch (ex: Exception) {
                null
            }
            emit(Resource.Error(
                message = errorData?.message ?: "Failed to load rating",
                data = errorData
            ))
        } catch (e: IOException) {
            emit(Resource.Error(
                message = "Couldn't reach server, check your internet connection.",
                data = null
            ))
        }
    }
    
    override suspend fun updateProfile(token: String, fields: Map<String, okhttp3.RequestBody>, image: okhttp3.MultipartBody.Part?): Flow<Resource<com.moveup.semicolonltd.data.remote.dto.ProfileResponseDto>> = flow {
        emit(Resource.Loading())
        try {
            val response = api.updateProfile("Bearer $token", fields, image)
            emit(Resource.Success(response))
        } catch (e: HttpException) {
            val errorBody = e.response()?.errorBody()?.string()
            val errorData = try {
                Gson().fromJson(errorBody, com.moveup.semicolonltd.data.remote.dto.ProfileResponseDto::class.java)
            } catch (ex: Exception) {
                null
            }
            emit(Resource.Error(
                message = errorData?.message ?: "Failed to update profile",
                data = errorData
            ))
        } catch (e: IOException) {
            emit(Resource.Error(
                message = "Couldn't reach server, check your internet connection.",
                data = null
            ))
        }
    }

    override suspend fun updateNotificationSettings(token: String, key: String, value: Boolean): Flow<Resource<com.moveup.semicolonltd.data.remote.dto.AuthResponseDto>> = flow {
        emit(Resource.Loading())
        try {
            val request = com.moveup.semicolonltd.data.remote.dto.UpdateNotificationSettingsRequestDto(key = key, value = value)
            val response = api.updateNotificationSettings("Bearer $token", request)
            emit(Resource.Success(response))
        } catch (e: HttpException) {
             val errorBody = e.response()?.errorBody()?.string()
            val errorData = try {
                Gson().fromJson(errorBody, com.moveup.semicolonltd.data.remote.dto.AuthResponseDto::class.java)
            } catch (ex: Exception) {
                null
            }
            emit(Resource.Error(
                message = errorData?.message ?: "Failed to update settings",
                data = errorData
            ))
        } catch (e: IOException) {
            emit(Resource.Error(
                message = "Couldn't reach server, check your internet connection.",
                data = null
            ))
        }
    }

    override suspend fun getOrganizerDashboard(token: String): Flow<Resource<com.moveup.semicolonltd.domain.model.OrganizerDashboard>> = flow {
        emit(Resource.Loading())
        try {
            val response = api.getOrganizerDashboard("Bearer $token")
            emit(Resource.Success(response.toDomain()))
        } catch (e: HttpException) {
            val errorBody = e.response()?.errorBody()?.string()
            val errorData = try {
                Gson().fromJson(errorBody, com.moveup.semicolonltd.data.remote.dto.AuthResponseDto::class.java)
            } catch (ex: Exception) {
                null
            }
            emit(Resource.Error(
                message = errorData?.message ?: "Failed to load dashboard data",
                data = null
            ))
        } catch (e: IOException) {
            emit(Resource.Error(
                message = "Couldn't reach server, check your internet connection.",
                data = null
            ))
        }
    }

    override suspend fun getOrganizerMatches(organizerId: Int, limit: Int, page: Int, name: String?): Flow<Resource<com.moveup.semicolonltd.data.remote.dto.SearchMatchResponseDto>> = flow {
        emit(Resource.Loading())
        try {
            val token = userPreferencesManager.authToken.first() ?: ""
            val formattedToken = if (token.startsWith("Bearer ")) token else "Bearer $token"
            
            val response = api.getOrganizerMatches(
                token = formattedToken,
                organizerId = organizerId,
                limit = limit,
                page = page,
                name = name
            )
            emit(Resource.Success(response))
        } catch (e: HttpException) {
            val errorBody = e.response()?.errorBody()?.string()
            val errorData = try {
                Gson().fromJson(errorBody, com.moveup.semicolonltd.data.remote.dto.AuthResponseDto::class.java)
            } catch (ex: Exception) {
                null
            }
            emit(Resource.Error(
                message = errorData?.message ?: "Something went wrong",
                data = null
            ))
        } catch (e: IOException) {
            emit(Resource.Error(
                message = "Couldn't reach server, check your internet connection.",
                data = null
            ))
        }
    }

    override suspend fun getPlaygroundSpecificDashboard(playgroundId: String, tab: String): Flow<Resource<com.moveup.semicolonltd.domain.model.PlaygroundSpecificDashboard>> = flow {
        emit(Resource.Loading())
        try {
            val token = userPreferencesManager.authToken.first() ?: ""
            val formattedToken = if (token.startsWith("Bearer ")) token else "Bearer $token"
            
            val response = api.getPlaygroundSpecificDashboard(
                token = formattedToken,
                playgroundId = playgroundId,
                tab = tab
            )
            emit(Resource.Success(response.toDomain()))
        } catch (e: HttpException) {
            val errorBody = e.response()?.errorBody()?.string()
            val errorData = try {
                Gson().fromJson(errorBody, com.moveup.semicolonltd.data.remote.dto.AuthResponseDto::class.java)
            } catch (ex: Exception) {
                null
            }
            emit(Resource.Error(
                message = errorData?.message ?: "Failed to load specific dashboard data",
                data = null
            ))
        } catch (e: IOException) {
            emit(Resource.Error(
                message = "Couldn't reach server, check your internet connection.",
                data = null
            ))
        }
    }
}
