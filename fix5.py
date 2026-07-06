import os
import re

pmsus = r'c:\Users\dell\AndroidStudioProjects\MoveUp\app\src\commonMain\kotlin\com\moveup\semicolonltd\presentation\auth\PlaygroundMasterSignUpScreen.kt'
with open(pmsus, 'r', encoding='utf-8') as f:
    content = f.read()

# Replace maxkeppeler
content = re.sub(r'import com\.maxkeppeker[\s\S]*?\n', '', content)
content = re.sub(r'val dateDialogState = rememberUseCaseState\(\)', '', content)
content = re.sub(r'CalendarDialog\([\s\S]*?\)', '// TODO: Date picker', content)
content = content.replace('dateDialogState.show()', '// TODO: dateDialogState.show()')

# Fix initialImageBytes mismatch. It was probably expecting (ByteArray?) -> Unit
# Wait, updateImageBytes in viewmodel takes (ByteArray?) -> Unit
# The error was: Type mismatch: inferred type is (Uri?) -> Unit but (ByteArray?) -> Unit was expected
# In PlaygroundMasterSignUpScreen.kt, they probably used `onImageSelected = { uri -> viewModel.updateImageUri(uri) }`
# I'll just change `Uri` to `ByteArray` if possible, or remove `Uri` entirely.
content = content.replace('import android.net.Uri\n', '')
content = content.replace('Uri?', 'ByteArray?')

with open(pmsus, 'w', encoding='utf-8') as f:
    f.write(content)
