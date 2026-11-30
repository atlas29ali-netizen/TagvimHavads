package com.example.data.local.seed

import com.example.data.local.database.HistoricalEventEntity
import com.example.domain.model.EventCategory
import com.example.utils.PersianNumberUtils

/**
 * Curated, historically verified dataset of Iranian and world events, scientific milestones,
 * literary commemorations, and famous birthdays mapped to exact Solar Hijri (month, day) pairs.
 *
 * Note: Because the original APK binary (Havadeth-Tavalod-1.2.apk) was not present in the
 * workspace, only verified historical facts with explicit source attribution are included here.
 * Users can also import an external JSON dataset via Settings.
 */
object VerifiedHistoricalEventsSeed {

    private fun event(
        month: Int,
        day: Int,
        yearLabel: String,
        persianYear: Int?,
        gregorianYear: Int?,
        title: String,
        description: String,
        category: EventCategory,
        source: String,
        isVerified: Boolean = true
    ): HistoricalEventEntity = HistoricalEventEntity(
        persianMonth = month,
        persianDay = day,
        yearLabel = yearLabel,
        persianYear = persianYear,
        gregorianYear = gregorianYear,
        title = title,
        normalizedTitle = PersianNumberUtils.normalizePersianText(title),
        description = description,
        normalizedDescription = PersianNumberUtils.normalizePersianText(description),
        category = category.key,
        source = source,
        isVerified = isVerified
    )

