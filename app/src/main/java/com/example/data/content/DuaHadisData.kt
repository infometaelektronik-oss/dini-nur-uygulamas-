package com.example.data.content

import java.util.Calendar

data class DuaItem(
    val id: String,
    val category: String,
    val title: String,
    val arabic: String,
    val reading: String,
    val meaningTr: String,
    val source: String
)

data class HadisItem(
    val id: String,
    val arabic: String,
    val textTr: String,
    val source: String
)

data class DailyAyetItem(
    val id: String,
    val surahAndAyah: String,
    val arabic: String,
    val textTr: String
)

object DuaHadisData {

    val categories = listOf(
        "Tümü", "Sabah", "Akşam", "Yemek", "Yolculuk", "Hastalık", "Şükür", "Tövbe", "Sıkıntı"
    )

    val duas: List<DuaItem> = listOf(
        DuaItem(
            id = "dua_sabah_1",
            category = "Sabah",
            title = "Sabah Duası",
            arabic = "أَصْبَحْنَا وَأَصْبَحَ الْمُلْكُ لِلَّهِ وَالْحَمْدُ لِلَّهِ، لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ",
            reading = "Asbahnâ ve asbeha'l-mülkü lillâhi ve'l-hamdü lillâh, lâ ilâhe illallâhü vahdehû lâ şerîke leh.",
            meaningTr = "Biz de bütün mülk de Allah'a ait olarak sabahladık. Hamd Allah'a mahsustur. Tek olan Allah'tan başka ilah yoktur, O'nun ortağı da yoktur.",
            source = "Müslim, Zikir, 74"
        ),
        DuaItem(
            id = "dua_sabah_2",
            category = "Sabah",
            title = "Seyyidü'l-İstiğfar",
            arabic = "اللَّهُمَّ أَنْتَ رَبِّي لَا إِلَهَ إِلَّا أَنْتَ، خَلَقْتَنِي وَأَنَا عَبْدُكَ",
            reading = "Allâhümme ente Rabbî lâ ilâhe illâ ente, halaktenî ve ene abdüke ve ene alâ ahdike ve va'dike me'steta'tü.",
            meaningTr = "Allah'ım! Sen benim Rabbimsin, Senden başka ilah yoktur. Beni Sen yarattın ve ben Senin kulunum. Gücüm yettiğince Sana verdiğim söz ve vaad üzereyim.",
            source = "Buhârî, Daavât, 2"
        ),
        DuaItem(
            id = "dua_aksam_1",
            category = "Akşam",
            title = "Akşam Duası",
            arabic = "أَمْسَيْنَا وَأَمْسَى الْمُلْكُ لِلَّهِ وَالْحَمْدُ لِلَّهِ، لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ",
            reading = "Emseynâ ve emse'l-mülkü lillâhi ve'l-hamdü lillâh, lâ ilâhe illallâhü vahdehû lâ şerîke leh.",
            meaningTr = "Biz de bütün mülk de Allah'a ait olarak akşamladık. Hamd Allah'a mahsustur. Tek olan Allah'tan başka ilah yoktur.",
            source = "Müslim, Zikir, 74"
        ),
        DuaItem(
            id = "dua_aksam_2",
            category = "Akşam",
            title = "Korunma Duası",
            arabic = "بِسْمِ اللَّهِ الَّذِي لَا يَضُرُّ مَعَ اسْمِهِ شَيْءٌ فِي الْأَرْضِ وَلَا فِي السَّمَاءِ وَهُوَ السَّمِيعُ الْعَلِيمُ",
            reading = "Bismillâhillezî lâ yedurru me'asmihî şey'ün fi'l-ardı ve lâ fi's-semâi ve hüve's-Semîu'l-Alîm.",
            meaningTr = "İsmi anıldığında yerde ve gökte hiçbir şeyin zarar veremediği Allah'ın adıyla! O her şeyi işiten ve bilendir.",
            source = "Ebû Dâvûd, Edeb, 101"
        ),
        DuaItem(
            id = "dua_yemek_1",
            category = "Yemek",
            title = "Yemek Sonrası Hamd Duası",
            arabic = "الْحَمْدُ لِلَّهِ الَّذِي أَطْعَمَنَا وَسَقَانَا وَجَعَلَنَا مُسْلِمِينَ",
            reading = "Elhamdülillâhillezî et'amenâ ve sekânâ ve cealenâ Müslimîn.",
            meaningTr = "Bizi yediren, içiren ve Müslümanlardan kılan Allah'a hamd olsun.",
            source = "Ebû Dâvûd, Et'ime, 52"
        ),
        DuaItem(
            id = "dua_yemek_2",
            category = "Yemek",
            title = "İftar Duası",
            arabic = "اللَّهُمَّ لَكَ صُمْتُ وَعَلَى رِزْقِكَ أَفْطَرْتُ",
            reading = "Allâhümme leke sumtü ve alâ rızkıke eftartü.",
            meaningTr = "Allah'ım! Senin rızan için oruç tuttum ve Senin verdiğin rızıkla orucumu açtım.",
            source = "Ebû Dâvûd, Savm, 22"
        ),
        DuaItem(
            id = "dua_yolculuk_1",
            category = "Yolculuk",
            title = "Yolculuk Duası",
            arabic = "سُبْحَانَ الَّذِي سَخَّرَ لَنَا هَذَا وَمَا كُنَّا لَهُ مُقْرِنِينَ وَإِنَّا إِلَى رَبِّنَا لَمُنْقَلِبُونَ",
            reading = "Sübhânellezî sehhara lenâ hâzâ ve mâ künnâ lehû mukrinîn ve innâ ilâ Rabbinâ lemünkalibûn.",
            meaningTr = "Bunu hizmetimize veren Allah'ı tenzih ederiz; yoksa biz buna güç yetiremezdik. Şüphesiz biz Rabbimize döneceğiz.",
            source = "Zuhruf, 43/13-14"
        ),
        DuaItem(
            id = "dua_hastalik_1",
            category = "Hastalık",
            title = "Şifa Duası",
            arabic = "أَذْهِبِ الْبَأْسَ رَبَّ النَّاسِ، اشْفِ وَأَنْتَ الشَّافِي، لَا شِفَاءَ إِلَّا شِفَاؤُكَ، شِفَاءً لَا يُغَادِرُ سَقَمًا",
            reading = "Ezhibi'l-be'se Rabbe'n-nâs, işfi ve ente'ş-Şâfî, lâ şifâe illâ şifâüke, şifâen lâ yügâdiru sekamâ.",
            meaningTr = "Ey insanların Rabbi! Hastalığı gider, şifa ver. Şifa veren ancak Sensin. Senin şifandan başka şifa yoktur. Öyle bir şifa ver ki geride hiçbir hastalık bırakmasın.",
            source = "Buhârî, Tıb, 38"
        ),
        DuaItem(
            id = "dua_sukur_1",
            category = "Şükür",
            title = "Zikir ve Şükür Duası",
            arabic = "اللَّهُمَّ أَعِنِّي عَلَى ذِكْرِكَ وَشُكْرِكَ وَحُسْنِ عِبَادَتِكَ",
            reading = "Allâhümme einnî alâ zikrike ve şükrike ve husni ibâdetik.",
            meaningTr = "Allah'ım! Seni zikretmekte, Sana şükretmekte ve Sana güzelce kulluk etmekte bana yardım eyle.",
            source = "Ebû Dâvûd, Vitir, 26"
        ),
        DuaItem(
            id = "dua_tovbe_1",
            category = "Tövbe",
            title = "İstiğfar Duası",
            arabic = "أَسْتَغْفِرُ اللَّهَ الْعَظِيمَ الَّذِي لَا إِلَهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ وَأَتُوبُ إِلَيْهِ",
            reading = "Estağfirullâhe'l-Azîm ellezî lâ ilâhe illâ hüve'l-Hayyü'l-Kayyûm ve etûbü ileyh.",
            meaningTr = "Kendisinden başka ilah bulunmayan, Hayy ve Kayyûm olan yüce Allah'tan bağışlanma diler ve O'na tövbe ederim.",
            source = "Ebû Dâvûd, Vitir, 26"
        ),
        DuaItem(
            id = "dua_sikinti_1",
            category = "Sıkıntı",
            title = "Üzüntü ve Sıkıntı Duası",
            arabic = "حَسْبُنَا اللَّهُ وَنِعْمَ الْوَكِيلُ",
            reading = "Hasbünallâhü ve ni'me'l-vekîl.",
            meaningTr = "Allah bize yeter, O ne güzel vekildir!",
            source = "Âl-i İmrân, 3/173"
        ),
        DuaItem(
            id = "dua_sikinti_2",
            category = "Sıkıntı",
            title = "Yunus (a.s.) Duası",
            arabic = "لَا إِلَهَ إِلَّا أَنْتَ سُبْحَانَكَ إِنِّي كُنْتُ مِنَ الظَّالِمِينَ",
            reading = "Lâ ilâhe illâ ente sübhâneke innî küntü mine'z-zâlimîn.",
            meaningTr = "Senden başka hiçbir ilah yoktur. Seni tüm eksikliklerden tenzih ederim. Gerçekten ben nefsine zulmedenlerden oldum.",
            source = "Enbiyâ, 21/87"
        )
    )

