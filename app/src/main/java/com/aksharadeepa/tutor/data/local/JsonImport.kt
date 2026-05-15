package com.aksharadeepa.tutor.data.local

import org.json.JSONArray

object JsonImport {
    fun chaptersFromJson(json: String): List<ChapterEntity> {
        val array = JSONArray(json)
        return List(array.length()) { index ->
            val item = array.getJSONObject(index)
            ChapterEntity(
                id = item.getInt("id"),
                subject = item.getString("subject"),
                name = item.getString("chapterName"),
                topicCount = item.optInt("topicCount", 1),
                isCompleted = item.optBoolean("isCompleted", false),
                completionDate = item.optLongOrNull("completionDate")
            )
        }
    }

    fun questionsFromJson(json: String): List<QuestionEntity> {
        val array = JSONArray(json)
        return List(array.length()) { index ->
            val item = array.getJSONObject(index)
            QuestionEntity(
                id = item.getInt("id"),
                chapterId = item.getInt("chapterId"),
                text = item.getString("questionText"),
                option1 = item.getString("option1"),
                option2 = item.getString("option2"),
                option3 = item.getString("option3"),
                option4 = item.getString("option4"),
                correctOption = item.getInt("correctOption"),
                explanation = item.getString("explanation")
            )
        }
    }

    private fun org.json.JSONObject.optLongOrNull(name: String): Long? =
        if (has(name) && !isNull(name)) optLong(name) else null
}
