package com.hesapmakinesiplus.app.ui.strings

import com.hesapmakinesiplus.app.domain.model.AppLanguage
import com.hesapmakinesiplus.app.domain.model.UnitCategory

data class AppStrings(
    val appTitleMain: String,
    val appTitleBadge: String,
    val tagline: String,
    // Bottom navigation
    val navCalculator: String,
    val navHistory: String,
    val navConverters: String,
    val navSettings: String,
    // Calculator
    val scientificMode: String,
    val standardMode: String,
    val copiedToClipboard: String,
    val errDivZero: String,
    val errDomain: String,
    val errSyntax: String,
    val errOverflow: String,
    // History
    val historyTitle: String,
    val historySearchPlaceholder: String,
    val historyEmptyTitle: String,
    val historyEmptySubtitle: String,
    val historyClearAll: String,
    val historyClearConfirmTitle: String,
    val historyClearConfirmBody: String,
    val cancel: String,
    val confirm: String,
    val delete: String,
    val today: String,
    val yesterday: String,
    val older: String,
    val tapToReuse: String,
    // Converters Hub
    val convertersTitle: String,
    val convertersSubtitle: String,
    val toolCurrencyTitle: String,
    val toolCurrencyDesc: String,
    val toolUnitTitle: String,
    val toolUnitDesc: String,
    val toolPercentageTitle: String,
    val toolPercentageDesc: String,
    val toolDiscountTitle: String,
    val toolDiscountDesc: String,
    val toolLoanTitle: String,
    val toolLoanDesc: String,
    val toolVatTitle: String,
    val toolVatDesc: String,
    // Currency Converter
    val currencyAmountLabel: String,
    val currencyLiveLabel: String,
    val currencyOfflineLabel: String,
    val currencyUpdatedAt: String,
    val currencyRefresh: String,
    val currencyUpdating: String,
    val currencySelectTitle: String,
    val currencySearchHint: String,
    val currencyPopularRates: String,
    // Unit Converter
    val unitInputLabel: String,
    val unitOutputLabel: String,
    val unitSwap: String,
    // Percentage
    val pctModePercentOf: String,
    val pctModeWhatPercent: String,
    val pctModeChange: String,
    val pctModeAddSub: String,
    val pctRateLabel: String,
    val pctBaseValueLabel: String,
    val pctPartValueLabel: String,
    val pctWholeValueLabel: String,
    val pctInitialValueLabel: String,
    val pctFinalValueLabel: String,
    val pctResultLabel: String,
    val pctIncreaseResult: String,
    val pctDecreaseResult: String,
    val pctDifferenceLabel: String,
    // Discount
    val discOriginalPrice: String,
    val discRatePercent: String,
    val discExtraRatePercent: String,
    val discExtraAmountLabel: String,
    val discExtraModeAmount: String,
    val discVatOptional: String,
    val discFinalPrice: String,
    val discYouSave: String,
    val discEffectiveRate: String,
    val discVatAmount: String,
    // Loan
    val loanAmount: String,
    val loanRate: String,
    val loanMonthlyRate: String,
    val loanAnnualRate: String,
    val loanTerm: String,
    val loanMonths: String,
    val loanYears: String,
    val loanIncludeTrTax: String,
    val loanIncludeTrTaxSub: String,
    val loanMonthlyPayment: String,
    val loanTotalPayment: String,
    val loanTotalInterest: String,
    val loanTotalTax: String,
    val loanShowSchedule: String,
    val loanHideSchedule: String,
    val loanScheduleMonth: String,
    val loanScheduleInstallment: String,
    val loanSchedulePrincipal: String,
    val loanScheduleInterest: String,
    val loanScheduleBalance: String,
    val loanMaxTermWarning: String,
    // VAT / KDV
    val vatExcludedToIncluded: String,
    val vatIncludedToExcluded: String,
    val vatAmountInput: String,
    val vatRateInput: String,
    val vatNetAmount: String,
    val vatTaxAmount: String,
    val vatGrossAmount: String,
    // Settings (Exact labels from reference screenshot!)
    val settingsRateApp: String,
    val settingsShareApp: String,
    val settingsLanguage: String,
    val settingsTheme: String,
    val settingsAbout: String,
    val settingsPrivacy: String,
    val settingsTerms: String,
    val settingsContact: String,
    val settingsHaptics: String,
    val settingsPremiumTitle: String,
    val settingsPremiumSubtitle: String,
    val settingsVersionFooter: String,
    val settingsCopyrightFooter: String,
    val langTurkish: String,
    val langEnglish: String,
    val langArabic: String,
    val themeLight: String,
    val themeDark: String,
    // Modals
    val close: String,
    val plusInfoTitle: String,
    val plusInfoSubtitle: String,
    val plusFeaturesList: List<String>,
    val aboutBody: String,
    val privacyBody: String,
    val termsBody: String,
    val contactBody: String,
    val contactSendEmail: String,
    val shareMessage: String,
    val rateAppFeedback: String
) {
    fun categoryName(category: UnitCategory): String = when (category) {
        UnitCategory.LENGTH -> when (langCode) {
            "tr" -> "Uzunluk"
            "ar" -> "الطول"
            else -> "Length"
        }
        UnitCategory.WEIGHT -> when (langCode) {
            "tr" -> "Ağırlık"
            "ar" -> "الوزن"
            else -> "Weight"
        }
        UnitCategory.AREA -> when (langCode) {
            "tr" -> "Alan"
            "ar" -> "المساحة"
            else -> "Area"
        }
        UnitCategory.VOLUME -> when (langCode) {
            "tr" -> "Hacim"
            "ar" -> "الحجم"
            else -> "Volume"
        }
        UnitCategory.TEMPERATURE -> when (langCode) {
            "tr" -> "Sıcaklık"
            "ar" -> "الحرارة"
            else -> "Temperature"
        }
        UnitCategory.SPEED -> when (langCode) {
            "tr" -> "Hız"
            "ar" -> "السرعة"
            else -> "Speed"
        }
        UnitCategory.DATA -> when (langCode) {
            "tr" -> "Veri"
            "ar" -> "البيانات"
            else -> "Data"
        }
        UnitCategory.TIME -> when (langCode) {
            "tr" -> "Zaman"
            "ar" -> "الوقت"
            else -> "Time"
        }
    }

    private val langCode: String
        get() = when (appTitleMain) {
            "Hesap Makinesi" -> "tr"
            "الآلة الحاسبة" -> "ar"
            else -> "en"
        }
}

