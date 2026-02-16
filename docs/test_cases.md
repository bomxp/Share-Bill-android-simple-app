# BillSplit App - UI Flow Test Cases

## 1. First Launch / Profile Setup

| Test ID | Screen | Action | Expected Result |
|---------|--------|--------|----------------|
| P-01 | Dashboard | Open app for the first time (no user profile exists) | ProfileSetupDialog is shown; dialog is non-dismissable |
| P-02 | ProfileSetupDialog | Leave name field empty, tap "Continue" | Button is disabled; dialog stays open |
| P-03 | ProfileSetupDialog | Enter whitespace-only name, tap "Continue" | Button remains disabled (trimmed name is empty) |
| P-04 | ProfileSetupDialog | Enter a valid name (e.g. "Linh"), tap "Continue" | Dialog closes; user profile is created; dashboard is shown |
| P-05 | Dashboard | Open app when profile already exists | No dialog shown; dashboard loads directly |

## 2. Dashboard Screen

| Test ID | Screen | Action | Expected Result |
|---------|--------|--------|----------------|
| D-01 | Dashboard | View dashboard with no groups | Empty state shown: group icon + "No groups yet. Tap + to create one!" |
| D-02 | Dashboard | View dashboard with groups | LazyColumn shows TotalBalanceCard at top and GroupCard for each group |
| D-03 | Dashboard | View TotalBalanceCard | Displays "Total Outstanding" label and formatted VND amount (e.g. "1.750.000d") |
| D-04 | Dashboard | View GroupCard | Shows group name, member count ("X members"), and delete icon button |
| D-05 | Dashboard | Tap a GroupCard | Navigates to GroupDetail screen for the tapped group |
| D-06 | Dashboard | Tap the FAB (+) | Navigates to CreateGroup screen |
| D-07 | Dashboard | Tap delete icon on a GroupCard | AlertDialog appears: "Delete Group" title, "Delete '[name]' and all its expenses?" text |
| D-08 | Dashboard (delete dialog) | Tap "Cancel" on delete confirmation | Dialog dismissed; group is NOT deleted |
| D-09 | Dashboard (delete dialog) | Tap "Delete" on delete confirmation | Dialog dismissed; group is removed from the list; associated expenses are deleted |
| D-10 | Dashboard | View loading state | CircularProgressIndicator is shown centered |
| D-11 | Dashboard | TopAppBar | Shows title "BillSplit" with primaryContainer background color |

## 3. Create Group Screen

| Test ID | Screen | Action | Expected Result |
|---------|--------|--------|----------------|
| CG-01 | CreateGroup | Screen initial state | Group Name field is empty; member list is empty; "Members (0)" shown; "Create Group" button is disabled |
| CG-02 | CreateGroup | Tap back arrow | Navigates back to Dashboard |
| CG-03 | CreateGroup | Enter group name | Text appears in the "Group Name" OutlinedTextField |
| CG-04 | CreateGroup | Enter member name and tap Add (+) icon | Member is added to the list as an InputChip; member name field is cleared; counter updates to "Members (1)" |
| CG-05 | CreateGroup | Try to add empty member name | Error message shown: "Member name cannot be empty" |
| CG-06 | CreateGroup | Try to add member with name > 50 characters | Error message shown: "Member name must be at most 50 characters" |
| CG-07 | CreateGroup | Try to add a duplicate member name (case-insensitive) | Error message shown: "Duplicate member name" |
| CG-08 | CreateGroup | Tap close (X) on a member chip | Member is removed from the list; counter decrements |
| CG-09 | CreateGroup | Have group name + 0 or 1 members, check "Create Group" button | Button is disabled (requires groupName.isNotBlank() AND memberNames.size >= 2) |
| CG-10 | CreateGroup | Have group name + 2 members, tap "Create Group" | Group is created; navigates to GroupDetail for the new group |
| CG-11 | CreateGroup | Have group name + 5 members, tap "Create Group" | Group is created with all 5 members; navigates to GroupDetail |
| CG-12 | CreateGroup | Leave group name empty, have 2+ members, tap "Create Group" | Button is disabled (cannot tap) |
| CG-13 | CreateGroup | Enter group name > 100 chars, have 2+ members, tap "Create Group" | Error message: "Group name must be at most 100 characters" |
| CG-14 | CreateGroup | Whitespace-only group name, have 2+ members | Button is disabled (isNotBlank check) |
| CG-15 | CreateGroup | Add many members (e.g. 10+) | LazyColumn scrolls; all members are visible via scrolling |

## 4. Group Detail Screen

### 4.1 General Navigation

| Test ID | Screen | Action | Expected Result |
|---------|--------|--------|----------------|
| GD-01 | GroupDetail | View screen for a group | TopAppBar shows group name; TabRow with "Expenses", "Balances", "Settle" tabs; FAB (+) present |
| GD-02 | GroupDetail | Tap back arrow | Navigates back to Dashboard |
| GD-03 | GroupDetail | Tap FAB (+) | Navigates to AddExpense screen for this group |
| GD-04 | GroupDetail | Swipe between tabs | HorizontalPager swipes between Expenses/Balances/Settle pages |
| GD-05 | GroupDetail | Tap a tab title | Pager animates to the selected page |
| GD-06 | GroupDetail | View loading state | CircularProgressIndicator shown centered |

