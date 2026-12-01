package com.example.data.content

data class NamazDuaItem(
    val id: String,
    val group: String, // NAMAZ_DUALARI, KISA_SURELER, TESBIHAT
    val title: String,
    val arabic: String,
    val reading: String,
    val meaningTr: String
)

data class RekatStep(
    val rekatNumber: Int,
    val summary: String,
    val details: List<String>
)

data class NamazGuideItem(
    val id: String,
    val name: String,
    val totalRekatLabel: String,
    val category: String, // FARZ_VAKIT, VITIR, NAFILE
    val sections: List<NamazSectionGuide>
)

data class NamazSectionGuide(
    val sectionTitle: String,
    val niyet: String,
    val steps: List<RekatStep>
)

object PrayerGuideData {

    // Diyanet İşleri Başkanlığı resmi namaz duaları ve kısa sureleri esas alınmıştır.
    val prayerDuas: List<NamazDuaItem> = listOf(
        NamazDuaItem(
            id = "euzu_besmele",
            group = "NAMAZ_DUALARI",
            title = "Eûzü Besmele",
            arabic = "أَعُوذُ بِاللَّهِ مِنَ الشَّيْطَانِ الرَّجِيمِ ۝ بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
            reading = "Eûzü billâhi mine'ş-şeytâni'r-racîm. Bismillâhi'r-Rahmâni'r-Rahîm.",
            meaningTr = "Kovulmuş şeytandan Allah'a sığınırım. Rahmân ve Rahîm olan Allah'ın adıyla."
        ),
        NamazDuaItem(
            id = "subhaneke",
            group = "NAMAZ_DUALARI",
            title = "Sübhaneke Duası",
            arabic = "سُبْحَانَكَ اللَّهُمَّ وَبِحَمْدِكَ وَتَبَارَكَ اسْمُكَ وَتَعَالَى جَدُّكَ (وَجَلَّ ثَنَاؤُكَ) وَلَا إِلَهَ غَيْرُكَ",
            reading = "Sübhânekellâhümme ve bi-hamdik, ve tebârekesmük, ve teâlâ ceddük, (ve celle senâük*) ve lâ ilâhe gayrük.\n(*Yalnız cenaze namazında okunur.)",
            meaningTr = "Allah'ım! Sen eksik sıfatlardan pak ve uzaksın. Seni daima böyle tenzih eder ve överim. Senin adın mübarektir. Varlığın her şeyden üstündür. Senden başka ilah yoktur."
        ),
        NamazDuaItem(
            id = "fatiha",
            group = "NAMAZ_DUALARI",
            title = "Fâtiha Suresi",
            arabic = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ ۝ الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ ۝ الرَّحْمَٰنِ الرَّحِيمِ ۝ مَالِكِ يَوْمِ الدِّينِ ۝ إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَعِينُ ۝ اهْدِنَا الصِّرَاطَ الْمُسْتَقِيمَ ۝ صِرَاطَ الَّذِينَ أَنْعَمْتَ عَلَيْهِمْ غَيْرِ الْمَغْضُوبِ عَلَيْهِمْ وَلَا الضَّالِّينَ",
            reading = "Bismillâhi'r-Rahmâni'r-Rahîm. Elhamdü lillâhi Rabbi'l-âlemîn. Er-Rahmâni'r-Rahîm. Mâliki yevmi'd-dîn. İyyâke na'büdü ve iyyâke nestaîn. İhdina's-sırâta'l-müstakîm. Sırâtallezîne en'amte aleyhim gayri'l-mağdûbi aleyhim ve le'd-dâllîn.",
            meaningTr = "Rahmân ve Rahîm olan Allah'ın adıyla. Hamd, âlemlerin Rabbi Allah'a mahsustur. O Rahmân'dır, Rahîm'dir. Din gününün (hesap gününün) sahibidir. (Rabbimiz!) Ancak Sana kulluk eder ve yalnız Senden yardım dileriz. Bizi doğru yola ilet; kendilerine nimet verdiklerinin yoluna; gazaba uğrayanların ve sapıtanların yoluna değil."
        ),
        NamazDuaItem(
            id = "ruku_secde",
            group = "NAMAZ_DUALARI",
            title = "Rükû ve Secde Tesbihleri",
            arabic = "سُبْحَانَ رَبِّيَ الْعَظِيمِ ۝ سَمِعَ اللَّهُ لِمَنْ حَمِدَهُ ۝ رَبَّنَا لَكَ الْحَمْدُ ۝ سُبْحَانَ رَبِّيَ الْأَعْلَى",
            reading = "Rükûda (3 kez): Sübhâne Rabbiye'l-Azîm.\nRükûdan doğrulurken: Semiallâhü limen hamideh.\nAyakta: Rabbenâ leke'l-hamd.\nSecdede (3 kez): Sübhâne Rabbiye'l-A'lâ.",
            meaningTr = "Büyük olan Rabbim her türlü noksanlıktan münezzehtir. Allah kendisine hamd edeni işitir. Rabbimiz, hamd Sana mahsustur. En yüce olan Rabbim her türlü noksanlıktan münezzehtir."
        ),
        NamazDuaItem(
            id = "ettehiyyatu",
            group = "NAMAZ_DUALARI",
            title = "Ettehiyyatü Duası",
            arabic = "التَّحِيَّاتُ لِلَّهِ وَالصَّلَوَاتُ وَالطَّيِّبَاتُ، السَّلَامُ عَلَيْكَ أَيُّهَا النَّبِيُّ وَرَحْمَةُ اللَّهِ وَبَرَكَاتُهُ، السَّلَامُ عَلَيْنَا وَعَلَى عِبَادِ اللَّهِ الصَّالِحِينَ، أَشْهَدُ أَنْ لَا إِلَهَ إِلَّا اللَّهُ وَأَشْهَدُ أَنَّ مُحَمَّدًا عَبْدُهُ وَرَسُولُهُ",
            reading = "Ettehiyyâtü lillâhi ve's-salevâtü ve't-tayyibât. Es-selâmü aleyke eyyühe'n-Nebiyyü ve rahmetullâhi ve berekâtüh. Es-selâmü aleynâ ve alâ ibâdillâhi's-sâlihîn. Eşhedü en lâ ilâhe illallâh ve eşhedü enne Muhammeden abdühû ve Resûlüh.",
            meaningTr = "Dil, beden ve mal ile yapılan bütün ibadetler Allah'a mahsustur. Ey Peygamber! Allah'ın selamı, rahmeti ve bereketi senin üzerine olsun. Selam bizim ve Allah'ın salih kullarının üzerine olsun. Şahitlik ederim ki Allah'tan başka ilah yoktur ve yine şahitlik ederim ki Muhammed O'nun kulu ve elçisidir."
        ),
        NamazDuaItem(
            id = "allahumme_salli",
            group = "NAMAZ_DUALARI",
            title = "Allahümme Salli",
            arabic = "اللَّهُمَّ صَلِّ عَلَى مُحَمَّدٍ وَعَلَى آلِ مُحَمَّدٍ، كَمَا صَلَّيْتَ عَلَى إِبْرَاهِيمَ وَعَلَى آلِ إِبْرَاهِيمَ إِنَّكَ حَمِيدٌ مَجِيدٌ",
            reading = "Allâhümme salli alâ Muhammedin ve alâ âli Muhammed, kemâ salleyte alâ İbrâhîme ve alâ âli İbrâhîm, inneke Hamîdün Mecîd.",
            meaningTr = "Allah'ım! İbrahim'e ve İbrahim'in ailesine rahmet ettiğin gibi Muhammed'e ve Muhammed'in ailesine de rahmet eyle. Şüphesiz Sen övülmeye layık ve şanı yüce olansın."
        ),
        NamazDuaItem(
            id = "allahumme_barik",
            group = "NAMAZ_DUALARI",
            title = "Allahümme Barik",
            arabic = "اللَّهُمَّ بَارِكْ عَلَى مُحَمَّدٍ وَعَلَى آلِ مُحَمَّدٍ، كَمَا بَارَكْتَ عَلَى إِبْرَاهِيمَ وَعَلَى آلِ إِبْرَاهِيمَ إِنَّكَ حَمِيدٌ مَجِيدٌ",
            reading = "Allâhümme bârik alâ Muhammedin ve alâ âli Muhammed, kemâ bârekte alâ İbrâhîme ve alâ âli İbrâhîm, inneke Hamîdün Mecîd.",
            meaningTr = "Allah'ım! İbrahim'e ve İbrahim'in ailesine bereket ihsan ettiğin gibi Muhammed'e ve Muhammed'in ailesine de bereket ihsan eyle. Şüphesiz Sen övülmeye layık ve şanı yüce olansın."
        ),
        NamazDuaItem(
            id = "rabbena_atina",
            group = "NAMAZ_DUALARI",
            title = "Rabbenâ Âtinâ ve Rabbenâğfirlî",
            arabic = "رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الْآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ ۝ رَبَّنَا اغْفِرْ لِي وَلِوَالِدَيَّ وَلِلْمُؤْمِنِينَ يَوْمَ يَقُومُ الْحِسَابُ",
            reading = "Rabbenâ âtinâ fi'd-dünyâ haseneten ve fi'l-âhireti haseneten ve kınâ azâbe'n-nâr. Rabbenağfirlî ve li-vâlideyye ve li'l-mü'minîne yevme yekûmü'l-hisâb.",
            meaningTr = "Rabbimiz! Bize dünyada da iyilik ver, ahirette de iyilik ver ve bizi cehennem azabından koru. Rabbimiz! Hesap görüleceği gün beni, anne babamı ve bütün müminleri bağışla."
        ),
        NamazDuaItem(
            id = "kunut_dualari",
            group = "NAMAZ_DUALARI",
            title = "Kunut Duaları (Vitir Namazı)",
            arabic = "اللَّهُمَّ إِنَّا نَسْتَعِينُكَ وَنَسْتَغْفِرُكَ وَنَسْتَهْدِيكَ وَنُؤْمِنُ بِكَ وَنَتُوبُ إِلَيْكَ وَنَتَوَكَّلُ عَلَيْكَ وَنُثْنِي عَلَيْكَ الْخَيْرَ كُلَّهُ نَشْكُرُكَ وَلَا نَكْفُرُكَ وَنَخْلَعُ وَنَتْرُكُ مَنْ يَفْجُرُكَ ۝ اللَّهُمَّ إِيَّاكَ نَعْبُدُ وَلَكَ نُصَلِّي وَنَسْجُدُ وَإِلَيْكَ نَسْعَى وَنَحْفِدُ نَرْجُو رَحْمَتَكَ وَنَخْشَى عَذَابَكَ إِنَّ عَذَابَكَ بِالْكُفَّارِ مُلْحِقٌ",
            reading = "Allâhümme innâ nesteînüke ve nestağfirüke ve nestehdîk. Ve nü'minü bike ve netûbü ileyk. Ve netevekkelü aleyke ve nüsnî aleyke'l-hayra küllehû neşkürüke ve lâ nekfürük, ve nahleu ve netrükü men yefcürük.\nAllâhümme iyyâke na'büdü ve leke nüsallî ve nescüd, ve ileyke nes'â ve nahfid, nercû rahmeteke ve nahşâ azâbek, inne azâbeke bi'l-küffâri mülhik.",
            meaningTr = "Allah'ım! Senden yardım dileriz, günahlarımızı bağışlamanı isteriz, razı olduğun şeylere hidayet etmeni isteriz. Sana iman eder, Sana tövbe eder ve Sana güveniriz. Bütün hayırlarla Seni överiz, Sana şükrederiz, nankörlük etmeyiz. Sana isyan edeni terk ederiz.\nAllah'ım! Biz yalnız Sana kulluk ederiz. Namazı yalnız Senin için kılarız, ancak Sana secde ederiz. Yalnız Sana koşar ve Sana yaklaştıracak şeyleri kazanmaya çalışırız. Rahmetini umar, azabından korkarız. Şüphesiz Senin azabın inkarcılara ulaşacaktır."
        ),
        NamazDuaItem(
            id = "selam",
            group = "NAMAZ_DUALARI",
            title = "Selam",
            arabic = "السَّلَامُ عَلَيْكُمْ وَرَحْمَةُ اللَّهِ",
            reading = "Önce sağa, sonra sola baş çevrilerek: Es-selâmü aleyküm ve rahmetullâh.",
            meaningTr = "Allah'ın selamı ve rahmeti üzerinize olsun."
        ),
        // 10 Kısa Sure
        NamazDuaItem(
            id = "sure_fil",
            group = "KISA_SURELER",
            title = "Fîl Suresi",
            arabic = "أَلَمْ تَرَ كَيْفَ فَعَلَ رَبُّكَ بِأَصْحَابِ الْفِيلِ ۝ أَلَمْ يَجْعَلْ كَيْدَهُمْ فِي تَضْلِيلٍ ۝ وَأَرْسَلَ عَلَيْهِمْ طَيْرًا أَبَابِيلَ ۝ تَرْمِيهِم بِحِجَارَةٍ مِّن سِجِّيلٍ ۝ فَجَعَلَهُمْ كَعَصْفٍ مَّأْكُولٍ",
            reading = "Elem tera keyfe feale Rabbüke bi-ashâbi'l-fîl. Elem yec'al keydehüm fî tadlîl. Ve ersele aleyhim tayran ebâbîl. Termîhim bi-hicâratin min siccîl. Fecealehüm ke-asfin me'kûl.",
            meaningTr = "Rabbinin fil sahiplerine neler ettiğini görmedin mi? Onların tuzaklarını boşa çıkarmadı mı? Üzerlerine sürü sürü kuşlar gönderdi. O kuşlar onların üzerine pişkin tuğladan yapılmış taşlar yağdırıyordu. Böylece Allah onları yenilip çiğnenmiş ekine çevirdi."
        ),
        NamazDuaItem(
            id = "sure_kureys",
            group = "KISA_SURELER",
            title = "Kureyş Suresi",
            arabic = "لِإِيلَافِ قُرَيْشٍ ۝ إِيلَافِهِمْ رِحْلَةَ الشِّتَاءِ وَالصَّيْفِ ۝ فَلْيَعْبُدُوا رَبَّ هَٰذَا الْبَيْتِ ۝ الَّذِي أَطْعَمَهُم مِّن جُوعٍ وَآمَنَهُم مِّنْ خَوْفٍ",
            reading = "Li-îlâfi Kureyş. Îlâfihim rihlete'ş-şitâi ve's-sayf. Felya'büdû Rabbe hâze'l-beyt. Ellezî et'amehüm min cûin ve âmenehüm min havf.",
            meaningTr = "Kureyş'in güvenliğini ve esenliğini sağladığı için; yaz ve kış yolculuklarında onları güvende kıldığı için bu Beyt'in (Kâbe'nin) Rabbine kulluk etsinler. O Rab ki onları açlıktan kurtarıp doyurdu ve korkudan emin kıldı."
        ),
        NamazDuaItem(
            id = "sure_maun",
            group = "KISA_SURELER",
            title = "Mâûn Suresi",
            arabic = "أَرَأَيْتَ الَّذِي يُكَذِّبُ بِالدِّينِ ۝ فَذَٰلِكَ الَّذِي يَدُعُّ الْيَتِيمَ ۝ وَلَا يَحُضُّ عَلَىٰ طَعَامِ الْمِسْكِينِ ۝ فَوَيْلٌ لِّلْمُصَلِّينَ ۝ الَّذِينَ هُمْ عَن صَلَاتِهِمْ سَاهُونَ ۝ الَّذِينَ هُمْ يُرَاءُونَ ۝ وَيَمْنَعُونَ الْمَاعُونَ",
            reading = "Eraeytellezî yükezzibü bi'd-dîn. Fezâlikellezî yedu'u'l-yetîm. Ve lâ yehuddu alâ taâmi'l-miskîn. Feveylün li'l-musallîn. Ellezîne hüm an salâtihim sâhûn. Ellezîne hüm yürâûn. Ve yemneûne'l-mâûn.",
            meaningTr = "Dini yalanlayanı gördün mü? İşte o, yetimi itip kakar; yoksulu doyurmaya teşvik etmez. Yazıklar olsun o namaz kılanlara ki, onlar namazlarından gafil (ciddiyetsiz)dirler. Onlar gösteriş yaparlar ve en ufak bir yardımı bile esirgerler."
        ),
        NamazDuaItem(
            id = "sure_kevser",
            group = "KISA_SURELER",
            title = "Kevser Suresi",
            arabic = "إِنَّا أَعْطَيْنَاكَ الْكَوْثَرَ ۝ فَصَلِّ لِرَبِّكَ وَانْحَرْ ۝ إِنَّ شَانِئَكَ هُوَ الْأَبْتَرُ",
            reading = "İnnâ a'taynâke'l-kevser. Fesalli li-Rabbike venhar. İnne şânieke hüve'l-ebter.",
            meaningTr = "Şüphesiz biz sana Kevser'i (bol hayır ve bereketi) verdik. Öyleyse Rabbin için namaz kıl ve kurban kes. Muhakkak ki asıl soyu kesik olan sana kin besleyendir."
        ),
        NamazDuaItem(
            id = "sure_kafirun",
            group = "KISA_SURELER",
            title = "Kâfirûn Suresi",
            arabic = "قُلْ يَا أَيُّهَا الْكَافِرُونَ ۝ لَا أَعْبُدُ مَا تَعْبُدُونَ ۝ وَلَا أَنتُمْ عَابِدُونَ مَا أَعْبُدُ ۝ وَلَا أَنَا عَابِدٌ مَّا عَبَدتُّمْ ۝ وَلَا أَنتُمْ عَابِدُونَ مَا أَعْبُدُ ۝ لَكُمْ دِينُكُمْ وَلِيَ دِينِ",
            reading = "Kul yâ eyyühe'l-kâfirûn. Lâ a'büdü mâ ta'büdûn. Ve lâ entüm âbidûne mâ a'büd. Ve lâ ene âbidün mâ abedtüm. Ve lâ entüm âbidûne mâ a'büd. Leküm dînüküm veliye dîn.",
            meaningTr = "De ki: Ey kâfirler! Ben sizin taptıklarınıza tapmam. Siz de benim kulluk ettiğime kulluk edecek değilsiniz. Ben sizin taptıklarınıza asla tapacak değilim. Siz de benim kulluk ettiğime kulluk edecek değilsiniz. Sizin dininiz size, benim dinim banadır."
        ),
        NamazDuaItem(
            id = "sure_nasr",
            group = "KISA_SURELER",
            title = "Nasr Suresi",
            arabic = "إِذَا جَاءَ نَصْرُ اللَّهِ وَالْفَتْحُ ۝ وَرَأَيْتَ النَّاسَ يَدْخُلُونَ فِي دِينِ اللَّهِ أَفْوَاجًا ۝ فَسَبِّحْ بِحَمْدِ رَبِّكَ وَاسْتَغْفِرْهُ ۚ إِنَّهُ كَانَ تَوَّابًا",
            reading = "İzâ câe nasrullâhi ve'l-feth. Ve raeyte'n-nâse yedhulûne fî dînillâhi efvâcâ. Fesebbih bi-hamdi Rabbike vestağfirh, innehû kâne tevvâbâ.",
            meaningTr = "Allah'ın yardımı ve fetih geldiğinde, insanların dalga dalga Allah'ın dinine girdiklerini gördüğünde, Rabbini hamd ile tesbih et ve O'ndan bağışlanma dile. Çünkü O tövbeleri çok kabul edendir."
        ),
        NamazDuaItem(
            id = "sure_tebbet",
            group = "KISA_SURELER",
            title = "Tebbet Suresi",
            arabic = "تَبَّتْ يَدَا أَبِي لَهَبٍ وَتَبَّ ۝ مَا أَغْنَىٰ عَنْهُ مَالُهُ وَمَا كَسَبَ ۝ سَيَصْلَىٰ نَارًا ذَاتَ لَهَبٍ ۝ وَامْرَأَتُهُ حَمَّالَةَ الْحَطَبِ ۝ فِي جِيدِهَا حَبْلٌ مِّن مَّسَدٍ",
            reading = "Tebbet yedâ ebî lehebin ve tebb. Mâ ağnâ anhü mâlühû ve mâ keseb. Seyaslâ nâran zâte leheb. Vemraetühû hammâlete'l-hatab. Fî cîdihâ hablün min mesed.",
            meaningTr = "Ebu Leheb'in iki eli kurusun, kendisi de mahvolsun! Malı da, kazandıkları da ona hiçbir fayda vermedi. O alevli bir ateşe girecektir. Odun taşıyıcısı olarak karısı da boynunda hurma lifinden bükülmüş bir ip olduğu halde oraya girecektir."
        ),
        NamazDuaItem(
            id = "sure_ihlas",
            group = "KISA_SURELER",
            title = "İhlâs Suresi",
            arabic = "قُلْ هُوَ اللَّهُ أَحَدٌ ۝ اللَّهُ الصَّمَدُ ۝ لَمْ يَلِدْ وَلَمْ يُولَدْ ۝ وَلَمْ يَكُن لَّهُ كُفُوًا أَحَدٌ",
            reading = "Kul hüvallâhü ehad. Allâhü's-samed. Lem yelid ve lem yûled. Ve lem yekün lehû küfüven ehad.",
            meaningTr = "De ki: O Allah birdir. Allah sameddir (her şey O'na muhtaç, O hiçbir şeye muhtaç değildir). O doğurmamış ve doğrulmamıştır. O'nun hiçbir dengi yoktur."
        ),
        NamazDuaItem(
            id = "sure_felak",
            group = "KISA_SURELER",
            title = "Felak Suresi",
            arabic = "قُلْ أَعُوذُ بِرَبِّ الْفَلَقِ ۝ مِن شَرِّ مَا خَلَقَ ۝ وَمِن شَرِّ غَاسِقٍ إِذَا وَقَبَ ۝ وَمِن شَرِّ النَّفَّاثَاتِ فِي الْعُقَدِ ۝ وَمِن شَرِّ حَاسِدٍ إِذَا حَسَدَ",
            reading = "Kul eûzü bi-Rabbi'l-felak. Min şerri mâ halak. Ve min şerri gâsikın izâ vekab. Ve min şerri'n-neffâsâti fi'l-ukad. Ve min şerri hâsidin izâ hased.",
            meaningTr = "De ki: Sabahın Rabbine sığınırım; yarattığı şeylerin şerrinden, karanlığı çöktüğü zaman gecenin şerrinden, düğümlere üfleyen büyücülerin şerrinden ve kıskandığı zaman kıskanç kişinin şerrinden."
        ),
        NamazDuaItem(
            id = "sure_nas",
            group = "KISA_SURELER",
            title = "Nâs Suresi",
            arabic = "قُلْ أَعُوذُ بِرَبِّ النَّاسِ ۝ مَلِكِ النَّاسِ ۝ إِلَٰهِ النَّاسِ ۝ مِن شَرِّ الْوَسْوَاسِ الْخَنَّاسِ ۝ الَّذِي يُوَسْوِسُ فِي صُدُورِ النَّاسِ ۝ مِنَ الْجِنَّةِ وَالنَّاسِ",
            reading = "Kul eûzü bi-Rabbi'n-nâs. Meliki'n-nâs. İlâhi'n-nâs. Min şerri'l-vesvâsi'l-hannâs. Ellezî yüvesvisü fî sudûri'n-nâs. Mine'l-cinneti ve'n-nâs.",
            meaningTr = "De ki: İnsanların Rabbine, insanların malikine, insanların ilahına sığınırım; cinlerden ve insanlardan olup insanların kalplerine vesvese veren o sinsi vesvesecinin şerrinden."
        ),
        // Tesbihat
        NamazDuaItem(
            id = "ayetel_kursi",
            group = "TESBIHAT",
            title = "Âyetel Kürsî (Bakara, 255)",
            arabic = "اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ ۚ لَا تَأْخُذُهُ سِنَةٌ وَلَا نَوْمٌ ۚ لَّهُ مَا فِي السَّمَاوَاتِ وَمَا فِي الْأَرْضِ ۗ مَن ذَا الَّذِي يَشْفَعُ عِندَهُ إِلَّا بِإِذْنِهِ ۚ يَعْلَمُ مَا بَيْنَ أَيْدِيهِمْ وَمَا خَلْفَهُمْ ۖ وَلَا يُحِيطُونَ بِشَيْءٍ مِّنْ عِلْمِهِ إِلَّا بِمَا شَاءَ ۚ وَسِعَ كُرْسِيُّهُ السَّمَاوَاتِ وَالْأَرْضَ ۖ وَلَا يَئُودُهُ حِفْظُهُمَا ۚ وَهُوَ الْعَلِيُّ الْعَظِيمُ",
            reading = "Allâhü lâ ilâhe illâ hüve'l-Hayyü'l-Kayyûm. Lâ te'huzühû sinetün ve lâ nevm. Lehû mâ fi's-semâvâti ve mâ fi'l-ard. Men zellezî yeşfeu indehû illâ bi-iznih. Ya'lemü mâ beyne eydîhim ve mâ halfehüm ve lâ yühîtûne bi-şey'in min ilmihî illâ bi-mâ şâ'. Vesia kürsiyyühü's-semâvâti ve'l-ard ve lâ yeûdühû hıfzuhümâ ve hüve'l-Aliyyü'l-Azîm.",
            meaningTr = "Allah, kendisinden başka hiçbir ilah olmayandır. Diridir, her şeyin varlığı O'na bağlı ve dayalıdır. Ne uykusu gelir ne de uyur. Göklerde ve yerde ne varsa hepsi O'nundur. O'nun izni olmadıkça katında hiç kimse şefaat edemez. Onların önlerinde ve arkalarında olanları O bilir. O'nun ilminden, kendisinin dilediğinden başka hiçbir şey kavrayamazlar. O'nun kürsüsü gökleri ve yeri kuşatmıştır. Onları koruyup gözetmek kendisine zor gelmez. O yücedir, büyüktür."
        ),
        NamazDuaItem(
            id = "tesbihat_salat",
            group = "TESBIHAT",
            title = "Namaz Sonrası Tesbihat Başlangıcı",
            arabic = "اللَّهُمَّ أَنْتَ السَّلَامُ وَمِنْكَ السَّلَامُ، تَبَارَكْتَ يَا ذَا الْجَلَالِ وَالْإِكْرَامِ ۝ سُبْحَانَ اللَّهِ وَالْحَمْدُ لِلَّهِ وَلَا إِلَهَ إِلَّا اللَّهُ وَاللَّهُ أَكْبَرُ",
            reading = "Selamdan sonra: Allâhümme ente's-selâmü ve minke's-selâm, tebârekte yâ ze'l-celâli ve'l-ikrâm.\nSonra Âyetel Kürsî okunur, ardından 33 Sübhânallâh, 33 Elhamdülillâh, 33 Allâhu Ekber çekilir.\nSonunda: Lâ ilâhe illallâhü vahdehû lâ şerîke leh, lehü'l-mülkü ve lehü'l-hamdü ve hüve alâ külli şey'in kadîr.",
            meaningTr = "Allah'ım! Sen esenlik kaynağısın, esenlik yalnız Sendendir. Ey azamet ve ikram sahibi, Sen ne yücesin! Tek olan Allah'tan başka ilah yoktur, ortağı yoktur; mülk ve hamd O'nundur ve O her şeye kadirdir."
        )
    )

