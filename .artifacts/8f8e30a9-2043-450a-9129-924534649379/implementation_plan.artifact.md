# Implementation Plan - Enhancing Signup Flow & Security

This plan focuses on fixing the welcome popup for Google Auth users, implementing password hashing for manual registration, and generating unique referral IDs in a specific format (`YTR####`).

## User Review Required

> [!IMPORTANT]
> - **Existing Passwords:** Once password hashing is enabled, new users will have hashed passwords. The existing `login.php` logic (`$isMatch = ($password === $user['password']) || password_verify($password, $user['password']);`) will continue to support both plain text (old users) and hashed (new users) passwords.

## Proposed Changes

### 1. Unique Referral ID Generation

#### [MODIFY] [db_config.php](file:///D:/Tube Task Project/backend/db_config.php)
- Add a helper function `generateUniqueReferCode($conn)` that creates a code like `YTR1234` and ensures it's unique in the `users` table.

#### [MODIFY] [register.php](file:///D:/Tube Task Project/backend/register.php)
- Use `generateUniqueReferCode()` to set the `refer_code` for new users.
- Implement `password_hash()` for the `password` field before saving to the database.

#### [MODIFY] [google_auth.php](file:///D:/Tube Task Project/backend/google_auth.php)
- Use `generateUniqueReferCode()` when registering a new Google user.
- Pass an additional flag `is_new_user` in the JSON response if the account was just created.

---

### 2. Welcome Popup for Google Auth

#### [MODIFY] [AuthResponse.java](file:///D:/Tube Task Project/app/src/main/java/com/shimuappstudio/tubetask/models/AuthResponse.java)
- Add a boolean field `is_new_user`.

#### [MODIFY] [LoginActivity.java](file:///D:/Tube Task Project/app/src/main/java/com/shimuappstudio/tubetask/LoginActivity.java) & [SignUpActivity.java](file:///D:/Tube Task Project/app/src/main/java/com/shimuappstudio/tubetask/SignUpActivity.java)
- Capture the `is_new_user` flag from the `googleAuth` response.
- If `is_new_user` is true, pass `show_welcome = true` when navigating to `CompleteProfileActivity` or `MainActivity`.

#### [MODIFY] [CompleteProfileActivity.java](file:///D:/Tube Task Project/app/src/main/java/com/shimuappstudio/tubetask/CompleteProfileActivity.java)
- Capture `show_welcome` from the starting intent and forward it to `MainActivity` upon successful completion.

---

### 3. Cleanup & Consistency

#### [MODIFY] [SignUpActivity.java](file:///D:/Tube Task Project/app/src/main/java/com/shimuappstudio/tubetask/SignUpActivity.java)
- Remove the client-side `generateReferCode()` method as the backend will now handle authoritative unique generation.

## Verification Plan

### Manual Verification
1. **Manual Signup:** Register a new user and check the DB to ensure the password is hashed and the refer code follows the `YTR####` format. Verify the Welcome Popup appears.
2. **Google Signup (New User):** Use a new Google account to sign up. Verify the user is created with a `YTR####` code and redirected to `CompleteProfileActivity`, then `MainActivity` with the Welcome Popup.
3. **Google Login (Existing User):** Sign in with an existing Google account. Verify the Welcome Popup does **not** appear.
4. **Avatar Check:** Verify the Google avatar is correctly shown in the toolbar.