### 4.2 Expenses Tab

| Test ID | Screen | Action | Expected Result |
|---------|--------|--------|----------------|
| GE-01 | GroupDetail > Expenses | No expenses exist | Shows "No expenses yet. Tap + to add one!" centered |
| GE-02 | GroupDetail > Expenses | Expenses exist | LazyColumn of ExpenseCards; each shows title, "Paid by [name] - [METHOD]", formatted VND amount, delete icon |
| GE-03 | GroupDetail > Expenses | Tap an ExpenseCard | Navigates to Edit Expense screen (edit_expense/{groupId}/{expenseId}) |
| GE-04 | GroupDetail > Expenses | Tap delete icon on an ExpenseCard | Expense is deleted from the list |

### 4.3 Balances Tab

| Test ID | Screen | Action | Expected Result |
|---------|--------|--------|----------------|
| GB-01 | GroupDetail > Balances | No expenses (all balances zero) | Shows "All settled!" centered |
| GB-02 | GroupDetail > Balances | Members have non-zero balances | LazyColumn of BalanceCards |
| GB-03 | GroupDetail > Balances | Member with positive balance | Shows member name + "is owed [amount]" in green |
| GB-04 | GroupDetail > Balances | Member with negative balance | Shows member name + "owes [amount]" in error/red color |
| GB-05 | GroupDetail > Balances | Member with zero balance | Shows member name + "settled" in default color |

### 4.4 Settle Tab

| Test ID | Screen | Action | Expected Result |
|---------|--------|--------|----------------|
| GS-01 | GroupDetail > Settle | No settlements needed (all settled) | Shows green checkmark icon + "All settled!" |
| GS-02 | GroupDetail > Settle | Outstanding settlements exist | LazyColumn of SettlementCards: "[from] -> [to]" with amount and "Settled" button |
| GS-03 | GroupDetail > Settle | Tap "Settled" button on a transaction | Transaction is marked as settled (simplified implementation) |
| GS-04 | GroupDetail > Settle | Settlement amounts | Amounts are rounded to nearest 1000 VND |

## 5. Add Expense Screen

### 5.1 Basic Fields

| Test ID | Screen | Action | Expected Result |
|---------|--------|--------|----------------|
| AE-01 | AddExpense | Screen initial state | Title "Add Expense"; fields empty; first member auto-selected as payer; split method defaults to EQUAL; all members selected |
| AE-02 | AddExpense | Tap back arrow | Navigates back to GroupDetail |
| AE-03 | AddExpense | Enter expense title | Text appears in "Expense Title" field |
| AE-04 | AddExpense | Enter amount (numeric) | Only digits accepted; formatted VND shown as suffix when valid |
| AE-05 | AddExpense | Enter non-numeric characters in amount | Non-digit characters are filtered out |
| AE-06 | AddExpense | Select a payer using FilterChips | Selected payer chip is highlighted; previous payer deselected |

### 5.2 Split Method Selection

| Test ID | Screen | Action | Expected Result |
|---------|--------|--------|----------------|
| SM-01 | AddExpense | Tap EQUAL chip | Split method set to EQUAL |
| SM-02 | AddExpense | Tap SELECTED chip | Split method set to SELECTED |
| SM-03 | AddExpense | Tap PERCENTAGE chip | Split method set to PERCENTAGE |
| SM-04 | AddExpense | Tap WEIGHT chip | Split method set to WEIGHT |
| SM-05 | AddExpense | Tap ITEM chip | Split method set to ITEM |
| SM-06 | AddExpense | Tap "Configure Split Details" | ModalBottomSheet opens with split configuration |

### 5.3 Split Method Sheet - EQUAL

| Test ID | Screen | Action | Expected Result |
|---------|--------|--------|----------------|
| SE-01 | Split Sheet (EQUAL) | Valid amount and members | Shows "Each pays: [amount/count]d" |
| SE-02 | Split Sheet (EQUAL) | Amount is 0 or empty | No per-person amount shown |
| SE-03 | Split Sheet (EQUAL) | Tap "Done" | Sheet closes |

### 5.4 Split Method Sheet - SELECTED

| Test ID | Screen | Action | Expected Result |
|---------|--------|--------|----------------|
| SS-01 | Split Sheet (SELECTED) | View content | "Select members to include:" with checkbox per member |
| SS-02 | Split Sheet (SELECTED) | Toggle member checkbox | Member added/removed from selected set |
| SS-03 | Split Sheet (SELECTED) | Deselect all members then save expense | Error: "Select at least one member" |

### 5.5 Split Method Sheet - PERCENTAGE

