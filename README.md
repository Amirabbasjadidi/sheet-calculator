# SC — Sheet Calculator (محاسبه وزن پلاستیک)

[![Android APK](https://github.com/Amirabbasjadidi/sheet-calculator/actions/workflows/android.yml/badge.svg)](https://github.com/Amirabbasjadidi/sheet-calculator/actions/workflows/android.yml)
[![Web](https://github.com/Amirabbasjadidi/sheet-calculator/actions/workflows/web.yml/badge.svg)](https://amirabbasjadidi.github.io/sheet-calculator/)

محاسبه وزن پلاستیک (ورق و فیلم پلیمری) بر اساس **چگالی × ضخامت × طول × عرض**.

- **اندروید:** دانلود APK از [Releases](https://github.com/Amirabbasjadidi/sheet-calculator/releases/latest)
- **وب (PC و آیفون):** https://amirabbasjadidi.github.io/sheet-calculator/

## امکانات

- انتخاب جنس ورق و **افزودن / ویرایش / حذف چگالی سفارشی** از داخل برنامه
- چگالی‌های پیش‌فرض: HDPE ‏0.95، PA ‏1.15، LDPE ‏0.92، PP ‏0.90، PET ‏1.38، PVC ‏1.40
- واحد ضخامت µm / mm و واحد ابعاد mm / cm / m
- محاسبه زنده: وزن هر ورق، تعداد در کیلو، گرماژ (g/m²) و وزن کل برای تعداد دلخواه
- پذیرش اعداد فارسی و ممیز `٫` یا `,`
- اشتراک‌گذاری نتیجه، حالت تاریک، راست‌چین کامل، فونت وزیرمتن
- نسخه وب قابل نصب روی صفحه اصلی و کار آفلاین

## ساختار

| پوشه | تکنولوژی |
|---|---|
| `android/` | Kotlin + Jetpack Compose (Material 3) |
| `web/` | HTML / CSS / JS بدون build — قابل اجرا با `docker compose up -d` |

## License

[MIT](LICENSE)
