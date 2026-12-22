package com.example.model

data class Country(
    val nameAr: String,
    val nameEn: String,
    val dialCode: String,
    val isoCode: String,
    val flagEmoji: String,
    val minDigits: Int = 6,
    val maxDigits: Int = 12,
)

object CountryCatalog {
    val countries: List<Country> = listOf(
        Country("الجزائر", "Algeria", "213", "DZ", "🇩🇿", 9, 9),
        Country("مصر", "Egypt", "20", "EG", "🇪🇬", 10, 10),
        Country("السعودية", "Saudi Arabia", "966", "SA", "🇸🇦", 9, 9),
        Country("المغرب", "Morocco", "212", "MA", "🇲🇦", 9, 9),
        Country("تونس", "Tunisia", "216", "TN", "🇹🇳", 8, 8),
        Country("الإمارات", "United Arab Emirates", "971", "AE", "🇦🇪", 9, 9),
        Country("الأردن", "Jordan", "962", "JO", "🇯🇴", 9, 9),
        Country("الكويت", "Kuwait", "965", "KW", "🇰🇼", 8, 8),
        Country("قطر", "Qatar", "974", "QA", "🇶🇦", 8, 8),
        Country("البحرين", "Bahrain", "973", "BH", "🇧🇭", 8, 8),
        Country("عُمان", "Oman", "968", "OM", "🇴🇲", 8, 8),
        Country("العراق", "Iraq", "964", "IQ", "🇮🇶", 10, 10),
        Country("لبنان", "Lebanon", "961", "LB", "🇱🇧", 7, 8),
        Country("فلسطين", "Palestine", "970", "PS", "🇵🇸", 9, 9),
        Country("سوريا", "Syria", "963", "SY", "🇸🇾", 9, 9),
        Country("اليمن", "Yemen", "967", "YE", "🇾🇪", 9, 9),
        Country("ليبيا", "Libya", "218", "LY", "🇱🇾", 9, 9),
        Country("السودان", "Sudan", "249", "SD", "🇸🇩", 9, 9),
        Country("موريتانيا", "Mauritania", "222", "MR", "🇲🇷", 8, 8),
        Country("تركيا", "Turkey", "90", "TR", "🇹🇷", 10, 10),
        Country("فرنسا", "France", "33", "FR", "🇫🇷", 9, 9),
        Country("المملكة المتحدة", "United Kingdom", "44", "GB", "🇬🇧", 10, 10),
        Country("ألمانيا", "Germany", "49", "DE", "🇩🇪", 10, 11),
        Country("إسبانيا", "Spain", "34", "ES", "🇪🇸", 9, 9),
        Country("إيطاليا", "Italy", "39", "IT", "🇮🇹", 9, 10),
        Country("الولايات المتحدة", "United States", "1", "US", "🇺🇸", 10, 10),
        Country("كندا", "Canada", "1", "CA", "🇨🇦", 10, 10),
        Country("الهند", "India", "91", "IN", "🇮🇳", 10, 10),
        Country("إندونيسيا", "Indonesia", "62", "ID", "🇮🇩", 9, 12),
        Country("ماليزيا", "Malaysia", "60", "MY", "🇲🇾", 9, 10),
    )

    val defaultCountry: Country = countries.first() // الجزائر +213

    fun findByDialCode(code: String): Country? =
        countries.firstOrNull { it.dialCode == code }
}
