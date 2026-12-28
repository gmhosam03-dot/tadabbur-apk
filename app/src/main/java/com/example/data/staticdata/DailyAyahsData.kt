package com.example.data.staticdata

import com.example.data.model.DailyReflectionRef
import java.util.Calendar

object DailyAyahsData {
    // Only references real Surah + Ayah numbers; verbatim text is always loaded from bundled Quran JSON.
    val refs: List<DailyReflectionRef> = listOf(
        DailyReflectionRef(13, 28, "طمأنينة القلب لا تُشترى ولا تُستعار، بل تُوهب للقلب حين يكثر من ذكر الله ويستسلم لقضائه."),
        DailyReflectionRef(94, 5, "كل عسرٍ يحمل في طياته يسرين؛ فلا تطل الوقوف عند الضيق، فإن الفرج أقرب مما تظن."),
        DailyReflectionRef(2, 286, "الله أعلم بقدرتك منك، فلن يبتليك بأمرٍ يعجزك حمله ما دمت متوكلًا عليه سبحانه."),
        DailyReflectionRef(65, 3, "من علّق قلبه بالله كفاه همه ويسّر له أسبابه من حيث لا يحتسب."),
        DailyReflectionRef(2, 152, "يا لعظمة الكرم! تذكر الله لحظةً فيذكرك سبحانه في ملأٍ خيرٍ من ملئك."),
        DailyReflectionRef(39, 53, "مهما كثرت الذنوب، فباب الرحمة مفتوحٌ ما دام في القلب نبضٌ ينادي: يا رب."),
        DailyReflectionRef(93, 5, "أعظم عزاءٍ للقلب المتعب: عطاء الله قادمٌ، وسيجبر خاطرك حتى يملأه الرضا."),
        DailyReflectionRef(20, 46, "إذا أقبلت على أمرٍ يرضي الله، فلا تخشَ قلة حيلتك، فمعية الله تكفي وتغني."),
        DailyReflectionRef(3, 139, "الانتصار الحقيقي يبدأ بثبات القلب وارتفاع الإيمان رغم صعوبة الطريق."),
        DailyReflectionRef(14, 7, "الشكر مفتاح الزيادة وبركة النعم؛ تأمّل ما بين يديك اليوم واحمد الله عليه."),
        DailyReflectionRef(40, 60, "الدعاء صلةٌ لا تنقطع وراحةٌ لا تخيب، فارفع يديك بيقينٍ أن السميع قريب."),
        DailyReflectionRef(29, 69, "من صدق في السير نحو الله، فتح الله له أبواب الهداية وذلّل له الصعاب."),
        DailyReflectionRef(57, 4, "أينما كنت وحيثما حللت، فأنت بعين الله وحفظه؛ فاستأنس بقربه ولا تستوحش."),
        DailyReflectionRef(2, 186, "لم يقل: فقل لهم إني قريب، بل قال مباشرةً: فإني قريب؛ لتشعر بقربه دون واسطة."),
        DailyReflectionRef(16, 97, "الطريق إلى الحياة الطيبة واضحٌ وبسيط: إيمانٌ صادقٌ في القلب، وعملٌ صالحٌ في الحياة."),
        DailyReflectionRef(33, 41, "الذكر حياةُ الروح ونورُ الوجه؛ اجعل لسانك اليوم رطبًا بذكر الله."),
        DailyReflectionRef(11, 88, "كل نجاحٍ وتوفيقٍ منحةٌ من الله؛ فاعمل واجتهد وأسند قلبك إليه وحده."),
        DailyReflectionRef(49, 10, "جمال الأخوّة الإيمانية أن تحمل في قلبك الخير لغيرك كما تحبه لنفسك."),
        DailyReflectionRef(3, 173, "كلمةٌ واحدةٌ تبدد كل خوفٍ: حسبنا الله ونعم الوكيل."),
        DailyReflectionRef(25, 63, "الوقار والتواضع والصفح عند الجهل علاماتُ من تربّى قلبه على نور القرآن."),
        DailyReflectionRef(17, 23, "برّ الوالدين بابٌ من أبواب الجنة المفتوحة؛ كلمةٌ طيبةٌ لهما قد ترفعك درجات.")
    )

    fun refForToday(): DailyReflectionRef {
        val dayOfYear = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        return refs[dayOfYear % refs.size]
    }
}
