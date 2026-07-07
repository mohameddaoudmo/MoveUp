import re

file_path = r"c:\Users\dell\AndroidStudioProjects\MoveUp\app\src\commonMain\kotlin\com\moveup\semicolonltd\presentation\add_playground\AddPlaygroundScreen.kt"

with open(file_path, "r", encoding="utf-8") as f:
    content = f.read()

# Remove Android imports
content = re.sub(r'import android\.net\.Uri\n', '', content)
content = re.sub(r'import androidx\.activity\.compose\.rememberLauncherForActivityResult\n', '', content)
content = re.sub(r'import androidx\.activity\.result\.contract\.ActivityResultContracts\n', '', content)

with open(file_path, "w", encoding="utf-8") as f:
    f.write(content)
