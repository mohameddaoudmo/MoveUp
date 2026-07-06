import re

file_path = r'c:\Users\dell\AndroidStudioProjects\MoveUp\app\src\androidMain\kotlin\com\moveup\semicolonltd\data\repository\UserRepositoryImpl.kt'

with open(file_path, 'r', encoding='utf-8') as f:
    content = f.read()

# Replace block
pattern = r'\} catch \(e: Exception\) \{\s*val errorBody = [^\n]+\s*val errorMsg = try \{\s*Gson\(\)\.fromJson\([^)]+\)\.message\s*\} catch \(ex: Exception\) \{\s*"[^"]+"\s*\}\s*emit\(Resource\.Error\(message = errorMsg \?: "[^"]+", data = null\)\)\s*\}'
repl = '} catch (e: Exception) {\n            emit(Resource.Error(message = e.message ?: "Oops, something went wrong!", data = null))\n        }'
new_content = re.sub(pattern, repl, content, flags=re.MULTILINE)

# Just in case some were HttpException
pattern2 = r'\} catch \(e: HttpException\) \{\s*val errorBody = [^\n]+\s*val errorMsg = try \{\s*Gson\(\)\.fromJson\([^)]+\)\.message\s*\} catch \(ex: Exception\) \{\s*"[^"]+"\s*\}\s*emit\(Resource\.Error\(message = errorMsg \?: "[^"]+", data = null\)\)\s*\}'
new_content = re.sub(pattern2, repl, new_content, flags=re.MULTILINE)

with open(file_path, 'w', encoding='utf-8') as f:
    f.write(new_content)

print("Done replacing Gson blocks")
