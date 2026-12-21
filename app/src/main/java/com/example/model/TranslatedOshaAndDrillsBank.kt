package com.example.model

data class OshaTalkTranslated(
    val title: String,
    val tradeTag: String,
    val bullets: List<String>
)

data class CodeDrillTranslated(
    val title: String,
    val codeRef: String,
    val prompt: String,
    val explanation: String
)

object TranslatedOshaAndDrillsBank {

    private val OSHA_TOPICS: Map<String, List<OshaTalkTranslated>> = mapOf(
        "en" to listOf(
            OshaTalkTranslated(
                title = "811 Utility Locates & Trench Shoring",
                tradeTag = "Excavation / Footings",
                bullets = listOf(
                    "Verify valid 811 ticket marks & hand-dig within 24\" of marked utilities.",
                    "Any trench 4 ft+ deep needs a ladder/egress within 25 ft laterally.",
                    "Any trench 5 ft+ deep requires sloping, benching, or trench box shoring; keep spoil 2 ft+ back from edge."
                )
            ),
            OshaTalkTranslated(
                title = "Fall Protection, Ladders & Roof Harness",
                tradeTag = "Framing / Roofing",
                bullets = listOf(
                    "Set extension ladders at 4:1 angle, extending 3 ft past upper landing & tied off.",
                    "100% fall protection at 6 ft+ for residential/commercial deck edges & roofs.",
                    "Verify guardrail top rails withstand 200 lbs outward & cover/mark all floor openings."
                )
            ),
            OshaTalkTranslated(
                title = "Concrete Silica Dust, Burns & Rebar Caps",
                tradeTag = "Concrete / Masonry",
                bullets = listOf(
                    "Use wet-cutting or HEPA dust extraction when cutting cured concrete/masonry (OSHA Table 1).",
                    "Install protective mushroom caps over all exposed vertical rebar ends.",
                    "Wear waterproof boots/gloves—wet Portland cement causes chemical burns before you feel heat."
                )
            ),
            OshaTalkTranslated(
                title = "Electrical Lockout / Tagout & GFCI",
                tradeTag = "Electrical / MEP",
                bullets = listOf(
                    "De-energize, lock, tag, and test circuit dead with a known-working tester before touching conductors.",
                    "Keep GFCI pigtail protection on all temporary cords and wet-saw outlets.",
                    "Inspect cords for nicked insulation and missing ground prongs daily."
                )
            ),
            OshaTalkTranslated(
                title = "Saws, Nailguns & Eye/Ear PPE",
                tradeTag = "Carpentry / Trim",
                bullets = listOf(
                    "Keep lower circular-saw guards unpinned & check riving knife on table saws.",
                    "Keep hands 6\"+ clear of framing nailer path; watch for knots/shiners.",
                    "Safety glasses (ANSI Z87.1) & hearing protection on before the first cut."
                )
            )
        ),
        "es" to listOf(
            OshaTalkTranslated(
                title = "Marcas 811 de Servicios y Apuntalamiento",
                tradeTag = "Excavación / Cimientos",
                bullets = listOf(
                    "Verifica marcas 811 vigentes y excava a mano dentro de 24\" de tuberías o cables marcados.",
                    "Toda zanja de 4 ft+ requiere escalera o salida a menos de 25 ft.",
                    "Toda zanja de 5 ft+ exige talud, bancal o cajón de entibado; mantén la tierra a 2 ft+ del borde."
                )
            ),
            OshaTalkTranslated(
                title = "Protección contra Caídas, Escaleras y Arnés",
                tradeTag = "Estructura / Techos",
                bullets = listOf(
                    "Coloca escaleras en ángulo 4:1, sobresaliendo 3 ft sobre el apoyo superior y amarradas.",
                    "100% protección contra caídas desde 6 ft+ en bordes de losas, cubiertas y techos.",
                    "Verifica barandas resistentes a 200 lb y tapa o señaliza toda abertura en pisos."
                )
            ),
            OshaTalkTranslated(
                title = "Polvo de Sílice, Quemaduras y Tapones de Varilla",
                tradeTag = "Concreto / Albañilería",
                bullets = listOf(
                    "Usa corte húmedo o extractor HEPA al cortar concreto curado o bloque (OSHA Tabla 1).",
                    "Coloca tapones protectores tipo hongo en todas las puntas verticales de varilla.",
                    "Usa botas y guantes impermeables: el cemento húmedo causa quemaduras químicas sin sentir calor."
                )
            ),
            OshaTalkTranslated(
                title = "Bloqueo / Etiquetado Eléctrico (LOTO) y GFCI",
                tradeTag = "Electricidad / MEP",
                bullets = listOf(
                    "Desenergiza, bloquea, etiqueta y verifica ausencia de voltaje antes de tocar conductores.",
                    "Mantén protección GFCI en todas las extensiones temporales y sierras de agua.",
                    "Revisa a diario cables cortados o clavijas sin tierra."
                )
            ),
            OshaTalkTranslated(
                title = "Sierras, Clavadoras y EPP Visual/Auditivo",
                tradeTag = "Carpintería / Acabados",
                bullets = listOf(
                    "No trabes la guarda inferior de la sierra circular y revisa la cuchilla separadora.",
                    "Mantén las manos a 6\"+ de la línea de disparo; cuidado con nudos y clavos desviados.",
                    "Lentes ANSI Z87.1 y protección auditiva puestos antes del primer corte."
                )
            )
        ),
        "fr" to listOf(
            OshaTalkTranslated(
                title = "Repérage Réseaux 811 & Blindage de Tranchées",
                tradeTag = "Terrassement / Fondations",
                bullets = listOf(
                    "Vérifiez le marquage des réseaux et creusez à la main à moins de 60 cm (24\").",
                    "Toute tranchée de 1,2 m+ (4 pi) exige une échelle à moins de 7,5 m.",
                    "À partir de 1,5 m (5 pi), blindage ou talutage obligatoire ; déblais à au moins 60 cm du bord."
                )
            ),
            OshaTalkTranslated(
                title = "Antichute, Échelles & Harnais de Toiture",
                tradeTag = "Charpente / Couverture",
                bullets = listOf(
                    "Angle d'échelle 4:1, dépassement de 1 m (3 pi) au palier supérieur et attachée.",
                    "Protection antichute à 100 % dès 1,8 m (6 pi) en bord de toit ou de dalle.",
                    "Garde-corps résistants à 90 kg (200 lb) et trémies fermement couvertes."
                )
            ),
            OshaTalkTranslated(
                title = "Poussière de Silice, Brûlures & Capuchons Fers",
                tradeTag = "Béton / Maçonnerie",
                bullets = listOf(
                    "Coupe à l'eau ou aspiration HEPA obligatoire sur béton sec ou parpaings.",
                    "Posez des capuchons de protection sur tous les aciers verticaux en attente.",
                    "Portez bottes et gants étanches : le ciment humide brûle chimiquement la peau."
                )
            ),
            OshaTalkTranslated(
                title = "Consignation Électrique (LOTO) & Différentiel GFCI",
                tradeTag = "Électricité / CVC",
                bullets = listOf(
                    "Coupez, consignez, étiquetez et vérifiez l'absence de tension (VAT) avant intervention.",
                    "Utilisez un différentiel 30 mA / GFCI sur toutes les rallonges et scies à eau.",
                    "Contrôlez chaque matin l'isolation des câbles et les broches de terre."
                )
            ),
            OshaTalkTranslated(
                title = "Scies, Cloueurs & EPI Yeux/Oreilles",
                tradeTag = "Menuiserie / Finitions",
                bullets = listOf(
                    "Ne bloquez jamais le carter de scie circulaire et vérifiez le couteau diviseur.",
                    "Gardez les mains à plus de 15 cm (6\") de l'axe du cloueur.",
                    "Lunettes de sécurité et protections auditives avant la première coupe."
                )
            )
        ),
        "de" to listOf(
            OshaTalkTranslated(
                title = "Leitungspläne 811 & Grabenverbau",
                tradeTag = "Tiefbau / Fundamente",
                bullets = listOf(
                    "Markierte Leitungen prüfen und im Bereich von 60 cm (24\") nur von Hand schachten.",
                    "Ab 1,25 m (4 ft) Grabentiefe Leiter/Ausstieg alle 7,5 m bereithalten.",
                    "Ab 1,5 m (5 ft) Tiefe Abböschen oder Grabenverbau; Aushub mind. 60 cm von der Kante."
                )
            ),
            OshaTalkTranslated(
                title = "Absturzsicherung, Leitern & Dachgurt",
                tradeTag = "Holzbau / Dach",
                bullets = listOf(
                    "Anlegeleitern im Verhältnis 4:1 aufstellen, 1 m Überstand und gegen Verrutschen sichern.",
                    "Volle Absturzsicherung ab 1,8 m (6 ft) an Deckenkanten und Dächern.",
                    "Geländer auf 90 kg Seitenlast prüfen und Bodenöffnungen sicher abdecken."
                )
            ),
            OshaTalkTranslated(
                title = "Quarzstaub, Verätzungen & Bewehrungskappen",
                tradeTag = "Beton / Maurer",
                bullets = listOf(
                    "Beton und Mauerwerk nur nass oder mit HEPA-Absaugung trennen.",
                    "Schutzkappen auf alle herausstehenden vertikalen Bewehrungsstäbe setzen.",
                    "Wasserdichte Handschuhe/Stiefel tragen — frischer Zement verursacht Verätzungen."
                )
            ),
            OshaTalkTranslated(
                title = "Freischalten (LOTO) & FI/GFCI-Schutz",
                tradeTag = "Elektro / TGA",
                bullets = listOf(
                    "Freischalten, gegen Wiedereinschalten sichern und Spannungsfreiheit allpolig feststellen.",
                    "FI/GFCI-Schutzschalter an allen Baustellenkabeln und Nassschneidern nutzen.",
                    "Kabel täglich auf beschädigte Mäntel und fehlende Schutzkontakte prüfen."
                )
            ),
            OshaTalkTranslated(
                title = "Sägen, Nagler & Augen-/Gehörschutz",
                tradeTag = "Zimmerei / Ausbau",
                bullets = listOf(
                    "Pendelschutzhauben nie festklemmen und Spaltkeil an Tischkreissägen prüfen.",
                    "Hände mind. 15 cm (6\") aus der Schusslinie von Druckluftnaglern halten.",
                    "Schutzbrille und Gehörschutz vor dem ersten Schnitt anlegen."
                )
            )
        ),
        "pt" to listOf(
            OshaTalkTranslated(
                title = "Marcação de Redes 811 e Escoramento de Valas",
                tradeTag = "Escavação / Sapatas",
                bullets = listOf(
                    "Confirme marcações de redes e escave manualmente até 60 cm (24\") das linhas.",
                    "Valas com 1,2 m+ (4 ft) precisam de escada a cada 7,5 m.",
                    "Valas com 1,5 m+ (5 ft) exigem talude ou escoramento; mantenha terra a 60 cm da borda."
                )
            ),
            OshaTalkTranslated(
                title = "Proteção contra Quedas, Escadas e Cinto",
                tradeTag = "Estrutura / Telhado",
                bullets = listOf(
                    "Posicione escadas no ângulo 4:1, passando 90 cm do apoio superior e amarradas.",
                    "100% proteção antiqueda a partir de 1,8 m (6 ft) em lajes e telhados.",
                    "Verifique guarda-corpos de 90 kg e cubra todas as aberturas no piso."
                )
            ),
            OshaTalkTranslated(
                title = "Pó de Sílica, Queimaduras e Ponteiras de Vergalhão",
                tradeTag = "Concreto / Alvenaria",
                bullets = listOf(
                    "Use corte úmido ou extrator HEPA ao cortar concreto curado ou blocos.",
                    "Instale ponteiras plásticas em todos os vergalhões verticais expostos.",
                    "Use botas e luvas impermeáveis — cimento molhado causa queimadura química."
                )
            ),
            OshaTalkTranslated(
                title = "Bloqueio Elétrico (LOTO) e Disjuntor DR/GFCI",
                tradeTag = "Elétrica / Instalações",
                bullets = listOf(
                    "Desligue, bloqueie, etiquete e teste ausência de tensão antes de tocar fios.",
                    "Mantenha proteção DR/GFCI em todas as extensões e serras de água.",
                    "Inspecione cabos diariamente contra cortes ou pinos sem aterramento."
                )
            ),
            OshaTalkTranslated(
                title = "Serras, Pregadores e EPI Olhos/Ouvidos",
                tradeTag = "Carpintaria / Acabamento",
                bullets = listOf(
                    "Nunca trave a proteção inferior da serra circular e confira o cutelo divisor.",
                    "Mantenha as mãos a 15 cm+ da linha do pregador; atenção a nós na madeira.",
                    "Óculos de segurança e protetor auricular antes do primeiro corte."
                )
            )
        ),
        "vi" to listOf(
            OshaTalkTranslated(
                title = "Định Vị Đường Ngầm 811 & Chống Sạt Hố Đào",
                tradeTag = "Đào Đất / Móng",
                bullets = listOf(
                    "Kiểm tra dấu 811 và đào tay trong phạm vi 24\" quanh đường ống/cáp.",
                    "Rãnh sâu từ 4 ft trở lên phải có thang thoát hiểm trong khoảng 25 ft.",
                    "Rãnh sâu từ 5 ft phải vát taluy hoặc chống vách; đất đào để cách mép ít nhất 2 ft."
                )
            ),
            OshaTalkTranslated(
                title = "Chống Ngã Cao, Thang & Dây Đai Mái",
                tradeTag = "Khung / Mái Nhà",
                bullets = listOf(
                    "Đặt thang nghiêng 4:1, nhô cao quá mép trên 3 ft và buộc cố định.",
                    "Đeo dây an toàn 100% khi làm việc ở độ cao từ 6 ft trở lên.",
                    "Kiểm tra lan can chịu lực 200 lb và đậy kín mọi lỗ mở sàn."
                )
            ),
            OshaTalkTranslated(
                title = "Bụi Silic Bê Tông, Bỏng Xi Măng & Nút Thép",
                tradeTag = "Bê Tông / Xây Tô",
                bullets = listOf(
                    "Cắt ướt hoặc dùng máy hút bụi HEPA khi cắt bê tông/gạch (OSHA Bảng 1).",
                    "Lắp chụp bảo vệ trên toàn bộ đầu thép chờ dựng đứng.",
                    "Mang ủng và găng chống thấm — xi măng ướt gây bỏng hóa chất âm thầm."
                )
            ),
            OshaTalkTranslated(
                title = "Khóa Ngắt Nguồn Điện (LOTO) & Chống Giật GFCI",
                tradeTag = "Điện / Nước",
                bullets = listOf(
                    "Cắt nguồn, khóa thẻ và đo thử hết điện trước khi chạm vào dây dẫn.",
                    "Luôn dùng ổ chống giật GFCI cho dây nối tạm và máy cắt gạch ướt.",
                    "Kiểm tra dây điện mỗi sáng để phát hiện trầy vỏ hoặc mất chân tiếp địa."
                )
            ),
            OshaTalkTranslated(
                title = "Máy Cưa, Súng Bắn Đinh & Kính/Nút Tai",
                tradeTag = "Mộc / Hoàn Thiện",
                bullets = listOf(
                    "Không chèn kẹt chắn lưỡi dưới máy cưa đĩa; kiểm tra dao tách mạch cưa bàn.",
                    "Giữ tay cách đường bắn đinh ít nhất 6\"; cẩn thận mắt gỗ khiến đinh bật.",
                    "Đeo kính bảo hộ và chụp tai chống ồn trước đường cắt đầu tiên."
                )
            )
        ),
        "zh" to listOf(
            OshaTalkTranslated(
                title = "811 地下管线定位与基坑支护",
                tradeTag = "土方 / 基础",
                bullets = listOf(
                    "核实有效的 811 管线标记，在标记管线 24 英寸内必须人工手挖。",
                    "深度达到 4 英尺以上的沟槽，横向每 25 英尺内需设逃生梯。",
                    "深度超过 5 英尺必须放坡或加装支护箱；弃土堆放在距槽边 2 英尺外。"
                )
            ),
            OshaTalkTranslated(
                title = "高处防坠、梯子与屋面安全带",
                tradeTag = "木工结构 / 屋面",
                bullets = listOf(
                    "伸缩梯按 4:1 坡度架设，顶部超出支点 3 英尺并绑扎固定。",
                    "住宅/商业工程临边及屋面作业高度达 6 英尺以上须 100% 防坠保护。",
                    "确认护栏能承受 200 磅外推力，所有楼板孔洞盖严并标记。"
                )
            ),
            OshaTalkTranslated(
                title = "混凝土硅尘防护、烧伤与钢筋保护帽",
                tradeTag = "混凝土 / 砌筑",
                bullets = listOf(
                    "切割固化混凝土或砌块时采用湿切或 HEPA 吸尘（OSHA 表1）。",
                    "所有外露竖向钢筋端头必须加装蘑菇形安全保护帽。",
                    "穿戴防水靴和手套——湿水泥在感觉发热前就会造成化学灼伤。"
                )
            ),
            OshaTalkTranslated(
                title = "电气上锁挂牌 (LOTO) 与漏电保护 GFCI",
                tradeTag = "电气 / 水暖",
                bullets = listOf(
                    "触碰导线前必须断电、上锁、挂牌并用有效验电器验明无电。",
                    "所有临时拖线和湿切割机插座必须加装 GFCI 漏保。",
                    "每天检查电缆外皮破损与接地插脚缺失情况。"
                )
            ),
            OshaTalkTranslated(
                title = "电锯、射钉枪与眼耳劳保用品",
                tradeTag = "木工 / 精装",
                bullets = listOf(
                    "切勿卡死圆锯下护罩，并检查台锯分料刀。",
                    "双手距离射钉枪路径至少 6 英寸；注意木节导致的跑钉。",
                    "第一刀切割前先戴好安全护目镜和耳塞。"
                )
            )
        ),
        "tl" to listOf(
            OshaTalkTranslated(
                title = "811 Utility Locates at Trench Shoring",
                tradeTag = "Paghuhukay / Pundasyon",
                bullets = listOf(
                    "Tiyakin ang 811 marks at maghukay gamit ang kamay sa loob ng 24\" mula sa linya.",
                    "Ang hukay na 4 ft+ lalim ay kailangan ng hagdan bawat 25 ft.",
                    "Sa 5 ft+ lalim, gumamit ng slope o trench shoring; ilayo ang lupa nang 2 ft+ sa gilid."
                )
            ),
            OshaTalkTranslated(
                title = "Fall Protection, Hagdan at Roof Harness",
                tradeTag = "Balangkas / Bubong",
                bullets = listOf(
                    "Itayo ang hagdan sa 4:1 anggulo, lampas ng 3 ft sa itaas at nakatali.",
                    "100% fall protection sa 6 ft+ taas sa gilid ng deck o bubong.",
                    "Siguruhing kaya ng guardrail ang 200 lbs at takpan ang lahat ng butas sa sahig."
                )
            ),
            OshaTalkTranslated(
                title = "Silica Dust, Cement Burns at Rebar Caps",
                tradeTag = "Konkreto / Masonry",
                bullets = listOf(
                    "Gumamit ng wet-cutting o HEPA vacuum kapag nagpuputol ng tuyong konkreto.",
                    "Maglagay ng protective mushroom caps sa lahat ng nakausling patayong bakal.",
                    "Magsuot ng waterproof gloves/boots — nakakasunog ng balat ang basang semento."
                )
            ),
            OshaTalkTranslated(
                title = "Electrical Lockout / Tagout at GFCI",
                tradeTag = "Kuryente / MEP",
                bullets = listOf(
                    "Patayin ang breaker, i-lock, lagyan ng tag, at i-test gamit ang tester bago hawakan.",
                    "Gumamit ng GFCI protection sa lahat ng extension cords at wet-saw.",
                    "Suriin araw-araw kung may sira ang wire o kulang ang ground prong."
                )
            ),
            OshaTalkTranslated(
                title = "Mga Lagari, Nailgun at Eye/Ear PPE",
                tradeTag = "Karpinterya / Trim",
                bullets = listOf(
                    "Huwag i-pin ang lower blade guard at suriin ang riving knife ng table saw.",
                    "Ilayo ang kamay nang 6\"+ sa nailgun path; mag-ingat sa buhol ng kahoy.",
                    "Magsuot ng safety glasses at ear protection bago ang unang putol."
                )
            )
        ),
        "pl" to listOf(
            OshaTalkTranslated(
                title = "Lokalizacja Mediów 811 i Zabezpieczenie Wykopów",
                tradeTag = "Wykopy / Fundamenty",
                bullets = listOf(
                    "Sprawdź oznaczenia instalacji i kop ręcznie w promieniu 60 cm (24\") od mediów.",
                    "Wykop powyżej 1,2 m (4 ft) wymaga drabiny ewakuacyjnej co 7,5 m.",
                    "Powyżej 1,5 m (5 ft) konieczne skarpowanie lub szalunek wykopowy; urobek min. 60 cm od krawędzi."
                )
            ),
            OshaTalkTranslated(
                title = "Ochrona przed Upadkiem, Drabiny i Szelki",
                tradeTag = "Konstrukcje / Dach",
                bullets = listOf(
                    "Ustaw drabinę pod kątem 4:1, wysuń min. 1 m (3 ft) ponad podest i przymocuj.",
                    "100% ochrony przed upadkiem od 1,8 m (6 ft) na krawędziach stropów i dachów.",
                    "Barierki muszą wytrzymać 90 kg naporu, a otwory w stropach muszą być przykryte."
                )
            ),
            OshaTalkTranslated(
                title = "Pył Krzemionkowy, Oparzenia i Nakładki na Pręty",
                tradeTag = "Beton / Murarstwo",
                bullets = listOf(
                    "Tnij beton na mokro lub z odciągiem pyłu HEPA.",
                    "Załóż ochronne grzybki na wszystkie wystające pionowe pręty zbrojeniowe.",
                    "Używaj wodoszczelnych butów i rękawic — mokry cement powoduje oparzenia chemiczne."
                )
            ),
            OshaTalkTranslated(
                title = "Blokada LOTO i Wyłącznik Różnicowy GFCI",
                tradeTag = "Elektryka / Instalacje",
                bullets = listOf(
                    "Odłącz zasilanie, zablokuj, oznacz i sprawdź brak napięcia przed pracą.",
                    "Stosuj zabezpieczenie różnicowoprądowe GFCI na wszystkich przedłużaczach i piłach mokrych.",
                    "Codziennie sprawdzaj przewody pod kątem uszkodzeń izolacji i bolca uziemienia."
                )
            ),
            OshaTalkTranslated(
                title = "Piły, Gwoździarki i Środki Ochrony (ŚOI)",
                tradeTag = "Ciesielka / Wykończenia",
                bullets = listOf(
                    "Nigdy nie blokuj dolnej osłony piły tarczowej i sprawdzaj klin rozszczepiający.",
                    "Trzymaj dłonie min. 15 cm (6\") od osi strzału gwoździarki.",
                    "Załóż okulary ochronne i ochronniki słuchu przed pierwszym cięciem."
                )
            )
        ),
        "it" to listOf(
            OshaTalkTranslated(
                title = "Mappatura Reti 811 e Puntellamento Scavi",
                tradeTag = "Scavi / Fondazioni",
                bullets = listOf(
                    "Verifica i tracciati interrati e scava a mano entro 60 cm (24\") dalle utenze.",
                    "Ogni trincea oltre 1,2 m (4 ft) richiede una scala di uscita entro 7,5 m.",
                    "Oltre 1,5 m (5 ft) servono scarpate o blindaggi; terra di riporto ad almeno 60 cm dal bordo."
                )
            ),
            OshaTalkTranslated(
                title = "Anticaduta, Scale e Imbracatura Tetto",
                tradeTag = "Carpenteria / Coperture",
                bullets = listOf(
                    "Posiziona le scale con inclinazione 4:1, sporgenti 1 m in cima e legate.",
                    "Protezione anticaduta al 100% da 1,8 m (6 ft) su solette e coperture.",
                    "Verifica parapetti da 90 kg di spinta e copri stabilmente ogni apertura a pavimento."
                )
            ),
            OshaTalkTranslated(
                title = "Polvere di Silice, Ustioni e Tappi su Ferri",
                tradeTag = "Calcestruzzo / Muratura",
                bullets = listOf(
                    "Usa taglio ad acqua o aspiratore HEPA su calcestruzzo stagionato e blocchi.",
                    "Applica i cappucci di sicurezza su tutti i ferri di ripresa verticali esposti.",
                    "Indossa stivali e guanti impermeabili: il cemento umido provoca ustioni chimiche."
                )
            ),
            OshaTalkTranslated(
                title = "Sezionamento Elettrico LOTO e Salvavita GFCI",
                tradeTag = "Elettrico / Impianti",
                bullets = listOf(
                    "Togli tensione, blocca, cartella e verifica assenza tensione prima di operare.",
                    "Usa sempre interruttori differenziali GFCI su prolunghe e taglierine ad acqua.",
                    "Controlla quotidianamente l'integrità dei cavi e della messa a terra."
                )
            ),
            OshaTalkTranslated(
                title = "Seghe, Chiodatrici e DPI Occhi/Orecchie",
                tradeTag = "Falegnameria / Finiture",
                bullets = listOf(
                    "Non bloccare mai il carter inferiore della sega circolare e verifica il coltello divisore.",
                    "Tieni le mani ad almeno 15 cm (6\") dalla traiettoria della chiodatrice.",
                    "Indossa occhiali protettivi e cuffie prima del primo taglio."
                )
            )
        ),
        "ja" to listOf(
            OshaTalkTranslated(
                title = "811 地下埋設物確認＆掘削土留め",
                tradeTag = "掘削 / 基礎工事",
                bullets = listOf(
                    "埋設表示を確認し、配管・配線から60cm (24\") 以内は手掘りで行うこと。",
                    "深さ1.2m (4 ft) 以上の溝には横方向7.5m以内に昇降用はしごを設置。",
                    "深さ1.5m (5 ft) 以上は法面勾配または土留め支保工が必須。残土は縁から60cm以上離す。"
                )
            ),
            OshaTalkTranslated(
                title = "墜落制止・はしご・屋根ハーネス",
                tradeTag = "木造建方 / 屋根",
                bullets = listOf(
                    "はしごは4:1の角度で立て、上端より90cm (3 ft) 以上伸ばして固定。",
                    "高さ1.8m (6 ft) 以上のスラブ端部・屋根作業は100%墜落制止用器具を使用。",
                    "手すり強度 (90kg) と床開口部の養生カバー・表示を必ず確認。"
                )
            ),
            OshaTalkTranslated(
                title = "シリカ粉じん対策・セメント皮膚炎・鉄筋キャップ",
                tradeTag = "コンクリート / 組積",
                bullets = listOf(
                    "硬化コンクリートやブロック切断時は湿式切断またはHEPA集塵を使用。",
                    "露出した縦向き差し筋すべてに保護用マッシュルームキャップを装着。",
                    "防水長靴と手袋を着用——生コンは熱を感じなくても化学熱傷を起こします。"
                )
            ),
            OshaTalkTranslated(
                title = "電気ロックアウト (LOTO) ＆漏電遮断器 GFCI",
                tradeTag = "電気 / 設備",
                bullets = listOf(
                    "作業前に電源遮断・施錠・札掛けを行い、検電器で無電圧を必ず確認。",
                    "仮設延長コードや湿式カッターにはGFCI漏電保護を常時接続。",
                    "コード被覆の傷やアースピンの欠損を毎朝点検。"
                )
            ),
            OshaTalkTranslated(
                title = "丸ノコ・釘打ち機＆保護メガネ/耳栓",
                tradeTag = "大工 / 内装仕上",
                bullets = listOf(
                    "丸ノコの下部安全カバーを絶対に固定せず、昇降盤の割刃を確認。",
                    "釘打ち機の射線から手を15cm (6\") 以上離し、節での跳ね返りに注意。",
                    "最初のカット前に保護メガネと耳栓・イヤーマフを着用。"
                )
            )
        )
    )

