package com.example.model

data class ShopQuizQuestion(
    val categoryId: String,
    val categoryLabel: String,
    val prompt: String,
    val choices: List<String>,
    val correctIndex: Int,
    val formulaBreakdown: String
)

object TranslatedQuizBank {

    fun categoriesFor(langCode: String): List<Pair<String, String>> = when (langCode) {
        "es" -> listOf("all" to "Todos", "framing" to "Estructura", "concrete" to "Concreto", "stairs" to "Escaleras y Código", "roofing" to "Techos", "electrical" to "Electricidad", "tape" to "Cinta Métrica", "mep" to "Plomería / MEP")
        "fr" -> listOf("all" to "Tous", "framing" to "Charpente", "concrete" to "Béton", "stairs" to "Escaliers & Code", "roofing" to "Toiture", "electrical" to "Électricité", "tape" to "Calcul Mètre", "mep" to "Plomberie / MEP")
        "de" -> listOf("all" to "Alle", "framing" to "Holzbau", "concrete" to "Beton", "stairs" to "Treppen & Norm", "roofing" to "Dachbau", "electrical" to "Elektro", "tape" to "Maßband", "mep" to "Sanitär / TGA")
        "pt" -> listOf("all" to "Todos", "framing" to "Estrutura", "concrete" to "Concreto", "stairs" to "Escadas e Código", "roofing" to "Telhado", "electrical" to "Elétrica", "tape" to "Trena", "mep" to "Hidráulica")
        "vi" -> listOf("all" to "Tất Cả", "framing" to "Khung Gỗ", "concrete" to "Bê Tông", "stairs" to "Cầu Thang", "roofing" to "Mái Nhà", "electrical" to "Điện", "tape" to "Toán Thước", "mep" to "Cấp Thoát Nước")
        "zh" -> listOf("all" to "全部工种", "framing" to "木结构", "concrete" to "混凝土", "stairs" to "楼梯规范", "roofing" to "屋面工程", "electrical" to "电气", "tape" to "卷尺算术", "mep" to "水暖管道")
        "tl" -> listOf("all" to "Lahat", "framing" to "Framing", "concrete" to "Konkreto", "stairs" to "Hagdan at Code", "roofing" to "Bubong", "electrical" to "Kuryente", "tape" to "Tape Math", "mep" to "Tubero / MEP")
        "pl" -> listOf("all" to "Wszystkie", "framing" to "Ciesielka", "concrete" to "Beton", "stairs" to "Schody i Normy", "roofing" to "Dach", "electrical" to "Elektryka", "tape" to "Miara", "mep" to "Hydraulika")
        "it" -> listOf("all" to "Tutti", "framing" to "Carpenteria", "concrete" to "Calcestruzzo", "stairs" to "Scale e Norme", "roofing" to "Tetti", "electrical" to "Elettrico", "tape" to "Frazioni Metro", "mep" to "Idraulica")
        "ja" -> listOf("all" to "全職種", "framing" to "木工・軸組", "concrete" to "コンクリート", "stairs" to "階段・基準", "roofing" to "屋根", "electrical" to "電気", "tape" to "尺・分数計算", "mep" to "配管設備")
        else -> listOf("all" to "All Trades", "framing" to "Framing", "concrete" to "Concrete", "stairs" to "Stairs & Code", "roofing" to "Roofing", "electrical" to "Electrical", "tape" to "Tape Math", "mep" to "MEP / Plumbing")
    }

