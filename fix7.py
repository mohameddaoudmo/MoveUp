import os
import re

sus = r'c:\Users\dell\AndroidStudioProjects\MoveUp\app\src\commonMain\kotlin\com\moveup\semicolonltd\presentation\auth\SignUpScreen.kt'
with open(sus, 'r', encoding='utf-8') as f:
    content = f.read()

content = content.replace('imageUri: ByteArray?,', 'imageBytes: ByteArray?,')
content = content.replace('val painter = if (imageBytes != null) {\n            rememberAsyncImagePainter(imageBytes)', 'val painter = if (initialImageBytes != null) {\n            rememberAsyncImagePainter(initialImageBytes)')

with open(sus, 'w', encoding='utf-8') as f:
    f.write(content)

pes = r'c:\Users\dell\AndroidStudioProjects\MoveUp\app\src\commonMain\kotlin\com\moveup\semicolonltd\presentation\profile\PlayerProfileEditScreen.kt'
with open(pes, 'r', encoding='utf-8') as f:
    content = f.read()

content = content.replace('Icons.Filled.ArrowBack', 'Icons.AutoMirrored.Filled.ArrowBack')
content = content.replace('import androidx.compose.material.icons.filled.ArrowBack', 'import androidx.compose.material.icons.automirrored.filled.ArrowBack')
content = content.replace('currentImageUrl = state.userProfileImage', 'userProfileImage = state.userProfileImage')

with open(pes, 'w', encoding='utf-8') as f:
    f.write(content)

