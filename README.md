# SC — Sheet Calculator (محاسبه وزن ورق)

محاسبه وزن ورق و فیلم پلیمری بر اساس **چگالی × ضخامت × طول × عرض**، در دو نسخه:

| پوشه | چیست | تکنولوژی |
|---|---|---|
| `android/` | اپ اندروید | Kotlin + Jetpack Compose (Material 3) |
| `web/` | نسخه وب برای PC و آیفون (قابل نصب روی صفحه اصلی، آفلاین) | HTML/CSS/JS خالص، بدون build |
| `.github/workflows/` | بیلد خودکار APK و انتشار نسخه وب | GitHub Actions |

## امکانات

- انتخاب جنس ورق از فهرست، **افزودن / ویرایش / حذف چگالی سفارشی** از داخل برنامه (ذخیره روی خود دستگاه)
- مقادیر پیش‌فرض: نایلکس HDPE ‏0.95، نایلون PA ‏1.15، LDPE ‏0.92، PP ‏0.90، PET ‏1.38، PVC ‏1.40 (قابل بازگردانی)
- واحد ضخامت µm / mm و واحد ابعاد mm / cm / m
- محاسبه زنده (بدون دکمه): وزن هر ورق (گرم)، تعداد در کیلو، گرماژ (g/m²)، و با وارد کردن تعداد ورق، وزن کل (کیلوگرم)
- پذیرش اعداد فارسی/عربی و ممیز `٫` یا `,`
- اشتراک‌گذاری نتیجه (واتس‌اپ، تلگرام، کپی …)
- حالت تاریک خودکار، راست‌چین کامل، فونت وزیرمتن
- نسخه وب: حفظ آخرین ورودی‌ها، کار آفلاین، نصب روی آیفون و PC مثل یک اپ

طراحی با اسکیل ui-ux-pro-max: سبک «Minimalism & Swiss»، پالت سرمه‌ای `#1E3A5F` + آبی `#2563EB` + سبز `#047857`، کنتراست ≥ 4.5:1، اهداف لمسی ≥ 44px. رنگ‌ها در `android/.../Theme.kt` و `web/style.css` یکسان هستند.

---

# راهنمای گیت‌هاب (قدم به قدم)

## ۱. ساخت ریپازیتوری

یک ریپازیتوری **خالی** بسازید (بدون README، بدون .gitignore، بدون License):

- آدرس پیشنهادی: `https://github.com/<نام‌کاربری‌شما>/sheet-calculator`
- اگر می‌خواهید نسخه وب رایگان روی GitHub Pages بالا بیاید، ریپو را **Public** بسازید (Pages برای ریپوی Private فقط در پلن پولی است). برای ریپوی Private هم بیلد APK کار می‌کند (۲۰۰۰ دقیقه رایگان در ماه، هر بیلد حدود ۵ دقیقه).

> یک ریپو برای هر دو بخش کافی است؛ پوشه‌های `android/` و `web/` جدا بیلد می‌شوند.

## ۲. فرستادن پروژه به گیت‌هاب

پروژه از قبل `git init` و commit شده. در PowerShell (به جای `USERNAME` نام کاربری خودتان):

```powershell
cd D:\sc
```

```powershell
git remote add origin https://github.com/USERNAME/sheet-calculator.git
```

```powershell
git push -u origin main
```

بار اول گیت‌هاب در مرورگر از شما لاگین می‌خواهد.

## ۳. گرفتن APK

با هر push که فایل‌های `android/` را تغییر دهد، بیلد خودکار شروع می‌شود:

1. در صفحه ریپو، تب **Actions** ← workflow به نام **Android APK** ← آخرین اجرا (تیک سبز).
2. پایین صفحه، بخش **Artifacts** ← فایل `sheet-calculator-…` را دانلود کنید (یک zip که APK داخلش است).
3. APK را به گوشی بفرستید و نصب کنید (نصب از منابع ناشناس را اجازه دهید).

برای بیلد دستی بدون push: تب Actions ← Android APK ← دکمه **Run workflow**.

## ۴. کلید امضا (یک بار — مهم)

بدون این مرحله هر بیلد با یک کلید موقت امضا می‌شود و **نسخه جدید روی نسخه قبلی نصب نمی‌شود** (باید اول اپ را پاک کنید). با یک کلید ثابت، آپدیت‌ها مستقیم نصب می‌شوند.