    private fun twoRekatSunnahSteps(isMorning: Boolean = false): List<RekatStep> = listOf(
        RekatStep(1, "1. Rekât", listOf(
            "Niyet edilir, eller kulak hizasına (kadınlarda omuz hizasına) kaldırılarak \"Allâhu Ekber\" denir ve eller bağlanır.",
            "Sübhaneke okunur, Eûzü-Besmele çekilir.",
            "Fâtiha Suresi ve ardından bir sure (veya en az 3 ayet) okunur.",
            "\"Allâhu Ekber\" diyerek rükûya gidilir ve 3 kez \"Sübhâne Rabbiye'l-Azîm\" denir.",
            "\"Semiallâhü limen hamideh\" diyerek doğrulunur ve ayakta \"Rabbenâ leke'l-hamd\" denir.",
            "\"Allâhu Ekber\" ile iki secde yapılır; her secdede 3 kez \"Sübhâne Rabbiye'l-A'lâ\" denir."
        )),
        RekatStep(2, "2. Rekât", listOf(
            "\"Allâhu Ekber\" diyerek ikinci rekâta kalkılır ve Besmele çekilir.",
            "Fâtiha Suresi ve ardından bir sure (zamm-ı sure) okunur.",
            "Rükû ve iki secde yapılır.",
            "Son oturuşta (Ka'de-i Âhire): Ettehiyyâtü, Allâhümme Salli, Allâhümme Bârik ve Rabbenâ duaları okunur.",
            "Önce sağa sonra sola \"Es-selâmü aleyküm ve rahmetullâh\" denilerek selam verilir."
        ) + if (isMorning) emptyList() else emptyList())
    )