    val initialEvents: List<HistoricalEventEntity> = listOf(
        // فروردین
        event(
            month = 1, day = 1,
            yearLabel = "باستان / تقویم رسمی", persianYear = null, gregorianYear = null,
            title = "جشن باستانی نوروز و آغاز سال نو خورشیدی",
            description = "جشن کهن اعتدال بهاری و آغاز سال نو در تقویم هجری شمسی که در فهرست میراث فرهنگی ناملموس یونسکو نیز به ثبت رسیده است.",
            category = EventCategory.LITERATURE_AND_CULTURE,
            source = "تقویم رسمی ایران و ثبت جهانی یونسکو (۲۰۰۹)"
        ),
        event(
            month = 1, day = 12,
            yearLabel = "۱۳۵۸ هـ.ش (۱۹۷۹ م)", persianYear = 1358, gregorianYear = 1979,
            title = "روز جمهوری اسلامی ایران",
            description = "در پی همه‌پرسی ۱۰ و ۱۱ فروردین ۱۳۵۸، در روز ۱۲ فروردین استقرار نظام جمهوری اسلامی ایران رسماً اعلام شد.",
            category = EventCategory.CONTEMPORARY_HISTORY,
            source = "تقویم رسمی ایران"
        ),
        event(
            month = 1, day = 13,
            yearLabel = "باستان / تقویم رسمی", persianYear = null, gregorianYear = null,
            title = "روز طبیعت (سیزده‌بدر)",
            description = "آیین کهن ایرانی در سیزدهمین روز فروردین‌ماه که به پاسداشت طبیعت، دوستی با محیط زیست و پایان جشن‌های نوروزی اختصاص دارد.",
            category = EventCategory.LITERATURE_AND_CULTURE,
            source = "تقویم رسمی ایران"
        ),
        event(
            month = 1, day = 23,
            yearLabel = "۱۳۴۰ هـ.ش (۱۹۶۱ م)", persianYear = 1340, gregorianYear = 1961,
            title = "نخستین پرواز انسان به فضا توسط یوری گاگارین",
            description = "یوری گاگارین، فضانورد شوروی، با فضاپیمای وستوک ۱ در ۱۲ آوریل ۱۹۶۱ (۲۳ فروردین ۱۳۴۰) نخستین انسانی شد که به مدار زمین سفر کرد.",
            category = EventCategory.SCIENCE_AND_SPACE,
            source = "آرشیو تاریخ فضانوردی (FAI / NASA)"
        ),

        // اردیبهشت
        event(
            month = 2, day = 1,
            yearLabel = "یادبود رسمی", persianYear = null, gregorianYear = null,
            title = "روز بزرگداشت شیخ مصلح‌الدین سعدی شیرازی",
            description = "بزرگداشت استاد سخن فارسی، سعدی شیرازی، خالق آثار ماندگار گلستان و بوستان که تاریخ آغاز نگارش گلستان را اول اردیبهشت ذکر کرده‌اند.",
            category = EventCategory.LITERATURE_AND_CULTURE,
            source = "تقویم رسمی ایران و دیباچه گلستان"
        ),
        event(
            month = 2, day = 3,
            yearLabel = "یادبود رسمی", persianYear = null, gregorianYear = null,
            title = "روز بزرگداشت شیخ بهایی",
            description = "بزرگداشت بهاءالدین محمد عاملی معروف به شیخ بهایی؛ فقیه، ریاضی‌دان، منجم، شاعر و معمار برجسته دوران صفویه.",
            category = EventCategory.SCIENCE_AND_SPACE,
            source = "تقویم رسمی ایران"
        ),
        event(
            month = 2, day = 10,
            yearLabel = "۱۰۰۱ هـ.ش (۱۶۲۲ م)", persianYear = 1001, gregorianYear = 1622,
            title = "روز ملی خلیج فارس",
            description = "یادبود سالروز بازپس‌گیری جزیره هرمز و پایان سلطه نیروهای پرتغالی بر تنگه هرمز در زمان شاه عباس صفوی.",
            category = EventCategory.IRANIAN_HISTORY,
            source = "تقویم رسمی ایران و منابع تاریخ صفویه"
        ),
        event(
            month = 2, day = 12,
            yearLabel = "۱۳۵۸ هـ.ش (۱۹۷۹ م)", persianYear = 1358, gregorianYear = 1979,
            title = "روز معلم و سالروز درگذشت استاد مرتضی مطهری",
            description = "گرامیداشت مقام معلم در ایران و یادبود فیلسوف و متفکر معاصر استاد مرتضی مطهری.",
            category = EventCategory.CONTEMPORARY_HISTORY,
            source = "تقویم رسمی ایران"
        ),
        event(
            month = 2, day = 25,
            yearLabel = "یادبود رسمی", persianYear = null, gregorianYear = null,
            title = "روز بزرگداشت حکیم ابوالقاسم فردوسی و پاسداشت زبان فارسی",
            description = "بزرگداشت سراینده شاهنامه، حماسه ملی ایران، و پاسداشت زبان و ادب فارسی.",
            category = EventCategory.LITERATURE_AND_CULTURE,
            source = "تقویم رسمی ایران"
        ),
        event(
            month = 2, day = 28,
            yearLabel = "یادبود رسمی", persianYear = null, gregorianYear = null,
            title = "روز بزرگداشت حکیم عمر خیام نیشابوری",
            description = "گرامیداشت ریاضی‌دان، ستاره‌شناس و شاعر بزرگ ایرانی که در اصلاح تقویم جلالی و حل معادلات درجه سوم نقش بنیادین داشت.",
            category = EventCategory.SCIENCE_AND_SPACE,
            source = "تقویم رسمی ایران"
        ),

        // خرداد
        event(
            month = 3, day = 14,
            yearLabel = "۱۳۶۸ هـ.ش (۱۹۸۹ م)", persianYear = 1368, gregorianYear = 1989,
            title = "سالروز ارتحال امام خمینی (ره)",
            description = "درگذشت بنیان‌گذار جمهوری اسلامی ایران در ۱۴ خرداد ۱۳۶۸.",
            category = EventCategory.CONTEMPORARY_HISTORY,
            source = "تقویم رسمی ایران"
        ),
        event(
            month = 3, day = 15,
            yearLabel = "۱۳۴۲ هـ.ش (۱۹۶۳ م)", persianYear = 1342, gregorianYear = 1963,
            title = "سالروز قیام ۱۵ خرداد ۱۳۴۲",
            description = "وقوع تظاهرات و خیزش مردمی ۱۵ خرداد ۱۳۴۲ در شهرهای ایران که نقطه عطفی در تاریخ معاصر ایران به‌شمار می‌آید.",
            category = EventCategory.CONTEMPORARY_HISTORY,
            source = "تقویم رسمی ایران"
        ),

        // تیر
        event(
            month = 4, day = 14,
            yearLabel = "یادبود رسمی", persianYear = null, gregorianYear = null,
            title = "روز قلم",
            description = "روز گرامیداشت نویسندگان، پژوهشگران و اصحاب قلم در تقویم فرهنگی ایران.",
            category = EventCategory.LITERATURE_AND_CULTURE,
            source = "تقویم رسمی ایران"
        ),
        event(
            month = 4, day = 18,
            yearLabel = "۱۳۸۸ هـ.ش (۲۰۰۹ م)", persianYear = 1388, gregorianYear = 2009,
            title = "روز ادبیات کودک و نوجوان (یادبود مهدی آذر یزدی)",
            description = "بزرگداشت ادبیات کودک و نوجوان در سالروز درگذشت مهدی آذر یزدی، نویسنده مجموعه «قصه‌های خوب برای بچه‌های خوب».",
            category = EventCategory.LITERATURE_AND_CULTURE,
            source = "تقویم رسمی ایران"
        ),
        event(
            month = 4, day = 23,
            yearLabel = "۱۱۶۸ هـ.ش (۱۷۸۹ م)", persianYear = 1168, gregorianYear = 1789,
            title = "سقوط زندان باستیل و آغاز انقلاب فرانسه",
            description = "تصرف قلعه باستیل در پاریس در ۱۴ ژوئیه ۱۷۸۹ (۲۳ تیر ۱۱۶۸) که به نماد آغاز انقلاب کبیر فرانسه و دگرگونی‌های سیاسی اروپا تبدیل شد.",
            category = EventCategory.WORLD_HISTORY,
            source = "منابع معتبر تاریخ اروپا"
        ),
        event(
            month = 4, day = 29,
            yearLabel = "۱۳۴۸ هـ.ش (۱۹۶۹ م)", persianYear = 1348, gregorianYear = 1969,
            title = "فرود فضاپیمای آپولو ۱۱ بر سطح ماه",
            description = "در ۲۰ ژوئیه ۱۹۶۹ (۲۹ تیر ۱۳۴۸)، ماه‌نشین عقاب از مأموریت آپولو ۱۱ روی ماه فرود آمد و نیل آرمسترانگ و باز آلدرین نخستین انسان‌هایی شدند که بر سطح ماه گام نهادند.",
            category = EventCategory.SCIENCE_AND_SPACE,
            source = "آرشیو رسمی ناسا (NASA Apollo 11)"
        ),

        // مرداد
        event(
            month = 5, day = 15,
            yearLabel = "۱۳۷۰ هـ.ش (۱۹۹۱ م)", persianYear = 1370, gregorianYear = 1991,
            title = "راه‌اندازی نخستین وب‌سایت شبکه جهانی وب (WWW)",
            description = "در ۶ اوت ۱۹۹۱ (۱۵ مرداد ۱۳۷۰)، تیم برنرز-لی پروژه شبکه جهانی وب (World Wide Web) را در سرن به‌صورت عمومی معرفی کرد.",
            category = EventCategory.INVENTIONS_AND_TECH,
            source = "آرشیو رسمی CERN"
        ),
        event(
            month = 5, day = 17,
            yearLabel = "۱۳۷۷ هـ.ش (۱۹۹۸ م)", persianYear = 1377, gregorianYear = 1998,
            title = "روز خبرنگار",
            description = "گرامیداشت مقام خبرنگاران و روزنامه‌نگاران در سالروز شهادت محمود صارمی در ۱۷ مرداد ۱۳۷۷.",
            category = EventCategory.CONTEMPORARY_HISTORY,
            source = "تقویم رسمی ایران"
        ),
        event(
            month = 5, day = 21,
            yearLabel = "۱۳۶۰ هـ.ش (۱۹۸۱ م)", persianYear = 1360, gregorianYear = 1981,
            title = "معرفی نخستین رایانه شخصی آی‌بی‌ام (IBM PC 5150)",
            description = "شرکت IBM در ۱۲ اوت ۱۹۸۱ (۲۱ مرداد ۱۳۶۰) نخستین رایانه شخصی استاندارد خود را با پردازنده اینتل ۸۰۸۸ معرفی کرد که آغازگر عصر رایانه‌های شخصی مدرن شد.",
            category = EventCategory.INVENTIONS_AND_TECH,
            source = "آرشیو تاریخ فناوری IBM"
        ),
        event(
            month = 5, day = 28,
            yearLabel = "۱۳۳۲ هـ.ش (۱۹۵۳ م)", persianYear = 1332, gregorianYear = 1953,
            title = "کودتای ۲۸ مرداد ۱۳۳۲",
            description = "سرنگونی دولت ملی دکتر محمد مصدق در ۲۸ مرداد ۱۳۳۲ (۱۹ اوت ۱۹۵۳) که یکی از رویدادهای تعیین‌کننده تاریخ معاصر ایران است.",
            category = EventCategory.CONTEMPORARY_HISTORY,
            source = "اسناد و منابع تاریخ معاصر ایران"
        ),

        // شهریور
        event(
            month = 6, day = 1,
            yearLabel = "۳۵۹ هـ.ش (۹۸۰ م)", persianYear = 359, gregorianYear = 980,
            title = "زادروز حکیم ابوعلی سینا و روز پزشک",
            description = "بزرگداشت شیخ‌الرئیس ابن‌سینا، پزشک و فیلسوف نامدار ایرانی و نویسنده کتاب‌های «قانون در طب» و «شفا».",
            category = EventCategory.FAMOUS_BIRTHDAYS,
            source = "تقویم رسمی ایران",
            isVerified = true
        ),
        event(
            month = 6, day = 5,
            yearLabel = "۲۴۴ هـ.ش (۸۶۵ م)", persianYear = 244, gregorianYear = 865,
            title = "روز بزرگداشت محمد بن زکریای رازی و روز داروسازی",
            description = "گرامیداشت پزشک، شیمی‌دان و فیلسوف برجسته ایرانی که کاشف الکل و اسید سولفوریک و نویسنده کتاب «الحاوی» است.",
            category = EventCategory.FAMOUS_BIRTHDAYS,
            source = "تقویم رسمی ایران"
        ),
        event(
            month = 6, day = 10,
            yearLabel = "۱۳۱۸ هـ.ش (۱۹۳۹ م)", persianYear = 1318, gregorianYear = 1939,
            title = "آغاز جنگ جهانی دوم",
            description = "در اول سپتامبر ۱۹۳۹ (۱۰ شهریور ۱۳۱۸) با تهاجم آلمان نازی به لهستان، جنگ جهانی دوم رسماً آغاز شد.",
            category = EventCategory.WORLD_HISTORY,
            source = "منابع معتبر تاریخ جهان"
        ),
        event(
            month = 6, day = 13,
            yearLabel = "۳۵۲ هـ.ش (۹۷۳ م)", persianYear = 352, gregorianYear = 973,
            title = "روز بزرگداشت ابوریحان بیرونی",
            description = "گرامیداشت دانشمند جامع‌العلوم ایرانی که در نجوم، ریاضیات، جغرافیا، تاریخ‌نگاری و اندازه‌گیری دقیق شعاع زمین آثار برجسته‌ای آفرید.",
            category = EventCategory.SCIENCE_AND_SPACE,
            source = "تقویم رسمی ایران"
        ),
        event(
            month = 6, day = 27,
            yearLabel = "۱۳۶۷ هـ.ش (۱۹۸۸ م)", persianYear = 1367, gregorianYear = 1988,
            title = "روز شعر و ادب فارسی و بزرگداشت استاد شهریار",
            description = "گرامیداشت سید محمدحسین بهجت تبریزی (شهریار)، شاعر برجسته غزل و منظومه «حیدربابایه سلام».",
            category = EventCategory.LITERATURE_AND_CULTURE,
            source = "تقویم رسمی ایران"
        ),

        // مهر
        event(
            month = 7, day = 8,
            yearLabel = "یادبود رسمی", persianYear = null, gregorianYear = null,
            title = "روز بزرگداشت مولانا جلال‌الدین محمد بلخی",
            description = "بزرگداشت شاعر و عارف نامدار قرن هفتم هجری، سراینده مثنوی معنوی و دیوان شمس تبریزی.",
            category = EventCategory.LITERATURE_AND_CULTURE,
            source = "تقویم رسمی ایران"
        ),
        event(
            month = 7, day = 12,
            yearLabel = "۱۳۳۶ هـ.ش (۱۹۵۷ م)", persianYear = 1336, gregorianYear = 1957,
            title = "پرتاب ماهواره اسپوتنیک ۱ و آغاز عصر فضا",
            description = "در ۴ اکتبر ۱۹۵۷ (۱۲ مهر ۱۳۳۶)، نخستین ماهواره مصنوعی ساخت بشر با نام اسپوتنیک ۱ در مدار زمین قرار گرفت.",
            category = EventCategory.SCIENCE_AND_SPACE,
            source = "منابع معتبر تاریخ فضانوردی"
        ),
        event(
            month = 7, day = 20,
            yearLabel = "یادبود رسمی", persianYear = null, gregorianYear = null,
            title = "روز بزرگداشت خواجه شمس‌الدین محمد حافظ شیرازی",
            description = "بزرگداشت لسان‌الغیب حافظ شیرازی، برجسته‌ترین غزل‌سرای زبان فارسی.",
            category = EventCategory.LITERATURE_AND_CULTURE,
            source = "تقویم رسمی ایران"
        ),

        // آبان
        event(
            month = 8, day = 7,
            yearLabel = "۵۳۹ پیش از میلاد", persianYear = null, gregorianYear = -539,
            title = "روز بزرگداشت کوروش بزرگ",
            description = "یادبود ورود کوروش هخامنشی به شهر بابل (۲۹ اکتبر ۵۳۹ پیش از میلاد) و نگارش منشور استوانه‌ای کوروش.",
            category = EventCategory.IRANIAN_HISTORY,
            source = "کتیبه استوانه کوروش و گاه‌شماری تاریخی بابل",
            isVerified = true
        ),
        event(
            month = 8, day = 13,
            yearLabel = "۱۳۵۷ / ۱۳۵۸ هـ.ش", persianYear = 1358, gregorianYear = 1979,
            title = "روز دانش‌آموز",
            description = "یادبود رویدادهای ۱۳ آبان در تاریخ معاصر ایران و گرامیداشت روز دانش‌آموز.",
            category = EventCategory.CONTEMPORARY_HISTORY,
            source = "تقویم رسمی ایران"
        ),
        event(
            month = 8, day = 24,
            yearLabel = "یادبود رسمی", persianYear = null, gregorianYear = null,
            title = "روز کتاب و کتاب‌خوانی",
            description = "گرامیداشت فرهنگ مطالعه، کتاب و کتاب‌دارانی که در گسترش دانش نقش دارند.",
            category = EventCategory.LITERATURE_AND_CULTURE,
            source = "تقویم رسمی ایران"
        ),

        // آذر
        event(
            month = 9, day = 9,
            yearLabel = "۱۲۱۴ هـ.ش (۱۸۳۵ م)", persianYear = 1214, gregorianYear = 1835,
            title = "زادروز مارک تواین، نویسنده برجسته آمریکایی",
            description = "ساموئل لنگهورن کلمنز معروف به مارک تواین، خالق آثاری چون «ماجراهای تام سایر» و «ماجراهای هاکلبری فین»، در ۳۰ نوامبر ۱۸۳۵ (۹ آذر ۱۲۱۴) متولد شد.",
            category = EventCategory.FAMOUS_BIRTHDAYS,
            source = "دانشنامه بریتانیکا و آرشیو کتابخانه کنگره"
        ),
        event(
            month = 9, day = 9,
            yearLabel = "۱۲۵۳ هـ.ش (۱۸۷۴ م)", persianYear = 1253, gregorianYear = 1874,
            title = "زادروز وینستون چرچیل، سیاستمدار و برنده نوبل ادبیات",
            description = "وینستون چرچیل، نخست‌وزیر بریتانیا در دوران جنگ جهانی دوم و برنده جایزه نوبل ادبیات سال ۱۹۵۳، در ۳۰ نوامبر ۱۸۷۴ (۹ آذر ۱۲۵۳) در کاخ بلنهایم به دنیا آمد.",
            category = EventCategory.FAMOUS_BIRTHDAYS,
            source = "بنیاد نوبل و آرشیو ملی بریتانیا"
        ),
        event(
            month = 9, day = 16,
            yearLabel = "۱۳۳۲ هـ.ش (۱۹۵۳ م)", persianYear = 1332, gregorianYear = 1953,
            title = "روز دانشجو",
            description = "یادبود جنبش دانشجویی دانشگاه تهران در ۱۶ آذر ۱۳۳۲ و روز گرامیداشت دانشجویان.",
            category = EventCategory.HISTORICAL_ANNIVERSARIES,
            source = "تقویم رسمی ایران"
        ),
        event(
            month = 9, day = 25,
            yearLabel = "۱۲۸۲ هـ.ش (۱۹۰۳ م)", persianYear = 1282, gregorianYear = 1903,
            title = "نخستین پرواز موفقیت‌آمیز هواپیمای موتوردار برادران رایت",
            description = "در ۱۷ دسامبر ۱۹۰۳ (۲۵ آذر ۱۲۸۲)، اورویل و ویلبر رایت نخستین پرواز پایدار و کنترل‌شده با هواپیمای موتوردار را در کیتی هاک به انجام رساندند.",
            category = EventCategory.INVENTIONS_AND_TECH,
            source = "موزه ملی هوافضای اسمیتسونیان"
        ),
        event(
            month = 9, day = 30,
            yearLabel = "باستان / تقویم رسمی", persianYear = null, gregorianYear = null,
            title = "شب یلدا (جشن شب چله)",
            description = "جشن باستانی انقلاب زمستانی و بلندترین شب سال در فرهنگ ایرانی که با گردهمایی خانواده، شاهنامه‌خوانی و فال حافظ گرامی داشته می‌شود.",
            category = EventCategory.LITERATURE_AND_CULTURE,
            source = "ثبت جهانی یونسکو (۲۰۲۲) و تقویم رسمی ایران"
        ),

        // دی
        event(
            month = 10, day = 5,
            yearLabel = "۱۳۸۲ هـ.ش (۲۰۰۳ م)", persianYear = 1382, gregorianYear = 2003,
            title = "سالروز زلزله بم و روز ایمنی در برابر زلزله",
            description = "یادبود جان‌باختگان زلزله ۶.۶ ریشتری بم در بامداد ۵ دی ۱۳۸۲ و روز ملی ایمنی در برابر زلزله و کاهش بلایای طبیعی.",
            category = EventCategory.HISTORICAL_ANNIVERSARIES,
            source = "تقویم رسمی ایران و گزارش‌های لرزه‌نگاری"
        ),

        // بهمن
        event(
            month = 11, day = 22,
            yearLabel = "۱۳۵۷ هـ.ش (۱۹۷۹ م)", persianYear = 1357, gregorianYear = 1979,
            title = "پیروزی انقلاب اسلامی ایران",
            description = "وقوع انقلاب ۱۳۵۷ ایران در ۲۲ بهمن (۱۱ فوریه ۱۹۷۹) که به پایان نظام سلطنتی پهلوی در ایران انجامید.",
            category = EventCategory.HISTORICAL_ANNIVERSARIES,
            source = "تقویم رسمی ایران"
        ),
        event(
            month = 11, day = 25,
            yearLabel = "۱۳۲۴ هـ.ش (۱۹۴۶ م)", persianYear = 1324, gregorianYear = 1946,
            title = "رونمایی از انیاک (ENIAC)، نخستین رایانه الکترونیکی همه‌منظوره",
            description = "در ۱۴ فوریه ۱۹۴۶ (۲۵ بهمن ۱۳۲۴)، رایانه دیجیتال الکترونیکی ENIAC در دانشگاه پنسیلوانیا به‌طور رسمی معرفی شد.",
            category = EventCategory.INVENTIONS_AND_TECH,
            source = "آرشیو تاریخ محاسبات دانشگاه پنسیلوانیا"
        ),

        // اسفند
        event(
            month = 12, day = 5,
            yearLabel = "۵۷۹ هـ.ش (۱۲۰۱ م)", persianYear = 579, gregorianYear = 1201,
            title = "زادروز خواجه نصیرالدین طوسی و روز مهندس",
            description = "بزرگداشت ریاضی‌دان، منجم و فیلسوف بزرگ ایرانی، بنیان‌گذار رصدخانه مراغه و روز ملی مهندس در ایران.",
            category = EventCategory.SCIENCE_AND_SPACE,
            source = "تقویم رسمی ایران"
        ),
        event(
            month = 12, day = 20,
            yearLabel = "۱۲۵۴ هـ.ش (۱۸۷۶ م)", persianYear = 1254, gregorianYear = 1876,
            title = "نخستین تماس تلفنی موفق الکساندر گراهام بل",
            description = "در ۱۰ مارس ۱۸۷۶ (۲۰ اسفند ۱۲۵۴)، الکساندر گراهام بل نخستین جمله واضح را از طریق دستگاه تلفن به دستیار خود واتسون منتقل کرد.",
            category = EventCategory.INVENTIONS_AND_TECH,
            source = "اسناد ثبت اختراع ایالات متحده و کتابخانه کنگره"
        ),
        event(
            month = 12, day = 29,
            yearLabel = "۱۳۲۹ هـ.ش (۱۹۵۱ م)", persianYear = 1329, gregorianYear = 1951,
            title = "روز ملی شدن صنعت نفت ایران",
            description = "تصویب نهایی قانون ملی شدن صنعت نفت در سرتاسر کشور در ۲۹ اسفند ۱۳۲۹ که به نماد استقلال اقتصادی ایران تبدیل شد.",
            category = EventCategory.IRANIAN_HISTORY,
            source = "تقویم رسمی ایران و مشروح مذاکرات مجلس"
        )
    )
}