| Test ID | Screen | Action | Expected Result |
|---------|--------|--------|----------------|
| SP-01 | Split Sheet (PERCENTAGE) | View content | "Percentages (must sum to 100%):" with text field per member; current total shown |
| SP-02 | Split Sheet (PERCENTAGE) | All percentages sum to 100 | Total shown in primary/blue color |
| SP-03 | Split Sheet (PERCENTAGE) | Percentages do not sum to 100 | Total shown in error/red color |
| SP-04 | Split Sheet (PERCENTAGE) | Enter percentage > 100 for a member | Value clamped to 100 |
| SP-05 | Split Sheet (PERCENTAGE) | Enter non-numeric characters | Only digits accepted |
| SP-06 | Split Sheet (PERCENTAGE) | Save expense with percentages not summing to 100 | Error: "Percentages must sum to 100%" |
| SP-07 | Split Sheet (PERCENTAGE) | Initial state (3 members) | Percentages auto-distributed: 34%, 33%, 33% (remainder distributed) |

### 5.6 Split Method Sheet - WEIGHT

| Test ID | Screen | Action | Expected Result |
|---------|--------|--------|----------------|
| SW-01 | Split Sheet (WEIGHT) | View content | "Weights per member:" with text field per member |
| SW-02 | Split Sheet (WEIGHT) | Default weights | All members default to weight 1 |
| SW-03 | Split Sheet (WEIGHT) | Set weight to 0 | Value clamped to minimum 1 |
| SW-04 | Split Sheet (WEIGHT) | Set different weights (e.g. 1, 2, 3) | Split is proportional to weights |

### 5.7 Split Method Sheet - ITEM

| Test ID | Screen | Action | Expected Result |
|---------|--------|--------|----------------|
| SI-01 | Split Sheet (ITEM) | View content | Shows text: "Item-based split. Capture a bill to assign items, or save for equal split." |

### 5.8 Save Expense Validation

| Test ID | Screen | Action | Expected Result |
|---------|--------|--------|----------------|
| SV-01 | AddExpense | Tap "Save Expense" with empty title | Error: "Title is required" |
| SV-02 | AddExpense | Tap "Save Expense" with title > 200 chars | Error: "Title must be at most 200 characters" |
| SV-03 | AddExpense | Tap "Save Expense" with amount = 0 | Error: "Amount must be a positive number" |
| SV-04 | AddExpense | Tap "Save Expense" with empty amount | Error: "Amount must be a positive number" |
| SV-05 | AddExpense | Tap "Save Expense" with no payer selected | Error: "Please select a payer" (unlikely since first member auto-selected) |
| SV-06 | AddExpense | Fill all fields correctly, tap "Save Expense" | Expense is created; navigates back to GroupDetail |
| SV-07 | AddExpense | Successful save | Expense appears in GroupDetail Expenses tab; balances updated |

### 5.9 Edit Expense

| Test ID | Screen | Action | Expected Result |
|---------|--------|--------|----------------|
| EE-01 | EditExpense | Open screen for existing expense | Title shows "Edit Expense"; fields pre-filled with existing values |
| EE-02 | EditExpense | Modify title and amount, tap "Update Expense" | Expense is updated; navigates back to GroupDetail |
| EE-03 | EditExpense | Button text | Shows "Update Expense" instead of "Save Expense" |

## 6. OCR Review Screen

| Test ID | Screen | Action | Expected Result |
|---------|--------|--------|----------------|
| OCR-01 | OcrReview | View screen with parsed bill | TopAppBar "Review OCR Results"; confidence percentage shown; list of bill items; total field; "Proceed to Split" button |
| OCR-02 | OcrReview | Confidence > 70% | Confidence text in primary/blue color |
| OCR-03 | OcrReview | Confidence <= 70% | Confidence text in error/red color |
| OCR-04 | OcrReview | Items sum matches detected total (within 5%) | No mismatch warning shown |
| OCR-05 | OcrReview | Items sum differs from total by > 5% | Warning card shown: "Sum of items ([sum]) differs from total ([total])" |
| OCR-06 | OcrReview | Edit item name | Item name updates in real-time |
| OCR-07 | OcrReview | Edit item price | Item price updates; item sum recalculates |
| OCR-08 | OcrReview | Tap delete icon on an item | Item removed from list; sum recalculates |
| OCR-09 | OcrReview | Tap "Add Item" | New empty item row added to the list |
| OCR-10 | OcrReview | Edit total field | Only digits accepted; mismatch warning updates dynamically |
| OCR-11 | OcrReview | Item with confidence < 50% | Item card has errorContainer background (highlighted as low confidence) |
| OCR-12 | OcrReview | Item with confidence >= 50% | Item card has default background |
| OCR-13 | OcrReview | Tap back arrow | Navigates back |
| OCR-14 | OcrReview | Tap "Proceed to Split" | Navigates to AddExpense screen for the group |

## 7. Navigation Flow

