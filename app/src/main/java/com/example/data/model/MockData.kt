package com.example.data.model

import androidx.compose.ui.graphics.Color

data class Course(
    val id: String,
    val titleEn: String,
    val titleHi: String,
    val descriptionEn: String,
    val descriptionHi: String,
    val categoryEn: String,
    val categoryHi: String,
    val lessonsCount: Int,
    val rating: Float,
    val imageUrl: String,
    val difficulty: String,
    val lessons: List<Lesson>
)

data class Lesson(
    val id: String,
    val titleEn: String,
    val titleHi: String,
    val durationEn: String,
    val durationHi: String,
    val videoId: String, // mock identifier
    val notesTitleEn: String,
    val notesTitleHi: String,
    val notesContentEn: String,
    val notesContentHi: String,
    val practiceQuestions: List<PracticeQuestion>
)

data class PracticeQuestion(
    val questionEn: String,
    val questionHi: String,
    val answerEn: String,
    val answerHi: String
)

data class Quiz(
    val id: String,
    val titleEn: String,
    val titleHi: String,
    val durationMin: Int,
    val questions: List<QuizQuestion>
)

data class QuizQuestion(
    val questionEn: String,
    val questionHi: String,
    val optionsEn: List<String>,
    val optionsHi: List<String>,
    val correctIndex: Int,
    val explanationEn: String,
    val explanationHi: String
)

data class DailyTip(
    val id: Int,
    val tipEn: String,
    val tipHi: String,
    val author: String
)

data class LeaderboardUser(
    val name: String,
    val points: Int,
    val rank: Int,
    val isCurrentUser: Boolean = false,
    val avatarName: String
)

object MockData {

    val dailyTips = listOf(
        DailyTip(
            1,
            "Always read your school textbook chapter carefully first, then draw simple diagrams of science processes like photosynthesis or the water cycle in your notebook!",
            "हमेशा पहले अपने स्कूल की पाठ्यपुस्तक के अध्याय को ध्यान से पढ़ें, फिर अपनी नोटबुक में प्रकाश संश्लेषण या जल चक्र जैसी विज्ञान प्रक्रियाओं के सरल चित्र बनाएं!",
            "Junior Science Club Guru"
        ),
        DailyTip(
            2,
            "Solving fraction additions? Always find the Least Common Multiple (LCM) of the denominators first to make them easy to add!",
            "भिन्न के जोड़ों को हल कर रहे हैं? उन्हें जोड़ने में आसान बनाने के लिए हमेशा पहले हर का लघुत्तम समापवर्त्य (LCM) ज्ञात करें!",
            "Junior Math Guide"
        ),
        DailyTip(
            3,
            "Read your English and Hindi paragraphs out loud! Speaking sentences out loud helps build confidence and natural grammar rules quickly.",
            "अपने अंग्रेजी और हिंदी पैराग्राफ को जोर से पढ़ें! वाक्यों को जोर से बोलने से आत्मविश्वास बढ़ता है और प्राकृतिक व्याकरण नियमों को जल्दी सीखने में मदद मिलती है।",
            "Language and Grammar Coach"
        )
    )

    val leaderboardUsers = listOf(
        LeaderboardUser("Aditya Sharma", 1450, 1, false, "avatar_2"),
        LeaderboardUser("Rahul Verma", 1120, 2, false, "avatar_3"),
        LeaderboardUser("Priyanka Singh", 980, 3, false, "avatar_4"),
        LeaderboardUser("Amit Patel", 820, 4, false, "avatar_5"),
        LeaderboardUser("Neha Raj", 710, 5, false, "avatar_6")
    )

