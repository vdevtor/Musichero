package com.vdevitor.musichero.domain.usecase

import com.vdevitor.musichero.domain.model.QuizCatalog
import com.vdevitor.musichero.domain.model.QuizFilterOptions

class GetQuizFilterOptionsUseCase {

    operator fun invoke(catalog: QuizCatalog): QuizFilterOptions {
        return QuizFilterOptions(
            topics = catalog.topics.sortedBy { it.title },
            difficulties = catalog.questions
                .map { it.difficulty }
                .distinct(),
            contentTypes = catalog.questions
                .map { it.contentType }
                .distinct(),
            tonalities = catalog.questions
                .mapNotNull { it.tonality }
                .distinct()
                .sorted(),
            chordCategories = catalog.questions
                .mapNotNull { it.chordCategory }
                .distinct()
                .sorted(),
            studyGroups = catalog.questions
                .flatMap { it.studyGroups }
                .distinct()
                .sorted()
        )
    }
}