| Test ID | Screen | Action | Expected Result |
|---------|--------|--------|----------------|
| NAV-01 | Dashboard | Tap FAB -> CreateGroup -> Back | Returns to Dashboard |
| NAV-02 | Dashboard | Tap group -> GroupDetail -> Back | Returns to Dashboard |
| NAV-03 | GroupDetail | Tap FAB -> AddExpense -> Back | Returns to GroupDetail |
| NAV-04 | GroupDetail | Tap FAB -> AddExpense -> Save | Returns to GroupDetail with new expense |
| NAV-05 | GroupDetail | Tap expense -> EditExpense -> Back | Returns to GroupDetail |
| NAV-06 | GroupDetail | Tap expense -> EditExpense -> Update | Returns to GroupDetail with updated expense |
| NAV-07 | CreateGroup | Create group successfully | Navigates to GroupDetail (popBackStack + navigate); CreateGroup not in back stack |
| NAV-08 | OcrReview | Tap "Proceed to Split" | Navigates: popBackStack + navigate to AddExpense |

## 8. Split Calculation Logic

| Test ID | Scenario | Input | Expected Result |
|---------|----------|-------|----------------|
| SC-01 | Equal split, 3 members, 100,000 VND | total=100000, 3 members | 33,334 + 33,333 + 33,333 = 100,000 (remainder distributed 1 VND at a time) |
| SC-02 | Equal split, 2 members, 99,999 VND | total=99999, 2 members | 50,000 + 49,999 = 99,999 |
| SC-03 | Equal split, 1 member | total=100000, 1 member | 100,000 (full amount to single member) |
| SC-04 | Equal split, 0 members | total=100000, 0 members | Empty map returned |
| SC-05 | Selected split, 2 of 4 members | total=100000, 2 selected | Each selected member: 50,000 |
| SC-06 | Percentage split, 50/30/20 | total=100000 | 50,000 / 30,000 / 20,000 |
| SC-07 | Percentage split, 33/33/34 | total=100000 | 33,000 / 33,000 / 34,000 (rounding adjusted) |
| SC-08 | Weight split, weights 1/2/3 | total=120000, totalWeight=6 | 20,000 / 40,000 / 60,000 |
| SC-09 | Weight split, weights 1/1/1 | total=100000 | Same as equal split |
| SC-10 | Item split, 2 items, no assignments | 2 items, 3 members, no assignments | Items split equally among all members |
| SC-11 | Item split with tax | items + tax | Tax distributed proportionally to subtotals |
| SC-12 | Equal split rounded (VND) | total=100000, 3 members | Rounded to nearest 1000 VND; adjusted to sum to total |

## 9. Settlement Calculation

| Test ID | Scenario | Input | Expected Result |
|---------|----------|-------|----------------|
| ST-01 | Two members, one owes | A paid 100k, split equally between A and B | B owes A 50,000 |
| ST-02 | Three members, multiple expenses | A paid 90k, B paid 60k, equal split (3 members) | Net balances calculated; greedy settlement minimizes transactions |
| ST-03 | All settled | All balances are 0 | Empty settlement list |
| ST-04 | Settlement rounding | Settlement of 33,333 | Rounded to 33,000 (nearest 1000 VND) |
| ST-05 | Settlement filtering | Rounded amount becomes 0 | Transaction filtered out (not shown) |

## 10. VND Formatting

| Test ID | Scenario | Input | Expected Result |
|---------|----------|-------|----------------|
| VND-01 | Format standard amount | 1,500,000 | "1.500.000d" (Vietnamese locale) |
| VND-02 | Format zero | 0 | "0d" |
| VND-03 | Round to nearest 1000 | 55,500 | 56,000 |
| VND-04 | Round to nearest 1000 | 55,499 | 55,000 |
| VND-05 | Round to nearest 1000 | 55,000 | 55,000 |

## 11. Data Model Constraints

| Test ID | Scenario | Action | Expected Result |
|---------|----------|--------|----------------|
| DM-01 | Member | Create member with empty name | Allowed at model level (validation in UI/ViewModel) |
| DM-02 | Group | Group has createdAt default | Timestamp auto-set to System.currentTimeMillis() |
| DM-03 | Expense | Expense has imageUri field | Nullable; null by default |
| DM-04 | ExpenseSplit | isSettled default | false by default |
| DM-05 | ExpenseSplit | settledAt default | null by default |
| DM-06 | Expense | updatedAt field | Auto-set on create and update |

## 12. Edge Cases and Error Handling

| Test ID | Screen | Action | Expected Result |
|---------|--------|--------|----------------|
| EC-01 | AddExpense | Very large amount (e.g. 999,999,999,999) | Should handle Long max value gracefully; VND formatting works |
| EC-02 | AddExpense | Amount = 1 VND, 3 members, equal split | Split: 1 + 0 + 0 = 1 (remainder logic) |
| EC-03 | CreateGroup | Unicode/Vietnamese names (e.g. "Ngoc Anh", "Thanh") | Names displayed correctly with diacritics |
| EC-04 | CreateGroup | Special characters in group name | Accepted and displayed correctly |
| EC-05 | GroupDetail | Delete all expenses | Balances return to zero; settle tab shows "All settled!" |
| EC-06 | Dashboard | Delete the only group | Dashboard returns to empty state |
| EC-07 | AddExpense | Percentage split with all zeros | Sum != 100; error on save |
| EC-08 | AddExpense | Weight split with all weights = 1 | Equivalent to equal split |
| EC-09 | GroupDetail | Group with 2 members | All split methods work correctly for minimum group size |
| EC-10 | AddExpense | Rapidly tap save button | Only one expense should be created (saved flag prevents double-save) |