    val quizzes = listOf(
        Quiz(
            id = "quiz_math_limits",
            titleEn = "Class 5-8 Maths: Fractions & Integers",
            titleHi = "कक्षा 5-8 गणित: भिन्न और पूर्णांक",
            durationMin = 10,
            questions = listOf(
                QuizQuestion(
                    questionEn = "What is the value of -5 + (-3) * 2?",
                    questionHi = "-5 + (-3) * 2 का सरल मान क्या है?",
                    optionsEn = listOf("-11", "-16", "-1", "1"),
                    optionsHi = listOf("-11", "-16", "-1", "1"),
                    correctIndex = 0,
                    explanationEn = "According to BODMAS rules, multiplication is solved first. So, (-3) * 2 = -6. Then, -5 + (-6) = -11.",
                    explanationHi = "बोडमास (BODMAS) नियम के अनुसार, गुणा पहले हल किया जाता है। इसलिए, (-3) * 2 = -6। फिर, -5 + (-6) = -11।"
                ),
                QuizQuestion(
                    questionEn = "Subtract 1/4 from 3/4. What is the simplified answer?",
                    questionHi = "3/4 में से 1/4 घटाइए। सरल उत्तर क्या है?",
                    optionsEn = listOf("1/4", "1/2", "2/3", "1"),
                    optionsHi = listOf("1/4", "1/2", "2/3", "1"),
                    correctIndex = 1,
                    explanationEn = "3/4 - 1/4 = 2/4. Simplifying 2/4 by dividing numerator and denominator by 2 gives 1/2.",
                    explanationHi = "3/4 - 1/4 = 2/4 होता है। अंश और हर को 2 से विभाजित करके 2/4 को सरल करने पर 1/2 प्राप्त होता है।"
                ),
                QuizQuestion(
                    questionEn = "If a rectangle has length 8 cm and width 5 cm, what is its area?",
                    questionHi = "यदि एक आयत की लंबाई 8 सेमी और चौड़ाई 5 सेमी है, तो इसका क्षेत्रफल क्या होगा?",
                    optionsEn = listOf("13 cm²", "40 cm²", "26 cm²", "30 cm²"),
                    optionsHi = listOf("13 cm²", "40 cm²", "26 cm²", "30 cm²"),
                    correctIndex = 1,
                    explanationEn = "Area of a rectangle = length x width. So, 8 cm * 5 cm = 40 cm².",
                    explanationHi = "आयत का क्षेत्रफल = लंबाई x चौड़ाई। इसलिए, 8 सेमी * 5 सेमी = 40 सेमी²।"
                )
            )
        ),
        Quiz(
            id = "quiz_phys_mechanics",
            titleEn = "Class 5-8 Science: Space & Environment",
            titleHi = "कक्षा 5-8 विज्ञान: अंतरिक्ष और पर्यावरण",
            durationMin = 10,
            questions = listOf(
                QuizQuestion(
                    questionEn = "Which celestial body is at the center of our Solar System?",
                    questionHi = "हमारे सौर मंडल के केंद्र में कौन सा खगोलीय पिंड है?",
                    optionsEn = listOf("Earth", "Moon", "Sun", "Jupiter"),
                    optionsHi = listOf("पृथ्वी", "चंद्रमा", "सूर्य", "बृहस्पति"),
                    correctIndex = 2,
                    explanationEn = "The Sun is at the center of our solar system, and all planets orbit around it.",
                    explanationHi = "सूर्य हमारे सौर मंडल के केंद्र में है, और सभी ग्रह इसके चारों ओर चक्कर लगाते हैं।"
                ),
                QuizQuestion(
                    questionEn = "Water vapor changing back into water droplets when cooled is called:",
                    questionHi = "ठंडा होने पर जल वाष्प के वापस पानी की बूंदों में बदलने की प्रक्रिया क्या कहलाती है?",
                    optionsEn = listOf("Evaporation", "Condensation", "Precipitation", "Freezing"),
                    optionsHi = listOf("वाष्पीकरण", "संघनन", "वर्षण", "जमना"),
                    correctIndex = 1,
                    explanationEn = "Condensation is the process where water vapor (gas) cools down and turns back into liquid water.",
                    explanationHi = "संघनन (Condensation) वह प्रक्रिया है जहां जल वाष्प (गैस) ठंडी होकर वापस तरल पानी में बदल जाती है।"
                )
            )
        ),
        Quiz(
            id = "quiz_chem_reactions",
            titleEn = "Class 1-8 Language: Basic Grammar Builder",
            titleHi = "कक्षा 1-8 भाषा: बुनियादी व्याकरण बिल्डर",
            durationMin = 10,
            questions = listOf(
                QuizQuestion(
                    questionEn = "Identify the pronoun in: 'Raman is happy because he won the junior race.'",
                    questionHi = "'Raman is happy because he won the junior race.' वाक्य में सर्वनाम (Pronoun) पहचानें:",
                    optionsEn = listOf("Raman", "happy", "he", "race"),
                    optionsHi = listOf("Raman", "happy", "he", "race"),
                    correctIndex = 2,
                    explanationEn = "'he' is used in place of 'Raman', making it a pronoun.",
                    explanationHi = "'he' का प्रयोग 'Raman' के स्थान पर किया गया है, जिसके कारण यह सर्वनाम है।"
                )
            )
        )
    )

