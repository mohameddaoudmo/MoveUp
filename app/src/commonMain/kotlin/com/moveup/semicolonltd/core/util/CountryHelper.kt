package com.moveup.semicolonltd.core.util

data class Country(
    val name: String,
    val code: String,
    val flag: String,
    val dialCode: String
)

object CountryHelper {
    fun getCountries(): List<Country> {
        val countries = ArrayList<Country>()
        for ((code, dialCode) in countryDialCodes) {
            val upperCode = code.uppercase()
            val name = countryNames[upperCode] ?: continue
            val flag = getFlagEmoji(upperCode)
            countries.add(Country(name, upperCode, flag, dialCode))
        }
        return countries.sortedBy { it.name }
    }

    private fun getFlagEmoji(countryCode: String): String {
        val codeUpper = countryCode.uppercase()
        if (codeUpper.length != 2) return "🏳"
        val firstChar = codeUpper[0].code - 65 + 0x1F1E6
        val secondChar = codeUpper[1].code - 65 + 0x1F1E6
        
        fun codePointToSurrogatePair(cp: Int): CharArray {
            val offset = cp - 0x10000
            val high = (offset ushr 10) + 0xD800
            val low = (offset and 0x3FF) + 0xDC00
            return charArrayOf(high.toChar(), low.toChar())
        }
        
        val firstSurrogates = codePointToSurrogatePair(firstChar)
        val secondSurrogates = codePointToSurrogatePair(secondChar)
        return "" + firstSurrogates[0] + firstSurrogates[1] + secondSurrogates[0] + secondSurrogates[1]
    }