---

## Vietnamese Bill & OCR Test Cases

### 13. VND Currency Display & Formatting

| Test ID | Screen | Action | Expected Result |
|---------|--------|--------|----------------|
| VN-01 | Any | Display 1,500,000 VND | Formatted as "1.500.000₫" using Vietnamese locale dot separator |
| VN-02 | Any | Display 0 VND | Formatted as "0₫" |
| VN-03 | Any | Display 55,000 VND | Formatted as "55.000₫" with dong symbol U+20AB suffix |
| VN-04 | Split calculation | Round 55,500 VND to nearest 1,000 | Result: 56,000 VND |
| VN-05 | Split calculation | Round 55,499 VND to nearest 1,000 | Result: 55,000 VND |
| VN-06 | Split calculation | Round 55,000 VND (already rounded) | Result: 55,000 VND unchanged |
| VN-07 | Split calculation | Round 500 VND to nearest 1,000 | Result: 1,000 VND (rounds up at midpoint) |
| VN-08 | Split calculation | adjustRounding with 3 shares totaling 99,999 for expected 100,000 | Extra 1 VND distributed to member with largest share |
| VN-09 | Split calculation | adjustRounding with shares already summing to expectedTotal | No changes made to shares map |
| VN-10 | OcrReview | Items sum displayed in VND | Shows "Items sum: X₫" using formatVnd() correctly |

### 14. Bill Capture Screen (Camera & Gallery)

| Test ID | Screen | Action | Expected Result |
|---------|--------|--------|----------------|
| BC-01 | BillCapture | Open screen | Camera preview area fills screen; bottom bar shows gallery icon, capture button (white circle 72dp), and "Enter manually" text button |
| BC-02 | BillCapture | Tap capture button (camera icon) | onCapture callback fires; photo taken from CameraX viewfinder |
| BC-03 | BillCapture | Tap gallery icon (PhotoLibrary) | onPickFromGallery callback fires; system image picker opens |
| BC-04 | BillCapture | Tap "Enter manually" | onManualEntry callback fires; navigates to manual expense entry |
| BC-05 | BillCapture | isLoading = true | Overlay with black 60% opacity covers screen; CircularProgressIndicator (white, 48dp) shown centered; "Processing receipt..." text displayed; capture/gallery/manual buttons are disabled |
| BC-06 | BillCapture | isLoading = false | No overlay; all buttons are enabled |
| BC-07 | BillCapture | No camera permission granted | CameraPreviewPlaceholder shown: dark gray background with camera icon and "Camera Preview" text at 50% opacity |
| BC-08 | BillCapture | Capture blurry/dark image | Image passed to OcrManager; preprocessing resizes if needed; ML Kit returns low-confidence text; ReceiptParser produces low-confidence ParsedBill |
| BC-09 | BillCapture | Capture image larger than 2048px | preprocessBitmap scales down to max 2048px on longest side while preserving aspect ratio |
| BC-10 | BillCapture | Capture image smaller than 2048px | preprocessBitmap returns original bitmap unchanged |
| BC-11 | BillCapture | ML Kit recognition fails (exception) | OcrManager catches exception; returns empty ParsedBill with confidence=0, empty items, imageUri preserved |

### 15. Receipt Parsing - Vietnamese Keywords

