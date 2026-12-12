#!/usr/bin/env bash
# Chạy trên giả lập Android 11 (API 30): cài APK, mở app, thử gán vai trò SMS mặc định.
# Dùng: scripts/emulator-test.sh <đường-dẫn-apk>
set -u
APK="$1"
PKG=com.example.smssimulator
FAIL=0
fail() { echo "FAIL: $*"; FAIL=1; }

echo "== Phiên bản Android =="
adb shell getprop ro.build.version.release
adb shell getprop ro.build.version.sdk

echo "== Cài đặt APK =="
adb install -r "$APK" || { echo "FAIL: không cài được APK"; exit 1; }
adb shell pm list packages | grep -q "$PKG" || fail "gói không có trong danh sách"

echo "== Quyền người dùng đã xin (phải trống) =="
adb shell dumpsys package "$PKG" | sed -n '/requested permissions:/,/install permissions:/p'

echo "== Mở ứng dụng =="
adb logcat -c
adb shell am start -W -n "$PKG/.MainActivity" || fail "không mở được MainActivity"
sleep 3
adb shell pidof "$PKG" >/dev/null || fail "ứng dụng không chạy"

echo "== Mở liên kết sms: (chỉ điền sẵn, không gửi) =="
adb shell cmd package query-activities --brief -a android.intent.action.SENDTO -c android.intent.category.DEFAULT -d sms:0912345678 | tee /tmp/r0.txt
grep -q "$PKG" /tmp/r0.txt || fail "SENDTO sms: không liệt kê ứng dụng"
adb shell am start -W -n "$PKG/.ChatActivity" -a android.intent.action.SENDTO -d "sms:0912345678" --es sms_body xin_chao \
  || fail "không mở được liên kết sms:"
sleep 2
adb shell dumpsys activity activities | grep -m3 "mResumedActivity\|topResumedActivity"
adb shell dumpsys activity activities | grep -q "$PKG/.ChatActivity" || fail "ChatActivity không hiện ra từ sms:"

echo "== Thành phần SMS mà hệ thống nhận diện =="
adb shell cmd package query-receivers --brief -a android.provider.Telephony.SMS_DELIVER | tee /tmp/r1.txt
grep -q "$PKG" /tmp/r1.txt || fail "SMS_DELIVER receiver không được nhận diện"
adb shell cmd package query-receivers --brief -a android.provider.Telephony.WAP_PUSH_DELIVER -t application/vnd.wap.mms-message | tee /tmp/r2.txt
grep -q "$PKG" /tmp/r2.txt || fail "WAP_PUSH_DELIVER receiver không được nhận diện"
adb shell cmd package query-services --brief -a android.intent.action.RESPOND_VIA_MESSAGE -d sms:123 | tee /tmp/r3.txt
grep -q "$PKG" /tmp/r3.txt || fail "RESPOND_VIA_MESSAGE service không được nhận diện"

role_dump() { adb shell dumpsys role | tr -d '\r' | grep -A4 "android.app.role.SMS"; }
echo "== Vai trò SMS trước khi gán =="
role_dump

echo "== Gán ứng dụng làm SMS mặc định =="
adb shell cmd role add-role-holder --user 0 android.app.role.SMS "$PKG"
sleep 3
echo "== Vai trò SMS sau khi gán =="
role_dump
role_dump | grep -q "$PKG" || fail "ứng dụng chưa trở thành SMS mặc định"

echo "== Mở lại ứng dụng khi đã là mặc định =="
adb logcat -c
adb shell am start -W -n "$PKG/.MainActivity" || fail "không mở được app sau khi là mặc định"
sleep 3
adb shell pidof "$PKG" >/dev/null || fail "ứng dụng sập sau khi là mặc định"

echo "== Gỡ cài đặt sạch =="
adb uninstall "$PKG" || fail "gỡ cài đặt thất bại"

echo "== Lỗi sập trong logcat =="
if adb logcat -d | grep -E "FATAL EXCEPTION.*|AndroidRuntime: .*$PKG" ; then
  fail "có lỗi sập"
fi

if [ "$FAIL" -ne 0 ]; then echo "KẾT QUẢ: THẤT BẠI"; exit 1; fi
echo "KẾT QUẢ: THÀNH CÔNG"
