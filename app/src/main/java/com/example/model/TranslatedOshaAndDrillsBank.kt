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
                    "Call 811 before you dig. Tolerance zones are set by state law — in Michigan, use soft excavation (hand dig or vacuum) within 4 ft on either side of the utility marks. Check your state's zone before digging anywhere else.",
                    "Any trench 4 ft+ deep needs a ladder/egress within 25 ft laterally.",
                    "Trenches 5 ft or deeper need a protective system (sloping, benching, or trench box shoring) unless the excavation is entirely in stable rock. Under 5 ft, a competent person still inspects and decides if protection is needed. The competent person inspects daily and after rain or any event that could change conditions; keep spoil 2 ft+ back from edge."
                )
            ),
            OshaTalkTranslated(
                title = "Fall Protection, Ladders & Roof Harness",
                tradeTag = "Framing / Roofing",
                bullets = listOf(
                    "Set extension ladders at 4:1 angle, extending 3 ft past upper landing & tied off.",
                    "Fall protection is generally required at 6 ft in construction, but trigger heights differ by task — scaffolds 10 ft, ladders and steel erection have their own rules.",
                    "Guardrails: top rail 42\" ± 3\" (200 lbs outward), midrail halfway down, toeboards where needed. Hole covers must support at least 2× the weight of workers, equipment, and materials that may cross them, and be marked 'HOLE' or 'COVER'."
                )
            ),
            OshaTalkTranslated(
                title = "Concrete Silica Dust, Burns & Rebar Guards",
                tradeTag = "Concrete / Masonry",
                bullets = listOf(
                    "Silica controls are task-specific under OSHA Table 1 (29 CFR 1926.1153) — the required control depends on the tool and task, and some tasks require a respirator even with wet methods or ventilation running. Check Table 1 for your exact task before cutting, grinding, or mixing.",
                    "Mushroom caps alone do NOT protect against impalement. Guard every exposed vertical rebar end with steel-reinforced impalement caps, wood troughs, or bend the bars over — or use fall protection that keeps workers from falling onto them (OSHA 29 CFR 1926.701(b)).",
                    "Wear waterproof boots/gloves—wet Portland cement causes chemical burns before you feel heat."
                )
            ),
            OshaTalkTranslated(
                title = "Electrical Lockout / Tagout & GFCI",
                tradeTag = "Electrical / MEP",
                bullets = listOf(
                    "De-energize, lock, tag, and test circuit dead with a known-working tester before touching conductors.",
                    "Keep GFCI protection (4–6 mA US trip level) on all temporary cords and wet-saw outlets.",
                    "Inspect cords for nicked insulation and missing ground prongs daily."
                )
            ),
            OshaTalkTranslated(
                title = "Saws, Nailguns & Eye/Ear PPE",
                tradeTag = "Carpentry / Trim",
                bullets = listOf(
                    "Keep lower circular-saw guards unpinned & check riving knife on table saws.",
                    "Never put a hand in the nailer's line of fire — nails can deflect through studs and travel well past the work. Use a full-sequential trigger, keep the tool pointed away from yourself and others, disconnect air/power before clearing jams or handing the tool off, and wear eye protection.",
                    "Safety glasses (ANSI Z87.1) & hearing protection on before the first cut."
                )
            )
        ),
        "es" to listOf(
            OshaTalkTranslated(
                title = "Marcas 811 de Servicios y Apuntalamiento",
                tradeTag = "Excavación / Cimientos",
                bullets = listOf(
                    "Llama al 811 antes de excavar. Las zonas de tolerancia dependen de la ley estatal: en Michigan usa excavación suave (a mano o vacío) dentro de 4 ft a cada lado de las marcas de servicios. Verifica la zona de tu estado antes de excavar en otro lugar.",
                    "Toda zanja de 4 ft+ requiere escalera o salida a menos de 25 ft.",
                    "Las zanjas de 5 ft o más requieren sistema de protección (talud, bancal o cajón de entibado), salvo que estén totalmente en roca estable. Por debajo de 5 ft, una persona competente igual inspecciona y decide si hace falta protección. La persona competente inspecciona a diario y tras lluvia o cualquier cambio de condiciones; mantén la tierra a 2 ft+ del borde."
                )
            ),
            OshaTalkTranslated(
                title = "Protección contra Caídas, Escaleras y Arnés",
                tradeTag = "Estructura / Techos",
                bullets = listOf(
                    "Coloca escaleras en ángulo 4:1, sobresaliendo 3 ft sobre el apoyo superior y amarradas.",
                    "La protección contra caídas se exige generalmente desde 6 ft en construcción, pero la altura varía según la tarea: andamios desde 10 ft; escaleras y montaje de acero tienen reglas propias.",
                    "Barandas: pasamanos superior a 42\" ± 3\" (200 lb), barra intermedia a la mitad y rodapiés donde se requiera. Las tapas de aberturas deben soportar al menos 2× el peso de trabajadores, equipos y materiales y marcarse 'HOLE' o 'COVER'."
                )
            ),
            OshaTalkTranslated(
                title = "Polvo de Sílice, Quemaduras y Protección de Varilla",
                tradeTag = "Concreto / Albañilería",
                bullets = listOf(
                    "Los controles de sílice dependen de cada tarea según la Tabla 1 de OSHA (29 CFR 1926.1153): el control exigido depende de la herramienta y la tarea, y algunas requieren respirador incluso con corte húmedo o ventilación. Consulta la Tabla 1 para tu tarea exacta antes de cortar, pulir o mezclar.",
                    "Los tapones tipo hongo por sí solos NO protegen contra empalamiento. Protege toda punta vertical expuesta de varilla con tapas antiempalamiento reforzadas con acero, canaletas de madera o doblando las barras, o usa protección contra caídas que impida caer sobre ellas (OSHA 29 CFR 1926.701(b)).",
                    "Usa botas y guantes impermeables: el cemento húmedo causa quemaduras químicas sin sentir calor."
                )
            ),
            OshaTalkTranslated(
                title = "Bloqueo / Etiquetado Eléctrico (LOTO) y GFCI",
                tradeTag = "Electricidad / MEP",
                bullets = listOf(
                    "Desenergiza, bloquea, etiqueta y verifica ausencia de voltaje antes de tocar conductores.",
                    "Mantén protección GFCI (disparo EE. UU. 4–6 mA) en todas las extensiones temporales y sierras de agua.",
                    "Revisa a diario cables cortados o clavijas sin tierra."
                )
            ),
            OshaTalkTranslated(
                title = "Sierras, Clavadoras y EPP Visual/Auditivo",
                tradeTag = "Carpintería / Acabados",
                bullets = listOf(
                    "No trabes la guarda inferior de la sierra circular y revisa la cuchilla separadora.",
                    "Nunca pongas la mano en la línea de disparo de la clavadora: los clavos pueden desviarse en los postes y salir lejos de la pieza. Usa gatillo secuencial completo, apunta lejos de ti y de otros, desconecta aire/corriente antes de destrabar o pasar la herramienta y usa protección ocular.",
                    "Lentes ANSI Z87.1 y protección auditiva puestos antes del primer corte."
                )
            )
        ),
        "fr" to listOf(
            OshaTalkTranslated(
                title = "Repérage Réseaux 811 & Blindage de Tranchées",
                tradeTag = "Terrassement / Fondations",
                bullets = listOf(
                    "Appelez le 811 avant de creuser. Les zones de tolérance relèvent de la loi de l'État : au Michigan, utilisez l'excavation douce (manuelle ou aspiration) dans un rayon de 4 pi de chaque côté des marquages. Vérifiez la zone de votre État ailleurs.",
                    "Toute tranchée de 1,2 m+ (4 pi) exige une échelle à moins de 7,5 m.",
                    "Les tranchées de 5 pi ou plus exigent un système de protection (talutage, gradins ou blindage), sauf si l'excavation est entièrement dans de la roche stable. Sous 5 pi, une personne compétente inspecte et décide si une protection est requise. Elle inspecte chaque jour et après la pluie ou tout changement de conditions ; déblais à 2 pi+ du bord."
                )
            ),
            OshaTalkTranslated(
                title = "Antichute, Échelles & Harnais de Toiture",
                tradeTag = "Charpente / Couverture",
                bullets = listOf(
                    "Angle d'échelle 4:1, dépassement de 1 m (3 pi) au palier supérieur et attachée.",
                    "La protection antichute est généralement exigée dès 6 pi en construction, mais les seuils varient selon la tâche : échafaudages 10 pi, échelles et charpente acier ont leurs propres règles.",
                    "Garde-corps : lisse haute à 42\" ± 3\" (200 lb), sous-lisse à mi-hauteur, plinthes au besoin. Les couvercles d'ouverture doivent supporter au moins 2× la charge prévue (travailleurs, matériel, matériaux) et porter la mention 'HOLE' ou 'COVER'."
                )
            ),
            OshaTalkTranslated(
                title = "Poussière de Silice, Brûlures & Protection des Fers",
                tradeTag = "Béton / Maçonnerie",
                bullets = listOf(
                    "Les contrôles silice sont spécifiques à chaque tâche selon le Tableau 1 OSHA (29 CFR 1926.1153) : la mesure requise dépend de l'outil et de la tâche, et certaines exigent un respirateur même avec coupe à l'eau ou aspiration. Vérifiez le Tableau 1 avant de couper, meuler ou malaxer.",
                    "Les capuchons champignons seuls ne protègent PAS contre l'empalement. Protégez chaque acier vertical exposé avec des capuchons anti-empalement renforcés acier, des goulottes bois, ou repliez les barres — ou utilisez un antichute empêchant toute chute dessus (OSHA 29 CFR 1926.701(b)).",
                    "Portez bottes et gants étanches : le ciment humide brûle chimiquement la peau."
                )
            ),
            OshaTalkTranslated(
                title = "Consignation Électrique (LOTO) & Protection GFCI",
                tradeTag = "Électricité / CVC",
                bullets = listOf(
                    "Coupez, consignez, étiquetez et vérifiez l'absence de tension (VAT) avant intervention.",
                    "Utilisez une protection GFCI (seuil de déclenchement US 4–6 mA) sur toutes les rallonges temporaires et scies à eau.",
                    "Contrôlez chaque matin l'isolation des câbles et les broches de terre."
                )
            ),
            OshaTalkTranslated(
                title = "Scies, Cloueurs & EPI Yeux/Oreilles",
                tradeTag = "Menuiserie / Finitions",
                bullets = listOf(
                    "Ne bloquez jamais le carter de scie circulaire et vérifiez le couteau diviseur.",
                    "Ne placez jamais une main dans la ligne de tir du cloueur : les clous peuvent dévier dans le bois et ressortir loin de la pièce. Utilisez une détente séquentielle complète, pointez loin de vous et des autres, débranchez air/alimentation avant de débloquer ou passer l'outil et portez des lunettes de protection.",
                    "Lunettes de sécurité et protections auditives avant la première coupe."
                )
            )
        ),
        "de" to listOf(
            OshaTalkTranslated(
                title = "Leitungspläne 811 & Grabenverbau",
                tradeTag = "Tiefbau / Fundamente",
                bullets = listOf(
                    "Vor dem Graben 811 anrufen. Schutzzonen sind Landesrecht — in Michigan gilt schonendes Freilegen (Handschachtung oder Saugbagger) innerhalb von 4 ft beiderseits der Markierungen. Prüfen Sie anderswo die Regel Ihres Bundesstaates.",
                    "Ab 1,25 m (4 ft) Grabentiefe Leiter/Ausstieg alle 7,5 m bereithalten.",
                    "Gräben ab 5 ft Tiefe brauchen ein Schutzsystem (Abböschen, Abtreppen oder Grabenverbau), außer vollständig im standfesten Fels. Unter 5 ft prüft eine befähigte Person und entscheidet über Schutzmaßnahmen. Tägliche Prüfung sowie nach Regen oder Zustandsänderungen; Aushub mind. 2 ft von der Kante."
                )
            ),
            OshaTalkTranslated(
                title = "Absturzsicherung, Leitern & Dachgurt",
                tradeTag = "Holzbau / Dach",
                bullets = listOf(
                    "Anlegeleitern im Verhältnis 4:1 aufstellen, 1 m Überstand und gegen Verrutschen sichern.",
                    "Absturzsicherung gilt im Bau generell ab 6 ft, die Auslösehöhen variieren jedoch nach Tätigkeit — Gerüste 10 ft, Leitern und Stahlbau haben eigene Regeln.",
                    "Geländer: Handlauf 42\" ± 3\" (200 lb), Zwischenholm auf halber Höhe, Bordbretter bei Bedarf. Bodenabdeckungen müssen mind. das 2-Fache der erwarteten Last (Personal, Gerät, Material) tragen und mit 'HOLE' oder 'COVER' markiert sein."
                )
            ),
            OshaTalkTranslated(
                title = "Quarzstaub, Verätzungen & Bewehrungsschutz",
                tradeTag = "Beton / Maurer",
                bullets = listOf(
                    "Quarzstaub-Schutzmaßnahmen sind nach OSHA Tabelle 1 (29 CFR 1926.1153) tätigkeitsabhängig — sie richten sich nach Werkzeug und Arbeitsschritt, und manche Tätigkeiten erfordern trotz Nassschnitt oder Absaugung Atemschutz. Vor Schneiden, Schleifen oder Mischen Tabelle 1 prüfen.",
                    "Einfache Pilzkappen schützen NICHT vor Aufspießen. Jedes herausstehende vertikale Bewehrungsende mit stahlverstärkten Aufspieß-Schutzkappen oder Holzkästen sichern, Stäbe umbiegen — oder Absturzsicherung einsetzen, die ein Stürzen darauf verhindert (OSHA 29 CFR 1926.701(b)).",
                    "Wasserdichte Handschuhe/Stiefel tragen — frischer Zement verursacht Verätzungen."
                )
            ),
            OshaTalkTranslated(
                title = "Freischalten (LOTO) & GFCI-Schutz",
                tradeTag = "Elektro / TGA",
                bullets = listOf(
                    "Freischalten, gegen Wiedereinschalten sichern und Spannungsfreiheit allpolig feststellen.",
                    "GFCI-Schutzschalter (US-Auslösestrom 4–6 mA) an allen Baustellenkabeln und Nassschneidern nutzen.",
                    "Kabel täglich auf beschädigte Mäntel und fehlende Schutzkontakte prüfen."
                )
            ),
            OshaTalkTranslated(
                title = "Sägen, Nagler & Augen-/Gehörschutz",
                tradeTag = "Zimmerei / Ausbau",
                bullets = listOf(
                    "Pendelschutzhauben nie festklemmen und Spaltkeil an Tischkreissägen prüfen.",
                    "Nie eine Hand in die Schusslinie des Naglers halten — Nägel können im Holz abgelenkt werden und weit über das Werkstück hinausfliegen. Voll-sequenziellen Auslöser nutzen, Gerät von sich und anderen weghalten, vor Störungsbeseitigung oder Übergabe Druckluft/Strom trennen und Augenschutz tragen.",
                    "Schutzbrille und Gehörschutz vor dem ersten Schnitt anlegen."
                )
            )
        ),
        "pt" to listOf(
            OshaTalkTranslated(
                title = "Marcação de Redes 811 e Escoramento de Valas",
                tradeTag = "Escavação / Sapatas",
                bullets = listOf(
                    "Ligue 811 antes de escavar. As zonas de tolerância são definidas por lei estadual — em Michigan, use escavação suave (manual ou a vácuo) dentro de 4 ft de cada lado das marcas. Verifique a zona do seu estado antes de escavar em outro local.",
                    "Valas com 1,2 m+ (4 ft) precisam de escada a cada 7,5 m.",
                    "Valas de 5 ft ou mais exigem sistema de proteção (talude, bancada ou escoramento), salvo se inteiramente em rocha estável. Abaixo de 5 ft, uma pessoa competente ainda inspeciona e decide se precisa proteção. A inspeção é diária e após chuva ou mudança de condições; mantenha terra a 2 ft+ da borda."
                )
            ),
            OshaTalkTranslated(
                title = "Proteção contra Quedas, Escadas e Cinto",
                tradeTag = "Estrutura / Telhado",
                bullets = listOf(
                    "Posicione escadas no ângulo 4:1, passando 90 cm do apoio superior e amarradas.",
                    "A proteção antiqueda é exigida em geral a partir de 6 ft na construção, mas varia por tarefa — andaimes 10 ft; escadas e montagem de aço têm regras próprias.",
                    "Guarda-corpos: barra superior a 42\" ± 3\" (200 lb), intermediária na metade e rodapé quando necessário. Tampas de aberturas devem suportar pelo menos 2× o peso de trabalhadores, equipamentos e materiais e ser marcadas 'HOLE' ou 'COVER'."
                )
            ),
            OshaTalkTranslated(
                title = "Pó de Sílica, Queimaduras e Proteção de Vergalhão",
                tradeTag = "Concreto / Alvenaria",
                bullets = listOf(
                    "Os controles de sílica dependem da tarefa pela Tabela 1 da OSHA (29 CFR 1926.1153) — o controle exigido varia conforme ferramenta e tarefa, e algumas exigem respirador mesmo com corte úmido ou ventilação. Consulte a Tabela 1 para sua tarefa exata antes de cortar, lixar ou misturar.",
                    "Ponteiras tipo cogumelo sozinhas NÃO protegem contra empalamento. Proteja toda ponta vertical exposta com tampas anti-empalamento reforçadas com aço, calhas de madeira ou dobre as barras — ou use proteção antiqueda que impeça cair sobre elas (OSHA 29 CFR 1926.701(b)).",
                    "Use botas e luvas impermeáveis — cimento molhado causa queimadura química."
                )
            ),
            OshaTalkTranslated(
                title = "Bloqueio Elétrico (LOTO) e Proteção GFCI",
                tradeTag = "Elétrica / Instalações",
                bullets = listOf(
                    "Desligue, bloqueie, etiquete e teste ausência de tensão antes de tocar fios.",
                    "Mantenha proteção GFCI (disparo EUA 4–6 mA) em todas as extensões e serras de água.",
                    "Inspecione cabos diariamente contra cortes ou pinos sem aterramento."
                )
            ),
            OshaTalkTranslated(
                title = "Serras, Pregadores e EPI Olhos/Ouvidos",
                tradeTag = "Carpintaria / Acabamento",
                bullets = listOf(
                    "Nunca trave a proteção inferior da serra circular e confira o cutelo divisor.",
                    "Nunca coloque a mão na linha de disparo do pregador — pregos podem desviar na madeira e atravessar além da peça. Use gatilho sequencial completo, aponte longe de você e dos colegas, desconecte ar/energia antes de desengasgar ou passar a ferramenta e use óculos de proteção.",
                    "Óculos de segurança e protetor auricular antes do primeiro corte."
                )
            )
        ),
        "vi" to listOf(
            OshaTalkTranslated(
                title = "Định Vị Đường Ngầm 811 & Chống Sạt Hố Đào",
                tradeTag = "Đào Đất / Móng",
                bullets = listOf(
                    "Gọi 811 trước khi đào. Vùng an toàn do luật từng bang quy định — tại Michigan phải đào mềm (đào tay hoặc hút chân không) trong phạm vi 4 ft mỗi bên vạch đánh dấu đường ngầm. Kiểm tra quy định bang của bạn trước khi đào nơi khác.",
                    "Rãnh sâu từ 4 ft trở lên phải có thang thoát hiểm trong khoảng 25 ft.",
                    "Rãnh sâu từ 5 ft trở lên cần hệ thống bảo vệ (vát taluy, giật cấp hoặc khung chống vách), trừ khi hoàn toàn nằm trong đá ổn định. Dưới 5 ft, người có thẩm quyền vẫn kiểm tra và quyết định có cần chống đỡ không. Kiểm tra hằng ngày và sau mưa hoặc mọi sự kiện làm thay đổi hiện trạng; đất đào cách mép 2 ft+."
                )
            ),
            OshaTalkTranslated(
                title = "Chống Ngã Cao, Thang & Dây Đai Mái",
                tradeTag = "Khung / Mái Nhà",
                bullets = listOf(
                    "Đặt thang nghiêng 4:1, nhô cao quá mép trên 3 ft và buộc cố định.",
                    "Chống ngã trong xây dựng thường bắt buộc từ độ cao 6 ft, nhưng mức áp dụng tùy công việc — giàn giáo 10 ft; thang và lắp dựng kết cấu thép có quy định riêng.",
                    "Lan can: thanh trên cao 42\" ± 3\" (chịu 200 lb), thanh giữa ở nửa chiều cao, tấm chắn chân khi cần. Nắp đậy lỗ sàn phải chịu ít nhất gấp 2 lần tải trọng người, thiết bị, vật tư đi qua và ghi rõ 'HOLE' hoặc 'COVER'."
                )
            ),
            OshaTalkTranslated(
                title = "Bụi Silic, Bỏng Xi Măng & Che Chắn Đầu Thép",
                tradeTag = "Bê Tông / Xây Tô",
                bullets = listOf(
                    "Kiểm soát bụi silic theo Bảng 1 OSHA (29 CFR 1926.1153) tùy từng công việc — biện pháp bắt buộc phụ thuộc dụng cụ và thao tác, một số việc vẫn cần khẩu trang lọc bụi ngay cả khi cắt ướt hoặc hút bụi. Kiểm tra Bảng 1 đúng công việc trước khi cắt, mài hay trộn.",
                    "Nút chụp hình nấm thông thường KHÔNG chống đâm xuyên. Bảo vệ mọi đầu thép dựng đứng bằng nắp chống đâm xuyên lõi thép, máng gỗ, bẻ gập đầu thép — hoặc dùng hệ chống ngã ngăn rơi xuống thép (OSHA 29 CFR 1926.701(b)).",
                    "Mang ủng và găng chống thấm — xi măng ướt gây bỏng hóa chất âm thầm."
                )
            ),
            OshaTalkTranslated(
                title = "Khóa Ngắt Nguồn Điện (LOTO) & Chống Giật GFCI",
                tradeTag = "Điện / Nước",
                bullets = listOf(
                    "Cắt nguồn, khóa thẻ và đo thử hết điện trước khi chạm vào dây dẫn.",
                    "Luôn dùng ổ chống giật GFCI (ngưỡng ngắt Mỹ 4–6 mA) cho dây nối tạm và máy cắt gạch ướt.",
                    "Kiểm tra dây điện mỗi sáng để phát hiện trầy vỏ hoặc mất chân tiếp địa."
                )
            ),
            OshaTalkTranslated(
                title = "Máy Cưa, Súng Bắn Đinh & Kính/Nút Tai",
                tradeTag = "Mộc / Hoàn Thiện",
                bullets = listOf(
                    "Không chèn kẹt chắn lưỡi dưới máy cưa đĩa; kiểm tra dao tách mạch cưa bàn.",
                    "Không bao giờ để tay trong đường bắn của súng bắn đinh — đinh có thể lệch qua thanh gỗ và bay vượt khỏi chi tiết. Dùng cò tuần tự hoàn toàn, hướng đầu súng ra xa mình và người khác, ngắt khí/điện trước khi gỡ kẹt hoặc chuyền máy, và đeo kính bảo hộ.",
                    "Đeo kính bảo hộ và chụp tai chống ồn trước đường cắt đầu tiên."
                )
            )
        ),
        "zh" to listOf(
            OshaTalkTranslated(
                title = "811 地下管线定位与基坑支护",
                tradeTag = "土方 / 基础",
                bullets = listOf(
                    "开挖前先拨打 811。管线安全容差区由各州法律规定——密歇根州要求在管线标记两侧各 4 英尺内采用软开挖（人工手挖或真空抽吸）。在其他州施工前请核实当地州规定。",
                    "深度达到 4 英尺以上的沟槽，横向每 25 英尺内需设逃生梯。",
                    "深度 5 英尺及以上的沟槽必须采取支护措施（放坡、台阶或支护箱），除非全部位于稳定岩层中。不足 5 英尺时仍须由胜任人员检查并决定是否需要防护。胜任人员须每日及雨后或工况变化后检查；弃土距槽边 2 英尺以上。"
                )
            ),
            OshaTalkTranslated(
                title = "高处防坠、梯子与屋面安全带",
                tradeTag = "木工结构 / 屋面",
                bullets = listOf(
                    "伸缩梯按 4:1 坡度架设，顶部超出支点 3 英尺并绑扎固定。",
                    "建筑施工一般从 6 英尺起要求防坠保护，但不同作业触发高度不同——脚手架为 10 英尺，梯子和钢结构吊装另有专门规定。",
                    "护栏：顶杆高 42\" ± 3\"（承受 200 磅外推力），中杆位于一半高度，按需设踢脚板。孔洞盖板须至少承受可能通过的人员、设备和材料总重的 2 倍，并标明 'HOLE' 或 'COVER'。"
                )
            ),
            OshaTalkTranslated(
                title = "混凝土硅尘防护、烧伤与钢筋防刺穿",
                tradeTag = "混凝土 / 砌筑",
                bullets = listOf(
                    "OSHA 表 1（29 CFR 1926.1153）的硅尘控制因工具和作业而异——部分工序即便已开启湿式作业或抽风吸尘，仍须佩戴呼吸防护器。切割、打磨或拌料前请核对表 1 对应工序要求。",
                    "普通蘑菇帽本身不能防止钢筋刺穿伤害。必须用带钢板加强的防刺穿护帽、木质护槽保护每根外露竖向钢筋，或将钢筋弯折——或使用防坠系统防止人员坠落到钢筋上（OSHA 29 CFR 1926.701(b)）。",
                    "穿戴防水靴和手套——湿水泥在感觉发热前就会造成化学灼伤。"
                )
            ),
            OshaTalkTranslated(
                title = "电气上锁挂牌 (LOTO) 与漏电保护 GFCI",
                tradeTag = "电气 / 水暖",
                bullets = listOf(
                    "触碰导线前必须断电、上锁、挂牌并用有效验电器验明无电。",
                    "所有临时拖线和湿切割机插座必须加装 GFCI 漏保（美国动作电流 4–6 mA）。",
                    "每天检查电缆外皮破损与接地插脚缺失情况。"
                )
            ),
            OshaTalkTranslated(
                title = "电锯、射钉枪与眼耳劳保用品",
                tradeTag = "木工 / 精装",
                bullets = listOf(
                    "切勿卡死圆锯下护罩，并检查台锯分料刀。",
                    "绝不可将手放在射钉枪射线上——钉子可能沿木料偏斜并飞出工件之外。使用全顺序触发扳机，枪口远离自己与他人，排卡或递交工具前断开气源/电源，并佩戴护目镜。",
                    "第一刀切割前先戴好安全护目镜和耳塞。"
                )
            )
        ),
        "tl" to listOf(
            OshaTalkTranslated(
                title = "811 Utility Locates at Trench Shoring",
                tradeTag = "Paghuhukay / Pundasyon",
                bullets = listOf(
                    "Tumawag sa 811 bago maghukay. Ang tolerance zone ay itinatakda ng batas ng estado — sa Michigan, gumamit ng soft excavation (hand dig o vacuum) sa loob ng 4 ft sa magkabilang gilid ng marka ng linya. Suriin ang zone ng iyong estado bago maghukay sa ibang lugar.",
                    "Ang hukay na 4 ft+ lalim ay kailangan ng hagdan bawat 25 ft.",
                    "Ang hukay na 5 ft o mas malalim ay kailangan ng protective system (sloping, benching, o trench box), maliban kung buong stable rock. Sa ilalim ng 5 ft, nagsusuri pa rin ang competent person kung kailangan ng proteksyon. Araw-araw at pagkatapos ng ulan o pagbabago ng kondisyon ang inspeksyon; ilayo ang lupa nang 2 ft+ sa gilid."
                )
            ),
            OshaTalkTranslated(
                title = "Fall Protection, Hagdan at Roof Harness",
                tradeTag = "Balangkas / Bubong",
                bullets = listOf(
                    "Itayo ang hagdan sa 4:1 anggulo, lampas ng 3 ft sa itaas at nakatali.",
                    "Karaniwang kailangan ang fall protection sa 6 ft sa construction, ngunit nag-iiba ayon sa gawain — scaffolds 10 ft; may sariling patakaran ang hagdan at steel erection.",
                    "Guardrails: top rail 42\" ± 3\" (200 lbs), midrail sa gitna, toeboards kung kailangan. Ang takip sa butas ay dapat kayang buhatin ang hindi bababa sa 2× bigat ng tao, gamit, at materyales at may markang 'HOLE' o 'COVER'."
                )
            ),
            OshaTalkTranslated(
                title = "Silica Dust, Cement Burns at Rebar Guards",
                tradeTag = "Konkreto / Masonry",
                bullets = listOf(
                    "Task-specific ang silica controls sa ilalim ng OSHA Table 1 (29 CFR 1926.1153) — nakadepende ito sa tool at gawain, at may mga gawaing nangangailangan pa rin ng respirator kahit may wet cutting o ventilation. Tingnan ang Table 1 para sa eksaktong gawain bago magputol, mag-grind, o maghalo.",
                    "HINDI sapat ang mushroom caps laban sa impalement. Protektahan ang bawat nakausling patayong bakal gamit ang steel-reinforced impalement caps, wood troughs, o itiklop ang bakal — o gumamit ng fall protection upang hindi mahulog dito (OSHA 29 CFR 1926.701(b)).",
                    "Magsuot ng waterproof gloves/boots — nakakasunog ng balat ang basang semento."
                )
            ),
            OshaTalkTranslated(
                title = "Electrical Lockout / Tagout at GFCI",
                tradeTag = "Kuryente / MEP",
                bullets = listOf(
                    "Patayin ang breaker, i-lock, lagyan ng tag, at i-test gamit ang tester bago hawakan.",
                    "Gumamit ng GFCI protection (4–6 mA US trip level) sa lahat ng extension cords at wet-saw.",
                    "Suriin araw-araw kung may sira ang wire o kulang ang ground prong."
                )
            ),
            OshaTalkTranslated(
                title = "Mga Lagari, Nailgun at Eye/Ear PPE",
                tradeTag = "Karpinterya / Trim",
                bullets = listOf(
                    "Huwag i-pin ang lower blade guard at suriin ang riving knife ng table saw.",
                    "Huwag kailanman ilagay ang kamay sa linya ng nailgun — maaaring lumiko ang pako sa kahoy at lumampas sa trabaho. Gumamit ng full-sequential trigger, itutok palayo sa sarili at iba, tanggalin ang hangin/kuryente bago mag-ayos ng jam o mag-abot ng tool, at magsuot ng eye protection.",
                    "Magsuot ng safety glasses at ear protection bago ang unang putol."
                )
            )
        ),
        "pl" to listOf(
            OshaTalkTranslated(
                title = "Lokalizacja Mediów 811 i Zabezpieczenie Wykopów",
                tradeTag = "Wykopy / Fundamenty",
                bullets = listOf(
                    "Zadzwoń pod 811 przed kopaniem. Strefy tolerancji określa prawo stanowe — w Michigan stosuj łagodne odkrywanie (ręczne lub próżniowe) w pasie 4 ft po obu stronach oznaczeń mediów. W innych stanach sprawdź lokalne przepisy.",
                    "Wykop powyżej 1,2 m (4 ft) wymaga drabiny ewakuacyjnej co 7,5 m.",
                    "Wykopy o głębokości 5 ft lub większej wymagają systemu zabezpieczeń (skarpowania, schodkowania lub obudowy), chyba że w całości w litej skale. Poniżej 5 ft osoba kompetentna ocenia potrzebę zabezpieczenia. Kontrola codziennie oraz po deszczu lub zmianie warunków; urobek min. 2 ft od krawędzi."
                )
            ),
            OshaTalkTranslated(
                title = "Ochrona przed Upadkiem, Drabiny i Szelki",
                tradeTag = "Konstrukcje / Dach",
                bullets = listOf(
                    "Ustaw drabinę pod kątem 4:1, wysuń min. 1 m (3 ft) ponad podest i przymocuj.",
                    "Ochrona przed upadkiem w budownictwie obowiązuje zwykle od 6 ft, lecz progi zależą od pracy — rusztowania 10 ft, drabiny i montaż stali mają własne zasady.",
                    "Balustrady: poręcz górna 42\" ± 3\" (200 lb), poręcz pośrednia w połowie, krawężniki w razie potrzeby. Pokrywy otworów muszą utrzymać min. 2× ciężar ludzi, sprzętu i materiałów oraz mieć napis 'HOLE' lub 'COVER'."
                )
            ),
            OshaTalkTranslated(
                title = "Pył Krzemionkowy, Oparzenia i Osłony Prętów",
                tradeTag = "Beton / Murarstwo",
                bullets = listOf(
                    "Środki ochrony przed krzemionką zależą od zadania wg Tabeli 1 OSHA (29 CFR 1926.1153) — dobiera się je do narzędzia i pracy, a część zadań wymaga półmaski nawet przy cięciu na mokro lub odciągu. Sprawdź Tabelę 1 przed cięciem, szlifowaniem lub mieszaniem.",
                    "Same plastikowe grzybki NIE chronią przed nabiciem. Zabezpiecz każdy wystający pionowy pręt nakładkami przeciw przebiciu ze stalową wkładką, korytkiem drewnianym lub zagnij pręty — albo stosuj ochronę przed upadkiem (OSHA 29 CFR 1926.701(b)).",
                    "Używaj wodoszczelnych butów i rękawic — mokry cement powoduje oparzenia chemiczne."
                )
            ),
            OshaTalkTranslated(
                title = "Blokada LOTO i Wyłącznik GFCI",
                tradeTag = "Elektryka / Instalacje",
                bullets = listOf(
                    "Odłącz zasilanie, zablokuj, oznacz i sprawdź brak napięcia przed pracą.",
                    "Stosuj zabezpieczenie GFCI (próg zadziałania USA 4–6 mA) na wszystkich przedłużaczach i piłach mokrych.",
                    "Codziennie sprawdzaj przewody pod kątem uszkodzeń izolacji i bolca uziemienia."
                )
            ),
            OshaTalkTranslated(
                title = "Piły, Gwoździarki i Środki Ochrony (ŚOI)",
                tradeTag = "Ciesielka / Wykończenia",
                bullets = listOf(
                    "Nigdy nie blokuj dolnej osłony piły tarczowej i sprawdzaj klin rozszczepiający.",
                    "Nigdy nie trzymaj dłoni na linii strzału gwoździarki — gwoździe mogą odbić się w drewnie i wylecieć daleko poza element. Używaj spustu sekwencyjnego, kieruj narzędzie od siebie i innych, odłącz powietrze/zasilanie przed usuwaniem zacięcia lub przekazaniem i noś okulary ochronne.",
                    "Załóż okulary ochronne i ochronniki słuchu przed pierwszym cięciem."
                )
            )
        ),
        "it" to listOf(
            OshaTalkTranslated(
                title = "Mappatura Reti 811 e Puntellamento Scavi",
                tradeTag = "Scavi / Fondazioni",
                bullets = listOf(
                    "Chiama l'811 prima di scavare. Le fasce di tolleranza sono fissate dalla legge statale: in Michigan usa scavo soffice (a mano o aspirazione) entro 4 ft da entrambi i lati dei segnali. Verifica la fascia del tuo stato prima di scavare altrove.",
                    "Ogni trincea oltre 1,2 m (4 ft) richiede una scala di uscita entro 7,5 m.",
                    "Le trincee di 5 ft o più richiedono sistemi di protezione (scarpata, gradoni o blindaggio), salvo scavo interamente in roccia stabile. Sotto i 5 ft una persona competente ispeziona e decide se serve protezione. Ispezione giornaliera e dopo pioggia o variazioni; riporto a 2 ft+ dal bordo."
                )
            ),
            OshaTalkTranslated(
                title = "Anticaduta, Scale e Imbracatura Tetto",
                tradeTag = "Carpenteria / Coperture",
                bullets = listOf(
                    "Posiziona le scale con inclinazione 4:1, sporgenti 1 m in cima e legate.",
                    "L'anticaduta in edilizia è generalmente richiesto da 6 ft, ma le soglie cambiano per attività: ponteggi 10 ft, scale e montaggio acciaio hanno regole proprie.",
                    "Parapetti: corrente superiore a 42\" ± 3\" (200 lb), corrente intermedio a metà, fermapiede ove richiesto. Le coperture dei fori devono reggere almeno 2× il carico previsto (lavoratori, attrezzature, materiali) ed essere marcate 'HOLE' o 'COVER'."
                )
            ),
            OshaTalkTranslated(
                title = "Polvere di Silice, Ustioni e Protezione Ferri",
                tradeTag = "Calcestruzzo / Muratura",
                bullets = listOf(
                    "I controlli silice dipendono dall'attività secondo la Tabella 1 OSHA (29 CFR 1926.1153): la misura dipende da utensile e lavorazione, e alcune richiedono respiratore anche con taglio ad acqua o aspirazione. Verifica la Tabella 1 prima di tagliare, molare o impastare.",
                    "I soli cappucci a fungo NON proteggono dall'impalamento. Proteggi ogni ferro verticale esposto con cappucci anti-impalamento rinforzati in acciaio, canaline in legno o piegando le barre — oppure usa sistemi anticaduta che impediscano di cadervi sopra (OSHA 29 CFR 1926.701(b)).",
                    "Indossa stivali e guanti impermeabili: il cemento umido provoca ustioni chimiche."
                )
            ),
            OshaTalkTranslated(
                title = "Sezionamento Elettrico LOTO e Protezione GFCI",
                tradeTag = "Elettrico / Impianti",
                bullets = listOf(
                    "Togli tensione, blocca, cartella e verifica assenza tensione prima di operare.",
                    "Usa sempre protezione GFCI (soglia USA 4–6 mA) su prolunghe e taglierine ad acqua.",
                    "Controlla quotidianamente l'integrità dei cavi e della messa a terra."
                )
            ),
            OshaTalkTranslated(
                title = "Seghe, Chiodatrici e DPI Occhi/Orecchie",
                tradeTag = "Falegnameria / Finiture",
                bullets = listOf(
                    "Non bloccare mai il carter inferiore della sega circolare e verifica il coltello divisore.",
                    "Non mettere mai una mano sulla linea di sparo della chiodatrice: i chiodi possono deviare nel legno e uscire ben oltre il pezzo. Usa grilletto sequenziale completo, punta lontano da te e dagli altri, scollega aria/corrente prima di sbloccare o passare l'utensile e indossa occhiali protettivi.",
                    "Indossa occhiali protettivi e cuffie prima del primo taglio."
                )
            )
        ),
        "ja" to listOf(
            OshaTalkTranslated(
                title = "811 地下埋設物確認＆掘削土留め",
                tradeTag = "掘削 / 基礎工事",
                bullets = listOf(
                    "掘削前に必ず811へ連絡すること。安全離隔幅は州法で定められており、ミシガン州では埋設表示の両側4フィート以内は手掘りまたは吸引掘削が必要。他州で掘削する前に各州の基準を確認すること。",
                    "深さ1.2m (4 ft) 以上の溝には横方向7.5m以内に昇降用はしごを設置。",
                    "深さ5 ft以上の溝は、全体が安定した岩盤である場合を除き防護工（法面勾配・段切り・土留め）が必要。5 ft未満でも有資格者が点検し防護要否を判断する。有資格者は毎日および降雨や状態変化後に点検し、残土は縁から2 ft以上離す。"
                )
            ),
            OshaTalkTranslated(
                title = "墜落制止・はしご・屋根ハーネス",
                tradeTag = "木造建方 / 屋根",
                bullets = listOf(
                    "はしごは4:1の角度で立て、上端より90cm (3 ft) 以上伸ばして固定。",
                    "建設作業の墜落防止は原則6 ftから適用されるが、作業により基準が異なる——足場は10 ft、はしごや鉄骨建方には独自の規定がある。",
                    "手すり：上桟42\" ± 3\"（200 lb耐力）、中桟は中間高さ、必要箇所に幅木を設置。床開口部の蓋は通過し得る作業員・機材・資材の2倍以上の荷重に耐え、'HOLE'または'COVER'と表示すること。"
                )
            ),
            OshaTalkTranslated(
                title = "シリカ粉じん対策・セメント皮膚炎・鉄筋防護",
                tradeTag = "コンクリート / 組積",
                bullets = listOf(
                    "シリカ対策はOSHA表1（29 CFR 1926.1153）で工具・作業ごとに定められており、湿式切断や集塵機使用時でも呼吸用保護具が必要な作業がある。切断・研磨・混練の前に該当作業の表1規定を確認すること。",
                    "通常のマッシュルームキャップ単体では刺突（貫通）を防げない。露出した縦向き鉄筋端部は鋼板補強付き耐貫通キャップや木製カバーで覆うか曲げ加工し、または鉄筋上への墜落を防ぐ墜落制止措置を講じること（OSHA 29 CFR 1926.701(b)）。",
                    "防水長靴と手袋を着用——生コンは熱を感じなくても化学熱傷を起こします。"
                )
            ),
            OshaTalkTranslated(
                title = "電気ロックアウト (LOTO) ＆漏電遮断器 GFCI",
                tradeTag = "電気 / 設備",
                bullets = listOf(
                    "作業前に電源遮断・施錠・札掛けを行い、検電器で無電圧を必ず確認。",
                    "仮設延長コードや湿式カッターにはGFCI漏電保護（米国遮断値4–6 mA）を常時接続。",
                    "コード被覆の傷やアースピンの欠損を毎朝点検。"
                )
            ),
            OshaTalkTranslated(
                title = "丸ノコ・釘打ち機＆保護メガネ/耳栓",
                tradeTag = "大工 / 内装仕上",
                bullets = listOf(
                    "丸ノコの下部安全カバーを絶対に固定せず、昇降盤の割刃を確認。",
                    "釘打ち機の射線上に絶対に手を置かないこと——釘は木材内で逸れて部材の外まで飛び出すことがある。完全単発トリガーを使用し、自分や他者から銃口を離し、詰まり解除や手渡し前にエア・電源を切り、保護メガネを着用する。",
                    "最初のカット前に保護メガネと耳栓・イヤーマフを着用。"
                )
            )
        )
    )

    private val CODE_DRILLS: Map<String, List<CodeDrillTranslated>> = mapOf(
        "en" to listOf(
            CodeDrillTranslated(
                title = "Drill 1: Residential Stair Stringer",
                codeRef = "IRC R311.7.5.1 (Max Riser 7-3/4\", Flight Variance <= 3/8\")",
                prompt = "Tap the section of this stair flight that FAILS municipal inspection:",
                explanation = "Step #3 riser is 8-1/2\" — exceeds the 7-3/4\" IRC maximum and violates the 3/8\" max difference between the greatest and smallest riser height (and tread depth) within the flight!"
            ),
            CodeDrillTranslated(
                title = "Drill 2: Load-Bearing Window Header",
                codeRef = "IRC Tables R602.7(1)/(2) — Header & Jack Stud Support",
                prompt = "Tap where structural jack-stud support is MISSING under this 6 ft load-bearing window header:",
                explanation = "Left jack-stud support is missing under the 6 ft load-bearing header (side-nailing to a king stud is never sufficient). Always size jack-stud count from IRC Tables R602.7(1)/(2) by span, building width, stories supported, and snow load — do NOT assume 1 jack stud per end is enough for a 6 ft load-bearing header (many require 2 per end)."
            ),
            CodeDrillTranslated(
                title = "Drill 3: Electrical Wire Protection",
                codeRef = "NEC 300.4(A)(1) — 1-1/4\" from Nearest Wood Edge",
                prompt = "Tap the NM-B cable bore that fails electrical rough-in without a 1/16\" steel nail plate:",
                explanation = "Cable at Stud #3 is bored closer than 1-1/4\" from the nearest edge of the wood member without a steel protection plate at least 1/16\" thick (NEC 300.4(A)(1)) — fasteners can puncture it!"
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
                codeRef = "IRC R311.7.5.1 (Contrahuella máx. 7-3/4\", Variación del tramo <= 3/8\")",
                prompt = "Toca la sección de esta escalera que REPRUEBA la inspección municipal:",
                explanation = "La contrahuella del escalón #3 mide 8-1/2\" — supera el máximo de 7-3/4\" IRC y excede el límite de 3/8\" entre la contrahuella (y huella) mayor y menor dentro del mismo tramo."
            ),
            CodeDrillTranslated(
                title = "Ejercicio 2: Dintel de Ventana Estructural",
                codeRef = "IRC Tablas R602.7(1)/(2) — Apoyo de Dintel y Puntales",
                prompt = "Toca dónde FALTA el apoyo estructural bajo este dintel de carga de 6 ft:",
                explanation = "Falta el apoyo de puntal (jack stud) izquierdo bajo el dintel de carga de 6 ft (clavar de lado al poste maestro nunca basta). El número de puntales se toma de las Tablas IRC R602.7(1)/(2) según claro, ancho del edificio, pisos y carga de nieve: NO asumas que 1 puntal por lado basta para 6 ft (a menudo requiere 2 por extremo)."
            ),
            CodeDrillTranslated(
                title = "Ejercicio 3: Protección de Cable Eléctrico",
                codeRef = "NEC 300.4(A)(1) — 1-1/4\" desde el borde de madera",
                prompt = "Toca el paso de cable NM-B que falla la inspección sin placa metálica de 1/16\":",
                explanation = "En el poste #3 el orificio está a menos de 1-1/4\" del borde más cercano del elemento de madera sin placa protectora de acero de al menos 1/16\" (NEC 300.4(A)(1)): un tornillo puede perforarlo."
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
                codeRef = "IRC R311.7.5.1 (Hauteur max 7-3/4\", Écart volée <= 3/8\")",
                prompt = "Touchez la zone de cet escalier qui ÉCHOUE au contrôle:",
                explanation = "La contremarche #3 fait 8-1/2\" — elle dépasse le maximum 7-3/4\" et l'écart maximal de 3/8\" entre la plus grande et la plus petite hauteur de marche (et profondeur de giron) de toute la volée !"
            ),
            CodeDrillTranslated(
                title = "Exercice 2 : Linteau de Fenêtre Porteur",
                codeRef = "IRC Tables R602.7(1)/(2) — Appui de Linteau",
                prompt = "Touchez l'endroit où le potelet d'appui MANQUE sous ce linteau porteur de 6 pi:",
                explanation = "L'appui gauche (jack stud) manque sous ce linteau porteur de 6 pi (le clouage latéral est interdit). Le nombre de potelets d'appui se lit dans les Tables IRC R602.7(1)/(2) selon portée, largeur du bâtiment, niveaux et charge de neige : ne présumez PAS qu'un seul potelet par extrémité suffit (souvent 2 par côté)."
            ),
            CodeDrillTranslated(
                title = "Exercice 3 : Protection de Câble Électrique",
                codeRef = "NEC 300.4(A)(1) — 1-1/4\" du bord du bois",
                prompt = "Touchez le perçage de câble sans plaque acier 1/16\" qui échoue au contrôle:",
                explanation = "Au montant #3, le trou est percé à moins de 1-1/4\" du bord le plus proche de la pièce en bois sans plaque d'acier d'au moins 1/16\" (NEC 300.4(A)(1)) : une fixation peut le percer !"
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
                codeRef = "IRC R311.7.5.1 (Max Steigung 7-3/4\", Lauf-Differenz <= 3/8\")",
                prompt = "Tippen Sie auf den Treppenabschnitt, der die Bauabnahme NICHT besteht:",
                explanation = "Stufe #3 hat 8-1/2\" Steigung — überschreitet das Maximum von 7-3/4\" und die max. Differenz von 3/8\" zwischen größter und kleinster Steigung (und Auftrittstiefe) im gesamten Treppenlauf!"
            ),
            CodeDrillTranslated(
                title = "Übung 2: Tragender Fenstersturz",
                codeRef = "IRC Tabellen R602.7(1)/(2) — Sturzauflager",
                prompt = "Tippen Sie auf das FEHLENDE Auflager unter diesem tragenden 6-ft-Fenstersturz:",
                explanation = "Links fehlt der Tragständer (Jack Stud) unter dem 6-ft-Sturz (seitliches Nageln reicht nicht). Die Anzahl der Jack Studs richtet sich nach IRC-Tabellen R602.7(1)/(2) (Spannweite, Gebäudebreite, Geschosse, Schneelast) — NICHT annehmen, dass 1 Jack Stud je Seite für 6 ft ausreicht (oft sind 2 je Seite nötig)."
            ),
            CodeDrillTranslated(
                title = "Übung 3: Schutz von Elektroleitungen",
                codeRef = "NEC 300.4(A)(1) — 1-1/4\" zur Holzkante",
                prompt = "Tippen Sie auf die Kabelbohrung ohne 1/16\"-Stahlschutzplatte:",
                explanation = "An Ständer #3 liegt der Bohrlochrand näher als 1-1/4\" zur nächstgelegenen Kante des Holzbauteils ohne mind. 1/16\" dicke Stahlschutzplatte (NEC 300.4(A)(1)) — Schrauben können das Kabel durchbohren!"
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
                codeRef = "IRC R311.7.5.1 (Espelho máx 7-3/4\", Variação do lance <= 3/8\")",
                prompt = "Toque no trecho desta escada que REPROVA na inspeção:",
                explanation = "O espelho #3 tem 8-1/2\" — ultrapassa o máximo de 7-3/4\" e viola o limite de 3/8\" entre o maior e o menor espelho (e profundidade de piso) dentro do mesmo lance!"
            ),
            CodeDrillTranslated(
                title = "Exercício 2: Verga Estrutural de Janela",
                codeRef = "IRC Tabelas R602.7(1)/(2) — Apoio de Verga",
                prompt = "Toque onde FALTA apoio estrutural sob esta verga estrutural de 6 ft:",
                explanation = "Falta o pontalete (jack stud) esquerdo sob a verga de 6 ft (pregação lateral não suporta carga). A quantidade de pontaletes vem das Tabelas IRC R602.7(1)/(2) conforme vão, largura do edifício, pavimentos e carga de neve — NÃO presuma que 1 por extremidade basta (geralmente exige 2 por lado)."
            ),
            CodeDrillTranslated(
                title = "Exercício 3: Proteção de Fiação Elétrica",
                codeRef = "NEC 300.4(A)(1) — 1-1/4\" da borda da madeira",
                prompt = "Toque na passagem de cabo sem chapa de aço 1/16\" que reprova:",
                explanation = "No montante #3 o furo está a menos de 1-1/4\" da borda mais próxima da peça de madeira sem chapa protetora de aço de pelo menos 1/16\" (NEC 300.4(A)(1)) — fixadores podem perfurá-lo!"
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
                codeRef = "IRC R311.7.5.1 (Cổ bậc tối đa 7-3/4\", Lệch cả vế <= 3/8\")",
                prompt = "Chạm vào đoạn cầu thang KHÔNG ĐẠT nghiệm thu:",
                explanation = "Bậc số 3 cao 8-1/2\" — vượt mức tối đa 7-3/4\" của IRC và vượt quá giới hạn chênh lệch 3/8\" giữa bậc cao nhất và thấp nhất (cũng như chiều sâu mặt bậc) trong toàn bộ vế thang!"
            ),
            CodeDrillTranslated(
                title = "Bài 2: Lanh Tô Cửa Sổ Chịu Lực",
                codeRef = "IRC Bảng R602.7(1)/(2) — Gối Đỡ Lanh Tô",
                prompt = "Chạm vào vị trí THIẾU cột đỡ dưới thanh lanh tô chịu lực 6 ft:",
                explanation = "Thiếu cột chống phụ (jack stud) bên trái dưới thanh lanh tô 6 ft (đóng đinh ngang không đạt). Số cột chống phụ phải tra Bảng IRC R602.7(1)/(2) theo nhịp, chiều rộng nhà, số tầng và tải tuyết — KHÔNG mặc định 1 cột mỗi đầu là đủ cho lanh tô chịu lực 6 ft (thường cần 2 cột mỗi đầu)."
            ),
            CodeDrillTranslated(
                title = "Bài 3: Bảo Vệ Dây Điện Trong Tường",
                codeRef = "NEC 300.4(A)(1) — Cách mép gỗ 1-1/4\"",
                prompt = "Chạm vào lỗ khoan dây điện thiếu tấm thép bảo vệ 1/16\":",
                explanation = "Ở cột gỗ #3, mép lỗ khoan cách mép gần nhất của thanh gỗ dưới 1-1/4\" mà không có tấm thép bảo vệ dày ít nhất 1/16\" (NEC 300.4(A)(1)) — vít có thể đâm thủng dây!"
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
                codeRef = "IRC R311.7.5.1 (最大踢面 7-3/4\"，整段高差 <= 3/8\")",
                prompt = "点击此楼梯段中未能通过市政验收的违规部位：",
                explanation = "第 3 级踏步踢面高达 8-1/2\"——超出 IRC 最大限值 7-3/4\"，且超过整段楼梯中最大与最小踢面高度（及踏面深度）差值不得大于 3/8\" 的规定！"
            ),
            CodeDrillTranslated(
                title = "练习 2：承重窗过梁支撑",
                codeRef = "IRC 表 R602.7(1)/(2) — 过梁与短立柱支撑",
                prompt = "点击 6 英尺承重窗过梁下方缺少结构支撑的位置：",
                explanation = "6 英尺承重过梁左侧缺少短立柱 (Jack Stud) 支撑（绝不能仅靠侧钉固定）。短立柱数量必须依据跨度、建筑宽度、承重层数及雪荷载查阅 IRC 表 R602.7(1)/(2)——切勿假定每端 1 根就够 6 英尺承重过梁使用（通常每端需 2 根）。"
            ),
            CodeDrillTranslated(
                title = "练习 3：强电穿线管/线缆保护",
                codeRef = "NEC 300.4(A)(1) — 距木构件最近边缘 1-1/4\"",
                prompt = "点击未装 1/16\" 钢质护钉板而不合格的 NM-B 穿线孔：",
                explanation = "3 号立柱处孔洞边缘距木构件最近边缘不足 1-1/4\" 且未安装厚度不小于 1/16\" 的钢质保护板（NEC 300.4(A)(1)）——紧固件可能刺穿线缆！"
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
                codeRef = "IRC R311.7.5.1 (Max Riser 7-3/4\", Flight Variance <= 3/8\")",
                prompt = "I-tap ang bahagi ng hagdan na BAGSAK sa inspeksyon:",
                explanation = "Ang Step #3 ay 8-1/2\" — lampas sa 7-3/4\" IRC maximum at lumabag sa 3/8\" max na pagkakaiba sa pagitan ng pinakamalaki at pinakamaliit na riser (at tread depth) sa buong flight!"
            ),
            CodeDrillTranslated(
                title = "Drill 2: Load-Bearing Window Header",
                codeRef = "IRC Tables R602.7(1)/(2) — Header & Jack Stud Support",
                prompt = "I-tap kung saan KULANG ang jack-stud support sa ilalim ng 6 ft load-bearing header:",
                explanation = "Kulang ng kaliwang jack stud sa ilalim ng 6 ft load-bearing header (hindi sapat ang side-nailing sa king stud). Kunin ang bilang ng jack stud sa IRC Tables R602.7(1)/(2) batay sa span, lapad ng gusali, palapag, at snow load — HUWAG ipalagay na sapat ang 1 jack bawat dulo (madalas 2 bawat dulo)."
            ),
            CodeDrillTranslated(
                title = "Drill 3: Proteksyon ng Wire sa Pader",
                codeRef = "NEC 300.4(A)(1) — 1-1/4\" mula sa Gilid ng Kahoy",
                prompt = "I-tap ang butas ng NM-B cable na walang 1/16\" steel nail plate:",
                explanation = "Ang butas sa Stud #3 ay mas malapit sa 1-1/4\" mula sa pinakamalapit na gilid ng kahoy nang walang steel protection plate na hindi bababa sa 1/16\" ang kapal (NEC 300.4(A)(1)) — maaari itong tamaan ng turnilyo!"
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
                codeRef = "IRC R311.7.5.1 (Maks. stopień 7-3/4\", Różnica w biegu <= 3/8\")",
                prompt = "Wskaż na rysunku element schodów, który NIE PRZEJDZIE odbioru:",
                explanation = "Wysokość 3. stopnia to 8-1/2\" — przekracza dopuszczalne 7-3/4\" oraz limit 3/8\" różnicy między największą a najmniejszą wysokością podstopnicy (i głębokością stopnia) w całym biegu!"
            ),
            CodeDrillTranslated(
                title = "Ćwiczenie 2: Nadproże Okienne Nośne",
                codeRef = "IRC Tabele R602.7(1)/(2) — Podparcie Nadproża",
                prompt = "Wskaż miejsce, gdzie BRAKUJE podparcia pod tym 6-stopowym nadprożem nośnym:",
                explanation = "Brakuje lewego słupka podporowego (jack stud) pod 6-stopowym nadprożem nośnym (same gwoździe boczne nie wystarczą). Liczbę słupków dobiera się z Tabel IRC R602.7(1)/(2) wg rozpiętości, szerokości budynku, kondygnacji i obciążenia śniegiem — NIE zakładaj, że 1 słupek na stronę wystarczy (często wymagane są 2)."
            ),
            CodeDrillTranslated(
                title = "Ćwiczenie 3: Ochrona Przewodów Elektrycznych",
                codeRef = "NEC 300.4(A)(1) — 1-1/4\" od krawędzi drewna",
                prompt = "Wskaż przejście przewodu bez stalowej płytki ochronnej 1/16\":",
                explanation = "W słupku #3 otwór jest bliżej niż 1-1/4\" od najbliższej krawędzi elementu drewnianego bez stalowej płytki ochronnej gr. min. 1/16\" (NEC 300.4(A)(1)) — wkręt może przebić izolację!"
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
                codeRef = "IRC R311.7.5.1 (Alzata max 7-3/4\", Scarto rampa <= 3/8\")",
                prompt = "Tocca il punto di questa scala che NON SUPERA l'ispezione:",
                explanation = "Il gradino #3 ha un'alzata di 8-1/2\" — supera il massimo di 7-3/4\" e il limite di 3/8\" tra l'alzata (e pedata) maggiore e minore nell'intera rampa!"
            ),
            CodeDrillTranslated(
                title = "Esercizio 2: Architrave Finestra Portante",
                codeRef = "IRC Tabelle R602.7(1)/(2) — Appoggio Architrave",
                prompt = "Tocca dove MANCA il supporto strutturale sotto questo architrave portante da 6 ft:",
                explanation = "Manca il montante d'appoggio sinistro (jack stud) sotto l'architrave portante da 6 ft (la sola chiodatura laterale non regge). Il numero di montanti si legge dalle Tabelle IRC R602.7(1)/(2) per luce, larghezza edificio, piani e carico neve: NON presumere che 1 per lato basti (spesso ne servono 2 per lato)."
            ),
            CodeDrillTranslated(
                title = "Esercizio 3: Protezione Cavo Elettrico",
                codeRef = "NEC 300.4(A)(1) — 1-1/4\" dal bordo del legno",
                prompt = "Tocca il foro del cavo NM-B privo di piastrina metallica 1/16\":",
                explanation = "Sul montante #3 il foro dista meno di 1-1/4\" dal bordo più vicino dell'elemento in legno senza piastra protettiva in acciaio spessa almeno 1/16\" (NEC 300.4(A)(1)): una vite può forarlo!"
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
                codeRef = "IRC R311.7.5.1 (蹴上最大 7-3/4\"、階段内差 <= 3/8\")",
                prompt = "完了検査で不合格となる階段箇所をタップしてください：",
                explanation = "3段目の蹴上が8-1/2\"あり、基準上限の7-3/4\"および階段一連内の最大・最小蹴上（および踏面奥行）の差3/8\"以内という規定に違反しています！"
            ),
            CodeDrillTranslated(
                title = "演習 2：耐力壁 窓まぐさ受け",
                codeRef = "IRC 表 R602.7(1)/(2) — まぐさ・ジャッキスタッド支持",
                prompt = "6フィート耐力壁窓まぐさ下で構造支持材が欠けている箇所をタップ：",
                explanation = "6フィート耐力まぐさの左側受け柱（ジャッキスタッド）が抜けています（横釘止めだけでは不可）。必要本数はスパン・建物幅・支持階数・積雪荷重に応じてIRC表R602.7(1)/(2)から算定し、6フィート耐力まぐさに片側1本で足りると決めつけないこと（片側2本が必要な場合が多い）。"
            ),
            CodeDrillTranslated(
                title = "演習 3：壁内電気配線の釘打ち保護",
                codeRef = "NEC 300.4(A)(1) — 木材端から 1-1/4\"",
                prompt = "1/16\"鋼製ネイルプレート無しで検査不合格となるケーブル貫通部をタップ：",
                explanation = "3番間柱では穴の縁から木材部材の最も近い端までの距離が1-1/4\"未満なのに厚さ1/16\"以上の鋼製保護プレートがありません（NEC 300.4(A)(1)）——ビスが貫通する危険があります！"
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