۱) ساخت کلید (یک بار؛ رمز و اطلاعاتی که می‌پرسد را وارد کنید و **فایل و رمز را جایی امن نگه دارید** — اگر گم شود دیگر نمی‌توانید آپدیت منتشر کنید):

```powershell
keytool -genkeypair -v -keystore $HOME\sc-release.jks -keyalg RSA -keysize 2048 -validity 10000 -alias sc
```

۲) کپی کلید به صورت Base64 در کلیپ‌بورد:

```powershell
[Convert]::ToBase64String([IO.File]::ReadAllBytes("$HOME\sc-release.jks")) | Set-Clipboard
```

۳) در گیت‌هاب: **Settings ← Secrets and variables ← Actions ← New repository secret** و این چهار مورد را بسازید:

| Name | Value |
|---|---|
| `KEYSTORE_BASE64` | متنی که در کلیپ‌بورد است (Ctrl+V) |
| `KEYSTORE_PASSWORD` | رمز keystore |
| `KEY_ALIAS` | `sc` |
| `KEY_PASSWORD` | رمز کلید (اگر جدا نپرسید، همان رمز keystore) |

از این به بعد همه APKها با کلید شما امضا می‌شوند. فایل `.jks` هرگز داخل ریپو نمی‌رود (در `.gitignore` است).

## ۵. انتشار نسخه رسمی (Release)

```powershell
git tag v2.0.0
```

```powershell
git push origin v2.0.0
```

Actions بیلد می‌گیرد و APK را در صفحه **Releases** ریپو قرار می‌دهد (لینک ثابت برای دانلود و اشتراک).

---

# نسخه وب

## راه ۱: GitHub Pages (رایگان، HTTPS، بدون سرور)

1. ریپو ← **Settings ← Pages** ← در قسمت **Source** گزینه **GitHub Actions** را انتخاب کنید.
2. تب Actions ← **Web (GitHub Pages)** ← **Run workflow** (یا هر push روی `web/`).
3. آدرس: `https://USERNAME.github.io/sheet-calculator/`

## راه ۲: سرور شخصی با Docker (یک دستور)

روی سرور لینوکس با Docker نصب‌شده:

```bash
git clone https://github.com/USERNAME/sheet-calculator.git
cd sheet-calculator/web
SITE_ADDRESS=calc.example.com docker compose up -d
```

- اگر دامنه دارید (رکورد A آن به IP سرور اشاره کند)، `SITE_ADDRESS` را دامنه بگذارید؛ Caddy خودش گواهی **HTTPS** می‌گیرد.
- بدون دامنه: فقط `docker compose up -d` ← روی `http://IP-سرور` باز می‌شود (بدون HTTPS، حالت آفلاین آیفون کار نمی‌کند ولی خود سایت کار می‌کند).
- آپدیت: `git pull` (فایل‌ها مستقیم سرو می‌شوند، ری‌استارت لازم نیست).

## راه ۳: هر هاست معمولی

محتوای پوشه `web/` را روی هر هاست استاتیک (cPanel، Nginx، …) کپی کنید. هیچ build یا دیتابیسی لازم نیست.

## نصب روی آیفون و PC

- **آیفون:** سایت را در **Safari** باز کنید ← دکمه Share ← **Add to Home Screen**. مثل اپ تمام‌صفحه باز می‌شود و آفلاین هم کار می‌کند (نیاز به HTTPS).
- **PC (Chrome / Edge):** آیکون نصب در نوار آدرس ← Install.

> چگالی‌های سفارشی در هر دستگاه/مرورگر جدا ذخیره می‌شوند.

---

# توسعه محلی

- **اندروید:** پوشه `android/` را در Android Studio باز کنید. یا از خط فرمان:
  ```powershell
  cd D:\sc\android; .\gradlew testDebugUnitTest assembleDebug
  ```
- **وب:**
  ```powershell
  python -m http.server 5173 -d D:\sc\web
  ```
  سپس `http://localhost:5173`. تست فرمول‌ها: `node web/test/calc.test.mjs`

فرمول در دو جا پیاده شده و باید هم‌خوان بماند: `android/app/src/main/java/com/daryapolymer/sc/Calc.kt` و `web/calc.js` (هر دو تست دارند).
