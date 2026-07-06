import os
import re

dir_path = r'C:\Users\dell\AndroidStudioProjects\MoveUp\app\src\commonMain\kotlin\com\moveup\semicolonltd\presentation'

for root, _, files in os.walk(dir_path):
    for f in files:
        if f.endswith('.kt'):
            path = os.path.join(root, f)
            with open(path, 'r', encoding='utf-8', errors='ignore') as file:
                content = file.read()
            
            if 'LottieAnimation' not in content:
                continue

            # Remove Lottie imports and add KmpLottieAnimation
            content = re.sub(r'import com\.airbnb\.lottie\.compose\..*\n', '', content)
            if 'import com.moveup.semicolonltd.presentation.common.KmpLottieAnimation' not in content:
                content = content.replace('import androidx.compose.runtime.*', 'import androidx.compose.runtime.*\nimport com.moveup.semicolonltd.presentation.common.KmpLottieAnimation')

            # We need to replace the block.
            
            pattern = re.compile(
                r'val\s+composition\s+by\s+rememberLottieComposition\s*\(\s*LottieCompositionSpec\.RawRes\s*\(\s*Res\.raw\.([a-zA-Z0-9_]+)\s*\)\s*\)\s*'
                r'val\s+progress\s+by\s+animateLottieCompositionAsState\s*\([^)]+\)\s*'
                r'(?:Box\s*\([^)]+\)\s*\{\s*)?'
                r'LottieAnimation\s*\(\s*composition\s*=\s*composition\s*,\s*progress\s*=\s*\{\s*progress\s*\}\s*(?:,\s*modifier\s*=\s*([^)]+))?\s*\)'
                r'(?:\s*\})?',
                re.MULTILINE | re.DOTALL
            )
            
            def replace_lottie(match):
                res_name = match.group(1)
                modifier = match.group(2)
                
                mod_str = f', modifier = {modifier.strip()}' if modifier else ''
                return f'KmpLottieAnimation(rawResName = "{res_name}"{mod_str})'
                
            content = pattern.sub(replace_lottie, content)
            
            with open(path, 'w', encoding='utf-8') as file:
                file.write(content)
