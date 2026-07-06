import os
import re

sus = r'c:\Users\dell\AndroidStudioProjects\MoveUp\app\src\commonMain\kotlin\com\moveup\semicolonltd\presentation\auth\SignUpScreen.kt'
with open(sus, 'r', encoding='utf-8') as f:
    content = f.read()

bad_block = """        LabeledTextField(
                    label = stringResource(Res.string.label_dob),
                    value = state.dateOfBirth,
                    error = state.fieldErrors["Date_Of_Birth"],
                    onValueChange = { viewModel.onDateOfBirthChange(it) }
                )"""

good_block = """        LabeledTextField(
                    label = stringResource(Res.string.label_dob),
                    placeholder = stringResource(Res.string.hint_dob),
                    value = dob,
                    error = dobError,
                    onValueChange = onDobChange
                )"""

content = content.replace(bad_block, good_block)

with open(sus, 'w', encoding='utf-8') as f:
    f.write(content)

