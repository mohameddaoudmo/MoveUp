import os
import re

base_dir = r'c:\Users\dell\AndroidStudioProjects\MoveUp\app\src\commonMain\kotlin\com\moveup\semicolonltd\presentation'

# PendingVerificationScreen.kt
pvs = os.path.join(base_dir, 'auth', 'PendingVerificationScreen.kt')
with open(pvs, 'r', encoding='utf-8') as f:
    content = f.read()

content = re.sub(r'SideEffect \{[\s\S]*?\}', 'SideEffect {}', content)

with open(pvs, 'w', encoding='utf-8') as f:
    f.write(content)

# LoginViewModel.kt
lvm = os.path.join(base_dir, 'auth', 'LoginViewModel.kt')
with open(lvm, 'r', encoding='utf-8') as f:
    content = f.read()

content = content.replace(',\n    @ApplicationContext private val context: Context', '')
content = content.replace(',\n    @ApplicationContext val context: Context', '')
content = content.replace('import org.koin.android.annotation.KoinViewModel', 'import org.koin.core.annotation.KoinViewModel') # Fix KoinViewModel import if it is android specific?
# Actually Koin KSP supports `org.koin.core.annotation.KoinViewModel` but there is also `org.koin.android.annotation.KoinViewModel`. Wait, we removed hilt so KoinViewModel is correct? But maybe android-specific KoinViewModel is what KSP complains about. Let's just fix the context injection first.

# Also, does LoginViewModel still use `context` inside?
# Let's remove context usages from LoginViewModel.
content = re.sub(r'import android\.content\.Context\n', '', content)

with open(lvm, 'w', encoding='utf-8') as f:
    f.write(content)

# We should also check for `context.getString` inside LoginViewModel if there are any left.
