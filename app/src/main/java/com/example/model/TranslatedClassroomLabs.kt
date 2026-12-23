package com.example.model

data class LocalizedLabContent(
    val unitTitle: String,
    val tradeFocus: String,
    val scenarioPrompt: String,
    val problems: List<Pair<String, String>>
)

object TranslatedClassroomLabs {

    fun labsFor(lang: String): List<LocalizedLabContent> = listOf(
        lab1(lang),
        lab2(lang),
        lab3(lang),
        lab4(lang),
        lab5(lang),
        lab6(lang)
    )

    private fun lab1(lang: String) = when (lang) {
        "es" -> LocalizedLabContent(
            "Lab 1: Losa de concreto y zapatas",
            "Concreto y cimentación",
            "Vaciar una losa de garaje de 24' × 30' y 4\" de espesor con borde perimetral reforzado de 12\"×12\". Incluir 10% de desperdicio.",
            listOf(
                "Volumen total neto de concreto (losa 4\" + borde reforzado 12\"×12\") antes de desperdicio" to "Losa: 24 × 30 × (4/12) = 240 ft³ (8.89 yd³) + Borde extra (8\" bajo losa × 1' ancho × 104' perímetro sin duplicar esquinas) = 69.33 ft³ (2.57 yd³) → Total = 309.33 ft³ ÷ 27 = 11.46 yd³",
                "Sumar 10% de desperdicio y redondear al 1/2 yd³" to "11.46 × 1.10 = 12.60 yd³ → Pedir 13.0 yd³",
                "Diagonal de escuadra 3-4-5 en esquinas de 24' × 30'" to "√(24² + 30²) = √1476 = 38.42' = 38' 5\"",
                "Varillas #4 Gr60 de 20' para parrilla a 24\" OC (3\" libre en borde, concreto 4,000 psi, traslape Clase B)" to "Dimensiones libres (menos 6\"): 23.5' y 29.5' → 13 líneas @ 29' 6\" (383.5') + 16 líneas @ 23' 6\" (376.0') = 759.5' (29 empalmes, <=24\" OC estricto). El traslape depende del diámetro, grado, f'c, posición y clase: 12\" es solo el mínimo ACI 318 (#4 Gr60 Clase B en 4,000 psi: 19\" inf. / 25\" sup.; 3,000 psi: 22\" inf. / 28\" sup.; usa la tabla). Con 25\" conservador (barra sup.): 759.5' + 60.4' (29 × 25\") = 819.9' ÷ 20' = 41 varillas"
            )
        )
        "fr" -> LocalizedLabContent(
            "Labo 1 : Dalle béton & fondations",
            "Béton & fondations",
            "Couler une dalle de garage 24' × 30' épaisseur 4\" avec bêches périphériques 12\"×12\". Prévoir 10 % de perte.",
            listOf(
                "Volume net total de béton (dalle 4\" + bêches 12\"×12\") avant perte" to "Dalle : 24 × 30 × (4/12) = 240 cu ft (8,89 cu yd) + Bêche (8\" sous dalle × 1' × 104' axe sans double angle) = 69,33 cu ft (2,57 cu yd) → Total = 309,33 cu ft ÷ 27 = 11,46 cu yd",
                "Ajouter 10 % de perte et arrondir au 1/2 cu yd" to "11,46 × 1,10 = 12,60 cu yd → Commander 13,0 cu yd",
                "Diagonale d'équerrage 3-4-5 (24' × 30')" to "√(24² + 30²) = 38,42' = 38' 5\"",
                "Barres #4 Gr60 de 20' (maille 24\" OC, retrait 3\", béton 4 000 psi, recouvrement Classe B)" to "Cotes utiles (−6\") : 23,5' et 29,5' → 13 nappes @ 29' 6\" (383,5') + 16 nappes @ 23' 6\" (376,0') = 759,5' (29 recouvrements, <=24\" OC strict). La longueur dépend du diamètre, nuance, béton, position et classe : 12\" n'est que le plancher ACI 318 (#4 Gr60 Classe B à 4 000 psi : 19\" inf. / 25\" sup. ; 3 000 psi : 22\" inf. / 28\" sup. ; voir tableau). Avec 25\" conservateur (sup.) : 759,5' + 60,4' (29 × 25\") = 819,9' ÷ 20' = 41 barres"
            )
        )
        "de" -> LocalizedLabContent(
            "Labor 1: Bodenplatte & Fundament",
            "Beton & Gründung",
            "Garagenplatte 24' × 30', 4\" stark mit 12\"×12\" umlaufender Randverstärkung gießen. 10 % Verschnitt einplanen.",
            listOf(
                "Gesamt-Nettobetonvolumen (4\" Platte + 12\"×12\" Randverstärkung) vor Verschnitt" to "Platte: 24 × 30 × (4/12) = 240 cu ft (8,89 cu yd) + Rand (8\" unter Platte × 1' × 104' Umfang ohne doppelte Ecken) = 69,33 cu ft (2,57 cu yd) → Gesamt = 309,33 cu ft ÷ 27 = 11,46 cu yd",
                "Plus 10 % Verschnitt, auf 0,5 cu yd runden" to "11,46 × 1,10 = 12,60 cu yd → 13,0 cu yd bestellen",
                "3-4-5 Diagonalprüfung für 24' × 30'" to "√(24² + 30²) = 38,42 ft = 38' 5\"",
                "Anzahl 20'-Stäbe #4 Gr60 (24\" OC, 3\" Randabstand, 4.000 psi Beton, Klasse-B-Stoß)" to "Lichte Maße (−6\"): 23,5' & 29,5' → 13 Lagen @ 29' 6\" (383,5') + 16 Lagen @ 23' 6\" (376,0') = 759,5' (29 Stöße, strikt <=24\" OC). Übergreifungslänge hängt von Durchmesser, Güte, Beton, Lage und Klasse ab — 12\" ist nur ACI-318-Mindestwert (#4 Gr60 Klasse B bei 4.000 psi: 19\" unten / 25\" oben; 3.000 psi: 22\" / 28\"; Tabelle prüfen). Mit 25\" (konservativ oben): 759,5' + 60,4' (29 × 25\") = 819,9' ÷ 20' = 41 Stäbe"
            )
        )
        "pt" -> LocalizedLabContent(
            "Lab 1: Laje de concreto e sapata",
            "Concreto e fundações",
            "Concretar laje de garagem 24' × 30' com 4\" e borda perimetral reforçada 12\"×12\". Incluir 10% de perda.",
            listOf(
                "Volume total líquido de concreto (laje 4\" + borda 12\"×12\") sem perda" to "Laje: 24 × 30 × (4/12) = 240 ft³ (8,89 yd³) + Borda extra (8\" abaixo da laje × 1' × 104' perímetro sem duplicar cantos) = 69,33 ft³ (2,57 yd³) → Total = 309,33 ft³ ÷ 27 = 11,46 yd³",
                "Adicionar 10% de perda e arredondar para 1/2 yd³" to "11,46 × 1,10 = 12,60 yd³ → Pedir 13,0 yd³",
                "Diagonal de esquadro 3-4-5 (24' × 30')" to "√(24² + 30²) = 38,42' = 38' 5\"",
                "Barras #4 Gr60 de 20' na malha 24\" OC (3\" folga na borda, 4.000 psi, traspasse Classe B)" to "Vãos livres (−6\"): 23,5' e 29,5' → 13 linhas @ 29' 6\" (383,5') + 16 linhas @ 23' 6\" (376,0') = 759,5' (29 emendas, <=24\" OC estrito). O traspasse depende da bitola, grau, f'c, posição e classe — 12\" é só o piso mínimo ACI 318 (#4 Gr60 Classe B em 4.000 psi: 19\" inf. / 25\" sup.; 3.000 psi: 22\" inf. / 28\" sup.; consultar tabela). Com 25\" conservador (barra sup.): 759,5' + 60,4' (29 × 25\") = 819,9' ÷ 20' = 41 barras"
            )
        )
        "vi" -> LocalizedLabContent(
            "Bài 1: Sàn bê tông & móng",
            "Bê tông & Nền móng",
            "Đổ sàn gara 24' × 30' dày 4\" có mép chu vi tăng dày 12\"×12\". Tính thêm 10% hao hụt.",
            listOf(
                "Tổng thể tích bê tông thực (sàn 4\" + mép dày 12\"×12\") trước hao hụt" to "Sàn: 24 × 30 × (4/12) = 240 ft³ (8.89 cu yd) + Mép tăng dày (sâu thêm 8\" × rộng 1' × chu vi 104' không tính trùng góc) = 69.33 ft³ (2.57 cu yd) → Tổng = 309.33 ft³ ÷ 27 = 11.46 cu yd",
                "Cộng 10% hao hụt, làm tròn lên 0.5 cu yd" to "11.46 × 1.10 = 12.60 cu yd → Đặt 13.0 cu yd",
                "Đường chéo vuông góc 3-4-5 (24' × 30')" to "√(24² + 30²) = 38.42' = 38' 5\"",
                "Số cây thép #4 Gr60 dài 20' (lưới 24\" OC, chừa mép 3\", bê tông 4,000 psi, nối Loại B)" to "Kích thước thông thủy (−6\"): 23.5' & 29.5' → 13 thanh @ 29' 6\" (383.5') + 16 thanh @ 23' 6\" (376.0') = 759.5' (29 mối nối, tối đa <=24\" OC). Chiều dài nối phụ thuộc cỡ thép, mác thép, f'c, vị trí & loại nối — 12\" chỉ là sàn tối thiểu ACI 318 (#4 Gr60 Loại B: 4,000 psi là 19\" dưới / 25\" trên; 3,000 psi là 22\" / 28\"; tra bảng). Tính bảo thủ 25\" (thanh trên): 759.5' + 60.4' (29 × 25\") = 819.9' ÷ 20' = 41 cây"
            )
        )
        "zh" -> LocalizedLabContent(
            "实训1：混凝土地坪与基础算量",
            "混凝土与基础",
            "浇筑 24' × 30' 独立车库地坪，厚 4\"，四周边缘加厚 12\"×12\"，含 10% 损耗。",
            listOf(
                "计算不含损耗的总净体积（4\" 平板 + 12\"×12\" 加厚边，立方码）" to "平板：24 × 30 × (4/12) = 240 ft³ (8.89 cu yd) + 加厚边增量（板下深 8\" × 宽 1' × 去重角周长 104'）= 69.33 ft³ (2.57 cu yd) → 合计 309.33 ft³ ÷ 27 = 11.46 cu yd",
                "加 10% 损耗并向上取整到 0.5 立方码" to "11.46 × 1.10 = 12.60 cu yd → 订购 13.0 cu yd",
                "3-4-5 对角线方正校核（24' × 30'）" to "√(24² + 30²) = 38.42 ft = 38' 5\"",
                "24\" 间距 #4 Gr60 钢筋（20' 长，边距 3\"，4,000 psi 混凝土 B 级搭接）需多少根？" to "净布筋尺寸（各减 6\"）：23.5' 与 29.5' → 13 排 @ 29' 6\" (383.5') + 16 排 @ 23' 6\" (376.0') = 759.5'（29 处搭接，严格 <=24\" OC）。搭接长度取决于规格、等级、强度、上下层位置及搭接等级——12\" 仅为 ACI 318 最低下限（#4 Gr60 B 级：4,000 psi 下部 19\"/上部 25\"；3,000 psi 下部 22\"/上部 28\"，请查表）。按保守上部 25\" 计：759.5' + 60.4' (29 × 25\") = 819.9' ÷ 20' = 41 根"
            )
        )
        "tl" -> LocalizedLabContent(
            "Lab 1: Concrete Slab at Footing",
            "Concrete at Pundasyon",
            "Magbuhos ng 24' × 30' garahe slab na 4\" ang kapal na may 12\"×12\" thickened perimeter edges. Magdagdag ng 10% waste.",
            listOf(
                "Kabuuang net concrete volume (4\" slab + 12\"×12\" thickened edges) bago waste" to "Slab: 24 × 30 × (4/12) = 240 cu ft (8.89 cu yd) + Dagdag na gilid (8\" lalim sa ilalim ng slab × 1' lapad × 104' perimeter walang dobleng kanto) = 69.33 cu ft (2.57 cu yd) → Total = 309.33 cu ft ÷ 27 = 11.46 cu yd",
                "Dagdag 10% waste at i-round pataas sa 1/2 yard" to "11.46 × 1.10 = 12.60 cu yd → Umorder ng 13.0 cu yd",
                "3-4-5 diagonal squareness check (24' × 30')" to "√(24² + 30²) = 38.42' = 38' 5\"",
                "Ilang 20' #4 Gr60 rebar para sa 24\" OC grid (3\" edge clear, 4,000 psi Class B lap)?" to "Clear dimensions (−6\"): 23.5' at 29.5' → 13 runs @ 29' 6\" (383.5') + 16 runs @ 23' 6\" (376.0') = 759.5' (29 splices, strict <=24\" OC). Nakadepende ang lap sa bar size, grade, concrete psi, position at class — 12\" ang ACI 318 minimum (#4 Gr60 Class B: 4,000 psi = 19\" bottom / 25\" top; 3,000 psi = 22\" / 28\"; tingnan ang lap table). Gamit ang 25\" top-bar conservative: 759.5' + 60.4' (29 × 25\") = 819.9' ÷ 20' = 41 piraso"
            )
        )
        "pl" -> LocalizedLabContent(
            "Lab 1: Płyta betonowa i ławy",
            "Beton i fundamenty",
            "Wylej płytę garażu 24' × 30' gr. 4\" z obwodowym pogrubieniem 12\"×12\". Uwzględnij 10% zapasu.",
            listOf(
                "Całkowita objętość netto betonu (płyta 4\" + pogrubienie 12\"×12\") przed zapasem" to "Płyta: 24 × 30 × (4/12) = 240 cu ft (8,89 cu yd) + Pogrubienie (8\" pod płytą × 1' × 104' obwodu bez dublowania naroży) = 69,33 cu ft (2,57 cu yd) → Razem = 309,33 cu ft ÷ 27 = 11,46 cu yd",
                "Dodaj 10% zapasu i zaokrąglij w górę do 0,5 cu yd" to "11,46 × 1,10 = 12,60 cu yd → Zamów 13,0 cu yd",
                "Przekątna kąta prostego 3-4-5 (24' × 30')" to "√(24² + 30²) = 38,42' = 38' 5\"",
                "Liczba prętów #4 Gr60 dł. 20' (siatka 24\" OC, otulina 3\", beton 4000 psi, zakład kl. B)" to "Wymiary w świetle (−6\"): 23,5' i 29,5' → 13 ciągów @ 29' 6\" (383,5') + 16 ciągów @ 23' 6\" (376,0') = 759,5' (29 zakładów, ściśle <=24\" OC). Długość zależy od średnicy, gatunku, betonu, położenia i klasy — 12\" to tylko minimum ACI 318 (#4 Gr60 kl. B: 4000 psi = 19\" dół / 25\" góra; 3000 psi = 22\" / 28\"; sprawdź tabelę). Z bezpiecznym 25\" (pręt górny): 759,5' + 60,4' (29 × 25\") = 819,9' ÷ 20' = 41 szt."
            )
        )
        "it" -> LocalizedLabContent(
            "Lab 1: Platea e fondazioni in c.a.",
            "Calcestruzzo e fondazioni",
            "Gettare una platea 24' × 30' spessore 4\" con cordolo perimetrale ispessito 12\"×12\". Considera 10% sfrido.",
            listOf(
                "Volume netto totale calcestruzzo (platea 4\" + cordolo 12\"×12\") prima dello sfrido" to "Platea: 24 × 30 × (4/12) = 240 cu ft (8,89 cu yd) + Cordolo extra (8\" sotto platea × 1' × 104' perimetro senza doppi angoli) = 69,33 cu ft (2,57 cu yd) → Totale = 309,33 cu ft ÷ 27 = 11,46 cu yd",
                "Aggiungi 10% sfrido e arrotonda a 0,5 cu yd" to "11,46 × 1,10 = 12,60 cu yd → Ordina 13,0 cu yd",
                "Verifica squadra 3-4-5 (24' × 30')" to "√(24² + 30²) = 38,42' = 38' 5\"",
                "Barre #4 Gr60 da 20' (maglia 24\" OC, copriferro 3\", 4.000 psi, sormonto Classe B)" to "Dimensioni nette (−6\"): 23,5' e 29,5' → 13 file @ 29' 6\" (383,5') + 16 file @ 23' 6\" (376,0') = 759,5' (29 giunzioni, max <=24\" OC). Il sormonto dipende da diametro, grado, calcestruzzo, posizione e classe — 12\" è solo il minimo ACI 318 (#4 Gr60 Classe B: 4.000 psi = 19\" inf. / 25\" sup.; 3.000 psi = 22\" / 28\"; usa la tabella). Con 25\" prudenziale (barre sup.): 759,5' + 60,4' (29 × 25\") = 819,9' ÷ 20' = 41 barre"
            )
        )
        "ja" -> LocalizedLabContent(
            "実習1：コンクリート土間と基礎積算",
            "コンクリート・基礎",
            "24'×30'・厚み4\"のガレージ土間（外周12\"×12\"増打）。ロス率10%を加味する。",
            listOf(
                "ロス前の総正味コンクリート体積（4\"土間＋12\"×12\"外周増打・cu yd）" to "土間：24 × 30 × (4/12) = 240 cu ft (8.89 cu yd) ＋ 増打部（土間下8\" × 幅1' × 重複角除き周長104'）= 69.33 cu ft (2.57 cu yd) → 合計 309.33 cu ft ÷ 27 = 11.46 cu yd",
                "10%ロスを加算し0.5 cu yd単位で切り上げ" to "11.46 × 1.10 = 12.60 cu yd → 13.0 cu yd 発注",
                "3-4-5法による対角線チェック（24'×30'）" to "√(24² + 30²) = 38.42 ft = 38' 5\"",
                "#4 Gr60鉄筋（20'材・24\"間隔・かぶり3\"・4,000 psi B級重ね継手）の必要本数" to "有効配筋寸法（各6\"控除）：23.5'・29.5' → 13本 @ 29' 6\" (383.5') ＋ 16本 @ 23' 6\" (376.0') = 759.5'（継手29箇所・厳密<=24\"OC）。重ね継手長は径・鋼種・強度・上下筋位置・級で決まり、12\"はACI 318最低下限（#4 Gr60 B級：4,000 psiは下筋19\"／上筋25\"、3,000 psiは下筋22\"／上筋28\"、継手表参照）。保守的な上筋25\"で計算：759.5' ＋ 60.4' (29 × 25\") = 819.9' ÷ 20' = 41本"
            )
        )
        else -> LocalizedLabContent(
            "Lab 1: Concrete Slab & Footing Takeoff",
            "Concrete & Site Foundations",
            "Your crew is pouring a 24' × 30' detached garage slab at 4\" thick with thickened 12\"×12\" perimeter edges. Allow 10% waste.",
            listOf(
                "Calculate total net concrete volume (4\" flat slab + 12\"×12\" thickened perimeter edges) before waste" to "Flat slab: 24 × 30 × (4/12) = 240.00 cu ft (8.89 cu yd) + Thickened edge extra (8\" below slab × 1' wide × 104' centerline perimeter without double-counting corners) = 69.33 cu ft (2.57 cu yd) → Total = 309.33 cu ft ÷ 27 = 11.46 cu yd",
                "Add 10% field/spillage waste and round up to nearest 1/2 yard" to "11.46 × 1.10 = 12.60 cu yd → Order 13.0 cu yd",
                "Find 3-4-5 diagonal squareness check across the 24' × 30' corners" to "√(24² + 30²) = √1476 = 38.42 ft = 38' 5\"",
                "How many 20' sticks of #4 Gr60 rebar are needed for a 24\" OC grid (3\" edge clear, 4,000 psi Class B lap)?" to "Clear dimensions (minus 6\" total): 23.5' & 29.5' → 13 runs @ 29' 6\" (383.5') + 16 runs @ 23' 6\" (376.0') = 759.5' (29 splices, strict <=24\" OC max spacing). Lap length depends on bar size, grade, concrete strength, bar position, and splice class — 12\" is only the ACI 318 minimum floor (#4 Gr60 Class B: 4,000 psi = 19\" bottom / 25\" top bar; 3,000 psi = 22\" bottom / 28\" top bar; check the lap table). Using conservative 25\" (top bar) at 4,000 psi: 759.5' + 60.4' (29 × 25\") = 819.9' ÷ 20' = 41.00 → Order 41 sticks"
            )
        )
    }

