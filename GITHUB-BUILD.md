# ساخت APK فقط با GitHub (بدون Android Studio)

## ۱. ساخت ریپازیتوری

1. برو به [github.com/new](https://github.com/new)
2. نام: مثلاً `MatKey`
3. Public یا Private — فرقی ندارد
4. **README اضافه نکن** (پروژه خودش README دارد)
5. Create repository

## ۲. آپلود پروژه

### روش آسان (از سایت GitHub)

1. داخل ریپوی خالی روی **uploading an existing file** بزن
2. **همه محتویات پوشه `MatKey`** را بکش داخل صفحه  
   (یعنی `app`، `.github`، `build.gradle.kts`، `settings.gradle.kts` و بقیه — نه خود پوشه MatKey به‌صورت تو در تو)
3. Commit changes

### روش با Git (اگر نصب داری)

```bash
cd MatKey
git init
git add .
git commit -m "MatKey v1.2.0"
git branch -M main
git remote add origin https://github.com/YOUR_USER/MatKey.git
git push -u origin main
```

## ۳. اجرای Workflow و گرفتن APK

1. برو به تب **Actions** در ریپو
2. workflow با نام **MatKey Android Build** را ببین
3. اگر خودکار اجرا نشده، **Run workflow** بزن
4. صبر کن تا سبز شود (معمولاً ۲–۵ دقیقه)
5. روی همان run کلیک کن
6. پایین صفحه بخش **Artifacts** → **MatKey-debug-apk** را دانلود کن
7. زیپ را باز کن → فایل `app-debug.apk` را روی گوشی نصب کن

## ۴. نصب روی گوشی

1. APK را باز کن و نصب کن (ممکن است «منابع ناشناس» را یک‌بار اجازه بدهی)
2. اپ MatKey را باز کن
3. **فعال‌سازی کیبورد** → MatKey را روشن کن
4. **انتخاب به‌عنوان پیش‌فرض** → MatKey را انتخاب کن
5. در هر فیلد متنی تایپ کن

## نکات

- مسیر workflow باید دقیقاً باشد:  
  `.github/workflows/build-apk.yml`
- اگر بیلد قرمز شد، لاگ Actions را باز کن و متن خطا را بفرست تا درست شود.
- این APK نسخه **Debug** است و برای تست کافی است. برای انتشار فروشگاه باید کلید امضا (keystore) اضافه شود.
EOF
