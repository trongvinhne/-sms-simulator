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
adb shell am start -W -a android.intent.action.SENDTO -d "sms:0912345678" --es sms_body "xin chao" \
  || fail "không mở được liên kết sms:"
sleep 2
adb shell dumpsys activity activities | grep -m3 "mResumedActivity\|topResumedActivity"
adb shell dumpsys activity activities | grep -q "$PKG/.ChatActivity" || fail "ChatActivity không hiện ra từ sms:"

echo "== Thành phần SMS mà hệ thống nhận diện =="
adb shell cmd package query-receivers --brief -a android.provider.Telephony.SMS_DELIVER | tee /tmp/r1.txt
grep -q "$PKG" /tmp/r1.txt || fail "SMS_DELIVER receiver không được nhận diện"
adb shell cmd package query-receivers --brief -a android.provider.Telephony.WAP_PUSH_DELIVER | tee /tmp/r2.txt
grep -q "$PKG" /tmp/r2.txt || fail "WAP_PUSH_DELIVER receiver không được nhận diện"
adb shell cmd package query-services --brief -a android.intent.action.RESPOND_VIA_MESSAGE -d sms:123 | tee /tmp/r3.txt
grep -q "$PKG" /tmp/r3.txt || fail "RESPOND_VIA_MESSAGE service không được nhận diện"

echo "== Vai trò SMS: người giữ vai trò trước khi gán =="
adb shell cmd role get-role-holders --user 0 android.app.role.SMS

echo "== Gán ứng dụng làm SMS mặc định =="
adb shell cmd role add-role-holder --user 0 android.app.role.SMS "$PKG"
sleep 3
HOLDERS=$(adb shell cmd role get-role-holders --user 0 android.app.role.SMS | tr -d '\r')
echo "Người giữ vai trò SMS: $HOLDERS"
echo "$HOLDERS" | grep -q "$PKG" || fail "ứng dụng chưa trở thành SMS mặc định"
echo "sms_default_application = $(adb shell settings get secure sms_default_application | tr -d '\r')"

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