    private fun lab2(lang: String) = when (lang) {
        "es" -> LocalizedLabContent(
            "Lab 2: Muros, montantes y escalera",
            "Carpintería y estructura",
            "Enmarcar muro exterior de 16' (muro con montantes precortados de 104-5/8\", ~9' 1-1/8\" total con soleras, a 16\" OC) con puerta de 36\" y escalera de 108\" de subida total.",
            listOf(
                "Montantes base a 16\" OC en muro de 16'" to "(16 × 12) ÷ 16 + 1 = 13 montantes (+ soleras 48 ft)",
                "Abertura bruta (R.O.) para puerta 3'-0\" × 6'-8\"" to "Ancho: 38\" · Alto: 82\" a 82-1/2\"",
                "Contrahuellas y altura exacta para 108\" de subida" to "108 ÷ 7.5 = 14.4 → 15 contrahuellas @ 7.20\" (IRC ok)",
                "Recorrido total con huella de 10\" (14 huellas)" to "14 × 10\" = 140\" = 11' 8\" de largo"
            )
        )
        "fr" -> LocalizedLabContent(
            "Labo 2 : Ossature mur & escalier",
            "Charpente & ossature",
            "Monter un mur extérieur de 16' (montants pré-coupés 104-5/8\", ~9' 1-1/8\" hors tout avec lisses, 16\" OC) avec porte 36\" et escalier de 108\" de hauteur totale.",
            listOf(
                "Montants 16\" OC sur 16'" to "(16 × 12) ÷ 16 + 1 = 13 montants (+ 48' lisses)",
                "Ouverture brute (R.O.) porte 3'-0\" × 6'-8\"" to "Largeur : 38\" · Hauteur : 82\" à 82-1/2\"",
                "Nombre et hauteur de marches pour 108\"" to "15 contremarches @ 7,20\" (< 7-3/4\" IRC)",
                "Reculement total avec giron 10\" (14 girons)" to "14 × 10\" = 140\" = 11' 8\""
            )
        )
        "de" -> LocalizedLabContent(
            "Labor 2: Wandständer & Treppenmaß",
            "Zimmerei & Holzbau",
            "16'-Außenwand (104-5/8\" Zuschnitt-Ständerwand, ~9' 1-1/8\" Gesamthöhe mit Schwellen, 16\" OC) mit 36\"-Tür sowie Treppe mit 108\" Geschosshöhe abbinden.",
            listOf(
                "Ständeranzahl 16\" OC auf 16' Wandlänge" to "(16 × 12) ÷ 16 + 1 = 13 Ständer (+ 48' Schwellen)",
                "Rohbaumaß (R.O.) für 3'-0\" × 6'-8\" Tür" to "Breite: 38\" · Höhe: 82\"–82-1/2\"",
                "Stufenanzahl und Steigung bei 108\" Höhe" to "15 Steigungen @ 7,20\" (≤ 7-3/4\" IRC ok)",
                "Gesamtlänge bei 10\" Auftritt (14 Auftritte)" to "14 × 10\" = 140\" = 11' 8\""
            )
        )
        "pt" -> LocalizedLabContent(
            "Lab 2: Parede framing e escada",
            "Carpintaria estrutural",
            "Montar parede externa 16' (montantes pré-cortados de 104-5/8\", ~9' 1-1/8\" total com guias, 16\" OC) com porta 36\" e escada com 108\" de altura.",
            listOf(
                "Montantes base a 16\" OC em 16'" to "(16 × 12) ÷ 16 + 1 = 13 peças (+ 48' guias)",
                "Vão bruto (R.O.) para porta 3'-0\" × 6'-8\"" to "Largura: 38\" · Altura: 82\"–82-1/2\"",
                "Degraus e altura exata para 108\"" to "15 espelhos @ 7,20\" (IRC ok)",
                "Comprimento total com piso 10\" (14 pisos)" to "14 × 10\" = 140\" = 11' 8\""
            )
        )
        "vi" -> LocalizedLabContent(
            "Bài 2: Khung tường & Cầu thang",
            "Mộc kết cấu",
            "Dựng tường 16' (tường dùng thanh đứng cắt sẵn 104-5/8\", cao tổng ~9' 1-1/8\" tính cả thanh ngang, 16\" OC) có cửa 36\", và tính cốn thang cho tổng chiều cao 108\".",
            listOf(
                "Số thanh đứng 16\" OC cho tường 16'" to "(16 × 12) ÷ 16 + 1 = 13 thanh",
                "Lỗ chờ (R.O.) cửa đi 3'-0\" × 6'-8\"" to "Rộng 38\" · Cao 82\"–82-1/2\"",
                "Số bậc & chiều cao bậc cho 108\"" to "15 bậc @ 7.20\" (dưới mức tối đa 7-3/4\")",
                "Chiều dài ngang thang (14 mặt bậc × 10\")" to "14 × 10\" = 140\" = 11' 8\""
            )
        )
        "zh" -> LocalizedLabContent(
            "实训2：木墙骨架与楼梯步高计算",
            "木作与住宅结构",
            "制作 16' 外墙（采用 104-5/8\" 预裁立柱，含上下轨总高约 9' 1-1/8\"，间距 16\" OC，含 36\" 门洞），并放样总高 108\" 的楼梯斜梁。",
            listOf(
                "16' 墙长按 16\" OC 基础立柱数" to "(16 × 12) ÷ 16 + 1 = 13 根（+ 48' 上下轨）",
                "3'-0\" × 6'-8\" 预挂门标准毛洞尺寸" to "宽 38\" · 高 82\" 至 82-1/2\"",
                "108\" 总高需几级踢脚及每级精确高度" to "15 级 @ 7.20\"（低于 7-3/4\" IRC 上限）",
                "10\" 踏面深度下楼梯总水平投影长度" to "14 级踏面 × 10\" = 140\" = 11' 8\""
            )
        )
        "tl" -> LocalizedLabContent(
            "Lab 2: Wall Framing at Hagdan",
            "Karpinteriya at Framing",
            "Magtayo ng 16' exterior wall (104-5/8\" precut stud wall, ~9' 1-1/8\" kabuuang taas kasama ang plates, 16\" OC) na may 36\" pinto, at hagdan na 108\" ang kabuuang taas.",
            listOf(
                "Bilang ng studs sa 16\" OC para sa 16' wall" to "(16 × 12) ÷ 16 + 1 = 13 studs",
                "Standard rough opening (R.O.) ng 3'-0\" × 6'-8\" pinto" to "Lapad: 38\" · Taas: 82\"–82-1/2\"",
                "Ilang risers at taas para sa 108\" rise?" to "15 risers @ 7.20\" (pasok sa IRC max)",
                "Kabuuang horizontal run (14 treads × 10\")" to "14 × 10\" = 140\" = 11' 8\""
            )
        )
        "pl" -> LocalizedLabContent(
            "Lab 2: Ściana szkieletowa i schody",
            "Ciesielstwo i szkielet",
            "Postaw ścianę 16' (ściana ze słupków dociętych 104-5/8\", ~9' 1-1/8\" wys. całkowitej z oczepami, 16\" OC) z drzwiami 36\" oraz schody o wysokości 108\".",
            listOf(
                "Liczba słupków 16\" OC dla ściany 16'" to "(16 × 12) ÷ 16 + 1 = 13 słupków",
                "Otwór surowy (R.O.) pod drzwi 3'-0\" × 6'-8\"" to "Szer.: 38\" · Wys.: 82\"–82-1/2\"",
                "Liczba i wysokość podstopnic dla 108\"" to "15 stopni @ 7,20\" (poniżej limitu IRC)",
                "Całkowity bieg poziomy (14 × 10\")" to "14 × 10\" = 140\" = 11' 8\""
            )
        )
        "it" -> LocalizedLabContent(
            "Lab 2: Parete legno e scale",
            "Carpenteria strutturale",
            "Telaio parete esterna 16' (parete con montanti pretagliati 104-5/8\", ~9' 1-1/8\" totale con correnti, 16\" OC) con porta 36\" e scala con dislivello totale 108\".",
            listOf(
                "Montanti base 16\" OC su 16'" to "(16 × 12) ÷ 16 + 1 = 13 montanti",
                "Foro grezzo (R.O.) porta 3'-0\" × 6'-8\"" to "Larghezza: 38\" · Altezza: 82\"–82-1/2\"",
                "Numero e altezza alzate per 108\"" to "15 alzate @ 7,20\" (conforme IRC)",
                "Ingombro orizzontale con pedata 10\"" to "14 × 10\" = 140\" = 11' 8\""
            )
        )
        "ja" -> LocalizedLabContent(
            "実習2：壁枠組と階段割付",
            "大工・ツーバイフォー",
            "長さ16'の外壁（104-5/8\"プレカットスタッド壁・上下枠込み総高約9' 1-1/8\"・16\"間隔・36\"ドア付）と、階高108\"の階段桁を割り付ける。",
            listOf(
                "16'壁・16\"間隔の基本スタッド本数" to "(16 × 12) ÷ 16 + 1 = 13本",
                "3'-0\"×6'-8\"ドアの標準開口（R.O.）" to "幅38\"・高さ82\"〜82-1/2\"",
                "総上がり108\"の蹴上段数と高さ" to "15段 @ 7.20\"（IRC上限7-3/4\"以内）",
                "踏面10\"時の水平総長さ（14枚）" to "14 × 10\" = 140\" = 11' 8\""
            )
        )
        else -> LocalizedLabContent(
            "Lab 2: Wall Framing, Studs & Stair Rise/Run",
            "Carpentry & Residential Framing",
            "Frame a 16'-0\" exterior wall (104-5/8\" precut stud wall, ~9' 1-1/8\" overall with plates, 16\" OC) with one 36\" entry door, plus lay out stringers for a 108\" total floor-to-floor rise.",
            listOf(
                "Base 16\" OC stud count for the 16' run (excluding kings/jacks/corners)" to "(16 × 12) ÷ 16 + 1 = 13 studs (+ double top & 1 bottom plate = 48 lin ft plate)",
                "Standard rough opening (R.O.) width & height for a 3'-0\" × 6'-8\" prehung door" to "Width: 38\" (door + 2\") · Height: 82\" to 82-1/2\" above subfloor",
                "How many risers & exact riser height for a 108\" floor-to-floor total rise?" to "108 ÷ 7.5 = 14.4 → 15 risers @ 7.20\" (7-3/16\" — safely under 7-3/4\" IRC max)",
                "Calculate total stair run using 10\" unit tread depth (15 risers = 14 treads)" to "14 treads × 10\" = 140\" = 11' 8\" total horizontal run"
            )
        )
    }