| Test ID | Component | Input | Expected Result |
|---------|-----------|-------|----------------|
| RP-01 | ReceiptParser | Line: "Tong cong: 150,000" | Detected as total keyword; detectedTotal = 150000 |
| RP-02 | ReceiptParser | Line: "Tổng cộng: 150.000₫" | After diacritics normalization -> "Tong cong: 150.000"; detectedTotal = 150000 |
| RP-03 | ReceiptParser | Line: "Thanh tien: 85,000" | Detected as total keyword; detectedTotal = 85000 |
| RP-04 | ReceiptParser | Line: "Thanh toan: 200.000" | Detected as total keyword; detectedTotal = 200000 |
| RP-05 | ReceiptParser | Line: "TOTAL: 120,000" | Detected as total keyword (English); detectedTotal = 120000 |
| RP-06 | ReceiptParser | Line: "Tong thanh toan: 300.000" | Detected as total keyword; detectedTotal = 300000 |
| RP-07 | ReceiptParser | Line: "Tien phai tra: 250.000" | Detected as total keyword; detectedTotal = 250000 |
| RP-08 | ReceiptParser | Line: "Grand total: 500,000" | Detected as total keyword (English); detectedTotal = 500000 |
| RP-09 | ReceiptParser | Two total lines: "Tam tinh: 100,000" then "Tong cong: 110,000" | Subtotal detected first as fallback; then overridden by larger grand total; detectedTotal = 110000 |
| RP-10 | ReceiptParser | Line: "Thue VAT 8%: 12,000" | Detected as tax keyword; detectedTax = 12000 |
| RP-11 | ReceiptParser | Line: "Thuế GTGT: 15.000" | After normalization -> "Thue GTGT: 15.000"; detectedTax = 15000 |
| RP-12 | ReceiptParser | Line: "VAT: 10,000" | Detected as tax keyword (English); detectedTax = 10000 |
| RP-13 | ReceiptParser | Line: "Phi dich vu 5%: 14,250" | Detected as service charge keyword; detectedServiceCharge = 14250 |
| RP-14 | ReceiptParser | Line: "Phí phục vụ: 20.000" | After normalization -> "Phi phuc vu: 20.000"; detectedServiceCharge = 20000 |
| RP-15 | ReceiptParser | Line: "Service charge: 30,000" | Detected as service charge keyword; detectedServiceCharge = 30000 |
| RP-16 | ReceiptParser | Line: "Giam gia: -15,000" | Detected as discount keyword; detectedDiscount = 15000 |
| RP-17 | ReceiptParser | Line: "Khuyen mai: 20.000" | Detected as discount keyword; detectedDiscount = 20000 |
| RP-18 | ReceiptParser | Line: "Voucher: -50,000" | Detected as discount keyword; detectedDiscount = 50000 |
| RP-19 | ReceiptParser | Line: "KM -10.000" | Detected as discount keyword (KM abbreviation); detectedDiscount = 10000 |

### 16. Receipt Parsing - Item Extraction

| Test ID | Component | Input | Expected Result |
|---------|-----------|-------|----------------|
| RI-01 | ReceiptParser | Line: "Pho bo 55,000" | Item extracted: name="Pho bo", amount=55000, quantity=1 |
| RI-02 | ReceiptParser | Line: "Com suon nuong x2 110,000" | Item extracted: name="Com suon nuong", amount=110000, quantity=2 |
| RI-03 | ReceiptParser | Line: "Tra da SL:3 15.000" | Item extracted: name="Tra da", amount=15000, quantity=3 |
| RI-04 | ReceiptParser | Line: "Bia Saigon 2x 40,000" | Item extracted: name="Bia Saigon", amount=40000, quantity=2 |
| RI-05 | ReceiptParser | Line: "Bac xiu da (L) 45,000" | Item extracted: name="Bac xiu da (L)", amount=45000, quantity=1 |
| RI-06 | ReceiptParser | Line with multiple numbers: "2 Pho bo dac biet 75,000 150,000" | Rightmost price extracted: amount=150000 (line total, not unit price) |
| RI-07 | ReceiptParser | Line: "55K" (K shorthand) | Fallback K parser: amount=55000 |
| RI-08 | ReceiptParser | Line: "Pho bo 55K" | K shorthand extraction: name="Pho bo", amount=55000 |
| RI-09 | ReceiptParser | Line with price 0 | Item filtered out (price > 0 check) |
| RI-10 | ReceiptParser | Line with blank item name after price removal | Item filtered out (cleanedName.isNotBlank check) |
| RI-11 | ReceiptParser | Price "55.000" (dot separator) | parseVndAmount strips dots: result=55000 |
| RI-12 | ReceiptParser | Price "1,200,000" (comma separator) | parseVndAmount strips commas: result=1200000 |
| RI-13 | ReceiptParser | Price "1.200.000" (dot separator, millions) | parseVndAmount strips dots: result=1200000 |
| RI-14 | ReceiptParser | K shorthand "1.5K" | parseKShorthand: 1.5 * 1000 = 1500 |
| RI-15 | ReceiptParser | K shorthand "550K" | parseKShorthand: 550 * 1000 = 550000 |

### 17. Receipt Parsing - Line Exclusion

