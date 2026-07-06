import re
import os

def fix_imports(path):
    with open(path, 'r', encoding='utf-8') as f:
        content = f.read()
    
    # Remove the first occurrence of the ambiguous imports
    content = content.replace('import com.moveup.semicolonltd.generated.resources.Res\n', '', 1)
    content = content.replace('import com.moveup.semicolonltd.generated.resources.*\n', '', 1)
    
    with open(path, 'w', encoding='utf-8') as f:
        f.write(content)

itc = r'c:\Users\dell\AndroidStudioProjects\MoveUp\app\src\commonMain\kotlin\com\moveup\semicolonltd\presentation\playground_details\components\InfoTabContent.kt'
rtc = r'c:\Users\dell\AndroidStudioProjects\MoveUp\app\src\commonMain\kotlin\com\moveup\semicolonltd\presentation\playground_details\components\ReviewsTabContent.kt'
fix_imports(itc)
fix_imports(rtc)

# Replace id= in InfoTabContent.kt
with open(itc, 'r', encoding='utf-8') as f:
    content = f.read()
content = content.replace('id = Res.', 'Res.')
with open(itc, 'w', encoding='utf-8') as f:
    f.write(content)

# Replace id= in ReviewsTabContent.kt
with open(rtc, 'r', encoding='utf-8') as f:
    content = f.read()
content = content.replace('id = Res.', 'Res.')
with open(rtc, 'w', encoding='utf-8') as f:
    f.write(content)

# Fix GoogleMap in InfoTabContent.kt
with open(itc, 'r', encoding='utf-8') as f:
    content = f.read()
content = re.sub(r'GoogleMap\([\s\S]*?\)\s*\{[\s\S]*?\}\n', 'Box(modifier = Modifier.fillMaxWidth().height(200.dp).background(Color.LightGray)) { Text("Map Placeholder", modifier = Modifier.align(Alignment.Center)) }\n', content)
# And remove GoogleMap imports
content = re.sub(r'import com\.google\.android\.gms\..*\n', '', content)
content = re.sub(r'import com\.google\.maps\.android\.compose\..*\n', '', content)

with open(itc, 'w', encoding='utf-8') as f:
    f.write(content)