    private fun lab3(lang: String) = when (lang) {
        "es" -> LocalizedLabContent(
            "Lab 3: Cabios y tejas de techo",
            "Techos y cubiertas",
            "Construir techo a dos aguas de 24' × 32' con pendiente 6/12, cumbrera 2×10 (1-1/2\") y aleros de 12\" (borde y hastial).",
            listOf(
                "Factor de pendiente a 6/12 (pulgadas por pie)" to "√(12² + 6²) = 13.42\" / pie",
                "Largo de corte del cabio común (13' total menos media cumbrera 1-1/2\")" to "Teórico: 13 × 13.416\" = 174.41\" (14' 6-7/16\"); menos 3/4\" hor. en pendiente (13/16\") = 173.57\" = 14' 5-9/16\" corte real",
                "Cabios comunes a 24\" OC y aleros de hastial de 12\"" to "(32 ÷ 2 + 1) × 2 = 34 cabios comunes + 4 cabios volados con canes (outlookers) 2×4 @ 24\" OC",
                "Área y pedido completo de tejas (campo + arranque + caballete, +10%)" to "988 sq ft + 10% = 1,087 sq ft (10.87 sq) → 33 paq. campo + 2 paq. arranque (126 ft) + 2 paq. caballete (34 ft) = 37 paquetes totales"
            )
        )
        "fr" -> LocalizedLabContent(
            "Labo 3 : Chevrons & bardeaux",
            "Charpente toiture",
            "Toit deux pans 24' × 32', pente 6/12, faîtage 2×10 (1-1/2\"), débords de 12\" (égout et pignon).",
            listOf(
                "Facteur de pente 6/12" to "√(12² + 6²) = 13,42\" / pied",
                "Longueur de coupe chevron (13' moins demi-faîtage 1-1/2\")" to "Théorique : 13 × 13,416\" = 174,41\" (14' 6-7/16\") ; moins 3/4\" hor. sur pente (13/16\") = 173,57\" = 14' 5-9/16\" coupe réelle",
                "Chevrons à 24\" OC et débords de pignon 12\"" to "(32 ÷ 2 + 1) × 2 = 34 chevrons + 4 chevrons de rive sur pannes-chevrons (outlookers) 2×4 @ 24\" OC",
                "Surface & commande complète bardeaux (champ + départ + faîtière, +10 %)" to "988 sq ft + 10 % = 1 087 sq ft → 33 paquets champ + 2 départ (126 pi) + 2 faîtière (34 pi) = 37 paquets au total"
            )
        )
        "de" -> LocalizedLabContent(
            "Labor 3: Sparren & Dacheindeckung",
            "Dachbau & Hülle",
            "Satteldach 24' × 32', Neigung 6/12, Firstbohle 2×10 (1-1/2\") und 12\" Trauf- & Giebelüberstand planen.",
            listOf(
                "Sparrenfaktor bei Neigung 6/12" to "√(12² + 6²) = 13,42\" pro Fuß",
                "Sparren-Schnittlänge (13' abzgl. halber 1-1/2\" First)" to "Theoretisch: 13 × 13,416\" = 174,41\" (14' 6-7/16\"); abzgl. 3/4\" waag. in Schräge (13/16\") = 173,57\" = 14' 5-9/16\" Schnittlänge",
                "Sparren bei 24\" OC & 12\" Giebelüberstand" to "(32 ÷ 2 + 1) × 2 = 34 Normalsparren + 4 Flugsparren auf 2×4-Auslegern (Outlookers) @ 24\" OC",
                "Dachfläche & Schindelbestellung (Fläche + Anfang + First, +10 %)" to "988 sq ft + 10 % = 1.087 sq ft → 33 Pakete Fläche + 2 Starter (126 ft) + 2 First (34 ft) = 37 Pakete gesamt"
            )
        )
        "pt" -> LocalizedLabContent(
            "Lab 3: Caibros e telhado",
            "Cobertura e telhados",
            "Telhado duas águas 24' × 32', inclinação 6/12, cumeeira 2×10 (1-1/2\") e beiral/oitão de 12\".",
            listOf(
                "Fator de inclinação 6/12" to "√(12² + 6²) = 13,42\" / pé",
                "Comprimento de corte do caibro (13' menos meia cumeeira 1-1/2\")" to "Teórico: 13 × 13,416\" = 174,41\" (14' 6-7/16\"); menos 3/4\" hor. no caimento (13/16\") = 173,57\" = 14' 5-9/16\" corte real",
                "Caibros a 24\" OC e beirais de oitão 12\"" to "(32 ÷ 2 + 1) × 2 = 34 caibros comuns + 4 caibros de beiral apoiados em vigotas (outlookers) 2×4 @ 24\" OC",
                "Área e pedido completo de telhas (campo + inicial + cumeeira, +10%)" to "988 sq ft + 10% = 1.087 sq ft → 33 pct campo + 2 inicial (126 ft) + 2 cumeeira (34 ft) = 37 pacotes no total"
            )
        )
        "vi" -> LocalizedLabContent(
            "Bài 3: Kèo mái & Ngói lợp",
            "Mái & Bao che",
            "Mái chữ A 24' × 32', độ dốc 6/12, nóc 2×10 (1-1/2\"), mái đua 12\" cả hiên và đầu hồi.",
            listOf(
                "Hệ số dốc mái 6/12" to "√(12² + 6²) = 13.42\" / ft",
                "Chiều dài cắt kèo chung (13' trừ nửa nóc 1-1/2\")" to "Lý thuyết: 13 × 13.416\" = 174.41\" (14' 6-7/16\"); trừ 3/4\" ngang theo dốc (13/16\") = 173.57\" = 14' 5-9/16\" cắt thực tế",
                "Kèo chung 24\" OC & mái đua đầu hồi 12\"" to "(32 ÷ 2 + 1) × 2 = 34 kèo chung + 4 kèo đua đỡ bằng thanh đỡ (outlookers) 2×4 @ 24\" OC",
                "Diện tích & đơn hàng ngói đầy đủ (mái + viền khởi đầu + úp nóc, +10%)" to "988 sq ft + 10% = 1,087 sq ft → 33 kiện mái + 2 kiện khởi đầu (126 ft) + 2 kiện úp nóc (34 ft) = 37 kiện tổng"
            )
        )
        "zh" -> LocalizedLabContent(
            "实训3：屋面椽条与瓦片算量",
            "屋面框架与防水",
            "搭建 24' × 32' 人字屋顶，坡度 6/12，2×10 脊板（1-1/2\"），水平挑檐与山墙挑出均为 12\"。",
            listOf(
                "6/12 坡度椽条斜率系数（每英尺）" to "√(12² + 6²) = 13.42\"",
                "普通椽条实裁长度（13' 投影扣除半块 1-1/2\" 脊板）" to "理论长：13 × 13.416\" = 174.41\" (14' 6-7/16\")；沿坡扣半脊厚 13/16\" = 173.57\" = 14' 5-9/16\" 实际下料长",
                "24\" OC 普通椽条与 12\" 山墙挑出结构" to "(32 ÷ 2 + 1) × 2 = 34 根普通椽条 + 4 根悬挑边椽（配 2×4 @ 24\" OC 挑梁 outlookers）",
                "屋面面积与完整瓦片订货（大面 + 起始瓦 + 脊瓦，+10%）" to "988 sq ft + 10% = 1,087 sq ft → 33 捆大面瓦 + 2 捆起始瓦 (126 ft) + 2 捆脊瓦 (34 ft) = 共 37 捆"
            )
        )
        "tl" -> LocalizedLabContent(
            "Lab 3: Roof Rafters at Shingles",
            "Bubong at Shell",
            "Gumawa ng 24' × 32' gable roof na 6/12 pitch, 2×10 (1-1/2\") ridge board, at 12\" eave & gable overhang.",
            listOf(
                "Slope factor sa 6/12 pitch" to "√(12² + 6²) = 13.42\" bawat ft",
                "Actual cut length ng rafter (13' run bawas kalahating 1-1/2\" ridge)" to "Theoretical: 13 × 13.416\" = 174.41\" (14' 6-7/16\"); bawas 13/16\" sa slope = 173.57\" = 14' 5-9/16\" cut length",
                "Bilang ng rafters sa 24\" OC at 12\" gable overhangs" to "(32 ÷ 2 + 1) × 2 = 34 common rafters + 4 fly rafters na may 2×4 outlookers @ 24\" OC",
                "Roof area at kumpletong shingle order (field + starter + ridge cap, +10%)" to "988 sq ft + 10% = 1,087 sq ft → 33 field + 2 starter (126 ft) + 2 ridge-cap (34 ft) = 37 bundles lahat"
            )
        )
        "pl" -> LocalizedLabContent(
            "Lab 3: Krokwie i pokrycie dachu",
            "Więźba dachowa",
            "Dach dwuspadowy 24' × 32', spadek 6/12, kalenica 2×10 (1-1/2\"), okap i szczyt 12\".",
            listOf(
                "Współczynnik długości krokwi 6/12" to "√(12² + 6²) = 13,42\" / ft",
                "Długość cięcia krokwi (13' minus połowa kalenicy 1-1/2\")" to "Teoretycznie: 13 × 13,416\" = 174,41\" (14' 6-7/16\"); minus 13/16\" po skosie = 173,57\" = 14' 5-9/16\" cięcie",
                "Krokwie przy 24\" OC i wysięg szczytowy 12\"" to "(32 ÷ 2 + 1) × 2 = 34 krokwie zwykłe + 4 skrajne wsparte na wysięgnikach (outlookers) 2×4 @ 24\" OC",
                "Powierzchnia i pełne zamówienie gontów (połać + startowe + gąsior, +10%)" to "988 sq ft + 10% = 1 087 sq ft → 33 paczki połaci + 2 startowe (126 ft) + 2 kalenicowe (34 ft) = 37 paczek razem"
            )
        )
        "it" -> LocalizedLabContent(
            "Lab 3: Puntoni e copertura tetto",
            "Tetti e coperture",
            "Tetto a doppia falda 24' × 32', pendenza 6/12, colmo 2×10 (1-1/2\"), sporto gronda e timpano 12\".",
            listOf(
                "Fattore pendenza 6/12" to "√(12² + 6²) = 13,42\" / ft",
                "Lunghezza di taglio puntone (13' meno mezzo colmo 1-1/2\")" to "Teorica: 13 × 13,416\" = 174,41\" (14' 6-7/16\"); meno 13/16\" su falda = 173,57\" = 14' 5-9/16\" taglio effettivo",
                "Puntoni a 24\" OC e sporti timpano 12\"" to "(32 ÷ 2 + 1) × 2 = 34 puntoni comuni + 4 puntoni di riva su mensole (outlookers) 2×4 @ 24\" OC",
                "Area e ordine completo tegole (falda + partenza + colmo, +10%)" to "988 sq ft + 10% = 1.087 sq ft → 33 pacchi falda + 2 partenza (126 ft) + 2 colmo (34 ft) = 37 pacchi totali"
            )
        )
        "ja" -> LocalizedLabContent(
            "実習3：垂木長と屋根材積算",
            "屋根組・外装",
            "24'×32'切妻屋根（勾配6/12・2×10棟木1-1/2\"・軒出/ケラバ各12\"）の垂木と屋根材を算出。",
            listOf(
                "6/12勾配の垂木係数（1フィート当たり）" to "√(12² + 6²) = 13.42\"",
                "共通垂木の実寸カット長（13'投影から棟木半厚1-1/2\"÷2控除）" to "理論長：13 × 13.416\" = 174.41\" (14' 6-7/16\")；勾配方向13/16\"控除 = 173.57\" = 14' 5-9/16\" 実カット長",
                "24\"間隔の共通垂木と12\"ケラバ持ち出し" to "(32 ÷ 2 + 1) × 2 = 34本＋ケラバ端垂木4本（2×4@24\"OCアウトルッカー支持）",
                "屋根面積と屋根材一式（平葺＋スターター＋棟、+10%）" to "988 sq ft + 10% = 1,087 sq ft → 平葺33＋スターター2 (126 ft)＋棟用2 (34 ft) = 計37バンドル"
            )
        )
        else -> LocalizedLabContent(
            "Lab 3: Roof Rafters & Shingle Estimating",
            "Roof Framing & Exterior Shell",
            "Build a 24' wide × 32' long gable roof with a 6/12 pitch, 1-1/2\" (2×10) ridge board, and 12\" horizontal eave & gable overhangs.",
            listOf(
                "Find common rafter slope factor (inches of rafter per foot of run) at 6/12" to "√(12² + 6²) = √180 = 13.42\" per ft of run",
                "Calculate actual common rafter cut length (12' run + 1' eave = 13' total run, minus half of 1-1/2\" ridge)" to "Theoretical line: 13 × 13.416\" = 174.41\" (14' 6-7/16\"); deduct 3/4\" hor. along 6/12 slope (13/16\") → 173.57\" = 14' 5-9/16\" actual cut length",
                "Count common rafters at 24\" OC along both 32' sides plus 12\" gable overhang framing" to "(32 ÷ 2 + 1) × 2 = 34 common rafters + 4 fly rafters supported by 2×4 outlookers @ 24\" OC",
                "Calculate roof area and full shingle order (field + starter + ridge cap, +10% waste)" to "988 sq ft + 10% = 1,087 sq ft (10.87 sq) → 33 field bundles + 2 starter bundles (126 lin ft eaves/rakes) + 2 ridge-cap bundles (34 lin ft) = 37 bundles total"
            )
        )
    }

