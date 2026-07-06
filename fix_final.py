import os
import re

base_dir = r'c:\Users\dell\AndroidStudioProjects\MoveUp\app\src\commonMain\kotlin\com\moveup\semicolonltd\presentation'

def fix_file(path, replacements, regex_replacements=None):
    if not os.path.exists(path): return
    with open(path, 'r', encoding='utf-8') as f: content = f.read()
    for old, new in replacements.items(): content = content.replace(old, new)
    if regex_replacements:
        for pattern, new in regex_replacements.items(): content = re.sub(pattern, new, content, flags=re.DOTALL)
    with open(path, 'w', encoding='utf-8') as f: f.write(content)
    print(f'Fixed {path}')

# 1. CountryPickerBottomSheet.kt
cpbs = os.path.join(base_dir, 'auth', 'components', 'CountryPickerBottomSheet.kt')
fix_file(cpbs, {}, {
    r'coil3\.compose\.SubcomposeAsyncImage\([\s\S]*?error = \{[\s\S]*?\}\n\s*\)': 'AsyncImage(model = "https://flagcdn.com/${country.code.lowercase()}.svg", contentDescription = "${country.name} Flag", modifier = Modifier.size(40.dp).clip(androidx.compose.foundation.shape.CircleShape), contentScale = androidx.compose.ui.layout.ContentScale.Crop)'
})

# 2. PlayerHomeScreen.kt
phs = os.path.join(base_dir, 'home', 'PlayerHomeScreen.kt')
fix_file(phs, {}, {
    r'coil3\.compose\.SubcomposeAsyncImage\([\s\S]*?loading = \{[\s\S]*?\},[\s\S]*?error = \{[\s\S]*?\}\n\s*\)': 'AsyncImage(model = userProfileImage, contentDescription = "Profile", contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())',
    r'coil3\.compose\.SubcomposeAsyncImage\([\s\S]*?error = \{[\s\S]*?\}\n\s*\)': 'AsyncImage(model = userProfileImage, contentDescription = "Profile", contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())'
})

# 3. PlayerProfileEditScreen.kt
ppes = os.path.join(base_dir, 'profile', 'PlayerProfileEditScreen.kt')
fix_file(ppes, {}, {
    r'coil3\.compose\.SubcomposeAsyncImage\([\s\S]*?loading = \{[\s\S]*?\},[\s\S]*?error = \{[\s\S]*?\}\n\s*\)': 'AsyncImage(model = currentImageUrl, contentDescription = "Profile", contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())',
    r'import.*?maxkeppeker.*?\n': ''
})

# 4. PlayerProfileScreen.kt
pps = os.path.join(base_dir, 'profile', 'PlayerProfileScreen.kt')
fix_file(pps, {}, {
    r'coil3\.compose\.SubcomposeAsyncImage\([\s\S]*?loading = \{[\s\S]*?\},[\s\S]*?error = \{[\s\S]*?\}\n\s*\)': 'AsyncImage(model = userProfileImage, contentDescription = "Profile", contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())'
})

# 5. MapScreen.kt
ms = os.path.join(base_dir, 'map', 'MapScreen.kt')
fix_file(ms, {'getString(': 'stringResource('})

# 6. FilterSheets.kt
fs = os.path.join(base_dir, 'search', 'components', 'FilterSheets.kt')
fix_file(fs, {}, {
    r'price\s*=\s*priceRange\.endInclusive\.toString\(\)': ''
})

# 7. WithdrawScreen.kt
ws = os.path.join(base_dir, 'wallet', 'WithdrawScreen.kt')
fix_file(ws, {'Res.string.msgInsufficientBalance': 'Res.string.msg_insufficient_balance'})