    private val CODE_DRILLS: Map<String, List<CodeDrillTranslated>> = mapOf(
        "en" to listOf(
            CodeDrillTranslated(
                title = "Drill 1: Residential Stair Stringer",
                codeRef = "IRC R311.7.5.1 (Max Riser 7-3/4\", Variance <= 3/8\")",
                prompt = "Tap the section of this stair flight that FAILS municipal inspection:",
                explanation = "Step #3 riser is 8-1/2\" — exceeds the 7-3/4\" IRC maximum and violates the 3/8\" max riser variance between consecutive steps!"
            ),
            CodeDrillTranslated(
                title = "Drill 2: Load-Bearing Window Header",
                codeRef = "IRC R602.7 / Wall Framing Support",
                prompt = "Tap where structural framing support is MISSING under this 6 ft window header:",
                explanation = "Missing left JACK (trimmer) stud under the double 2×10 header! A header cannot rely solely on side-nailed fasteners into a king stud."
            ),
            CodeDrillTranslated(
                title = "Drill 3: Electrical Wire Protection",
                codeRef = "NEC 300.4(A)(1) — 1-1/4\" Bored Hole Edge",
                prompt = "Tap the NM-B cable bore that fails electrical rough-in without a 1/16\" steel nail plate:",
                explanation = "Cable at Stud #3 is bored less than 1-1/4\" from the drywall edge without a 1/16\" steel protection plate — a drywall screw will puncture it!"
            ),
            CodeDrillTranslated(
                title = "Drill 4: Floor Joist Notching Limit",
                codeRef = "IRC R502.8.1 — Middle 1/3 Span Prohibited",
                prompt = "Tap the plumbing notch cut in a prohibited structural zone of this floor joist:",
                explanation = "Notches in the middle 1/3 span of a floor joist cause severe bending failure and are strictly prohibited by IRC R502.8.1!"
            )
        ),
        "es" to listOf(
            CodeDrillTranslated(
                title = "Ejercicio 1: Limón de Escalera Residencial",
                codeRef = "IRC R311.7.5.1 (Contrahuella máx. 7-3/4\", Variación <= 3/8\")",
                prompt = "Toca la sección de esta escalera que REPRUEBA la inspección municipal:",
                explanation = "La contrahuella del escalón #3 mide 8-1/2\" — supera el máximo de 7-3/4\" IRC y viola la variación máxima de 3/8\"."
            ),
            CodeDrillTranslated(
                title = "Ejercicio 2: Dintel de Ventana Estructural",
                codeRef = "IRC R602.7 / Apoyo en Muro",
                prompt = "Toca dónde FALTA el apoyo estructural bajo este dintel de 6 ft:",
                explanation = "¡Falta el puntal izquierdo (JACK) bajo el doble 2×10! Un dintel no puede sostenerse solo con clavos laterales al poste maestro."
            ),
            CodeDrillTranslated(
                title = "Ejercicio 3: Protección de Cable Eléctrico",
                codeRef = "NEC 300.4(A)(1) — Borde de perforación 1-1/4\"",
                prompt = "Toca el paso de cable NM-B que falla la inspección sin placa metálica de 1/16\":",
                explanation = "En el poste #3 el cable pasa a menos de 1-1/4\" del borde sin placa protectora de acero: un tornillo de tablaroca lo perforará."
            ),
            CodeDrillTranslated(
                title = "Ejercicio 4: Límite de Muesca en Vigueta",
                codeRef = "IRC R502.8.1 — Prohibido en el 1/3 central",
                prompt = "Toca la muesca de plomería cortada en zona estructural prohibida:",
                explanation = "Las muescas en el tercio central del claro causan falla por flexión y están estrictamente prohibidas por IRC R502.8.1."
            )
        ),
        "fr" to listOf(
            CodeDrillTranslated(
                title = "Exercice 1 : Limon d'Escalier Résidentiel",
                codeRef = "IRC R311.7.5.1 (Hauteur max 7-3/4\", Écart <= 3/8\")",
                prompt = "Touchez la zone de cet escalier qui ÉCHOUE au contrôle:",
                explanation = "La contremarche #3 fait 8-1/2\" — elle dépasse le maximum 7-3/4\" et l'écart toléré entre marches."
            ),
            CodeDrillTranslated(
                title = "Exercice 2 : Linteau de Fenêtre Porteur",
                codeRef = "IRC R602.7 / Appui de Linteau",
                prompt = "Touchez l'endroit où un montant d'appui MANQUE sous ce linteau de 6 pi:",
                explanation = "Le potelet d'appui gauche (JACK) manque sous le double linteau 2×10 ! Le clouage latéral seul est interdit."
            ),
            CodeDrillTranslated(
                title = "Exercice 3 : Protection de Câble Électrique",
                codeRef = "NEC 300.4(A)(1) — Distance bord 1-1/4\"",
                prompt = "Touchez le perçage de câble sans plaque acier 1/16\" qui échoue au contrôle:",
                explanation = "Au montant #3, le câble est percé à moins de 1-1/4\" du parement sans plaque acier : une vis à placo le percera !"
            ),
            CodeDrillTranslated(
                title = "Exercice 4 : Entaille sur Solive de Plancher",
                codeRef = "IRC R502.8.1 — Tiers central interdit",
                prompt = "Touchez l'entaille de plomberie située dans la zone structurelle interdite:",
                explanation = "Les entailles dans le tiers central d'une solive provoquent une rupture en flexion et sont interdites."
            )
        ),
        "de" to listOf(
            CodeDrillTranslated(
                title = "Übung 1: Wohnhaus-Treppenwange",
                codeRef = "IRC R311.7.5.1 (Max Steigung 7-3/4\", Toleranz <= 3/8\")",
                prompt = "Tippen Sie auf den Treppenabschnitt, der die Bauabnahme NICHT besteht:",
                explanation = "Stufe #3 hat 8-1/2\" Steigung — überschreitet das Maximum von 7-3/4\" und die zulässige Stufendifferenz!"
            ),
            CodeDrillTranslated(
                title = "Übung 2: Tragender Fenstersturz",
                codeRef = "IRC R602.7 / Sturzauflager",
                prompt = "Tippen Sie auf das FEHLENDE Auflager unter diesem 6-ft-Fenstersturz:",
                explanation = "Links fehlt der Tragständer (Jack Stud) unter dem Doppel-2×10-Sturz! Seitliches Nageln reicht statisch nicht aus."
            ),
            CodeDrillTranslated(
                title = "Übung 3: Schutz von Elektroleitungen",
                codeRef = "NEC 300.4(A)(1) — Randabstand 1-1/4\"",
                prompt = "Tippen Sie auf die Kabelbohrung ohne 1/16\"-Stahlschutzplatte:",
                explanation = "An Ständer #3 liegt die Bohrung unter 1-1/4\" vom Rand ohne Nagelplatte — Trockenbauschrauben durchbohren das Kabel!"
            ),
            CodeDrillTranslated(
                title = "Übung 4: Ausklinkung am Deckenbalken",
                codeRef = "IRC R502.8.1 — Mittleres Drittel verboten",
                prompt = "Tippen Sie auf die unzulässige Sanitärausklinkung im Deckenbalken:",
                explanation = "Ausklinkungen im mittleren Spannweitendrittel führen zum Biegebruch und sind strikt verboten!"
            )
        ),
        "pt" to listOf(
            CodeDrillTranslated(
                title = "Exercício 1: Viga de Escada Residencial",
                codeRef = "IRC R311.7.5.1 (Espelho máx 7-3/4\", Variação <= 3/8\")",
                prompt = "Toque no trecho desta escada que REPROVA na inspeção:",
                explanation = "O espelho #3 tem 8-1/2\" — ultrapassa o máximo de 7-3/4\" e viola a variação máxima entre degraus!"
            ),
            CodeDrillTranslated(
                title = "Exercício 2: Verga Estrutural de Janela",
                codeRef = "IRC R602.7 / Apoio Estrutural",
                prompt = "Toque onde FALTA apoio estrutural sob esta verga de 6 ft:",
                explanation = "Falta o pontalete esquerdo (JACK) sob a verga dupla 2×10! Pregação lateral sozinha não suporta carga."
            ),
            CodeDrillTranslated(
                title = "Exercício 3: Proteção de Fiação Elétrica",
                codeRef = "NEC 300.4(A)(1) — Borda de 1-1/4\"",
                prompt = "Toque na passagem de cabo sem chapa de aço 1/16\" que reprova:",
                explanation = "No montante #3 o cabo está a menos de 1-1/4\" da face sem placa de aço — parafusos de drywall irão perfurá-lo!"
            ),
            CodeDrillTranslated(
                title = "Exercício 4: Limite de Entalhe em Viga de Piso",
                codeRef = "IRC R502.8.1 — Terço central proibido",
                prompt = "Toque no entalhe hidráulico feito na zona estrutural proibida:",
                explanation = "Entalhes no terço central do vão causam falha por flexão e são proibidos pelo código."
            )
        ),
        "vi" to listOf(
            CodeDrillTranslated(
                title = "Bài 1: Cốn Cầu Thang Dân Dụng",
                codeRef = "IRC R311.7.5.1 (Cổ bậc tối đa 7-3/4\", Lệch <= 3/8\")",
                prompt = "Chạm vào đoạn cầu thang KHÔNG ĐẠT nghiệm thu:",
                explanation = "Bậc số 3 cao 8-1/2\" — vượt mức tối đa 7-3/4\" của tiêu chuẩn IRC và sai lệch quá 3/8\"!"
            ),
            CodeDrillTranslated(
                title = "Bài 2: Lanh Tô Cửa Sổ Chịu Lực",
                codeRef = "IRC R602.7 / Gối Đỡ Tải Trọng",
                prompt = "Chạm vào vị trí THIẾU cột đỡ dưới thanh lanh tô 6 ft:",
                explanation = "Thiếu cột chống phụ (JACK) bên trái dưới thanh dầm đôi 2×10! Đinh đóng ngang không đủ chịu lực."
            ),
            CodeDrillTranslated(
                title = "Bài 3: Bảo Vệ Dây Điện Trong Tường",
                codeRef = "NEC 300.4(A)(1) — Cách mép 1-1/4\"",
                prompt = "Chạm vào lỗ khoan dây điện thiếu tấm thép bảo vệ 1/16\":",
                explanation = "Ở cột gỗ #3, dây khoan cách mép dưới 1-1/4\" mà không có tấm thép chặn — vít thạch cao sẽ đâm thủng dây!"
            ),
            CodeDrillTranslated(
                title = "Bài 4: Giới Hạn Khoét Rãnh Dầm Sàn",
                codeRef = "IRC R502.8.1 — Cấm khoét ở 1/3 giữa nhịp",
                prompt = "Chạm vào vị trí khoét ống nước sai quy định kết cấu trên dầm sàn:",
                explanation = "Khoét rãnh trong vùng 1/3 giữa nhịp dầm sàn gây gãy uốn nghiêm trọng và bị cấm tuyệt đối!"
            )
        ),
        "zh" to listOf(
            CodeDrillTranslated(
                title = "练习 1：住宅楼梯斜梁验收",
                codeRef = "IRC R311.7.5.1 (最大踢面 7-3/4\"，高差 <= 3/8\")",
                prompt = "点击此楼梯段中未能通过市政验收的违规部位：",
                explanation = "第 3 级踏步踢面高达 8-1/2\"——超出 IRC 最大限值 7-3/4\"，且违反相邻踏步高差规定！"
            ),
            CodeDrillTranslated(
                title = "练习 2：承重窗过梁支撑",
                codeRef = "IRC R602.7 / 墙体承重支撑",
                prompt = "点击 6 英尺窗过梁下方缺少结构支撑的位置：",
                explanation = "双层 2×10 过梁左侧缺少短立柱 (Jack Stud) 支撑！过梁不能只靠侧钉在主立柱上。"
            ),
            CodeDrillTranslated(
                title = "练习 3：强电穿线管/线缆保护",
                codeRef = "NEC 300.4(A)(1) — 钻孔距边缘 1-1/4\"",
                prompt = "点击未装 1/16\" 钢质护钉板而不合格的 NM-B 穿线孔：",
                explanation = "3 号立柱处线孔距石膏板边缘不足 1-1/4\" 且未钉钢板——石膏板螺钉会刺穿线缆！"
            ),
            CodeDrillTranslated(
                title = "练习 4：楼面搁栅开槽禁区",
                codeRef = "IRC R502.8.1 — 跨中 1/3 禁止开槽",
                prompt = "点击楼面搁栅上位于结构禁用区的水管开槽位置：",
                explanation = "在楼面搁栅跨度中间 1/3 区域开槽会导致严重弯曲破坏，规范严格禁止！"
            )
        ),
        "tl" to listOf(
            CodeDrillTranslated(
                title = "Drill 1: Hagdanan sa Bahay (Stair Stringer)",
                codeRef = "IRC R311.7.5.1 (Max Riser 7-3/4\", Variance <= 3/8\")",
                prompt = "I-tap ang bahagi ng hagdan na BAGSAK sa inspeksyon:",
                explanation = "Ang Step #3 ay 8-1/2\" — lampas sa 7-3/4\" IRC maximum at lumabag sa 3/8\" max variance!"
            ),
            CodeDrillTranslated(
                title = "Drill 2: Load-Bearing Window Header",
                codeRef = "IRC R602.7 / Suporta ng Frame",
                prompt = "I-tap kung saan KULANG ang structural support sa ilalim ng 6 ft header:",
                explanation = "Kulang ng kaliwang JACK stud sa ilalim ng double 2×10 header! Hindi sapat ang side nails sa king stud."
            ),
            CodeDrillTranslated(
                title = "Drill 3: Proteksyon ng Wire sa Pader",
                codeRef = "NEC 300.4(A)(1) — 1-1/4\" mula sa Gilid",
                prompt = "I-tap ang butas ng NM-B cable na walang 1/16\" steel nail plate:",
                explanation = "Ang butas sa Stud #3 ay mas mababa sa 1-1/4\" mula sa gilid at walang steel plate — tatamaan ito ng drywall screw!"
            ),
            CodeDrillTranslated(
                title = "Drill 4: Pag-notch sa Floor Joist",
                codeRef = "IRC R502.8.1 — Bawal sa Gitnang 1/3 Span",
                prompt = "I-tap ang hiwa ng tubo na nasa bawal na bahagi ng floor joist:",
                explanation = "Ang mga hiwa sa gitnang 1/3 span ng joist ay nagpapahina sa bigat at mahigpit na ipinagbabawal ng IRC!"
            )
        ),
        "pl" to listOf(
            CodeDrillTranslated(
                title = "Ćwiczenie 1: Konstrukcja Schodów",
                codeRef = "IRC R311.7.5.1 (Maks. stopień 7-3/4\", Różnica <= 3/8\")",
                prompt = "Wskaż na rysunku element schodów, który NIE PRZEJDZIE odbioru:",
                explanation = "Wysokość 3. stopnia to 8-1/2\" — przekracza dopuszczalne 7-3/4\" oraz limit różnicy między stopniami!"
            ),
            CodeDrillTranslated(
                title = "Ćwiczenie 2: Nadproże Okienne Nośne",
                codeRef = "IRC R602.7 / Podparcie Nadproża",
                prompt = "Wskaż miejsce, gdzie BRAKUJE podparcia pod tym 6-stopowym nadprożem:",
                explanation = "Brakuje lewego słupka podporowego (Jack Stud) pod podwójną belką 2×10! Same gwoździe boczne nie wystarczą."
            ),
            CodeDrillTranslated(
                title = "Ćwiczenie 3: Ochrona Przewodów Elektrycznych",
                codeRef = "NEC 300.4(A)(1) — Odległość 1-1/4\" od krawędzi",
                prompt = "Wskaż przejście przewodu bez stalowej płytki ochronnej 1/16\":",
                explanation = "W słupku #3 otwór jest bliżej niż 1-1/4\" od krawędzi bez płytki ochronnej — wkręt przebije izolację!"
            ),
            CodeDrillTranslated(
                title = "Ćwiczenie 4: Podcinanie Belek Stropowych",
                codeRef = "IRC R502.8.1 — Zakaz w środkowej 1/3 rozpiętości",
                prompt = "Wskaż nacięcie instalacyjne w niedozwolonej strefie belki stropowej:",
                explanation = "Nacięcia w środkowej 1/3 rozpiętości belki osłabiają jej zginanie i są surowo zabronione!"
            )
        ),
        "it" to listOf(
            CodeDrillTranslated(
                title = "Esercizio 1: Cosciale Scala Residenziale",
                codeRef = "IRC R311.7.5.1 (Alzata max 7-3/4\", Tolleranza <= 3/8\")",
                prompt = "Tocca il punto di questa scala che NON SUPERA l'ispezione:",
                explanation = "Il gradino #3 ha un'alzata di 8-1/2\" — supera il massimo di 7-3/4\" e la variazione consentita!"
            ),
            CodeDrillTranslated(
                title = "Esercizio 2: Architrave Finestra Portante",
                codeRef = "IRC R602.7 / Appoggio Strutturale",
                prompt = "Tocca dove MANCA il supporto strutturale sotto questo architrave da 6 ft:",
                explanation = "Manca il montante d'appoggio sinistro (Jack Stud) sotto la doppia trave 2×10! I chiodi laterali da soli non reggono."
            ),
            CodeDrillTranslated(
                title = "Esercizio 3: Protezione Cavo Elettrico",
                codeRef = "NEC 300.4(A)(1) — Distanza bordo 1-1/4\"",
                prompt = "Tocca il foro del cavo NM-B privo di piastrina metallica 1/16\":",
                explanation = "Sul montante #3 il cavo è forato a meno di 1-1/4\" dal bordo senza piastra in acciaio: una vite da cartongesso lo forerà!"
            ),
            CodeDrillTranslated(
                title = "Esercizio 4: Intaglio su Trave di Solaio",
                codeRef = "IRC R502.8.1 — Terzo centrale vietato",
                prompt = "Tocca l'intaglio idraulico eseguito nella zona strutturale vietata:",
                explanation = "Gli intagli nel terzo centrale della campata provocano rottura a flessione e sono severamente vietati!"
            )
        ),
        "ja" to listOf(
            CodeDrillTranslated(
                title = "演習 1：住宅階段ささら桁チェック",
                codeRef = "IRC R311.7.5.1 (蹴上最大 7-3/4\"、段差 <= 3/8\")",
                prompt = "完了検査で不合格となる階段箇所をタップしてください：",
                explanation = "3段目の蹴上が8-1/2\"あり、基準上限の7-3/4\"および連続段差許容値を超過しています！"
            ),
            CodeDrillTranslated(
                title = "演習 2：耐力壁 窓まぐさ受け",
                codeRef = "IRC R602.7 / 開口部まぐさ支持",
                prompt = "6フィート窓まぐさ下で構造支持材が欠けている箇所をタップ：",
                explanation = "二重2×10まぐさの左側受け柱（ジャッキスタッド）が抜けています！横釘止めだけでは荷重を支えられません。"
            ),
            CodeDrillTranslated(
                title = "演習 3：壁内電気配線の釘打ち保護",
                codeRef = "NEC 300.4(A)(1) — 縁距離 1-1/4\" ルール",
                prompt = "1/16\"鋼製ネイルプレート無しで検査不合格となるケーブル貫通部をタップ：",
                explanation = "3番間柱は表面から1-1/4\"未満の位置にプレート無しで穴あけされており、石膏ボードビスが貫通します！"
            ),
            CodeDrillTranslated(
                title = "演習 4：床根太の切り欠き禁止区域",
                codeRef = "IRC R502.8.1 — スパン中央1/3は切り欠き禁止",
                prompt = "構造上禁止された位置に切られた配管用切り欠きをタップ：",
                explanation = "床根太のスパン中央1/3での切り欠きは深刻な曲げ破壊を招くため基準で厳禁です！"
            )
        )
    )