    private fun lab4(lang: String) = when (lang) {
        "es" -> LocalizedLabContent(
            "Lab 4: Doblado EMT y curva 90°",
            "Aprendizaje eléctrico (MEP)",
            "Tender tubo EMT 3/4\", librar obstáculo de 5\" a 30\" del tablero y subir curva 90° de 18\".",
            listOf(
                "Distancia entre dobleces a 30° (mult. 2.00)" to "5\" × 2.00 = 10\" centro a centro",
                "Encogimiento (shrink) de offset 5\" a 30°" to "5\" × 0.25\" = 1-1/4\"",
                "Marca #1 medida desde el conector" to "30\" + 1-1/4\" − 10\" = 21-1/4\"",
                "Marca para subida 90° de 18\" (descuento 6\")" to "18\" − 6\" = 12\""
            )
        )
        "fr" -> LocalizedLabContent(
            "Labo 4 : Coudage EMT & remontée 90°",
            "Électricité (MEP)",
            "Passer un tube EMT 3/4\" autour d'un obstacle de 5\" à 30\" du tableau, puis remontée 90° de 18\".",
            listOf(
                "Entraxe à 30° (coeff. 2,00)" to "5\" × 2,00 = 10\"",
                "Rétrécissement total à 30°" to "5\" × 0,25\" = 1-1/4\"",
                "Repère #1 depuis le boîtier" to "30\" + 1-1/4\" − 10\" = 21-1/4\"",
                "Repère coude 90° de 18\" (retrait 6\")" to "18\" − 6\" = 12\""
            )
        )
        "de" -> LocalizedLabContent(
            "Labor 4: EMT-Rohrbiegung & 90°-Bogen",
            "Elektro-Ausbildung (MEP)",
            "3/4\"-EMT um 5\"-Hindernis (30\" vom Kasten) führen, danach 18\" 90°-Aufbiegung.",
            listOf(
                "Biegeabstand bei 30° (Faktor 2,00)" to "5\" × 2,00 = 10\"",
                "Verkürzung (Shrink) bei 30°" to "5\" × 0,25\" = 1-1/4\"",
                "Marke #1 ab Anschluss" to "30\" + 1-1/4\" − 10\" = 21-1/4\"",
                "Marke für 18\" 90°-Bogen (6\" Abzug)" to "18\" − 6\" = 12\""
            )
        )
        "pt" -> LocalizedLabContent(
            "Lab 4: Curvatura EMT e 90°",
            "Elétrica industrial (MEP)",
            "Passar eletroduto EMT 3/4\" sobre obstáculo de 5\" a 30\" do quadro, mais subida 90° de 18\".",
            listOf(
                "Distância entre curvas a 30° (mult. 2,00)" to "5\" × 2,00 = 10\"",
                "Encolhimento total a 30°" to "5\" × 0,25\" = 1-1/4\"",
                "Marca #1 a partir do conector" to "30\" + 1-1/4\" − 10\" = 21-1/4\"",
                "Marca subida 90° de 18\" (take-up 6\")" to "18\" − 6\" = 12\""
            )
        )
        "vi" -> LocalizedLabContent(
            "Bài 4: Uốn ống EMT & co 90°",
            "Điện công trình (MEP)",
            "Đi ống EMT 3/4\" vượt vật cản 5\" cách tủ 30\", sau đó bẻ co đứng 90° cao 18\".",
            listOf(
                "Khoảng cách giữa 2 điểm uốn 30°" to "5\" × 2.00 = 10\"",
                "Độ co ngắn tổng ở góc 30°" to "5\" × 0.25\" = 1-1/4\"",
                "Vạch đánh dấu #1 từ hộp điện" to "30\" + 1-1/4\" − 10\" = 21-1/4\"",
                "Vạch bẻ co 90° cao 18\" (trừ 6\")" to "18\" − 6\" = 12\""
            )
        )
        "zh" -> LocalizedLabContent(
            "实训4：EMT 电管偏移弯与 90° 立弯",
            "电气学徒实训 (MEP)",
            "沿墙敷设 3/4\" EMT 管，距配电箱 30\" 处绕过 5\" 障碍，再做 18\" 垂直 90° 立弯。",
            listOf(
                "30° 偏移弯两点中心距（系数 2.00）" to "5\" × 2.00 = 10\"",
                "5\" 偏移在 30° 时的总收缩量" to "5\" × 0.25\" = 1-1/4\"",
                "距箱体接口处第一弯划线位置" to "30\" + 1-1/4\" − 10\" = 21-1/4\"",
                "18\" 90° 立弯划线（扣除 6\" 弯管器量）" to "18\" − 6\" = 12\""
            )
        )
        "tl" -> LocalizedLabContent(
            "Lab 4: EMT Offset at 90° Stub-Up",
            "Electrical (MEP)",
            "Maglagay ng 3/4\" EMT sa 5\" obstruction (30\" mula sa box), tapos 18\" 90° stub-up.",
            listOf(
                "Bend-to-bend spacing sa 30° (mult. 2.00)" to "5\" × 2.00 = 10\"",
                "Total conduit shrink sa 30°" to "5\" × 0.25\" = 1-1/4\"",
                "Bend Mark #1 mula sa box" to "30\" + 1-1/4\" − 10\" = 21-1/4\"",
                "Marka para sa 18\" 90° stub (6\" take-up)" to "18\" − 6\" = 12\""
            )
        )
        "pl" -> LocalizedLabContent(
            "Lab 4: Gięcie rur EMT i kolano 90°",
            "Elektryka (MEP)",
            "Poprowadź rurę 3/4\" EMT nad przeszkodą 5\" (30\" od skrzynki) i wykonaj pion 90° na 18\".",
            listOf(
                "Rozstaw gięć przy 30° (mnożnik 2,00)" to "5\" × 2,00 = 10\"",
                "Skurcz rury przy 30°" to "5\" × 0,25\" = 1-1/4\"",
                "Znak gięcia #1 od złączki" to "30\" + 1-1/4\" − 10\" = 21-1/4\"",
                "Znak dla kolana 90° wys. 18\" (odjęcie 6\")" to "18\" − 6\" = 12\""
            )
        )
        "it" -> LocalizedLabContent(
            "Lab 4: Piegatura EMT e curva 90°",
            "Elettricisti (MEP)",
            "Posa tubo 3/4\" EMT oltre ostacolo da 5\" a 30\" dal quadro, poi salita 90° di 18\".",
            listOf(
                "Distanza tra pieghe a 30° (coeff. 2,00)" to "5\" × 2,00 = 10\"",
                "Accorciamento totale a 30°" to "5\" × 0,25\" = 1-1/4\"",
                "Segno #1 dal connettore" to "30\" + 1-1/4\" − 10\" = 21-1/4\"",
                "Segno curva 90° da 18\" (scarico 6\")" to "18\" − 6\" = 12\""
            )
        )
        "ja" -> LocalizedLabContent(
            "実習4：EMT電線管オフセット・90°曲げ",
            "電気工事（MEP）",
            "3/4\" EMT管で箱から30\"先の5\"障害物をかわし、18\"の90°立ち上げを行う。",
            listOf(
                "30°オフセットの曲げ間隔（倍率2.00）" to "5\" × 2.00 = 10\"",
                "30°曲げ時の縮み代（シュリンク）" to "5\" × 0.25\" = 1-1/4\"",
                "ボックス端から1つ目のマーキング位置" to "30\" + 1-1/4\" − 10\" = 21-1/4\"",
                "18\" 90°立ち上げ位置（控え6\"）" to "18\" − 6\" = 12\""
            )
        )
        else -> LocalizedLabContent(
            "Lab 4: EMT Conduit Offset & 90° Stub-Up",
            "Electrical Apprenticeship (MEP)",
            "Run 3/4\" EMT along a block wall, clear a 5\" obstruction 30\" from the panel box, then pull an 18\" vertical 90° stub-up.",
            listOf(
                "Using 30° bends (mult = 2.00, shrink = 1/4\"/in), what is bend-to-bend spacing?" to "5\" × 2.00 = 10\" center-to-center between Bend #1 and Bend #2",
                "What is total conduit shrink for a 5\" offset at 30°?" to "5\" × 0.25\" = 1-1/4\" total shrink",
                "Where is Bend Mark #1 measured from the box connector end?" to "30\" + 1-1/4\" (shrink) − 10\" (spacing) = 21-1/4\"",
                "Standard 3/4\" EMT bender take-up is 6\". Where do you mark for an 18\" 90° stub?" to "18\" − 6\" = 12\" hook-to-arrow mark"
            )
        )
    }

