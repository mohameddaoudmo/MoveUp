import os
import re

base_dir = r'c:\Users\dell\AndroidStudioProjects\MoveUp\app\src\commonMain\kotlin\com\moveup\semicolonltd\presentation'
pps = os.path.join(base_dir, 'profile', 'PlayerProfileScreen.kt')
with open(pps, 'r', encoding='utf-8') as f:
    content = f.read()

content = content.replace('AsyncImage(model = userProfileImage, contentDescription = "Profile", contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())', 'AsyncImage(model = "https://flagcdn.com/${nationality.lowercase()}.svg", contentDescription = "Nationality Flag", modifier = Modifier.width(36.dp).height(24.dp).padding(top = 4.dp))')

with open(pps, 'w', encoding='utf-8') as f:
    f.write(content)

# Fix LocalPlatformContext
for root, _, files in os.walk(base_dir):
    for file in files:
        if file.endswith('.kt'):
            path = os.path.join(root, file)
            with open(path, 'r', encoding='utf-8') as f:
                c = f.read()
            
            # Simple replace to remove ImageRequest.Builder wrap if it ends with .build()
            # This regex captures the url inside .data(...)
            new_c = re.sub(r'coil3\.request\.ImageRequest\.Builder\([^\)]+\)\s*\n?\s*\.data\(([^)]+)\)\s*\n?\s*\.build\(\)', r'\1', c)
            new_c = re.sub(r'ImageRequest\.Builder\([^\)]+\)\s*\n?\s*\.data\(([^)]+)\)\s*\n?\s*\.build\(\)', r'\1', new_c)
            
            # Also handle if they have .crossfade(true)
            new_c = re.sub(r'coil3\.request\.ImageRequest\.Builder\([^\)]+\)\s*\n?\s*\.data\(([^)]+)\)[\s\S]*?\.build\(\)', r'\1', new_c)
            new_c = re.sub(r'ImageRequest\.Builder\([^\)]+\)\s*\n?\s*\.data\(([^)]+)\)[\s\S]*?\.build\(\)', r'\1', new_c)
            
            if new_c != c:
                with open(path, 'w', encoding='utf-8') as f:
                    f.write(new_c)
                print(f'Fixed {path}')
