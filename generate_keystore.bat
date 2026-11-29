@echo off
REM Generate debug keystore for Android3105
keytool -genkeypair ^
    -keystore app\debug.keystore ^
    -alias androiddebugkey ^
    -storepass android ^
    -keypass android ^
    -keyalg RSA ^
    -keysize 2048 ^
    -validity 10000 ^
    -dname "CN=Android Debug,O=Android,C=US"

echo.
echo Debug keystore generated at app/debug.keystore
echo Store password: android
echo Key password: android
pause