    private fun lab5(lang: String) = when (lang) {
        "es" -> LocalizedLabContent(
            "Lab 5: Costos, carga laboral y margen",
            "Gestión de construcción",
            "Materiales $12,400 + cuadrilla de 3 personas × 3 días (8 h/día) a $34/h + 28% carga. Meta: 25% margen bruto.",
            listOf(
                "Tarifa cargada por trabajador ($34 × 1.28)" to "$43.52 / h",
                "Costo laboral total (72 h × $43.52)" to "$3,133.44",
                "Costo directo total (material + mano de obra)" to "$15,533.44 punto de equilibrio",
                "Precio al cliente para 25% MARGEN (÷ 0.75)" to "$20,711.25 (25% markup solo da 20% margen)"
            )
        )
        "fr" -> LocalizedLabContent(
            "Labo 5 : Coût, charges & marge brute",
            "Gestion de chantier",
            "Matériaux 12 400 $ + 3 ouvriers × 3 jours (8 h) à 34 $/h + 28 % charges. Objectif : 25 % de marge.",
            listOf(
                "Taux horaire chargé (34 × 1,28)" to "43,52 $ / h",
                "Coût main-d'œuvre (72 h)" to "3 133,44 $",
                "Coût direct total" to "15 533,44 $ (seuil de rentabilité)",
                "Prix client pour 25 % MARGE (÷ 0,75)" to "20 711,25 $ (marge ≠ majoration)"
            )
        )
        "de" -> LocalizedLabContent(
            "Labor 5: Kalkulation & Gewinnmarge",
            "Baumanagement (Hochschule)",
            "Material 12.400 $ + 3 Arbeiter × 24 h à 34 $/h + 28 % Lohnnebenkosten. Ziel: 25 % Rohmarge.",
            listOf(
                "Belasteter Stundensatz (34 × 1,28)" to "43,52 $ / h",
                "Lohnkosten gesamt (72 h)" to "3.133,44 $",
                "Direkte Selbstkosten gesamt" to "15.533,44 $",
                "Angebotspreis für 25 % MARGE (÷ 0,75)" to "20.711,25 $ (25 % Aufschlag = nur 20 % Marge)"
            )
        )
        "pt" -> LocalizedLabContent(
            "Lab 5: Custo, encargos e margem",
            "Gestão de obras",
            "Materiais $12.400 + 3 profissionais × 24 h a $34/h + 28% encargos. Meta: 25% margem bruta.",
            listOf(
                "Taxa horária carregada ($34 × 1,28)" to "$43,52 / h",
                "Custo total de mão de obra (72 h)" to "$3.133,44",
                "Custo direto total" to "$15.533,44 (ponto de equilíbrio)",
                "Preço final p/ 25% MARGEM (÷ 0,75)" to "$20.711,25 (markup ≠ margem)"
            )
        )
        "vi" -> LocalizedLabContent(
            "Bài 5: Giá vốn, chi phí nhân công & lãi",
            "Quản lý xây dựng",
            "Vật tư $12,400 + 3 thợ × 24 giờ × $34/h + 28% phụ phí. Mục tiêu biên lợi nhuận gộp 25%.",
            listOf(
                "Đơn giá giờ công thực tế ($34 × 1.28)" to "$43.52 / giờ",
                "Tổng chi phí nhân công (72 giờ)" to "$3,133.44",
                "Tổng giá vốn trực tiếp" to "$15,533.44 (hòa vốn)",
                "Giá báo khách để đạt BIÊN 25% (÷ 0.75)" to "$20,711.25 (khác với cộng thêm 25%)"
            )
        )
        "zh" -> LocalizedLabContent(
            "实训5：成本核算、用工附加费与毛利率",
            "工程管理（高校）",
            "材料 $12,400，3 人工作 3 天（每天 8 小时），基础时薪 $34 加 28% 社保保险附加。目标毛利率 25%。",
            listOf(
                "计算含附加费的综合时薪（$34 × 1.28）" to "$43.52 / 小时",
                "总人工成本（72 小时 × $43.52）" to "$3,133.44",
                "总直接成本（材料 + 综合人工）" to "$15,533.44（盈亏平衡）",
                "25% 毛利率报价（成本 ÷ 0.75）vs 加价 25%" to "$20,711.25（加价25%实际毛利仅20%）"
            )
        )
        "tl" -> LocalizedLabContent(
            "Lab 5: Job Costing at Profit Margin",
            "Construction Management",
            "$12,400 materyales + 3 tao × 24 oras sa $34/hr + 28% burden. Target: 25% gross margin.",
            listOf(
                "Burdened hourly rate ($34 × 1.28)" to "$43.52 / hr",
                "Total crew labor (72 hrs)" to "$3,133.44",
                "Total direct job cost" to "$15,533.44 break-even",
                "Bid para sa 25% MARGIN (÷ 0.75)" to "$20,711.25 (iba sa 25% markup)"
            )
        )
        "pl" -> LocalizedLabContent(
            "Lab 5: Kosztorys, narzuty i marża",
            "Zarządzanie budową",
            "Materiały 12 400 $ + 3 pracowników × 24 h × 34 $/h + 28% narzutu. Cel: 25% marży brutto.",
            listOf(
                "Stawka obciążona (34 × 1,28)" to "43,52 $ / h",
                "Łączny koszt robocizny (72 h)" to "3 133,44 $",
                "Całkowity koszt bezpośredni" to "15 533,44 $ (próg opłacalności)",
                "Cena dla 25% MARŻY (÷ 0,75)" to "20 711,25 $ (narzut ≠ marża)"
            )
        )
        "it" -> LocalizedLabContent(
            "Lab 5: Costi, oneri e margine lordo",
            "Gestione cantiere",
            "Materiali 12.400 $ + 3 operai × 24 h a 34 $/h + 28% oneri. Obiettivo: 25% margine lordo.",
            listOf(
                "Costo orario carico (34 × 1,28)" to "43,52 $ / h",
                "Manodopera totale (72 h)" to "3.133,44 $",
                "Costo diretto totale" to "15.533,44 $ (pareggio)",
                "Offerta per 25% MARGINE (÷ 0,75)" to "20.711,25 $ (margine ≠ ricarico)"
            )
        )
        "ja" -> LocalizedLabContent(
            "実習5：原価計算・労務諸掛・粗利率",
            "施工管理（大学・専門）",
            "材料費$12,400、3名×3日（24時間）、基準$34/h＋諸掛28%。目標粗利率25%。",
            listOf(
                "諸掛込み時間単価（$34 × 1.28）" to "$43.52 / 時間",
                "総労務費（72時間）" to "$3,133.44",
                "直接工事原価合計" to "$15,533.44（損益分岐）",
                "粗利率25%の見積価格（÷ 0.75）" to "$20,711.25（上乗せ25%は粗利20%）"
            )
        )
        else -> LocalizedLabContent(
            "Lab 5: Job Costing, Labor Burden & Margin Analysis",
            "Construction Management (College)",
            "Estimate a $12,400 materials package with a 3-person crew working 3 days (8 hr/day) at $34/hr base wage plus 28% payroll burden. Target a 25% gross profit margin.",
            listOf(
                "Calculate the burdened hourly labor rate per worker ($34 × 1.28)" to "$34.00 × 1.28 = $43.52 / hr loaded rate per worker",
                "Compute total crew labor cost (3 workers × 24 hrs × $43.52)" to "72 crew-hrs × $43.52 = $3,133.44 total labor cost",
                "Find total direct job cost (materials + burdened crew labor)" to "$12,400.00 + $3,133.44 = $15,533.44 break-even direct cost",
                "Calculate client bid price for a 25% GROSS MARGIN (Cost ÷ 0.75) vs. 25% markup" to "25% Margin Bid = $20,711.25 (25% markup only yields $19,416.80 = 20% margin!)"
            )
        )
    }

