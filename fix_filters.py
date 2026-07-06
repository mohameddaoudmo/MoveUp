import os

file_path = r'c:\Users\dell\AndroidStudioProjects\MoveUp\app\src\commonMain\kotlin\com\moveup\semicolonltd\presentation\search\components\FilterSheets.kt'
with open(file_path, 'r', encoding='utf-8', errors='ignore') as f:
    content = f.read()

content = content.replace('initialFilters.time', 'initialFilters.startTime')
content = content.replace('time = selectedTime', 'startTime = selectedTime')
content = content.replace('val endPrice = initialFilters.price?.toFloatOrNull() ?: 20f', 'val endPrice = 20f')
content = content.replace('price = priceRange.endInclusive.toString()', '')

with open(file_path, 'w', encoding='utf-8') as f:
    f.write(content)

file_path_withdraw = r'c:\Users\dell\AndroidStudioProjects\MoveUp\app\src\commonMain\kotlin\com\moveup\semicolonltd\presentation\wallet\WithdrawScreen.kt'
with open(file_path_withdraw, 'r', encoding='utf-8', errors='ignore') as f:
    content_w = f.read()

content_w = content_w.replace('stringResource(Res.string.msgInsufficientBalance)', '"Insufficient Balance"')
content_w = content_w.replace('Res.string.msgInsufficientBalance', 'Res.string.msg_insufficient_balance')

with open(file_path_withdraw, 'w', encoding='utf-8') as f:
    f.write(content_w)