val TurkishStrings = AppStrings(
    appTitleMain = "Hesap Makinesi",
    appTitleBadge = "Plus",
    tagline = "Hesaplamak Artık Daha Kolay!",
    navCalculator = "Hesap Makinesi",
    navHistory = "Geçmiş",
    navConverters = "Dönüştürücüler",
    navSettings = "Ayarlar",
    scientificMode = "Bilimsel",
    standardMode = "Standart",
    copiedToClipboard = "Panoya kopyalandı",
    errDivZero = "Sıfıra bölünemez",
    errDomain = "Tanımsız işlem",
    errSyntax = "Hatalı ifade",
    errOverflow = "Sayı sınırı aşıldı",
    historyTitle = "İşlem Geçmişi",
    historySearchPlaceholder = "Geçmişte ara...",
    historyEmptyTitle = "Henüz işlem geçmişi yok",
    historyEmptySubtitle = "Yaptığınız hesaplamalar burada otomatik olarak saklanır.",
    historyClearAll = "Temizle",
    historyClearConfirmTitle = "Geçmişi Temizle",
    historyClearConfirmBody = "Tüm hesaplama geçmişini silmek istediğinize emin misiniz?",
    cancel = "İptal",
    confirm = "Sil",
    delete = "Sil",
    today = "Bugün",
    yesterday = "Dün",
    older = "Daha Eski",
    tapToReuse = "Kullanmak için dokunun",
    convertersTitle = "Dönüştürücüler & Finans",
    convertersSubtitle = "Günlük ve finansal tüm hesaplamalarınız tek yerde",
    toolCurrencyTitle = "Döviz Çevirici",
    toolCurrencyDesc = "Canlı döviz kurları ve çevrimdışı önbellek",
    toolUnitTitle = "Birim Dönüştürücü",
    toolUnitDesc = "Uzunluk, ağırlık, alan, sıcaklık, veri ve fazlası",
    toolPercentageTitle = "Yüzde Hesaplama",
    toolPercentageDesc = "Oran, yüzde artış/azalış ve yüzde ekleme",
    toolDiscountTitle = "İndirim Hesaplama",
    toolDiscountDesc = "İndirimli fiyat, tasarruf ve çift indirim",
    toolLoanTitle = "Kredi Hesaplama",
    toolLoanDesc = "Taksit, toplam faiz ve ödeme planı",
    toolVatTitle = "KDV ve Vergi",
    toolVatDesc = "KDV dahil/hariç ve hızlı %1, %10, %20 oranları",
    currencyAmountLabel = "Tutar",
    currencyLiveLabel = "Canlı Kur",
    currencyOfflineLabel = "Çevrimdışı Önbellek",
    currencyUpdatedAt = "Son güncelleme",
    currencyRefresh = "Kurları Güncelle",
    currencyUpdating = "Güncelleniyor...",
    currencySelectTitle = "Para Birimi Seçin",
    currencySearchHint = "Kod veya ülke ara (örn. TRY, USD)...",
    currencyPopularRates = "Popüler Kurlar",
    unitInputLabel = "Değer",
    unitOutputLabel = "Sonuç",
    unitSwap = "Birimleri Değiştir",
    pctModePercentOf = "X'in %Y'si",
    pctModeWhatPercent = "X, Y'nin % Kaçı?",
    pctModeChange = "% Değişim",
    pctModeAddSub = "% Ekle / Çıkar",
    pctRateLabel = "Yüzde Oranı (%)",
    pctBaseValueLabel = "Ana Sayı",
    pctPartValueLabel = "Parça Değer",
    pctWholeValueLabel = "Toplam Değer",
    pctInitialValueLabel = "İlk Değer",
    pctFinalValueLabel = "Son Değer",
    pctResultLabel = "Sonuç",
    pctIncreaseResult = "Artışlı Sonuç (+%)",
    pctDecreaseResult = "İndirimli Sonuç (-%)",
    pctDifferenceLabel = "Fark",
    discOriginalPrice = "Etiket Fiyatı",
    discRatePercent = "İndirim Oranı (%)",
    discExtraRatePercent = "Ek İndirim (%) (Opsiyonel)",
    discExtraAmountLabel = "Ek İndirim Tutarı (Opsiyonel)",
    discExtraModeAmount = "Tutar",
    discVatOptional = "KDV Oranı (%) (Opsiyonel)",
    discFinalPrice = "Ödenecek Tutar",
    discYouSave = "Toplam Tasarruf",
    discEffectiveRate = "Net İndirim Oranı",
    discVatAmount = "KDV Tutarı",
    loanAmount = "Kredi Tutarı",
    loanRate = "Faiz Oranı (%)",
    loanMonthlyRate = "Aylık",
    loanAnnualRate = "Yıllık",
    loanTerm = "Vade",
    loanMonths = "Ay",
    loanYears = "Yıl",
    loanIncludeTrTax = "KKDF (%15) + BSMV (%15) Dahil Et",
    loanIncludeTrTaxSub = "Türkiye tüketici kredisi vergi kesintileri",
    loanMonthlyPayment = "Aylık Taksit",
    loanTotalPayment = "Toplam Geri Ödeme",
    loanTotalInterest = "Toplam Faiz",
    loanTotalTax = "Toplam Vergi (KKDF+BSMV)",
    loanShowSchedule = "Ödeme Planını Göster",
    loanHideSchedule = "Ödeme Planını Gizle",
    loanScheduleMonth = "Ay",
    loanScheduleInstallment = "Taksit",
    loanSchedulePrincipal = "Anapara",
    loanScheduleInterest = "Faiz",
    loanScheduleBalance = "Kalan",
    loanMaxTermWarning = "Maksimum vade sınırı 30 yıl (360 ay) olabilir.",
    vatExcludedToIncluded = "KDV Hariç → Dahil",
    vatIncludedToExcluded = "KDV Dahil → Hariç",
    vatAmountInput = "Tutar",
    vatRateInput = "KDV Oranı (%)",
    vatNetAmount = "KDV Hariç Tutar (Matrah)",
    vatTaxAmount = "KDV Tutarı",
    vatGrossAmount = "KDV Dahil Toplam",
    settingsRateApp = "Uygulamayı Değerlendir",
    settingsShareApp = "Uygulamayı Paylaş",
    settingsLanguage = "Dil Seçimi",
    settingsTheme = "Tema",
    settingsAbout = "Hakkında",
    settingsPrivacy = "Gizlilik Politikası",
    settingsTerms = "Kullanım Koşulları",
    settingsContact = "Bize Ulaşın",
    settingsHaptics = "Tuş Titreşimi",
    settingsPremiumTitle = "Premium Üyelik",
    settingsPremiumSubtitle = "Daha fazla özellik için yükselt!",
    settingsVersionFooter = "Hesap Makinesi Plus v1.0.0",
    settingsCopyrightFooter = "© 2025 Tüm hakları saklıdır.",
    langTurkish = "Türkçe",
    langEnglish = "English",
    langArabic = "العربية",
    themeLight = "Açık Tema",
    themeDark = "Koyu Tema",
    close = "Kapat",
    plusInfoTitle = "Hesap Makinesi Plus",
    plusInfoSubtitle = "Tüm profesyonel araçlar reklamsız ve tam işlevsel olarak elinizin altında!",
    plusFeaturesList = listOf(
        "Standart & Bilimsel Hesap Makinesi (DEG/RAD)",
        "Otomatik Kaydedilen Aranabilir İşlem Geçmişi",
        "Canlı Kurlu & Çevrimdışı Önbellekli Döviz Çevirici",
        "8 Kategorili Kapsamlı Birim Dönüştürücü",
        "Yüzde, İndirim, KDV ve Ödeme Planlı Kredi Araçları",
        "Açık & Koyu Tema + Türkçe / İngilizce Dil Desteği"
    ),
    aboutBody = """# Hesap Makinesi Plus Hakkında

**Hesap Makinesi Plus**, günlük hesaplama ihtiyaçlarınızı kolay, hızlı ve pratik bir şekilde karşılamak için tasarlanmış modern bir hesap makinesi uygulamasıdır.

Sade ve kullanıcı dostu arayüzü sayesinde işlemlerinizi zahmetsizce gerçekleştirebilir, ihtiyaç duyduğunuz hesaplamalara kolayca ulaşabilirsiniz.

### Özelliklerimiz
- Modern ve sade tasarım
- Kullanımı kolay arayüz
- Hızlı ve pratik hesaplama
- Göz yormayan açık tema
- Şık mor renk detayları
- Kullanıcı deneyimini ön planda tutan tasarım

### Misyonumuz
Teknolojiyi herkes için daha kolay, erişilebilir ve kullanışlı hâle getirmek.

### Vizyonumuz
Günlük hayatı kolaylaştıran, güvenilir ve kullanıcı dostu uygulamalar geliştirmek.

**Bizi tercih ettiğiniz için teşekkür ederiz.**

Hesap Makinesi Plus ile hesaplamak artık daha kolay!

© 2026 Hesap Makinesi Plus. Tüm hakları saklıdır.""",
    privacyBody = """# GİZLİLİK POLİTİKASI
**Hesap Makinesi Plus**

**Son Güncelleme:** 7 Aralık 2026

Hesap Makinesi Plus olarak kullanıcılarımızın gizliliğine ve kişisel verilerinin korunmasına önem veriyoruz. Bu Gizlilik Politikası, uygulamamızı kullandığınızda bilgilerinizin nasıl işlendiğini, korunduğunu ve kullanıldığını açıklamaktadır.

### 1. Toplanan Bilgiler

Hesap Makinesi Plus, temel hesaplama işlevlerini yerine getirmek için kullanıcılarından ad, soyad, telefon numarası veya e-posta adresi gibi kişisel bilgileri talep etmez.

Uygulama kullanım sırasında cihaz veya uygulama performansına ilişkin teknik veriler işleyebilir. Bu durum kullanılan hizmetlere ve uygulama yapılandırmasına bağlıdır.

### 2. Hesaplama Geçmişi

Uygulama içerisinde gerçekleştirilen hesaplama işlemleri, kullanılan özelliklere bağlı olarak cihazınızda yerel olarak saklanabilir.

Bu bilgiler üçüncü taraflarla paylaşılmaz; ancak uygulamanın kullandığı teknik hizmetlerin yapılandırmasına göre farklılık gösterebilir.

### 3. Bilgilerin Kullanımı

Toplanan veya işlenen bilgiler yalnızca aşağıdaki amaçlarla kullanılabilir:

- Uygulamanın düzgün çalışmasını sağlamak.
- Kullanıcı deneyimini geliştirmek.
- Olası teknik sorunları tespit etmek.
- Uygulama performansını iyileştirmek.

### 4. Üçüncü Taraf Hizmetler

Uygulamamızda reklam, analiz veya benzeri üçüncü taraf hizmetler kullanılması durumunda bu hizmetler kendi gizlilik politikaları doğrultusunda belirli verileri işleyebilir.

Bu hizmetlerin veri işleme uygulamaları ilgili sağlayıcıların politikalarına tabidir.

### 5. Veri Güvenliği

Kullanıcı bilgilerinin güvenliğini sağlamak için makul teknik ve idari önlemler alınmasına önem veriyoruz.

Bununla birlikte, internet üzerinden gerçekleştirilen hiçbir veri aktarımının veya elektronik depolama yönteminin tamamen güvenli olduğu garanti edilemez.

### 6. Çocukların Gizliliği

Hesap Makinesi Plus, çocuklardan bilerek kişisel veri toplamayı amaçlamaz. Uygulamanın çocuklara yönelik kullanımı ve varsa veri işleme faaliyetleri yürürlükteki mevzuata uygun şekilde değerlendirilir.

### 7. Kullanıcı Hakları

Yürürlükteki kişisel verilerin korunması mevzuatı kapsamında kullanıcılar, kendileriyle ilgili kişisel veriler hakkında bilgi talep etme, gerekli durumlarda düzeltme veya silme isteme ve ilgili diğer yasal haklarını kullanma hakkına sahiptir.

### 8. Gizlilik Politikasındaki Değişiklikler

Bu Gizlilik Politikası gerektiğinde güncellenebilir. Yapılan değişiklikler uygulama içerisinde veya ilgili yayın platformlarında duyurulabilir.

### 9. İletişim

Gizlilik politikamız veya kişisel verilerin korunması hakkında sorularınız için aşağıdaki iletişim adresinden bizimle iletişime geçebilirsiniz.

**Uygulama:** Hesap Makinesi Plus

E-posta destekhesapmakinesiplus@gmail.com
---

© 2026 Hesap Makinesi Plus. Tüm hakları saklıdır.""",
    termsBody = """# KULLANIM KOŞULLARI
**Hesap Makinesi Plus**

**Son Güncelleme:** 7 Aralık 2026

Hesap Makinesi Plus uygulamasını kullanan tüm kullanıcılar aşağıdaki kullanım koşullarını kabul etmiş sayılır. Lütfen uygulamayı kullanmadan önce bu koşulları dikkatlice okuyunuz.

### 1. Genel Hükümler

Hesap Makinesi Plus, kullanıcıların günlük hesaplama ihtiyaçlarını kolay, hızlı ve pratik bir şekilde karşılamaları amacıyla geliştirilmiştir.

Uygulamayı indirerek veya kullanarak bu Kullanım Koşulları'nı kabul etmiş olursunuz.

### 2. Uygulamanın Kullanımı

Kullanıcılar uygulamayı kişisel ve yasal amaçlarla kullanabilir.

Uygulamanın kullanımı sırasında:
- Uygulamanın çalışma düzenine zarar verecek işlemler yapılmamalıdır.
- Uygulamanın güvenliğini tehdit eden girişimlerde bulunulmamalıdır.
- Uygulama herhangi bir yasa dışı amaçla kullanılmamalıdır.
- Uygulamanın kaynak kodu izinsiz olarak kopyalanmamalı veya dağıtılmamalıdır.

### 3. Hesaplama Sonuçları ve Sorumluluk

Hesap Makinesi Plus, doğru ve güvenilir hesaplama sonuçları sunmayı hedefler.

Bununla birlikte kullanıcılar, özellikle finansal, ticari, bilimsel veya kritik kararlar gerektiren işlemlerde elde edilen sonuçları ayrıca kontrol etmelidir.

Uygulama üzerinden elde edilen sonuçların kullanımından doğabilecek hatalı giriş, yanlış yorumlama veya kullanıcı kaynaklı sorunlardan geliştirici, yürürlükteki mevzuatın izin verdiği ölçüde sorumlu tutulamaz.

### 4. Fikri Mülkiyet Hakları

Hesap Makinesi Plus uygulamasına ait tasarım, logo, marka, arayüz, görseller ve yazılım bileşenleri ilgili fikri mülkiyet hakları kapsamında korunmaktadır.

Geliştiricinin yazılı izni olmadan bu içerikler kopyalanamaz, çoğaltılamaz, değiştirilemez veya ticari amaçlarla kullanılamaz.

### 5. Güncellemeler ve Değişiklikler

Uygulamanın özellikleri, tasarımı ve işlevleri zaman içerisinde geliştirilebilir veya değiştirilebilir.

Geliştirici, gerekli gördüğü durumlarda uygulamada güncelleme yapma, yeni özellikler ekleme veya mevcut özellikleri değiştirme hakkını saklı tutar.

### 6. Hizmetin Kullanılabilirliği

Uygulamanın kesintisiz ve hatasız çalışması hedeflenmektedir. Ancak teknik bakım, güncelleme, cihaz uyumsuzluğu veya kontrol dışındaki teknik sorunlar nedeniyle geçici kesintiler yaşanabilir.

### 7. Gizlilik ve Kişisel Veriler

Kullanıcıların kişisel verilerinin işlenmesi ve korunması hakkında ayrıntılı bilgi için uygulamamızın Gizlilik Politikası geçerlidir.

### 8. Koşulların Güncellenmesi

Bu Kullanım Koşulları gerekli görüldüğünde güncellenebilir. Güncel koşullar uygulama içerisinde veya ilgili yayın platformlarında paylaşılabilir.

### 9. Yürürlük

Hesap Makinesi Plus uygulamasını kullanmaya devam etmeniz, güncel Kullanım Koşulları'nı kabul ettiğiniz anlamına gelir.

### 10. İletişim

Kullanım Koşulları hakkında sorularınız, önerileriniz veya geri bildirimleriniz için bizimle iletişime geçebilirsiniz.

**Uygulama:** Hesap Makinesi Plus

E-posta destekhesapmakinesiplus@gmail.com

---

© 2026 Hesap Makinesi Plus. Tüm hakları saklıdır.""",
    contactBody = "Görüş, öneri ve destek talepleriniz için bize e-posta gönderebilirsiniz:\n\ndestekhesapmakinesiplus@gmail.com",
    contactSendEmail = "E-posta Gönder",
    shareMessage = "Hesap Makinesi Plus ile bilimsel hesaplama, döviz, kredi, KDV ve birim dönüştürme tek uygulamada!",
    rateAppFeedback = "Play Store sayfası açılıyor. Desteğiniz için teşekkürler!"
)

