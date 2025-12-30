package com.example.moveup.core.util

import java.util.Locale

data class Country(
    val name: String,
    val code: String,
    val flag: String
)

object CountryHelper {
    fun getCountries(): List<Country> {
        val isoCountryCodes = Locale.getISOCountries()
        val countries = ArrayList<Country>()
        
        for (code in isoCountryCodes) {
            val locale = Locale("", code)
            val name = locale.displayCountry
            val flag = getFlagEmoji(code)
            
            if (name.isNotEmpty()) {
                countries.add(Country(name, code, flag))
            }
        }
        
        return countries.sortedBy { it.name }
    }

    private fun getFlagEmoji(countryCode: String): String {
        val firstLetter = Character.codePointAt(countryCode, 0) - 0x41 + 0x1F1E6
        val secondLetter = Character.codePointAt(countryCode, 1) - 0x41 + 0x1F1E6
        return String(Character.toChars(firstLetter)) + String(Character.toChars(secondLetter))
    }
}
