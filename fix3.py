import os
import re

svm = r'c:\Users\dell\AndroidStudioProjects\MoveUp\app\src\commonMain\kotlin\com\moveup\semicolonltd\presentation\auth\SignUpViewModel.kt'
with open(svm, 'r', encoding='utf-8') as f:
    content = f.read()

content = content.replace('fun updateImageUri(uri: String?) {\n        _imageUri.value = uri\n    }', 'fun updateImageBytes(bytes: ByteArray?) {\n        _imageBytes.value = bytes\n    }')

with open(svm, 'w', encoding='utf-8') as f:
    f.write(content)

sus = r'c:\Users\dell\AndroidStudioProjects\MoveUp\app\src\commonMain\kotlin\com\moveup\semicolonltd\presentation\auth\SignUpScreen.kt'
with open(sus, 'r', encoding='utf-8') as f:
    content = f.read()

content = content.replace('val imageUri by viewModel.imageUri.collectAsState()', 'val imageBytes by viewModel.imageBytes.collectAsState()')
content = content.replace('imageUri = imageUri ?: ""', '')
content = content.replace('val painter = if ("" != null) {\n            rememberAsyncImagePainter("")', 'val painter = if (imageBytes != null) {\n            rememberAsyncImagePainter(imageBytes)')

with open(sus, 'w', encoding='utf-8') as f:
    f.write(content)
