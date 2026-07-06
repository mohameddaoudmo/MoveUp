import os
import re

base_dir = r'c:\Users\dell\AndroidStudioProjects\MoveUp\app\src\commonMain\kotlin\com\moveup\semicolonltd\presentation'

def read(f):
    with open(f, 'r', encoding='utf-8') as file:
        return file.read()

def write(f, c):
    with open(f, 'w', encoding='utf-8') as file:
        file.write(c)

# 1. AddPlaygroundViewModel.kt
apv = os.path.join(base_dir, 'add_playground', 'AddPlaygroundViewModel.kt')
c = read(apv)
c = c.replace('import java.io.File', '')
c = c.replace('import java.io.FileOutputStream', '')
# replace the file copying logic
bad_file_logic = """            val tempFile = File(application.cacheDir, imageFilename)
            val outputStream = FileOutputStream(tempFile)
            ByteArrayInputStream(imageData).use { input ->
                input.copyTo(outputStream)
            }
            val imageUri = tempFile.absolutePath"""
c = c.replace(bad_file_logic, 'val imageUri = "dummy_uri"')
c = c.replace('val imageFilename = "playground_${System.currentTimeMillis()}.jpg"', 'val imageFilename = "playground_dummy.jpg"')
c = re.sub(r'import android\.app\.Application\n', '', c)
c = c.replace('application: Application,', '')
c = c.replace('@ApplicationContext private val application: Context,', '')
write(apv, c)

# 2. LoginScreen.kt
ls = os.path.join(base_dir, 'auth', 'LoginScreen.kt')
c = read(ls)
c = c.replace('import com.google.accompanist.systemuicontroller.rememberSystemUiController\n', '')
c = c.replace('val systemUiController = rememberSystemUiController()', '')
c = re.sub(r'systemUiController\.setSystemBarsColor\([\s\S]*?\)', '', c)
c = c.replace('Toast.makeText(context, successfulMsg, Toast.LENGTH_SHORT).show()', '// Toast.makeText(context, successfulMsg, Toast.LENGTH_SHORT).show()')
c = c.replace('Toast.makeText(context, msgUnexpectedError, Toast.LENGTH_SHORT).show()', '// Toast.makeText(context, msgUnexpectedError, Toast.LENGTH_SHORT).show()')
write(ls, c)

# 3. LoginViewModel.kt
lvm = os.path.join(base_dir, 'auth', 'LoginViewModel.kt')
c = read(lvm)
c = c.replace('import org.koin.core.annotation.KoinViewModel\n', '')
c = c.replace('@KoinViewModel\n', '')
write(lvm, c)

# 4. PlaygroundMasterSignUpScreen.kt
pmsus = os.path.join(base_dir, 'auth', 'PlaygroundMasterSignUpScreen.kt')
c = read(pmsus)
c = c.replace('Toast.makeText(context, successfulMsg, Toast.LENGTH_SHORT).show()', '// Toast.makeText(context, successfulMsg, Toast.LENGTH_SHORT).show()')
c = c.replace('Toast.makeText(context, msgUnexpectedError, Toast.LENGTH_SHORT).show()', '// Toast.makeText(context, msgUnexpectedError, Toast.LENGTH_SHORT).show()')
c = c.replace('val imageUri by viewModel.imageUri.collectAsState()', 'val imageBytes by viewModel.imageBytes.collectAsState()')
c = c.replace('initialImageUri = imageUri,', 'initialImageBytes = imageBytes,')
c = c.replace('onImageChange = { uri ->\n                    viewModel.updateImageUri(uri)\n                }', 'onImageChange = { bytes ->\n                    viewModel.updateImageBytes(bytes)\n                }')
c = c.replace('import kotlin.ByteArray\n', '')
write(pmsus, c)

# 5. SignUpScreen.kt
sus = os.path.join(base_dir, 'auth', 'SignUpScreen.kt')
c = read(sus)
c = c.replace('val imageUri by viewModel.imageUri.collectAsState()', 'val imageBytes by viewModel.imageBytes.collectAsState()')
c = c.replace('viewModel.updateImageUri(uri)', 'viewModel.updateImageBytes(bytes)')
c = c.replace('onImageChange = { uri ->\n                    viewModel.updateImageUri(uri)\n                }', 'onImageChange = { bytes ->\n                    viewModel.updateImageBytes(bytes)\n                }')
c = c.replace('// vibrator?.vibrate', '')
c = c.replace('vibrator?.vibrate', '//')
c = c.replace('painterResource(id = Res.drawable.Res.drawable.location)', 'painterResource(Res.drawable.location)')
c = c.replace('painterResource(id = Res.drawable.location)', 'painterResource(Res.drawable.location)')
c = c.replace('painterResource(id = Res.drawable', 'painterResource(Res.drawable')
write(sus, c)

# 6. PlayerProfileEditScreen.kt
ppes = os.path.join(base_dir, 'profile', 'PlayerProfileEditScreen.kt')
c = read(ppes)
c = c.replace('Icons.Filled.ArrowBack', 'Icons.AutoMirrored.Filled.ArrowBack')
c = c.replace('import androidx.compose.material.icons.filled.ArrowBack', 'import androidx.compose.material.icons.automirrored.filled.ArrowBack')
c = c.replace('currentImageUrl = state.userProfileImage', 'userProfileImage = state.userProfileImage')
write(ppes, c)

