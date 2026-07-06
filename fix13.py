import os
import re

base_dir = r'c:\Users\dell\AndroidStudioProjects\MoveUp\app\src\commonMain\kotlin\com\moveup\semicolonltd\presentation'

def read(f):
    with open(f, 'r', encoding='utf-8') as file:
        return file.read()

def write(f, c):
    with open(f, 'w', encoding='utf-8') as file:
        file.write(c)


# LoginScreen.kt
ls = os.path.join(base_dir, 'auth', 'LoginScreen.kt')
c = read(ls)
c = c.replace('Toast.makeText(context, message, Toast.LENGTH_SHORT).show()', '// Toast.makeText(context, message, Toast.LENGTH_SHORT).show()')
c = c.replace('val message = state.message ?: org.jetbrains.compose.resources.getString(Res.string.msg_login_failed)', 'val message = state.message ?: "Login failed"')
c = c.replace('val invalidEmailMsg = org.jetbrains.compose.resources.getString(Res.string.msg_invalid_email)', 'val invalidEmailMsg = "Invalid email"')
c = c.replace('val invalidPasswordMsg = org.jetbrains.compose.resources.getString(Res.string.msg_invalid_password)', 'val invalidPasswordMsg = "Invalid password"')
write(ls, c)


# PlaygroundMasterSignUpScreen.kt
pmsus = os.path.join(base_dir, 'auth', 'PlaygroundMasterSignUpScreen.kt')
c = read(pmsus)
c = c.replace('Toast.makeText(context, state.data?.message ?: org.jetbrains.compose.resources."Sign up successful", Toast.LENGTH_SHORT).show()', '// Toast.makeText(context, state.data?.message ?: "Sign up successful", Toast.LENGTH_SHORT).show()')
c = c.replace('subtitle = org.jetbrains.compose.resources.getString(Res.string.format_select_sport, category.name),', 'subtitle = category.name,')
write(pmsus, c)
