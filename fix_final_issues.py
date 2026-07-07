import re

files = [
    r"c:\Users\dell\AndroidStudioProjects\MoveUp\app\src\commonMain\kotlin\com\moveup\semicolonltd\data\remote\dto\AverageRatingResponseDto.kt",
    r"c:\Users\dell\AndroidStudioProjects\MoveUp\app\src\commonMain\kotlin\com\moveup\semicolonltd\data\remote\dto\ContactUsRequestDto.kt",
    r"c:\Users\dell\AndroidStudioProjects\MoveUp\app\src\commonMain\kotlin\com\moveup\semicolonltd\data\remote\dto\ContactUsResponseDto.kt"
]

for file_path in files:
    with open(file_path, "r", encoding="utf-8") as f:
        content = f.read()
    
    if "import kotlinx.serialization.Serializable" not in content:
        content = content.replace("@Serializable", "import kotlinx.serialization.Serializable\n\n@Serializable")
    
    with open(file_path, "w", encoding="utf-8") as f:
        f.write(content)

vm_path = r"c:\Users\dell\AndroidStudioProjects\MoveUp\app\src\commonMain\kotlin\com\moveup\semicolonltd\presentation\auth\NewPasswordViewModel.kt"
with open(vm_path, "r", encoding="utf-8") as f:
    content = f.read()

if "import kotlinx.serialization.json.JsonArray" not in content:
    content = content.replace("package com.moveup.semicolonltd.presentation.auth", "package com.moveup.semicolonltd.presentation.auth\n\nimport kotlinx.serialization.json.JsonArray\nimport kotlinx.serialization.json.JsonPrimitive\nimport kotlinx.serialization.json.jsonPrimitive")

old_password_errors = """                             if (passwordErrors is List<*> && passwordErrors.isNotEmpty()) {
                                 passwordErrorMsg = passwordErrors.firstOrNull()?.toString()
                             } else if (passwordErrors is String) {
                                 passwordErrorMsg = passwordErrors
                             }"""
new_password_errors = """                             if (passwordErrors is JsonArray && passwordErrors.isNotEmpty()) {
                                 passwordErrorMsg = passwordErrors[0].jsonPrimitive.content
                             } else if (passwordErrors is JsonPrimitive) {
                                 passwordErrorMsg = passwordErrors.content
                             }"""
content = content.replace(old_password_errors, new_password_errors)

old_first_error = """                                 if (firstError is List<*> && firstError.isNotEmpty()) {
                                     generalErrorMsg = firstError.firstOrNull()?.toString() ?: generalErrorMsg
                                 } else if (firstError is String) {
                                     generalErrorMsg = firstError
                                 }"""
new_first_error = """                                 if (firstError is JsonArray && firstError.isNotEmpty()) {
                                     generalErrorMsg = firstError[0].jsonPrimitive.content
                                 } else if (firstError is JsonPrimitive) {
                                     generalErrorMsg = firstError.content
                                 }"""
content = content.replace(old_first_error, new_first_error)

with open(vm_path, "w", encoding="utf-8") as f:
    f.write(content)
