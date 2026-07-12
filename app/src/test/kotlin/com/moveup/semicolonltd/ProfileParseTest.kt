package com.moveup.semicolonltd

import com.moveup.semicolonltd.data.remote.dto.ProfileResponseDto
import kotlinx.serialization.json.Json
import org.junit.Test

class ProfileParseTest {
    @Test
    fun testParse() {
        val jsonString = """{"status":200,"message":"Loaded Successfully","data":{"user":{"id":20,"FirstName":"mohameed","LastName":"tahaauz","NickName":"motahaa","email":"mohamedtech903@gmail.com","phone":"123456789","Date_Of_Birth":"2007-12-04","image":"https://move-up.gostcode.com/public/storage/546/profile_1776548661086.jpg","status":true,"gender":"male","balance":"0.00","currency":"GBP","self_Ranking":"3","longitude":"0.00000000","Nationality":"EG","latitude":"0.00000000","notification_settings":{"Toggle":true},"Bio":"test","Games_Played":3,"reliability_score":98,"stripeconnect_account_status":"incomplete","average_rating":"0","category":{"id":3,"name":"Football","media":[{"id":396,"url":"https://move-up.gostcode.com/public/storage/396/Soccer-Ball-(1).png","type":"image","collection":"image"}],"description":"Football  The world’s most popular team sport","status":true,"created_at":"2025-11-27T07:59:35.000000Z","updated_at":"2025-12-29T11:53:27.000000Z"},"location":{"id":2,"name":"Defender"},"role":{"id":2,"name":"player"}}}}"""
        val json = Json { ignoreUnknownKeys = true; isLenient = true }
        val parsed = json.decodeFromString<ProfileResponseDto>(jsonString)
        println("PARSED: $parsed")
    }
}