val EnglishStrings = AppStrings(
    appTitleMain = "Calculator",
    appTitleBadge = "Plus",
    tagline = "Calculating Made Easier!",
    navCalculator = "Calculator",
    navHistory = "History",
    navConverters = "Converters",
    navSettings = "Settings",
    scientificMode = "Scientific",
    standardMode = "Standard",
    copiedToClipboard = "Copied to clipboard",
    errDivZero = "Cannot divide by zero",
    errDomain = "Undefined operation",
    errSyntax = "Invalid expression",
    errOverflow = "Number out of range",
    historyTitle = "Calculation History",
    historySearchPlaceholder = "Search history...",
    historyEmptyTitle = "No history yet",
    historyEmptySubtitle = "Your completed calculations are saved here automatically.",
    historyClearAll = "Clear All",
    historyClearConfirmTitle = "Clear History",
    historyClearConfirmBody = "Are you sure you want to delete all calculation history?",
    cancel = "Cancel",
    confirm = "Delete",
    delete = "Delete",
    today = "Today",
    yesterday = "Yesterday",
    older = "Older",
    tapToReuse = "Tap to reuse",
    convertersTitle = "Converters & Finance",
    convertersSubtitle = "All your daily and financial calculators in one place",
    toolCurrencyTitle = "Currency Converter",
    toolCurrencyDesc = "Live exchange rates with offline caching",
    toolUnitTitle = "Unit Converter",
    toolUnitDesc = "Length, weight, area, temperature, data and more",
    toolPercentageTitle = "Percentage Calculator",
    toolPercentageDesc = "Ratios, percent change and markup/discount",
    toolDiscountTitle = "Discount Calculator",
    toolDiscountDesc = "Final price, total savings and extra discount",
    toolLoanTitle = "Loan Calculator",
    toolLoanDesc = "Monthly payment, total interest and schedule",
    toolVatTitle = "VAT & Tax",
    toolVatDesc = "Tax included/excluded and quick 1%, 10%, 20% rates",
    currencyAmountLabel = "Amount",
    currencyLiveLabel = "Live Rates",
    currencyOfflineLabel = "Offline Cache",
    currencyUpdatedAt = "Last updated",
    currencyRefresh = "Refresh Rates",
    currencyUpdating = "Updating...",
    currencySelectTitle = "Select Currency",
    currencySearchHint = "Search code or name (e.g. USD, TRY)...",
    currencyPopularRates = "Popular Rates",
    unitInputLabel = "Input",
    unitOutputLabel = "Result",
    unitSwap = "Swap Units",
    pctModePercentOf = "Y% of X",
    pctModeWhatPercent = "X is what % of Y?",
    pctModeChange = "% Change",
    pctModeAddSub = "Add / Subtract %",
    pctRateLabel = "Percentage (%)",
    pctBaseValueLabel = "Base Number",
    pctPartValueLabel = "Part Value",
    pctWholeValueLabel = "Total Value",
    pctInitialValueLabel = "Initial Value",
    pctFinalValueLabel = "Final Value",
    pctResultLabel = "Result",
    pctIncreaseResult = "With Increase (+%)",
    pctDecreaseResult = "With Decrease (-%)",
    pctDifferenceLabel = "Difference",
    discOriginalPrice = "Original Price",
    discRatePercent = "Discount (%)",
    discExtraRatePercent = "Extra Discount (%) (Optional)",
    discExtraAmountLabel = "Extra Discount Amount (Optional)",
    discExtraModeAmount = "Amount",
    discVatOptional = "VAT (%) (Optional)",
    discFinalPrice = "Final Price",
    discYouSave = "You Save",
    discEffectiveRate = "Effective Discount",
    discVatAmount = "VAT Amount",
    loanAmount = "Loan Amount",
    loanRate = "Interest Rate (%)",
    loanMonthlyRate = "Monthly",
    loanAnnualRate = "Annual",
    loanTerm = "Term",
    loanMonths = "Months",
    loanYears = "Years",
    loanIncludeTrTax = "Include KKDF (15%) + BSMV (15%)",
    loanIncludeTrTaxSub = "Turkish consumer loan interest taxes",
    loanMonthlyPayment = "Monthly Payment",
    loanTotalPayment = "Total Payment",
    loanTotalInterest = "Total Interest",
    loanTotalTax = "Total Tax (KKDF+BSMV)",
    loanShowSchedule = "Show Payment Schedule",
    loanHideSchedule = "Hide Payment Schedule",
    loanScheduleMonth = "Mo",
    loanScheduleInstallment = "Payment",
    loanSchedulePrincipal = "Principal",
    loanScheduleInterest = "Interest",
    loanScheduleBalance = "Balance",
    loanMaxTermWarning = "Maximum loan term is 30 years (360 months).",
    vatExcludedToIncluded = "Excl. VAT → Incl. VAT",
    vatIncludedToExcluded = "Incl. VAT → Excl. VAT",
    vatAmountInput = "Amount",
    vatRateInput = "VAT Rate (%)",
    vatNetAmount = "Net Amount (Excl. VAT)",
    vatTaxAmount = "VAT Amount",
    vatGrossAmount = "Gross Total (Incl. VAT)",
    settingsRateApp = "Rate the App",
    settingsShareApp = "Share the App",
    settingsLanguage = "Language",
    settingsTheme = "Theme",
    settingsAbout = "About",
    settingsPrivacy = "Privacy Policy",
    settingsTerms = "Terms of Use",
    settingsContact = "Contact Us",
    settingsHaptics = "Haptic Feedback",
    settingsPremiumTitle = "Premium Membership",
    settingsPremiumSubtitle = "Upgrade for more features!",
    settingsVersionFooter = "Calculator Plus v1.0.0",
    settingsCopyrightFooter = "© 2025 All rights reserved.",
    langTurkish = "Türkçe",
    langEnglish = "English",
    langArabic = "العربية",
    themeLight = "Light Theme",
    themeDark = "Dark Theme",
    close = "Close",
    plusInfoTitle = "Calculator Plus",
    plusInfoSubtitle = "All professional tools unlocked, ad-free and ready offline!",
    plusFeaturesList = listOf(
        "Standard & Scientific Calculator (DEG/RAD)",
        "Persistent Searchable Calculation History",
        "Currency Converter with Live Rates & Offline Cache",
        "8-Category Comprehensive Unit Converter",
        "Percentage, Discount, VAT & Amortized Loan Calculators",
        "Light & Dark Themes + Turkish / English Support"
    ),
    aboutBody = """# About Calculator Plus

**Calculator Plus** is a modern calculator app designed to meet your daily calculation needs in an easy, fast, and practical way.

Thanks to its clean and user-friendly interface, you can perform your calculations effortlessly and easily reach all the tools you need.

### Our Features
- Modern and clean design
- Easy-to-use interface
- Fast and practical calculations
- Eye-friendly light theme
- Stylish purple color details
- User-experience-first design

### Our Mission
To make technology easier, more accessible, and more useful for everyone.

### Our Vision
To develop reliable and user-friendly apps that make everyday life easier.

**Thank you for choosing us.**

Calculating is now easier with Calculator Plus!

© 2026 Hesap Makinesi Plus. All rights reserved.""",
    privacyBody = """# PRIVACY POLICY
**Calculator Plus**

**Last Updated:** December 7, 2026

At Calculator Plus, we value the privacy of our users and the protection of their personal data. This Privacy Policy explains how your information is processed, protected, and used when you use our application.

### 1. Information Collected

Calculator Plus does not require personal information such as name, surname, phone number, or email address to perform basic calculation functions.

During use, the application may process technical data related to device or app performance depending on the services used and application configuration.

### 2. Calculation History

Calculations performed within the app may be stored locally on your device depending on the features used.

This information is not shared with third parties; however, behavior may vary depending on the configuration of technical services used by the app.

### 3. Use of Information

Collected or processed information may only be used for the following purposes:

- Ensuring proper operation of the application.
- Improving user experience.
- Identifying potential technical issues.
- Improving application performance.

### 4. Third-Party Services

If advertising, analytics, or similar third-party services are used in our application, those services may process certain data in accordance with their own privacy policies.

Data processing practices of such services are governed by the respective providers' policies.

### 5. Data Security

We attach importance to taking reasonable technical and administrative measures to protect user information.

However, no data transmission over the internet or electronic storage method can be guaranteed to be 100% secure.

### 6. Children's Privacy

Calculator Plus does not intend to knowingly collect personal data from children. Any use of the application by children and any related data processing activities are evaluated in accordance with applicable legislation.

### 7. User Rights

Under applicable personal data protection laws, users have the right to request information about their personal data, request correction or deletion where necessary, and exercise other applicable legal rights.

### 8. Changes to This Privacy Policy

This Privacy Policy may be updated when necessary. Changes may be announced within the app or on relevant publishing platforms.

### 9. Contact

If you have questions about our privacy policy or the protection of personal data, you can contact us at the address below.

**Application:** Calculator Plus

Email: destekhesapmakinesiplus@gmail.com
---

© 2026 Hesap Makinesi Plus. All rights reserved.""",
    termsBody = """# TERMS OF USE
**Calculator Plus**

**Last Updated:** December 7, 2026

All users who use the Calculator Plus application are deemed to have accepted the following terms of use. Please read these terms carefully before using the application.

### 1. General Provisions

Calculator Plus has been developed to help users meet their daily calculation needs in an easy, fast, and practical way.

By downloading or using the application, you agree to these Terms of Use.

### 2. Use of the Application

Users may use the application for personal and lawful purposes.

While using the application:
- Actions that disrupt the proper operation of the application must not be taken.
- Attempts that threaten the security of the application must not be made.
- The application must not be used for any unlawful purpose.
- The source code of the application must not be copied or distributed without permission.

### 3. Calculation Results and Liability

Calculator Plus aims to provide accurate and reliable calculation results.

However, users should independently verify results, especially in financial, commercial, scientific, or critical decision-making processes.

To the extent permitted by applicable law, the developer cannot be held liable for incorrect input, misinterpretation, or user-caused issues arising from the use of results obtained through the application.

### 4. Intellectual Property Rights

The design, logo, brand, interface, visuals, and software components belonging to Calculator Plus are protected under applicable intellectual property laws.

Without the developer's written permission, these materials may not be copied, reproduced, modified, or used for commercial purposes.

### 5. Updates and Changes

The features, design, and functions of the application may be improved or changed over time.

Where deemed necessary, the developer reserves the right to update the application, add new features, or modify existing ones.

### 6. Service Availability

The application is intended to run smoothly and without interruption. However, temporary interruptions may occur due to technical maintenance, updates, device incompatibility, or technical issues beyond control.

### 7. Privacy and Personal Data

For detailed information regarding the processing and protection of users' personal data, our Privacy Policy applies.

### 8. Updates to Terms

These Terms of Use may be updated when necessary. Updated terms may be shared within the application or on relevant publishing platforms.

### 9. Effectiveness

Continuing to use Calculator Plus means that you accept the current Terms of Use.

### 10. Contact

For questions, suggestions, or feedback regarding the Terms of Use, you can contact us.

**Application:** Calculator Plus

Email: destekhesapmakinesiplus@gmail.com

---

© 2026 Hesap Makinesi Plus. All rights reserved.""",
    contactBody = "For feedback, suggestions, or support, reach out to us:\n\ndestekhesapmakinesiplus@gmail.com",
    contactSendEmail = "Send Email",
    shareMessage = "Check out Calculator Plus — scientific calculator, live currency, loan, VAT & unit converter in one app!",
    rateAppFeedback = "Opening Play Store. Thank you for your support!"
)

