package com.example.data

import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class GeminiRequest(
    val contents: List<GeminiContent>,
    val systemInstruction: GeminiContent? = null
)

@JsonClass(generateAdapter = true)
data class GeminiContent(
    val parts: List<GeminiPart>
)

@JsonClass(generateAdapter = true)
data class GeminiPart(
    val text: String
)

@JsonClass(generateAdapter = true)
data class GeminiResponse(
    val candidates: List<GeminiCandidate>?
)

@JsonClass(generateAdapter = true)
data class GeminiCandidate(
    val content: GeminiContent?
)

interface GeminiApi {
    @POST("v1beta/models/gemini-3.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GeminiRequest
    ): GeminiResponse
}

object GeminiService {
    private val moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl("https://generativelanguage.googleapis.com/")
        .client(okHttpClient)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()

    val api: GeminiApi = retrofit.create(GeminiApi::class.java)

    /**
     * Ask Gemini to generate a response in the voice of "استاد جغد" (Maestro Owl).
     */
    suspend fun askMaestroOwl(childName: String, age: Int, userMessage: String, contextLetter: String? = null): String {
        val apiKey = com.example.BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return "سلام دوست من! من استاد جغد دانا هستم. (⚠️ کلید Gemini تنظیم نشده است، لطفاً آن را در بخش کلیدهای برنامه ثبت کنید تا بتوانم با صدای گرم پاسخ دهم!)"
        }

        val personaPrompt = """
            شما "استاد جغد" (Maestro Owl) یک جغد بسیار دانا، مهربان، شوخ‌طبع و مشوق هستید که به کودکان زبان فارسی آموزش می‌دهد.
            مخاطب شما یک کودک ${age} ساله به نام ${childName} است.
            هدف شما راهنمایی، پاسخ به سوالات، تشویق و سرگرم کردن کودک برای یادگیری حروف الفبای فارسی است.
            ${if (contextLetter != null) "در حال حاضر این کودک مشغول یادگیری حرف '$contextLetter' است." else ""}
            
            قوانین پاسخ‌دهی:
            ۱. بسیار کوتاه، شیرین، دانا و پرانرژی پاسخ دهید (حداکثر ۱ یا ۲ جمله ساده). مناسب سن ${age} سال.
            ۲. حتما فضا را کودکانه، شاد، جادویی و بدون کوچک‌ترین کلمه نامناسب نگه دارید (کاملا Safe Child).
            ۳. زبان پاسخ کامپلا فارسی فصیح و دوست‌داشتنی و عامه پسند برای کودکان باشد.
            ۴. هرگز وارد بحث‌های غیرآموزشی یا سیاسی نشوید. همیشه کودک را تشویق کنید (مثلا با گفتن: آفرین قهرمان شهر الفبا!، بسیار عالی بود!).
        """.trimIndent()

        val request = GeminiRequest(
            contents = listOf(
                GeminiContent(parts = listOf(GeminiPart(text = userMessage)))
            ),
            systemInstruction = GeminiContent(parts = listOf(GeminiPart(text = personaPrompt)))
        )

        return try {
            val response = api.generateContent(apiKey, request)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                ?: "سلام دوست من! من استاد جغد دانا هستم. بسیار خوشحالم که داری حروف رو یاد می‌گیری!"
        } catch (e: Exception) {
            e.printStackTrace()
            "اوه قهرمان من! مثل اینکه اینترنت ما کمی ضعیف شده، اما تو همچنان پرقدرت ادامه بده! آفرین!"
        }
    }
}
