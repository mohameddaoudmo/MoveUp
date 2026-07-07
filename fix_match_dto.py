import re

file_path = r"c:\Users\dell\AndroidStudioProjects\MoveUp\app\src\commonMain\kotlin\com\moveup\semicolonltd\data\remote\dto\MatchDto.kt"

with open(file_path, "r", encoding="utf-8") as f:
    content = f.read()

# Add JsonElement import if not present
if "import kotlinx.serialization.json.JsonElement" not in content:
    content = content.replace("import kotlinx.serialization.Serializable", "import kotlinx.serialization.Serializable\nimport kotlinx.serialization.json.JsonElement\nimport kotlinx.serialization.json.JsonPrimitive")

# Replace Any? with JsonElement?
content = content.replace("val paidOnline: Any?", "val paidOnline: JsonElement?")
content = content.replace("val refund: Any?", "val refund: JsonElement?")
content = content.replace("val siteId: Any?", "val siteId: JsonElement?")
content = content.replace("val status: Any?", "val status: JsonElement?")
content = content.replace("val averageRating: Any?", "val averageRating: JsonElement?")
content = content.replace("val rating: Any?", "val rating: JsonElement?")

# Fix paidOnline in toDomain
old_paid_online = """        paidOnline = when (paidOnline) {
            is Boolean -> paidOnline
            is Number -> paidOnline.toInt() == 1
            is String -> paidOnline.lowercase() == "true" || paidOnline == "1"
            else -> true // default
        },"""

new_paid_online = """        paidOnline = paidOnline?.let {
            if (it is JsonPrimitive) {
                it.content.lowercase() == "true" || it.content == "1"
            } else true
        } ?: true,"""

content = content.replace(old_paid_online, new_paid_online)

# Fix refund in toDomain
old_refund = """        refund = when (refund) {
            is Boolean -> refund
            is Number -> refund.toInt() == 1
            is String -> refund.lowercase() == "true" || refund == "1"
            else -> false // default
        },"""

new_refund = """        refund = refund?.let {
            if (it is JsonPrimitive) {
                it.content.lowercase() == "true" || it.content == "1"
            } else false
        } ?: false,"""

content = content.replace(old_refund, new_refund)

# Fix siteId in toDomain
old_site_id = """        siteId = try {
            when (val v = siteId) {
                is Number -> v.toInt()
                is String -> v.toIntOrNull() ?: 0
                else -> 0
            }
        } catch (e: Exception) { 0 },"""

new_site_id = """        siteId = siteId?.let {
            if (it is JsonPrimitive) it.content.toIntOrNull() ?: 0
            else 0
        } ?: 0,"""

content = content.replace(old_site_id, new_site_id)

# Fix status in toDomain
old_status = """        status = when (status) {
            is String -> status
            is Boolean -> if (status) "active" else "inactive"
            else -> "active"
        },"""

new_status = """        status = status?.let {
            if (it is JsonPrimitive) {
                if (it.content == "true") "active" else if (it.content == "false") "inactive" else it.content
            } else "active"
        } ?: "active","""

content = content.replace(old_status, new_status)

# Fix rating in toDomain
old_rating = """        rating = try {
            when (val r = rating) {
                is Number -> r.toDouble()
                is String -> r.toDoubleOrNull() ?: 0.0
                else -> 0.0
            }
        } catch (e: Exception) { 0.0 }"""

new_rating = """        rating = rating?.let {
            if (it is JsonPrimitive) it.content.toDoubleOrNull() ?: 0.0
            else 0.0
        } ?: 0.0"""

content = content.replace(old_rating, new_rating)


with open(file_path, "w", encoding="utf-8") as f:
    f.write(content)
