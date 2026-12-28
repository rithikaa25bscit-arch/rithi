package com.flasha.app.data.local

import com.flasha.app.data.local.entity.VocabWordEntity

object VocabSeedData {

    fun defaultWords(): List<VocabWordEntity> = listOf(
        // Everyday English
        VocabWordEntity(
            word = "Candid",
            phonetic = "/ˈkæn.dɪd/",
            partOfSpeech = "Adjective",
            meaning = "Truthful and straightforward.",
            definition = "Expressing opinions openly and honestly without disguising uncomfortable facts.",
            synonyms = "Honest, Frank, Direct, Sincere",
            antonyms = "Guarded, Dishonest, Evasive",
            exampleSentence = "We appreciated his candid advice before the move.",
            category = "Everyday English",
            difficulty = 1,
            isLearned = true,
            lastStudiedAt = System.currentTimeMillis() - 1_800_000L
        ),
        VocabWordEntity(
            word = "Mindful",
            phonetic = "/ˈmaɪnd.fəl/",
            partOfSpeech = "Adjective",
            meaning = "Conscious and aware in the moment.",
            definition = "Deliberately paying attention to one's words, actions, and surroundings.",
            synonyms = "Aware, Attentive, Thoughtful",
            antonyms = "Careless, Oblivious, Distracted",
            exampleSentence = "Be mindful of tone when sending quick messages.",
            category = "Everyday English",
            difficulty = 1
        ),
        VocabWordEntity(
            word = "Versatile",
            phonetic = "/ˈvɜːr.sə.taɪl/",
            partOfSpeech = "Adjective",
            meaning = "Able to adapt to many different tasks.",
            definition = "Showing flexibility and competence across a wide range of situations or uses.",
            synonyms = "Adaptable, Flexible, All-round",
            antonyms = "Limited, Rigid, Inflexible",
            exampleSentence = "A versatile jacket works in both rain and cool evenings.",
            category = "Everyday English",
            difficulty = 1
        ),

        // Education
        VocabWordEntity(
            word = "Curriculum",
            phonetic = "/kəˈrɪk.jə.ləm/",
            partOfSpeech = "Noun",
            meaning = "Subjects comprising a course of study.",
            definition = "The structured set of courses, lessons, and learning objectives in a school or program.",
            synonyms = "Syllabus, Program, Coursework",
            antonyms = "Improvisation, Disorganization",
            exampleSentence = "The updated curriculum adds hands-on coding projects.",
            category = "Education",
            difficulty = 1
        ),
        VocabWordEntity(
            word = "Comprehend",
            phonetic = "/ˌkɒm.prɪˈhend/",
            partOfSpeech = "Verb",
            meaning = "To grasp mentally and understand.",
            definition = "To fully take in the meaning, nature, or importance of an idea or text.",
            synonyms = "Understand, Grasp, Absorb",
            antonyms = "Misunderstand, Confuse, Overlook",
            exampleSentence = "Reading examples makes it easier to comprehend grammar rules.",
            category = "Education",
            difficulty = 2,
            isLearned = true,
            lastStudiedAt = System.currentTimeMillis() - 3_600_000L
        ),
        VocabWordEntity(
            word = "Lucid",
            phonetic = "/ˈluː.sɪd/",
            partOfSpeech = "Adjective",
            meaning = "Expressed clearly; easy to understand.",
            definition = "Transparently logical and effortless to follow in explanation or prose.",
            synonyms = "Clear, Coherent, Plain",
            antonyms = "Confusing, Obscure, Ambiguous",
            exampleSentence = "The professor gave a lucid explanation of the theorem.",
            category = "Education",
            difficulty = 2
        ),

        // Technology
        VocabWordEntity(
            word = "Scalable",
            phonetic = "/ˈskeɪ.lə.bəl/",
            partOfSpeech = "Adjective",
            meaning = "Able to handle growing demand smoothly.",
            definition = "Capable of expanding in size, traffic, or workload without losing reliability.",
            synonyms = "Expandable, Flexible, Adaptable",
            antonyms = "Rigid, Fixed, Limited",
            exampleSentence = "They designed a scalable backend ready for millions of users.",
            category = "Technology",
            difficulty = 2
        ),
        VocabWordEntity(
            word = "Latency",
            phonetic = "/ˈleɪ.tən.si/",
            partOfSpeech = "Noun",
            meaning = "Delay before data transfer begins.",
            definition = "The time interval between a user's action or request and the system's response.",
            synonyms = "Delay, Lag, Response time",
            antonyms = "Immediacy, Instantaneity",
            exampleSentence = "Caching assets locally reduced network latency noticeably.",
            category = "Technology",
            difficulty = 2
        ),
        VocabWordEntity(
            word = "Ubiquitous",
            phonetic = "/juːˈbɪk.wɪ.təs/",
            partOfSpeech = "Adjective",
            meaning = "Present or found everywhere.",
            definition = "Seeming to appear simultaneously across all places, devices, or routines.",
            synonyms = "Omnipresent, Widespread, Universal",
            antonyms = "Rare, Scarce, Isolated",
            exampleSentence = "Cloud apps have become ubiquitous in modern workplaces.",
            category = "Technology",
            difficulty = 3
        ),

        // Science
        VocabWordEntity(
            word = "Hypothesis",
            phonetic = "/haɪˈpɒθ.ə.sɪs/",
            partOfSpeech = "Noun",
            meaning = "A testable proposed explanation.",
            definition = "An educated assumption formulated from observation as a starting point for investigation.",
            synonyms = "Theory, Supposition, Assumption",
            antonyms = "Fact, Proof, Certainty",
            exampleSentence = "The lab experiment confirmed their initial hypothesis.",
            category = "Science",
            difficulty = 2
        ),
        VocabWordEntity(
            word = "Empirical",
            phonetic = "/ɪmˈpɪr.ɪ.kəl/",
            partOfSpeech = "Adjective",
            meaning = "Based on observation or experiment.",
            definition = "Verified through measurable evidence and real-world testing rather than pure theory.",
            synonyms = "Experimental, Observed, Practical",
            antonyms = "Theoretical, Speculative, Abstract",
            exampleSentence = "We need empirical data before finalizing the formula.",
            category = "Science",
            difficulty = 3
        ),
        VocabWordEntity(
            word = "Catalyst",
            phonetic = "/ˈkæt.ə.lɪst/",
            partOfSpeech = "Noun",
            meaning = "Something that speeds up change.",
            definition = "A substance or factor that accelerates a chemical reaction or significant event.",
            synonyms = "Trigger, Spark, Accelerator",
            antonyms = "Inhibitor, Obstacle, Brake",
            exampleSentence = "Enzymes act as a biological catalyst inside living cells.",
            category = "Science",
            difficulty = 2,
            isFavorite = true
        ),

        // Business
        VocabWordEntity(
            word = "Consensus",
            phonetic = "/kənˈsen.səs/",
            partOfSpeech = "Noun",
            meaning = "General agreement among a group.",
            definition = "A broadly shared opinion or decision reached collectively through discussion.",
            synonyms = "Agreement, Harmony, Accord",
            antonyms = "Disagreement, Dissent, Conflict",
            exampleSentence = "After review, the team reached a clear consensus.",
            category = "Business",
            difficulty = 2
        ),
        VocabWordEntity(
            word = "Leverage",
            phonetic = "/ˈlev.ər.ɪdʒ/",
            partOfSpeech = "Verb",
            meaning = "Use something to maximum advantage.",
            definition = "To apply an existing resource, skill, or relationship strategically for greater outcome.",
            synonyms = "Utilize, Harness, Capitalize",
            antonyms = "Waste, Ignore, Neglect",
            exampleSentence = "Leverage your customer insights when planning the roadmap.",
            category = "Business",
            difficulty = 1
        ),
        VocabWordEntity(
            word = "Synergy",
            phonetic = "/ˈsɪn.ər.dʒi/",
            partOfSpeech = "Noun",
            meaning = "Combined effort greater than the parts.",
            definition = "Cooperative interaction between teams producing a stronger outcome together.",
            synonyms = "Collaboration, Teamwork, Union",
            antonyms = "Friction, Discord, Division",
            exampleSentence = "Strong synergy between design and engineering sped up launch.",
            category = "Business",
            difficulty = 2
        ),

        // Communication
        VocabWordEntity(
            word = "Eloquent",
            phonetic = "/ˈel.ə.kwənt/",
            partOfSpeech = "Adjective",
            meaning = "Fluent and persuasive in speech or writing.",
            definition = "Expressing thoughts with grace, clarity, and emotional force.",
            synonyms = "Articulate, Persuasive, Graceful",
            antonyms = "Halting, Awkward, Mumbling",
            exampleSentence = "She delivered an eloquent keynote that inspired the audience.",
            category = "Communication",
            difficulty = 2,
            isLearned = true,
            lastStudiedAt = System.currentTimeMillis() - 86_400_000L
        ),
        VocabWordEntity(
            word = "Articulate",
            phonetic = "/ɑːrˈtɪk.jə.lət/",
            partOfSpeech = "Adjective",
            meaning = "Speaking clearly and coherently.",
            definition = "Having the ability to express ideas fluently and coherently.",
            synonyms = "Clear, Expressive, Fluent",
            antonyms = "Vague, Hesitant, Unclear",
            exampleSentence = "An articulate speaker makes complex topics easy to follow.",
            category = "Communication",
            difficulty = 1,
            isLearned = true,
            lastStudiedAt = System.currentTimeMillis() - 2 * 86_400_000L
        ),
        VocabWordEntity(
            word = "Concise",
            phonetic = "/kənˈsaɪs/",
            partOfSpeech = "Adjective",
            meaning = "Clear and brief in expression.",
            definition = "Giving useful information clearly in as few words as possible.",
            synonyms = "Brief, Succinct, Crisp",
            antonyms = "Wordy, Verbose, Lengthy",
            exampleSentence = "Keep your email concise so readers grasp the key ask fast.",
            category = "Communication",
            difficulty = 1
        ),

        // Travel
        VocabWordEntity(
            word = "Itinerary",
            phonetic = "/aɪˈtɪn.ər.er.i/",
            partOfSpeech = "Noun",
            meaning = "A planned route or travel schedule.",
            definition = "A detailed outline of destinations, dates, and activities for a trip.",
            synonyms = "Schedule, Plan, Route",
            antonyms = "Improvisation, Aimlessness",
            exampleSentence = "We shared the weekend itinerary with everyone on the flight.",
            category = "Travel",
            difficulty = 1
        ),
        VocabWordEntity(
            word = "Wanderlust",
            phonetic = "/ˈwɒn.dər.lʌst/",
            partOfSpeech = "Noun",
            meaning = "A strong desire to travel.",
            definition = "An eager curiosity and longing to explore new places and cultures.",
            synonyms = "Restlessness, Curiosity, Explorer spirit",
            antonyms = "Homesickness, Indifference",
            exampleSentence = "Looking at mountain photos sparked her wanderlust.",
            category = "Travel",
            difficulty = 2,
            isFavorite = true
        ),
        VocabWordEntity(
            word = "Embark",
            phonetic = "/ɪmˈbɑːrk/",
            partOfSpeech = "Verb",
            meaning = "To begin a journey or venture.",
            definition = "To board a ship or aircraft, or start out on a new and exciting experience.",
            synonyms = "Begin, Depart, Launch",
            antonyms = "Arrive, Conclude, Abandon",
            exampleSentence = "They will embark on a coastal road trip early Friday.",
            category = "Travel",
            difficulty = 2
        ),

        // Health
        VocabWordEntity(
            word = "Vitality",
            phonetic = "/vaɪˈtæl.ə.ti/",
            partOfSpeech = "Noun",
            meaning = "Strong physical and mental energy.",
            definition = "The state of being lively, energetic, and in robust good health.",
            synonyms = "Energy, Vigor, Stamina",
            antonyms = "Fatigue, Weakness, Lethargy",
            exampleSentence = "Consistent sleep and walking boosted his daily vitality.",
            category = "Health",
            difficulty = 2
        ),
        VocabWordEntity(
            word = "Nutrition",
            phonetic = "/njuːˈtrɪʃ.ən/",
            partOfSpeech = "Noun",
            meaning = "Food needed for health and growth.",
            definition = "The process of consuming balanced nutrients required to maintain bodily well-being.",
            synonyms = "Nourishment, Diet, Sustenance",
            antonyms = "Malnutrition, Starvation",
            exampleSentence = "Good nutrition supports both physical recovery and focus.",
            category = "Health",
            difficulty = 1
        ),
        VocabWordEntity(
            word = "Resilient",
            phonetic = "/rɪˈzɪl.jənt/",
            partOfSpeech = "Adjective",
            meaning = "Recovering quickly from stress or illness.",
            definition = "Able to adapt, persist, and bounce back stronger after setbacks.",
            synonyms = "Hardy, Adaptable, Strong",
            antonyms = "Fragile, Weak, Vulnerable",
            exampleSentence = "Regular exercise helps build a resilient immune system.",
            category = "Health",
            difficulty = 2
        ),

        // Environment
        VocabWordEntity(
            word = "Sustainable",
            phonetic = "/səˈsteɪ.nə.bəl/",
            partOfSpeech = "Adjective",
            meaning = "Able to continue without harming nature.",
            definition = "Meeting present needs without depleting natural resources for future generations.",
            synonyms = "Eco-friendly, Renewable, Green",
            antonyms = "Wasteful, Harmful, Unsustainable",
            exampleSentence = "Cities are investing in sustainable public transport.",
            category = "Environment",
            difficulty = 1
        ),
        VocabWordEntity(
            word = "Biodiversity",
            phonetic = "/ˌbaɪ.oʊ.daɪˈvɜːr.sə.ti/",
            partOfSpeech = "Noun",
            meaning = "Variety of life in an ecosystem.",
            definition = "The rich diversity of plants, animals, and microorganisms living in a habitat.",
            synonyms = "Ecology, Variety, Ecosystem richness",
            antonyms = "Monoculture, Uniformity",
            exampleSentence = "Protecting wetlands preserves vital biodiversity.",
            category = "Environment",
            difficulty = 2
        ),
        VocabWordEntity(
            word = "Conservation",
            phonetic = "/ˌkɒn.sərˈveɪ.ʃən/",
            partOfSpeech = "Noun",
            meaning = "Protection of natural resources.",
            definition = "Careful preservation and responsible management of forests, water, and wildlife.",
            synonyms = "Preservation, Protection, Stewardship",
            antonyms = "Destruction, Depletion, Waste",
            exampleSentence = "Community conservation programs helped restore the river.",
            category = "Environment",
            difficulty = 2
        ),

        // Emotions
        VocabWordEntity(
            word = "Empathy",
            phonetic = "/ˈem.pə.θi/",
            partOfSpeech = "Noun",
            meaning = "Understanding another person's feelings.",
            definition = "The ability to recognize and genuinely share the emotional experience of others.",
            synonyms = "Compassion, Understanding, Warmth",
            antonyms = "Apathy, Indifference, Coldness",
            exampleSentence = "Responding with empathy eases tense conversations.",
            category = "Emotions",
            difficulty = 1,
            isFavorite = true
        ),
        VocabWordEntity(
            word = "Serene",
            phonetic = "/səˈriːn/",
            partOfSpeech = "Adjective",
            meaning = "Calm, peaceful, and untroubled.",
            definition = "Radiating quiet composure and gentle peace free from anxiety or noise.",
            synonyms = "Calm, Peaceful, Tranquil",
            antonyms = "Anxious, Chaotic, Agitated",
            exampleSentence = "The lake looked serene right before sunrise.",
            category = "Emotions",
            difficulty = 2
        ),
        VocabWordEntity(
            word = "Jubilant",
            phonetic = "/ˈdʒuː.bɪ.lənt/",
            partOfSpeech = "Adjective",
            meaning = "Feeling or showing great joy.",
            definition = "Overflowing with triumphant happiness and celebration after a big win.",
            synonyms = "Joyful, Elated, Thrilled",
            antonyms = "Miserable, Gloomy, Downcast",
            exampleSentence = "The students were jubilant when exam results came out.",
            category = "Emotions",
            difficulty = 2
        ),

        // Interview Vocabulary
        VocabWordEntity(
            word = "Proactive",
            phonetic = "/ˌproʊˈæk.tɪv/",
            partOfSpeech = "Adjective",
            meaning = "Acting ahead to prevent issues.",
            definition = "Taking initiative and creating positive change rather than waiting for problems.",
            synonyms = "Initiative-driven, Forward-looking, Active",
            antonyms = "Reactive, Passive, Hesitant",
            exampleSentence = "Mention a proactive step you took to improve a process.",
            category = "Interview Vocabulary",
            difficulty = 1
        ),
        VocabWordEntity(
            word = "Pragmatic",
            phonetic = "/præɡˈmæt.ɪk/",
            partOfSpeech = "Adjective",
            meaning = "Dealing with things realistically.",
            definition = "Focused on practical results and workable solutions rather than pure theory.",
            synonyms = "Practical, Realistic, Sensible",
            antonyms = "Idealistic, Impractical, Naive",
            exampleSentence = "Hiring managers value pragmatic problem-solvers.",
            category = "Interview Vocabulary",
            difficulty = 2
        ),
        VocabWordEntity(
            word = "Accomplish",
            phonetic = "/əˈkɒm.plɪʃ/",
            partOfSpeech = "Verb",
            meaning = "To achieve or complete successfully.",
            definition = "To reach a challenging goal through focused effort, skill, and execution.",
            synonyms = "Achieve, Complete, Deliver",
            antonyms = "Fail, Abandon, Miss",
            exampleSentence = "Describe the impact you helped accomplish on your last team.",
            category = "Interview Vocabulary",
            difficulty = 1
        ),

        // Advanced English
        VocabWordEntity(
            word = "Ephemeral",
            phonetic = "/ɪˈfem.ər.əl/",
            partOfSpeech = "Adjective",
            meaning = "Lasting for a very short time.",
            definition = "Existing only briefly before fading away, like fleeting trends or moments.",
            synonyms = "Fleeting, Transient, Brief",
            antonyms = "Permanent, Enduring, Lasting",
            exampleSentence = "Trends are ephemeral, whereas clear writing endures.",
            category = "Advanced English",
            difficulty = 3
        ),
        VocabWordEntity(
            word = "Serendipity",
            phonetic = "/ˌser.ənˈdɪp.ɪ.ti/",
            partOfSpeech = "Noun",
            meaning = "Finding good things by happy chance.",
            definition = "Making valuable or delightful discoveries unexpectedly.",
            synonyms = "Fortune, Providence, Good luck",
            antonyms = "Misfortune, Design, Plan",
            exampleSentence = "Meeting her mentor at that small talk was pure serendipity.",
            category = "Advanced English",
            difficulty = 3,
            isFavorite = true
        ),
        VocabWordEntity(
            word = "Nuance",
            phonetic = "/ˈnjuː.ɑːns/",
            partOfSpeech = "Noun",
            meaning = "A subtle shade of meaning or tone.",
            definition = "A delicate distinction in expression or feeling that adds depth.",
            synonyms = "Subtlety, Distinction, Shade",
            antonyms = "Bluntness, Crudeness, Simplicity",
            exampleSentence = "Mastering nuance helps you pick the exact right word.",
            category = "Advanced English",
            difficulty = 2
        )
    )
}
