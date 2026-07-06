import os
import re

sus = r'c:\Users\dell\AndroidStudioProjects\MoveUp\app\src\commonMain\kotlin\com\moveup\semicolonltd\presentation\auth\SignUpScreen.kt'
with open(sus, 'r', encoding='utf-8') as f:
    content = f.read()

content = content.replace('R.string.', 'Res.string.')
content = content.replace('R.drawable.', 'Res.drawable.')
content = content.replace('R.color.', 'Res.color.')
content = content.replace('painterResource(id = ', 'painterResource(')
content = content.replace('stringResource(id = ', 'stringResource(')
content = content.replace('painterResource( id = ', 'painterResource(')
content = content.replace('stringResource( id = ', 'stringResource(')

content = content.replace('initialImageUri', '""')
content = content.replace('launcher.launch("image/*")', '// TODO: Image picker launcher')
content = content.replace('launcher', 'null')

content = content.replace('state.isLoading', 'signUpState?.isLoading == true')
content = content.replace('state.error', 'signUpState?.error')
content = content.replace('viewModel.signUpState.value', 'viewModel.signUpState.value') # no-op
content = content.replace('val state = viewModel.signUpState.value', 'val signUpState = viewModel.signUpState.value')

# Fix action_back, hint_password, action_hide_password, action_show_password, hint_select
# The error was unresolved reference action_back... wait, if I replace R.string.action_back with Res.string.action_back it should work!
# Assuming R.string was used. Let's see if the compiler error for SignUpScreen was `Unresolved reference: action_back`. If it was `Res.string.action_back` and `action_back` doesn't exist in `Res`, then the error would be on `action_back`.

with open(sus, 'w', encoding='utf-8') as f:
    f.write(content)

svm = r'c:\Users\dell\AndroidStudioProjects\MoveUp\app\src\commonMain\kotlin\com\moveup\semicolonltd\presentation\auth\SignUpViewModel.kt'
with open(svm, 'r', encoding='utf-8') as f:
    content = f.read()

content = re.sub(r'import android\.net\.Uri\n', '', content)
content = content.replace('Uri', 'String')
with open(svm, 'w', encoding='utf-8') as f:
    f.write(content)

ms = r'c:\Users\dell\AndroidStudioProjects\MoveUp\app\src\commonMain\kotlin\com\moveup\semicolonltd\presentation\map\MapScreen.kt'
with open(ms, 'r', encoding='utf-8') as f:
    content = f.read()

content = re.sub(r'Toast\.makeText[\s\S]*?\.show\(\)', '// TODO: toast', content)
with open(ms, 'w', encoding='utf-8') as f:
    f.write(content)

ppes = r'c:\Users\dell\AndroidStudioProjects\MoveUp\app\src\commonMain\kotlin\com\moveup\semicolonltd\presentation\profile\PlayerProfileEditScreen.kt'
with open(ppes, 'r', encoding='utf-8') as f:
    content = f.read()

content = content.replace('Icons.Filled.ArrowBack', 'androidx.compose.material.icons.automirrored.filled.ArrowBack')
content = content.replace('userProfileImage', 'currentImageUrl')
with open(ppes, 'w', encoding='utf-8') as f:
    f.write(content)