| Test ID | Component | Input | Expected Result |
|---------|-----------|-------|----------------|
| RE-01 | ReceiptParser | Line: "--------------------" | Matched by REGEX_SEPARATOR; line skipped |
| RE-02 | ReceiptParser | Line: "========================" | Matched by REGEX_SEPARATOR; line skipped |
| RE-03 | ReceiptParser | Line: "Ban: 15" | Matched by REGEX_METADATA_KEYWORD ("ban"); line skipped |
| RE-04 | ReceiptParser | Line: "Ngay: 15/02/2026" | Matched by REGEX_METADATA_KEYWORD ("ngay"); line skipped |
| RE-05 | ReceiptParser | Line: "NV: Lan" or "Thu ngan: Hoa" | Matched by REGEX_METADATA_KEYWORD ("nhan vien"/"thu ngan"); line skipped |
| RE-06 | ReceiptParser | Line: "Cam on quy khach!" | Matched by REGEX_METADATA_KEYWORD ("cam on"); line skipped |
| RE-07 | ReceiptParser | Line: "Wi-fi: TCH_Guest" | Matched by REGEX_METADATA_KEYWORD ("wifi"/"wi-fi"); line skipped |
| RE-08 | ReceiptParser | Line: "MST: 0123456789" | Matched by REGEX_METADATA_KEYWORD ("mst:"); line skipped |
| RE-09 | ReceiptParser | Line: "Tien mat: 500,000" | Matched by REGEX_PAYMENT_KEYWORD ("tien mat"); line skipped (not parsed as item) |
| RE-10 | ReceiptParser | Line: "Tien thua: 34,500" | Matched by REGEX_PAYMENT_KEYWORD ("tien thua"); line skipped |
| RE-11 | ReceiptParser | Line: "Khach dua: 350,000" | Matched by REGEX_PAYMENT_KEYWORD ("khach dua"); line skipped |
| RE-12 | ReceiptParser | Line: "Chuyen khoan" | Matched by REGEX_PAYMENT_KEYWORD; line skipped |
| RE-13 | ReceiptParser | Line: "MoMo: 150,000" | Matched by REGEX_PAYMENT_KEYWORD ("momo"); line skipped |
| RE-14 | ReceiptParser | Line: "HUY Mon 3" | Matched by REGEX_VOID_KEYWORD ("huy"); line skipped |
| RE-15 | ReceiptParser | Line: "VOID" | Matched by REGEX_VOID_KEYWORD; line skipped |
| RE-16 | ReceiptParser | Sub-line: "0.3 kg x 39,000/kg" | Matched by REGEX_SUBLINE_INDICATOR; line skipped |
| RE-17 | ReceiptParser | Sub-line: "2 x 31,500" | Matched by REGEX_SUBLINE_INDICATOR; line skipped |
| RE-18 | ReceiptParser | Sub-line: "6 x 9,000" | Matched by REGEX_SUBLINE_INDICATOR; line skipped |

### 18. Vietnamese Diacritics Normalization

| Test ID | Component | Input | Expected Result |
|---------|-----------|-------|----------------|
| DN-01 | normalizeVietnamese | "Tổng cộng" | "Tong cong" |
| DN-02 | normalizeVietnamese | "Thành tiền" | "Thanh tien" |
| DN-03 | normalizeVietnamese | "Phí dịch vụ" | "Phi dich vu" |
| DN-04 | normalizeVietnamese | "Đơn giá" | "Don gia" |
| DN-05 | normalizeVietnamese | "Khuyến mãi" | "Khuyen mai" |
| DN-06 | normalizeVietnamese | "đ" (lowercase d-bar) | "d" |
| DN-07 | normalizeVietnamese | "Đ" (uppercase D-bar) | "D" |
| DN-08 | normalizeVietnamese | "ABC 123" (no diacritics) | "ABC 123" unchanged |
| DN-09 | normalizeVietnamese | "Hóa đơn GTGT" | "Hoa don GTGT" |
| DN-10 | normalizeVietnamese | "" (empty string) | "" empty string |

### 19. OCR Review Screen - Editing Parsed Items

| Test ID | Screen | Action | Expected Result |
|---------|--------|--------|----------------|
| OR-01 | OcrReview | View parsed bill with 4 items | 4 OcrItemRow cards shown; each has item name field, price field, delete icon |
| OR-02 | OcrReview | Edit item name "Pho bo dac biet" to "Pho tai" | Name updates in real-time; no other fields affected |
| OR-03 | OcrReview | Edit item price from "75000" to "80000" | Price updates; items sum recalculates; mismatch warning updates if threshold crossed |
| OR-04 | OcrReview | Delete item from list of 4 | Item removed; 3 items remain; items sum recalculates |
| OR-05 | OcrReview | Add new item via "Add Item" button | New empty EditableBillItem appended: name="", amount=0, quantity=1, confidence=1.0 |
| OR-06 | OcrReview | Item with confidence=0.4 (below 0.5) | Card highlighted with errorContainer background at 30% alpha |
| OR-07 | OcrReview | Item with confidence=0.9 (above 0.5) | Card has default CardDefaults colors |
| OR-08 | OcrReview | Edit total field to "120000" | editableTotal updates; only digits accepted (non-digit chars filtered); mismatch recalculated |
| OR-09 | OcrReview | Items sum = 230,000 vs total = 235,000 (2.1% diff, within 5%) | No mismatch warning shown |
| OR-10 | OcrReview | Items sum = 200,000 vs total = 235,000 (14.9% diff, >5%) | Warning card shown in errorContainer: "Sum of items (200.000₫) differs from total (235.000₫)" |
| OR-11 | OcrReview | Total field is empty string | detectedTotal = null; hasMismatch = false; no warning shown |
| OR-12 | OcrReview | Tap "Proceed to Split" | onProceedToSplit callback fires; navigates to split/expense screen |

### 20. Bill Capture to Split - End-to-End Flow

