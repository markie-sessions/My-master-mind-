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
            "Vaciar una losa de garaje de 24' × 30' y 4\" de espesor con borde reforzado de 12\"×12\". Incluir 10% de desperdicio.",
            listOf(
                "Volumen plano de concreto (yd³) antes de desperdicio" to "24 × 30 × (4/12) = 240 ft³ ÷ 27 = 8.89 yd³",
                "Sumar 10% de desperdicio y redondear al 1/2 yd³" to "8.89 × 1.10 = 9.78 → Pedir 10.0 yd³",
                "Diagonal de escuadra 3-4-5 en esquinas de 24' × 30'" to "√(24² + 30²) = √1476 = 38.42' = 38' 5\"",
                "Varillas #4 de 20' para parrilla a 24\" OC (traslape 12\")" to "759.5' + 29' traslapes = 788.5' ÷ 20' = 40 varillas"
            )
        )
        "fr" -> LocalizedLabContent(
            "Labo 1 : Dalle béton & fondations",
            "Béton & fondations",
            "Couler une dalle de garage 24' × 30' épaisseur 4\" avec bêches 12\"×12\". Prévoir 10 % de perte.",
            listOf(
                "Volume net de dalle (cu yd) avant perte" to "24 × 30 × (4/12) = 240 cu ft ÷ 27 = 8,89 cu yd",
                "Ajouter 10 % et arrondir au 1/2 cu yd" to "8,89 × 1,10 = 9,78 → Commander 10,0 cu yd",
                "Diagonale d'équerrage 3-4-5 (24' × 30')" to "√(24² + 30²) = 38,42' = 38' 5\"",
                "Barres #4 de 20' (maille 24\" OC, recouvrement 12\")" to "788,5' ÷ 20' = 40 barres"
            )
        )
        "de" -> LocalizedLabContent(
            "Labor 1: Bodenplatte & Fundament",
            "Beton & Gründung",
            "Garagenplatte 24' × 30', 4\" stark mit 12\"×12\" Randverstärkung gießen. 10 % Verschnitt einplanen.",
            listOf(
                "Netto-Betonvolumen (cu yd) vor Verschnitt" to "24 × 30 × (4/12) = 240 cu ft ÷ 27 = 8,89 cu yd",
                "Plus 10 % Verschnitt, auf 0,5 cu yd runden" to "8,89 × 1,10 = 9,78 → 10,0 cu yd bestellen",
                "3-4-5 Diagonalprüfung für 24' × 30'" to "√(24² + 30²) = 38,42 ft = 38' 5\"",
                "Anzahl 20'-Stäbe #4 Bewehrung (24\" OC, 12\" Stoß)" to "788,5' ÷ 20' = 40 Stäbe"
            )
        )
        "pt" -> LocalizedLabContent(
            "Lab 1: Laje de concreto e sapata",
            "Concreto e fundações",
            "Concretar laje de garagem 24' × 30' com 4\" e borda 12\"×12\". Incluir 10% de perda.",
            listOf(
                "Volume plano de concreto (yd³) sem perda" to "24 × 30 × (4/12) = 240 ft³ ÷ 27 = 8,89 yd³",
                "Adicionar 10% e arredondar para 1/2 yd³" to "8,89 × 1,10 = 9,78 → Pedir 10,0 yd³",
                "Diagonal de esquadro 3-4-5 (24' × 30')" to "√(24² + 30²) = 38,42' = 38' 5\"",
                "Barras #4 de 20' na malha 24\" OC (traspasse 12\")" to "788,5' ÷ 20' = 40 barras"
            )
        )
        "vi" -> LocalizedLabContent(
            "Bài 1: Sàn bê tông & móng",
            "Bê tông & Nền móng",
            "Đổ sàn gara 24' × 30' dày 4\" với mép dày 12\"×12\". Tính thêm 10% hao hụt.",
            listOf(
                "Thể tích bê tông thực (cu yd)" to "24 × 30 × (4/12) = 240 ÷ 27 = 8.89 cu yd",
                "Cộng 10% hao hụt, làm tròn 0.5 cu yd" to "8.89 × 1.10 = 9.78 → Đặt 10.0 cu yd",
                "Đường chéo vuông góc 3-4-5 (24' × 30')" to "√(24² + 30²) = 38.42' = 38' 5\"",
                "Số cây thép #4 dài 20' (lưới 24\" OC, nối 12\")" to "788.5' ÷ 20' = 40 cây"
            )
        )
        "zh" -> LocalizedLabContent(
            "实训1：混凝土地坪与基础算量",
            "混凝土与基础",
            "浇筑 24' × 30' 独立车库地坪，厚 4\"，边缘加厚 12\"×12\"，含 10% 损耗。",
            listOf(
                "计算不含损耗的地坪净体积（立方码）" to "24 × 30 × (4/12) = 240 ÷ 27 = 8.89 cu yd",
                "加 10% 损耗并向上取整到 0.5 立方码" to "8.89 × 1.10 = 9.78 → 订购 10.0 cu yd",
                "3-4-5 对角线方正校核（24' × 30'）" to "√(24² + 30²) = 38.42 ft = 38' 5\"",
                "24\" 间距 #4 钢筋（20' 长，搭接 12\"）需多少根？" to "788.5' ÷ 20' = 40 根"
            )
        )
        "tl" -> LocalizedLabContent(
            "Lab 1: Concrete Slab at Footing",
            "Concrete at Pundasyon",
            "Magbuhos ng 24' × 30' garahe slab na 4\" ang kapal na may 12\"×12\" gilid. Magdagdag ng 10% waste.",
            listOf(
                "Exact volume ng slab (cu yd) bago waste" to "24 × 30 × (4/12) = 240 ÷ 27 = 8.89 cu yd",
                "Dagdag 10% waste at i-round sa 1/2 yard" to "8.89 × 1.10 = 9.78 → Umorder ng 10.0 cu yd",
                "3-4-5 diagonal squareness check (24' × 30')" to "√(24² + 30²) = 38.42' = 38' 5\"",
                "Ilang 20' #4 rebar para sa 24\" OC grid?" to "788.5' ÷ 20' = 40 piraso"
            )
        )
        "pl" -> LocalizedLabContent(
            "Lab 1: Płyta betonowa i ławy",
            "Beton i fundamenty",
            "Wylej płytę garażu 24' × 30' gr. 4\" z pogrubieniem 12\"×12\". Uwzględnij 10% zapasu.",
            listOf(
                "Objętość netto płyty (cu yd)" to "24 × 30 × (4/12) = 240 ÷ 27 = 8,89 cu yd",
                "Dodaj 10% i zaokrąglij do 0,5 cu yd" to "8,89 × 1,10 = 9,78 → Zamów 10,0 cu yd",
                "Przekątna kąta prostego 3-4-5 (24' × 30')" to "√(24² + 30²) = 38,42' = 38' 5\"",
                "Liczba prętów #4 dł. 20' (siatka 24\" OC)" to "788,5' ÷ 20' = 40 szt."
            )
        )
        "it" -> LocalizedLabContent(
            "Lab 1: Platea e fondazioni in c.a.",
            "Calcestruzzo e fondazioni",
            "Gettare una platea 24' × 30' spessore 4\" con cordolo perimetrale 12\"×12\". Considera 10% sfrido.",
            listOf(
                "Volume netto platea (cu yd)" to "24 × 30 × (4/12) = 240 ÷ 27 = 8,89 cu yd",
                "Aggiungi 10% e arrotonda a 0,5 cu yd" to "8,89 × 1,10 = 9,78 → Ordina 10,0 cu yd",
                "Verifica squadra 3-4-5 (24' × 30')" to "√(24² + 30²) = 38,42' = 38' 5\"",
                "Barre #4 da 20' (maglia 24\" OC, sormonto 12\")" to "788,5' ÷ 20' = 40 barre"
            )
        )
        "ja" -> LocalizedLabContent(
            "実習1：コンクリート土間と基礎積算",
            "コンクリート・基礎",
            "24'×30'・厚み4\"のガレージ土間（外周12\"×12\"増打）。ロス率10%を加味する。",
            listOf(
                "ロス込み前の土間体積（cu yd）" to "24 × 30 × (4/12) = 240 ÷ 27 = 8.89 cu yd",
                "10%ロスを加算し0.5 cu yd単位で丸める" to "8.89 × 1.10 = 9.78 → 10.0 cu yd 発注",
                "3-4-5法による対角線チェック（24'×30'）" to "√(24² + 30²) = 38.42 ft = 38' 5\"",
                "#4鉄筋（20'材・24\"間隔・重ね12\"）の必要本数" to "788.5' ÷ 20' = 40本"
            )
        )
        else -> LocalizedLabContent(
            "Lab 1: Concrete Slab & Footing Takeoff",
            "Concrete & Site Foundations",
            "Your crew is pouring a 24' × 30' detached garage slab at 4\" thick with thickened 12\"×12\" perimeter edges. Allow 10% waste.",
            listOf(
                "Calculate flat slab concrete volume (cu yd) before waste" to "24 × 30 × (4/12) = 240 cu ft ÷ 27 = 8.89 cu yd",
                "Add 10% field/spillage waste and round up to nearest 1/2 yard" to "8.89 × 1.10 = 9.78 → Order 10.0 cu yd",
                "Find 3-4-5 diagonal squareness check across the 24' × 30' corners" to "√(24² + 30²) = √1476 = 38.42 ft = 38' 5\"",
                "How many 20' sticks of #4 rebar are needed for a 24\" OC grid (12\" lap, 3\" edge clear)?" to "13 runs @ 29' 6\" (383.5') + 16 runs @ 23' 6\" (376') + 29' laps = 788.5' ÷ 20' = 40 sticks"
            )
        )
    }

    private fun lab2(lang: String) = when (lang) {
        "es" -> LocalizedLabContent(
            "Lab 2: Muros, montantes y escalera",
            "Carpintería y estructura",
            "Enmarcar muro exterior de 16' (altura 9', a 16\" OC) con puerta de 36\" y escalera de 108\" de subida total.",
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
            "Monter un mur de 16' (hauteur 9', 16\" OC) avec porte 36\" et escalier de 108\" de hauteur totale.",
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
            "16'-Außenwand (9' hoch, 16\" OC) mit 36\"-Tür sowie Treppe mit 108\" Geschosshöhe abbinden.",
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
            "Montar parede externa 16' (9' pé-direito, 16\" OC) com porta 36\" e escada com 108\" de altura.",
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
            "Dựng tường 16' (cao 9', 16\" OC) có cửa 36\", và tính cốn thang cho tổng chiều cao 108\".",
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
            "制作 16' 外墙（高 9'，间距 16\" OC，含 36\" 门洞），并放样总高 108\" 的楼梯斜梁。",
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
            "Magtayo ng 16' wall (9' taas, 16\" OC) na may 36\" pinto, at hagdan na 108\" ang kabuuang taas.",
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
            "Postaw ścianę 16' (wys. 9', 16\" OC) z drzwiami 36\" oraz schody o wysokości 108\".",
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
            "Telaio parete 16' (h 9', 16\" OC) con porta 36\" e scala con dislivello totale 108\".",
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
            "長さ16'・高さ9'（16\"間隔・36\"ドア付）の外壁と、階高108\"の階段桁を割り付ける。",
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
            "Frame a 16'-0\" exterior wall (9' plate height, 16\" OC) with one 36\" entry door, plus lay out stringers for a 108\" total floor-to-floor rise.",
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
            "Construir techo a dos aguas de 24' × 32' con pendiente 6/12 y aleros de 12\" (borde y hastial).",
            listOf(
                "Factor de pendiente a 6/12 (pulgadas por pie)" to "√(12² + 6²) = 13.42\" / pie",
                "Largo total del cabio común (12' + 1' alero)" to "13 × 13.416\" = 174.4\" = 14' 6-3/8\"",
                "Total de cabios comunes a 24\" OC (ambos lados)" to "(32 ÷ 2 + 1) × 2 = 34 cabios",
                "Área y paquetes de teja (3/sq + 10% desp.)" to "1,087 sq ft = 10.87 sq → 33 paquetes"
            )
        )
        "fr" -> LocalizedLabContent(
            "Labo 3 : Chevrons & bardeaux",
            "Charpente toiture",
            "Toit deux pans 24' × 32', pente 6/12, débords de 12\" (égout et pignon).",
            listOf(
                "Facteur de pente 6/12" to "√(12² + 6²) = 13,42\" / pied",
                "Longueur totale chevron (13' projection)" to "13 × 13,416\" = 14' 6-3/8\"",
                "Nombre total de chevrons à 24\" OC" to "(32 ÷ 2 + 1) × 2 = 34 chevrons",
                "Surface & paquets de bardeaux (+10 %)" to "1 087 sq ft → 33 paquets"
            )
        )
        "de" -> LocalizedLabContent(
            "Labor 3: Sparren & Dacheindeckung",
            "Dachbau & Hülle",
            "Satteldach 24' × 32', Neigung 6/12 und 12\" Trauf- & Giebelüberstand planen.",
            listOf(
                "Sparrenfaktor bei Neigung 6/12" to "√(12² + 6²) = 13,42\" pro Fuß",
                "Sparrenlänge gesamt (13' Grundmaß)" to "13 × 13,416\" = 14' 6-3/8\"",
                "Gesamtanzahl Sparren bei 24\" OC" to "(32 ÷ 2 + 1) × 2 = 34 Sparren",
                "Dachfläche & Schindelpakete (+10 %)" to "1.087 sq ft → 33 Pakete"
            )
        )
        "pt" -> LocalizedLabContent(
            "Lab 3: Caibros e telhado",
            "Cobertura e telhados",
            "Telhado duas águas 24' × 32', inclinação 6/12 e beiral/oitão de 12\".",
            listOf(
                "Fator de inclinação 6/12" to "√(12² + 6²) = 13,42\" / pé",
                "Comprimento do caibro (13' vão)" to "13 × 13,416\" = 14' 6-3/8\"",
                "Total de caibros a 24\" OC" to "(32 ÷ 2 + 1) × 2 = 34 peças",
                "Área e pacotes de telha (+10%)" to "1.087 sq ft → 33 pacotes"
            )
        )
        "vi" -> LocalizedLabContent(
            "Bài 3: Kèo mái & Ngói lợp",
            "Mái & Bao che",
            "Mái chữ A 24' × 32', độ dốc 6/12, mái đua 12\" cả hiên và đầu hồi.",
            listOf(
                "Hệ số dốc mái 6/12" to "√(12² + 6²) = 13.42\" / ft",
                "Chiều dài kèo chung (13' tổng run)" to "13 × 13.416\" = 14' 6-3/8\"",
                "Tổng số kèo 24\" OC hai bên" to "(32 ÷ 2 + 1) × 2 = 34 kèo",
                "Diện tích & kiện ngói (+10%)" to "1,087 sq ft → 33 kiện"
            )
        )
        "zh" -> LocalizedLabContent(
            "实训3：屋面椽条与瓦片算量",
            "屋面框架与防水",
            "搭建 24' × 32' 人字屋顶，坡度 6/12，水平挑檐与山墙挑出均为 12\"。",
            listOf(
                "6/12 坡度椽条斜率系数（每英尺）" to "√(12² + 6²) = 13.42\"",
                "普通椽条总长度（13' 投影）" to "13 × 13.416\" = 14' 6-3/8\"",
                "两侧 24\" OC 普通椽条总数" to "(32 ÷ 2 + 1) × 2 = 34 根",
                "屋面面积与瓦片捆数（含 10% 损耗）" to "1,087 sq ft → 33 捆"
            )
        )
        "tl" -> LocalizedLabContent(
            "Lab 3: Roof Rafters at Shingles",
            "Bubong at Shell",
            "Gumawa ng 24' × 32' gable roof na 6/12 pitch at 12\" eave & gable overhang.",
            listOf(
                "Slope factor sa 6/12 pitch" to "√(12² + 6²) = 13.42\" bawat ft",
                "Kabuuang haba ng rafter (13' run)" to "13 × 13.416\" = 14' 6-3/8\"",
                "Bilang ng rafters sa 24\" OC (2 sides)" to "(32 ÷ 2 + 1) × 2 = 34 rafters",
                "Roof area at shingle bundles (+10%)" to "1,087 sq ft → 33 bundles"
            )
        )
        "pl" -> LocalizedLabContent(
            "Lab 3: Krokwie i pokrycie dachu",
            "Więźba dachowa",
            "Dach dwuspadowy 24' × 32', spadek 6/12, okap i szczyt 12\".",
            listOf(
                "Współczynnik długości krokwi 6/12" to "√(12² + 6²) = 13,42\" / ft",
                "Długość krokwi (13' rzutu)" to "13 × 13,416\" = 14' 6-3/8\"",
                "Liczba krokwi przy 24\" OC" to "(32 ÷ 2 + 1) × 2 = 34 szt.",
                "Powierzchnia i paczki gontów (+10%)" to "1 087 sq ft → 33 paczki"
            )
        )
        "it" -> LocalizedLabContent(
            "Lab 3: Puntoni e copertura tetto",
            "Tetti e coperture",
            "Tetto a doppia falda 24' × 32', pendenza 6/12, sporto gronda e timpano 12\".",
            listOf(
                "Fattore pendenza 6/12" to "√(12² + 6²) = 13,42\" / ft",
                "Lunghezza puntone (13' proiezione)" to "13 × 13,416\" = 14' 6-3/8\"",
                "Numero puntoni a 24\" OC" to "(32 ÷ 2 + 1) × 2 = 34 puntoni",
                "Area e pacchi tegole (+10%)" to "1.087 sq ft → 33 pacchi"
            )
        )
        "ja" -> LocalizedLabContent(
            "実習3：垂木長と屋根材積算",
            "屋根組・外装",
            "24'×32'切妻屋根（勾配6/12・軒出/ケラバ各12\"）の垂木と屋根材を算出。",
            listOf(
                "6/12勾配の垂木係数（1フィート当たり）" to "√(12² + 6²) = 13.42\"",
                "共通垂木の全長（13'投影）" to "13 × 13.416\" = 14' 6-3/8\"",
                "両側24\"間隔の垂木総本数" to "(32 ÷ 2 + 1) × 2 = 34本",
                "屋根面積とシングルバンドル数（+10%）" to "1,087 sq ft → 33バンドル"
            )
        )
        else -> LocalizedLabContent(
            "Lab 3: Roof Rafters & Shingle Estimating",
            "Roof Framing & Exterior Shell",
            "Build a 24' wide × 32' long gable roof with a 6/12 pitch and 12\" horizontal eave & gable overhangs.",
            listOf(
                "Find common rafter slope factor (inches of rafter per foot of run) at 6/12" to "√(12² + 6²) = √180 = 13.42\" per ft of run",
                "Calculate overall common rafter length (12' run + 1' overhang = 13' total run)" to "13 × 13.416\" = 174.4\" = 14' 6-3/8\" overall (deduct half ridge)",
                "Count total common rafters at 24\" OC along both 32' sides" to "(32 ÷ 2 + 1) × 2 sides = 17 × 2 = 34 common rafters",
                "Calculate roof surface area and shingle bundles (3 bundles/sq + 10% waste)" to "988 sq ft + 10% = 1,087 sq ft (10.87 sq) → 33 bundles"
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
            "Piso de 28' × 36' con viga central (luz 14'), viguetas #2 SPF 2×10 a 16\" OC (máx 15'-5\") y escalera de 105\".",
            listOf(
                "Verificar si 2×10 @ 16\" OC cumple luz de 14'" to "PASA — 14'-0\" ≤ máx IRC R502.3.1 (15'-5\")",
                "Total de viguetas en ambas mitades (36' largo)" to "28 × 2 = 56 viguetas (+ 72' viga borde)",
                "Hojas OSB 4×8 para subpiso (+10% desp.)" to "1,008 ÷ 32 × 1.10 = 35 hojas",
                "Escalera 105\" (14 contrahuellas, huella 10-1/4\")" to "7.50\" R (≤7.75\" ok) · 10.25\" T · Run 11' 1-1/4\""
            )
        )
        "fr" -> LocalizedLabContent(
            "Labo 6 : Portée solives & code escalier",
            "Structure & normes IRC",
            "Plancher 28' × 36' (portée 14'), solives #2 SPF 2×10 à 16\" OC (max 15'-5\") et escalier 105\".",
            listOf(
                "Conformité 2×10 @ 16\" OC sur 14'-0\"" to "OK — sous le max 15'-5\" (IRC R502.3.1)",
                "Nombre total de solives (36' de long)" to "28 × 2 = 56 solives",
                "Panneaux OSB 4×8 (+10 % perte)" to "1 008 ÷ 32 × 1,10 = 35 panneaux",
                "Vérification escalier 105\" (14 hauteurs)" to "7,50\" R · 10,25\" T · Reculement 11' 1-1/4\""
            )
        )
        "de" -> LocalizedLabContent(
            "Labor 6: Deckenbalken & Treppencode",
            "Statik & Bauvorschriften",
            "Holzdecke 28' × 36' (14' Spannweite), #2 SPF 2×10 @ 16\" OC (max. 15'-5\") sowie 105\"-Treppe prüfen.",
            listOf(
                "Reicht 2×10 @ 16\" OC für 14'-0\" Spannweite?" to "OK — unter 15'-5\" (IRC R502.3.1)",
                "Gesamtzahl Balken (beide Hälften, 36')" to "28 × 2 = 56 Balken",
                "OSB-Platten 4×8 (+10 % Verschnitt)" to "1.008 ÷ 32 × 1,10 = 35 Platten",
                "Treppenprüfung 105\" (14 Steigungen)" to "7,50\" R · 10,25\" T · Lauf 11' 1-1/4\""
            )
        )
        "pt" -> LocalizedLabContent(
            "Lab 6: Vão de vigas e norma escada",
            "Estruturas e códigos IRC",
            "Piso 28' × 36' (vão 14'), vigotas #2 SPF 2×10 @ 16\" OC (máx 15'-5\") e escada de 105\".",
            listOf(
                "Verificar 2×10 @ 16\" OC em vão de 14'-0\"" to "APROVADO — abaixo de 15'-5\" (IRC)",
                "Total de vigotas (ambas metades)" to "28 × 2 = 56 vigotas",
                "Chapas OSB 4×8 (+10% perda)" to "1.008 ÷ 32 × 1,10 = 35 chapas",
                "Escada 105\" (14 espelhos / 10-1/4\" piso)" to "7,50\" R · Run total 11' 1-1/4\""
            )
        )
        "vi" -> LocalizedLabContent(
            "Bài 6: Nhịp dầm sàn & Chuẩn cầu thang",
            "Kết cấu & Tiêu chuẩn IRC",
            "Sàn 28' × 36' (nhịp 14'), dầm 2×10 @ 16\" OC (tối đa 15'-5\") và kiểm tra thang cao 105\".",
            listOf(
                "Kiểm tra 2×10 @ 16\" OC cho nhịp 14'" to "ĐẠT — dưới mức 15'-5\" (IRC)",
                "Tổng số dầm cả 2 bên (dài 36')" to "28 × 2 = 56 dầm",
                "Tấm OSB 4×8 (+10% hao hụt)" to "1,008 ÷ 32 × 1.10 = 35 tấm",
                "Chuẩn thang 105\" (14 bậc, mặt 10-1/4\")" to "7.50\" R · Dài ngang 11' 1-1/4\""
            )
        )
        "zh" -> LocalizedLabContent(
            "实训6：楼板搁栅跨度与楼梯规范核验",
            "结构框架与建筑规范",
            "28' × 36' 楼盖（中梁支撑跨度 14'），采用 2×10 @ 16\" OC（最大允许 15'-5\"），核验 105\" 楼梯。",
            listOf(
                "2×10 @ 16\" OC 能否满足 14'-0\" 净跨？" to "通过 — 小于 IRC R502.3.1 上限 15'-5\"",
                "沿 36' 长度两侧共需多少根搁栅？" to "28 × 2 = 56 根",
                "28' × 36' 楼面需 4×8 OSB 板（+10%）" to "1,008 ÷ 32 × 1.10 = 35 张",
                "105\" 楼梯（14 级踢脚、10-1/4\" 踏面）合规性" to "7.50\" R（合规）· 总水平长 11' 1-1/4\""
            )
        )
        "tl" -> LocalizedLabContent(
            "Lab 6: Joist Span at Stair Code Check",
            "Structural at Codes",
            "28' × 36' floor (14' span), #2 SPF 2×10 @ 16\" OC (max 15'-5\"), at 105\" stair rise.",
            listOf(
                "Pasok ba ang 2×10 @ 16\" OC sa 14' span?" to "PASS — mababa sa 15'-5\" max (IRC)",
                "Kabuuang joists sa 2 halves (36' haba)" to "28 × 2 = 56 joists",
                "Ilang 4×8 OSB subfloor sheets (+10%)?" to "1,008 ÷ 32 × 1.10 = 35 sheets",
                "Stair code check para sa 105\" (14 risers)" to "7.50\" R · 10-1/4\" T · 11' 1-1/4\" run"
            )
        )
        "pl" -> LocalizedLabContent(
            "Lab 6: Rozpiętość belek i kod schodów",
            "Konstrukcja i normy",
            "Strop 28' × 36' (14' przęsło), belki 2×10 @ 16\" OC (maks. 15'-5\") oraz schody 105\".",
            listOf(
                "Czy 2×10 @ 16\" OC przechodzi dla 14'?" to "TAK — poniżej limitu 15'-5\" (IRC)",
                "Łączna liczba belek na obie strony (36')" to "28 × 2 = 56 belek",
                "Płyty OSB 4×8 (+10% zapasu)" to "1 008 ÷ 32 × 1,10 = 35 płyt",
                "Norma schodów 105\" (14 podstopnic)" to "7,50\" R · Bieg 11' 1-1/4\""
            )
        )
        "it" -> LocalizedLabContent(
            "Lab 6: Luce travetti e norme scala",
            "Strutture e codici IRC",
            "Solaio 28' × 36' (luce 14'), travetti 2×10 @ 16\" OC (max 15'-5\") e scala da 105\".",
            listOf(
                "2×10 @ 16\" OC verifica una luce di 14'?" to "OK — sotto il limite 15'-5\" (IRC)",
                "Totale travetti sulle 2 campate (36')" to "28 × 2 = 56 travetti",
                "Pannelli OSB 4×8 (+10% sfrido)" to "1.008 ÷ 32 × 1,10 = 35 pannelli",
                "Verifica scala 105\" (14 alzate)" to "7,50\" R · Ingombro 11' 1-1/4\""
            )
        )
        "ja" -> LocalizedLabContent(
            "実習6：床根太スパン・階段法規確認",
            "構造・建築法規",
            "28'×36'床（スパン14'）、2×10@16\"OC（最大15'-5\"）、階高105\"の階段を検証。",
            listOf(
                "14'-0\"スパンで2×10@16\"OCは適合か？" to "適合 — IRC上限15'-5\"以内",
                "36'方向の両側合計根太本数" to "28 × 2 = 56本",
                "4×8 OSB床合板の必要枚数（+10%）" to "1,008 ÷ 32 × 1.10 = 35枚",
                "105\"階段（蹴上14段・踏面10-1/4\"）" to "7.50\" R（適合）・水平長11' 1-1/4\""
            )
        )
        else -> LocalizedLabContent(
            "Lab 6: Floor Joist Span & Stair Code Verification",
            "Structural Framing & Building Codes",
            "Frame a 28' × 36' residential floor deck (14' clear span to center beam) using #2 SPF 2×10 joists at 16\" OC (max 15'-5\" per IRC R502.3.1), plus inspect a 105\" stair rise.",
            listOf(
                "Verify whether #2 SPF 2×10 @ 16\" OC passes a 14'-0\" clear span (40 psf live / 10 psf dead)" to "PASS — 14'-0\" span is safely under the 15'-5\" IRC R502.3.1(2) maximum",
                "How many joists are needed for both 14' halves along the 36' building length (16\" OC)?" to "((36 × 12) ÷ 16 + 1) × 2 halves = 28 × 2 = 56 joists (+ 72' rim board)",
                "Calculate 4'×8' subfloor tongue-and-groove sheets for 28' × 36' + 10% waste" to "1,008 sq ft ÷ 32 = 31.5 sheets → × 1.10 = 35 sheets (4x8 T&G OSB)",
                "Check stair code for 105\" total rise with 14 risers vs. 13 treads at 10-1/4\" unit run" to "105\" ÷ 14 = 7.50\" riser (≤ 7-3/4\" IRC max PASS) · 10-1/4\" tread (≥ 10\" min PASS) · Total run = 11' 1-1/4\""
            )
        )
    }
}
