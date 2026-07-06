import os
import re

sus = r'c:\Users\dell\AndroidStudioProjects\MoveUp\app\src\commonMain\kotlin\com\moveup\semicolonltd\presentation\auth\SignUpScreen.kt'
with open(sus, 'r', encoding='utf-8') as f:
    lines = f.readlines()

new_lines = []
skip = False
for i, line in enumerate(lines):
    if 'imageError: String? = null' in line:
        new_lines.append(line)
        new_lines.append(') {\n')
        skip = True
        continue
    
    if skip and 'Column(horizontalAlignment = Alignment.CenterHorizontally' in line:
        skip = False
    
    if skip:
        continue
        
    if '"" = imageUri,' in line:
        new_lines.append(line.replace('"" = imageUri,', 'initialImageBytes = imageBytes,'))
        continue
        
    new_lines.append(line)

with open(sus, 'w', encoding='utf-8') as f:
    f.writelines(new_lines)