| Test ID | Flow | Action | Expected Result |
|---------|------|--------|----------------|
| E2E-01 | Full OCR flow | Capture photo of formal Vietnamese POS receipt (Pho bo 75,000 / Com suon 55,000 / Tra da x3 15,000 / Tong cong 145,000) | OcrManager preprocesses bitmap -> ML Kit recognizes text -> ReceiptParser extracts 3 items + total 145,000 -> OcrReview shows items with high confidence |
| E2E-02 | Full OCR flow | Capture photo of coffee shop receipt (simple format, item + price per line) | Parser uses rightmost number strategy; items extracted; total detected from "Tong cong" line |
| E2E-03 | Full OCR flow | Pick receipt image from gallery | Gallery picker returns URI -> bitmap loaded -> same OCR pipeline as camera capture |
| E2E-04 | Full OCR flow | Review parsed items -> edit one item price -> proceed to split | Edited item price reflected in expense; split uses user-edited amounts |
| E2E-05 | Full OCR flow | Review parsed items -> add a missing item manually -> proceed to split | Added item included in expense total for split |
| E2E-06 | Full OCR flow | Review parsed items -> delete incorrect item -> proceed to split | Deleted item excluded; updated sum used for split |
| E2E-07 | Full OCR flow | Capture supermarket receipt with sub-lines ("0.3 kg x 39,000/kg") | Sub-lines skipped by REGEX_SUBLINE_INDICATOR; only parent items with totals extracted |
| E2E-08 | Full OCR flow | Capture karaoke bill with service charge ("Phi dich vu 10%: 185,500") | Service charge detected separately; not included as regular item |
| E2E-09 | Full OCR flow | Capture receipt with "Khach dua: 500,000" and "Tien thua: 34,500" | Payment lines excluded from items; no phantom 500,000 or 34,500 items created |
| E2E-10 | Full OCR flow | Capture receipt with voided item ("HUY Bia Tiger x2") | Voided line excluded from parsed items |

### 21. Edge Cases - Vietnamese Bill Specific

| Test ID | Component | Scenario | Expected Result |
|---------|-----------|----------|----------------|
| VE-01 | ReceiptParser | Receipt with only "K" shorthand prices (handwritten bill) | K shorthand parser activates as fallback; prices multiplied by 1000 |
| VE-02 | ReceiptParser | Receipt with mixed dot and comma separators ("55.000" and "55,000") | Both parsed correctly; dot and comma both treated as thousands separators |
| VE-03 | ReceiptParser | Receipt entirely in English (tourist area) | English keywords ("total", "tax", "subtotal") still matched by regex patterns |
| VE-04 | ReceiptParser | Receipt with dong symbol "₫" suffix on prices ("55.000₫") | Currency suffix stripped by REGEX_VND_PRICE; amount parsed as 55000 |
| VE-05 | ReceiptParser | Receipt with "VND" suffix ("55,000 VND") | Currency suffix matched by regex; amount parsed as 55000 |
| VE-06 | ReceiptParser | Receipt with "d" suffix ("55.000d") | Currency suffix matched by regex (case insensitive); amount parsed as 55000 |
| VE-07 | ReceiptParser | Empty receipt (no text blocks from ML Kit) | ParsedBill with empty items, null total, confidence=0 |
| VE-08 | ReceiptParser | Receipt with only metadata lines (no items, no total) | All lines skipped; empty items list; confidence=0 |
| VE-09 | ReceiptParser | Receipt with only a total line, no item lines | detectedTotal captured; items empty; confidence=0 (no items to match) |
| VE-10 | ReceiptParser | Multiple total lines: "Tong tien hang: 285,000" then "Tong cong: 323,190" | Parser prefers larger total; detectedTotal = 323190 |
| VE-11 | ReceiptParser | Subtotal as only total: "Tam tinh: 115,000" with no grand total line | Subtotal used as fallback detectedTotal = 115000 |
| VE-12 | ReceiptParser | Subtotal then grand total: "Tam tinh: 100,000" then "Tong cong: 110,000" | Grand total overrides subtotal; detectedTotal = 110000 |
| VE-13 | OcrManager | Bitmap is null-like or corrupted | Exception caught; returns empty ParsedBill with confidence=0 |
| VE-14 | ReceiptParser | Line with only numbers and no text (e.g., "150000") | Parsed as item with blank name after price removal; filtered out by isNotBlank check |
| VE-15 | ReceiptParser | Very long receipt (50+ lines) | All lines processed; no crash or timeout; items and totals extracted normally |
| VE-16 | ReceiptParser | Delivery app receipt with "Phi giao hang: 15,000" | Not matched by current exclusion keywords; may appear as item -- potential improvement needed |
| VE-17 | ReceiptParser | Receipt with negative discount line "-15,000" | Negative sign not part of REGEX_VND_PRICE; 15,000 extracted if on discount keyword line |
| VE-18 | BillCapture | Non-Vietnamese receipt (e.g., English-only or Japanese) | OCR still runs; Vietnamese keyword matching finds no matches; items may be partially extracted based on price patterns; low confidence expected |
| VE-19 | BillCapture | Photo of non-receipt content (e.g., random document) | OCR returns text; parser finds no meaningful items/total; empty or low-quality ParsedBill returned |
| VE-20 | ReceiptParser | parseVndAmount with empty string input | Returns 0L (toLongOrNull returns null, fallback to 0L) |
