import os
import re

svm = r'c:\Users\dell\AndroidStudioProjects\MoveUp\app\src\commonMain\kotlin\com\moveup\semicolonltd\presentation\auth\SignUpViewModel.kt'
with open(svm, 'r', encoding='utf-8') as f:
    content = f.read()

content = content.replace('imageString', 'imageUri')
content = content.replace('ImageString', 'ImageUri')

with open(svm, 'w', encoding='utf-8') as f:
    f.write(content)

sus = r'c:\Users\dell\AndroidStudioProjects\MoveUp\app\src\commonMain\kotlin\com\moveup\semicolonltd\presentation\auth\SignUpScreen.kt'
with open(sus, 'r', encoding='utf-8') as f:
    content = f.read()

content = content.replace('imageUri = imageUri', 'imageUri = imageUri ?: ""')

with open(sus, 'w', encoding='utf-8') as f:
    f.write(content)
