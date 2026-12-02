package com.example.data

import android.content.Context
import android.content.SharedPreferences
import com.example.model.Book
import com.squareup.moshi.JsonAdapter
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

class BookRepository(context: Context) {
  private val prefs: SharedPreferences =
    context.getSharedPreferences("katofai_prefs", Context.MODE_PRIVATE)
  private val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()
  private val type = Types.newParameterizedType(List::class.java, Book::class.java)
  private val adapter: JsonAdapter<List<Book>> = moshi.adapter(type)
  private val listsType = Types.newParameterizedType(List::class.java, String::class.java)
  private val listsAdapter: JsonAdapter<List<String>> = moshi.adapter(listsType)

  fun getInitialBooks(): List<Book> {
    val saved = prefs.getString("saved_books", null)
    if (!saved.isNullOrEmpty()) {
      try {
        val decoded = adapter.fromJson(saved)
        if (!decoded.isNullOrEmpty()) return decoded
      } catch (e: Exception) {
        // Fallback
      }
    }
    return defaultBooks
  }

  fun saveBooks(books: List<Book>) {
    try {
      val json = adapter.toJson(books)
      prefs.edit().putString("saved_books", json).apply()
    } catch (e: Exception) {
      // Ignored
    }
  }

  fun getCustomLists(): List<String> {
    val saved = prefs.getString("custom_lists", null)
    if (!saved.isNullOrEmpty()) {
      try {
        val decoded = listsAdapter.fromJson(saved)
        if (!decoded.isNullOrEmpty()) return decoded
      } catch (e: Exception) {}
    }
    return listOf("قائمة القراءة المسائية", "كتب ملهمة")
  }

  fun saveCustomLists(lists: List<String>) {
    try {
      val json = listsAdapter.toJson(lists)
      prefs.edit().putString("custom_lists", json).apply()
    } catch (e: Exception) {}
  }

