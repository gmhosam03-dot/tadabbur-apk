package com.example.data.staticdata

enum class VideoQualityOption(val id: String, val labelAr: String) {
    AUTO("auto", "تلقائي"),
    MEDIUM("medium", "متوسطة (توفير البيانات)"),
    HIGH("high", "عالية (HD)")
}

data class ProphetVideoEpisode(
    val id: String,
    val order: Int,
    val prophetNameAr: String,
    val titleAr: String,
    val speakerAr: String,
    val highUrl: String,
    val mediumUrl: String,
    val highSizeMb: Int,
    val mediumSizeMb: Int
) {
    val hasDistinctMedium: Boolean get() = mediumUrl != highUrl

    fun resolveUrl(quality: VideoQualityOption, preferMediumOnCellular: Boolean): String = when (quality) {
        VideoQualityOption.HIGH -> highUrl
        VideoQualityOption.MEDIUM -> mediumUrl
        VideoQualityOption.AUTO -> if (preferMediumOnCellular) mediumUrl else highUrl
    }

    fun resolveSizeMb(quality: VideoQualityOption, preferMediumOnCellular: Boolean): Int = when (quality) {
        VideoQualityOption.HIGH -> highSizeMb
        VideoQualityOption.MEDIUM -> mediumSizeMb
        VideoQualityOption.AUTO -> if (preferMediumOnCellular) mediumSizeMb else highSizeMb
    }
}

/**
 * Curated Arabic Prophets Stories video library (verified Archive.org MP4 streams
 * supporting HTTP Range resumable offline downloads and zero ads).
 */