    val courses = listOf(
        Course(
            id = "jee_math",
            titleEn = "Class 1-5 Maths: Fun with Numbers & Shapes",
            titleHi = "कक्षा 1-5 गणित: संख्या और आकार का आनंद",
            descriptionEn = "Master place values, simple additions, multiplication tables, fractions, and beautiful basic geometric shapes with illustrations.",
            descriptionHi = "चित्रों के साथ स्थानीय मूल्य, साधारण जोड़, गुणन तालिका, भिन्न और सुंदर बुनियादी ज्यामितीय आकारों को अच्छे से समझें।",
            categoryEn = "Junior Mathematics",
            categoryHi = "कनिष्ठ गणित",
            lessonsCount = 1,
            rating = 4.9f,
            imageUrl = "math_theme",
            difficulty = "Easy / Elementary",
            lessons = listOf(
                Lesson(
                    id = "math_l1",
                    titleEn = "Understanding Place Values & Tens",
                    titleHi = "स्थानीय मूल्यों और दहाई को समझना",
                    durationEn = "10 mins",
                    durationHi = "10 मिनट",
                    videoId = "v_math_school_1",
                    notesTitleEn = "Place Values: Ones, Tens, and Hundreds",
                    notesTitleHi = "स्थानीय मान: इकाई, दहाई और सैकड़ा",
                    notesContentEn = """
                        # PLACE VALUE BASICS FOR JUNIORS
                        
                        Every digit in a number has a position or "place value" depending on where it sits:
                        
                        1. **Ones Place (इकाई)**: The rightmost digit. Counts values from 0 to 9.
                        2. **Tens Place (दहाई)**: The second digit from the right. One ten equals 10 ones.
                        3. **Hundreds Place (सैकड़ा)**: The third digit from the right. One hundred equals 10 tens.
                        
                        ## Easy Examples:
                        Look at the number **152**:
                        - **2** is in the **Ones** place (value = 2)
                        - **5** is in the **Tens** place (value = 50)
                        - **1** is in the **Hundreds** place (value = 100)
                        
                        Total = 100 + 50 + 2 = 152!
                    """.trimIndent(),
                    notesContentHi = """
                        # छोटे बच्चों के लिए स्थानीय मान की बुनियादी बातें
                        
                        संख्या में प्रत्येक अंक का अपनी स्थिति के आधार पर एक स्थान या "स्थानीय मान" होता है:
                        
                        1. **इकाई (Ones)**: सबसे दाहिना अंक। यह 0 से 9 तक के मानों को दर्शाता है।
                        2. **दहाई (Tens)**: दाहिने से दूसरा अंक। एक दहाई का मतलब 10 इकाइयाँ होता है।
                        3. **सैकड़ा (Hundreds)**: दाहिने से तीसरा अंक। एक सैकड़े का मतलब 10 दहाइयाँ होता है।
                        
                        ## सरल उदाहरण:
                        संख्या **152** को देखें:
                        - **2** इकाई स्थान पर है (मान = 2)
                        - **5** दहाई स्थान पर है (मान = 50)
                        - **1** सैकड़े के स्थान पर है (मान = 100)
                        
                        कुल = 100 + 50 + 2 = 152!
                    """.trimIndent(),
                    practiceQuestions = listOf(
                        PracticeQuestion(
                            "What is the place value of the digit '7' in the number 374?",
                            "संख्या 374 में अंक '7' का स्थानीय मान क्या है?",
                            "The place value of '7' is 70 because it is in the Tens place.",
                            "संख्या 374 में '7' का स्थानीय मान 70 है क्योंकि यह दहाई के स्थान पर है।"
                        )
                    )
                )
            )
        ),
        Course(
            id = "jee_phys",
            titleEn = "Class 5-8 Science: Water Cycle & Space Science",
            titleHi = "कक्षा 5-8 विज्ञान: जल चक्र और अंतरिक्ष विज्ञान",
            descriptionEn = "Learn about the earth, atmosphere, evaporation, the life-giving water cycle, and planets rotating around the Sun in our Solar System.",
            descriptionHi = "पृथ्वी, वायुमंडल, वाष्पीकरण, जीवनदायी जल चक्र और हमारे सौर मंडल में सूर्य के चारों ओर घूमने वाले ग्रहों के बारे में विस्तार से जानें।",
            categoryEn = "Elementary Science",
            categoryHi = "प्राथमिक विज्ञान",
            lessonsCount = 1,
            rating = 4.8f,
            imageUrl = "phys_theme",
            difficulty = "Medium / Junior",
            lessons = listOf(
                Lesson(
                    id = "phys_l1",
                    titleEn = "The Journey of Rain: Water Cycle",
                    titleHi = "बारिश का सफर: अद्भुत जल चक्र",
                    durationEn = "15 mins",
                    durationHi = "15 मिनट",
                    videoId = "v_phys_school_1",
                    notesTitleEn = "Three Stages: Evaporation, Condensation, Precipitation",
                    notesTitleHi = "तीन चरण: वाष्पीकरण, संघनन, वर्षण",
                    notesContentEn = """
                        # THE AMAZING WATER CYCLE
                        
                        The water on Earth is constantly moving in a loop called the **Water Cycle**.
                        It has three main important steps:
                        
                        1. **Evaporation (वाष्पीकरण)**:
                           - Heat from the Sun warms up water in rivers, lakes, and oceans.
                           - Liquid water turns into water vapor (gas) and rises into the sky.
                           
                        2. **Condensation (संघनन)**:
                           - As water vapor goes high up, it cools down.
                           - Cold air turns the vapor back into tiny water droplets, forming **Clouds**!
                           
                        3. **Precipitation (वर्षण)**:
                           - When clouds become too heavy with water droplets, they fall back to ground as **Rain**, **Snow**, or **Hail**.
                           
                        This water flows back into rivers and oceans, ready to start the cycle again!
                    """.trimIndent(),
                    notesContentHi = """
                        # अद्भुत जल चक्र
                        
                        पृथ्वी पर पानी लगातार एक चक्र में चलता रहता है जिसे **जल चक्र (Water Cycle)** कहा जाता है।
                        इसके तीन मुख्य महत्वपूर्ण चरण हैं:
                        
                        1. **वाष्पीकरण (Evaporation)**:
                           - सूर्य की गर्मी नदियों, झीलों और महासागरों के पानी को गर्म करती है।
                           - सरल भाषा में कहें तो तरल पानी वाष्प (गैस) में बदल जाता है और आकाश में ऊपर उठ जाता है।
                           
                        2. **संघनन (Condensation)**:
                           - जैसे-जैसे जल वाष्प आकाश में ऊपर जाती है, वह ठंडी हो जाती है।
                           - ठंडी हवा वाष्प को फिर से पानी की छोटी बूंदों में बदल देती है, जिससे **बादल** बनते हैं!
                           
                        3. **वर्षण (Precipitation)**:
                           - जब बादलों में पानी की बूंदें बहुत भारी हो जाती हैं, तो वे **बारिश**, **बर्फ** या **ओले** के रूप में वापस जमीन पर गिरती हैं।
                     """.trimIndent(),
                    practiceQuestions = listOf(
                        PracticeQuestion(
                            "What turns liquid water into gas vapor during the water cycle?",
                            "जल चक्र के दौरान तरल पानी को gas वाष्प में कौन बदलता है?",
                            "The heat from the Sun warms the liquid water and turns it into gas vapor (Evaporation).",
                            "सूर्य की गर्मी तरल पानी को गर्म करती है और इसे गैस वाष्प में बदल देती है (वाष्पीकरण)।"
                        )
                    )
                )
            )
        ),
        Course(
            id = "jee_chem",
            titleEn = "Class 1-8 Languages: English & Hindi Grammar",
            titleHi = "कक्षा 1-8 भाषाएँ: अंग्रेजी और हिंदी व्याकरण",
            descriptionEn = "Master parts of speech including Nouns, Pronouns, Verbs, Singular/Plural, and simple Hindi rules (संज्ञा, सर्वनाम और क्रिया)।",
            descriptionHi = "संज्ञा, सर्वनाम, क्रिया, एकवचन/बहुवचन और बुनियादी व्याकरण नियमों (Noun, Pronoun, Verb) पर मजेदार तरीके से पकड़ बनाएं।",
            categoryEn = "Grammar & Languages",
            categoryHi = "व्याकरण और भाषाएं",
            lessonsCount = 1,
            rating = 4.7f,
            imageUrl = "chem_theme",
            difficulty = "Easy / Medium",
            lessons = listOf(
                Lesson(
                    id = "chem_l1",
                    titleEn = "Noun & Pronoun Basics (संज्ञा और सर्वनाम)",
                    titleHi = "बुनियादी संज्ञा और सर्वनाम की पहचान",
                    durationEn = "15 mins",
                    durationHi = "15 मिनट",
                    videoId = "v_chem_school_1",
                    notesTitleEn = "Nouns as Naming Words & Pronouns as Substitutes",
                    notesTitleHi = "नाम वाले शब्द संज्ञा और सर्वनाम का उचित उपयोग",
                    notesContentEn = """
                        # PARTS OF SPEECH BASICS
                        
                        Let's master the foundation of all sentences!
                        
                        ## 1. What is a Noun (संज्ञा)?
                        A Noun is the name of a **person**, **place**, **animal**, or **thing**.
                        - **Examples**:
                          - Person: Raman, Teacher
                          - Place: Delhi, School
                          - Animal: Cat, Lion
                          - Thing: Pen, Table, Book
                        
                        ## 2. What is a Pronoun (सर्वनाम)?
                        A Pronoun is a word used **in place of a Noun** to avoid repeating the same noun.
                        - **Examples**:
                          - Instead of repeating "Raman is clean. Raman is smart." 
                          - We say: "Raman is clean. **He** is smart."
                          - **Common Pronouns**: He, She, It, They, We, I, You.
                    """.trimIndent(),
                    notesContentHi = """
                        # व्याकरण की बुनियादी बातें
                        
                        आइए वाक्यों की नींव को मजबूत करें!
                        
                        ## 1. संज्ञा (Noun) क्या है?
                        किसी व्यक्ति, स्थान, पशु या वस्तु के नाम को संज्ञा कहा जाता है।
                        - **उदाहरण**:
                          - व्यक्ति: राहुल, शिक्षक
                          - स्थान: दिल्ली, स्कूल
                          - पशु: बिल्ली, शेर
                          - वस्तु: पेन, किताब
                        
                        ## 2. सर्वनाम (Pronoun) क्या है?
                        संज्ञा के स्थान पर प्रयुक्त होने वाले शब्दों को सर्वनाम कहते हैं ताकि बार-बार एक ही संज्ञा को दोहराना न पड़े।
                        - **उदाहरण**:
                          - "अमित यहाँ है। अमित पढ़ रहा है।" के बजाय 
                          - हम कहते हैं: "अमित यहाँ है। **वह** पढ़ रहा है।"
                          - **सामान्य सर्वनाम**: वह, वे, मैं, तुम, हम, यह।
                    """.trimIndent(),
                    practiceQuestions = listOf(
                        PracticeQuestion(
                            "Identify the noun and pronoun in: 'The dog likes its ball because it is red.'",
                            "'The dog likes its ball because it is red.' में संज्ञा और सर्वनाम पहचानें:",
                            "Noun is 'dog' & 'ball'. Pronouns are 'its' & 'it'.",
                            "संज्ञा 'dog' और 'ball' हैं। सर्वनाम 'its' और 'it' हैं।"
                        )
                    )
                )
            )
        )
    )
}
