import os
import re

lvm = r'c:\Users\dell\AndroidStudioProjects\MoveUp\app\src\commonMain\kotlin\com\moveup\semicolonltd\presentation\auth\LoginViewModel.kt'
with open(lvm, 'r', encoding='utf-8') as f:
    content = f.read()

# Replace FirebaseMessaging and Settings.Secure
bad_block = """            // Fetch FCM token
            val fcmToken = try {
                FirebaseMessaging.getInstance().token.await()
            } catch (e: Exception) {
                null
            }

            // Get device UUID (Android ID)
            val deviceUuid = Settings.Secure.getString(
                context.contentResolver,
                Settings.Secure.ANDROID_ID
            )"""

good_block = """            // Fetch FCM token
            val fcmToken = "dummy_token"

            // Get device UUID (Android ID)
            val deviceUuid = "dummy_uuid" """

content = content.replace(bad_block, good_block)

# Remove imports
content = re.sub(r'import com\.google\.firebase\.messaging\.FirebaseMessaging\n', '', content)
content = re.sub(r'import android\.provider\.Settings\n', '', content)

with open(lvm, 'w', encoding='utf-8') as f:
    f.write(content)
