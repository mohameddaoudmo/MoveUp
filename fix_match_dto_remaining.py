import re

file_path = r"c:\Users\dell\AndroidStudioProjects\MoveUp\app\src\commonMain\kotlin\com\moveup\semicolonltd\data\remote\dto\MatchDto.kt"

with open(file_path, "r", encoding="utf-8") as f:
    content = f.read()

# Replace remaining Any? with JsonElement?
content = content.replace("val playersPerSide: Any?", "val playersPerSide: JsonElement?")
content = content.replace("val latitude: Any?", "val latitude: JsonElement?")
content = content.replace("val longitude: Any?", "val longitude: JsonElement?")

# Fix mapping in toDomain for playersPerSide
old_players_per_side = """        playersPerSide = try {
            when (val v = playersPerSide) {
                is Number -> v.toInt()
                is String -> v.toIntOrNull() ?: 0
                else -> 0
            }
        } catch (e: Exception) { 0 },"""

new_players_per_side = """        playersPerSide = playersPerSide?.let {
            if (it is kotlinx.serialization.json.JsonPrimitive) it.content.toIntOrNull() ?: 0
            else 0
        } ?: 0,"""

content = content.replace(old_players_per_side, new_players_per_side)

# Fix isActive mapping in MatchDto.toDomain()
old_is_active = """        isActive = when (status) {
            is Boolean -> status
            is String -> status.lowercase() == "active" || status.lowercase() == "true"
            is Number -> status.toInt() == 1
            else -> true // default to active if unknown
        }"""
new_is_active = """        isActive = status?.let {
            if (it is kotlinx.serialization.json.JsonPrimitive) {
                it.content.lowercase() == "active" || it.content.lowercase() == "true" || it.content == "1"
            } else true
        } ?: true"""

content = content.replace(old_is_active, new_is_active)

# Fix averageRating in PlaygroundDto.toDomain()
old_playground_rating = """        averageRating = try {
            when (averageRating) {
                is Number -> averageRating.toDouble()
                is String -> averageRating.toDoubleOrNull() ?: 0.0
                else -> 0.0
            }
        } catch (e: Exception) { 0.0 },"""
new_playground_rating = """        averageRating = averageRating?.let {
            if (it is kotlinx.serialization.json.JsonPrimitive) it.content.toDoubleOrNull() ?: 0.0
            else 0.0
        } ?: 0.0,"""

content = content.replace(old_playground_rating, new_playground_rating)

# Fix averageRating in OrganizerDto.toDomain()
old_organizer_rating = """        averageRating = try {
            when (averageRating) {
                is Number -> averageRating.toDouble()
                is String -> averageRating.toDoubleOrNull() ?: 0.0
                else -> 0.0
            }
        } catch (e: Exception) { 0.0 }"""
new_organizer_rating = """        averageRating = averageRating?.let {
            if (it is kotlinx.serialization.json.JsonPrimitive) it.content.toDoubleOrNull() ?: 0.0
            else 0.0
        } ?: 0.0"""

content = content.replace(old_organizer_rating, new_organizer_rating)

# Fix averageRating in PlayerDto.toDomain()
old_player_rating = """        averageRating = try {
            when (averageRating) {
                is Number -> averageRating.toDouble()
                is String -> averageRating.toDoubleOrNull() ?: 0.0
                else -> 0.0
            }
        } catch (e: Exception) { 0.0 }"""
new_player_rating = """        averageRating = averageRating?.let {
            if (it is kotlinx.serialization.json.JsonPrimitive) it.content.toDoubleOrNull() ?: 0.0
            else 0.0
        } ?: 0.0"""

content = content.replace(old_player_rating, new_player_rating)

with open(file_path, "w", encoding="utf-8") as f:
    f.write(content)
