import os
import re

sus = r'c:\Users\dell\AndroidStudioProjects\MoveUp\app\src\commonMain\kotlin\com\moveup\semicolonltd\presentation\auth\SignUpScreen.kt'
with open(sus, 'r', encoding='utf-8') as f:
    content = f.read()

# Fix context.getString
content = content.replace('context.getString(Res.string.msg_sign_up_successful)', '"Sign up successful"')
content = content.replace('context.getString(Res.string.msg_unexpected_error)', '"Unexpected error"')
content = content.replace('context.getString(Res.string.msg_error_generic_unknown)', '"Unknown error"')
content = content.replace('context.getString(Res.string.format_select_sport, category.name)', 'category.name')

# Fix vibrator
content = re.sub(r'// 1\. Get the Context and Vibrator[\s\S]*?val vibratorManager = [^\n]+\n[^\n]+\n[^\n]+', '', content)
content = re.sub(r'if \(Build\.VERSION\.SDK_INT >= Build\.VERSION_CODES\.S\) \{[\s\S]*?vibrator\?\.vibrate\(VibrationEffect\.createOneShot\(50, VibrationEffect\.DEFAULT_AMPLITUDE\)\)', '// TODO: vibrate', content)
content = content.replace('val vibrator = if', '// val vibrator')

# Fix systemUiController
content = content.replace('val systemUiController = rememberSystemUiController()', '')
content = re.sub(r'systemUiController\.setSystemBarsColor\([\s\S]*?\)', '', content)

# Fix SvgDecoder and coil context
content = content.replace('coil3.request.ImageRequest.Builder(context)', 'coil3.request.ImageRequest.Builder(coil3.compose.LocalPlatformContext.current)')
content = content.replace('.decoderFactory(coil3.decode.SvgDecoder.Factory())', '')

# Remove android imports
content = re.sub(r'import android\.content\.Context\n', '', content)
content = re.sub(r'import com\.google\.accompanist\.systemuicontroller\.rememberSystemUiController\n', '', content)

# Also fix ProfileInputField unresolved
# Look for ProfileInputField in the file
content = content.replace('ProfileInputField', 'LabeledTextField') # If it was just a rename

with open(sus, 'w', encoding='utf-8') as f:
    f.write(content)