    private val countryNames = mapOf(
        "AW" to "Aruba", "AF" to "Afghanistan", "AO" to "Angola", "AI" to "Anguilla", "AX" to "Åland Islands", 
        "AL" to "Albania", "AD" to "Andorra", "AE" to "United Arab Emirates", "AR" to "Argentina", "AM" to "Armenia", 
        "AS" to "American Samoa", "AQ" to "Antarctica", "TF" to "French Southern and Antarctic Lands", "AG" to "Antigua and Barbuda", 
        "AU" to "Australia", "AT" to "Austria", "AZ" to "Azerbaijan", "BI" to "Burundi", "BE" to "Belgium", 
        "BJ" to "Benin", "BF" to "Burkina Faso", "BD" to "Bangladesh", "BG" to "Bulgaria", "BH" to "Bahrain", 
        "BS" to "Bahamas", "BA" to "Bosnia and Herzegovina", "BL" to "Saint Barthélemy", "SH" to "Saint Helena, Ascension and Tristan da Cunha", 
        "BY" to "Belarus", "BZ" to "Belize", "BM" to "Bermuda", "BO" to "Bolivia", "BQ" to "Caribbean Netherlands", 
        "BR" to "Brazil", "BB" to "Barbados", "BN" to "Brunei", "BT" to "Bhutan", "BV" to "Bouvet Island", 
        "BW" to "Botswana", "CF" to "Central African Republic", "CA" to "Canada", "CC" to "Cocos (Keeling) Islands", 
        "CH" to "Switzerland", "CL" to "Chile", "CN" to "China", "CI" to "Ivory Coast", "CM" to "Cameroon", 
        "CD" to "DR Congo", "CG" to "Congo", "CK" to "Cook Islands", "CO" to "Colombia", "KM" to "Comoros", 
        "CV" to "Cape Verde", "CR" to "Costa Rica", "CU" to "Cuba", "CW" to "Curaçao", "CX" to "Christmas Island", 
        "KY" to "Cayman Islands", "CY" to "Cyprus", "CZ" to "Czechia", "DE" to "Germany", "DJ" to "Djibouti", 
        "DM" to "Dominica", "DK" to "Denmark", "DO" to "Dominican Republic", "DZ" to "Algeria", "EC" to "Ecuador", 
        "EG" to "Egypt", "ER" to "Eritrea", "EH" to "Western Sahara", "ES" to "Spain", "EE" to "Estonia", 
        "ET" to "Ethiopia", "FI" to "Finland", "FJ" to "Fiji", "FK" to "Falkland Islands", "FR" to "France", 
        "FO" to "Faroe Islands", "FM" to "Micronesia", "GA" to "Gabon", "GB" to "United Kingdom", "GE" to "Georgia", 
        "GG" to "Guernsey", "GH" to "Ghana", "GI" to "Gibraltar", "GN" to "Guinea", "GP" to "Guadeloupe", 
        "GM" to "Gambia", "GW" to "Guinea-Bissau", "GQ" to "Equatorial Guinea", "GR" to "Greece", "GD" to "Grenada", 
        "GL" to "Greenland", "GT" to "Guatemala", "GF" to "French Guiana", "GU" to "Guam", "GY" to "Guyana", 
        "HK" to "Hong Kong", "HM" to "Heard Island and McDonald Islands", "HN" to "Honduras", "HR" to "Croatia", 
        "HT" to "Haiti", "HU" to "Hungary", "ID" to "Indonesia", "IM" to "Isle of Man", "IN" to "India", 
        "IO" to "British Indian Ocean Territory", "IE" to "Ireland", "IR" to "Iran", "IQ" to "Iraq", 
        "IS" to "Iceland", "IL" to "Israel", "IT" to "Italy", "JM" to "Jamaica", "JE" to "Jersey", 
        "JO" to "Jordan", "JP" to "Japan", "KZ" to "Kazakhstan", "KE" to "Kenya", "KG" to "Kyrgyzstan", 
        "KH" to "Cambodia", "KI" to "Kiribati", "KN" to "Saint Kitts and Nevis", "KR" to "South Korea", 
        "XK" to "Kosovo", "KW" to "Kuwait", "LA" to "Laos", "LB" to "Lebanon", "LR" to "Liberia", 
        "LY" to "Libya", "LC" to "Saint Lucia", "LI" to "Liechtenstein", "LK" to "Sri Lanka", "LS" to "Lesotho", 
        "LT" to "Lithuania", "LU" to "Luxembourg", "LV" to "Latvia", "MO" to "Macau", "MF" to "Saint Martin", 
        "MA" to "Morocco", "MC" to "Monaco", "MD" to "Moldova", "MG" to "Madagascar", "MV" to "Maldives", 
        "MX" to "Mexico", "MH" to "Marshall Islands", "MK" to "North Macedonia", "ML" to "Mali", 
        "MT" to "Malta", "MM" to "Myanmar", "ME" to "Montenegro", "MN" to "Mongolia", "MP" to "Northern Mariana Islands", 
        "MZ" to "Mozambique", "MR" to "Mauritania", "MS" to "Montserrat", "MQ" to "Martinique", "MU" to "Mauritius", 
        "MW" to "Malawi", "MY" to "Malaysia", "YT" to "Mayotte", "NA" to "Namibia", "NC" to "New Caledonia", 
        "NE" to "Niger", "NF" to "Norfolk Island", "NG" to "Nigeria", "NI" to "Nicaragua", "NU" to "Niue", 
        "NL" to "Netherlands", "NO" to "Norway", "NP" to "Nepal", "NR" to "Nauru", "NZ" to "New Zealand", 
        "OM" to "Oman", "PK" to "Pakistan", "PA" to "Panama", "PN" to "Pitcairn Islands", "PE" to "Peru", 
        "PH" to "Philippines", "PW" to "Palau", "PG" to "Papua New Guinea", "PL" to "Poland", "PR" to "Puerto Rico", 
        "KP" to "North Korea", "PT" to "Portugal", "PY" to "Paraguay", "PS" to "Palestine", "PF" to "French Polynesia", 
        "QA" to "Qatar", "RE" to "Réunion", "RO" to "Romania", "RU" to "Russia", "RW" to "Rwanda", 
        "SA" to "Saudi Arabia", "SD" to "Sudan", "SN" to "Senegal", "SG" to "Singapore", "GS" to "South Georgia", 
        "SJ" to "Svalbard and Jan Mayen", "SB" to "Solomon Islands", "SL" to "Sierra Leone", "SV" to "El Salvador", 
        "SM" to "San Marino", "SO" to "Somalia", "PM" to "Saint Pierre and Miquelon", "RS" to "Serbia", 
        "SS" to "South Sudan", "ST" to "São Tomé and Príncipe", "SR" to "Suriname", "SK" to "Slovakia", 
        "SI" to "Slovenia", "SE" to "Sweden", "SZ" to "Eswatini", "SX" to "Sint Maarten", "SC" to "Seychelles", 
        "SY" to "Syria", "TC" to "Turks and Caicos Islands", "TD" to "Chad", "TG" to "Togo", "TH" to "Thailand", 
        "TJ" to "Tajikistan", "TK" to "Tokelau", "TM" to "Turkmenistan", "TL" to "Timor-Leste", "TO" to "Tonga", 
        "TT" to "Trinidad and Tobago", "TN" to "Tunisia", "TR" to "Türkiye", "TV" to "Tuvalu", "TW" to "Taiwan", 
        "TZ" to "Tanzania", "UG" to "Uganda", "UA" to "Ukraine", "UM" to "United States Minor Outlying Islands", 
        "UY" to "Uruguay", "US" to "United States", "UZ" to "Uzbekistan", "VA" to "Vatican City", 
        "VC" to "Saint Vincent and the Grenadines", "VE" to "Venezuela", "VG" to "British Virgin Islands", 
        "VI" to "United States Virgin Islands", "VN" to "Vietnam", "VU" to "Vanuatu", "WF" to "Wallis and Futuna", 
        "WS" to "Samoa", "YE" to "Yemen", "ZA" to "South Africa", "ZM" to "Zambia", "ZW" to "Zimbabwe"
    )

