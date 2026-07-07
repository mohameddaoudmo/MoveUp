import re

file_path = r"c:\Users\dell\AndroidStudioProjects\MoveUp\app\src\commonMain\kotlin\com\moveup\semicolonltd\presentation\add_playground\AddPlaygroundScreen.kt"

with open(file_path, "r", encoding="utf-8") as f:
    content = f.read()

# Replace Step4Media signature and body
old_signature = """@Composable
fun Step4Media(
    locationName: String,
    locationError: String?, // Added param
    mediaItems: List<MediaItem>,
    onAddImage: (Uri) -> Unit,
    onRemoveImage: (MediaItem) -> Unit,
    onNavigateToMap: (() -> Unit)?,
    notes: String,
    onNotesChange: (String) -> Unit
) {"""

new_signature = """@Composable
fun Step4Media(
    locationName: String,
    locationError: String?, // Added param
    mediaItems: List<MediaItem>,
    onAddImage: (ByteArray) -> Unit,
    onRemoveImage: (MediaItem) -> Unit,
    onNavigateToMap: (() -> Unit)?,
    notes: String,
    onNotesChange: (String) -> Unit
) {"""

content = content.replace(old_signature, new_signature)

# Replace the launcher code
old_launcher = """    val launcher = rememberLauncherForActivityResult(contract = ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let { onAddImage(it) }
    }"""

new_launcher = """    // TODO: Implement KMP Image Picker
    // val launcher = rememberLauncherForActivityResult..."""

content = content.replace(old_launcher, new_launcher)

# Replace launcher.launch
content = content.replace('onAddClick = { launcher.launch("image/*") }', 'onAddClick = { /* TODO: Launch KMP Image Picker */ }')

with open(file_path, "w", encoding="utf-8") as f:
    f.write(content)