    val hadisler: List<HadisItem> = listOf(
        HadisItem(
            id = "hadis_1",
            arabic = "إِنَّمَا الْأَعْمَالُ بِالنِّيَّاتِ، وَإِنَّمَا لِكُلِّ امْرِئٍ مَا نَوَى",
            textTr = "Ameller niyetlere göredir. Herkese ancak niyet ettiği şeyin karşılığı vardır.",
            source = "Buhârî, Bed'ü'l-Vahy, 1"
        ),
        HadisItem(
            id = "hadis_2",
            arabic = "خَيْرُكُمْ مَنْ تَعَلَّمَ الْقُرْآنَ وَعَلَّمَهُ",
            textTr = "Sizin en hayırlınız Kur'an'ı öğrenen ve öğreteninizdir.",
            source = "Buhârî, Fezâilü'l-Kur'ân, 21"
        ),
        HadisItem(
            id = "hadis_3",
            arabic = "لَا يُؤْمِنُ أَحَدُكُمْ حَتَّى يُحِبَّ لِأَخِيهِ مَا يُحِبُّ لِنَفْسِهِ",
            textTr = "Sizden biriniz kendisi için arzu edip sevdiği şeyi din kardeşi için de arzu edip sevmedikçe hakkıyla iman etmiş olmaz.",
            source = "Buhârî, Îmân, 7"
        ),
        HadisItem(
            id = "hadis_4",
            arabic = "الطُّهُورُ شَطْرُ الْإِيمَانِ وَالْحَمْدُ لِلَّهِ تَمْلَأُ الْمِيزَانَ",
            textTr = "Temizlik imanın yarısıdır. Elhamdülillah demek mizanı doldurur.",
            source = "Müslim, Tahâret, 1"
        ),
        HadisItem(
            id = "hadis_5",
            arabic = "أَحَبُّ الْأَعْمَالِ إِلَى اللَّهِ أَدْوَمُهَا وَإِنْ قَلَّ",
            textTr = "Allah'a en sevimli olan amel, az da olsa devamlı yapılanıdır.",
            source = "Buhârî, Rikâk, 18"
        ),
        HadisItem(
            id = "hadis_6",
            arabic = "تَبَسُّمُكَ فِي وَجْهِ أَخِيكَ لَكَ صَدَقَةٌ",
            textTr = "Din kardeşinin yüzüne tebessüm etmen senin için sadakadır.",
            source = "Tirmizî, Birr, 36"
        ),
        HadisItem(
            id = "hadis_7",
            arabic = "الدُّعَاءُ هُوَ الْعِبَادَةُ",
            textTr = "Dua ibadetin ta kendisidir.",
            source = "Tirmizî, Daavât, 1"
        ),
        HadisItem(
            id = "hadis_8",
            arabic = "مَنْ سَلَكَ طَرِيقًا يَلْتَمِسُ فِيهِ عِلْمًا سَهَّلَ اللَّهُ لَهُ طَرِيقًا إِلَى الْجَنَّةِ",
            textTr = "Kim ilim öğrenmek amacıyla bir yola koyulursa Allah ona cennete giden yolu kolaylaştırır.",
            source = "Müslim, Zikir, 39"
        )
    )