  companion object {
    val defaultBooks =
      listOf(
        Book(
          id = "book_1",
          title = "موسم الهجرة إلى الشمال",
          author = "الطيب صالح",
          category = "روايات",
          progress = 42,
          currentChapter = 3,
          totalChapters = 10,
          coverColor1 = "#3b1e54",
          coverColor2 = "#854f6c",
          textContent = """
            عادت الروح إليّ بعد طول هجرة وتيه في الفيافي البعيدة. كنت كالطائر المكسور الجناح يبحث عن عُشٍّ دافئ بين أغصان الذكريات.
            قال لي الوالد وهو يرتشف شاي الصباح بهدوء: «يا بني، الوطن ليس مجرد بقعة أرض، بل هو نبض في القلوب لا ينقطع مهما تباعدت الديار».
            تأملت النهر العظيم وهو يشق عباب الصحراء بمرونة العارف بأسرار الخلود، فدرست في مياهه المتدفقة معاني الصبر والثبات أمام عوادي الزمن.
            في ذلك المساء الهادئ، فتحت دفات الكتب القديمة، فرأيت وجوه الأحباء كأنما غادروا الأمس القريب ولم تفارقنا ضحكاتهم الدافئة قط.
          """.trimIndent()
        ),
        Book(
          id = "book_2",
          title = "ثلاثية القاهرة: بين القصرين",
          author = "نجيب محفوظ",
          category = "روايات",
          progress = 85,
          currentChapter = 9,
          totalChapters = 12,
          coverColor1 = "#2c1250",
          coverColor2 = "#e0a96d",
          textContent = """
            كانت القاهرة في مطلع القرن العشرين مدينة تعج بأريج التاريخ وأنفاس الأصالة العميقة.
            تشرق الشمس فوق الماذن العالية لتلقي بأشعتها الذهبية على الأزقة العتيقة، حيث تتصاعد روائح البخور والقهوة العربية من الدكاكين المتجاورة.
            عاش السيد أحمد الجواد حياة يملؤها الوقار والهيبة بين أسرته، بينما كانت الحياة تنبض بالقصص والحكايات التي لا تنتهي في كل ركن من أركان الحارة المصرية العريقة.
            هنا تتشابك خيوط القدر بين الطموح والأمل والرضا بما كتبه الخالق عز وجل.
          """.trimIndent()
        ),
        Book(
          id = "book_3",
          title = "عبقرية محمد",
          author = "عباس محمود العقاد",
          category = "فكر وفلسفة",
          progress = 20,
          currentChapter = 2,
          totalChapters = 10,
          coverColor1 = "#1f2937",
          coverColor2 = "#f59e0b",
          textContent = """
            إن عظمة الشخصية الإنسانية تتبلى في صدق رسالتها ونقاء سريرتها وقدرتها على تغيير مجرى التاريخ بالحكمة والموعظة الحسنة.
            لقد جاء النبي الكريم صلى الله عليه وسلم بنور الهداية ليخرج الناس من ظلمات الجهل والتخبط إلى أفق النور والحرية الإنسانية الحقة.
            كانت أخلاقه القرآن العظيم، وسيرته العطرة منارة تهدي سابلة الفكر الإنساني على مر العصور والأزمان.
          """.trimIndent()
        ),
        Book(
          id = "book_4",
          title = "حي بن يقظان",
          author = "ابن طفيل",
          category = "فكر وفلسفة",
          progress = 10,
          currentChapter = 1,
          totalChapters = 8,
          coverColor1 = "#311030",
          coverColor2 = "#a855f7",
          textContent = """
            يُحكى أن صبيًّا نشأ فريداً في جزيرة نائية بكر لم يطأها إنسان، رضعته ظبية وأحاطت به رعاية الطبيعة الكريمة.
            أخذ حيٌّ يتأمل الكون بعين العقل الفاحض، فدرس حركة الكواكب، وتبصر في بدائع المخلوقات، واستدل بعقله الخالص على وجود صانع حكيم مدبر لهذا الكون العظيم.
            هذه قصة العقل الإنساني في رحلته الأصيلة نحو المعرفة والحقيقة المطلقة.
          """.trimIndent()
        ),
        Book(
          id = "book_5",
          title = "رجال في الشمس",
          author = "غسان كنفاني",
          category = "روايات",
          progress = 60,
          currentChapter = 6,
          totalChapters = 10,
          coverColor1 = "#451a03",
          coverColor2 = "#d97706",
          textContent = """
            تحت حرارة الشمس الحارقة في صحراء اللظى، كانت الأجساد تذوب والأمل يعانق السراب البعيـد.
            أبو الخيزران والرجال الثلاثة يصارعون الموت في صمت رهيب بحثًا عن غدٍ أفضل وكرامة مصانة.
            قال أحدهم بصوت خافت يملؤه العزم: «لماذا لم يدقوا جدار الخزان؟».
            سؤال تردد صداه في آفاق الذاكرة ليوقظ الضمائر الحية على ألا ترضى بالهوان أبدًا.
          """.trimIndent()
        ),
        Book(
          id = "book_6",
          title = "قواعد العشق الأربعون",
          author = "إليف شافاك",
          category = "روايات",
          progress = 100,
          currentChapter = 12,
          totalChapters = 12,
          coverColor1 = "#581c87",
          coverColor2 = "#ec4899",
          textContent = """
            العشق نار تهذب الروح وتغسل القلب من أدران الأنانية وحب الذات.
            تعلمت شمس التبريزي أن الحب الحقيقي ليس تملكًا ولا هيامًا عابرًا، بل هو إشراقة إلهية تربط الرووس بالخالق العظيم في خشوع تام.
            «ابحث عن الحب بقلب صادق، ولا تقلق إن ضلت السبل، فالحب وحده هو مفتاح السعادة والسكينة الأبدية».
          """.trimIndent()
        ),
        Book(
          id = "book_7",
          title = "مقدمة ابن خلدون",
          author = "عبد الرحمن ابن خلدون",
          category = "فكر وفلسفة",
          progress = 15,
          currentChapter = 1,
          totalChapters = 14,
          coverColor1 = "#0f172a",
          coverColor2 = "#38bdf8",
          textContent = """
            علم العمران البشري هو العلم الذي يفسر طبائع الاجتماع الإنساني وما يطرأ عليه من أحوال وعوارض.
            الدولة تمر بأطوار تشبه أطوار الكائن الحي: نشأة، وشبابًا، وفتوة، ثم هرمًا وسقوطًا بحسب السنن الكونية الثابتة.
            التاريخ في ظاهره لا يزيد عن الأخبار، وفي باطنه نظر وتحقيق وتعليل دقيق لطبائع العمران.
          """.trimIndent()
        ),
        Book(
          id = "book_8",
          title = "الخبز الحافي",
          author = "محمد شكري",
          category = "روايات",
          progress = 50,
          currentChapter = 5,
          totalChapters = 10,
          coverColor1 = "#3f3f46",
          coverColor2 = "#fbbf24",
          textContent = """
            من قاع البؤس والشقاء في مدينة طنجة العتيقة، وُلدت الحكاية بمرارتها وعنفوانها.
            كان الخبز الحافي طعم الأيام القاسية، لكن الإرادة الإنسانية كانت أصلب من الصخور.
            علّمتني الحياة أن الأمل يزهر دائماً ولو من بين الشقوق الصخرية الضيقة.
          """.trimIndent()
        ),
        Book(
          id = "book_9",
          title = "المقامات البديعية",
          author = "بديع الزمان الهمذاني",
          category = "فكر وفلسفة",
          progress = 30,
          currentChapter = 3,
          totalChapters = 10,
          coverColor1 = "#172554",
          coverColor2 = "#60a5fa",
          textContent = """
            حدثنا عيسى بن هشام قال: طوّفت في الآفاق أبتغي الرزق وأرتاد المعارف، فلقيت في طريق الكوفة رجلاً فصيح اللسان بليغ البيان.
            ينسج الكلام كأنه الدر المنضود، ويهدي السامعين فرائد الحكم وطرائف الأدب الرفيع.
            أدب عربي أصيل يمتع العقول ويحفظ للغة العربية رونقها وبهائها الساحر.
          """.trimIndent()
        ),
        Book(
          id = "book_10",
          title = "ذاكرة للغسطان",
          author = "أحلام مستغانمي",
          category = "روايات",
          progress = 75,
          currentChapter = 8,
          totalChapters = 10,
          coverColor1 = "#831843",
          coverColor2 = "#f472b6",
          textContent = """
            الوطن هو تلك الرائحة التي تشمها في حنين الأمهات ودفء الأمسيات القديمة.
            الكلمات جسور بين الأرواح، والذاكرة وطن لمن لا وطن له.
            نكتب لكي لا ننسى، ونقرأ لكي نعيش أكثر من حياة في قلب الزمن الجميل.
          """.trimIndent()
        ),
        Book(
          id = "book_11",
          title = "تخاريف",
          author = "أحمد خالد توفيق",
          category = "روايات",
          progress = 90,
          currentChapter = 11,
          totalChapters = 12,
          coverColor1 = "#022c22",
          coverColor2 = "#34d399",
          textContent = """
            أحياناً تكون التخاريف هي الحقيقة العارية التي نخشى مواجهتها في ضوء النهار.
            في عيادة العقل البشري، تتكشف أسرار النفوس وخفايا الأحلام التي تصنع عالمنا الداخلي الغامض.
            تأمل معي كيف يمكن لفكرة بسيطة أن تغير مصير إنسان بأكمله في لحظة إدراك عابرة.
          """.trimIndent()
        ),
        Book(
          id = "book_12",
          title = "طوق الحمامة في الألفة والؤلاف",
          author = "ابن حزم الأندلسي",
          category = "فكر وفلسفة",
          progress = 10,
          currentChapter = 1,
          totalChapters = 10,
          coverColor1 = "#4c0519",
          coverColor2 = "#fb7185",
          textContent = """
            الحب أوله هزل وآخره جد، دقت معانيه لطفا عن أن تُدرك إلا بالمعاناة والتجربة القلبية الصادقة.
            هو داء بريء، وعلة مستحبة، لا ينكرها إلا جاهل بطبائع النفوس الإنسانية.
            في ربوع الأندلس الزاهرة، خطّ العلماء أروع الحِكم في وصف المحبة والصفاء الإنساني النبيل.
          """.trimIndent()
        )
      )
  }
}