    private val countryDialCodes = mapOf(
        "AF" to "+93", "AL" to "+355", "DZ" to "+213", "AS" to "+1", "AD" to "+376",
        "AO" to "+244", "AI" to "+1", "AQ" to "+672", "AG" to "+1", "AR" to "+54",
        "AM" to "+374", "AW" to "+297", "AU" to "+61", "AT" to "+43", "AZ" to "+994",
        "BS" to "+1", "BH" to "+973", "BD" to "+880", "BB" to "+1", "BY" to "+375",
        "BE" to "+32", "BZ" to "+501", "BJ" to "+229", "BM" to "+1", "BT" to "+975",
        "BO" to "+591", "BA" to "+387", "BW" to "+267", "BR" to "+55", "IO" to "+246",
        "VG" to "+1", "BN" to "+673", "BG" to "+359", "BF" to "+226", "BI" to "+257",
        "KH" to "+855", "CM" to "+237", "CA" to "+1", "CV" to "+238", "KY" to "+1",
        "CF" to "+236", "TD" to "+235", "CL" to "+56", "CN" to "+86", "CX" to "+61",
        "CC" to "+61", "CO" to "+57", "KM" to "+269", "CK" to "+682", "CR" to "+506",
        "HR" to "+385", "CU" to "+53", "CW" to "+599", "CY" to "+357", "CZ" to "+420",
        "CD" to "+243", "DK" to "+45", "DJ" to "+253", "DM" to "+1", "DO" to "+1",
        "TL" to "+670", "EC" to "+593", "EG" to "+20", "SV" to "+503", "GQ" to "+240",
        "ER" to "+291", "EE" to "+372", "ET" to "+251", "FK" to "+500", "FO" to "+298",
        "FJ" to "+679", "FI" to "+358", "FR" to "+33", "PF" to "+689", "GA" to "+241",
        "GM" to "+220", "GE" to "+995", "DE" to "+49", "GH" to "+233", "GI" to "+350",
        "GR" to "+30", "GL" to "+299", "GD" to "+1", "GU" to "+1", "GT" to "+502",
        "GG" to "+44", "GN" to "+224", "GW" to "+245", "GY" to "+592", "HT" to "+509",
        "HN" to "+504", "HK" to "+852", "HU" to "+36", "IS" to "+354", "IN" to "+91",
        "ID" to "+62", "IR" to "+98", "IQ" to "+964", "IE" to "+353", "IM" to "+44",
        "IL" to "+972", "IT" to "+39", "CI" to "+225", "JM" to "+1", "JP" to "+81",
        "JE" to "+44", "JO" to "+962", "KZ" to "+7", "KE" to "+254", "KI" to "+686",
        "XK" to "+383", "KW" to "+965", "KG" to "+996", "LA" to "+856", "LV" to "+371",
        "LB" to "+961", "LS" to "+266", "LR" to "+231", "LY" to "+218", "LI" to "+423",
        "LT" to "+370", "LU" to "+352", "MO" to "+853", "MK" to "+389", "MG" to "+261",
        "MW" to "+265", "MY" to "+60", "MV" to "+960", "ML" to "+223", "MT" to "+356",
        "MH" to "+692", "MR" to "+222", "MU" to "+230", "YT" to "+262", "MX" to "+52",
        "FM" to "+691", "MD" to "+373", "MC" to "+377", "MN" to "+976", "ME" to "+382",
        "MS" to "+1", "MA" to "+212", "MZ" to "+258", "MM" to "+95", "NA" to "+264",
        "NR" to "+674", "NP" to "+977", "NL" to "+31", "AN" to "+599", "NC" to "+687",
        "NZ" to "+64", "NI" to "+505", "NE" to "+227", "NG" to "+234", "NU" to "+683",
        "KP" to "+850", "MP" to "+1", "NO" to "+47", "OM" to "+968", "PK" to "+92",
        "PW" to "+680", "PS" to "+970", "PA" to "+507", "PG" to "+675", "PY" to "+595",
        "PE" to "+51", "PH" to "+63", "PN" to "+64", "PL" to "+48", "PT" to "+351",
        "PR" to "+1", "QA" to "+974", "CG" to "+242", "RE" to "+262", "RO" to "+40",
        "RU" to "+7", "RW" to "+250", "BL" to "+590", "SH" to "+290", "KN" to "+1",
        "LC" to "+1", "MF" to "+590", "PM" to "+508", "VC" to "+1", "WS" to "+685",
        "SM" to "+378", "ST" to "+239", "SA" to "+966", "SN" to "+221", "RS" to "+381",
        "SC" to "+248", "SL" to "+232", "SG" to "+65", "SX" to "+1", "SK" to "+421",
        "SI" to "+386", "SB" to "+677", "SO" to "+252", "ZA" to "+27", "KR" to "+82",
        "SS" to "+211", "ES" to "+34", "LK" to "+94", "SD" to "+249", "SR" to "+597",
        "SJ" to "+47", "SZ" to "+268", "SE" to "+46", "CH" to "+41", "SY" to "+963",
        "TW" to "+886", "TJ" to "+992", "TZ" to "+255", "TH" to "+66", "TG" to "+228",
        "TK" to "+690", "TO" to "+676", "TT" to "+1", "TN" to "+216", "TR" to "+90",
        "TM" to "+993", "TC" to "+1", "TV" to "+688", "VI" to "+1", "UG" to "+256",
        "UA" to "+380", "AE" to "+971", "GB" to "+44", "US" to "+1", "UY" to "+598",
        "UZ" to "+998", "VU" to "+678", "VA" to "+379", "VE" to "+58", "VN" to "+84",
        "WF" to "+681", "YE" to "+967", "ZM" to "+260", "ZW" to "+263"
    )
}
