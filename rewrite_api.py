import os
import re

filepath = r'C:\Users\dell\AndroidStudioProjects\MoveUp\app\src\commonMain\kotlin\com\moveup\semicolonltd\data\remote\api\ApiService.kt'

with open(filepath, 'r', encoding='utf-8') as f:
    content = f.read()

pattern = r'@(?:retrofit2\.http\.)?(GET|POST|PUT|DELETE|PATCH)\(\"([^\"]+)\"\)[\s\r\n]*suspend fun ([a-zA-Z0-9_]+)\((.*?)\)\s*:\s*([a-zA-Z0-9_<>?. ]+)'

def replacement(match):
    method = match.group(1).lower()
    url = match.group(2)
    func_name = match.group(3)
    params_str = match.group(4)
    return_type = match.group(5)
    
    params = []
    queries = []
    paths = []
    body_param = None
    headers = []
    
    if params_str.strip():
        param_list = re.split(r',\s*(?![^<>]*>)', params_str)
        for p in param_list:
            p = p.strip()
            if 'Query' in p:
                q_match = re.search(r'@(?:retrofit2\.http\.)?Query\(\"([^\"]+)\"\)\s+([a-zA-Z0-9_]+)\s*:\s*([^=]+)(?:=.*)?', p)
                if q_match:
                    queries.append((q_match.group(1), q_match.group(2), q_match.group(3)))
            elif 'Path' in p:
                p_match = re.search(r'@(?:retrofit2\.http\.)?Path\(\"([^\"]+)\"\)\s+([a-zA-Z0-9_]+)\s*:\s*([^=]+)(?:=.*)?', p)
                if p_match:
                    paths.append((p_match.group(1), p_match.group(2)))
                    url = url.replace('{' + p_match.group(1) + '}', '$' + p_match.group(2))
            elif 'Body' in p:
                b_match = re.search(r'@(?:retrofit2\.http\.)?Body\s+([a-zA-Z0-9_]+)\s*:\s*([^=]+)(?:=.*)?', p)
                if b_match:
                    body_param = b_match.group(1)
            elif 'Header' in p:
                h_match = re.search(r'@(?:retrofit2\.http\.)?Header\(\"([^\"]+)\"\)\s+([a-zA-Z0-9_]+)\s*:\s*([^=]+)(?:=.*)?', p)
                if h_match:
                    headers.append((h_match.group(1), h_match.group(2), h_match.group(3)))
            
            clean_p = re.sub(r'@(?:retrofit2\.http\.)?\w+(?:\([^)]+\))?\s*', '', p)
            params.append(clean_p)
            
    func_params = ', '.join(params)
    
    body_content = ''
    if method in ['post', 'put', 'patch'] and body_param:
        body_content = f'\n            setBody({body_param})\n            contentType(ContentType.Application.Json)'
        
    query_content = ''
    if queries:
        query_lines = []
        for q_name, q_var, q_type in queries:
            if '?' in q_type:
                query_lines.append(f'{q_var}?.let {{ url.parameters.append("{q_name}", it.toString()) }}')
            else:
                query_lines.append(f'url.parameters.append("{q_name}", {q_var}.toString())')
        if query_lines:
            query_content = '\n            ' + '\n            '.join(query_lines)
            
    header_content = ''
    if headers:
        header_lines = []
        for h_name, h_var, h_type in headers:
            if '?' in h_type:
                header_lines.append(f'{h_var}?.let {{ header("{h_name}", it) }}')
            else:
                header_lines.append(f'header("{h_name}", {h_var})')
        if header_lines:
            header_content = '\n            ' + '\n            '.join(header_lines)
            
    ktor_block = ''
    if body_content or query_content or header_content:
        ktor_block = f' {{{header_content}{body_content}{query_content}\n        }}'
        
    return f'suspend fun {func_name}({func_params}): {return_type} {{\n        return client.{method}("{url}"){ktor_block}.body()\n    }}'

new_content = re.sub(pattern, replacement, content, flags=re.DOTALL)

with open(filepath, 'w', encoding='utf-8') as f:
    f.write(new_content)
print('ApiService fully converted to Ktor.')
