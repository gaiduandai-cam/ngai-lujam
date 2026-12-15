package com.example.data.local

import com.example.data.model.HymnCategory

object SeedHymns {
    fun initialCatalog(): List<HymnEntity> = listOf(
        HymnEntity(
            number = 1,
            title = "Chunsi jangsi nung phangjaona",
            englishSubtitle = "Behold the Lamb at Calvary",
            categoryId = HymnCategory.KALVARI.id,
            tuneOrKey = "Key of G • 4/4",
            versesText = """
1. Chunsi jangsi nung phang jaona,
Lunghgei rianra nung jao ethei;
Kalvari khou tei hou puni,
Aniu khang rui thei loumei puta.

2. Gaimak khang tei rana sulou,
Suh kasi khang ningmei nun rui;
Roman sipai khei simei rui,
Su kasi sihna su kan the.

3. Luh suanmei guai guang kariuna,
Poubaumei ta rak nduang khang;
Ruak nai pui kam tei kauh lana,
Ntam khang tei thuan ku dikho.
            """.trimIndent(),
            chorusText = """
Kanloumei puta,
He guanga thuanno khangloumei puta,
Rianramei lat njan luaina;
Kandihmei nuan phung ngam kanthe,
Jaokim makmei pu.
            """.trimIndent(),
            isFavorite = true
        ),
        HymnEntity(
            number = 5,
            title = "Pou Raguang ta thuancna suan ni",
            englishSubtitle = "I Will Sing Praises to the Lord",
            categoryId = HymnCategory.HYMDAIH.id,
            tuneOrKey = "Key of C • 3/4",
            versesText = """
1. Ai Yahweh khou lu suan bam ni,
Apanty nai saanv kummei khou;
Ai ringh saanv aRaguangc ta,
Thuancna suan ni lunggei pum rui.

2. Tingkau nai kandih kammei Pou,
Nang rui khou mei guai ta ngai e;
Thuanthuanc puina thuanc ni Nang ta,
Kumsaanv ram khou ringbam khang rui.

3. Khristian rui lu ruan thuancna suan,
Pou Jisu jan thuan khang su e;
Lungkhin guai rui ringna jao e,
Hallelujah Amen, Amen.
            """.trimIndent(),
            chorusText = """
Thuanc ni Pou Raguang ta,
Lunggei ruan thuancna suan ni;
Nang rui rianramei ta kanlou,
Thuan khang rui ringbam e.
            """.trimIndent()
        ),
        HymnEntity(
            number = 14,
            title = "Jingbang lunggeimei Zion kailuang khou",
            englishSubtitle = "Beloved City of Zion",
            categoryId = HymnCategory.NJIANPUI.id,
            tuneOrKey = "Key of F • 4/4",
            versesText = """
1. Jingbang lunggeimei Zion kailuang khou,
Pou rui kajei hang tei njan lou;
Rianramei ruina muang kumma jing e,
Ata kanloumei pu bam khuan ne.

2. Jerusalem namdai rangbang khou tei,
Amu ram thei tei kaji ramme;
Phangjao lo kalvari ching rukhou tei,
Mei nun ding khou poubaumei hou e.

3. Tingkau phungmei guai tinggaipui khou,
Lunggei ruan lu suan bam khuan ne;
Aniu rui ni rianra khou jao the,
Pou Jisu khou ringna jao puni.
            """.trimIndent(),
            chorusText = """
He nangniu Jerusalem mei nun,
Njianloumei guai ta mu ri o;
Naomei guai ta tigailou ngam kan the,
Njianloumei guai ta mu ri o.
            """.trimIndent()
        ),
        HymnEntity(
            number = 23,
            title = "Kalvari khou jaujian loumei tei",
            englishSubtitle = "Grace Poured Out at Calvary",
            categoryId = HymnCategory.KALVARI.id,
            tuneOrKey = "Key of D • 4/4",
            versesText = """
1. Kalvari khou jaujian loumei tei,
Nang rui khan pat lou mei guai tei;
Thei mei rianrapui ram khou bam,
Jisu jangsi rui kanlou kan the.

2. Kaduimei lungh rui su loumei guai,
Poubaumei jei rui thuan lou e;
Ching phung khou rui tingmik phangjao,
Kanloumei lam tei hou lou e.

3. Rianra lungh khou bammei guai rui,
Jisu khou guang na nrian lou o;
Kandih rianra tei man khuan ne,
Pou lunggei khou ringna bam e.
            """.trimIndent(),
            chorusText = """
Kalvari jei, thuanthuanc jei,
Aniu lungh ta thuan loumei jei;
Jisu jangsi khou kanlou e,
Kumsaanv ram khou ringbam puni.
            """.trimIndent()
        ),
        HymnEntity(
            number = 38,
            title = "Jingmei gan patro aram njuanni",
            englishSubtitle = "Walk in the Light of Peace",
            categoryId = HymnCategory.BUANTHANH.id,
            tuneOrKey = "Key of Eb • 3/4",
            versesText = """
1. Jingmei gan patro aram njuanni,
Pou Raguang lungh lam tei njan e;
Ringna jingmei rui aniu ta su,
Nang lam khou tei thuancna bam e.

2. Rianra ningmei guai jang phang lou,
Poubaumei lat tei lungh khou bam;
Kapahpui lam khou kanloumei Pu,
Nang rui aniu ta nchuan lou e.

3. Buanthanh saanv khou guang kariuna,
Pou lunggei tei khou ningdat e;
Lungh pummak rui Nang ta thuanc ni,
Kumsaanv ram khou jao khang su e.
            """.trimIndent(),
            chorusText = ""
        ),
        HymnEntity(
            number = 47,
            title = "Lauthuan aniu tarou thang njuan",
            englishSubtitle = "Come Together in Fellowship",
            categoryId = HymnCategory.CHARUNG.id,
            tuneOrKey = "Key of G • 4/4",
            versesText = """
1. Lauthuan aniu tarou thang njuan,
Pou Jisu jan khou kariu e;
Lunggei charung lu suan bam ni,
Khristian nun ruan thuan lou e.

2. Ningsim rianra bammei khou rui,
Charung lunggei rui kapah e;
Poubaumei lam khou pumkhat su,
Lunggei ruan thuancna suan bam ni.

3. Ram guai khou rui guang kariuna,
Jisu lunggei tei jang phang e;
Kumsaanv charung ram khou tei ni,
Kariu pum rui lu suan puni.
            """.trimIndent(),
            chorusText = """
Kariu ni aniu Charung lu khou,
Pou Jisu lunggei tei thuan khang;
Ningsim bam mei rianra mak e,
Lunggei ruan lu suan bam ni.
            """.trimIndent()
        ),
        HymnEntity(
            number = 61,
            title = "Njianpui ram ningtanh mak e",
            englishSubtitle = "Do Not Forget the Heavenly Country",
            categoryId = HymnCategory.NJIANPUI.id,
            tuneOrKey = "Key of Bb • 4/4",
            versesText = """
1. Njianpui ram ningtan mak ge,
Rianra ram me khou hei;
Lungbam san hei rianra khang nai,
Ai leini kap pui ram.
Kandih rianramei man pu khou,
Kap pui tingmik ni man ni;
Poubaumei lun hou pu khou rui,
Ning dat lak khe kandih hei.

2. Kalvari nthuk pui jei rui,
Tingkau kaikham lan lou;
Gut la tho he abumang le,
Nang ram tang khang na the.

3. Rianra lungh khou bammei guai,
Tingkau lam tei njan lo;
Pou Jisu rui luh phang bam e,
Njianpui ram khou jao puni.
            """.trimIndent(),
            chorusText = """
Njianpui ram, tingkau gai ram,
Lunggei ruan ningtan mak ge;
Pou Jisu khou jao khang su e,
Kumsaanv ram khou ringbam puni.
            """.trimIndent(),
            isFavorite = true
        ),
        HymnEntity(
            number = 78,
            title = "Zingbangc lunggeihmei",
            englishSubtitle = "Morning of Loving Grace",
            categoryId = HymnCategory.HYMDAIH.id,
            tuneOrKey = "Key of C • 4/4",
            versesText = """
1. Zingbangc lunggeihmei tingmik khou,
Pou Raguang jan tei thuanc bam ni;
Nang rui aniu ta khang lou e,
Jingmei lam khou tei nchuan lou e.

2. Guaihkai guai rui lu suan bam e,
Nang thuanthuanc lunggei tei thuan khang;
Tingkau nai kandih ruan thuanc e,
Pou Raguang ta hymdaih suan ni.

3. Aih rui ringna saanv pummak khou,
Nang lunggei lam tei njan bam ni;
Kapahpui Pou rui kanlou e,
Hallelujah Amen, Amen.
            """.trimIndent(),
            chorusText = """
Zingbangc saanv khou thuanc ni Nang ta,
Lunggei ruan hymdaih lu suan ni;
Nang thuanthuanc jan tei thuan khang rui,
Aniu lungh rui suan bam e.
            """.trimIndent()
        ),
        HymnEntity(
            number = 92,
            title = "Nrian lou mei Pou lunggei",
            englishSubtitle = "Peace and Comfort in the Lord",
            categoryId = HymnCategory.KAPAHPUI.id,
            tuneOrKey = "Key of F • 3/4",
            versesText = """
1. Nrian lou mei Pou Jisu lunggei,
Rianra lungh khou tei jang phang e;
Kapahpui lat tei njan lou na,
Ningdat ruan Nang ta thuanc bam e.

2. Chamloumei tingmik guang khou ni,
Nang rui aniu khang khang lou e;
Ningsim rianra tei man khuan ne,
Pou baumei khou tei ringbam ni.

3. Kandih lam khou rianra bam khou,
Jisu rui aniu kut kai e;
Njianpui ram khou jao khang su rui,
Nang lam khou tei thuancna suan ni.
            """.trimIndent(),
            chorusText = """
Nrian lou mei, kapahpui Pou,
Nang khou ringna jao bam e;
Lungh pummak rui thuanc ni Nang ta,
Nang rui aniu ta nchuan lou e.
            """.trimIndent()
        ),
        HymnEntity(
            number = 115,
            title = "Chamloumei Guang Jisu",
            englishSubtitle = "The Gracious King Is Born",
            categoryId = HymnCategory.KRISMAS.id,
            tuneOrKey = "Key of G • 4/4",
            versesText = """
1. Chamloumei Guang Bethlehem khou,
Aniu khang rui pi lou kan the;
Tingkau phungmei rui lu suan e,
Kandih khou jingmei guang kan the.

2. Guaihkai khou rui tingmik phangjao,
Jisu Guangpi ta hou puni;
Rianramei nun kanloumei Pu,
Krismas saanv khou thuancna suan ni.

3. Lungh pummak khou Jisu guang lo,
Aniu lungh rui Nang ta hou e;
Kumthan lam khou lunggei suan ni,
Pou Raguang ta hymdaih suan ni.
            """.trimIndent(),
            chorusText = """
Noel, Noel, Chamloumei Guang,
Aniu khang rui guang kan the;
Hymdaih lu suan thuanc ni Nang ta,
Kumsaanv ram khou Guangpi e.
            """.trimIndent()
        ),
        HymnEntity(
            number = 148,
            title = "Kaniu sa e Pou lunggei",
            englishSubtitle = "We Sing Together of God's Love",
            categoryId = HymnCategory.CHARUNG.id,
            tuneOrKey = "Key of D • 4/4",
            versesText = """
1. Kaniu sa e Pou Raguang lunggei,
Charung kariu mei saanv khou hei;
Lunggei ruan thuancna lu suan ni,
Pou Jisu jan tei thuan khang rui.

2. Ram khat khou rui mei guai guang na,
Kariu pum rui Nang ta hou e;
Thuanthuanc lam khou tei nchuan lou lo,
Charung lunggei tei khang lou e.

3. Kumsaanv ringna lam khou tei ni,
Aniu ruan lu suan bam puni;
Hallelujah hymdaih suan ni,
Pou Raguang ta thuancna bam ni.
            """.trimIndent(),
            chorusText = ""
        ),
        HymnEntity(
            number = 164,
            title = "Acham Kamei Pou Raguang",
            englishSubtitle = "Holy and Righteous Lord",
            categoryId = HymnCategory.BUANTHANH.id,
            tuneOrKey = "Key of Eb • 4/4",
            versesText = """
1. Acham Kamei Pou Raguang ta,
Lungh pummak rui hou bam ni;
Buanthanh lam khou guang kariuna,
Nang thuanthuanc lat tei njan lou ni.

2. Jisu jei rui thuan loumei nun,
Ningdat ruan Nang ta thuanc bam e;
Kandih rianra tei thian lou na,
Nang lunggei khou ringbam puni.

3. Tingkau phungmei nun ruan thuanc e,
Acham Kamei Pou Raguang ta;
Aniu rui ni lunggei pum rui,
Amen, Amen, thuancna suan ni.
            """.trimIndent(),
            chorusText = """
Acham Kamei, Thuanthuanc Pou,
Nang ta lungh pummak rui hou e;
Nang lunggei khou kanloumei nun,
Kumsaanv ram khou thuanc bam e.
            """.trimIndent()
        )
    )
}
