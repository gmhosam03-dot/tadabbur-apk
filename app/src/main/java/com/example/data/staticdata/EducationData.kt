package com.example.data.staticdata

import androidx.annotation.DrawableRes
import com.example.R

data class EducationVideoLesson(
    val id: String,
    val titleAr: String,
    val speakerAr: String,
    val durationAr: String,
    val hdUrl: String,
    val sdUrl: String
)

data class EducationStep(
    val number: Int,
    val titleAr: String,
    val detailAr: String
)

data class EducationTopic(
    val id: String,
    val shortTitleAr: String,
    val titleAr: String,
    val subtitleAr: String,
    val summaryAr: String,
    @DrawableRes val imageResId: Int,
    val steps: List<EducationStep>,
    val lessons: List<EducationVideoLesson>,
    val noteAr: String
)

/**
 * Offline-first step-by-step Islamic education guides (with bundled illustrations)
 * paired with verified real-human Arabic male teacher video lessons (HD & SD).
 */
object EducationData {

    val topics: List<EducationTopic> = listOf(
        EducationTopic(
            id = "prayer",
            shortTitleAr = "الصلاة",
            titleAr = "تعليم الصلاة",
            subtitleAr = "كيفية الصلاة الصحيحة خطوة بخطوة",
            summaryAr = "الصلاة عماد الدين وأول ما يُحاسب عليه العبد يوم القيامة. تعلّم هنا أداء الصلاة بخشوع وطمأنينة كما علّمنا النبي ﷺ.",
            imageResId = R.drawable.img_edu_prayer_1798576464796,
            steps = listOf(
                EducationStep(
                    1,
                    "النية واستقبال القبلة",
                    "استقبل القبلة بجسدك كاملًا بعد الوضوء وستر العورة، واستحضر نية الصلاة في قلبك دون التلفظ بها، ثم اجعل نظرك إلى موضع سجودك."
                ),
                EducationStep(
                    2,
                    "تكبيرة الإحرام ودعاء الاستفتاح",
                    "ارفع يديك حذو منكبيك أو شحمتي أذنيك وقل: «الله أكبر»، ثم ضع يدك اليمنى على اليسرى على صدرك، وقل دعاء الاستفتاح: «سبحانك اللهم وبحمدك وتبارك اسمك وتعالى جدك ولا إله غيرك»."
                ),
                EducationStep(
                    3,
                    "قراءة الفاتحة وما تيسر",
                    "قل سرًا: «أعوذ بالله من الشيطان الرجيم، بسم الله الرحمن الرحيم»، ثم اقرأ سورة الفاتحة وهي ركن في كل ركعة، وقل «آمين»، واقرأ سورة قصيرة أو ما تيسر في الركعتين الأوليين."
                ),
                EducationStep(
                    4,
                    "الركوع والاعتدال منه",
                    "كبّر واركع مع استواء الظهر ووضع اليدين على الركبتين مفرّجتي الأصابع وقل بخشوع: «سبحان ربي العظيم» ثلاث مرات. ثم ارفع قائلًا: «سمع الله لمن حمده»، فإذا اعتدلت قلت: «ربنا ولك الحمد»."
                ),
                EducationStep(
                    5,
                    "السجود والجلوس بين السجدتين",
                    "كبّر واسجد على الأعضاء السبعة (الجبهة مع الأنف، الكفين، الركبتين، أطراف القدمين) وقل: «سبحان ربي الأعلى» ثلاث مرات. ثم ارفع جالسًا مطمئنًا وقل: «رب اغفر لي» مرتين، ثم اسجد السجدة الثانية."
                ),
                EducationStep(
                    6,
                    "القيام للركعات التالية والتشهد الأول",
                    "قم للركعة الثانية وافعل كما في الأولى. وفي نهاية الركعة الثانية اجلس للتشهد الأول واقرأ: «التحيات لله والصلوات والطيبات...» إلى الشهادتين. وفي الصلاة الثلاثية أو الرباعية قم للركعة الثالثة والرابعة بالفاتحة فقط."
                ),
                EducationStep(
                    7,
                    "التشهد الأخير والصلاة الإبراهيمية",
                    "في الجلسة الأخيرة اقرأ التحيات كاملة ثم الصلاة الإبراهيمية: «اللهم صلِّ على محمد وعلى آل محمد كما صليت على إبراهيم...»، واستعذ بالله من أربع: عذاب جهنم، وعذاب القبر، وفتنة المحيا والممات، وشر فتنة المسيح الدجال."
                ),
                EducationStep(
                    8,
                    "التسليم",
                    "التفت برأسك يمينًا وقل: «السلام عليكم ورحمة الله»، ثم يسارًا وقل: «السلام عليكم ورحمة الله». وبذلك تتم الصلاة، ويُستحب بعدها قول: «أستغفر الله» ثلاثًا وأذكار ما بعد الصلاة."
                )
            ),
            lessons = listOf(
                EducationVideoLesson(
                    id = "prayer_practical",
                    titleAr = "تعلم كيفية الصلاة الصحيحة عمليًا",
                    speakerAr = "درس عملي باللغة العربية",
                    durationAr = "١٥ دقيقة",
                    hdUrl = "https://archive.org/download/Media-way2Allah_2326/3mlea.._t3lm_kefea_alslaa_alsheha_kbl_alndm_high.mp4",
                    sdUrl = "https://archive.org/download/Media-way2Allah_2326/3mlea.._t3lm_kefea_alslaa_alsheha_kbl_alndm_med.mp4"
                ),
                EducationVideoLesson(
                    id = "prayer_pillars",
                    titleAr = "أركان الصلاة وشرحها الميسّر",
                    speakerAr = "الشيخ عامر بهجت",
                    durationAr = "٢١ دقيقة",
                    hdUrl = "https://archive.org/download/Media-way2Allah_2976/alnzm_alben_fe_alfkh_almt3en11_-_arkan_alslaa_-_3amr_bhgt_high.mp4",
                    sdUrl = "https://archive.org/download/Media-way2Allah_2976/alnzm_alben_fe_alfkh_almt3en11_-_arkan_alslaa_-_3amr_bhgt_med.mp4"
                )
            ),
            noteAr = "الطمأنينة ركن من أركان الصلاة؛ فلا تتعجل في الركوع أو السجود، وخذ نفسك حتى تستقر كل عظمة في موضعها."
        ),
        EducationTopic(
            id = "wudu",
            shortTitleAr = "الوضوء",
            titleAr = "تعليم الوضوء",
            subtitleAr = "صفة وضوء النبي ﷺ كاملة بالترتيب",
            summaryAr = "الوضوء شرط لصحة الصلاة ونور للمؤمن يوم القيامة. تعلّم خطوات الوضوء الصحيحة بالترتيب وبلا إسراف في الماء.",
            imageResId = R.drawable.img_edu_wudu_1798576464842,
            steps = listOf(
                EducationStep(
                    1,
                    "النية والتسمية",
                    "استحضر نية الوضوء في قلبك لرفع الحدث واستباحة الصلاة، وقل قبل البدء: «بسم الله»."
                ),
                EducationStep(
                    2,
                    "غسل الكفين ثلاث مرات",
                    "اغسل كفيك إلى الرسغين ثلاث مرات مع تخليل الأصابع والتأكد من وصول الماء بينها."
                ),
                EducationStep(
                    3,
                    "المضمضة والاستنشاق والاستنثار",
                    "خذ الماء بيدك اليمنى فتمضمض به وأدره في فمك ثم أخرجه، واستنشق الماء في أنفك ثم استنثره بيدك اليسرى. افعل ذلك ثلاث مرات."
                ),
                EducationStep(
                    4,
                    "غسل الوجه ثلاث مرات",
                    "اغسل وجهك كاملًا ثلاث مرات: من منابت شعر الرأس إلى أسفل الذقن طولًا، ومن الأذن إلى الأذن عرضًا."
                ),
                EducationStep(
                    5,
                    "غسل اليدين إلى المرفقين",
                    "اغسل يدك اليمنى من أطراف الأصابع إلى ما بعد المرفق (الكوع) ثلاث مرات، ثم اغسل يدك اليسرى بنفس الطريقة ثلاث مرات."
                ),
                EducationStep(
                    6,
                    "مسح الرأس والأذنين مرة واحدة",
                    "بلّل يديك بالماء وامسح بهما رأسك من مقدمته إلى قفاك ثم ارجع إلى المقدمة مرة واحدة، ثم امسح باطن أذنيك بالسبابتين وظاهرهما بالإبهامين مرة واحدة."
                ),
                EducationStep(
                    7,
                    "غسل الرجلين إلى الكعبين",
                    "اغسل رجلك اليمنى مع الكعبين (العظمتين البارزتين أسفل الساق) ثلاث مرات مع تخليل الأصابع، ثم اغسل رجلك اليسرى ثلاث مرات."
                ),
                EducationStep(
                    8,
                    "دعاء ما بعد الوضوء",
                    "قل بعد الانتهاء: «أشهد أن لا إله إلا الله وحده لا شريك له، وأشهد أن محمدًا عبده ورسوله، اللهم اجعلني من التوابين واجعلني من المتطهرين»."
                )
            ),
            lessons = listOf(
                EducationVideoLesson(
                    id = "wudu_practical",
                    titleAr = "عمليًا: كيف كان يتوضأ الرسول ﷺ",
                    speakerAr = "درس عملي باللغة العربية",
                    durationAr = "١١ دقيقة",
                    hdUrl = "https://archive.org/download/Media-way2Allah_2326/3mlea.._kef_kan_etwda_alrswl_%EF%B7%BA_high.mp4",
                    sdUrl = "https://archive.org/download/Media-way2Allah_2326/3mlea.._kef_kan_etwda_alrswl_%EF%B7%BA_med.mp4"
                )
            ),
            noteAr = "تجنّب الإسراف في الماء أثناء الوضوء، ولا تنسَ المرفقين والعقبين (مؤخرة القدم) فقد حذّر النبي ﷺ من تركهما جافين."
        ),
        EducationTopic(
            id = "zakat",
            shortTitleAr = "الزكاة",
            titleAr = "تعليم الزكاة",
            subtitleAr = "شروطها وأنواعها ومصارفها الثمانية",
            summaryAr = "الزكاة الركن الثالث من أركان الإسلام، وهي طُهرة للمال ونماء له وحق واجب للفقراء والمحتاجين.",
            imageResId = R.drawable.img_edu_zakat_1798576465776,
            steps = listOf(
                EducationStep(
                    1,
                    "شروط وجوب الزكاة",
                    "تجب الزكاة على المسلم الحر إذا ملك مالًا يبلغ النصاب (ما يعادل ٨٥ جرامًا من الذهب الخالص)، وكان الملك تامًا مستقرًا، وحال عليه حول هجري كامل (سنة قمرية كاملة)."
                ),
                EducationStep(
                    2,
                    "نسبة زكاة المال والمدخرات",
                    "تُخرج بنسبة ٢.٥٪ (ربع العُشر)، أي قسمة إجمالي المال الزكوي على ٤٠. مثال: من ادّخر ١٠٠,٠٠٠ جنيه ومر عليها عام هجري كامل يُخرج ٢,٥٠٠ جنيه."
                ),
                EducationStep(
                    3,
                    "الأموال التي تجب فيها الزكاة",
                    "النقود والمدخرات البنكية، الذهب والفضة (المعدّة للادخار والتجارة)، عروض التجارة والبضائع، الزروع والثمار عند الحصاد، وبهيمة الأنعام السائمة."
                ),
                EducationStep(
                    4,
                    "كيفية حساب زكاة التجارة",
                    "في نهاية العام الهجري تُقيّم البضاعة بسعر البيع الحالي، ويُضاف إليها النقد المتاح والديون المرجو سدادها، وتُخصم الديون الحالة عليك، فإن بلغ الصافي النصاب أُخرج ٢.٥٪."
                ),
                EducationStep(
                    5,
                    "مصارف الزكاة الثمانية",
                    "حددها الله تعالى في سورة التوبة: الفقراء، المساكين، العاملون عليها، المؤلفة قلوبهم، في الرقاب، الغارمون (المدينون العاجزون)، في سبيل الله، وابن السبيل."
                ),
                EducationStep(
                    6,
                    "الفرق بين الزكاة وزكاة الفطر",
                    "زكاة المال واجبة في المال إذا بلغ النصاب وحال عليه الحول. أما زكاة الفطر فتجب على كل مسلم قادر في آخر رمضان قبل صلاة العيد، ومقدارها صاع من طعام البلد أو ما يعادله."
                ),
                EducationStep(
                    7,
                    "آداب إخراج الزكاة",
                    "احرص على النية الخالصة، وإعطائها للأقربين غير الواجب نفقتهم عليك أولًا، وإخفائها صونًا لكرامة الآخذ، وعدم المنّ أو الأذى."
                )
            ),
            lessons = listOf(
                EducationVideoLesson(
                    id = "zakat_conditions",
                    titleAr = "شروط وجوب الزكاة",
                    speakerAr = "شرح فقهي ميسّر",
                    durationAr = "١٥ دقيقة",
                    hdUrl = "https://archive.org/download/Media-way2Allah_2976/alnzm_alben_fe_alfkh_almt3en_14_shrwt_wgwb_alzkaa_high.mp4",
                    sdUrl = "https://archive.org/download/Media-way2Allah_2976/alnzm_alben_fe_alfkh_almt3en_14_shrwt_wgwb_alzkaa_med.mp4"
                ),
                EducationVideoLesson(
                    id = "zakat_types",
                    titleAr = "أنواع الزكاة الواجبة",
                    speakerAr = "شرح فقهي ميسّر",
                    durationAr = "١٣ دقيقة",
                    hdUrl = "https://archive.org/download/Media-way2Allah_2976/alnzm_alben_fe_alfkh_almt3en_15_anwa3_alzkaa_alwagba_high.mp4",
                    sdUrl = "https://archive.org/download/Media-way2Allah_2976/alnzm_alben_fe_alfkh_almt3en_15_anwa3_alzkaa_alwagba_med.mp4"
                )
            ),
            noteAr = "لا تُعطَ الزكاة للأصول (الوالدين والأجداد) ولا الفروع (الأبناء والأحفاد) ولا للزوجة لأن نفقتهم واجبة عليك شرعًا."
        ),
        EducationTopic(
            id = "sadaqah",
            shortTitleAr = "الصدقات",
            titleAr = "تعليم الصدقات",
            subtitleAr = "فضل الصدقة وأنواعها وآدابها",
            summaryAr = "الصدقة تطفئ الخطيئة وتُبارك في الرزق وتدفع البلاء، وهي باب مفتوح للخير لا يشترط نصابًا ولا وقتًا محددًا.",
            imageResId = R.drawable.img_edu_sadaqah_1798576465324,
            steps = listOf(
                EducationStep(
                    1,
                    "ما هي الصدقة؟",
                    "كل بذلٍ وعطاءٍ من مال أو طعام أو نفع أو كلمة طيبة يُراد به وجه الله تعالى، وهي مستحبة في كل وقت ولا يشترط لها نصاب ولا حول."
                ),
                EducationStep(
                    2,
                    "الفرق بين الصدقة والزكاة",
                    "الزكاة فرض محدد بمقدار وموعد ومصارف ثمانية. أما الصدقة فتطوع غير محدد بقدر، وتُعطى للقريب والبعيد والغني والفقير وتجبر نقص الزكاة."
                ),
                EducationStep(
                    3,
                    "الصدقة الجارية",
                    "هي ما يدوم نفعه وأجره حتى بعد وفاة صاحبه، مثل: سقيا الماء، بناء أو صيانة المساجد، طباعة المصاحف ونشر العلم النافع، ووقف العيادات والمدارس."
                ),
                EducationStep(
                    4,
                    "الصدقة من غير مال",
                    "قال النبي ﷺ: «كل معروف صدقة»، ومن ذلك: التبسم في وجه أخيك، إماطة الأذى عن الطريق، الكلمة الطيبة، مساعدة محتاج، والإصلاح بين المتخاصمين."
                ),
                EducationStep(
                    5,
                    "الأولى بالصدقة",
                    "ابدأ بأهل بيتك والأقربين المحتاجين، فإن الصدقة على ذي الرحم صدقة وصلة، ثم الجيران واليتامى والأرامل والمرضى والغارمين."
                ),
                EducationStep(
                    6,
                    "شروط قبول الصدقة",
                    "أن تكون خالصة لوجه الله، ومن مال حلال طيب؛ فالله طيب لا يقبل إلا طيبًا، وخالية من المنّ والأذى والتباهي."
                )
            ),
            lessons = listOf(
                EducationVideoLesson(
                    id = "sadaqah_virtue",
                    titleAr = "الصدقة النقية وفضل الإنفاق",
                    speakerAr = "د. محمد فائد",
                    durationAr = "١٤ دقيقة",
                    hdUrl = "https://archive.org/download/Media-way2Allah_3054/fka_alheaa_hlka_16_alsdka_alnkea_-d._mhmd_faed_knaa_mwda_high.mp4",
                    sdUrl = "https://archive.org/download/Media-way2Allah_3054/fka_alheaa_hlka_16_alsdka_alnkea_-d._mhmd_faed_knaa_mwda_med.mp4"
                )
            ),
            noteAr = "«ما نقصت صدقة من مال» — ولو بقليلٍ دائم، فإن صدقة السر تطفئ غضب الرب وتنزل البركة في البيت والرزق."
        ),
        EducationTopic(
            id = "fasting",
            shortTitleAr = "الصيام",
            titleAr = "تعليم الصيام",
            subtitleAr = "أركان الصيام ومبطلاته وسننه",
            summaryAr = "الصيام مدرسة التقوى والصبر؛ إمساك عن المفطرات من طلوع الفجر الصادق حتى غروب الشمس تقربًا إلى الله تعالى.",
            imageResId = R.drawable.img_edu_fasting_1798576465925,
            steps = listOf(
                EducationStep(
                    1,
                    "شروط وجوب الصيام",
                    "يجب صيام رمضان على كل مسلم، بالغ، عاقل، قادر على الصيام، مقيم غير مسافر. وللمرأة شروط إضافية هي الطهر من الحيض والنفاس."
                ),
                EducationStep(
                    2,
                    "النية وتبييتها",
                    "النية محلها القلب ووقتها للصيام الواجب من الليل قبل طلوع الفجر، ويكفي عزم القلب على صيام غدٍ دون اشتراط التلفظ بها."
                ),
                EducationStep(
                    3,
                    "وقت الإمساك والإفطار",
                    "يبدأ الصيام بطلوع الفجر الصادق (أذان الفجر)، وينتهي بغروب قرص الشمس كاملًا (أذان المغرب). ويُسنّ السحور ولو بجرعة ماء."
                ),
                EducationStep(
                    4,
                    "المفطرات (مبطلات الصيام)",
                    "الأكل والشرب عمدًا، الجماع، تعمد القيء، وكل ما يقوم مقام الأكل والشرب كالإبر المغذية. أما الأكل أو الشرب ناسيًا فلا يفسد الصوم؛ يُتمّ صومه."
                ),
                EducationStep(
                    5,
                    "أصحاب الأعذار في الفطر",
                    "المريض الذي يشق عليه الصوم أو يزيد مرضه، والمسافر سفرًا مباحًا (يفطران ويقضيان)، وكبير السن العاجز والمريض مرضًا مزمنًا لا يُرجى شفاؤه (يطعمان عن كل يوم مسكينًا)."
                ),
                EducationStep(
                    6,
                    "سنن الصيام وآدابه",
                    "تأخير السحور، تعجيل الفطر على رطب أو تمر أو ماء، قول الدعاء عند الإفطار: «ذهب الظمأ وابتلت العروق وثبت الأجر إن شاء الله»، الإكثار من القرآن والذكر، وحفظ اللسان عن اللغو والغضب."
                ),
                EducationStep(
                    7,
                    "صيام التطوع",
                    "يُستحب صيام الاثنين والخميس، والأيام البيض (١٣، ١٤، ١٥ من كل شهر هجري)، وستة أيام من شوال، ويوم عرفة لغير الحاج، ويوم عاشوراء مع يوم قبله أو بعده."
                )
            ),
            lessons = listOf(
                EducationVideoLesson(
                    id = "fasting_basics",
                    titleAr = "أحكام الصيام المبسطة",
                    speakerAr = "شرح فقهي ميسّر",
                    durationAr = "١٤ دقيقة",
                    hdUrl = "https://archive.org/download/Media-way2Allah_2976/alnzm_alben_fe_alfkh_almt3en_16_alseam_high.mp4",
                    sdUrl = "https://archive.org/download/Media-way2Allah_2976/alnzm_alben_fe_alfkh_almt3en_16_alseam_med.mp4"
                ),
                EducationVideoLesson(
                    id = "fasting_ramadan",
                    titleAr = "أحكام رمضانية شاملة",
                    speakerAr = "د. محمد سعد العصيمي",
                    durationAr = "٣٠ دقيقة",
                    hdUrl = "https://archive.org/download/Media-way2Allah_2500/ahkam_rmdanea_llshekh_d._mhmd_s3d_al3seme_15-9-1441h_high.mp4",
                    sdUrl = "https://archive.org/download/Media-way2Allah_2500/ahkam_rmdanea_llshekh_d._mhmd_s3d_al3seme_15-9-1441h_med.mp4"
                )
            ),
            noteAr = "لا تنسَ أن الصيام الحقيقي ليس عن الطعام والشراب فقط، بل هو صيام العين والأذن واللسان عن كل ما لا يرضي الله."
        )
    )
}