    fun oshaTopics(langCode: String): List<OshaTalkTranslated> =
        OSHA_TOPICS[langCode] ?: OSHA_TOPICS["en"]!!

    fun codeDrills(langCode: String): List<CodeDrillTranslated> =
        CODE_DRILLS[langCode] ?: CODE_DRILLS["en"]!!

    fun label(key: String, langCode: String): String = when (key) {
        "BRIEFING_POINTS" -> when (langCode) {
            "es" -> "PUNTOS DE CHARLA 2 MIN"
            "fr" -> "POINTS BRIEFING 2 MIN"
            "de" -> "2-MIN-KURZUNTERWEISUNG"
            "pt" -> "PONTOS DO BRIEFING 2 MIN"
            "vi" -> "ĐIỂM HỌP AN TOÀN 2 PHÚT"
            "zh" -> "2分钟班前安全要点"
            "tl" -> "2-MIN BRIEFING POINTS"
            "pl" -> "PUNKTY BHP (2 MIN)"
            "it" -> "PUNTI BRIEFING 2 MIN"
            "ja" -> "2分間 朝礼安全ポイント"
            else -> "2-MIN BRIEFING POINTS"
        }
        "TAILGATE_TOPIC_LABEL" -> when (langCode) {
            "es" -> "Tema de Seguridad Matutina"
            "fr" -> "Sujet Sécurité du Matin"
            "de" -> "Morgendliches Sicherheitsthema"
            "pt" -> "Tema de Segurança da Manhã"
            "vi" -> "Chủ Đề An Toàn Đầu Giờ"
            "zh" -> "每日班前安全主题"
            "tl" -> "Paksa sa Kaligtasan sa Umaga"
            "pl" -> "Poranny Temat BHP"
            "it" -> "Tema Sicurezza Mattutina"
            "ja" -> "朝の安全ミーティング議題"
            else -> "Morning Tailgate Safety Topic"
        }
        "TIMERS_SUB" -> when (langCode) {
            "es" -> "Controla tiempos de fraguado/pintura y registra charlas OSHA diarias por obra."
            "fr" -> "Suivez les délais de séchage béton/peinture et consignez les causeries sécurité."
            "de" -> "Beton-/Trocknungszeiten überwachen und tägliche Sicherheitsunterweisungen protokollieren."
            "pt" -> "Acompanhe cura de concreto/tinta e registre diálogos diários de segurança por obra."
            "vi" -> "Theo dõi thời gian đông kết bê tông/sơn và lưu biên bản an toàn đầu giờ."
            "zh" -> "追踪混凝土/腻子/油漆养护窗口，并按项目记录每日安全交底签字。"
            "tl" -> "Subaybayan ang concrete/paint cure timers at i-log ang daily crew safety sign-offs."
            "pl" -> "Śledź czas wiązania betonu/farby i zapisuj codzienne odprawy BHP dla każdej budowy."
            "it" -> "Monitora i tempi di maturazione/asciugatura e registra i briefing sicurezza giornalieri."
            "ja" -> "コンクリート・塗料の養生時間と毎朝の安全ミーティング記録を現場ごとに管理します。"
            else -> "Track concrete/thinset/paint readiness windows and log daily crew OSHA tailgate sign-offs per job."
        }
        "QUIZ_TAB" -> when (langCode) {
            "es" -> "📝 Quiz y Fórmulas"
            "fr" -> "📝 Quiz & Formules"
            "de" -> "📝 Azubi-Quiz & Formeln"
            "pt" -> "📝 Quiz e Fórmulas"
            "vi" -> "📝 Trắc Nghiệm & Công Thức"
            "zh" -> "📝 学徒测验与公式"
            "tl" -> "📝 Quiz at Formula"
            "pl" -> "📝 Quiz i Wzory"
            "it" -> "📝 Quiz e Formule"
            "ja" -> "📝 実習クイズ＆公式"
            else -> "📝 Apprentice Quiz & Formulas"
        }
        "XY_TAB" -> when (langCode) {
            "es" -> "📐 Álgebra X-Y y Geometría"
            "fr" -> "📐 Algèbre X-Y & Géométrie"
            "de" -> "📐 X-Y-Algebra & Geometrie"
            "pt" -> "📐 Álgebra X-Y e Geometria"
            "vi" -> "📐 Tọa Độ X-Y & Hình Học"
            "zh" -> "📐 X-Y 代数与几何"
            "tl" -> "📐 X-Y Algebra at Geometry"
            "pl" -> "📐 Algebra X-Y i Geometria"
            "it" -> "📐 Algebra X-Y e Geometria"
            "ja" -> "📐 X-Y 座標・幾何学"
            else -> "📐 X-Y Algebra & Geometry"
        }
        "LAB_TAB" -> when (langCode) {
            "es" -> "🏫 Lab Instructor y PDF"
            "fr" -> "🏫 Labo Formateur & PDF"
            "de" -> "🏫 Dozenten-Labor & Druck"
            "pt" -> "🏫 Lab Instrutor e Imprimir"
            "vi" -> "🏫 Giáo Án & In Đề"
            "zh" -> "🏫 教师实验与打印"
            "tl" -> "🏫 Lab ng Guro at Print"
            "pl" -> "🏫 Laboratorium i Druk"
            "it" -> "🏫 Lab Docente e Stampa"
            "ja" -> "🏫 指導者ラボ＆印刷"
            else -> "🏫 Instructor Lab & Print"
        }
        "SAVED_SCORE" -> when (langCode) {
            "es" -> "PUNTUACIÓN"
            "fr" -> "SCORE"
            "de" -> "PUNKTE"
            "pt" -> "PONTOS"
            "vi" -> "ĐIỂM SỐ"
            "zh" -> "已保存成绩"
            "tl" -> "NAKABUONG PUNTOS"
            "pl" -> "WYNIK"
            "it" -> "PUNTEGGIO"
            "ja" -> "保存スコア"
            else -> "SAVED SCORE"
        }
        "WORKED_FORMULA" -> when (langCode) {
            "es" -> "📐 DESGLOSE PASO A PASO"
            "fr" -> "📐 DÉTAIL DE LA FORMULE"
            "de" -> "📐 LÖSUNGSWEG & FORMEL"
            "pt" -> "📐 FÓRMULA PASSO A PASSO"
            "vi" -> "📐 GIẢI CHI TIẾT CÔNG THỨC"
            "zh" -> "📐 分步公式解析"
            "tl" -> "📐 PALIWANAG AT FORMULA"
            "pl" -> "📐 ROZWIĄZANIE I WZÓR"
            "it" -> "📐 SVOLGIMENTO FORMULA"
            "ja" -> "📐 計算式と解説"
            else -> "📐 WORKED FORMULA BREAKDOWN"
        }
        "EXAM_ON" -> when (langCode) {
            "es" -> "🎓 Modo Examen: ACTIVO (Respuestas y Fórmulas Ocultas)"
            "fr" -> "🎓 Mode Examen : ACTIF (Corrigés masqués)"
            "de" -> "🎓 Prüfungsmodus: EIN (Lösungen ausgeblendet)"
            "pt" -> "🎓 Modo Prova: ATIVO (Respostas Ocultas)"
            "vi" -> "🎓 Chế Độ Thi: BẬT (Ẩn Đáp Án & Công Thức)"
            "zh" -> "🎓 考试模式：开启（隐藏答案与公式解析）"
            "tl" -> "🎓 Exam Mode: NAKA-ON (Nakatago ang Sagot)"
            "pl" -> "🎓 Tryb Egzaminu: WŁ. (Ukryte rozwiązania)"
            "it" -> "🎓 Modalità Esame: ON (Soluzioni Nascoste)"
            "ja" -> "🎓 試験モード：ON（解答・解説を非表示）"
            else -> "🎓 Exam Verification Mode: ON (Answers & Worked Formulas Hidden)"
        }
        "EXAM_OFF" -> when (langCode) {
            "es" -> "📐 Modo Práctica: ACTIVO (Toca para Modo Examen)"
            "fr" -> "📐 Mode Entraînement : ACTIF (Passer en Examen)"
            "de" -> "📐 Übungsmodus: EIN (Tippen für Prüfungsmodus)"
            "pt" -> "📐 Modo Treino: ATIVO (Toque para Modo Prova)"
            "vi" -> "📐 Chế Độ Luyện Tập: BẬT (Chạm để Chuyển Thi)"
            "zh" -> "📐 练习模式：开启（点击切换考试模式）"
            "tl" -> "📐 Practice Mode: NAKA-ON (I-tap para sa Exam)"
            "pl" -> "📐 Tryb Ćwiczeń: WŁ. (Przełącz na Egzamin)"
            "it" -> "📐 Modalità Pratica: ON (Tocca per Esame)"
            "ja" -> "📐 練習モード：ON（タップで試験モードへ）"
            else -> "📐 Practice Mode: ON (Tap for Graded Exam Mode)"
        }
        "SPOTTED_PREFIX" -> when (langCode) {
            "es" -> "✅ ¡DETECTADO!"
            "fr" -> "✅ REPÉRÉ !"
            "de" -> "✅ GEFUNDEN!"
            "pt" -> "✅ IDENTIFICADO!"
            "vi" -> "✅ PHÁT HIỆN ĐÚNG!"
            "zh" -> "✅ 已识别隐患！"
            "tl" -> "✅ NATUKOY!"
            "pl" -> "✅ WYKRYTO!"
            "it" -> "✅ INDIVIDUATO!"
            "ja" -> "✅ 違反箇所を発見！"
            else -> "✅ SPOTTED!"
        }
        "KEEP_LOOKING" -> when (langCode) {
            "es" -> "Sigue revisando el plano — verifica medidas y apoyos estructurales."
            "fr" -> "Continuez à observer le plan — vérifiez cotes et appuis."
            "de" -> "Schauen Sie genauer auf den Plan — prüfen Sie Maße und Auflager."
            "pt" -> "Continue analisando a planta — verifique medidas e apoios."
            "vi" -> "Hãy quan sát kỹ bản vẽ hơn — kiểm tra kích thước và gối đỡ!"
            "zh" -> "继续仔细查看图纸——检查尺寸标注与结构支撑！"
            "tl" -> "Suriin pa ang plano — tingnan ang sukat at structural supports!"
            "pl" -> "Szukaj dalej na rysunku — sprawdź wymiary i podparcia!"
            "it" -> "Osserva meglio il disegno — controlla quote e appoggi strutturali!"
            "ja" -> "図面の寸法と構造支持をもう一度よく確認してください！"
            else -> "Keep looking on the blueprint — examine dimensions & member support!"
        }
        else -> key
    }
}