val ArabicStrings = AppStrings(
    appTitleMain = "الآلة الحاسبة",
    appTitleBadge = "بلس",
    tagline = "الحساب أصبح أسهل!",
    navCalculator = "الآلة الحاسبة",
    navHistory = "السجل",
    navConverters = "المحولات",
    navSettings = "الإعدادات",
    scientificMode = "علمي",
    standardMode = "قياسي",
    copiedToClipboard = "تم النسخ إلى الحافظة",
    errDivZero = "لا يمكن القسمة على صفر",
    errDomain = "عملية غير معرّفة",
    errSyntax = "تعبير غير صالح",
    errOverflow = "تجاوز الحد الرقمي",
    historyTitle = "سجل العمليات",
    historySearchPlaceholder = "ابحث في السجل...",
    historyEmptyTitle = "لا يوجد سجل حتى الآن",
    historyEmptySubtitle = "تُحفظ حساباتك المكتملة هنا تلقائياً.",
    historyClearAll = "مسح الكل",
    historyClearConfirmTitle = "مسح السجل",
    historyClearConfirmBody = "هل أنت متأكد من حذف جميع سجلات الحساب؟",
    cancel = "إلغاء",
    confirm = "حذف",
    delete = "حذف",
    today = "اليوم",
    yesterday = "أمس",
    older = "الأقدم",
    tapToReuse = "اضغط لإعادة الاستخدام",
    convertersTitle = "المحولات والمالية",
    convertersSubtitle = "جميع أدوات التحويل والحسابات المالية في مكان واحد",
    toolCurrencyTitle = "محول العملات",
    toolCurrencyDesc = "أسعار صرف مباشرة مع ذاكرة تخزين دون إنترنت",
    toolUnitTitle = "محول الوحدات",
    toolUnitDesc = "الطول والوزن والمساحة والحرارة والبيانات والمزيد",
    toolPercentageTitle = "حاسبة النسبة المئوية",
    toolPercentageDesc = "النسب والتغير المئوي والإضافة والخصم",
    toolDiscountTitle = "حاسبة الخصم",
    toolDiscountDesc = "السعر النهائي والتوفير والخصم الإضافي",
    toolLoanTitle = "حاسبة القروض",
    toolLoanDesc = "القسط الشهري وإجمالي الفائدة وجدول السداد",
    toolVatTitle = "الضريبة والقيمة المضافة",
    toolVatDesc = "شامل/غير شامل الضريبة ونسب سريعة 1%، 10%، 20%",
    currencyAmountLabel = "المبلغ",
    currencyLiveLabel = "أسعار مباشرة",
    currencyOfflineLabel = "وضع عدم الاتصال",
    currencyUpdatedAt = "آخر تحديث",
    currencyRefresh = "تحديث الأسعار",
    currencyUpdating = "جاري التحديث...",
    currencySelectTitle = "اختر العملة",
    currencySearchHint = "ابحث بالرمز أو الاسم (مثل SAR, USD)...",
    currencyPopularRates = "العملات الشائعة",
    unitInputLabel = "القيمة",
    unitOutputLabel = "النتيجة",
    unitSwap = "تبديل الوحدات",
    pctModePercentOf = "Y% من X",
    pctModeWhatPercent = "كم % يمثل X من Y؟",
    pctModeChange = "نسبة التغير %",
    pctModeAddSub = "إضافة / طرح %",
    pctRateLabel = "النسبة المئوية (%)",
    pctBaseValueLabel = "العدد الأساسي",
    pctPartValueLabel = "القيمة الجزئية",
    pctWholeValueLabel = "القيمة الكلية",
    pctInitialValueLabel = "القيمة الأولية",
    pctFinalValueLabel = "القيمة النهائية",
    pctResultLabel = "النتيجة",
    pctIncreaseResult = "بعد الزيادة (+%)",
    pctDecreaseResult = "بعد النقصان (-%)",
    pctDifferenceLabel = "الفرق",
    discOriginalPrice = "السعر الأصلي",
    discRatePercent = "نسبة الخصم (%)",
    discExtraRatePercent = "خصم إضافي (%) (اختياري)",
    discExtraAmountLabel = "مبلغ الخصم الإضافي (اختياري)",
    discExtraModeAmount = "مبلغ",
    discVatOptional = "ضريبة القيمة المضافة (%) (اختياري)",
    discFinalPrice = "المبلغ المستحق",
    discYouSave = "إجمالي التوفير",
    discEffectiveRate = "صافي نسبة الخصم",
    discVatAmount = "مبلغ الضريبة",
    loanAmount = "مبلغ القرض",
    loanRate = "نسبة الفائدة (%)",
    loanMonthlyRate = "شهري",
    loanAnnualRate = "سنوي",
    loanTerm = "المدة",
    loanMonths = "شهر",
    loanYears = "سنة",
    loanIncludeTrTax = "تضمين KKDF (15%) + BSMV (15%)",
    loanIncludeTrTaxSub = "ضرائب القروض الاستهلاكية التركية",
    loanMonthlyPayment = "القسط الشهري",
    loanTotalPayment = "إجمالي السداد",
    loanTotalInterest = "إجمالي الفائدة",
    loanTotalTax = "إجمالي الضرائب (KKDF+BSMV)",
    loanShowSchedule = "عرض جدول السداد",
    loanHideSchedule = "إخفاء جدول السداد",
    loanScheduleMonth = "الشهر",
    loanScheduleInstallment = "القسط",
    loanSchedulePrincipal = "الأصل",
    loanScheduleInterest = "الفائدة",
    loanScheduleBalance = "المتبقي",
    loanMaxTermWarning = "الحد الأقصى لمدة القرض هو 30 سنة (360 شهراً).",
    vatExcludedToIncluded = "غير شامل الضريبة → شامل",
    vatIncludedToExcluded = "شامل الضريبة → غير شامل",
    vatAmountInput = "المبلغ",
    vatRateInput = "نسبة الضريبة (%)",
    vatNetAmount = "المبلغ الصافي (قبل الضريبة)",
    vatTaxAmount = "مبلغ الضريبة",
    vatGrossAmount = "الإجمالي (شامل الضريبة)",
    settingsRateApp = "تقييم التطبيق",
    settingsShareApp = "مشاركة التطبيق",
    settingsLanguage = "اللغة",
    settingsTheme = "المظهر",
    settingsAbout = "حول التطبيق",
    settingsPrivacy = "سياسة الخصوصية",
    settingsTerms = "شروط الاستخدام",
    settingsContact = "اتصل بنا",
    settingsHaptics = "اهتزاز الأزرار",
    settingsPremiumTitle = "العضوية المميزة",
    settingsPremiumSubtitle = "ترقية للحصول على المزيد من المزايا!",
    settingsVersionFooter = "الآلة الحاسبة بلس v1.0.0",
    settingsCopyrightFooter = "© 2025 جميع الحقوق محفوظة.",
    langTurkish = "Türkçe",
    langEnglish = "English",
    langArabic = "العربية",
    themeLight = "المظهر الفاتح",
    themeDark = "المظهر الداكن",
    close = "إغلاق",
    plusInfoTitle = "الآلة الحاسبة بلس",
    plusInfoSubtitle = "جميع الأدوات الاحترافية مفتوحة وبدون إعلانات وتعمل دون إنترنت!",
    plusFeaturesList = listOf(
        "آلة حاسبة قياسية وعلمية (DEG/RAD)",
        "سجل عمليات قابل للبحث ومحفوظ تلقائياً",
        "محول عملات بأسعار مباشرة ووضع عدم الاتصال",
        "محول وحدات شامل بـ 8 فئات",
        "حاسبات النسبة المئوية والخصم والضريبة والقروض",
        "مظهر فاتح وداكن + دعم العربية والتركية والإنجليزية"
    ),
    aboutBody = """# حول الآلة الحاسبة بلس

**الآلة الحاسبة بلس** هو تطبيق آلة حاسبة حديث صُمم لتلبية احتياجاتك الحسابية اليومية بطريقة سهلة وسريعة وعملية.

بفضل واجهته البسيطة وسهلة الاستخدام، يمكنك إجراء عملياتك الحسابية دون عناء والوصول بسهولة إلى الحسابات التي تحتاجها.

### مميزاتنا
- تصميم حديث وبسيط
- واجهة سهلة الاستخدام
- حسابات سريعة وعملية
- مظهر فاتح مريح للعين
- تفاصيل أنيقة باللون البنفسجي
- تصميم يضع تجربة المستخدم في المقام الأول

### مهمتنا
جعل التكنولوجيا أسهل وأكثر إتاحة وفائدة للجميع.

### رؤيتنا
تطوير تطبيقات موثوقة وسهلة الاستخدام تُسهّل الحياة اليومية.

**شكراً لاختياركم لنا.**

مع الآلة الحاسبة بلس أصبح الحساب أسهل!

© 2026 الآلة الحاسبة بلس. جميع الحقوق محفوظة.""",
    privacyBody = """# سياسة الخصوصية
**الآلة الحاسبة بلس**

**آخر تحديث:** 7 ديسمبر 2026

في الآلة الحاسبة بلس، نولي أهمية كبيرة لخصوصية مستخدمينا وحماية بياناتهم الشخصية. توضح سياسة الخصوصية هذه كيفية معالجة معلوماتك وحمايتها واستخدامها عند استخدام تطبيقنا.

### 1. المعلومات التي يتم جمعها

لا يطلب تطبيق الآلة الحاسبة بلس معلومات شخصية مثل الاسم أو اللقب أو رقم الهاتف أو البريد الإلكتروني لأداء وظائف الحساب الأساسية.

أثناء الاستخدام، قد يعالج التطبيق بيانات تقنية تتعلق بأداء الجهاز أو التطبيق وذلك حسب الخدمات المستخدمة وإعدادات التطبيق.

### 2. سجل العمليات الحسابية

قد تُحفظ العمليات الحسابية التي يتم إجراؤها داخل التطبيق محلياً على جهازك وفقاً للميزات المستخدمة.

لا تتم مشاركة هذه المعلومات مع أطراف ثالثة؛ إلا أن ذلك قد يختلف تبعاً لإعدادات الخدمات التقنية التي يستخدمها التطبيق.

### 3. استخدام المعلومات

لا يجوز استخدام المعلومات التي يتم جمعها أو معالجتها إلا للأغراض التالية:

- ضمان عمل التطبيق بشكل سليم.
- تحسين تجربة المستخدم.
- اكتشاف المشكلات التقنية المحتملة.
- تحسين أداء التطبيق.

### 4. خدمات الأطراف الثالثة

في حال استخدام خدمات إعلانية أو تحليلية أو خدمات مشابهة لأطراف ثالثة في تطبيقنا، فقد تعالج هذه الخدمات بيانات معينة وفقاً لسياسات الخصوصية الخاصة بها.

تخضع ممارسات معالجة البيانات لهذه الخدمات لسياسات مزوديها المعنيين.

### 5. أمن البيانات

نهتم باتخاذ تدابير تقنية وإدارية معقولة لحماية معلومات المستخدمين.

ومع ذلك، لا يمكن ضمان أمان أي نقل للبيانات عبر الإنترنت أو أي وسيلة تخزين إلكتروني بنسبة 100%.

### 6. خصوصية الأطفال

لا يهدف تطبيق الآلة الحاسبة بلس إلى جمع بيانات شخصية من الأطفال عن قصد. ويتم تقييم استخدام الأطفال للتطبيق وأي أنشطة معالجة بيانات إن وجدت وفقاً للتشريعات المعمول بها.

### 7. حقوق المستخدم

بموجب قوانين حماية البيانات الشخصية السارية، يحق للمستخدمين طلب معلومات حول بياناتهم الشخصية وطلب تصحيحها أو حذفها عند الاقتضاء وممارسة حقوقهم القانونية الأخرى ذات الصلة.

### 8. التغييرات على سياسة الخصوصية

قد يتم تحديث سياسة الخصوصية هذه عند الحاجة. ويمكن الإعلان عن التغييرات داخل التطبيق أو على منصات النشر المعنية.

### 9. التواصل

للاستفسارات حول سياسة الخصوصية أو حماية البيانات الشخصية، يمكنكم التواصل معنا عبر عنوان البريد الإلكتروني التالي:

**التطبيق:** الآلة الحاسبة بلس

البريد الإلكتروني: destekhesapmakinesiplus@gmail.com
---

© 2026 الآلة الحاسبة بلس. جميع الحقوق محفوظة.""",
    termsBody = """# شروط الاستخدام
**الآلة الحاسبة بلس**

**آخر تحديث:** 7 ديسمبر 2026

يُعدّ كل مستخدم لتطبيق الآلة الحاسبة بلس موافقاً على شروط الاستخدام التالية. يُرجى قراءة هذه الشروط بعناية قبل استخدام التطبيق.

### 1. أحكام عامة

صُمم تطبيق الآلة الحاسبة بلس لمساعدة المستخدمين على تلبية احتياجاتهم الحسابية اليومية بطريقة سهلة وسريعة وعملية.

بتنزيل التطبيق أو استخدامه، فإنك توافق على شروط الاستخدام هذه.

### 2. استخدام التطبيق

يجوز للمستخدمين استخدام التطبيق لأغراض شخصية وقانونية.

أثناء استخدام التطبيق:
- يجب عدم القيام بأي إجراءات تضر بانتظام عمل التطبيق.
- يجب عدم القيام بأي محاولات تهدد أمان التطبيق.
- يجب عدم استخدام التطبيق لأي غرض غير قانوني.
- يجب عدم نسخ الشيفرة المصدرية للتطبيق أو توزيعها دون إذن.

### 3. نتائج الحساب والمسؤولية

يهدف تطبيق الآلة الحاسبة بلس إلى تقديم نتائج حسابية دقيقة وموثوقة.

ومع ذلك، ينبغي على المستخدمين التحقق بشكل مستقل من النتائج، خاصة في العمليات المالية أو التجارية أو العلمية أو القرارات الحساسة.

بالقدر الذي يسمح به القانون المعمول به، لا يتحمل المطور المسؤولية عن الإدخال الخاطئ أو سوء التفسير أو المشكلات الناتجة عن المستخدم عند استخدام النتائج.

### 4. حقوق الملكية الفكرية

التصميم والشعار والعلامة والواجهة والمرئيات ومكونات البرمجيات الخاصة بتطبيق الآلة الحاسبة بلس محمية بموجب حقوق الملكية الفكرية.

لا يجوز نسخ هذه المحتويات أو إعادة إنتاجها أو تعديلها أو استخدامها لأغراض تجارية دون إذن كتابي من المطور.

### 5. التحديثات والتغييرات

قد يتم تطوير أو تغيير ميزات التطبيق وتصميمه ووظائفه بمرور الوقت.

يحتفظ المطور بالحق في تحديث التطبيق أو إضافة ميزات جديدة أو تعديل الميزات الحالية عند الضرورة.

### 6. توفر الخدمة

نهدف إلى عمل التطبيق بسلاسة ودون انقطاع، ومع ذلك قد تحدث انقطاعات مؤقتة بسبب الصيانة التقنية أو التحديثات أو عدم توافق الأجهزة أو مشكلات تقنية خارجة عن السيطرة.

### 7. الخصوصية والبيانات الشخصية

للحصول على معلومات مفصلة حول معالجة وحماية البيانات الشخصية للمستخدمين، تسري سياسة الخصوصية الخاصة بالتطبيق.

### 8. تحديث الشروط

قد يتم تحديث شروط الاستخدام هذه عند الحاجة، ويمكن مشاركة الشروط المحدثة داخل التطبيق أو على منصات النشر المعنية.

### 9. النفاذ

إن استمرارك في استخدام الآلة الحاسبة بلس يعني موافقتك على شروط الاستخدام الحالية.

### 10. التواصل

للاستفسارات أو الاقتراحات أو الملاحظات حول شروط الاستخدام، يمكنكم التواصل معنا:

**التطبيق:** الآلة الحاسبة بلس

البريد الإلكتروني: destekhesapmakinesiplus@gmail.com

---

© 2026 الآلة الحاسبة بلس. جميع الحقوق محفوظة.""",
    contactBody = "للملاحظات والاقتراحات والدعم الفني، تواصل معنا عبر البريد الإلكتروني:\n\ndestekhesapmakinesiplus@gmail.com",
    contactSendEmail = "إرسال بريد إلكتروني",
    shareMessage = "جرّب الآلة الحاسبة بلس — آلة حاسبة علمية ومحول عملات ووحدات وقروض وضرائب في تطبيق واحد!",
    rateAppFeedback = "جاري فتح متجر Play. شكراً لدعمكم!"
)

fun stringsFor(language: AppLanguage): AppStrings = when (language) {
    AppLanguage.TURKISH -> TurkishStrings
    AppLanguage.ENGLISH -> EnglishStrings
    AppLanguage.ARABIC -> ArabicStrings
}
