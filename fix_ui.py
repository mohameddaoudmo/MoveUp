import os
import re

def fix_profile_image_upload(file_path):
    with open(file_path, 'r', encoding='utf-8', errors='ignore') as f:
        content = f.read()

    # We want to replace the whole ProfileImageUpload function with a dummy
    # We will find "@Composable\nfun ProfileImageUpload" and replace everything until the end of the file or next @Composable
    
    pattern = r'@Composable\s*fun ProfileImageUpload\(.*?\}'
    # This regex is too brittle. Let's just find the index.
    
    idx = content.find('@Composable\nfun ProfileImageUpload')
    if idx == -1:
        idx = content.find('@Composable\r\nfun ProfileImageUpload')
    if idx == -1:
        idx = content.find('@Composable\nfun ProfileImageUpload')

    if idx != -1:
        # We know ProfileImageUpload is the last function in both SignUpScreen.kt and PlayerProfileEditScreen.kt.
        # So we can just truncate and append the new one!
        # Wait, is it the last one? Let's check!
        pass

# I will write a safer replace
def safe_replace(file_path):
    with open(file_path, 'r', encoding='utf-8', errors='ignore') as f:
        content = f.read()
    
    # Replace android.net.Uri? with ByteArray?
    content = content.replace('android.net.Uri?', 'ByteArray?')
    
    # Remove launcher and ActivityResultContracts
    content = re.sub(r'val launcher = rememberLauncherForActivityResult.*?\n\s*\}\n', '// TODO: Implement KMP Image Picker\n', content, flags=re.DOTALL)
    
    # In PlayerProfileEditScreen.kt:
    content = content.replace('initialImageUri = state.selectedImageUri', 'initialImageBytes = state.selectedImageBytes')
    content = content.replace('initialImageUri: ByteArray?', 'initialImageBytes: ByteArray?')
    content = content.replace('onImageSelected(uri)', 'onImageSelected(null)')
    
    # Remove maxkeppeler imports
    content = re.sub(r'import com\.maxkeppeler\..*\n', '', content)
    
    # Replace CalendarDialog with a simple input field
    calendar_pattern = r'val calendarState = rememberUseCaseState\(\).*?calendarState\.show\(\)\n\s*\}'
    replacement = r'''ProfileInputField(
                    label = stringResource(Res.string.label_dob),
                    value = state.dateOfBirth,
                    error = state.fieldErrors["Date_Of_Birth"],
                    onValueChange = { viewModel.onDateOfBirthChange(it) }
                )'''
    content = re.sub(calendar_pattern, replacement, content, flags=re.DOTALL)
    
    # Remove coil references in PlayerProfileEditScreen.kt
    # We can use coil3 for KMP, but the imports might be coil.compose.AsyncImage. 
    # Coil 3 uses coil3.compose.AsyncImage.
    content = content.replace('import coil.compose.AsyncImage', 'import coil3.compose.AsyncImage')
    content = content.replace('import coil.request.ImageRequest', 'import coil3.request.ImageRequest')
    content = content.replace('import coil.compose.rememberAsyncImagePainter', 'import coil3.compose.rememberAsyncImagePainter')

    with open(file_path, 'w', encoding='utf-8') as f:
        f.write(content)

safe_replace(r'c:\Users\dell\AndroidStudioProjects\MoveUp\app\src\commonMain\kotlin\com\moveup\semicolonltd\presentation\profile\PlayerProfileEditScreen.kt')
safe_replace(r'c:\Users\dell\AndroidStudioProjects\MoveUp\app\src\commonMain\kotlin\com\moveup\semicolonltd\presentation\auth\SignUpScreen.kt')
print("Done")
