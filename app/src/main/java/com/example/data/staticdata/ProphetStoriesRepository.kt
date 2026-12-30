package com.example.data.staticdata

import android.content.Context
import com.example.data.model.ProphetStory
import com.example.data.model.ProphetStorySection
import com.example.domain.ArabicNormalizer
import org.json.JSONArray

/**
 * Loads all 25 Quranic prophets' stories from bundled offline JSON (`assets/prophets_stories.json`).
 * Cached in memory after first read so startup cost is zero.
 */
object ProphetStoriesRepository {

    @Volatile
    private var cachedStories: List<ProphetStory>? = null

    fun loadAll(context: Context): List<ProphetStory> {
        cachedStories?.let { return it }
        val loaded = runCatching {
            val raw = context.assets.open("prophets_stories.json").bufferedReader().use { it.readText() }
            parseJson(raw)
        }.getOrDefault(emptyList())
        if (loaded.isNotEmpty()) {
            cachedStories = loaded
        }
        return loaded
    }

    fun parseJson(raw: String): List<ProphetStory> {
        val arr = JSONArray(raw)
        val result = ArrayList<ProphetStory>(arr.length())
        for (i in 0 until arr.length()) {
            val obj = arr.getJSONObject(i)
            val sectionsArr = obj.getJSONArray("sections")
            val sections = ArrayList<ProphetStorySection>(sectionsArr.length())
            for (j in 0 until sectionsArr.length()) {
                val sec = sectionsArr.getJSONObject(j)
                sections.add(
                    ProphetStorySection(
                        heading = sec.getString("heading"),
                        body = sec.getString("body")
                    )
                )
            }
            val lessonsArr = obj.getJSONArray("lessons")
            val lessons = ArrayList<String>(lessonsArr.length())
            for (k in 0 until lessonsArr.length()) {
                lessons.add(lessonsArr.getString(k))
            }
            result.add(
                ProphetStory(
                    order = obj.getInt("order"),
                    id = obj.getString("id"),
                    name = obj.getString("name"),
                    shortName = obj.getString("shortName"),
                    title = obj.getString("title"),
                    summary = obj.getString("summary"),
                    surahs = obj.getString("surahs"),
                    sections = sections,
                    lessons = lessons
                )
            )
        }
        return result.sortedBy { it.order }
    }

    fun search(stories: List<ProphetStory>, query: String): List<ProphetStory> {
        val norm = ArabicNormalizer.normalize(query).trim()
        if (norm.isEmpty()) return stories
        return stories.mapNotNull { story ->
            val shortNorm = ArabicNormalizer.normalize(story.shortName)
            val nameNorm = ArabicNormalizer.normalize(story.name)
            val titleNorm = ArabicNormalizer.normalize(story.title)
            val summaryNorm = ArabicNormalizer.normalize(story.summary)
            val rank = when {
                shortNorm == norm -> 0
                shortNorm.contains(norm) || nameNorm.contains(norm) -> 1
                titleNorm.contains(norm) || summaryNorm.contains(norm) -> 2
                else -> return@mapNotNull null
            }
            rank to story
        }.sortedWith(compareBy({ it.first }, { it.second.order })).map { it.second }
    }
}
