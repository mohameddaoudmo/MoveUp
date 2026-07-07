import re

files = [
    r"c:\Users\dell\AndroidStudioProjects\MoveUp\app\src\commonMain\kotlin\com\moveup\semicolonltd\data\remote\dto\AverageRatingResponseDto.kt",
    r"c:\Users\dell\AndroidStudioProjects\MoveUp\app\src\commonMain\kotlin\com\moveup\semicolonltd\data\remote\dto\ContactUsRequestDto.kt",
    r"c:\Users\dell\AndroidStudioProjects\MoveUp\app\src\commonMain\kotlin\com\moveup\semicolonltd\data\remote\dto\ContactUsResponseDto.kt"
]

for file_path in files:
    with open(file_path, "r", encoding="utf-8") as f:
        content = f.read()
    
    content = content.replace("import java.io.Serializable", "import kotlinx.serialization.Serializable")
    
    with open(file_path, "w", encoding="utf-8") as f:
        f.write(content)
