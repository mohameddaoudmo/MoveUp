import re

file_path = r"c:\Users\dell\AndroidStudioProjects\MoveUp\app\src\androidMain\kotlin\com\moveup\semicolonltd\data\repository\UserRepositoryImpl.kt"

with open(file_path, "r", encoding="utf-8") as f:
    content = f.read()

# Find and replace all occurrences of e.response() and Gson() in catch blocks
pattern = re.compile(r"catch \(e: Exception\) \{(.*?emit\(Resource\.Error\([^)]*\)\).*?)\}", re.DOTALL)

def replacer(match):
    block = match.group(1)
    if "e.response()" in block or "Gson()" in block:
        # Extract the fallback message
        msg_match = re.search(r'message = errorData\?\.message \?: "([^"]*)"', block)
        msg = msg_match.group(1) if msg_match else "An error occurred"
        
        # Extract the data value
        data_match = re.search(r'data = (errorData|null)', block)
        data_val = "null" # if data_match else "null" # let's just use null to be safe. But wait, errorData is passed. We'll just pass null.
        
        return f"""catch (e: Exception) {{
            emit(Resource.Error(
                message = e.message ?: "{msg}",
                data = null
            ))
        }}"""
    return match.group(0)

new_content = pattern.sub(replacer, content)

with open(file_path, "w", encoding="utf-8") as f:
    f.write(new_content)