    private fun fourRekatSunnahSteps(): List<RekatStep> = listOf(
        RekatStep(1, "1. Rekât", listOf(
            "Niyet edilip tekbir alınır ve eller bağlanır.",
            "Sübhaneke, Eûzü-Besmele, Fâtiha ve bir zamm-ı sure okunur.",
            "Rükû ve iki secde yapılır."
        )),
        RekatStep(2, "2. Rekât", listOf(
            "Kıyama kalkılır, Besmele, Fâtiha ve zamm-ı sure okunur.",
            "Rükû ve iki secde yapılır.",
            "İlk oturuşta (Ka'de-i Ûlâ) yalnız Ettehiyyâtü okunur ve 3. rekâta kalkılır."
        )),
        RekatStep(3, "3. Rekât", listOf(
            "Besmele, Fâtiha ve zamm-ı sure okunur (sünnet olduğu için 3. ve 4. rekâtta da zamm-ı sure okunur).",
            "Rükû ve iki secde yapılır."
        )),
        RekatStep(4, "4. Rekât", listOf(
            "Besmele, Fâtiha ve zamm-ı sure okunur.",
            "Rükû ve iki secde yapılır.",
            "Son oturuşta Ettehiyyâtü, Salli, Bârik ve Rabbenâ duaları okunup sağa ve sola selam verilir."
        ))
    )

