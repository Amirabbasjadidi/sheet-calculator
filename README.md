<div align="center">

<img src="docs/icon.png" width="96" alt="Sheet Calculator icon">

# Sheet Calculator

### محاسبه وزن پلاستیک

محاسبه سریع وزن ورق و فیلم پلاستیکی بر اساس **چگالی × ضخامت × طول × عرض**
<br>
*Fast weight calculator for plastic sheets & films — Android app and installable web app.*

[![Release](https://img.shields.io/github/v/release/Amirabbasjadidi/sheet-calculator?label=Release&color=1E3A5F)](https://github.com/Amirabbasjadidi/sheet-calculator/releases/latest)
[![Android build](https://github.com/Amirabbasjadidi/sheet-calculator/actions/workflows/android.yml/badge.svg)](https://github.com/Amirabbasjadidi/sheet-calculator/actions/workflows/android.yml)
[![Web](https://github.com/Amirabbasjadidi/sheet-calculator/actions/workflows/web.yml/badge.svg)](https://amirabbasjadidi.github.io/sheet-calculator/)
[![License: MIT](https://img.shields.io/badge/License-MIT-047857.svg)](LICENSE)

[**دانلود اپ اندروید**](https://github.com/Amirabbasjadidi/sheet-calculator/releases/latest) &nbsp;·&nbsp; [**نسخه وب (PC و آیفون)**](https://amirabbasjadidi.github.io/sheet-calculator/)

</div>

<div dir="rtl">

## تصاویر

<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="docs/screenshots/mobile-dark.png">
    <img src="docs/screenshots/mobile-light.png" width="720" alt="صفحه محاسبه و مدیریت چگالی‌ها در موبایل">
  </picture>
</p>

<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="docs/screenshots/desktop-dark.png">
    <img src="docs/screenshots/desktop-light.png" width="860" alt="نسخه وب در دسکتاپ">
  </picture>
</p>

## امکانات

**محاسبه**
- محاسبه زنده هم‌زمان با تایپ، بدون دکمه
- **وزن هر ورق** (گرم)، **تعداد در کیلو**، **گرماژ** (g/m²)
- وارد کردن تعداد ورق برای گرفتن **وزن کل سفارش** (کیلوگرم)
- واحد ضخامت: `µm` و `mm` — واحد ابعاد: `mm`، `cm` و `m`

**چگالی‌ها**
- فهرست آماده از پلاستیک‌های رایج
- **افزودن، ویرایش و حذف چگالی سفارشی** از داخل برنامه
- بازگردانی فهرست پیش‌فرض با یک دکمه

**راحتی کار**
- پذیرش اعداد فارسی (`۰٫۰۵`) و ممیز `٫` یا `,`
- اشتراک‌گذاری نتیجه در واتس‌اپ، تلگرام یا کپی
- حالت تاریک خودکار، کاملاً راست‌چین، فونت وزیرمتن
- نسخه وب: نصب روی صفحه اصلی، کار **آفلاین**، حفظ آخرین ورودی‌ها

## فرمول

```
وزن ورق (گرم)   = طول(cm) × عرض(cm) × ضخامت(cm) × چگالی(g/cm³)
تعداد در کیلو   = 1000 ÷ وزن ورق
گرماژ (g/m²)    = ضخامت(cm) × چگالی × 10000
وزن کل (کیلو)   = تعداد × وزن ورق ÷ 1000
```

**مثال:** ورق نایلکس ۱۰۰×۵۰ سانتی‌متر با ضخامت ۰٫۰۵ میلی‌متر ← **۲۳٫۷۵ گرم**، حدود **۴۲ عدد در کیلو**

## چگالی‌های پیش‌فرض

| ماده | چگالی (g/cm³) |
|---|:---:|
| نایلکس (HDPE) | 0.95 |
| نایلون (PA) | 1.15 |
| پلی‌اتیلن سبک (LDPE) | 0.92 |
| پلی‌پروپیلن (PP) | 0.90 |
| پت (PET) | 1.38 |
| پی‌وی‌سی (PVC) | 1.40 |

## نصب

| دستگاه | روش |
|---|---|
| **اندروید** (۸ به بالا) | فایل APK را از [Releases](https://github.com/Amirabbasjadidi/sheet-calculator/releases/latest) دانلود و نصب کنید |
| **آیفون** | [نسخه وب](https://amirabbasjadidi.github.io/sheet-calculator/) را در Safari باز کنید ← Share ← **Add to Home Screen** |
| **ویندوز / مک** | نسخه وب را در Chrome یا Edge باز کنید ← آیکون **Install** در نوار آدرس |

### راه‌اندازی نسخه وب روی سرور شخصی

پوشه `web/` کاملاً استاتیک است. با Docker و یک دستور (HTTPS خودکار با Caddy):

```bash
cd web
SITE_ADDRESS=calc.example.com docker compose up -d
```

یا محتوای `web/` را روی هر هاست استاتیکی کپی کنید.

## ساختار پروژه

```
sheet-calculator/
├── android/     اپ اندروید — Kotlin · Jetpack Compose · Material 3
├── web/         نسخه وب — HTML · CSS · JavaScript (PWA، بدون build)
└── .github/     بیلد خودکار APK و انتشار نسخه وب با GitHub Actions
```

## بیلد

```bash
# اندروید (JDK 17+ و Android SDK)
cd android && ./gradlew testDebugUnitTest assembleRelease

# وب
python -m http.server -d web 8080
node web/test/calc.test.mjs
```

## مجوز

منتشر شده تحت مجوز [MIT](LICENSE).

</div>
