# موتور J2ME Loader — کارهای باقی‌مانده

1. دریافت سورس رسمی از https://github.com/nikita36078/J2ME-Loader
2. ادغام ماژول‌های اصلی `app` و `dexlib` و وابستگی‌های native، نه صرفاً افزودن یک Intent.
3. حفظ فایل LICENSE و اعلان‌های Apache-2.0.
4. جایگزینی Toast در `MainActivity` با فراخوانی داخلی Activity/Renderer موتور و ارسال URI/مسیر JAR.
5. ساخت لایه کنترلر سگا: D-pad و A/B/C/Start باید به keycode mapping موتور متصل شوند؛ mapping پیش‌فرض برای هر بازی ذخیره شود.
6. تست واقعی God of War روی دستگاه و بررسی تصویر، صدا، ورودی، pause/resume و چرخش.