object ProphetVideosData {
    val episodes: List<ProphetVideoEpisode> = listOf(
        ProphetVideoEpisode(
            id = "ep_01_adam",
            order = 1,
            prophetNameAr = "آدم عليه السلام",
            titleAr = "بداية الخلق وقصة سيدنا آدم",
            speakerAr = "الشيخ نبيل العوضي",
            highUrl = "https://archive.org/download/way_11_20160527_1926/%D9%82%D8%B5%D8%B5%20%D8%A7%D9%84%D8%A3%D9%86%D8%A8%D9%8A%D8%A7%D8%A1%201%20%D8%A8%D8%AF%D8%A7%D9%8A%D8%A9%20%D8%A7%D9%84%D8%AE%D9%84%D9%82%20%D9%88%D9%82%D8%B5%D8%A9%20%D8%B3%D9%8A%D8%AF%D9%86%D8%A7%D8%A2%D8%AF%D9%85%20%D8%A7%D9%84%D8%B4%D9%8A%D8%AE%20%D9%86%D8%A8%D9%8A%D9%84%20%D8%A7%D9%84%D8%B9%D9%88%D8%B6%D9%8A.mp4",
            mediumUrl = "https://archive.org/download/alaqsa_01_201605/01%20%D9%82%D8%B5%D8%A9%20%D8%B3%D9%8A%D8%AF%D9%86%D8%A7%20%D8%A2%D8%AF%D9%85%20%D8%B9%D9%84%D9%8A%D9%87%20%D8%A7%D9%84%D8%B3%D9%84%D8%A7%D9%85.mp4",
            highSizeMb = 65,
            mediumSizeMb = 54
        ),
        ProphetVideoEpisode(
            id = "ep_02_adam_sons",
            order = 2,
            prophetNameAr = "آدم عليه السلام",
            titleAr = "وفاة آدم وقصة قابيل وهابيل",
            speakerAr = "الشيخ نبيل العوضي",
            highUrl = "https://archive.org/download/way_11_20160527_1926/%D9%82%D8%B5%D8%B5%20%D8%A7%D9%84%D8%A3%D9%86%D8%A8%D9%8A%D8%A7%D8%A1%202%20%D9%88%D9%81%D8%A7%D8%A9%20%D8%B3%D9%8A%D8%AF%D9%86%D8%A7%20%D8%A2%D8%AF%D9%85%20%D9%88%D9%82%D8%B5%D8%A9%20%D9%82%D8%A7%D8%A8%D9%8A%D9%84%20%D9%88%D9%87%D8%A7%D8%A8%D9%8A%D9%84%20%D8%A7%D9%84%D8%B4%D9%8A%D8%AE%20%D9%86%D8%A8%D9%8A%D9%84%20%D8%A7%D9%84%D8%B9%D9%88%D8%B6%D9%8A.mp4",
            mediumUrl = "https://archive.org/download/way_11_20160527_1926/%D9%82%D8%B5%D8%B5%20%D8%A7%D9%84%D8%A3%D9%86%D8%A8%D9%8A%D8%A7%D8%A1%202%20%D9%88%D9%81%D8%A7%D8%A9%20%D8%B3%D9%8A%D8%AF%D9%86%D8%A7%20%D8%A2%D8%AF%D9%85%20%D9%88%D9%82%D8%B5%D8%A9%20%D9%82%D8%A7%D8%A8%D9%8A%D9%84%20%D9%88%D9%87%D8%A7%D8%A8%D9%8A%D9%84%20%D8%A7%D9%84%D8%B4%D9%8A%D8%AE%20%D9%86%D8%A8%D9%8A%D9%84%20%D8%A7%D9%84%D8%B9%D9%88%D8%B6%D9%8A.mp4",
            highSizeMb = 64,
            mediumSizeMb = 64
        ),
        ProphetVideoEpisode(
            id = "ep_03_idris_nuh",
            order = 3,
            prophetNameAr = "إدريس ونوح عليهما السلام",
            titleAr = "النبي إدريس وبداية دعوة نوح",
            speakerAr = "الشيخ نبيل العوضي",
            highUrl = "https://archive.org/download/way_11_20160527_1926/%D9%82%D8%B5%D8%B5%20%D8%A7%D9%84%D8%A3%D9%86%D8%A8%D9%8A%D8%A7%D8%A1%203%20%D8%A7%D9%84%D9%86%D8%A8%D9%8A%20%D8%A5%D8%AF%D8%B1%D9%8A%D8%B3%20%D9%88%D8%B3%D9%8A%D8%AF%D9%86%D8%A7%20%D9%86%D9%88%D8%AD%20%D8%A7%D9%84%D8%B4%D9%8A%D8%AE%20%D9%86%D8%A8%D9%8A%D9%84%20%D8%A7%D9%84%D8%B9%D9%88%D8%B6%D9%8A.mp4",
            mediumUrl = "https://archive.org/download/alaqsa_01_201605/02%20%D9%82%D8%B5%D8%A9%20%D8%B3%D9%8A%D8%AF%D9%86%D8%A7%20%D8%A7%D8%AF%D8%B1%D9%8A%D8%B3%20%D8%B9%D9%84%D9%8A%D9%87%20%D8%A7%D9%84%D8%B3%D9%84%D8%A7%D9%85.mp4",
            highSizeMb = 59,
            mediumSizeMb = 11
        ),
        ProphetVideoEpisode(
            id = "ep_04_nuh_flood",
            order = 4,
            prophetNameAr = "نوح عليه السلام",
            titleAr = "سيدنا نوح والسفينة والطوفان",
            speakerAr = "الشيخ نبيل العوضي",
            highUrl = "https://archive.org/download/way_11_20160527_1926/%D9%82%D8%B5%D8%B5%20%D8%A7%D9%84%D8%A3%D9%86%D8%A8%D9%8A%D8%A7%D8%A1%204%20%D8%B3%D9%8A%D8%AF%D9%86%D8%A7%20%D9%86%D9%88%D8%AD%20%D9%88%D8%A7%D9%84%D8%B7%D9%88%D9%81%D8%A7%D9%86%20%D8%A7%D9%84%D8%B4%D9%8A%D8%AE%20%D9%86%D8%A8%D9%8A%D9%84%20%D8%A7%D9%84%D8%B9%D9%88%D8%B6%D9%8A.mp4",
            mediumUrl = "https://archive.org/download/alaqsa_01_201605/03%20%D9%82%D8%B5%D8%A9%20%D8%B3%D9%8A%D8%AF%D9%86%D8%A7%20%D9%86%D9%88%D8%AD%20%D8%B9%D9%84%D9%8A%D9%87%20%D8%A7%D9%84%D8%B3%D9%84%D8%A7%D9%85.mp4",
            highSizeMb = 64,
            mediumSizeMb = 31
        ),
        ProphetVideoEpisode(
            id = "ep_05_hud",
            order = 5,
            prophetNameAr = "هود عليه السلام",
            titleAr = "سيدنا هود وقوم عاد",
            speakerAr = "الشيخ نبيل العوضي",
            highUrl = "https://archive.org/download/way_11_20160527_1926/%D9%82%D8%B5%D8%B5%20%D8%A7%D9%84%D8%A3%D9%86%D8%A8%D9%8A%D8%A7%D8%A1%205%20%D8%B3%D9%8A%D8%AF%D9%86%D8%A7%20%D9%87%D9%88%D8%AF%20%D9%88%D9%82%D9%88%D9%85%20%D8%B9%D8%A7%D8%AF%20%D8%A7%D9%84%D8%B4%D9%8A%D8%AE%20%D9%86%D8%A8%D9%8A%D9%84%20%D8%A7%D9%84%D8%B9%D9%88%D8%B6%D9%8A.mp4",
            mediumUrl = "https://archive.org/download/alaqsa_01_201605/04%20%D9%82%D8%B5%D8%A9%20%D8%B3%D9%8A%D8%AF%D9%86%D8%A7%20%D9%87%D9%88%D8%AF%20%D8%B9%D9%84%D9%8A%D9%87%20%D8%A7%D9%84%D8%B3%D9%84%D8%A7%D9%85.mp4",
            highSizeMb = 62,
            mediumSizeMb = 41
        ),
        ProphetVideoEpisode(
            id = "ep_06_salih",
            order = 6,
            prophetNameAr = "صالح عليه السلام",
            titleAr = "سيدنا صالح ومعجزة الناقة",
            speakerAr = "الشيخ نبيل العوضي",
            highUrl = "https://archive.org/download/way_11_20160527_1926/%D9%82%D8%B5%D8%B5%20%D8%A7%D9%84%D8%A3%D9%86%D8%A8%D9%8A%D8%A7%D8%A1%206%20%D8%B3%D9%8A%D8%AF%D9%86%D8%A7%20%D8%B5%D8%A7%D9%84%D8%AD%20%D9%88%D8%A7%D9%84%D9%86%D8%A7%D9%82%D8%A9%20%D8%A7%D9%84%D8%B4%D9%8A%D8%AE%20%D9%86%D8%A8%D9%8A%D9%84%20%D8%A7%D9%84%D8%B9%D9%88%D8%B6%D9%8A.mp4",
            mediumUrl = "https://archive.org/download/alaqsa_01_201605/05%20%D9%82%D8%B5%D8%A9%20%D8%B3%D9%8A%D8%AF%D9%86%D8%A7%20%D8%B5%D8%A7%D9%84%D8%AD%20%D8%B9%D9%84%D9%8A%D9%87%20%D8%A7%D9%84%D8%B3%D9%84%D8%A7%D9%85.mp4",
            highSizeMb = 61,
            mediumSizeMb = 25
        ),
        ProphetVideoEpisode(
            id = "ep_07_ibrahim_idols",
            order = 7,
            prophetNameAr = "إبراهيم عليه السلام",
            titleAr = "سيدنا إبراهيم والأصنام",
            speakerAr = "الشيخ نبيل العوضي",
            highUrl = "https://archive.org/download/way_11_20160527_1926/%D9%82%D8%B5%D8%B5%20%D8%A7%D9%84%D8%A3%D9%86%D8%A8%D9%8A%D8%A7%D8%A1%207%20%D8%B3%D9%8A%D8%AF%D9%86%D8%A7%20%D8%A5%D8%A8%D8%B1%D8%A7%D9%87%D9%8A%D9%85%20%D9%88%D8%A7%D9%84%D8%A3%D8%B5%D9%86%D8%A7%D9%85%20%D8%A7%D9%84%D8%B4%D9%8A%D8%AE%20%D9%86%D8%A8%D9%8A%D9%84%20%D8%A7%D9%84%D8%B9%D9%88%D8%B6%D9%8A.mp4",
            mediumUrl = "https://archive.org/download/alaqsa_01_201605/07%20%D9%82%D8%B5%D8%A9%20%D8%B3%D9%8A%D8%AF%D9%86%D8%A7%20%D8%A5%D8%A8%D8%B1%D9%87%D9%8A%D9%85%20%D8%B9%D9%84%D9%8A%D9%87%20%D8%A7%D9%84%D8%B3%D9%84%D8%A7%D9%85.mp4",
            highSizeMb = 61,
            mediumSizeMb = 23
        ),
        ProphetVideoEpisode(
            id = "ep_08_ibrahim_kaaba",
            order = 8,
            prophetNameAr = "إبراهيم وإسماعيل عليهما السلام",
            titleAr = "بناء الكعبة وقصة إسماعيل",
            speakerAr = "الشيخ نبيل العوضي",
            highUrl = "https://archive.org/download/way_11_20160527_1926/%D9%82%D8%B5%D8%B5%20%D8%A7%D9%84%D8%A3%D9%86%D8%A8%D9%8A%D8%A7%D8%A1%208%20%D8%B3%D9%8A%D8%AF%D9%86%D8%A7%20%D8%A5%D8%A8%D8%B1%D8%A7%D9%87%D9%8A%D9%85%20%D9%88%D9%82%D8%B5%D8%A9%20%D8%A8%D9%86%D8%A7%D8%A1%20%D8%A7%D9%84%D9%83%D8%B9%D8%A8%D8%A9%20%D8%A7%D9%84%D8%B4%D9%8A%D8%AE%20%D9%86%D8%A8%D9%8A%D9%84%20%D8%A7%D9%84%D8%B9%D9%88%D8%B6%D9%8A.mp4",
            mediumUrl = "https://archive.org/download/alaqsa_01_201605/08%20%D9%82%D8%B5%D8%A9%20%D8%B3%D9%8A%D8%AF%D9%86%D8%A7%20%D8%A5%D8%B3%D8%AD%D9%82%20%D9%88%D8%A5%D8%B3%D9%85%D8%A7%D8%B9%D9%8A%D9%84%20%D8%B9%D9%84%D9%8A%D9%87%D9%85%D8%A7%20%D8%A7%D9%84%D8%B3%D9%84%D8%A7%D9%85.mp4",
            highSizeMb = 64,
            mediumSizeMb = 40
        ),
        ProphetVideoEpisode(
            id = "ep_09_ibrahim_birds",
            order = 9,
            prophetNameAr = "إبراهيم عليه السلام",
            titleAr = "إحياء الطيور وحوار إبراهيم",
            speakerAr = "الشيخ نبيل العوضي",
            highUrl = "https://archive.org/download/way_11_20160527_1926/%D9%82%D8%B5%D8%B5%20%D8%A7%D9%84%D8%A3%D9%86%D8%A8%D9%8A%D8%A7%D8%A1%209%20%D8%B3%D9%8A%D8%AF%D9%86%D8%A7%20%D8%A5%D8%A8%D8%B1%D8%A7%D9%87%D9%8A%D9%85%20%D9%88%D9%82%D8%B5%D8%A9%20%D8%A5%D8%AD%D9%8A%D8%A7%D8%A1%20%D8%A7%D9%84%D8%B7%D9%8A%D9%88%D8%B1%20%D8%A7%D9%84%D8%B4%D9%8A%D8%AE%20%D9%86%D8%A8%D9%8A%D9%84%20%D8%A7%D9%84%D8%B9%D9%88%D8%B6%D9%8A.mp4",
            mediumUrl = "https://archive.org/download/way_11_20160527_1926/%D9%82%D8%B5%D8%B5%20%D8%A7%D9%84%D8%A3%D9%86%D8%A8%D9%8A%D8%A7%D8%A1%209%20%D8%B3%D9%8A%D8%AF%D9%86%D8%A7%20%D8%A5%D8%A8%D8%B1%D8%A7%D9%87%D9%8A%D9%85%20%D9%88%D9%82%D8%B5%D8%A9%20%D8%A5%D8%AD%D9%8A%D8%A7%D8%A1%20%D8%A7%D9%84%D8%B7%D9%8A%D9%88%D8%B1%20%D8%A7%D9%84%D8%B4%D9%8A%D8%AE%20%D9%86%D8%A8%D9%8A%D9%84%20%D8%A7%D9%84%D8%B9%D9%88%D8%B6%D9%8A.mp4",
            highSizeMb = 64,
            mediumSizeMb = 64
        ),
        ProphetVideoEpisode(
            id = "ep_10_lut",
            order = 10,
            prophetNameAr = "لوط عليه السلام",
            titleAr = "قصة سيدنا لوط وقومه",
            speakerAr = "الشيخ نبيل العوضي",
            highUrl = "https://archive.org/download/way_11_20160527_1926/%D9%82%D8%B5%D8%B5%20%D8%A7%D9%84%D8%A3%D9%86%D8%A8%D9%8A%D8%A7%D8%A1%2010%20%D9%82%D8%B5%D8%A9%20%D9%82%D9%88%D9%85%20%D9%84%D9%88%D8%B7%20%D8%A7%D9%84%D8%B4%D9%8A%D8%AE%20%D9%86%D8%A8%D9%8A%D9%84%20%D8%A7%D9%84%D8%B9%D9%88%D8%B6%D9%8A.mp4",
            mediumUrl = "https://archive.org/download/alaqsa_01_201605/06%20%D9%82%D8%B5%D8%A9%20%D8%B3%D9%8A%D8%AF%D9%86%D8%A7%20%D9%84%D9%88%D8%B7%20%D8%B9%D9%84%D9%8A%D9%87%20%D8%A7%D9%84%D8%B3%D9%84%D8%A7%D9%85.mp4",
            highSizeMb = 63,
            mediumSizeMb = 30
        ),
        ProphetVideoEpisode(
            id = "ep_11_shuayb",
            order = 11,
            prophetNameAr = "شعيب عليه السلام",
            titleAr = "سيدنا شعيب وقوم مدين",
            speakerAr = "الشيخ نبيل العوضي",
            highUrl = "https://archive.org/download/way_11_20160527_1926/%D9%82%D8%B5%D8%B5%20%D8%A7%D9%84%D8%A3%D9%86%D8%A8%D9%8A%D8%A7%D8%A1%2011%20%D8%B3%D9%8A%D8%AF%D9%86%D8%A7%20%D8%B4%D8%B9%D9%8A%D8%A8%20%D9%88%D9%82%D9%88%D9%85%20%D9%85%D8%AF%D9%8A%D9%86%20%D8%A7%D9%84%D8%B4%D9%8A%D8%AE%20%D9%86%D8%A8%D9%8A%D9%84%20%D8%A7%D9%84%D8%B9%D9%88%D8%B6%D9%8A.mp4",
            mediumUrl = "https://archive.org/download/way_11_20160527_1926/%D9%82%D8%B5%D8%B5%20%D8%A7%D9%84%D8%A3%D9%86%D8%A8%D9%8A%D8%A7%D8%A1%2011%20%D8%B3%D9%8A%D8%AF%D9%86%D8%A7%20%D8%B4%D8%B9%D9%8A%D8%A8%20%D9%88%D9%82%D9%88%D9%85%20%D9%85%D8%AF%D9%8A%D9%86%20%D8%A7%D9%84%D8%B4%D9%8A%D8%AE%20%D9%86%D8%A8%D9%8A%D9%84%20%D8%A7%D9%84%D8%B9%D9%88%D8%B6%D9%8A.mp4",
            highSizeMb = 58,
            mediumSizeMb = 58
        ),
        ProphetVideoEpisode(
            id = "ep_12_yusuf_brothers",
            order = 12,
            prophetNameAr = "يوسف ويعقوب عليهما السلام",
            titleAr = "سيدنا يوسف وإخوته",
            speakerAr = "الشيخ نبيل العوضي",
            highUrl = "https://archive.org/download/way_11_20160527_1926/%D9%82%D8%B5%D8%B5%20%D8%A7%D9%84%D8%A3%D9%86%D8%A8%D9%8A%D8%A7%D8%A1%2012%20%D8%B3%D9%8A%D8%AF%D9%86%D8%A7%20%D9%8A%D9%88%D8%B3%D9%81%20%D9%88%D8%A3%D8%AE%D9%88%D8%AA%D9%87%20%D8%A7%D9%84%D8%B4%D9%8A%D8%AE%20%D9%86%D8%A8%D9%8A%D9%84%20%D8%A7%D9%84%D8%B9%D9%88%D8%B6%D9%8A.mp4",
            mediumUrl = "https://archive.org/download/alaqsa_01_201605/09%20%D9%82%D8%B5%D8%A9%20%D8%B3%D9%8A%D8%AF%D9%86%D8%A7%20%D9%8A%D8%B9%D9%82%D9%88%D8%A8%20%D8%B9%D9%84%D9%8A%D9%87%20%D8%A7%D9%84%D8%B3%D9%84%D8%A7%D9%85.mp4",
            highSizeMb = 62,
            mediumSizeMb = 19
        ),
        ProphetVideoEpisode(
            id = "ep_13_yusuf_aziz",
            order = 13,
            prophetNameAr = "يوسف عليه السلام",
            titleAr = "سيدنا يوسف وامرأة العزيز والسجن",
            speakerAr = "الشيخ نبيل العوضي",
            highUrl = "https://archive.org/download/way_11_20160527_1926/%D9%82%D8%B5%D8%B5%20%D8%A7%D9%84%D8%A3%D9%86%D8%A8%D9%8A%D8%A7%D8%A1%2013%20%D8%B3%D9%8A%D8%AF%D9%86%D8%A7%20%D9%8A%D9%88%D8%B3%D9%81%20%D9%88%D8%A5%D9%85%D8%B1%D8%A3%D8%A9%20%D8%A7%D9%84%D8%B9%D8%B2%D9%8A%D8%B2%20%D8%A7%D9%84%D8%B4%D9%8A%D8%AE%20%D9%86%D8%A8%D9%8A%D9%84%20%D8%A7%D9%84%D8%B9%D9%88%D8%B6%D9%8A.mp4",
            mediumUrl = "https://archive.org/download/alaqsa_01_201605/10%20%D9%82%D8%B5%D8%A9%20%D8%B3%D9%8A%D8%AF%D9%86%D8%A7%20%D9%8A%D9%88%D8%B3%D9%81%20%D8%B9%D9%84%D9%8A%D9%87%20%D8%A7%D9%84%D8%B3%D9%84%D8%A7%D9%85.mp4",
            highSizeMb = 55,
            mediumSizeMb = 52
        ),
        ProphetVideoEpisode(
            id = "ep_14_yunus",
            order = 14,
            prophetNameAr = "يونس عليه السلام",
            titleAr = "سيدنا يونس وبطن الحوت",
            speakerAr = "الشيخ نبيل العوضي",
            highUrl = "https://archive.org/download/way_11_20160527_1926/%D9%82%D8%B5%D8%B5%20%D8%A7%D9%84%D8%A3%D9%86%D8%A8%D9%8A%D8%A7%D8%A1%2014%20%D8%B3%D9%8A%D8%AF%D9%86%D8%A7%20%D9%8A%D9%88%D9%86%D8%B3%20%D9%88%D8%A7%D9%84%D8%AD%D9%88%D8%AA%20%D8%A7%D9%84%D8%B4%D9%8A%D8%AE%20%D9%86%D8%A8%D9%8A%D9%84%20%D8%A7%D9%84%D8%B9%D9%88%D8%B6%D9%8A.mp4",
            mediumUrl = "https://archive.org/download/way_11_20160527_1926/%D9%82%D8%B5%D8%B5%20%D8%A7%D9%84%D8%A3%D9%86%D8%A8%D9%8A%D8%A7%D8%A1%2014%20%D8%B3%D9%8A%D8%AF%D9%86%D8%A7%20%D9%8A%D9%88%D9%86%D8%B3%20%D9%88%D8%A7%D9%84%D8%AD%D9%88%D8%AA%20%D8%A7%D9%84%D8%B4%D9%8A%D8%AE%20%D9%86%D8%A8%D9%8A%D9%84%20%D8%A7%D9%84%D8%B9%D9%88%D8%B6%D9%8A.mp4",
            highSizeMb = 63,
            mediumSizeMb = 63
        ),
        ProphetVideoEpisode(
            id = "ep_15_yusuf_reunion",
            order = 15,
            prophetNameAr = "يوسف ويعقوب عليهما السلام",
            titleAr = "عودة سيدنا يوسف لوالديه",
            speakerAr = "الشيخ نبيل العوضي",
            highUrl = "https://archive.org/download/way_11_20160527_1926/%D9%82%D8%B5%D8%B5%20%D8%A7%D9%84%D8%A3%D9%86%D8%A8%D9%8A%D8%A7%D8%A1%2015%20%D8%B9%D9%88%D8%AF%D8%A9%20%D8%B3%D9%8A%D8%AF%D9%86%D8%A7%20%D9%8A%D9%88%D8%B3%D9%81%20%D9%84%D9%88%D8%A7%D9%84%D8%AF%D9%8A%D9%87%20%D8%A7%D9%84%D8%B4%D9%8A%D8%AE%20%D9%86%D8%A8%D9%8A%D9%84%20%D8%A7%D9%84%D8%B9%D9%88%D8%B6%D9%8A.mp4",
            mediumUrl = "https://archive.org/download/way_11_20160527_1926/%D9%82%D8%B5%D8%B5%20%D8%A7%D9%84%D8%A3%D9%86%D8%A8%D9%8A%D8%A7%D8%A1%2015%20%D8%B9%D9%88%D8%AF%D8%A9%20%D8%B3%D9%8A%D8%AF%D9%86%D8%A7%20%D9%8A%D9%88%D8%B3%D9%81%20%D9%84%D9%88%D8%A7%D9%84%D8%AF%D9%8A%D9%87%20%D8%A7%D9%84%D8%B4%D9%8A%D8%AE%20%D9%86%D8%A8%D9%8A%D9%84%20%D8%A7%D9%84%D8%B9%D9%88%D8%B6%D9%8A.mp4",
            highSizeMb = 61,
            mediumSizeMb = 61
        ),
        ProphetVideoEpisode(
            id = "ep_16_ayyub",
            order = 16,
            prophetNameAr = "أيوب عليه السلام",
            titleAr = "صبر سيدنا أيوب وشفاء الله له",
            speakerAr = "الشيخ نبيل العوضي",
            highUrl = "https://archive.org/download/way_11_20160527_1926/%D9%82%D8%B5%D8%B5%20%D8%A7%D9%84%D8%A3%D9%86%D8%A8%D9%8A%D8%A7%D8%A1%2016%20%D8%B3%D9%8A%D8%AF%D9%86%D8%A7%20%D8%A3%D9%8A%D9%88%D8%A8%20%D8%B9%D9%84%D9%8A%D9%87%20%D8%A7%D9%84%D8%B3%D9%84%D8%A7%D9%85%20%D8%A7%D9%84%D8%B4%D9%8A%D8%AE%20%D9%86%D8%A8%D9%8A%D9%84%20%D8%A7%D9%84%D8%B9%D9%88%D8%B6%D9%8A.mp4",
            mediumUrl = "https://archive.org/download/way_11_20160527_1926/%D9%82%D8%B5%D8%B5%20%D8%A7%D9%84%D8%A3%D9%86%D8%A8%D9%8A%D8%A7%D8%A1%2016%20%D8%B3%D9%8A%D8%AF%D9%86%D8%A7%20%D8%A3%D9%8A%D9%88%D8%A8%20%D8%B9%D9%84%D9%8A%D9%87%20%D8%A7%D9%84%D8%B3%D9%84%D8%A7%D9%85%20%D8%A7%D9%84%D8%B4%D9%8A%D8%AE%20%D9%86%D8%A8%D9%8A%D9%84%20%D8%A7%D9%84%D8%B9%D9%88%D8%B6%D9%8A.mp4",
            highSizeMb = 62,
            mediumSizeMb = 62
        ),
        ProphetVideoEpisode(
            id = "ep_17_musa_pharaoh",
            order = 17,
            prophetNameAr = "موسى وهارون عليهما السلام",
            titleAr = "سيدنا موسى وفرعون",
            speakerAr = "الشيخ نبيل العوضي",
            highUrl = "https://archive.org/download/way_11_20160527_1926/%D9%82%D8%B5%D8%B5%20%D8%A7%D9%84%D8%A3%D9%86%D8%A8%D9%8A%D8%A7%D8%A1%2017%20%D8%B3%D9%8A%D8%AF%D9%86%D8%A7%20%D9%85%D9%88%D8%B3%D9%89%20%D9%88%D9%81%D8%B1%D8%B9%D9%88%D9%86%20%D8%A7%D9%84%D8%B4%D9%8A%D8%AE%20%D9%86%D8%A8%D9%8A%D9%84%20%D8%A7%D9%84%D8%B9%D9%88%D8%B6%D9%8A.mp4",
            mediumUrl = "https://archive.org/download/way_11_20160527_1926/%D9%82%D8%B5%D8%B5%20%D8%A7%D9%84%D8%A3%D9%86%D8%A8%D9%8A%D8%A7%D8%A1%2017%20%D8%B3%D9%8A%D8%AF%D9%86%D8%A7%20%D9%85%D9%88%D8%B3%D9%89%20%D9%88%D9%81%D8%B1%D8%B9%D9%88%D9%86%20%D8%A7%D9%84%D8%B4%D9%8A%D8%AE%20%D9%86%D8%A8%D9%8A%D9%84%20%D8%A7%D9%84%D8%B9%D9%88%D8%B6%D9%8A.mp4",
            highSizeMb = 62,
            mediumSizeMb = 62
        ),
        ProphetVideoEpisode(
            id = "ep_18_musa_tur",
            order = 18,
            prophetNameAr = "موسى عليه السلام",
            titleAr = "سيدنا موسى يكلم الله عز وجل",
            speakerAr = "الشيخ نبيل العوضي",
            highUrl = "https://archive.org/download/way_11_20160527_1926/%D9%82%D8%B5%D8%B5%20%D8%A7%D9%84%D8%A3%D9%86%D8%A8%D9%8A%D8%A7%D8%A1%2018%20%D8%B3%D9%8A%D8%AF%D9%86%D8%A7%20%D9%85%D9%88%D8%B3%D9%89%20%D9%8A%D9%83%D9%84%D9%85%20%D8%A7%D9%84%D9%84%D9%87%20%D8%B9%D8%B2%20%D9%88%D8%AC%D9%84%20%D8%A7%D9%84%D8%B4%D9%8A%D8%AE%20%D9%86%D8%A8%D9%8A%D9%84%20%D8%A7%D9%84%D8%B9%D9%88%D8%B6%D9%8A.mp4",
            mediumUrl = "https://archive.org/download/way_11_20160527_1926/%D9%82%D8%B5%D8%B5%20%D8%A7%D9%84%D8%A3%D9%86%D8%A8%D9%8A%D8%A7%D8%A1%2018%20%D8%B3%D9%8A%D8%AF%D9%86%D8%A7%20%D9%85%D9%88%D8%B3%D9%89%20%D9%8A%D9%83%D9%84%D9%85%20%D8%A7%D9%84%D9%84%D9%87%20%D8%B9%D8%B2%20%D9%88%D8%AC%D9%84%20%D8%A7%D9%84%D8%B4%D9%8A%D8%AE%20%D9%86%D8%A8%D9%8A%D9%84%20%D8%A7%D9%84%D8%B9%D9%88%D8%B6%D9%8A.mp4",
            highSizeMb = 64,
            mediumSizeMb = 64
        ),
        ProphetVideoEpisode(
            id = "ep_19_musa_magicians",
            order = 19,
            prophetNameAr = "موسى وهارون عليهما السلام",
            titleAr = "سيدنا موسى والسحرة",
            speakerAr = "الشيخ نبيل العوضي",
            highUrl = "https://archive.org/download/way_11_20160527_1926/%D9%82%D8%B5%D8%B5%20%D8%A7%D9%84%D8%A3%D9%86%D8%A8%D9%8A%D8%A7%D8%A1%20%D9%82%D8%B5%D8%B5%20%D8%A7%D9%84%D8%A3%D9%86%D8%A8%D9%8A%D8%A7%D8%A1%2019%20%D8%B3%D9%8A%D8%AF%D9%86%D8%A7%20%D9%85%D9%88%D8%B3%D9%89%20%D9%88%D8%A7%D9%84%D8%B3%D8%AD%D8%B1%D8%A9%20%D8%A7%D9%84%D8%B4%D9%8A%D8%AE%20%D9%86%D8%A8%D9%8A%D9%84%20%D8%A7%D9%84%D8%B9%D9%88%D8%B6%D9%8A.mp4",
            mediumUrl = "https://archive.org/download/way_11_20160527_1926/%D9%82%D8%B5%D8%B5%20%D8%A7%D9%84%D8%A3%D9%86%D8%A8%D9%8A%D8%A7%D8%A1%20%D9%82%D8%B5%D8%B5%20%D8%A7%D9%84%D8%A3%D9%86%D8%A8%D9%8A%D8%A7%D8%A1%2019%20%D8%B3%D9%8A%D8%AF%D9%86%D8%A7%20%D9%85%D9%88%D8%B3%D9%89%20%D9%88%D8%A7%D9%84%D8%B3%D8%AD%D8%B1%D8%A9%20%D8%A7%D9%84%D8%B4%D9%8A%D8%AE%20%D9%86%D8%A8%D9%8A%D9%84%20%D8%A7%D9%84%D8%B9%D9%88%D8%B6%D9%8A.mp4",
            highSizeMb = 63,
            mediumSizeMb = 63
        ),
        ProphetVideoEpisode(
            id = "ep_20_musa_cow",
            order = 20,
            prophetNameAr = "موسى عليه السلام",
            titleAr = "سيدنا موسى وقصة البقرة",
            speakerAr = "الشيخ نبيل العوضي",
            highUrl = "https://archive.org/download/way_11_20160527_1926/%D9%82%D8%B5%D8%B5%20%D8%A7%D9%84%D8%A3%D9%86%D8%A8%D9%8A%D8%A7%D8%A1%2020%20%D8%B3%D9%8A%D8%AF%D9%86%D8%A7%20%D9%85%D9%88%D8%B3%D9%89%20%D9%88%D8%AB%D8%B5%D8%A9%20%D8%A7%D9%84%D8%A8%D9%82%D8%B1%D8%A9%20%D8%A7%D9%84%D8%B4%D9%8A%D8%AE%20%D9%86%D8%A8%D9%8A%D9%84%20%D8%A7%D9%84%D8%B9%D9%88%D8%B6%D9%8A.mp4",
            mediumUrl = "https://archive.org/download/way_11_20160527_1926/%D9%82%D8%B5%D8%B5%20%D8%A7%D9%84%D8%A3%D9%86%D8%A8%D9%8A%D8%A7%D8%A1%2020%20%D8%B3%D9%8A%D8%AF%D9%86%D8%A7%20%D9%85%D9%88%D8%B3%D9%89%20%D9%88%D8%AB%D8%B5%D8%A9%20%D8%A7%D9%84%D8%A8%D9%82%D8%B1%D8%A9%20%D8%A7%D9%84%D8%B4%D9%8A%D8%AE%20%D9%86%D8%A8%D9%8A%D9%84%20%D8%A7%D9%84%D8%B9%D9%88%D8%B6%D9%8A.mp4",
            highSizeMb = 60,
            mediumSizeMb = 60
        ),
        ProphetVideoEpisode(
            id = "ep_21_musa_khidr",
            order = 21,
            prophetNameAr = "موسى عليه السلام",
            titleAr = "سيدنا موسى والخضر",
            speakerAr = "الشيخ نبيل العوضي",
            highUrl = "https://archive.org/download/way_11_20160527_1926/%D9%82%D8%B5%D8%B5%20%D8%A7%D9%84%D8%A3%D9%86%D8%A8%D9%8A%D8%A7%D8%A1%2021%20%D8%B3%D9%8A%D8%AF%D9%86%D8%A7%20%D9%85%D9%88%D8%B3%D9%89%20%D9%88%D8%A7%D9%84%D8%AE%D8%B6%D8%B1%20%D8%A7%D9%84%D8%B4%D9%8A%D8%AE%20%D9%86%D8%A8%D9%8A%D9%84%20%D8%A7%D9%84%D8%B9%D9%88%D8%B6%D9%8A.mp4",
            mediumUrl = "https://archive.org/download/way_11_20160527_1926/%D9%82%D8%B5%D8%B5%20%D8%A7%D9%84%D8%A3%D9%86%D8%A8%D9%8A%D8%A7%D8%A1%2021%20%D8%B3%D9%8A%D8%AF%D9%86%D8%A7%20%D9%85%D9%88%D8%B3%D9%89%20%D9%88%D8%A7%D9%84%D8%AE%D8%B6%D8%B1%20%D8%A7%D9%84%D8%B4%D9%8A%D8%AE%20%D9%86%D8%A8%D9%8A%D9%84%20%D8%A7%D9%84%D8%B9%D9%88%D8%B6%D9%8A.mp4",
            highSizeMb = 61,
            mediumSizeMb = 61
        ),
        ProphetVideoEpisode(
            id = "ep_22_yusha",
            order = 22,
            prophetNameAr = "يوشع عليه السلام",
            titleAr = "قصة يوشع وفتح بيت المقدس",
            speakerAr = "الشيخ نبيل العوضي",
            highUrl = "https://archive.org/download/way_11_20160527_1926/%D9%82%D8%B5%D8%B5%20%D8%A7%D9%84%D8%A3%D9%86%D8%A8%D9%8A%D8%A7%D8%A1%2022%20%D9%82%D8%B5%D8%A9%20%D8%B3%D9%8A%D8%AF%D9%86%D8%A7%20%D9%8A%D9%88%D8%B4%D8%B9%20%D9%88%D9%81%D8%AA%D8%AD%20%D8%A8%D9%8A%D8%AA%20%D8%A7%D9%84%D9%85%D9%82%D8%AF%D8%B3%20%D8%A7%D9%84%D8%B4%D9%8A%D8%AE%20%D9%86%D8%A8%D9%8A%D9%84%20%D8%A7%D9%84%D8%B9%D9%88%D8%B6%D9%8A.mp4",
            mediumUrl = "https://archive.org/download/way_11_20160527_1926/%D9%82%D8%B5%D8%B5%20%D8%A7%D9%84%D8%A3%D9%86%D8%A8%D9%8A%D8%A7%D8%A1%2022%20%D9%82%D8%B5%D8%A9%20%D8%B3%D9%8A%D8%AF%D9%86%D8%A7%20%D9%8A%D9%88%D8%B4%D8%B9%20%D9%88%D9%81%D8%AA%D8%AD%20%D8%A8%D9%8A%D8%AA%20%D8%A7%D9%84%D9%85%D9%82%D8%AF%D8%B3%20%D8%A7%D9%84%D8%B4%D9%8A%D8%AE%20%D9%86%D8%A8%D9%8A%D9%84%20%D8%A7%D9%84%D8%B9%D9%88%D8%B6%D9%8A.mp4",
            highSizeMb = 62,
            mediumSizeMb = 62
        ),
        ProphetVideoEpisode(
            id = "ep_23_dawud",
            order = 23,
            prophetNameAr = "داود عليه السلام",
            titleAr = "سيدنا داود والزبور",
            speakerAr = "الشيخ نبيل العوضي",
            highUrl = "https://archive.org/download/way_11_20160527_1926/%D9%82%D8%B5%D8%B5%20%D8%A7%D9%84%D8%A3%D9%86%D8%A8%D9%8A%D8%A7%D8%A1%2023%20%D8%B3%D9%8A%D8%AF%D9%86%D8%A7%20%D8%AF%D8%A7%D9%88%D8%AF%20%D9%88%D8%A7%D9%84%D8%AA%D9%88%D8%B1%D8%A7%D8%A9%20%D8%A7%D9%84%D8%B4%D9%8A%D8%AE%20%D9%86%D8%A8%D9%8A%D9%84%20%D8%A7%D9%84%D8%B9%D9%88%D8%B6%D9%8A.mp4",
            mediumUrl = "https://archive.org/download/way_11_20160527_1926/%D9%82%D8%B5%D8%B5%20%D8%A7%D9%84%D8%A3%D9%86%D8%A8%D9%8A%D8%A7%D8%A1%2023%20%D8%B3%D9%8A%D8%AF%D9%86%D8%A7%20%D8%AF%D8%A7%D9%88%D8%AF%20%D9%88%D8%A7%D9%84%D8%AA%D9%88%D8%B1%D8%A7%D8%A9%20%D8%A7%D9%84%D8%B4%D9%8A%D8%AE%20%D9%86%D8%A8%D9%8A%D9%84%20%D8%A7%D9%84%D8%B9%D9%88%D8%B6%D9%8A.mp4",
            highSizeMb = 63,
            mediumSizeMb = 63
        ),
        ProphetVideoEpisode(
            id = "ep_24_sulaiman_balqis",
            order = 24,
            prophetNameAr = "سليمان عليه السلام",
            titleAr = "سيدنا سليمان وملكة سبأ",
            speakerAr = "الشيخ نبيل العوضي",
            highUrl = "https://archive.org/download/way_11_20160527_1926/%D9%82%D8%B5%D8%B5%20%D8%A7%D9%84%D8%A3%D9%86%D8%A8%D9%8A%D8%A7%D8%A1%2024%20%D8%B3%D9%8A%D8%AF%D9%86%D8%A7%20%D8%B3%D9%84%D9%8A%D9%85%D8%A7%D9%86%20%D9%88%D8%A8%D9%84%D9%82%D9%8A%D8%B3%20%D8%A7%D9%84%D8%B4%D9%8A%D8%AE%20%D9%86%D8%A8%D9%8A%D9%84%20%D8%A7%D9%84%D8%B9%D9%88%D8%B6%D9%8A.mp4",
            mediumUrl = "https://archive.org/download/way_11_20160527_1926/%D9%82%D8%B5%D8%B5%20%D8%A7%D9%84%D8%A3%D9%86%D8%A8%D9%8A%D8%A7%D8%A1%2024%20%D8%B3%D9%8A%D8%AF%D9%86%D8%A7%20%D8%B3%D9%84%D9%8A%D9%85%D8%A7%D9%86%20%D9%88%D8%A8%D9%84%D9%82%D9%8A%D8%B3%20%D8%A7%D9%84%D8%B4%D9%8A%D8%AE%20%D9%86%D8%A8%D9%8A%D9%84%20%D8%A7%D9%84%D8%B9%D9%88%D8%B6%D9%8A.mp4",
            highSizeMb = 63,
            mediumSizeMb = 63
        ),
        ProphetVideoEpisode(
            id = "ep_25_sulaiman_death",
            order = 25,
            prophetNameAr = "سليمان عليه السلام",
            titleAr = "وفاة سيدنا سليمان",
            speakerAr = "الشيخ نبيل العوضي",
            highUrl = "https://archive.org/download/way_11_20160527_1926/%D9%82%D8%B5%D8%B5%20%D8%A7%D9%84%D8%A3%D9%86%D8%A8%D9%8A%D8%A7%D8%A1%2025%20%D9%88%D9%81%D8%A7%D8%A9%20%D8%B3%D9%8A%D8%AF%D9%86%D8%A7%20%D8%B3%D9%84%D9%8A%D9%85%D8%A7%D9%86%20%D8%A7%D9%84%D8%B4%D9%8A%D8%AE%20%D9%86%D8%A8%D9%8A%D9%84%20%D8%A7%D9%84%D8%B9%D9%88%D8%B6%D9%8A.mp4",
            mediumUrl = "https://archive.org/download/way_11_20160527_1926/%D9%82%D8%B5%D8%B5%20%D8%A7%D9%84%D8%A3%D9%86%D8%A8%D9%8A%D8%A7%D8%A1%2025%20%D9%88%D9%81%D8%A7%D8%A9%20%D8%B3%D9%8A%D8%AF%D9%86%D8%A7%20%D8%B3%D9%84%D9%8A%D9%85%D8%A7%D9%86%20%D8%A7%D9%84%D8%B4%D9%8A%D8%AE%20%D9%86%D8%A8%D9%8A%D9%84%20%D8%A7%D9%84%D8%B9%D9%88%D8%B6%D9%8A.mp4",
            highSizeMb = 62,
            mediumSizeMb = 62
        ),
        ProphetVideoEpisode(
            id = "ep_26_zakariya_yahya",
            order = 26,
            prophetNameAr = "زكريا ويحيى عليهما السلام",
            titleAr = "سيدنا زكريا ويحيى عليهما السلام",
            speakerAr = "الشيخ نبيل العوضي",
            highUrl = "https://archive.org/download/way_11_20160527_1926/%D9%82%D8%B5%D8%B5%20%D8%A7%D9%84%D8%A3%D9%86%D8%A8%D9%8A%D8%A7%D8%A1%2026%20%D8%B3%D9%8A%D8%AF%D9%86%D8%A7%20%D8%B2%D9%83%D8%B1%D9%8A%D8%A7%20%D9%88%D9%8A%D8%AD%D9%8A%D9%89%20%D8%B9%D9%84%D9%8A%D9%87%D9%85%D8%A7%20%D8%A7%D9%84%D8%B3%D9%84%D8%A7%D9%85%20%D8%A7%D9%84%D8%B4%D9%8A%D8%AE%20%D9%86%D8%A8%D9%8A%D9%84%20%D8%A7%D9%84%D8%B9%D9%88%D8%B6%D9%8A.mp4",
            mediumUrl = "https://archive.org/download/way_11_20160527_1926/%D9%82%D8%B5%D8%B5%20%D8%A7%D9%84%D8%A3%D9%86%D8%A8%D9%8A%D8%A7%D8%A1%2026%20%D8%B3%D9%8A%D8%AF%D9%86%D8%A7%20%D8%B2%D9%83%D8%B1%D9%8A%D8%A7%20%D9%88%D9%8A%D8%AD%D9%8A%D9%89%20%D8%B9%D9%84%D9%8A%D9%87%D9%85%D8%A7%20%D8%A7%D9%84%D8%B3%D9%84%D8%A7%D9%85%20%D8%A7%D9%84%D8%B4%D9%8A%D8%AE%20%D9%86%D8%A8%D9%8A%D9%84%20%D8%A7%D9%84%D8%B9%D9%88%D8%B6%D9%8A.mp4",
            highSizeMb = 62,
            mediumSizeMb = 62
        ),
        ProphetVideoEpisode(
            id = "ep_27_maryam",
            order = 27,
            prophetNameAr = "آل عمران",
            titleAr = "السيدة مريم عليها السلام",
            speakerAr = "الشيخ نبيل العوضي",
            highUrl = "https://archive.org/download/way_11_20160527_1926/%D9%82%D8%B5%D8%B5%20%D8%A7%D9%84%D8%A3%D9%86%D8%A8%D9%8A%D8%A7%D8%A1%2027%20%D8%A7%D9%84%D8%B3%D9%8A%D8%AF%D8%A9%20%D9%85%D8%B1%D9%8A%D9%85%20%D9%88%D8%A7%D9%84%D8%B9%D8%B0%D8%B1%D8%A7%D8%A1%20%D8%A7%D9%84%D8%B4%D9%8A%D8%AE%20%D9%86%D8%A8%D9%8A%D9%84%20%D8%A7%D9%84%D8%B9%D9%88%D8%B6%D9%8A.mp4",
            mediumUrl = "https://archive.org/download/way_11_20160527_1926/%D9%82%D8%B5%D8%B5%20%D8%A7%D9%84%D8%A3%D9%86%D8%A8%D9%8A%D8%A7%D8%A1%2027%20%D8%A7%D9%84%D8%B3%D9%8A%D8%AF%D8%A9%20%D9%85%D8%B1%D9%8A%D9%85%20%D9%88%D8%A7%D9%84%D8%B9%D8%B0%D8%B1%D8%A7%D8%A1%20%D8%A7%D9%84%D8%B4%D9%8A%D8%AE%20%D9%86%D8%A8%D9%8A%D9%84%20%D8%A7%D9%84%D8%B9%D9%88%D8%B6%D9%8A.mp4",
            highSizeMb = 56,
            mediumSizeMb = 56
        ),
        ProphetVideoEpisode(
            id = "ep_28_isa",
            order = 28,
            prophetNameAr = "عيسى عليه السلام",
            titleAr = "سيدنا عيسى عليه السلام",
            speakerAr = "الشيخ نبيل العوضي",
            highUrl = "https://archive.org/download/way_11_20160527_1926/%D9%82%D8%B5%D8%B5%20%D8%A7%D9%84%D8%A3%D9%86%D8%A8%D9%8A%D8%A7%D8%A1%2028%20%D8%B3%D9%8A%D8%AF%D9%86%D8%A7%20%D8%B9%D9%8A%D8%B3%D9%89%20%D8%B9%D9%84%D9%8A%D9%87%20%D8%A7%D9%84%D8%B3%D9%84%D8%A7%D9%85%20%D8%A7%D9%84%D8%B4%D9%8A%D8%AE%20%D9%86%D8%A8%D9%8A%D9%84%20%D8%A7%D9%84%D8%B9%D9%88%D8%B6%D9%8A.mp4",
            mediumUrl = "https://archive.org/download/way_11_20160527_1926/%D9%82%D8%B5%D8%B5%20%D8%A7%D9%84%D8%A3%D9%86%D8%A8%D9%8A%D8%A7%D8%A1%2028%20%D8%B3%D9%8A%D8%AF%D9%86%D8%A7%20%D8%B9%D9%8A%D8%B3%D9%89%20%D8%B9%D9%84%D9%8A%D9%87%20%D8%A7%D9%84%D8%B3%D9%84%D8%A7%D9%85%20%D8%A7%D9%84%D8%B4%D9%8A%D8%AE%20%D9%86%D8%A8%D9%8A%D9%84%20%D8%A7%D9%84%D8%B9%D9%88%D8%B6%D9%8A.mp4",
            highSizeMb = 61,
            mediumSizeMb = 61
        ),
        ProphetVideoEpisode(
            id = "ep_29_muhammad",
            order = 29,
            prophetNameAr = "محمد ﷺ",
            titleAr = "سيدنا محمد خاتم الأنبياء ﷺ",
            speakerAr = "الشيخ نبيل العوضي",
            highUrl = "https://archive.org/download/way_11_20160527_1926/%D9%82%D8%B5%D8%B5%20%D8%A7%D9%84%D8%A3%D9%86%D8%A8%D9%8A%D8%A7%D8%A1%2029%20%D8%B3%D9%8A%D8%AF%D9%86%D8%A7%20%D9%85%D8%AD%D9%85%D8%AF%20%D8%AE%D8%A7%D8%AA%D9%85%20%D8%A7%D9%84%D8%A3%D9%86%D8%A8%D9%8A%D8%A7%D8%A1%20%D8%A7%D9%84%D8%B4%D9%8A%D8%AE%20%D9%86%D8%A8%D9%8A%D9%84%20%D8%A7%D9%84%D8%B9%D9%88%D8%B6%D9%8A.mp4",
            mediumUrl = "https://archive.org/download/way_11_20160527_1926/%D9%82%D8%B5%D8%B5%20%D8%A7%D9%84%D8%A3%D9%86%D8%A8%D9%8A%D8%A7%D8%A1%2029%20%D8%B3%D9%8A%D8%AF%D9%86%D8%A7%20%D9%85%D8%AD%D9%85%D8%AF%20%D8%AE%D8%A7%D8%AA%D9%85%20%D8%A7%D9%84%D8%A3%D9%86%D8%A8%D9%8A%D8%A7%D8%A1%20%D8%A7%D9%84%D8%B4%D9%8A%D8%AE%20%D9%86%D8%A8%D9%8A%D9%84%20%D8%A7%D9%84%D8%B9%D9%88%D8%B6%D9%8A.mp4",
            highSizeMb = 64,
            mediumSizeMb = 64
        )
    )
}
