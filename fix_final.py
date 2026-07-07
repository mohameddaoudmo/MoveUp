import re
import os

file_path = r"c:\Users\dell\AndroidStudioProjects\MoveUp\app\src\commonMain\kotlin\com\moveup\semicolonltd\presentation\add_match\AddNewMatchScreen.kt"

with open(file_path, "r", encoding="utf-8") as f:
    content = f.read()

# Remove java.time imports
content = re.sub(r'import java\.time\..*\n', '', content)
# Remove maxkeppeler imports
content = re.sub(r'import com\.maxkeppeler\..*\n', '', content)
content = re.sub(r'import com\.maxkeppeker\..*\n', '', content)

# Also remove suspend function 'getString' usages and replace with stringResource
content = content.replace("getString(Res.string.action_cancel)", "stringResource(Res.string.action_cancel)")
content = content.replace("getString(Res.string.msg_fill_required)", "stringResource(Res.string.msg_fill_required)")
content = content.replace("getString(Res.string.msg_phone_invalid)", "stringResource(Res.string.msg_phone_invalid)")
content = content.replace("getString(Res.string.msg_select_date_time)", "stringResource(Res.string.msg_select_date_time)")

with open(file_path, "w", encoding="utf-8") as f:
    f.write(content)