    private fun fourRekatFarzSteps(): List<RekatStep> = listOf(
        RekatStep(1, "1. Rekât", listOf(
            "Niyet ve İftitah Tekbiri alınır. Sübhaneke, Eûzü-Besmele, Fâtiha ve zamm-ı sure okunur.",
            "Rükû ve iki secde yapılır."
        )),
        RekatStep(2, "2. Rekât", listOf(
            "Besmele, Fâtiha ve zamm-ı sure okunur.",
            "Rükû ve iki secde yapılır.",
            "İlk oturuşta yalnız Ettehiyyâtü okunup 3. rekâta kalkılır."
        )),
        RekatStep(3, "3. Rekât", listOf(
            "Besmele ile yalnız Fâtiha Suresi okunur (farz namazların 3. ve 4. rekâtında zamm-ı sure okunmaz).",
            "Rükû ve iki secde yapılır."
        )),
        RekatStep(4, "4. Rekât", listOf(
            "Besmele ile yalnız Fâtiha Suresi okunur.",
            "Rükû ve iki secde yapılır.",
            "Son oturuşta Ettehiyyâtü, Salli, Bârik ve Rabbenâ duaları okunup selam verilir."
        ))
    )

    val namazGuides: List<NamazGuideItem> = listOf(
        NamazGuideItem(
            id = "sabah",
            name = "Sabah Namazı",
            totalRekatLabel = "4 Rekât (2 Sünnet + 2 Farz)",
            category = "FARZ_VAKIT",
            sections = listOf(
                NamazSectionGuide(
                    sectionTitle = "2 Rekât Sünnet",
                    niyet = "Niyet ettim Allah rızası için bugünkü sabah namazının sünnetini kılmaya.",
                    steps = twoRekatSunnahSteps(isMorning = true)
                ),
                NamazSectionGuide(
                    sectionTitle = "2 Rekât Farz",
                    niyet = "Kâmet getirildikten sonra: Niyet ettim Allah rızası için bugünkü sabah namazının farzını kılmaya.",
                    steps = twoRekatSunnahSteps(isMorning = true)
                )
            )
        ),
        NamazGuideItem(
            id = "ogle",
            name = "Öğle Namazı",
            totalRekatLabel = "10 Rekât (4 İlk Sünnet + 4 Farz + 2 Son Sünnet)",
            category = "FARZ_VAKIT",
            sections = listOf(
                NamazSectionGuide(
                    sectionTitle = "4 Rekât İlk Sünnet",
                    niyet = "Niyet ettim Allah rızası için bugünkü öğle namazının ilk sünnetini kılmaya.",
                    steps = fourRekatSunnahSteps()
                ),
                NamazSectionGuide(
                    sectionTitle = "4 Rekât Farz",
                    niyet = "Kâmetten sonra: Niyet ettim Allah rızası için bugünkü öğle namazının farzını kılmaya.",
                    steps = fourRekatFarzSteps()
                ),
                NamazSectionGuide(
                    sectionTitle = "2 Rekât Son Sünnet",
                    niyet = "Niyet ettim Allah rızası için bugünkü öğle namazının son sünnetini kılmaya.",
                    steps = twoRekatSunnahSteps()
                )
            )
        ),
        NamazGuideItem(
            id = "ikindi",
            name = "İkindi Namazı",
            totalRekatLabel = "8 Rekât (4 Sünnet + 4 Farz)",
            category = "FARZ_VAKIT",
            sections = listOf(
                NamazSectionGuide(
                    sectionTitle = "4 Rekât Sünnet (Gayr-ı Müekkede)",
                    niyet = "Niyet ettim Allah rızası için bugünkü ikindi namazının sünnetini kılmaya.",
                    steps = listOf(
                        RekatStep(1, "1. Rekât", listOf(
                            "Sübhaneke, Eûzü-Besmele, Fâtiha ve zamm-ı sure okunur; rükû ve secdeler yapılır."
                        )),
                        RekatStep(2, "2. Rekât", listOf(
                            "Besmele, Fâtiha ve zamm-ı sure okunur; rükû ve secdeler yapılır.",
                            "İlk oturuşta Ettehiyyâtü'den sonra Allâhümme Salli ve Allâhümme Bârik de okunur (ikindi sünnetinin özelliği)."
                        )),
                        RekatStep(3, "3. Rekât", listOf(
                            "Ayağa kalkınca Sübhaneke okunur, ardından Eûzü-Besmele, Fâtiha ve zamm-ı sure okunur; rükû ve secdeler yapılır."
                        )),
                        RekatStep(4, "4. Rekât", listOf(
                            "Besmele, Fâtiha ve zamm-ı sure okunur; rükû ve secdeler yapılır.",
                            "Son oturuşta Ettehiyyâtü, Salli, Bârik, Rabbenâ duaları okunup selam verilir."
                        ))
                    )
                ),
                NamazSectionGuide(
                    sectionTitle = "4 Rekât Farz",
                    niyet = "Kâmetten sonra: Niyet ettim Allah rızası için bugünkü ikindi namazının farzını kılmaya.",
                    steps = fourRekatFarzSteps()
                )
            )
        ),
        NamazGuideItem(
            id = "aksam",
            name = "Akşam Namazı",
            totalRekatLabel = "5 Rekât (3 Farz + 2 Sünnet)",
            category = "FARZ_VAKIT",
            sections = listOf(
                NamazSectionGuide(
                    sectionTitle = "3 Rekât Farz",
                    niyet = "Kâmetten sonra: Niyet ettim Allah rızası için bugünkü akşam namazının farzını kılmaya.",
                    steps = listOf(
                        RekatStep(1, "1. Rekât", listOf(
                            "Sübhaneke, Eûzü-Besmele, Fâtiha ve zamm-ı sure okunur; rükû ve secdeler yapılır."
                        )),
                        RekatStep(2, "2. Rekât", listOf(
                            "Besmele, Fâtiha ve zamm-ı sure okunur; rükû ve secdeler yapılır.",
                            "İlk oturuşta yalnız Ettehiyyâtü okunup 3. rekâta kalkılır."
                        )),
                        RekatStep(3, "3. Rekât", listOf(
                            "Besmele ile yalnız Fâtiha okunur (zamm-ı sure okunmaz).",
                            "Rükû ve secdeler yapıldıktan sonra son oturuşta Ettehiyyâtü, Salli, Bârik, Rabbenâ okunup selam verilir."
                        ))
                    )
                ),
                NamazSectionGuide(
                    sectionTitle = "2 Rekât Sünnet",
                    niyet = "Niyet ettim Allah rızası için bugünkü akşam namazının sünnetini kılmaya.",
                    steps = twoRekatSunnahSteps()
                )
            )
        ),
        NamazGuideItem(
            id = "yatsi",
            name = "Yatsı Namazı",
            totalRekatLabel = "10 Rekât (4 İlk Sünnet + 4 Farz + 2 Son Sünnet)",
            category = "FARZ_VAKIT",
            sections = listOf(
                NamazSectionGuide(
                    sectionTitle = "4 Rekât İlk Sünnet (Gayr-ı Müekkede)",
                    niyet = "Niyet ettim Allah rızası için bugünkü yatsı namazının ilk sünnetini kılmaya.",
                    steps = listOf(
                        RekatStep(1, "1. Rekât", listOf("Sübhaneke, Eûzü-Besmele, Fâtiha ve zamm-ı sure; rükû ve secdeler.")),
                        RekatStep(2, "2. Rekât", listOf("Besmele, Fâtiha, zamm-ı sure; rükû ve secdeler. İlk oturuşta Ettehiyyâtü, Salli ve Bârik okunur.")),
                        RekatStep(3, "3. Rekât", listOf("Sübhaneke, Eûzü-Besmele, Fâtiha ve zamm-ı sure; rükû ve secdeler.")),
                        RekatStep(4, "4. Rekât", listOf("Besmele, Fâtiha, zamm-ı sure; rükû, secdeler ve son oturuşta tüm dualarla selam."))
                    )
                ),
                NamazSectionGuide(
                    sectionTitle = "4 Rekât Farz",
                    niyet = "Kâmetten sonra: Niyet ettim Allah rızası için bugünkü yatsı namazının farzını kılmaya.",
                    steps = fourRekatFarzSteps()
                ),
                NamazSectionGuide(
                    sectionTitle = "2 Rekât Son Sünnet",
                    niyet = "Niyet ettim Allah rızası için bugünkü yatsı namazının son sünnetini kılmaya.",
                    steps = twoRekatSunnahSteps()
                )
            )
        ),
        NamazGuideItem(
            id = "vitir",
            name = "Vitir Namazı",
            totalRekatLabel = "3 Rekât (Vacip)",
            category = "VITIR",
            sections = listOf(
                NamazSectionGuide(
                    sectionTitle = "3 Rekât Vitir Namazı",
                    niyet = "Niyet ettim Allah rızası için bu gecenin vitir namazını kılmaya.",
                    steps = listOf(
                        RekatStep(1, "1. Rekât", listOf("Sübhaneke, Eûzü-Besmele, Fâtiha ve zamm-ı sure okunur; rükû ve secdeler yapılır.")),
                        RekatStep(2, "2. Rekât", listOf("Besmele, Fâtiha ve zamm-ı sure okunur; rükû ve secdelerden sonra ilk oturuşta yalnız Ettehiyyâtü okunup 3. rekâta kalkılır.")),
                        RekatStep(3, "3. Rekât (Kunut)", listOf(
                            "Besmele, Fâtiha ve zamm-ı sure okunur.",
                            "Rükûya gitmeden önce eller kulak hizasına kaldırılarak \"Allâhu Ekber\" (Kunut Tekbiri) alınır ve eller bağlanır.",
                            "Ayakta Kunut Duaları (Allâhümme innâ nesteînüke... ve Allâhümme iyyâke na'büdü...) okunur.",
                            "Ardından rükû ve iki secde yapılır, son oturuşta Ettehiyyâtü, Salli, Bârik ve Rabbenâ okunup selam verilir."
                        ))
                    )
                )
            )
        ),
        NamazGuideItem(
            id = "kusluk",
            name = "Kuşluk (Duhâ) Namazı",
            totalRekatLabel = "2 – 8 Rekât (Nafile)",
            category = "NAFILE",
            sections = listOf(
                NamazSectionGuide(
                    sectionTitle = "Kuşluk Namazı Kılınışı",
                    niyet = "Niyet ettim Allah rızası için kuşluk namazı kılmaya.",
                    steps = twoRekatSunnahSteps()
                )
            )
        ),
        NamazGuideItem(
            id = "evvabin",
            name = "Evvâbîn Namazı",
            totalRekatLabel = "2 – 6 Rekât (Nafile)",
            category = "NAFILE",
            sections = listOf(
                NamazSectionGuide(
                    sectionTitle = "Evvâbîn Namazı Kılınışı (Akşam sonrası)",
                    niyet = "Niyet ettim Allah rızası için evvâbîn namazı kılmaya.",
                    steps = twoRekatSunnahSteps()
                )
            )
        ),
        NamazGuideItem(
            id = "teheccud",
            name = "Teheccüd (Gece) Namazı",
            totalRekatLabel = "2 – 8 Rekât (Nafile)",
            category = "NAFILE",
            sections = listOf(
                NamazSectionGuide(
                    sectionTitle = "Teheccüd Namazı Kılınışı",
                    niyet = "Niyet ettim Allah rızası için teheccüd namazı kılmaya.",
                    steps = twoRekatSunnahSteps()
                )
            )
        )
    )
}