    private fun lab6(lang: String) = when (lang) {
        "es" -> LocalizedLabContent(
            "Lab 6: Luz de viguetas y código escalera",
            "Estructura y códigos IRC",
            "Piso de 28' × 36' con viga central (luz libre 14'), viguetas #2 SPF 2×10 a 16\" OC (máx 15'-5\") y escalera de 105\".",
            listOf(
                "Verificar si 2×10 @ 16\" OC cumple luz libre de 14'-0\"" to "PASA — 14'-0\" ≤ máx IRC R502.3.1(2) (15'-5\")",
                "Viguetas (incl. cabeceras), viga borde y largo de compra (36' largo)" to "28 × 2 = 56 viguetas (ya incluye las 2 cabeceras por mitad; no duplicar) + 72' viga borde (solo 2 × 36'). Pedir madera de 16' para apoyo ≥1-1/2\" en cada extremo y traslape central (no 14'-0\" exacto)",
                "Hojas OSB 4×8 para subpiso (+10% desp.)" to "1,008 ÷ 32 × 1.10 = 35 hojas",
                "Escalera 105\" (14 contrahuellas, huella 10-1/4\")" to "7.50\" R (≤7.75\" ok) · 10.25\" T · Run 11' 1-1/4\""
            )
        )
        "fr" -> LocalizedLabContent(
            "Labo 6 : Portée solives & code escalier",
            "Structure & normes IRC",
            "Plancher 28' × 36' (portée libre 14'), solives #2 SPF 2×10 à 16\" OC (max 15'-5\") et escalier 105\".",
            listOf(
                "Conformité 2×10 @ 16\" OC sur 14'-0\"" to "OK — sous le max 15'-5\" (IRC R502.3.1(2))",
                "Solives (solives d'extrémité incluses), solive de rive et longueur d'achat" to "28 × 2 = 56 solives (inclut déjà les 2 solives d'extrémité par moitié ; ne pas doubler) + 72' solive de rive (2 × 36' seulement). Commander du 16' pour appui ≥1-1/2\" chaque bout et recouvrement central (jamais 14'-0\" pile)",
                "Panneaux OSB 4×8 (+10 % perte)" to "1 008 ÷ 32 × 1,10 = 35 panneaux",
                "Vérification escalier 105\" (14 hauteurs)" to "7,50\" R · 10,25\" T · Reculement 11' 1-1/4\""
            )
        )
        "de" -> LocalizedLabContent(
            "Labor 6: Deckenbalken & Treppencode",
            "Statik & Bauvorschriften",
            "Holzdecke 28' × 36' (14' lichte Spannweite), #2 SPF 2×10 @ 16\" OC (max. 15'-5\") sowie 105\"-Treppe prüfen.",
            listOf(
                "Reicht 2×10 @ 16\" OC für 14'-0\" Spannweite?" to "OK — unter 15'-5\" (IRC R502.3.1(2))",
                "Balken (inkl. Endbalken), Randbohle & Einkaufslänge (36')" to "28 × 2 = 56 Balken (enthält bereits die 2 Endbalken je Hälfte — nicht doppelt zählen) + 72' Randbohle (nur 2 × 36'). 16'-Ware bestellen für ≥1-1/2\" Auflager je Ende & Überlappung (nicht genau 14'-0\")",
                "OSB-Platten 4×8 (+10 % Verschnitt)" to "1.008 ÷ 32 × 1,10 = 35 Platten",
                "Treppenprüfung 105\" (14 Steigungen)" to "7,50\" R · 10,25\" T · Lauf 11' 1-1/4\""
            )
        )
        "pt" -> LocalizedLabContent(
            "Lab 6: Vão de vigas e norma escada",
            "Estruturas e códigos IRC",
            "Piso 28' × 36' (vão livre 14'), vigotas #2 SPF 2×10 @ 16\" OC (máx 15'-5\") e escada de 105\".",
            listOf(
                "Verificar 2×10 @ 16\" OC em vão de 14'-0\"" to "APROVADO — abaixo de 15'-5\" (IRC R502.3.1(2))",
                "Vigotas (c/ extremidades), viga de borda e compra (36')" to "28 × 2 = 56 vigotas (já inclui as 2 vigotas de extremidade por metade; sem contagem dupla) + 72' viga de borda (só 2 × 36'). Pedir peças de 16' p/ apoio ≥1-1/2\" em cada ponta e traspasse central (não 14'-0\" exato)",
                "Chapas OSB 4×8 (+10% perda)" to "1.008 ÷ 32 × 1,10 = 35 chapas",
                "Escada 105\" (14 espelhos / 10-1/4\" piso)" to "7,50\" R · Run total 11' 1-1/4\""
            )
        )
        "vi" -> LocalizedLabContent(
            "Bài 6: Nhịp dầm sàn & Chuẩn cầu thang",
            "Kết cấu & Tiêu chuẩn IRC",
            "Sàn 28' × 36' (nhịp thông thủy 14'), dầm 2×10 @ 16\" OC (tối đa 15'-5\") và kiểm tra thang cao 105\".",
            listOf(
                "Kiểm tra 2×10 @ 16\" OC cho nhịp 14'-0\"" to "ĐẠT — dưới mức 15'-5\" (IRC R502.3.1(2))",
                "Số dầm (gồm dầm đầu), dầm biên & chiều dài đặt mua (36')" to "28 × 2 = 56 dầm (đã tính 2 dầm đầu mỗi bên, không đếm trùng) + 72' dầm biên (chỉ 2 × 36'). Đặt cây dài 16' để đủ gối đỡ ≥1-1/2\" mỗi đầu và nối chồng giữa (không dùng đúng 14'-0\")",
                "Tấm OSB 4×8 (+10% hao hụt)" to "1,008 ÷ 32 × 1.10 = 35 tấm",
                "Chuẩn thang 105\" (14 bậc, mặt 10-1/4\")" to "7.50\" R · Dài ngang 11' 1-1/4\""
            )
        )
        "zh" -> LocalizedLabContent(
            "实训6：楼板搁栅跨度与楼梯规范核验",
            "结构框架与建筑规范",
            "28' × 36' 楼盖（中梁支撑净跨 14'），采用 2×10 @ 16\" OC（最大允许 15'-5\"），核验 105\" 楼梯。",
            listOf(
                "2×10 @ 16\" OC 能否满足 14'-0\" 净跨？" to "通过 — 小于 IRC R502.3.1(2) 上限 15'-5\"",
                "沿 36' 长度两侧搁栅数、封边梁及选材长度" to "28 × 2 = 56 根搁栅（已含每半侧 2 根端头搁栅，切勿重复计算）+ 72' 封边梁（仅 2 × 36' 两侧）。应订购 16' 木料以留出两端 ≥1-1/2\" 支承及中梁搭接余量（不可恰好 14'-0\"）",
                "28' × 36' 楼面需 4×8 OSB 板（+10%）" to "1,008 ÷ 32 × 1.10 = 35 张",
                "105\" 楼梯（14 级踢脚、10-1/4\" 踏面）合规性" to "7.50\" R（合规）· 总水平长 11' 1-1/4\""
            )
        )
        "tl" -> LocalizedLabContent(
            "Lab 6: Joist Span at Stair Code Check",
            "Structural at Codes",
            "28' × 36' floor (14' clear span), #2 SPF 2×10 @ 16\" OC (max 15'-5\"), at 105\" stair rise.",
            listOf(
                "Pasok ba ang 2×10 @ 16\" OC sa 14'-0\" span?" to "PASS — mababa sa 15'-5\" max (IRC R502.3.1(2))",
                "Bilang ng joists (kasama end joists), rim board at stock length (36')" to "28 × 2 = 56 joists (kasama na ang 2 end joists bawat kalahati — huwag doblehin) + 72' rim board (2 × 36' sides lang). Umorder ng 16' stock para sa ≥1-1/2\" bearing bawat dulo at lap sa center beam (hindi eksaktong 14'-0\")",
                "Ilang 4×8 OSB subfloor sheets (+10%)?" to "1,008 ÷ 32 × 1.10 = 35 sheets",
                "Stair code check para sa 105\" (14 risers)" to "7.50\" R · 10-1/4\" T · 11' 1-1/4\" run"
            )
        )
        "pl" -> LocalizedLabContent(
            "Lab 6: Rozpiętość belek i kod schodów",
            "Konstrukcja i normy",
            "Strop 28' × 36' (14' w świetle), belki 2×10 @ 16\" OC (maks. 15'-5\") oraz schody 105\".",
            listOf(
                "Czy 2×10 @ 16\" OC przechodzi dla 14'-0\"?" to "TAK — poniżej limitu 15'-5\" (IRC R502.3.1(2))",
                "Liczba belek (z skrajnymi), belka obwodowa i długość handlowa (36')" to "28 × 2 = 56 belek (zawiera już po 2 belki skrajne na stronę — nie liczyć podwójnie) + 72' belki obwodowej (tylko 2 × 36'). Zamów tarcicę 16' na oparcie ≥1-1/2\" z każdej strony i zakład na podciągu (nie dokładnie 14'-0\")",
                "Płyty OSB 4×8 (+10% zapasu)" to "1 008 ÷ 32 × 1,10 = 35 płyt",
                "Norma schodów 105\" (14 podstopnic)" to "7,50\" R · Bieg 11' 1-1/4\""
            )
        )
        "it" -> LocalizedLabContent(
            "Lab 6: Luce travetti e norme scala",
            "Strutture e codici IRC",
            "Solaio 28' × 36' (luce netta 14'), travetti 2×10 @ 16\" OC (max 15'-5\") e scala da 105\".",
            listOf(
                "2×10 @ 16\" OC verifica una luce di 14'-0\"?" to "OK — sotto il limite 15'-5\" (IRC R502.3.1(2))",
                "Travetti (incl. di testata), fascia perimetrale e lunghezza d'ordine (36')" to "28 × 2 = 56 travetti (include già i 2 travetti di testata per metà; non raddoppiare) + 72' fascia perimetrale (solo 2 × 36'). Ordinare legname da 16' per appoggio ≥1-1/2\" per lato e sormonto centrale (non 14'-0\" esatti)",
                "Pannelli OSB 4×8 (+10% sfrido)" to "1.008 ÷ 32 × 1,10 = 35 pannelli",
                "Verifica scala 105\" (14 alzate)" to "7,50\" R · Ingombro 11' 1-1/4\""
            )
        )
        "ja" -> LocalizedLabContent(
            "実習6：床根太スパン・階段法規確認",
            "構造・建築法規",
            "28'×36'床（純スパン14'）、2×10@16\"OC（最大15'-5\"）、階高105\"の階段を検証。",
            listOf(
                "14'-0\"スパンで2×10@16\"OCは適合か？" to "適合 — IRC R502.3.1(2) 上限15'-5\"以内",
                "根太本数（端根太込み）・リムボード・発注材長（36'）" to "28 × 2 = 56本（各半分の端根太2本を含むため重複計上しない）＋リムボード72'（2×36'側のみ）。両端≥1-1/2\"掛かり代・中央重ね代のため16'材を発注（14'-0\"丁度は不可）",
                "4×8 OSB床合板の必要枚数（+10%）" to "1,008 ÷ 32 × 1.10 = 35枚",
                "105\"階段（蹴上14段・踏面10-1/4\"）" to "7.50\" R（適合）・水平長11' 1-1/4\""
            )
        )
        else -> LocalizedLabContent(
            "Lab 6: Floor Joist Span & Stair Code Verification",
            "Structural Framing & Building Codes",
            "Frame a 28' × 36' residential floor deck (14'-0\" clear span to center beam) using #2 SPF 2×10 joists at 16\" OC (max 15'-5\" per IRC R502.3.1), plus inspect a 105\" stair rise.",
            listOf(
                "Verify whether #2 SPF 2×10 @ 16\" OC passes a 14'-0\" clear span (40 psf live / 10 psf dead)" to "PASS — 14'-0\" span is safely under the 15'-5\" IRC R502.3.1(2) maximum",
                "Count joists, rim board, and stock length for both 14' halves along the 36' length (16\" OC)" to "((36 × 12) ÷ 16 + 1) × 2 halves = 28 × 2 = 56 joists (already includes the 2 end joists per half — do NOT double-count end joists) + 72' rim board (36' × 2 sides only). Order 16' stock to allow ≥1-1/2\" bearing each end plus center-beam lap/trim (not exact 14'-0\")",
                "Calculate 4'×8' subfloor tongue-and-groove sheets for 28' × 36' + 10% waste" to "1,008 sq ft ÷ 32 = 31.5 sheets → × 1.10 = 35 sheets (4x8 T&G OSB)",
                "Check stair code for 105\" total rise with 14 risers vs. 13 treads at 10-1/4\" unit run" to "105\" ÷ 14 = 7.50\" riser (≤ 7-3/4\" IRC max PASS) · 10-1/4\" tread (≥ 10\" min PASS) · Total run = 13 × 10.25\" = 133.25\" (11' 1-1/4\")"
            )
        )
    }
}