    fun questionsFor(langCode: String): List<ShopQuizQuestion> {
        val cats = categoriesFor(langCode).toMap()
        return when (langCode) {
            "es" -> listOf(
                ShopQuizQuestion(
                    "framing", cats["framing"]!!,
                    "Para escuadrar una esquina de 12' × 16' con la regla 3-4-5, ¿cuánto debe medir la diagonal?",
                    listOf("18 ft", "20 ft", "21 ft 4 in", "24 ft"), 1,
                    "Teorema de Pitágoras: √(12² + 16²) = √(144 + 256) = √400 = 20'-0\". Porque 12-16-20 es 4×(3-4-5)."
                ),
                ShopQuizQuestion(
                    "concrete", cats["concrete"]!!,
                    "¿Cuántas yardas cúbicas de concreto necesita una losa de 20' × 20' × 4\" (sin desperdicio)?",
                    listOf("4.94 cu yd", "6.25 cu yd", "3.70 cu yd", "8.10 cu yd"), 0,
                    "Espesor = 4\" ÷ 12 = 0.3333 ft.\nVolumen = 20 × 20 × 0.3333 = 133.33 cu ft ÷ 27 = 4.94 cu yd (+10% → ~5.5 cu yd)."
                ),
                ShopQuizQuestion(
                    "stairs", cats["stairs"]!!,
                    "Según el código residencial IRC, ¿cuál es la altura MÁXIMA permitida para una contrahuella?",
                    listOf("7 1/4\"", "7 3/4\"", "8 1/4\"", "6 3/4\""), 1,
                    "IRC R311.7.5.1 limita la contrahuella residencial a 7-3/4\" (196 mm) máx., y R311.7.5.2 exige huella mínima de 10\"."
                ),
                ShopQuizQuestion(
                    "roofing", cats["roofing"]!!,
                    "Un techo a dos aguas tiene pendiente 6/12 sobre un garaje de 24' de ancho (12' de medio claro). ¿Cuál es la altura total hasta la cumbrera?",
                    listOf("4 ft", "6 ft", "8 ft", "12 ft"), 1,
                    "Pendiente 6/12 = 6 pulgadas de subida por cada 12\" (1 ft) horizontal.\n12 ft × 6\" = 72\" = 6 ft verticales."
                ),
                ShopQuizQuestion(
                    "electrical", cats["electrical"]!!,
                    "Al doblar un offset de 30° en tubería EMT de 3/4\" para librar una viga de 4\", ¿qué separación va entre marcas?",
                    listOf("6\"", "8\"", "10\"", "12\""), 1,
                    "Multiplicador 30° = 2.00 (1 / sin 30°).\nDistancia = 4\" × 2.00 = 8\" entre centros (más encogimiento de 1/4\" por pulgada)."
                ),
                ShopQuizQuestion(
                    "tape", cats["tape"]!!,
                    "¿Cuánto es 14' 7 3/8\" menos 5' 9 7/8\" en cinta métrica de 1/16\"?",
                    listOf("8' 9 1/2\"", "8' 10 1/2\"", "9' 2 1/2\"", "8' 8 3/4\""), 0,
                    "Presta 1 ft (12\"): 13' 19-3/8\" − 5' 9-7/8\" = 8' 9-4/8\" = 8' 9-1/2\"."
                ),
                ShopQuizQuestion(
                    "framing", cats["framing"]!!,
                    "¿Cuántos postes (studs) a 16\" OC estimas para un muro recto de 24 ft (sin soleras ni esquinas)?",
                    listOf("16 postes", "19 postes", "24 postes", "12 postes"), 1,
                    "24 × 12 = 288\" ÷ 16\" = 18 espacios + 1 poste de arranque = 19 postes base."
                ),
                ShopQuizQuestion(
                    "mep", cats["mep"]!!,
                    "¿Cuál es la pendiente mínima estándar por pie lineal para una línea de drenaje DWV de 2\"?",
                    listOf("1/16\" / ft", "1/4\" / ft", "1/2\" / ft", "1\" / ft"), 1,
                    "Tuberías de 2-1/2\" o menores requieren 1/4\" de caída por pie (~2%) para buen arrastre de sólidos."
                )
            )
            "fr" -> listOf(
                ShopQuizQuestion(
                    "framing", cats["framing"]!!,
                    "Pour mettre d'équerre un angle 12' × 16' avec la règle 3-4-5, quelle diagonale devez-vous lire ?",
                    listOf("18 ft", "20 ft", "21 ft 4 in", "24 ft"), 1,
                    "Théorème de Pythagore : √(12² + 16²) = √400 = 20'-0\". 12-16-20 est 4×(3-4-5)."
                ),
                ShopQuizQuestion(
                    "concrete", cats["concrete"]!!,
                    "Combien de verges cubes (cu yd) de béton faut-il pour une dalle de 20' × 20' × 4\" (hors perte) ?",
                    listOf("4.94 cu yd", "6.25 cu yd", "3.70 cu yd", "8.10 cu yd"), 0,
                    "Épaisseur = 4\" ÷ 12 = 0.3333 ft → 20 × 20 × 0.3333 = 133.33 cu ft ÷ 27 = 4.94 cu yd."
                ),
                ShopQuizQuestion(
                    "stairs", cats["stairs"]!!,
                    "Selon le code IRC résidentiel, quelle est la hauteur MAXIMALE autorisée d'une contremarche ?",
                    listOf("7 1/4\"", "7 3/4\"", "8 1/4\"", "6 3/4\""), 1,
                    "IRC R311.7.5.1 limite les contremarches à 7-3/4\" (196 mm) max et R311.7.5.2 impose 10\" de giron minimum."
                ),
                ShopQuizQuestion(
                    "roofing", cats["roofing"]!!,
                    "Un toit à deux versants a une pente 6/12 sur un garage de 24' (demi-portée 12'). Quelle est la flèche verticale ?",
                    listOf("4 ft", "6 ft", "8 ft", "12 ft"), 1,
                    "Pente 6/12 = 6 pouces par pied horizontal → 12 ft × 6\" = 72\" = 6 ft de hauteur."
                ),
                ShopQuizQuestion(
                    "electrical", cats["electrical"]!!,
                    "Pour un décalage à 30° sur tube EMT 3/4\" franchissant une poutre de 4\", quel écart entre repères ?",
                    listOf("6\"", "8\"", "10\"", "12\""), 1,
                    "Multiplicateur à 30° = 2.00 → 4\" × 2.00 = 8\" d'axe en axe."
                ),
                ShopQuizQuestion(
                    "tape", cats["tape"]!!,
                    "Combien font 14' 7 3/8\" moins 5' 9 7/8\" au mètre en 1/16\" ?",
                    listOf("8' 9 1/2\"", "8' 10 1/2\"", "9' 2 1/2\"", "8' 8 3/4\""), 0,
                    "Empruntez 1 pi (12\") : 13' 19-3/8\" − 5' 9-7/8\" = 8' 9-1/2\"."
                ),
                ShopQuizQuestion(
                    "framing", cats["framing"]!!,
                    "Combien de montants à 16\" OC faut-il pour un mur droit de 24 pi (hors lisses et angles) ?",
                    listOf("16 montants", "19 montants", "24 montants", "12 montants"), 1,
                    "24 × 12 = 288\" ÷ 16\" = 18 intervalles + 1 montant de départ = 19 montants."
                ),
                ShopQuizQuestion(
                    "mep", cats["mep"]!!,
                    "Quelle est la pente minimale par pied pour une évacuation EU 2\" ?",
                    listOf("1/16\" / ft", "1/4\" / ft", "1/2\" / ft", "1\" / ft"), 1,
                    "Les conduites ≤ 2-1/2\" exigent 1/4\" par pied (~2 %) pour évacuer proprement les solides."
                )
            )
            "de" -> listOf(
                ShopQuizQuestion(
                    "framing", cats["framing"]!!,
                    "Wie lang muss die Diagonale beim Einmessen einer 12' × 16' Ecke nach der 3-4-5-Regel sein?",
                    listOf("18 ft", "20 ft", "21 ft 4 in", "24 ft"), 1,
                    "Satz des Pythagoras: √(12² + 16²) = √400 = 20'-0\". 12-16-20 entspricht 4×(3-4-5)."
                ),
                ShopQuizQuestion(
                    "concrete", cats["concrete"]!!,
                    "Wie viele Cubic Yards Beton benötigt eine 20' × 20' × 4\" Platte (ohne Verschnitt)?",
                    listOf("4.94 cu yd", "6.25 cu yd", "3.70 cu yd", "8.10 cu yd"), 0,
                    "Dicke = 4\" ÷ 12 = 0.3333 ft → 20 × 20 × 0.3333 = 133.33 cu ft ÷ 27 = 4.94 cu yd."
                ),
                ShopQuizQuestion(
                    "stairs", cats["stairs"]!!,
                    "Wie hoch darf die maximale Steigung einer Wohnhaustreppe laut IRC-Norm sein?",
                    listOf("7 1/4\"", "7 3/4\"", "8 1/4\"", "6 3/4\""), 1,
                    "IRC R311.7.5.1 begrenzt die Steigung auf max. 7-3/4\" (196 mm); R311.7.5.2 fordert min. 10\" Auftritt."
                ),
                ShopQuizQuestion(
                    "roofing", cats["roofing"]!!,
                    "Ein Satteldach hat Neigung 6/12 bei 24' Gebäudebreite (12' halbe Spannweite). Wie hoch ist der First?",
                    listOf("4 ft", "6 ft", "8 ft", "12 ft"), 1,
                    "6/12 bedeutet 6 Zoll Steigung je Fuß Laufweite → 12 × 6\" = 72\" = 6 ft."
                ),
                ShopQuizQuestion(
                    "electrical", cats["electrical"]!!,
                    "Sie biegen eine 30°-Kröpfung in 3/4\" EMT um einen 4\"-Träger. Welcher Markenabstand gilt?",
                    listOf("6\"", "8\"", "10\"", "12\""), 1,
                    "30°-Multiplikator = 2.00 → 4\" × 2.00 = 8\" Mittenabstand."
                ),
                ShopQuizQuestion(
                    "tape", cats["tape"]!!,
                    "Was ergibt 14' 7 3/8\" minus 5' 9 7/8\" auf einem Zollmaßband?",
                    listOf("8' 9 1/2\"", "8' 10 1/2\"", "9' 2 1/2\"", "8' 8 3/4\""), 0,
                    "1 Fuß (12\") entleihen: 13' 19-3/8\" − 5' 9-7/8\" = 8' 9-1/2\"."
                ),
                ShopQuizQuestion(
                    "framing", cats["framing"]!!,
                    "Wie viele Ständer im Abstand 16\" OC braucht eine gerade 24'-Wand (ohne Rähm/Ecken)?",
                    listOf("16 Stück", "19 Stück", "24 Stück", "12 Stück"), 1,
                    "24 × 12 = 288\" ÷ 16\" = 18 Felder + 1 Anfangsständer = 19 Ständer."
                ),
                ShopQuizQuestion(
                    "mep", cats["mep"]!!,
                    "Welches Mindestgefälle pro Fuß gilt für eine 2\"-Abwasserleitung (DWV)?",
                    listOf("1/16\" / ft", "1/4\" / ft", "1/2\" / ft", "1\" / ft"), 1,
                    "Rohre ≤ 2-1/2\" benötigen 1/4\" Gefälle je Fuß (~2%) für sicheren Abfluss."
                )
            )
            "pt" -> listOf(
                ShopQuizQuestion(
                    "framing", cats["framing"]!!,
                    "Para esquadrejar um canto de 12' × 16' com a regra 3-4-5, qual deve ser a diagonal?",
                    listOf("18 ft", "20 ft", "21 ft 4 in", "24 ft"), 1,
                    "Teorema de Pitágoras: √(12² + 16²) = √400 = 20'-0\". 12-16-20 é 4×(3-4-5)!"
                ),
                ShopQuizQuestion(
                    "concrete", cats["concrete"]!!,
                    "Quantas jardas cúbicas de concreto exige uma laje de 20' × 20' × 4\" (sem perda)?",
                    listOf("4.94 cu yd", "6.25 cu yd", "3.70 cu yd", "8.10 cu yd"), 0,
                    "Espessura = 4\" ÷ 12 = 0.3333 ft → 20 × 20 × 0.3333 = 133.33 cu ft ÷ 27 = 4.94 cu yd."
                ),
                ShopQuizQuestion(
                    "stairs", cats["stairs"]!!,
                    "Pelo código residencial IRC, qual é a altura MÁXIMA do espelho de degrau?",
                    listOf("7 1/4\"", "7 3/4\"", "8 1/4\"", "6 3/4\""), 1,
                    "IRC R311.7.5.1 limita espelhos a 7-3/4\" (196 mm) e R311.7.5.2 exige piso mínimo de 10\"."
                ),
                ShopQuizQuestion(
                    "roofing", cats["roofing"]!!,
                    "Um telhado duas águas tem caimento 6/12 numa garagem de 24' (meio vão 12'). Qual a altura da cumeeira?",
                    listOf("4 ft", "6 ft", "8 ft", "12 ft"), 1,
                    "Caimento 6/12 = 6 polegadas por pé horizontal → 12 ft × 6\" = 72\" = 6 ft."
                ),
                ShopQuizQuestion(
                    "electrical", cats["electrical"]!!,
                    "Dobrar um desvio (offset) de 30° em eletroduto EMT 3/4\" de 4\" pede qual distância entre marcas?",
                    listOf("6\"", "8\"", "10\"", "12\""), 1,
                    "Multiplicador 30° = 2.00 → 4\" × 2.00 = 8\" centro a centro."
                ),
                ShopQuizQuestion(
                    "tape", cats["tape"]!!,
                    "Quanto dá 14' 7 3/8\" menos 5' 9 7/8\" na trena de 1/16\"?",
                    listOf("8' 9 1/2\"", "8' 10 1/2\"", "9' 2 1/2\"", "8' 8 3/4\""), 0,
                    "Empreste 1 pé (12\"): 13' 19-3/8\" − 5' 9-7/8\" = 8' 9-1/2\"."
                ),
                ShopQuizQuestion(
                    "framing", cats["framing"]!!,
                    "Quantos montantes (studs) a 16\" OC vão numa parede reta de 24 ft?",
                    listOf("16 peças", "19 peças", "24 peças", "12 peças"), 1,
                    "24 × 12 = 288\" ÷ 16\" = 18 vãos + 1 inicial = 19 montantes."
                ),
                ShopQuizQuestion(
                    "mep", cats["mep"]!!,
                    "Qual a declividade mínima padrão por pé para tubulação de esgoto 2\"?",
                    listOf("1/16\" / ft", "1/4\" / ft", "1/2\" / ft", "1\" / ft"), 1,
                    "Tubos ≤ 2-1/2\" exigem queda de 1/4\" por pé (~2%) para escoar sólidos corretamente."
                )
            )
            "vi" -> listOf(
                ShopQuizQuestion(
                    "framing", cats["framing"]!!,
                    "Để lấy góc vuông 12' × 16' bằng quy tắc 3-4-5, đường chéo đo được phải là bao nhiêu?",
                    listOf("18 ft", "20 ft", "21 ft 4 in", "24 ft"), 1,
                    "Định lý Pytago: √(12² + 16²) = √400 = 20'-0\". Vì 12-16-20 bằng 4×(3-4-5)!"
                ),
                ShopQuizQuestion(
                    "concrete", cats["concrete"]!!,
                    "Một sàn 20' × 20' dày 4\" cần bao nhiêu khối bê tông (cu yd) trước khi cộng hao hụt?",
                    listOf("4.94 cu yd", "6.25 cu yd", "3.70 cu yd", "8.10 cu yd"), 0,
                    "Độ dày = 4\" ÷ 12 = 0.3333 ft → 20 × 20 × 0.3333 = 133.33 cu ft ÷ 27 = 4.94 cu yd."
                ),
                ShopQuizQuestion(
                    "stairs", cats["stairs"]!!,
                    "Theo chuẩn nhà ở IRC, chiều cao cổ bậc thang TỐI ĐA cho phép là bao nhiêu?",
                    listOf("7 1/4\"", "7 3/4\"", "8 1/4\"", "6 3/4\""), 1,
                    "IRC R311.7.5.1 giới hạn cổ bậc tối đa 7-3/4\" (196 mm) và R311.7.5.2 quy định mặt bậc tối thiểu 10\"."
                ),
                ShopQuizQuestion(
                    "roofing", cats["roofing"]!!,
                    "Mái dốc 6/12 trên nhà rộng 24' (nửa khẩu độ 12'). Chiều cao từ đà lên nóc là bao nhiêu?",
                    listOf("4 ft", "6 ft", "8 ft", "12 ft"), 1,
                    "Độ dốc 6/12 nghĩa là cao 6 inch cho mỗi 1 ft ngang → 12 ft × 6\" = 72\" = 6 ft."
                ),
                ShopQuizQuestion(
                    "electrical", cats["electrical"]!!,
                    "Uốn ống EMT 3/4\" góc 30° vượt dầm 4\", khoảng cách giữa hai dấu uốn là bao nhiêu?",
                    listOf("6\"", "8\"", "10\"", "12\""), 1,
                    "Hệ số nhân 30° = 2.00 → 4\" × 2.00 = 8\" tâm đến tâm."
                ),
                ShopQuizQuestion(
                    "tape", cats["tape"]!!,
                    "14' 7 3/8\" trừ đi 5' 9 7/8\" trên thước dây hệ inch bằng bao nhiêu?",
                    listOf("8' 9 1/2\"", "8' 10 1/2\"", "9' 2 1/2\"", "8' 8 3/4\""), 0,
                    "Mượn 1 ft (12\"): 13' 19-3/8\" − 5' 9-7/8\" = 8' 9-1/2\"."
                ),
                ShopQuizQuestion(
                    "framing", cats["framing"]!!,
                    "Vách thẳng dài 24 ft chia tim cột 16\" OC cần ước tính bao nhiêu thanh đứng?",
                    listOf("16 thanh", "19 thanh", "24 thanh", "12 thanh"), 1,
                    "24 × 12 = 288\" ÷ 16\" = 18 khoảng + 1 thanh đầu = 19 thanh."
                ),
                ShopQuizQuestion(
                    "mep", cats["mep"]!!,
                    "Độ dốc tối thiểu chuẩn cho ống thoát nước thải 2\" là bao nhiêu mỗi foot?",
                    listOf("1/16\" / ft", "1/4\" / ft", "1/2\" / ft", "1\" / ft"), 1,
                    "Ống từ 2-1/2\" trở xuống cần dốc tối thiểu 1/4\" mỗi foot (~2%) để trôi sạch chất thải."
                )
            )
            "zh" -> listOf(
                ShopQuizQuestion(
                    "framing", cats["framing"]!!,
                    "用 3-4-5 勾股法找直 12' × 16' 墙角或露台角时，对角线长度必须是多少？",
                    listOf("18 ft", "20 ft", "21 ft 4 in", "24 ft"), 1,
                    "勾股定理：√(12² + 16²) = √400 = 20'-0\"，即 4×(3-4-5)。"
                ),
                ShopQuizQuestion(
                    "concrete", cats["concrete"]!!,
                    "一块 20' × 20' × 4\" 的混凝土楼板（未含损耗）需要多少立方码混凝土？",
                    listOf("4.94 cu yd", "6.25 cu yd", "3.70 cu yd", "8.10 cu yd"), 0,
                    "厚度 = 4\" ÷ 12 = 0.3333 ft → 体积 = 20 × 20 × 0.3333 = 133.33 立方英尺 ÷ 27 = 4.94 立方码。"
                ),
                ShopQuizQuestion(
                    "stairs", cats["stairs"]!!,
                    "根据 IRC 住宅楼梯规范，允许的最大踢面高度（Riser）是多少？",
                    listOf("7 1/4\"", "7 3/4\"", "8 1/4\"", "6 3/4\""), 1,
                    "IRC R311.7.5.1 规定住宅踢面最大 7-3/4\" (196 mm)，R311.7.5.2 规定踏步最小深度 10\"。"
                ),
                ShopQuizQuestion(
                    "roofing", cats["roofing"]!!,
                    "24' 宽车库的双坡屋顶坡度为 6/12（半跨 12'），从顶梁到屋脊的垂直升高是多少？",
                    listOf("4 ft", "6 ft", "8 ft", "12 ft"), 1,
                    "6/12 坡度即每 1 英尺水平升 6 英寸 → 12 ft × 6\" = 72\" = 6 ft。"
                ),
                ShopQuizQuestion(
                    "electrical", cats["electrical"]!!,
                    "用 3/4\" EMT 金属线管弯 30° 避让 4\" 梁时，两个弯折标记间距是多少？",
                    listOf("6\"", "8\"", "10\"", "12\""), 1,
                    "30° 偏移倍数为 2.00 → 4\" × 2.00 = 8\" 中心距。"
                ),
                ShopQuizQuestion(
                    "tape", cats["tape"]!!,
                    "在 1/16\" 刻度卷尺上，14' 7 3/8\" 减去 5' 9 7/8\" 等于多少？",
                    listOf("8' 9 1/2\"", "8' 10 1/2\"", "9' 2 1/2\"", "8' 8 3/4\""), 0,
                    "借 1 英尺（12\"）：13' 19-3/8\" − 5' 9-7/8\" = 8' 9-1/2\"。"
                ),
                ShopQuizQuestion(
                    "framing", cats["framing"]!!,
                    "一段 24 英尺直墙按 16\" OC 排布立柱（不含顶底板与角柱）估算需要多少根立柱？",
                    listOf("16 根", "19 根", "24 根", "12 根"), 1,
                    "24 × 12 = 288\" ÷ 16\" = 18 跨 + 1 根起始柱 = 19 根。"
                ),
                ShopQuizQuestion(
                    "mep", cats["mep"]!!,
                    "2 英寸住宅排水管 (DWV) 每英尺的最小标准坡度是多少？",
                    listOf("1/16\" / ft", "1/4\" / ft", "1/2\" / ft", "1\" / ft"), 1,
                    "2-1/2\" 及以下管径要求每英尺降 1/4\"（约 2% 坡度），确保顺畅排污。"
                )
            )
            "tl" -> listOf(
                ShopQuizQuestion(
                    "framing", cats["framing"]!!,
                    "Para gawing eksaktong 90° ang 12' × 16' na sulok gamit ang 3-4-5 rule, ano ang dapat sukat ng diagonal?",
                    listOf("18 ft", "20 ft", "21 ft 4 in", "24 ft"), 1,
                    "Pythagorean Theorem: √(12² + 16²) = √400 = 20'-0\". 4×(3-4-5)!"
                ),
                ShopQuizQuestion(
                    "concrete", cats["concrete"]!!,
                    "Ilang cubic yards ng konkreto ang kailangan sa 20' × 20' × 4\" slab (wala pang waste)?",
                    listOf("4.94 cu yd", "6.25 cu yd", "3.70 cu yd", "8.10 cu yd"), 0,
                    "Kapal = 4\" ÷ 12 = 0.3333 ft → 20 × 20 × 0.3333 = 133.33 cu ft ÷ 27 = 4.94 cu yd."
                ),
                ShopQuizQuestion(
                    "stairs", cats["stairs"]!!,
                    "Sa IRC residential stair code, ano ang PINAKAMATAAS na pinapayagang riser height?",
                    listOf("7 1/4\"", "7 3/4\"", "8 1/4\"", "6 3/4\""), 1,
                    "Nililimitahan ng IRC R311.7.5.1 ang riser sa 7-3/4\" max at ng R311.7.5.2 ang tread depth sa 10\" min."
                ),
                ShopQuizQuestion(
                    "roofing", cats["roofing"]!!,
                    "May 6/12 pitch ang bubong sa 24' lapad na garahe (12' half-span). Ano ang total vertical rise?",
                    listOf("4 ft", "6 ft", "8 ft", "12 ft"), 1,
                    "6/12 pitch = 6\" taas kada 12\" run → 12 ft × 6\" = 72\" = 6 ft."
                ),
                ShopQuizQuestion(
                    "electrical", cats["electrical"]!!,
                    "Magbe-bend ka ng 30° offset sa 3/4\" EMT para lampasan ang 4\" beam. Ano ang pagitan ng dalawang marka?",
                    listOf("6\"", "8\"", "10\"", "12\""), 1,
                    "30° multiplier = 2.00 → 4\" × 2.00 = 8\" center-to-center."
                ),
                ShopQuizQuestion(
                    "tape", cats["tape"]!!,
                    "Ano ang sagot sa 14' 7 3/8\" minus 5' 9 7/8\" sa 1/16\" tape measure?",
                    listOf("8' 9 1/2\"", "8' 10 1/2\"", "9' 2 1/2\"", "8' 8 3/4\""), 0,
                    "Manghiram ng 1 ft (12\"): 13' 19-3/8\" − 5' 9-7/8\" = 8' 9-1/2\"."
                ),
                ShopQuizQuestion(
                    "framing", cats["framing"]!!,
                    "Ilang 16\" OC studs ang tantya sa 24 ft tuwid na pader (bago ang plates at corners)?",
                    listOf("16 studs", "19 studs", "24 studs", "12 studs"), 1,
                    "24 × 12 = 288\" ÷ 16\" = 18 spaces + 1 starter stud = 19 studs."
                ),
                ShopQuizQuestion(
                    "mep", cats["mep"]!!,
                    "Ano ang minimum standard slope bawat foot para sa 2\" residential drain (DWV) pipe?",
                    listOf("1/16\" / ft", "1/4\" / ft", "1/2\" / ft", "1\" / ft"), 1,
                    "Ang 2-1/2\" o mas maliit na tubo ay nangangailangan ng 1/4\" hulog bawat foot (~2% grade)."
                )
            )
            "pl" -> listOf(
                ShopQuizQuestion(
                    "framing", cats["framing"]!!,
                    "Aby wyznaczyć kąt prosty 12' × 16' metodą 3-4-5, ile powinna wynosić przekątna?",
                    listOf("18 ft", "20 ft", "21 ft 4 in", "24 ft"), 1,
                    "Twierdzenie Pitagorasa: √(12² + 16²) = √400 = 20'-0\". 12-16-20 to 4×(3-4-5)!"
                ),
                ShopQuizQuestion(
                    "concrete", cats["concrete"]!!,
                    "Ile jardów sześciennych betonu potrzeba na płytę 20' × 20' × 4\" (bez naddatku)?",
                    listOf("4.94 cu yd", "6.25 cu yd", "3.70 cu yd", "8.10 cu yd"), 0,
                    "Grubość = 4\" ÷ 12 = 0.3333 ft → 20 × 20 × 0.3333 = 133.33 cu ft ÷ 27 = 4.94 cu yd."
                ),
                ShopQuizQuestion(
                    "stairs", cats["stairs"]!!,
                    "Jaka jest MAKSYMALNA dopuszczalna wysokość stopnia wg normy mieszkaniowej IRC?",
                    listOf("7 1/4\"", "7 3/4\"", "8 1/4\"", "6 3/4\""), 1,
                    "IRC R311.7.5.1 ogranicza wysokość podstopnicy do 7-3/4\" (196 mm), a R311.7.5.2 wymaga min. 10\" głębokości."
                ),
                ShopQuizQuestion(
                    "roofing", cats["roofing"]!!,
                    "Dach dwuspadowy ma spadek 6/12 przy szerokości 24' (połowa 12'). Ile wynosi wysokość kalenicy?",
                    listOf("4 ft", "6 ft", "8 ft", "12 ft"), 1,
                    "Nachylenie 6/12 oznacza 6 cali na każdą stopę rzutu → 12 × 6\" = 72\" = 6 ft."
                ),
                ShopQuizQuestion(
                    "electrical", cats["electrical"]!!,
                    "Gięcie odsadzki 30° w rurce 3/4\" EMT na belkę 4\" — jaki odstęp między znakami?",
                    listOf("6\"", "8\"", "10\"", "12\""), 1,
                    "Mnożnik dla 30° = 2.00 → 4\" × 2.00 = 8\" między osiami gięcia."
                ),
                ShopQuizQuestion(
                    "tape", cats["tape"]!!,
                    "Ile to 14' 7 3/8\" minus 5' 9 7/8\" na miarce calowej?",
                    listOf("8' 9 1/2\"", "8' 10 1/2\"", "9' 2 1/2\"", "8' 8 3/4\""), 0,
                    "Pożycz 1 stopę (12\"): 13' 19-3/8\" − 5' 9-7/8\" = 8' 9-1/2\"."
                ),
                ShopQuizQuestion(
                    "framing", cats["framing"]!!,
                    "Ile słupków co 16\" OC potrzeba na prostą ścianę 24 ft (bez oczepów i narożników)?",
                    listOf("16 słupków", "19 słupków", "24 słupki", "12 słupków"), 1,
                    "24 × 12 = 288\" ÷ 16\" = 18 pól + 1 słupek startowy = 19 słupków."
                ),
                ShopQuizQuestion(
                    "mep", cats["mep"]!!,
                    "Jaki jest minimalny standardowy spadek na stopę dla rury kanalizacyjnej 2\"?",
                    listOf("1/16\" / ft", "1/4\" / ft", "1/2\" / ft", "1\" / ft"), 1,
                    "Rury 2-1/2\" i mniejsze wymagają spadku 1/4\" na stopę (~2%), by zapewnić spłukiwanie."
                )
            )
            "it" -> listOf(
                ShopQuizQuestion(
                    "framing", cats["framing"]!!,
                    "Per mettere in squadra un angolo 12' × 16' con la regola 3-4-5, quanto deve misurare la diagonale?",
                    listOf("18 ft", "20 ft", "21 ft 4 in", "24 ft"), 1,
                    "Teorema di Pitagora: √(12² + 16²) = √400 = 20'-0\". 12-16-20 è 4×(3-4-5)!"
                ),
                ShopQuizQuestion(
                    "concrete", cats["concrete"]!!,
                    "Quanti cubic yards di calcestruzzo servono per una soletta 20' × 20' × 4\" (al netto sfrido)?",
                    listOf("4.94 cu yd", "6.25 cu yd", "3.70 cu yd", "8.10 cu yd"), 0,
                    "Spessore = 4\" ÷ 12 = 0.3333 ft → 20 × 20 × 0.3333 = 133.33 cu ft ÷ 27 = 4.94 cu yd."
                ),
                ShopQuizQuestion(
                    "stairs", cats["stairs"]!!,
                    "Secondo la norma IRC residenziale, qual è l'alzata MASSIMA consentita?",
                    listOf("7 1/4\"", "7 3/4\"", "8 1/4\"", "6 3/4\""), 1,
                    "IRC R311.7.5.1 fissa il limite massimo di alzata a 7-3/4\" (196 mm) e R311.7.5.2 la pedata minima a 10\"."
                ),
                ShopQuizQuestion(
                    "roofing", cats["roofing"]!!,
                    "Un tetto a capanna ha pendenza 6/12 su garage largo 24' (metà 12'). Qual è l'altezza al colmo?",
                    listOf("4 ft", "6 ft", "8 ft", "12 ft"), 1,
                    "Pendenza 6/12 = 6 pollici per ogni piede orizzontale → 12 × 6\" = 72\" = 6 ft."
                ),
                ShopQuizQuestion(
                    "electrical", cats["electrical"]!!,
                    "Piegando uno scarto (offset) a 30° su tubo EMT 3/4\" per superare una trave da 4\", quanto distanzio i segni?",
                    listOf("6\"", "8\"", "10\"", "12\""), 1,
                    "Moltiplicatore 30° = 2.00 → 4\" × 2.00 = 8\" centro-centro."
                ),
                ShopQuizQuestion(
                    "tape", cats["tape"]!!,
                    "Quanto fa 14' 7 3/8\" meno 5' 9 7/8\" su un metro in frazioni di 1/16\"?",
                    listOf("8' 9 1/2\"", "8' 10 1/2\"", "9' 2 1/2\"", "8' 8 3/4\""), 0,
                    "Prendi in prestito 1 piede (12\"): 13' 19-3/8\" − 5' 9-7/8\" = 8' 9-1/2\"."
                ),
                ShopQuizQuestion(
                    "framing", cats["framing"]!!,
                    "Quanti montanti a passo 16\" OC servono per una parete dritta da 24 ft (esclusi correnti/angoli)?",
                    listOf("16 montanti", "19 montanti", "24 montanti", "12 montanti"), 1,
                    "24 × 12 = 288\" ÷ 16\" = 18 spazi + 1 montante iniziale = 19 montanti."
                ),
                ShopQuizQuestion(
                    "mep", cats["mep"]!!,
                    "Qual è la pendenza minima standard per piede per uno scarico da 2\"?",
                    listOf("1/16\" / ft", "1/4\" / ft", "1/2\" / ft", "1\" / ft"), 1,
                    "I tubi fino a 2-1/2\" richiedono 1/4\" di caduta per piede (~2%) per un deflusso corretto."
                )
            )
            "ja" -> listOf(
                ShopQuizQuestion(
                    "framing", cats["framing"]!!,
                    "3-4-5 の法則で 12' × 16' の直角を出すとき、対角線の測定値はいくらですか？",
                    listOf("18 ft", "20 ft", "21 ft 4 in", "24 ft"), 1,
                    "三平方の定理：√(12² + 16²) = √400 = 20'-0\"。4×(3-4-5) です！"
                ),
                ShopQuizQuestion(
                    "concrete", cats["concrete"]!!,
                    "20' × 20' × 4\" のスラブに必要なコンクリート量（ロス前）は何 cu yd ですか？",
                    listOf("4.94 cu yd", "6.25 cu yd", "3.70 cu yd", "8.10 cu yd"), 0,
                    "厚さ = 4\" ÷ 12 = 0.3333 ft → 20 × 20 × 0.3333 = 133.33 cu ft ÷ 27 = 4.94 cu yd。"
                ),
                ShopQuizQuestion(
                    "stairs", cats["stairs"]!!,
                    "IRC 住宅階段基準で認められる最大の蹴上高さはいくらですか？",
                    listOf("7 1/4\"", "7 3/4\"", "8 1/4\"", "6 3/4\""), 1,
                    "IRC R311.7.5.1 は蹴上最大 7-3/4\" (196 mm)、R311.7.5.2 は踏面最小 10\" を規定しています。"
                ),
                ShopQuizQuestion(
                    "roofing", cats["roofing"]!!,
                    "幅 24'（半スパン 12'）の切妻屋根が 6/12 勾配のとき、棟までの高さは？",
                    listOf("4 ft", "6 ft", "8 ft", "12 ft"), 1,
                    "6/12 勾配は水平1ftあたり6インチ上昇 → 12 × 6\" = 72\" = 6 ft。"
                ),
                ShopQuizQuestion(
                    "electrical", cats["electrical"]!!,
                    "3/4\" EMT電線管で 4\" 梁をかわす 30° オフセット曲げの印間隔は？",
                    listOf("6\"", "8\"", "10\"", "12\""), 1,
                    "30° 倍率 = 2.00 → 4\" × 2.00 = 8\" 中心間距離。"
                ),
                ShopQuizQuestion(
                    "tape", cats["tape"]!!,
                    "1/16\" インチ尺で 14' 7 3/8\" から 5' 9 7/8\" を引くと？",
                    listOf("8' 9 1/2\"", "8' 10 1/2\"", "9' 2 1/2\"", "8' 8 3/4\""), 0,
                    "1フィート (12\") 繰り下げ：13' 19-3/8\" − 5' 9-7/8\" = 8' 9-1/2\"。"
                ),
                ShopQuizQuestion(
                    "framing", cats["framing"]!!,
                    "長さ 24 ft の直線壁に 16\" OC で立てる間柱の基本本数は？",
                    listOf("16本", "19本", "24本", "12本"), 1,
                    "24 × 12 = 288\" ÷ 16\" = 18 スパン + 開始1本 = 19本。"
                ),
                ShopQuizQuestion(
                    "mep", cats["mep"]!!,
                    "住宅用 2\" 排水管 (DWV) の1フィートあたり最小基準勾配は？",
                    listOf("1/16\" / ft", "1/4\" / ft", "1/2\" / ft", "1\" / ft"), 1,
                    "2-1/2\" 以下は 1ft あたり 1/4\"（約2%）の勾配が標準です。"
                )
            )
            else -> listOf(
                ShopQuizQuestion(
                    "framing", cats["framing"]!!,
                    "To square a 12' × 16' deck or wall corner using the 3-4-5 rule, what must the diagonal tape reading be?",
                    listOf("18 ft", "20 ft", "21 ft 4 in", "24 ft"), 1,
                    "Pythagorean Theorem: √(12² + 16²) = √(144 + 256) = √400 = 20'-0\". Because 12-16-20 is 4×(3-4-5)!"
                ),
                ShopQuizQuestion(
                    "concrete", cats["concrete"]!!,
                    "How many cubic yards of concrete does a 20' × 20' × 4\" slab require (before waste)?",
                    listOf("4.94 cu yd", "6.25 cu yd", "3.70 cu yd", "8.10 cu yd"), 0,
                    "Thickness in ft = 4\" ÷ 12 = 0.3333 ft.\nVolume = 20 × 20 × 0.3333 = 133.33 cu ft.\nCubic Yards = 133.33 ÷ 27 = 4.94 cu yd (add 10% waste → ~5.5 cu yd)."
                ),
                ShopQuizQuestion(
                    "stairs", cats["stairs"]!!,
                    "Under IRC residential stair code, what is the MAXIMUM allowed riser height?",
                    listOf("7 1/4\"", "7 3/4\"", "8 1/4\"", "6 3/4\""), 1,
                    "IRC R311.7.5.1 limits residential risers to 7-3/4\" (196 mm) max, and R311.7.5.2 sets minimum tread depth at 10\". Total rise divided by ~7.5\" gives your clean riser count."
                ),
                ShopQuizQuestion(
                    "roofing", cats["roofing"]!!,
                    "A gable roof has a 6/12 pitch on a 24' wide garage (12' half-span). What is the total rise from plate to ridge?",
                    listOf("4 ft", "6 ft", "8 ft", "12 ft"), 1,
                    "Pitch 6/12 means 6 inches of rise for every 12 inches (1 ft) of horizontal run.\nRun = half of 24' = 12 ft → 12 ft × 6\" = 72\" = 6 ft vertical rise."
                ),
                ShopQuizQuestion(
                    "electrical", cats["electrical"]!!,
                    "You are bending a 30° 2-bend offset in 3/4\" EMT to clear a 4\" beam. What distance should you space your two bend marks?",
                    listOf("6\"", "8\"", "10\"", "12\""), 1,
                    "30° offset multiplier = 2.00 (1 / sin 30°).\nBend spacing = Offset rise × Multiplier = 4\" × 2.00 = 8\" center-to-center (plus 1/4\" per inch shrink = 1\")."
                ),
                ShopQuizQuestion(
                    "tape", cats["tape"]!!,
                    "What is 14' 7 3/8\" minus 5' 9 7/8\" on a standard 1/16\" tape measure?",
                    listOf("8' 9 1/2\"", "8' 10 1/2\"", "9' 2 1/2\"", "8' 8 3/4\""), 0,
                    "Borrow 1 ft (12\"): 14' 7-3/8\" becomes 13' 19-3/8\".\nSubtract inches: 19-3/8\" − 9-7/8\" = 9-4/8\" = 9-1/2\".\nSubtract feet: 13' − 5' = 8' → Answer: 8' 9-1/2\"."
                ),
                ShopQuizQuestion(
                    "framing", cats["framing"]!!,
                    "How many 16\" OC studs do you estimate for a 24 ft straight wall (before double top/bottom plates & corners)?",
                    listOf("16 studs", "19 studs", "24 studs", "12 studs"), 1,
                    "Length in inches = 24 × 12 = 288\".\nStud spaces = 288 ÷ 16 = 18 spaces.\nAdd +1 starter stud on the end = 19 base studs (plus corners, kings & jacks)."
                ),
                ShopQuizQuestion(
                    "mep", cats["mep"]!!,
                    "What is the minimum standard code slope per running foot for a 2\" residential drain (DWV) line?",
                    listOf("1/16\" per ft", "1/4\" per ft", "1/2\" per ft", "1\" per ft"), 1,
                    "Pipes 2-1/2\" and smaller require 1/4\" fall per running foot (~2% grade) so solids flush cleanly with water without draining dry."
                )
            )
        }
    }
}
