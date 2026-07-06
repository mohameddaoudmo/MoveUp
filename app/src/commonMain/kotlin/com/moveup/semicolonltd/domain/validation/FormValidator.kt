package com.moveup.semicolonltd.domain.validation

typealias Validator = (String) -> Boolean

val emailValidator: Validator = { it.contains("@") && it.contains(".") }
val requiredValidator: Validator = { it.isNotBlank() }
val passwordValidator: Validator = { it.length >= 8 }
fun minLengthValidator(length: Int): Validator = { it.length >= length }

data class FormField(
    val name: String,
    val value: String = "",
    val validator: Validator,
    val errorMessage: String? = null
) {
    fun isValid(): Boolean = validator(value)
}

// Extension function to wrap any validator and make it optional
fun Validator.optional(): Validator = { 
    it.isEmpty() || this(it) 
}
