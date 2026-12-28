package com.flasha.app.data.local

import com.flasha.app.data.local.entity.VocabWordEntity

object VocabSeedData {

    fun defaultWords(): List<VocabWordEntity> = listOf(
        VocabWordEntity(
            word = "Eloquent",
            phonetic = "/ˈel.ə.kwənt/",
            partOfSpeech = "Adjective",
            meaning = "Fluent or persuasive in speaking or writing.",
            exampleSentence = "She delivered an eloquent speech that inspired the whole room.",
            category = "Communication",
            difficulty = 2,
            isLearned = true,
            lastStudiedAt = System.currentTimeMillis() - 3_600_000L
        ),
        VocabWordEntity(
            word = "Articulate",
            phonetic = "/ɑːrˈtɪk.jə.lət/",
            partOfSpeech = "Adjective",
            meaning = "Having or showing the ability to speak clearly and coherently.",
            exampleSentence = "An articulate presenter makes complex ideas feel simple.",
            category = "Communication",
            difficulty = 1,
            isLearned = true,
            lastStudiedAt = System.currentTimeMillis() - 86_400_000L
        ),
        VocabWordEntity(
            word = "Concise",
            phonetic = "/kənˈsaɪs/",
            partOfSpeech = "Adjective",
            meaning = "Giving a lot of information clearly and in a few words.",
            exampleSentence = "Keep your status update concise so everyone reads it.",
            category = "Communication",
            difficulty = 1
        ),
        VocabWordEntity(
            word = "Empathy",
            phonetic = "/ˈem.pə.θi/",
            partOfSpeech = "Noun",
            meaning = "The ability to understand and share the feelings of another.",
            exampleSentence = "Listening with empathy builds trust across diverse teams.",
            category = "Communication",
            difficulty = 1,
            isFavorite = true
        ),
        VocabWordEntity(
            word = "Resilient",
            phonetic = "/rɪˈzɪl.jənt/",
            partOfSpeech = "Adjective",
            meaning = "Able to withstand or recover quickly from difficult conditions.",
            exampleSentence = "Resilient learners turn every mistake into momentum.",
            category = "Leadership",
            difficulty = 2,
            isLearned = true,
            lastStudiedAt = System.currentTimeMillis() - 2 * 86_400_000L
        ),
        VocabWordEntity(
            word = "Pragmatic",
            phonetic = "/præɡˈmæt.ɪk/",
            partOfSpeech = "Adjective",
            meaning = "Dealing with things sensibly and realistically.",
            exampleSentence = "They took a pragmatic approach to hit the launch deadline.",
            category = "Leadership",
            difficulty = 2
        ),
        VocabWordEntity(
            word = "Catalyst",
            phonetic = "/ˈkæt.ə.lɪst/",
            partOfSpeech = "Noun",
            meaning = "A person or thing that precipitates an event or change.",
            exampleSentence = "Her feedback became the catalyst for a stronger product.",
            category = "Leadership",
            difficulty = 2,
            isFavorite = true
        ),
        VocabWordEntity(
            word = "Lucid",
            phonetic = "/ˈluː.sɪd/",
            partOfSpeech = "Adjective",
            meaning = "Expressed clearly and easy to understand.",
            exampleSentence = "He wrote a lucid summary of the quarterly strategy.",
            category = "Academic",
            difficulty = 2
        ),
        VocabWordEntity(
            word = "Ubiquitous",
            phonetic = "/juːˈbɪk.wɪ.təs/",
            partOfSpeech = "Adjective",
            meaning = "Present, appearing, or found everywhere.",
            exampleSentence = "Smartphones have become ubiquitous in daily communication.",
            category = "Academic",
            difficulty = 3
        ),
        VocabWordEntity(
            word = "Nuance",
            phonetic = "/ˈnjuː.ɑːns/",
            partOfSpeech = "Noun",
            meaning = "A subtle difference in or shade of meaning, expression, or sound.",
            exampleSentence = "Understanding nuance helps you choose the exact right word.",
            category = "Academic",
            difficulty = 2
        ),
        VocabWordEntity(
            word = "Synergy",
            phonetic = "/ˈsɪn.ər.dʒi/",
            partOfSpeech = "Noun",
            meaning = "Combined effort producing a greater effect than the sum of parts.",
            exampleSentence = "Strong synergy between design and engineering sped up delivery.",
            category = "Business",
            difficulty = 2
        ),
        VocabWordEntity(
            word = "Leverage",
            phonetic = "/ˈlev.ər.ɪdʒ/",
            partOfSpeech = "Verb",
            meaning = "Use something to maximum advantage.",
            exampleSentence = "Leverage your existing strengths when learning a new skill.",
            category = "Business",
            difficulty = 1
        ),
        VocabWordEntity(
            word = "Consensus",
            phonetic = "/kənˈsen.səs/",
            partOfSpeech = "Noun",
            meaning = "A general agreement among a group of people.",
            exampleSentence = "After discussion, the team reached a clear consensus.",
            category = "Business",
            difficulty = 2
        ),
        VocabWordEntity(
            word = "Serendipity",
            phonetic = "/ˌser.ənˈdɪp.ɪ.ti/",
            partOfSpeech = "Noun",
            meaning = "The occurrence of finding valuable things by pleasant chance.",
            exampleSentence = "Meeting her mentor at a small workshop was pure serendipity.",
            category = "Creative",
            difficulty = 3,
            isFavorite = true
        ),
        VocabWordEntity(
            word = "Ephemeral",
            phonetic = "/ɪˈfem.ər.əl/",
            partOfSpeech = "Adjective",
            meaning = "Lasting for a very short time.",
            exampleSentence = "Trends are often ephemeral, while clear writing endures.",
            category = "Creative",
            difficulty = 3
        ),
        VocabWordEntity(
            word = "Evocative",
            phonetic = "/ɪˈvɒk.ə.tɪv/",
            partOfSpeech = "Adjective",
            meaning = "Bringing strong images, memories, or feelings to mind.",
            exampleSentence = "The author used evocative language to paint the sunset.",
            category = "Creative",
            difficulty = 2
        ),
        VocabWordEntity(
            word = "Mindful",
            phonetic = "/ˈmaɪnd.fəl/",
            partOfSpeech = "Adjective",
            meaning = "Conscious or aware of something in the present moment.",
            exampleSentence = "Be mindful of tone when sending short messages.",
            category = "Daily Life",
            difficulty = 1,
            isLearned = true,
            lastStudiedAt = System.currentTimeMillis() - 1_800_000L
        ),
        VocabWordEntity(
            word = "Candid",
            phonetic = "/ˈkæn.dɪd/",
            partOfSpeech = "Adjective",
            meaning = "Truthful and straightforward; frank.",
            exampleSentence = "We appreciated his candid advice before the interview.",
            category = "Daily Life",
            difficulty = 1
        )
    )
}