    val dailyAyetler: List<DailyAyetItem> = listOf(
        DailyAyetItem(
            id = "ayet_1",
            surahAndAyah = "Ra'd Suresi, 28. Ayet",
            arabic = "أَلَا بِذِكْرِ اللَّهِ تَطْمَئِنُّ الْقُلُوبُ",
            textTr = "Biliniz ki, kalpler ancak Allah'ı anmakla huzur bulur."
        ),
        DailyAyetItem(
            id = "ayet_2",
            surahAndAyah = "İnşirâh Suresi, 5-6. Ayetler",
            arabic = "فَإِنَّ مَعَ الْعُسْرِ يُسْرًا ۝ إِنَّ مَعَ الْعُسْرِ يُسْرًا",
            textTr = "Şüphesiz güçlükle beraber bir kolaylık vardır. Gerçekten, güçlükle beraber bir kolaylık vardır."
        ),
        DailyAyetItem(
            id = "ayet_3",
            surahAndAyah = "Bakara Suresi, 152. Ayet",
            arabic = "فَاذْكُرُونِي أَذْكُرْكُمْ وَاشْكُرُوا لِي وَلَا تَكْفُرُونِ",
            textTr = "Öyleyse siz beni anın ki ben de sizi anayım. Bana şükredin, sakın nankörlük etmeyin."
        ),
        DailyAyetItem(
            id = "ayet_4",
            surahAndAyah = "Bakara Suresi, 286. Ayet",
            arabic = "لَا يُكَلِّفُ اللَّهُ نَفْسًا إِلَّا وُسْعَهَا",
            textTr = "Allah bir kimseyi ancak gücünün yettiği şeyle yükümlü kılar."
        ),
        DailyAyetItem(
            id = "ayet_5",
            surahAndAyah = "Mü'min Suresi, 60. Ayet",
            arabic = "وَقَالَ رَبُّكُمُ ادْعُونِي أَسْتَجِبْ لَكُمْ",
            textTr = "Rabbiniz şöyle buyurdu: Bana dua edin, duanıza karşılık vereyim."
        ),
        DailyAyetItem(
            id = "ayet_6",
            surahAndAyah = "Zümer Suresi, 53. Ayet",
            arabic = "لَا تَقْنَطُوا مِن رَّحْمَةِ اللَّهِ إِنَّ اللَّهَ يَغْفِرُ الذُّنُوبَ جَمِيعًا",
            textTr = "Allah'ın rahmetinden ümidinizi kesmeyin. Şüphesiz Allah bütün günahları bağışlar."
        )
    )

    fun dailyAyet(cal: Calendar = Calendar.getInstance()): DailyAyetItem {
        val idx = cal.get(Calendar.DAY_OF_YEAR)
        return dailyAyetler[idx % dailyAyetler.size]
    }

    fun dailyHadis(cal: Calendar = Calendar.getInstance()): HadisItem {
        val idx = cal.get(Calendar.DAY_OF_YEAR)
        return hadisler[idx % hadisler.size]
    }

    fun dailyDua(cal: Calendar = Calendar.getInstance()): DuaItem {
        val idx = cal.get(Calendar.DAY_OF_YEAR)
        return duas[idx % duas.size]
    }
}
