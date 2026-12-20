package com.ummugulsum.aklimdayken.util

import com.ummugulsum.aklimdayken.data.local.ShoppingCategory
import java.util.Locale

/**
 * Kural tabanlı otomatik sınıflandırma: ürün adına bakıp market reyonunu tahmin eder.
 * "Süt" → Süt & Kahvaltılık, "Domates" → Meyve & Sebze, "Çamaşır suyu" → Temizlik...
 *
 * Nasıl çalışır?
 * 1) Ad küçük harfe çevrilir, Türkçe karakterler sadeleştirilir (ş→s, ü→u...), böylece "sut" da "süt" de eşleşir.
 * 2) Her reyonun anahtar kelimeleri taranır; kelime başı eşleşmesi aranır ("domatesler" → "domates").
 * 3) Birden çok eşleşme varsa EN UZUN anahtar kelime kazanır
 *    ("zeytinyağı" → Temel Gıda, çünkü "zeytinyagi" "zeytin"den daha uzun ve daha özel).
 */
object ShoppingCategorizer {
    private val turkish: Locale = Locale.forLanguageTag("tr-TR")

    private val keywords: Map<ShoppingCategory, List<String>> = mapOf(
        ShoppingCategory.MEYVE_SEBZE to listOf("domates", "salatalik", "biber", "patlican", "kabak", "balkabagi", "patates", "sogan", "sarimsak", "havuc", "marul", "maydanoz", "dereotu", "roka", "ispanak", "brokoli", "karnabahar", "lahana", "pirasa", "bezelye", "limon", "elma", "armut", "muz", "portakal", "mandalina", "cilek", "uzum", "karpuz", "kavun", "kiraz", "visne", "seftali", "kayisi", "erik", "nar", "ayva", "kivi", "avokado", "ananas", "mantar", "zencefil", "yesillik", "salata", "meyve", "sebze", "turp", "pancar", "enginar", "bamya", "kereviz", "greyfurt", "taze fasulye"),
        ShoppingCategory.SUT_KAHVALTI to listOf("sut", "yogurt", "ayran", "peynir", "kasar", "lor", "labne", "tereyag", "kaymak", "yumurta", "zeytin", "bal", "recel", "pekmez", "tahin", "krema", "kefir", "nutella", "helva", "margarin", "findik ezmesi", "fistik ezmesi", "krem peynir"),
        ShoppingCategory.ET_TAVUK to listOf("et", "kiyma", "kusbasi", "tavuk", "pirzola", "biftek", "kofte", "sucuk", "salam", "sosis", "pastirma", "jambon", "hindi", "balik", "somon", "hamsi", "levrek", "cipura", "karides", "kavurma", "doner", "bonfile", "ton baligi"),
        ShoppingCategory.FIRIN to listOf("ekmek", "lavas", "simit", "pogaca", "yufka", "bazlama", "pide", "galeta", "grisini", "kruvasan", "borek", "tortilla"),
        ShoppingCategory.TEMEL_GIDA to listOf("un", "seker", "tuz", "pirinc", "bulgur", "makarna", "eriste", "sehriye", "mercimek", "nohut", "barbunya", "yag", "zeytinyagi", "aycicek", "salca", "baharat", "karabiber", "kimyon", "sirke", "ketcap", "mayonez", "hardal", "konserve", "misir", "irmik", "nisasta", "maya", "kakao", "yulaf", "musli", "gevrek", "corba", "bulyon", "tarhana", "sos", "kuru fasulye", "pul biber", "domates salcasi", "biber salcasi", "zeytin yagi", "kabartma tozu"),
        ShoppingCategory.ATISTIRMALIK to listOf("cikolata", "biskuvi", "kraker", "cips", "gofret", "kek", "kurabiye", "lokum", "dondurma", "sakiz", "sekerleme", "kuruyemis", "findik", "fistik", "badem", "ceviz", "leblebi", "cekirdek", "pestil", "puding", "jelibon", "patlamis misir", "protein bar", "kuru kayisi", "kuru uzum"),
        ShoppingCategory.ICECEK to listOf("su", "soda", "kola", "gazoz", "cay", "kahve", "nescafe", "salgam", "limonata", "maden suyu", "meyve suyu", "portakal suyu", "visne suyu", "enerji icecegi", "soguk cay"),
        ShoppingCategory.TEMIZLIK to listOf("deterjan", "bulasik", "yumusatici", "temizleyici", "pecete", "sunger", "eldiven", "kirec", "folyo", "strec", "klor", "mop", "camasir suyu", "tuvalet kagidi", "kagit havlu", "cop poseti", "cop torbasi", "tuz ruhu", "oda kokusu", "toz bezi"),
        ShoppingCategory.KISISEL_BAKIM to listOf("sampuan", "sabun", "deodorant", "parfum", "krem", "losyon", "jilet", "ped", "tampon", "mendil", "pamuk", "ruj", "maskara", "oje", "aseton", "vitamin", "ilac", "dis macunu", "dis fircasi", "tiras kopugu", "bebek bezi", "kulak cubugu", "sac kremi", "dus jeli", "gunes kremi")
    )

    fun normalize(text: String): String {
        val lower = text.lowercase(turkish)
        val simple = buildString {
            lower.forEach { ch ->
                append(
                    when (ch) {
                        'ç' -> 'c'; 'ğ' -> 'g'; 'ı' -> 'i'; 'ö' -> 'o'; 'ş' -> 's'; 'ü' -> 'u'; 'â' -> 'a'; 'î' -> 'i'
                        in 'a'..'z' -> ch
                        else -> ' '
                    }
                )
            }
        }
        return simple.split(' ').filter { it.isNotBlank() }.joinToString(" ")
    }

    fun categorize(name: String): ShoppingCategory {
        val text = normalize(name)
        val words = text.split(' ')
        val padded = " $text"
        var best = ShoppingCategory.DIGER
        var bestLength = 0
        for ((category, list) in keywords) {
            for (keyword in list) {
                val matches = when {
                    keyword.contains(' ') -> padded.contains(" $keyword")       // çok kelimeli: "çamaşır suyu"
                    keyword.length <= 2 -> words.any { it == keyword }          // çok kısa: "su", "un", "et" birebir
                    else -> words.any { it.startsWith(keyword) }               // kelime başı: "domatesler"
                }
                if (matches && keyword.length > bestLength) {
                    best = category
                    bestLength = keyword.length
                }
            }
        }
        return best
    }
}
