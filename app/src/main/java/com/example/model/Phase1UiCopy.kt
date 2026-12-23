package com.example.model

/**
 * 11-language localized UI copy for Phase 1 daily jobsite upgrades:
 * Build tab pin toggles, Daily Deck, Job Pulse pill, Tape Math & voice input,
 * Job Hub Basket Needed/Ordered/Delivered chips & summary, and Change Order field approval slips.
 */
object Phase1UiCopy {

    val ALL_KEYS: List<String> = listOf(
        "PIN_TOOL_PREFIX",
        "UNPIN_TOOL_PREFIX",
        "DAILY_DECK_SUFFIX",
        "TAPE_BTN",
        "PULSE_DELIVERED",
        "PULSE_CUTS",
        "DAILY_DECK_EMPTY",
        "DAILY_DECK_TITLE",
        "TAPE_TITLE",
        "TAPE_SUB",
        "CLOSE_BTN",
        "TAPE_EXPR_LBL",
        "SPEAK_TAPE_BTN",
        "VOICE_BEST_EFFORT_NOTE",
        "VOICE_UNAVAILABLE_NOTE",
        "VOICE_FAILED_NOTE",
        "VOICE_PROMPT_EX",
        "VOICE_HEARD",
        "CLEAR_BTN",
        "FRACTIONS_HDR",
        "OPERATORS_HDR",
        "COPY_RESULT_BTN",
        "SEND_QR_BTN",
        "TAPE_CUT_CHECK",
        "TAPE_QR_NOTE",
        "COPIED_WORD",
        "TAPE_DIV_ZERO_ERR",
        "TAPE_FMT_ERR",
        "TAPE_ENTER_HINT",
        "STATUS_NEEDED",
        "STATUS_ORDERED",
        "STATUS_DELIVERED",
        "BASKET_EMPTY_HINT",
        "BASKET_SHORTAGE_BTN",
        "BASKET_CART_HDR",
        "BASKET_SNAP_BTN",
        "BASKET_RESET_BTN",
        "BASKET_REMOVE_BTN",
        "BASKET_EST_COST_LBL",
        "CO_SLIP_BTN",
        "CO_HDR",
        "CO_FIELD_RECORD_BADGE",
        "CO_REASON_LBL",
        "CO_REASON_HINT",
        "CO_BASE_CONTRACT_LBL",
        "CO_INITIALS_LBL",
        "CO_INITIALS_HINT",
        "CO_STAMP_PREFIX",
        "CO_CONTRACT_HDR",
        "CO_ORIG_CONTRACT_LBL",
        "CO_PRIOR_CO_LBL",
        "CO_THIS_CO_LBL",
        "CO_UPDATED_TOTAL_LBL",
        "CO_SAVE_BTN",
        "CO_SEND_SLIP_BTN",
        "CO_COPY_SLIP_BTN",
        "CO_EMPTY_HISTORY",
        "CO_HISTORY_HDR",
        "CO_APPROVED_CHIP",
        "CO_DECLINED_CHIP",
        "CO_PENDING_CHIP",
        "CO_STAMP_BTN",
        "CO_PRINT_PDF_PRO",
        "CO_PRINT_PDF",
        "CO_SLIP_TITLE",
        "CO_SMS_APPROVAL_HINT",
        "SAW_NEXT_CUT_HDR",
        "SAW_DONE_NEXT_BTN",
        "SAW_DONE_FINISH_BTN",
        "SAW_PREV_BTN",
        "SAW_SKIP_BTN",
        "SAW_ALL_DONE_BANNER",
        "SAW_SHARE_CUT_LIST_BTN",
        "SAW_NOTE_OFFLINE",
        "CREW_INVITE_BTN",
        "CREW_QR_INVITE_TITLE",
        "CREW_QR_INVITE_SUB",
        "CREW_QR_INVITE_SHARE_MSG",
        "CLASS_QR_INVITE_TITLE",
        "CLASS_QR_INVITE_SUB",
        "CLASS_QR_INVITE_SHARE_MSG",
        "SHARE_APP_QR_TITLE",
        "SHARE_APP_QR_SUB",
        "SHARE_APP_TEXT_BTN",
        "DONE_BTN",
        "SETTINGS_LANG_LBL",
        "SETTINGS_OFFLINE_LANG_NOTE",
        "ACADEMY_BANNER_SUB"
    )

    fun pinToolDesc(toolTitle: String, isPinned: Boolean, lang: String): String {
        val action = text(if (isPinned) "UNPIN_TOOL_PREFIX" else "PIN_TOOL_PREFIX", lang)
        val deck = text("DAILY_DECK_SUFFIX", lang)
        return "$action $toolTitle — $deck"
    }

    fun text(key: String, lang: String): String = when (key) {
        "PIN_TOOL_PREFIX" -> when (lang) {
            "es" -> "Fijar"; "fr" -> "Épingler"; "de" -> "Anheften"; "pt" -> "Fixar"
            "vi" -> "Ghim"; "zh" -> "固定"; "tl" -> "I-pin"; "pl" -> "Przypnij"
            "it" -> "Fissa"; "ja" -> "固定"; else -> "Pin"
        }
        "UNPIN_TOOL_PREFIX" -> when (lang) {
            "es" -> "Desfijar"; "fr" -> "Désépingler"; "de" -> "Lösen"; "pt" -> "Desafixar"
            "vi" -> "Bỏ ghim"; "zh" -> "取消固定"; "tl" -> "I-unpin"; "pl" -> "Odepnij"
            "it" -> "Rimuovi"; "ja" -> "固定解除"; else -> "Unpin"
        }
        "DAILY_DECK_SUFFIX" -> when (lang) {
            "es" -> "Mi Cubierta Diaria"; "fr" -> "Mon Tableau du Jour"; "de" -> "Mein Tages-Deck"; "pt" -> "Meu Painel Diário"
            "vi" -> "Bảng Việc Hôm Nay"; "zh" -> "我的每日常用"; "tl" -> "My Daily Deck"; "pl" -> "Mój Pulpit Dnia"
            "it" -> "Pannello Giornaliero"; "ja" -> "本日の固定ツール"; else -> "My Daily Deck"
        }
        "TAPE_BTN" -> when (lang) {
            "es" -> "📏 Cinta"; "fr" -> "📏 Mètre"; "de" -> "📏 Maß"; "pt" -> "📏 Trena"
            "vi" -> "📏 Thước"; "zh" -> "📏 尺算"; "tl" -> "📏 Tape"; "pl" -> "📏 Miara"
            "it" -> "📏 Metro"; "ja" -> "📏 テープ"; else -> "📏 Tape"
        }
        "PULSE_DELIVERED" -> when (lang) {
            "es" -> "entregados"; "fr" -> "livrés"; "de" -> "geliefert"; "pt" -> "entregues"
            "vi" -> "đã giao"; "zh" -> "已送达"; "tl" -> "naideliver"; "pl" -> "dostarczono"
            "it" -> "consegnati"; "ja" -> "納品済"; else -> "delivered"
        }
        "PULSE_CUTS" -> when (lang) {
            "es" -> "cortes"; "fr" -> "coupes"; "de" -> "Schnitte"; "pt" -> "cortes"
            "vi" -> "lần cắt"; "zh" -> "项切割"; "tl" -> "putol"; "pl" -> "cięć"
            "it" -> "tagli"; "ja" -> "カット"; else -> "cuts"
        }
        "DAILY_DECK_EMPTY" -> when (lang) {
            "es" -> "★ MI CUBIERTA DIARIA — TOCA ☆ EN CUALQUIER HERRAMIENTA PARA FIJAR"
            "fr" -> "★ MON TABLEAU DU JOUR — TOUCHEZ ☆ SUR UN OUTIL POUR L'ÉPINGLER"
            "de" -> "★ MEIN TAGES-DECK — ☆ BEI EINEM WERKZEUG ANTIPPEN ZUM ANHEFTEN"
            "pt" -> "★ MEU PAINEL DIÁRIO — TOQUE EM ☆ EM QUALQUER FERRAMENTA PARA FIXAR"
            "vi" -> "★ BẢNG VIỆC HÔM NAY — CHẠM ☆ TRÊN CÔNG CỤ ĐỂ GHIM"
            "zh" -> "★ 我的每日常用 — 点击任意工具旁的 ☆ 即可固定"
            "tl" -> "★ MY DAILY DECK — I-TAP ANG ☆ SA ANUMANG TOOL PARA I-PIN"
            "pl" -> "★ MÓJ PULPIT DNIA — KLIKNIJ ☆ NA NARZĘDZIU, ABY PRZYPIĄĆ"
            "it" -> "★ PANNELLO GIORNALIERO — TOCCA ☆ SU UNO STRUMENTO PER FISSARLO"
            "ja" -> "★ 本日の固定ツール — ツール右上の ☆ をタップしてピン留め"
            else -> "★ MY DAILY DECK — TAP ☆ ON ANY TOOL TO PIN"
        }
        "DAILY_DECK_TITLE" -> when (lang) {
            "es" -> "★ MI CUBIERTA DIARIA"; "fr" -> "★ MON TABLEAU DU JOUR"; "de" -> "★ MEIN TAGES-DECK"
            "pt" -> "★ MEU PAINEL DIÁRIO"; "vi" -> "★ BẢNG VIỆC HÔM NAY"; "zh" -> "★ 我的每日常用"
            "tl" -> "★ MY DAILY DECK"; "pl" -> "★ MÓJ PULPIT DNIA"; "it" -> "★ PANNELLO GIORNALIERO"
            "ja" -> "★ 本日の固定ツール"; else -> "★ MY DAILY DECK"
        }

        // Tape Math Dialog
        "TAPE_TITLE" -> when (lang) {
            "es" -> "📏 CÁLCULO DE CINTA"; "fr" -> "📏 CALCUL MÈTRE"; "de" -> "📏 MASSBAND-RECHNER"
            "pt" -> "📏 CÁLCULO DE TRENA"; "vi" -> "📏 TÍNH THƯỚC ĐO"; "zh" -> "📏 卷尺计算器"
            "tl" -> "📏 TAPE MATH"; "pl" -> "📏 KALKULATOR MIARY"; "it" -> "📏 CALCOLO METRO"
            "ja" -> "📏 尺・フィート計算"; else -> "📏 TAPE MATH"
        }
        "TAPE_SUB" -> when (lang) {
            "es" -> "Pies, pulgadas y fracciones de 1/16\" para usar con guantes."
            "fr" -> "Pieds, pouces et fractions 1/16\" utilisables avec des gants."
            "de" -> "Fuß, Zoll & 1/16\"-Brüche mit großen Tasten für Handschuhe."
            "pt" -> "Pés, polegadas e frações de 1/16\" com teclas para luvas."
            "vi" -> "Tính feet, inch & phân số 1/16\" với phím lớn dễ bấm khi đeo găng."
            "zh" -> "适配手套操作：随时计算英尺、英寸与 1/16\" 分数。"
            "tl" -> "Pang-guwantes na feet, inches at 1/16\" fractions kahit saan sa app."
            "pl" -> "Stopy, cale i ułamki 1/16\" z dużymi klawiszami do rękawic."
            "it" -> "Piedi, pollici e frazioni 1/16\" con tasti comodi anche coi guanti."
            "ja" -> "手袋のまま使えるフィート・インチ・1/16\"分数電卓。"
            else -> "Gloves-on feet, inches & 1/16\" fractions anywhere in the app."
        }
        "CLOSE_BTN" -> when (lang) {
            "es" -> "Cerrar ✕"; "fr" -> "Fermer ✕"; "de" -> "Schließen ✕"; "pt" -> "Fechar ✕"
            "vi" -> "Đóng ✕"; "zh" -> "关闭 ✕"; "tl" -> "Isara ✕"; "pl" -> "Zamknij ✕"
            "it" -> "Chiudi ✕"; "ja" -> "閉じる ✕"; else -> "Close ✕"
        }
        "TAPE_EXPR_LBL" -> when (lang) {
            "es" -> "Expresión de cinta (ej. 14' 7 3/8\" - 5' 9 7/8\")"
            "fr" -> "Expression mètre (ex. 14' 7 3/8\" - 5' 9 7/8\")"
            "de" -> "Maß-Ausdruck (z.B. 14' 7 3/8\" - 5' 9 7/8\")"
            "pt" -> "Expressão de trena (ex. 14' 7 3/8\" - 5' 9 7/8\")"
            "vi" -> "Phép đo thước (vd 14' 7 3/8\" - 5' 9 7/8\")"
            "zh" -> "尺算式（例：14' 7 3/8\" - 5' 9 7/8\"）"
            "tl" -> "Tape expression (hal. 14' 7 3/8\" - 5' 9 7/8\")"
            "pl" -> "Działanie miary (np. 14' 7 3/8\" - 5' 9 7/8\")"
            "it" -> "Espressione metro (es. 14' 7 3/8\" - 5' 9 7/8\")"
            "ja" -> "計算式（例: 14' 7 3/8\" - 5' 9 7/8\"）"
            else -> "Tape expression (e.g. 14' 7 3/8\" - 5' 9 7/8\")"
        }
        "SPEAK_TAPE_BTN" -> when (lang) {
            "es" -> "🎙️ Dictar medida"; "fr" -> "🎙️ Dicter mesure"; "de" -> "🎙️ Maß einsprechen"
            "pt" -> "🎙️ Falar medida"; "vi" -> "🎙️ Đọc phép đo"; "zh" -> "🎙️ 语音算尺"
            "tl" -> "🎙️ Voice Math"; "pl" -> "🎙️ Dyktuj miarę"; "it" -> "🎙️ Detta misura"
            "ja" -> "🎙️ 音声で計算"; else -> "🎙️ Speak Tape Math"
        }
        "VOICE_BEST_EFFORT_NOTE" -> when (lang) {
            "es" -> "Entrada de voz: mejor esfuerzo / depende del equipo (solicita voz local si existe; puede requerir internet)."
            "fr" -> "Entrée vocale : au mieux / selon l'appareil (demande locale si dispo ; connexion parfois requise)."
            "de" -> "Spracheingabe: Best-Effort / geräteabhängig (fragt Offline-Sprache an, benötigt ggf. Internet)."
            "pt" -> "Entrada por voz: melhor esforço / depende do aparelho (tenta modo local, pode exigir internet)."
            "vi" -> "Nhập giọng nói: nỗ lực tối đa / tùy thiết bị (ưu tiên nhận dạng trên máy nếu có, có thể cần mạng)."
            "zh" -> "语音输入：尽力支持 / 因设备而异（仅请求本地语音，部分设备仍需联网）。"
            "tl" -> "Voice input: best-effort / device-dependent (hinihiling ang offline mode kung suportado, maaaring mangailangan ng internet)."
            "pl" -> "Wprowadzanie głosowe: zależne od urządzenia / best-effort (żąda trybu lokalnego, może wymagać internetu)."
            "it" -> "Voce: best-effort / dipendente dal dispositivo (richiede riconoscimento locale se disponibile; può servire rete)."
            "ja" -> "音声入力：ベストエフォート・端末依存（対応端末ではローカル優先を要求、通信が必要な場合があります）。"
            else -> "Voice input: best-effort / device-dependent (requests on-device speech when supported; may need internet)."
        }
        "VOICE_UNAVAILABLE_NOTE" -> when (lang) {
            "es" -> "Reconocimiento de voz no disponible en este equipo (mejor esfuerzo / depende del equipo) — usa el teclado."
            "fr" -> "Reconnaissance vocale indisponible sur cet appareil (selon l'appareil) — utilisez le clavier."
            "de" -> "Spracherkennung auf diesem Gerät nicht verfügbar (geräteabhängig) — nutzen Sie die Tasten."
            "pt" -> "Reconhecimento de voz indisponível neste aparelho (depende do aparelho) — use o teclado."
            "vi" -> "Thiết bị chưa hỗ trợ nhận giọng nói (tùy thiết bị) — hãy dùng bàn phím bên dưới."
            "zh" -> "当前设备不支持语音识别（尽力支持/因设备而异）— 请使用下方按键或手动输入。"
            "tl" -> "Walang voice recognition sa device na ito (best-effort / device-dependent) — gamitin ang keypad."
            "pl" -> "Brak rozpoznawania mowy na urządzeniu (zależne od urządzenia) — użyj klawiatury poniżej."
            "it" -> "Riconoscimento vocale non disponibile (dipendente dal dispositivo) — usa i tasti sotto."
            "ja" -> "この端末では音声認識を利用できません（端末依存）— 下のキーまたは手入力をお使いください。"
            else -> "Voice recognition is unavailable on this device (best-effort / device-dependent) — use the keypad or type above."
        }
        "VOICE_FAILED_NOTE" -> when (lang) {
            "es" -> "Servicio de voz no disponible (mejor esfuerzo / depende del equipo) — usa el teclado abajo."
            "fr" -> "Service vocal indisponible (au mieux / selon l'appareil) — utilisez le clavier."
            "de" -> "Sprachdienst nicht verfügbar (Best-Effort / geräteabhängig) — nutzen Sie die Tasten."
            "pt" -> "Serviço de voz indisponível (melhor esforço / depende do aparelho) — use o teclado."
            "vi" -> "Dịch vụ giọng nói không khả dụng (tùy thiết bị) — hãy dùng bàn phím bên dưới."
            "zh" -> "语音服务不可用（尽力支持/因设备而异）— 请改用按键或手动输入。"
            "tl" -> "Hindi maabot ang speech service (best-effort / device-dependent) — gamitin ang keypad."
            "pl" -> "Usługa mowy niedostępna (zależne od urządzenia) — użyj klawiatury."
            "it" -> "Servizio vocale non disponibile (best-effort / dipendente dal dispositivo) — usa i tasti."
            "ja" -> "音声サービスに接続できません（ベストエフォート・端末依存）— キーパッドをご利用ください。"
            else -> "Speech service unavailable (best-effort / device-dependent) — use the keypad or type above."
        }
        "VOICE_PROMPT_EX" -> when (lang) {
            "es" -> "Di ej. \"14 pies 7 y 3 octavos menos 5 pies 9\""
            "fr" -> "Dites ex. \"14 pieds 7 et 3 huitièmes moins 5 pieds 9\""
            "de" -> "Sagen Sie z.B. \"14 foot 7 and 3 eighths minus 5 foot 9\""
            "pt" -> "Diga ex. \"14 pés 7 e 3 oitavos menos 5 pés 9\""
            "vi" -> "Đọc vd \"14 foot 7 and 3 eighths minus 5 foot 9\""
            "zh" -> "请说出例如 \"14 foot 7 and 3 eighths minus 5 foot 9\""
            "tl" -> "Sabihin hal. \"14 foot 7 and 3 eighths minus 5 foot 9\""
            "pl" -> "Powiedz np. \"14 foot 7 and 3 eighths minus 5 foot 9\""
            "it" -> "Pronuncia es. \"14 foot 7 and 3 eighths minus 5 foot 9\""
            "ja" -> "例: \"14 foot 7 and 3 eighths minus 5 foot 9\""
            else -> "Say e.g. \"14 foot 7 and 3 eighths minus 5 foot 9\""
        }
        "VOICE_HEARD" -> when (lang) {
            "es" -> "🎙️ Escuchado:"; "fr" -> "🎙️ Entendu :"; "de" -> "🎙️ Verstanden:"; "pt" -> "🎙️ Ouvido:"
            "vi" -> "🎙️ Đã nghe:"; "zh" -> "🎙️ 识别结果："; "tl" -> "🎙️ Narinig:"; "pl" -> "🎙️ Usłyszano:"
            "it" -> "🎙️ Rilevato:"; "ja" -> "🎙️ 音声入力:"; else -> "🎙️ Heard:"
        }
        "CLEAR_BTN" -> when (lang) {
            "es" -> "Borrar"; "fr" -> "Effacer"; "de" -> "Leeren"; "pt" -> "Limpar"
            "vi" -> "Xóa"; "zh" -> "清空"; "tl" -> "Clear"; "pl" -> "Wyczyść"
            "it" -> "Pulisci"; "ja" -> "クリア"; else -> "Clear"
        }
        "FRACTIONS_HDR" -> when (lang) {
            "es" -> "FRACCIONES DE CINTA COMUNES"; "fr" -> "FRACTIONS COURANTES"; "de" -> "HÄUFIGE BRÜCHE"
            "pt" -> "FRAÇÕES COMUNS DA TRENA"; "vi" -> "PHÂN SỐ THƯỚC PHỔ BIẾN"; "zh" -> "常用卷尺分数"
            "tl" -> "KARANIWANG TAPE FRACTIONS"; "pl" -> "TYPOWE UŁAMKI MIARY"; "it" -> "FRAZIONI COMUNI DEL METRO"
            "ja" -> "よく使う分数キー"; else -> "COMMON TAPE FRACTIONS"
        }
        "OPERATORS_HDR" -> when (lang) {
            "es" -> "PIES, PULGADAS Y OPERADORES"; "fr" -> "PIEDS, POUCES ET OPÉRATEURS"; "de" -> "FUSS, ZOLL & OPERATOREN"
            "pt" -> "PÉS, POLEGADAS E OPERADORES"; "vi" -> "FEET, INCH & PHÉP TÍNH"; "zh" -> "英尺、英寸与运算符"
            "tl" -> "FEET, INCHES AT OPERATORS"; "pl" -> "STOPY, CALE I OPERATORY"; "it" -> "PIEDI, POLLICI E OPERATORI"
            "ja" -> "フィート・インチ・演算記号"; else -> "FEET, INCHES & OPERATORS"
        }
        "COPY_RESULT_BTN" -> when (lang) {
            "es" -> "📋 Copiar resultado"; "fr" -> "📋 Copier résultat"; "de" -> "📋 Ergebnis kopieren"
            "pt" -> "📋 Copiar resultado"; "vi" -> "📋 Sao chép"; "zh" -> "📋 复制结果"
            "tl" -> "📋 Kopyahin Resulta"; "pl" -> "📋 Kopiuj wynik"; "it" -> "📋 Copia risultato"
            "ja" -> "📋 結果をコピー"; else -> "📋 Copy Result"
        }
        "SEND_QR_BTN" -> when (lang) {
            "es" -> "📲 Enviar corte a QR"; "fr" -> "📲 Envoyer au QR Coupe"; "de" -> "📲 An Team-QR senden"
            "pt" -> "📲 Enviar corte ao QR"; "vi" -> "📲 Gửi vào QR Cắt"; "zh" -> "📲 发送到班组下料 QR"
            "tl" -> "📲 Ipadala sa Crew QR"; "pl" -> "📲 Wyślij cięcie do QR"; "it" -> "📲 Invia taglio a QR"
            "ja" -> "📲 作業員QRへ送信"; else -> "📲 Send Cut to Crew QR"
        }
        "TAPE_CUT_CHECK" -> when (lang) {
            "es" -> "Corte verificado"; "fr" -> "Vérif. coupe"; "de" -> "Schnittmaß"; "pt" -> "Corte conferido"
            "vi" -> "Kiểm tra kích thước"; "zh" -> "卷尺下料核对"; "tl" -> "Tape Cut Check"; "pl" -> "Sprawdzenie cięcia"
            "it" -> "Verifica taglio"; "ja" -> "カット寸法確認"; else -> "Tape Cut Check"
        }
        "TAPE_QR_NOTE" -> when (lang) {
            "es" -> "Generado desde Cálculo de Cinta"; "fr" -> "Créé depuis Calcul Mètre"; "de" -> "Aus Maßband-Rechner erstellt"
            "pt" -> "Gerado no Cálculo de Trena"; "vi" -> "Tạo từ Tính Thước Đo"; "zh" -> "由卷尺计算器生成"
            "tl" -> "Galing sa Tape Math"; "pl" -> "Utworzono z Kalkulatora Miary"; "it" -> "Creato da Calcolo Metro"
            "ja" -> "テープ計算から作成"; else -> "Generated from Tape Math"
        }
        "COPIED_WORD" -> when (lang) {
            "es" -> "Copiado"; "fr" -> "Copié"; "de" -> "Kopiert"; "pt" -> "Copiado"
            "vi" -> "Đã chép"; "zh" -> "已复制"; "tl" -> "Nakopya"; "pl" -> "Skopiowano"
            "it" -> "Copiato"; "ja" -> "コピー済"; else -> "Copied"
        }
        "TAPE_DIV_ZERO_ERR" -> when (lang) {
            "es" -> "No se puede dividir entre cero"; "fr" -> "Division par zéro impossible"; "de" -> "Division durch null nicht möglich"
            "pt" -> "Não é possível dividir por zero"; "vi" -> "Không thể chia cho 0"; "zh" -> "除数不能为零"
            "tl" -> "Hindi puwedeng mag-divide sa zero"; "pl" -> "Nie można dzielić przez zero"; "it" -> "Impossibile dividere per zero"
            "ja" -> "0で割ることはできません"; else -> "Cannot divide by zero"
        }
        "TAPE_FMT_ERR" -> when (lang) {
            "es" -> "Revisa el formato de medida:"; "fr" -> "Vérifiez le format :"; "de" -> "Maßformat prüfen:"
            "pt" -> "Confira o formato da medida:"; "vi" -> "Kiểm tra định dạng số đo:"; "zh" -> "请检查尺寸格式："
            "tl" -> "Suriin ang format ng sukat:"; "pl" -> "Sprawdź format miary:"; "it" -> "Controlla il formato misura:"
            "ja" -> "寸法の形式を確認してください:"; else -> "Check measurement format:"
        }
        "TAPE_ENTER_HINT" -> when (lang) {
            "es" -> "Ingresa una medida como 14' 7 3/8\" − 5' 9 7/8\""
            "fr" -> "Saisissez une mesure ex. 14' 7 3/8\" − 5' 9 7/8\""
            "de" -> "Maß eingeben wie 14' 7 3/8\" − 5' 9 7/8\""
            "pt" -> "Digite uma medida como 14' 7 3/8\" − 5' 9 7/8\""
            "vi" -> "Nhập phép đo như 14' 7 3/8\" − 5' 9 7/8\""
            "zh" -> "请输入尺寸表达式，如 14' 7 3/8\" − 5' 9 7/8\""
            "tl" -> "Maglagay ng sukat tulad ng 14' 7 3/8\" − 5' 9 7/8\""
            "pl" -> "Wpisz wymiar np. 14' 7 3/8\" − 5' 9 7/8\""
            "it" -> "Inserisci una misura come 14' 7 3/8\" − 5' 9 7/8\""
            "ja" -> "14' 7 3/8\" − 5' 9 7/8\" のように入力"
            else -> "Enter a tape measure like 14' 7 3/8\" − 5' 9 7/8\""
        }

        // Job Hub Basket Status Chips & Summary Bar
        "STATUS_NEEDED" -> when (lang) {
            "es" -> "Pendiente"; "fr" -> "À prévoir"; "de" -> "Benötigt"; "pt" -> "Necessário"
            "vi" -> "Cần mua"; "zh" -> "待采购"; "tl" -> "Kailangan"; "pl" -> "Potrzebne"
            "it" -> "Da ordinare"; "ja" -> "必要"; else -> "Needed"
        }
        "STATUS_ORDERED" -> when (lang) {
            "es" -> "Pedido"; "fr" -> "Commandé"; "de" -> "Bestellt"; "pt" -> "Pedido"
            "vi" -> "Đã đặt"; "zh" -> "已下单"; "tl" -> "Na-order"; "pl" -> "Zamówione"
            "it" -> "Ordinato"; "ja" -> "発注済"; else -> "Ordered"
        }
        "STATUS_DELIVERED" -> when (lang) {
            "es" -> "Entregado"; "fr" -> "Livré"; "de" -> "Geliefert"; "pt" -> "Entregue"
            "vi" -> "Đã giao"; "zh" -> "已送达"; "tl" -> "Naideliver"; "pl" -> "Dostarczono"
            "it" -> "Consegnato"; "ja" -> "納品済"; else -> "Delivered"
        }
        "BASKET_EMPTY_HINT" -> when (lang) {
            "es" -> "La lista está vacía. Calcula un trabajo y toca «Agregar al proyecto»."
            "fr" -> "Le panier est vide. Calculez un ouvrage puis touchez « Ajouter au projet »."
            "de" -> "Die Liste ist leer. Werkzeug berechnen und zum Projekt hinzufügen."
            "pt" -> "Lista vazia. Calcule uma etapa e toque em «Adicionar ao projeto»."
            "vi" -> "Giỏ vật tư trống. Tính một hạng mục rồi chạm «Thêm vào dự án»."
            "zh" -> "清单为空。在工具中计算后点击“加入清单”即可汇总于此。"
            "tl" -> "Walang laman ang basket. Mag-calculate at i-tap ang «Add to Basket»."
            "pl" -> "Lista jest pusta. Oblicz pozycję i kliknij «Dodaj do projektu»."
            "it" -> "Elenco vuoto. Calcola un lavoro e tocca «Aggiungi al progetto»."
            "ja" -> "リストは空です。計算結果から「案件に追加」を押すとここに表示されます。"
            else -> "Basket is empty. Run a tool, tap “Add to Basket,” and it lands here."
        }
        "BASKET_SHORTAGE_BTN" -> when (lang) {
            "es" -> "¿Faltante?"; "fr" -> "Manque ?"; "de" -> "Fehlmenge?"; "pt" -> "Falta?"
            "vi" -> "Thiếu hàng?"; "zh" -> "算缺口"; "tl" -> "Kulang?"; "pl" -> "Braki?"
            "it" -> "Mancanze?"; "ja" -> "不足確認"; else -> "Shortage?"
        }
        "BASKET_CART_HDR" -> when (lang) {
            "es" -> "🛒 Estado de materiales:"; "fr" -> "🛒 Suivi matériaux :"; "de" -> "🛒 Materialstatus:"
            "pt" -> "🛒 Status de materiais:"; "vi" -> "🛒 Tiến độ vật tư:"; "zh" -> "🛒 材料状态汇总："
            "tl" -> "🛒 Status ng Materyales:"; "pl" -> "🛒 Status materiałów:"; "it" -> "🛒 Stato materiali:"
            "ja" -> "🛒 資材ステータス："; else -> "🛒 Materials Status:"
        }
        "BASKET_SNAP_BTN" -> when (lang) {
            "es" -> "📸 Foto para marcar"; "fr" -> "📸 Photo pointage"; "de" -> "📸 Foto-Abhaken"
            "pt" -> "📸 Foto p/ conferir"; "vi" -> "📸 Chụp kiểm hàng"; "zh" -> "📸 拍照核料"
            "tl" -> "📸 Snap Checkoff"; "pl" -> "📸 Zdjęcie odbioru"; "it" -> "📸 Foto verifica"
            "ja" -> "📸 写真で検収"; else -> "📸 Snap to Checkoff"
        }
        "BASKET_RESET_BTN" -> when (lang) {
            "es" -> "↺ Reiniciar"; "fr" -> "↺ Réinit."; "de" -> "↺ Zurücksetzen"; "pt" -> "↺ Zerar"
            "vi" -> "↺ Đặt lại"; "zh" -> "↺ 重置状态"; "tl" -> "↺ I-reset"; "pl" -> "↺ Resetuj"
            "it" -> "↺ Azzera"; "ja" -> "↺ リセット"; else -> "↺ Reset Cart"
        }
        "BASKET_REMOVE_BTN" -> when (lang) {
            "es" -> "✕ quitar"; "fr" -> "✕ retirer"; "de" -> "✕ entfernen"; "pt" -> "✕ remover"
            "vi" -> "✕ xóa"; "zh" -> "✕ 移除"; "tl" -> "✕ alisin"; "pl" -> "✕ usuń"
            "it" -> "✕ rimuovi"; "ja" -> "✕ 削除"; else -> "✕ remove"
        }
        "BASKET_EST_COST_LBL" -> when (lang) {
            "es" -> "Costo est. $"; "fr" -> "Coût est. $"; "de" -> "Gesch. Kosten $"; "pt" -> "Custo est. $"
            "vi" -> "Dự kiến $"; "zh" -> "预估成本 $"; "tl" -> "Tantiya $"; "pl" -> "Szac. koszt $"
            "it" -> "Costo st. $"; "ja" -> "概算費用 $"; else -> "Est. cost $"
        }

        // Change Order Slips & Field Approval Record
        "CO_SLIP_BTN" -> when (lang) {
            "es" -> "🧾 Orden de Cambio"; "fr" -> "🧾 Avenant Chantier"; "de" -> "🧾 Nachtrag (CO)"
            "pt" -> "🧾 Ordem de Mudança"; "vi" -> "🧾 Phiếu Phát Sinh"; "zh" -> "🧾 工程变更单"
            "tl" -> "🧾 Change Order Slip"; "pl" -> "🧾 Zlecenie Zmian"; "it" -> "🧾 Variante Lavori"
            "ja" -> "🧾 追加工事変更書"; else -> "🧾 Change Order Slip"
        }
        "CO_HDR" -> when (lang) {
            "es" -> "🧾 ORDEN DE CAMBIO EN OBRA"; "fr" -> "🧾 AVENANT DE CHANTIER"; "de" -> "🧾 BAUSTELLEN-NACHTRAG"
            "pt" -> "🧾 AUTORIZAÇÃO DE MUDANÇA"; "vi" -> "🧾 PHIẾU THAY ĐỔI HẠNG MỤC"; "zh" -> "🧾 现场工程变更记录单"
            "tl" -> "🧾 MID-JOB CHANGE ORDER SLIP"; "pl" -> "🧾 KARTA ZMIAN NA BUDOWIE"; "it" -> "🧾 VARIANTE IN CORSO D'OPERA"
            "ja" -> "🧾 現場追加工事変更票"; else -> "🧾 MID-JOB CHANGE ORDER SLIP"
        }
        "CO_FIELD_RECORD_BADGE" -> when (lang) {
            "es" -> "Registro de aprobación en campo (no es una firma electrónica legalmente vinculante)"
            "fr" -> "Relevé d'approbation terrain (ne constitue pas une signature électronique légale)"
            "de" -> "Baustellen-Freigabebeleg (keine rechtsverbindliche E-Signatur)"
            "pt" -> "Registro de aprovação em campo (não é uma assinatura eletrônica com valor legal)"
            "vi" -> "Bản ghi xác nhận tại công trường (không phải chữ ký điện tử có giá trị pháp lý)"
            "zh" -> "现场确认记录（非具有法律约束力的电子签名）"
            "tl" -> "Field approval record (hindi legally binding na e-signature)"
            "pl" -> "Zapis akceptacji w terenie (nie jest prawnie wiążącym podpisem elektronicznym)"
            "it" -> "Registro di approvazione in cantiere (non è una firma elettronica legalmente vincolante)"
            "ja" -> "現場確認記録（法的拘束力のある電子署名ではありません）"
            else -> "Field approval record (not a legally binding e-signature)"
        }
        "CO_REASON_LBL" -> when (lang) {
            "es" -> "Trabajo extra / Condición imprevista"
            "fr" -> "Travaux supplémentaires / Imprévu"
            "de" -> "Zusatzarbeit / Unvorhergesehener Befund"
            "pt" -> "Serviço extra / Imprevisto de obra"
            "vi" -> "Công việc phát sinh / Hiện trạng mới"
            "zh" -> "新增工程 / 现场隐蔽变更说明"
            "tl" -> "Dagdag na trabaho / Detalye ng pagbabago"
            "pl" -> "Prace dodatkowe / Opis zmiany"
            "it" -> "Lavoro extra / Imprevisto riscontrato"
            "ja" -> "追加工事・現場変更内容"
            else -> "Extra Work / Unforeseen Condition Description"
        }
        "CO_REASON_HINT" -> when (lang) {
            "es" -> "ej. Reemplazar subsuelo podrido hallado al demoler"
            "fr" -> "ex. Remplacer sous-plancher pourri découvert au démontage"
            "de" -> "z.B. Morsche Unterkonstruktion nach Rückbau ersetzen"
            "pt" -> "ex. Trocar contrapiso apodrecido descoberto na reforma"
            "vi" -> "vd Thay tấm sàn mục phát hiện khi tháo dỡ"
            "zh" -> "例：拆除后发现基层腐朽需更换"
            "tl" -> "hal. Palitan ang bulok na subfloor pagkatapos ng tear-out"
            "pl" -> "np. Wymiana zgniłego podłoża po rozbiórce"
            "it" -> "es. Sostituire sottofondo marcio scoperto in demolizione"
            "ja" -> "例：解体後に見つかった腐食下地の交換"
            else -> "e.g. Replace rotted subfloor discovered after tear-out"
        }
        "CO_BASE_CONTRACT_LBL" -> when (lang) {
            "es" -> "Contrato base ($)"; "fr" -> "Contrat initial ($)"; "de" -> "Basisvertrag ($)"; "pt" -> "Contrato base ($)"
            "vi" -> "Hợp đồng gốc ($)"; "zh" -> "原合同金额 ($)"; "tl" -> "Base Contract Bid ($)"; "pl" -> "Umowa bazowa ($)"
            "it" -> "Contratto base ($)"; "ja" -> "元契約額 ($)"; else -> "Base Contract Bid ($)"
        }
        "CO_INITIALS_LBL" -> when (lang) {
            "es" -> "Iniciales de aprobación del cliente (registro en campo)"
            "fr" -> "Initiales d'approbation client (relevé terrain)"
            "de" -> "Kunden-Initialen zur Freigabe (Baustellenbeleg)"
            "pt" -> "Iniciais de aprovação do cliente (registro em campo)"
            "vi" -> "Chữ ký tắt xác nhận của khách (biên bản tại chỗ)"
            "zh" -> "客户现场确认缩写签名（现场确认记录）"
            "tl" -> "Client Approval Initials (field approval record)"
            "pl" -> "Inicjały akceptacji klienta (zapis terenowy)"
            "it" -> "Iniziali approvazione cliente (registro cantiere)"
            "ja" -> "施主確認イニシャル（現場確認記録）"
            else -> "Client Approval Initials (field approval record)"
        }
        "CO_INITIALS_HINT" -> when (lang) {
            "es" -> "ej. J.D."; "fr" -> "ex. J.D."; "de" -> "z.B. J.D."; "pt" -> "ex. J.D."
            "vi" -> "vd J.D."; "zh" -> "例：J.D."; "tl" -> "hal. J.D."; "pl" -> "np. J.D."
            "it" -> "es. J.D."; "ja" -> "例: J.D."; else -> "e.g. J.D."
        }
        "CO_STAMP_PREFIX" -> when (lang) {
            "es" -> "Marca de tiempo:"; "fr" -> "Horodatage :"; "de" -> "Zeitstempel:"; "pt" -> "Registro:"
            "vi" -> "Ghi nhận lúc:"; "zh" -> "确认时间："; "tl" -> "Na-record:"; "pl" -> "Zapisano:"
            "it" -> "Registrato:"; "ja" -> "確認日時："; else -> "Recorded:"
        }
        "CO_CONTRACT_HDR" -> when (lang) {
            "es" -> "RESUMEN DE CONTRATO ACTUALIZADO"
            "fr" -> "TOTAL CONTRAT MIS À JOUR"
            "de" -> "AKTUALISIERTE VERTRAGSSUMME"
            "pt" -> "RESUMO DO CONTRATO ATUALIZADO"
            "vi" -> "TỔNG GIÁ TRỊ HỢP ĐỒNG MỚI"
            "zh" -> "更新后合同总额汇总"
            "tl" -> "UPDATED CONTRACT TOTAL"
            "pl" -> "ZAKTUALIZOWANA WARTOŚĆ UMOWY"
            "it" -> "TOTALE CONTRATTO AGGIORNATO"
            "ja" -> "変更後契約合計"
            else -> "UPDATED CONTRACT TOTAL"
        }
        "CO_ORIG_CONTRACT_LBL" -> when (lang) {
            "es" -> "Contrato base"; "fr" -> "Contrat de base"; "de" -> "Basisvertrag"; "pt" -> "Contrato base"
            "vi" -> "Hợp đồng gốc"; "zh" -> "原合同额"; "tl" -> "Base Contract"; "pl" -> "Umowa bazowa"
            "it" -> "Contratto base"; "ja" -> "元請負金額"; else -> "Base Contract"
        }
        "CO_PRIOR_CO_LBL" -> when (lang) {
            "es" -> "Cambios aprobados"; "fr" -> "Avenants approuvés"; "de" -> "Freigegebene Nachträge"; "pt" -> "Mudanças aprovadas"
            "vi" -> "Phát sinh đã duyệt"; "zh" -> "已批准变更"; "tl" -> "Approved Change Orders"; "pl" -> "Zatwierdzone zmiany"
            "it" -> "Varianti approvate"; "ja" -> "承認済追加変更"; else -> "Approved Change Orders"
        }
        "CO_THIS_CO_LBL" -> when (lang) {
            "es" -> "Esta orden de cambio"; "fr" -> "Cet avenant"; "de" -> "Dieser Nachtrag"; "pt" -> "Esta mudança"
            "vi" -> "Phát sinh này"; "zh" -> "本次变更金额"; "tl" -> "This Change Order"; "pl" -> "To zlecenie"
            "it" -> "Questa variante"; "ja" -> "今回変更額"; else -> "This Change Order"
        }
        "CO_UPDATED_TOTAL_LBL" -> when (lang) {
            "es" -> "Total actualizado del contrato"; "fr" -> "Total contrat actualisé"; "de" -> "Neue Vertragssumme"
            "pt" -> "Total atualizado do contrato"; "vi" -> "Tổng hợp đồng cập nhật"; "zh" -> "更新后合同总额"
            "tl" -> "Updated Contract Total"; "pl" -> "Nowa suma umowy"; "it" -> "Totale contratto aggiornato"
            "ja" -> "改定後契約総額"; else -> "Updated Contract Total"
        }
        "CO_SAVE_BTN" -> when (lang) {
            "es" -> "💾 Guardar CO en obra"; "fr" -> "💾 Enregistrer CO"; "de" -> "💾 Nachtrag speichern"
            "pt" -> "💾 Salvar CO na obra"; "vi" -> "💾 Lưu phát sinh"; "zh" -> "💾 保存变更单到项目"
            "tl" -> "💾 I-save CO sa Job"; "pl" -> "💾 Zapisz zmianę"; "it" -> "💾 Salva variante"
            "ja" -> "💾 変更書を保存"; else -> "💾 Save CO to Job"
        }
        "CO_SEND_SLIP_BTN" -> when (lang) {
            "es" -> "📱 Enviar comprobante CO"; "fr" -> "📱 Envoyer fiche CO"; "de" -> "📱 Nachtrag per SMS/Teilen"
            "pt" -> "📱 Enviar ficha CO"; "vi" -> "📱 Gửi phiếu phát sinh"; "zh" -> "📱 发送变更确认单"
            "tl" -> "📱 Ipadala ang CO Slip"; "pl" -> "📱 Wyślij kartę CO"; "it" -> "📱 Invia scheda variante"
            "ja" -> "📱 変更確認票を送信"; else -> "📱 Send Change Order Slip"
        }
        "CO_COPY_SLIP_BTN" -> when (lang) {
            "es" -> "📋 Copiar ficha"; "fr" -> "📋 Copier fiche"; "de" -> "📋 Beleg kopieren"; "pt" -> "📋 Copiar ficha"
            "vi" -> "📋 Chép phiếu"; "zh" -> "📋 复制变更单"; "tl" -> "📋 Kopyahin Slip"; "pl" -> "📋 Kopiuj kartę"
            "it" -> "📋 Copia scheda"; "ja" -> "📋 票をコピー"; else -> "📋 Copy Slip"
        }
        "CO_EMPTY_HISTORY" -> when (lang) {
            "es" -> "Aún no hay órdenes de cambio guardadas. Toca Guardar CO en obra."
            "fr" -> "Aucun avenant enregistré pour ce chantier."
            "de" -> "Noch keine Nachträge gespeichert. Auf Speichern tippen."
            "pt" -> "Nenhuma ordem de mudança salva nesta obra ainda."
            "vi" -> "Chưa có phiếu phát sinh nào được lưu cho công trình này."
            "zh" -> "当前项目暂无已保存的变更单，点击上方按钮即可记录编号。"
            "tl" -> "Wala pang naka-save na change order sa job na ito."
            "pl" -> "Brak zapisanych zleceń zmian dla tego zlecenia."
            "it" -> "Nessuna variante salvata per questo cantiere."
            "ja" -> "保存済みの追加工事変更書はまだありません。"
            else -> "No saved change orders on this job yet. Tap Save CO to Job to log sequential COs."
        }
        "CO_HISTORY_HDR" -> when (lang) {
            "es" -> "Historial de órdenes de cambio"; "fr" -> "Historique des avenants"; "de" -> "Nachtragsverlauf"
            "pt" -> "Histórico de mudanças"; "vi" -> "Lịch sử phiếu phát sinh"; "zh" -> "已保存变更单记录"
            "tl" -> "Saved Change Order History"; "pl" -> "Historia zleceń zmian"; "it" -> "Storico varianti"
            "ja" -> "追加工事変更履歴"; else -> "Saved Change Order History"
        }
        "CO_APPROVED_CHIP" -> when (lang) {
            "es" -> "✅ Aprobado"; "fr" -> "✅ Approuvé"; "de" -> "✅ Freigegeben"; "pt" -> "✅ Aprovado"
            "vi" -> "✅ Đã duyệt"; "zh" -> "✅ 已确认"; "tl" -> "✅ Aprubado"; "pl" -> "✅ Zatwierdzone"
            "it" -> "✅ Approvato"; "ja" -> "✅ 承認済"; else -> "✅ Approved"
        }
        "CO_DECLINED_CHIP" -> when (lang) {
            "es" -> "❌ Rechazado"; "fr" -> "❌ Refusé"; "de" -> "❌ Abgelehnt"; "pt" -> "❌ Recusado"
            "vi" -> "❌ Từ chối"; "zh" -> "❌ 已拒绝"; "tl" -> "❌ Tinanggihan"; "pl" -> "❌ Odrzucone"
            "it" -> "❌ Rifiutato"; "ja" -> "❌ 却下"; else -> "❌ Declined"
        }
        "CO_PENDING_CHIP" -> when (lang) {
            "es" -> "⏳ Pendiente"; "fr" -> "⏳ En attente"; "de" -> "⏳ Offen"; "pt" -> "⏳ Pendente"
            "vi" -> "⏳ Chờ duyệt"; "zh" -> "⏳ 待确认"; "tl" -> "⏳ Nakabinbin"; "pl" -> "⏳ Oczekujące"
            "it" -> "⏳ In attesa"; "ja" -> "⏳ 保留中"; else -> "⏳ Pending"
        }
        "CO_STAMP_BTN" -> when (lang) {
            "es" -> "Registrar iniciales"; "fr" -> "Noter initiales"; "de" -> "Initialen erfassen"; "pt" -> "Registrar iniciais"
            "vi" -> "Ghi chữ ký tắt"; "zh" -> "补录确认缩写"; "tl" -> "I-stamp Initials"; "pl" -> "Zapisz inicjały"
            "it" -> "Registra iniziali"; "ja" -> "イニシャル記録"; else -> "Stamp Initials"
        }
        "CO_PRINT_PDF_PRO" -> when (lang) {
            "es" -> "🖨️ Guardar PDF Orden de Cambio · PRO"
            "fr" -> "🖨️ Enregistrer PDF Avenant · PRO"
            "de" -> "🖨️ Nachtrag als PDF · PRO"
            "pt" -> "🖨️ Salvar PDF Mudança · PRO"
            "vi" -> "🖨️ Lưu PDF Phát Sinh · PRO"
            "zh" -> "🖨️ 保存变更确认 PDF · PRO"
            "tl" -> "🖨️ Save Change Order PDF · PRO"
            "pl" -> "🖨️ Zapisz PDF Zmiany · PRO"
            "it" -> "🖨️ Salva PDF Variante · PRO"
            "ja" -> "🖨️ 変更書PDFを保存 · PRO"
            else -> "🖨️ Save Change Order PDF · PRO"
        }
        "CO_PRINT_PDF" -> when (lang) {
            "es" -> "🖨️ Imprimir / Guardar PDF Orden de Cambio"
            "fr" -> "🖨️ Imprimer / Enregistrer PDF Avenant"
            "de" -> "🖨️ Nachtrag drucken / PDF speichern"
            "pt" -> "🖨️ Imprimir / Salvar PDF Mudança"
            "vi" -> "🖨️ In / Lưu PDF Phiếu Phát Sinh"
            "zh" -> "🖨️ 打印 / 保存变更确认 PDF"
            "tl" -> "🖨️ Print / Save Change Order PDF"
            "pl" -> "🖨️ Drukuj / Zapisz PDF Zmiany"
            "it" -> "🖨️ Stampa / Salva PDF Variante"
            "ja" -> "🖨️ 追加工事変更書PDFを印刷/保存"
            else -> "🖨️ Print / Save Change Order PDF"
        }
        "CO_SLIP_TITLE" -> when (lang) {
            "es" -> "COMPROBANTE DE ORDEN DE CAMBIO (REGISTRO EN CAMPO)"
            "fr" -> "FICHE D'AVENANT CHANTIER (RELEVÉ TERRAIN)"
            "de" -> "NACHTRAGSBELEG (BAUSTELLEN-FREIGABE)"
            "pt" -> "FICHA DE ORDEM DE MUDANÇA (REGISTRO EM CAMPO)"
            "vi" -> "PHIẾU PHÁT SINH CÔNG TRÌNH (BIÊN BẢN TẠI CHỖ)"
            "zh" -> "工程变更确认单（现场确认记录）"
            "tl" -> "CHANGE ORDER FIELD APPROVAL RECORD"
            "pl" -> "KARTA ZMIAN NA BUDOWIE (ZAPIS TERENOWY)"
            "it" -> "SCHEDA VARIANTE LAVORI (REGISTRO CANTIERE)"
            "ja" -> "追加工事変更確認票（現場確認記録）"
            else -> "CHANGE ORDER FIELD APPROVAL RECORD"
        }
        "CO_SMS_APPROVAL_HINT" -> when (lang) {
            "es" -> "Responde \"APROBAR\" para confirmar este registro en campo antes de iniciar."
            "fr" -> "Répondez « APPROUVER » pour confirmer cet accord terrain avant travaux."
            "de" -> "Antworten Sie mit „FREIGABE“ zur Bestätigung vor Arbeitsbeginn."
            "pt" -> "Responda \"APROVAR\" para confirmar este registro em campo antes de iniciar."
            "vi" -> "Nhắn \"APPROVE\" để xác nhận trước khi thi công hạng mục phát sinh."
            "zh" -> "请回复“APPROVE”确认现场变更后再行施工。"
            "tl" -> "Mag-reply ng \"APPROVE\" para kumpirmahin ang field approval record bago simulan."
            "pl" -> "Odpowiedz „AKCEPTUJĘ”, aby potwierdzić zakres przed rozpoczęciem prac."
            "it" -> "Rispondi \"APPROVO\" per confermare la variante prima di procedere."
            "ja" -> "着工前の確認として「APPROVE」とご返信ください。"
            else -> "Reply \"APPROVE\" to confirm this field approval record before work proceeds."
        }

        // Saw-Station Focus Card (34sp Next Cut + 56dp Done -> Next Cut + Share Cut List)
        "SAW_NEXT_CUT_HDR" -> when (lang) {
            "es" -> "🪚 SIGUIENTE CORTE"; "fr" -> "🪚 PROCHAINE COUPE"; "de" -> "🪚 NÄCHSTER SCHNITT"
            "pt" -> "🪚 PRÓXIMO CORTE"; "vi" -> "🪚 ĐƯỜNG CẮT TIẾP"; "zh" -> "🪚 下一刀尺寸"
            "tl" -> "🪚 NEXT CUT"; "pl" -> "🪚 NASTĘPNE CIĘCIE"; "it" -> "🪚 PROSSIMO TAGLIO"
            "ja" -> "🪚 次のカット"; else -> "🪚 NEXT CUT"
        }
        "SAW_DONE_NEXT_BTN" -> when (lang) {
            "es" -> "✅ Listo → Siguiente corte"; "fr" -> "✅ Fait → Coupe suivante"; "de" -> "✅ Fertig → Nächster Schnitt"
            "pt" -> "✅ Pronto → Próximo corte"; "vi" -> "✅ Xong → Cắt tiếp theo"; "zh" -> "✅ 完成 → 下一刀"
            "tl" -> "✅ Done → Next Cut"; "pl" -> "✅ Gotowe → Następne cięcie"; "it" -> "✅ Fatto → Prossimo taglio"
            "ja" -> "✅ 完了 → 次のカット"; else -> "✅ Done → Next Cut"
        }
        "SAW_DONE_FINISH_BTN" -> when (lang) {
            "es" -> "✅ Listo — Cerrar hoja"; "fr" -> "✅ Fait — Terminer"; "de" -> "✅ Fertig — Blatt beenden"
            "pt" -> "✅ Pronto — Finalizar lista"; "vi" -> "✅ Xong — Hết danh sách"; "zh" -> "✅ 完成 — 本单结束"
            "tl" -> "✅ Done — Finish Sheet"; "pl" -> "✅ Gotowe — Zakończ listę"; "it" -> "✅ Fatto — Chiudi lista"
            "ja" -> "✅ 完了 — シート終了"; else -> "✅ Done — Finish Sheet"
        }
        "SAW_PREV_BTN" -> when (lang) {
            "es" -> "← Ant."; "fr" -> "← Préc."; "de" -> "← Zurück"; "pt" -> "← Ant."
            "vi" -> "← Trước"; "zh" -> "← 上一刀"; "tl" -> "← Prev"; "pl" -> "← Poprz."
            "it" -> "← Prec."; "ja" -> "← 前"; else -> "← Prev"
        }
        "SAW_SKIP_BTN" -> when (lang) {
            "es" -> "Saltar →"; "fr" -> "Passer →"; "de" -> "Überspr. →"; "pt" -> "Pular →"
            "vi" -> "Bỏ qua →"; "zh" -> "跳过 →"; "tl" -> "Skip →"; "pl" -> "Pomiń →"
            "it" -> "Salta →"; "ja" -> "スキップ →"; else -> "Skip →"
        }
        "SAW_ALL_DONE_BANNER" -> when (lang) {
            "es" -> "🎉 ¡TODOS LOS CORTES COMPLETOS — LISTO PARA INSTALAR!"
            "fr" -> "🎉 TOUTES LES COUPES TERMINÉES — PRÊT À POSER !"
            "de" -> "🎉 ALLE SCHNITTE FERTIG — BEREIT ZUM EINBAU!"
            "pt" -> "🎉 TODOS OS CORTES PRONTOS — PRONTO PARA INSTALAR!"
            "vi" -> "🎉 ĐÃ CẮT XONG TẤT CẢ — SẴN SÀNG LẮP ĐẶT!"
            "zh" -> "🎉 所有切割已完成 — 可直接安装！"
            "tl" -> "🎉 TAPOS NA LAHAT NG PUTOL — HANDA NANG IKABIT!"
            "pl" -> "🎉 WSZYSTKIE CIĘCIA GOTOWE — MOŻNA MONTOWAĆ!"
            "it" -> "🎉 TUTTI I TAGLI COMPLETATI — PRONTO PER IL MONTAGGIO!"
            "ja" -> "🎉 全カット完了 — 取付準備完了！"
            else -> "🎉 ALL CUTS COMPLETE — READY FOR INSTALL!"
        }
        "SAW_SHARE_CUT_LIST_BTN" -> when (lang) {
            "es" -> "📤 Compartir lista"; "fr" -> "📤 Partager liste"; "de" -> "📤 Schnittliste teilen"
            "pt" -> "📤 Enviar lista"; "vi" -> "📤 Gửi ds cắt"; "zh" -> "📤 分享文本下料单"
            "tl" -> "📤 Share Cut List"; "pl" -> "📤 Wyślij listę cięć"; "it" -> "📤 Condividi tagli"
            "ja" -> "📤 カット表を共有"; else -> "📤 Share Cut List"
        }
        "SAW_NOTE_OFFLINE" -> when (lang) {
            "es" -> "Calculadoras, obras guardadas y crear/escanear QR funcionan sin conexión. Traducción IA, clima, nube, cobros y voz dependen de red o equipo."
            "fr" -> "Calculatrices, chantiers enregistrés et création/scan QR fonctionnent hors ligne. IA, météo, cloud, facturation et voix dépendent du réseau ou de l'appareil."
            "de" -> "Rechner, gespeicherte Jobs sowie QR-Erstellung/-Scan laufen offline. KI-Übersetzung, Wetter, Cloud-Sync, Abrechnung & Sprache hängen von Netz oder Gerät ab."
            "pt" -> "Calculadoras, obras salvas e criar/ler QR funcionam offline. IA, clima, nuvem, cobrança e voz dependem de rede ou suporte do aparelho."
            "vi" -> "Máy tính, công trình đã lưu và tạo/quét QR dùng ngoại tuyến. AI dịch, thời tiết, đồng bộ, thanh toán và giọng nói phụ thuộc mạng hoặc thiết bị."
            "zh" -> "计算器、已保存项目与二维码生成/扫码可离线使用；AI 翻译、天气、云同步、计费和语音识别取决于网络或设备支持。"
            "tl" -> "Gumagana offline ang calculators, saved jobs at QR creation/scan. Ang AI, weather, sync, billing at speech ay nakadepende sa network o device support."
            "pl" -> "Kalkulatory, zapisane zlecenia oraz tworzenie/skan QR działają offline. AI, pogoda, synchronizacja, płatności i głos zależą od sieci lub urządzenia."
            "it" -> "Calcolatrici, lavori salvati e creazione/scansione QR funzionano offline. AI, meteo, sync, pagamenti e voce dipendono da rete o dispositivo."
            "ja" -> "計算機・保存済み案件・QR作成/スキャンはオフライン対応。AI翻訳・天気・同期・課金・音声は通信または端末機能に依存します。"
            else -> "Calculators, saved jobs, QR creation & scanning work offline. AI translation, weather, cloud sync, billing & speech depend on network or device support."
        }

        // Crew QR Invite, Class QR Invite & General App QR Invite
        "CREW_INVITE_BTN" -> when (lang) {
            "es" -> "📲 Invitar Cuadrilla QR"; "fr" -> "📲 Inviter Équipe QR"; "de" -> "📲 Team-QR-Einladung"
            "pt" -> "📲 Convite Equipe QR"; "vi" -> "📲 Mời Tổ Thợ QR"; "zh" -> "📲 班组扫码邀请"
            "tl" -> "📲 Crew QR Invite"; "pl" -> "📲 Zaproszenie Ekipy QR"; "it" -> "📲 Invito Squadra QR"
            "ja" -> "📲 作業班QR招待"; else -> "📲 Crew QR Invite"
        }
        "CREW_QR_INVITE_TITLE" -> when (lang) {
            "es" -> "📲 INVITACIÓN QR PARA CUADRILLA"; "fr" -> "📲 INVITATION QR ÉQUIPE"; "de" -> "📲 TEAM-QR-EINLADUNG"
            "pt" -> "📲 CONVITE QR PARA EQUIPE"; "vi" -> "📲 MỜI TỔ THỢ QUA QR"; "zh" -> "📲 班组二维码邀请"
            "tl" -> "📲 CREW QR INVITE"; "pl" -> "📲 ZAPROSZENIE QR DLA EKIPY"; "it" -> "📲 INVITO QR SQUADRA"
            "ja" -> "📲 作業班 QR 招待"; else -> "📲 CREW QR INVITE"
        }
        "CREW_QR_INVITE_SUB" -> when (lang) {
            "es" -> "Tu cuadrilla instala My Mastermind para recibir hojas de corte por QR en la sierra. Calculadoras y obras guardadas funcionan sin señal; IA, clima, nube, cobros y voz dependen de red o equipo."
            "fr" -> "Votre équipe installe My Mastermind pour scanner les fiches de coupe QR à la scie. Calculatrices et chantiers fonctionnent hors ligne ; IA, météo, cloud, paiements et voix dépendent du réseau ou de l'appareil."
            "de" -> "Ihr Team installiert My Mastermind für QR-Schnittlisten an der Säge. Rechner & gespeicherte Jobs laufen offline; KI, Wetter, Sync, Abrechnung & Sprache hängen von Netz oder Gerät ab."
            "pt" -> "Sua equipe instala o My Mastermind para ler listas de corte QR na serra. Calculadoras e obras salvas funcionam offline; IA, clima, sync, cobrança e voz dependem de rede ou aparelho."
            "vi" -> "Tổ thợ cài My Mastermind để quét bảng cắt QR ngay tại máy cưa. Máy tính & công trình lưu dùng offline; AI, thời tiết, đồng bộ, thanh toán và giọng nói tùy mạng hoặc máy."
            "zh" -> "班组安装 My Mastermind 即可在锯台扫码接收下料单。计算器和已保存项目可离线使用；AI、天气、云同步、计费和语音取决于网络或设备支持。"
            "tl" -> "Mag-scan para ma-install ng crew ang My Mastermind para sa QR cut sheets. Gumagana offline ang calculators at saved jobs; ang AI, weather, sync, billing at speech ay nakadepende sa network o device support."
            "pl" -> "Ekipa instaluje My Mastermind do skanowania list cięć QR przy pile. Kalkulatory i zapisane zlecenia działają offline; AI, pogoda, sync, płatności i głos zależą od sieci lub sprzętu."
            "it" -> "La squadra installa My Mastermind per leggere le liste tagli QR alla sega. Calcolatrici e lavori salvati funzionano offline; AI, meteo, sync, pagamenti e voce dipendono da rete o dispositivo."
            "ja" -> "職人が My Mastermind を入れると鋸台でカット表QRを読み取れます。計算機と保存案件はオフライン可。AI・天気・同期・課金・音声は通信や端末に依存します。"
            else -> "Have your saw crew scan to install My Mastermind for instant QR cut sheets. Calculators & saved jobs work offline; AI, weather, sync, billing & speech depend on network or device support."
        }
        "CREW_QR_INVITE_SHARE_MSG" -> when (lang) {
            "es" -> "Únete a mi cuadrilla en My Mastermind para hojas de corte QR en la sierra (calculadoras y obras guardadas funcionan sin señal; IA, clima, nube, cobros y voz dependen de red o equipo):"
            "fr" -> "Rejoignez l'équipe sur My Mastermind pour les fiches de coupe QR (calculatrices et chantiers hors ligne ; IA, météo, cloud, paiements et voix dépendent du réseau/appareil) :"
            "de" -> "Hol dir My Mastermind für unsere QR-Schnittlisten (Rechner & gespeicherte Jobs offline; KI, Wetter, Sync, Abrechnung & Sprache netz-/geräteabhängig):"
            "pt" -> "Entre na equipe pelo My Mastermind para listas de corte QR (calculadoras e obras salvas offline; IA, clima, sync, cobrança e voz dependem de rede/aparelho):"
            "vi" -> "Cài My Mastermind để nhận bảng cắt QR của tổ thợ (máy tính & công trình lưu dùng offline; AI, thời tiết, đồng bộ, thanh toán và giọng nói tùy mạng/thiết bị):"
            "zh" -> "加入班组使用 My Mastermind 接收锯台二维码下料单（计算器与已保存项目支持离线；AI、天气、云同步、计费和语音依赖网络或设备支持）："
            "tl" -> "Sumali sa crew gamit ang My Mastermind para sa QR cut sheets (offline ang calculators at saved jobs; network/device-dependent ang AI, weather, sync, billing at speech):"
            "pl" -> "Dołącz do ekipy w My Mastermind po listy cięć QR (kalkulatory i zapisane zlecenia offline; AI, pogoda, sync, płatności i głos zależą od sieci lub sprzętu):"
            "it" -> "Unisciti alla squadra su My Mastermind per le liste tagli QR (calcolatrici e lavori salvati offline; AI, meteo, sync, pagamenti e voce dipendono da rete/dispositivo):"
            "ja" -> "My Mastermind で現場のQRカット表を受信（計算機と保存案件はオフライン対応。AI・天気・同期・課金・音声は通信・端末に依存）："
            else -> "Join our jobsite crew on My Mastermind for instant QR cut sheets at the saw (calculators & saved jobs work offline; AI, weather, sync, billing & speech depend on network or device support):"
        }
        "CLASS_QR_INVITE_TITLE" -> when (lang) {
            "es" -> "🎓 INVITACIÓN QR PARA CLASE"; "fr" -> "🎓 INVITATION QR CLASSE"; "de" -> "🎓 KLASSEN-QR-EINLADUNG"
            "pt" -> "🎓 CONVITE QR DA TURMA"; "vi" -> "🎓 MỜI LỚP HỌC QUA QR"; "zh" -> "🎓 班级课程二维码邀请"
            "tl" -> "🎓 CLASS QR INVITE"; "pl" -> "🎓 ZAPROSZENIE QR DO KLASY"; "it" -> "🎓 INVITO QR CLASSE"
            "ja" -> "🎓 クラス QR 招待"; else -> "🎓 CLASS QR INVITE"
        }
        "CLASS_QR_INVITE_SUB" -> when (lang) {
            "es" -> "Proyecta este QR para que tus alumnos abran las prácticas X-Y, código y talleres. Calculadoras y obras guardadas funcionan sin conexión; IA, clima, nube, cobros y voz dependen de red o equipo."
            "fr" -> "Projetez ce QR pour que les élèves ouvrent les labos X-Y et quiz. Calculatrices et chantiers fonctionnent hors ligne ; IA, météo, cloud, paiements et voix dépendent du réseau ou de l'appareil."
            "de" -> "Zeigen Sie diesen QR im Unterricht für X-Y-Labore & Übungen. Rechner & gespeicherte Jobs laufen offline; KI, Wetter, Sync, Abrechnung & Sprache hängen von Netz oder Gerät ab."
            "pt" -> "Projete este QR para a turma acessar laboratórios X-Y e exercícios. Calculadoras e projetos salvos funcionam offline; IA, clima, sync, cobrança e voz dependem de rede ou aparelho."
            "vi" -> "Chiếu mã QR này để học viên mở bài tập X-Y và trắc nghiệm. Máy tính & bài lưu dùng offline; AI, thời tiết, đồng bộ, thanh toán và giọng nói tùy mạng hoặc thiết bị."
            "zh" -> "投屏此二维码，学生即可打开 X-Y 坐标实训与规范演练。计算器和已保存项目可离线使用；AI、天气、云同步、计费和语音取决于网络或设备支持。"
            "tl" -> "I-project ito para mabuksan ng klase ang X-Y labs at code drills. Gumagana offline ang calculators at saved jobs; ang AI, weather, sync, billing at speech ay nakadepende sa network o device support."
            "pl" -> "Wyświetl ten kod QR uczniom dla zadań X-Y i ćwiczeń normowych. Kalkulatory i zapisane zlecenia działają offline; AI, pogoda, sync, płatności i głos zależą od sieci lub sprzętu."
            "it" -> "Proietta questo QR alla classe per aprire laboratori X-Y ed esercizi. Calcolatrici e progetti salvati funzionano offline; AI, meteo, sync, pagamenti e voce dipendono da rete o dispositivo."
            "ja" -> "教室で投影して生徒がX-Y実習や演習にアクセス。計算機と保存案件はオフライン可。AI・天気・同期・課金・音声は通信や端末に依存します。"
            else -> "Project this QR so students can open X-Y geometry labs, shop drills & QR worksheets. Calculators & saved jobs work offline; AI, weather, sync, billing & speech depend on network or device support."
        }
        "CLASS_QR_INVITE_SHARE_MSG" -> when (lang) {
            "es" -> "Descarga My Mastermind para nuestras prácticas de taller, ejercicios de código y gráficas X-Y (calculadoras y obras guardadas funcionan sin señal; IA, clima, nube, cobros y voz dependen de red o equipo):"
            "fr" -> "Téléchargez My Mastermind pour nos TP d'atelier, quiz et maths X-Y (calculatrices et chantiers hors ligne ; IA, météo, cloud, paiements et voix dépendent du réseau/appareil) :"
            "de" -> "Lade My Mastermind für unsere Werkstatt-Übungen & X-Y-Mathe (Rechner & gespeicherte Jobs offline; KI, Wetter, Sync, Abrechnung & Sprache netz-/geräteabhängig):"
            "pt" -> "Baixe o My Mastermind para as aulas de oficina, código e gráficos X-Y (calculadoras e obras salvas offline; IA, clima, sync, cobrança e voz dependem de rede/aparelho):"
            "vi" -> "Tải My Mastermind cho lớp học thực hành, bài tập quy chuẩn và đồ thị X-Y (máy tính & dữ liệu lưu dùng offline; AI, thời tiết, đồng bộ, thanh toán và giọng nói tùy mạng/thiết bị):"
            "zh" -> "下载 My Mastermind 参与课堂实训、规范演练与 X-Y 几何实验（计算器与已保存项目支持离线；AI、天气、云同步、计费和语音依赖网络或设备支持）："
            "tl" -> "I-download ang My Mastermind para sa aming shop labs, code drills at X-Y math (offline ang calculators at saved jobs; network/device-dependent ang AI, weather, sync, billing at speech):"
            "pl" -> "Pobierz My Mastermind do naszych ćwiczeń warsztatowych i matematyki X-Y (kalkulatory i zapisane zlecenia offline; AI, pogoda, sync, płatności i głos zależą od sieci lub sprzętu):"
            "it" -> "Scarica My Mastermind per i laboratori scolastici, esercizi normativi e grafici X-Y (calcolatrici e progetti salvati offline; AI, meteo, sync, pagamenti e voce dipendono da rete/dispositivo):"
            "ja" -> "授業の実習・建築規準演習・X-Y数学に My Mastermind を導入（計算機と保存案件はオフライン対応。AI・天気・同期・課金・音声は通信・端末に依存）："
            else -> "Install My Mastermind for our shop labs, code drills & X-Y coordinate lessons (calculators & saved jobs work offline; AI, weather, sync, billing & speech depend on network or device support):"
        }
        "SHARE_APP_QR_TITLE" -> when (lang) {
            "es" -> "📲 COMPARTIR MY MASTERMIND"; "fr" -> "📲 PARTAGER MY MASTERMIND"; "de" -> "📲 MY MASTERMIND TEILEN"
            "pt" -> "📲 COMPARTILHAR MY MASTERMIND"; "vi" -> "📲 CHIA SẺ MY MASTERMIND"; "zh" -> "📲 分享 MY MASTERMIND"
            "tl" -> "📲 SHARE MY MASTERMIND"; "pl" -> "📲 UDOSTĘPNIJ MY MASTERMIND"; "it" -> "📲 CONDIVIDI MY MASTERMIND"
            "ja" -> "📲 MY MASTERMIND を共有"; else -> "📲 SHARE MY MASTERMIND"
        }
        "SHARE_APP_QR_SUB" -> when (lang) {
            "es" -> "Compártelo con tu cuadrilla, aprendices o clientes — calculadoras y obras guardadas funcionan sin señal; IA, clima, nube, cobros y voz dependen de red o equipo."
            "fr" -> "Partagez avec votre équipe, apprentis ou clients — calculatrices et chantiers fonctionnent hors ligne ; IA, météo, cloud, paiements et voix dépendent du réseau ou de l'appareil."
            "de" -> "Für Team, Azubis oder Bauherren — Rechner & gespeicherte Jobs laufen offline; KI, Wetter, Cloud-Sync, Abrechnung & Sprache hängen von Netz oder Gerät ab."
            "pt" -> "Passe para sua equipe, aprendizes ou clientes — calculadoras e obras salvas funcionam offline; IA, clima, sync, cobrança e voz dependem de rede ou aparelho."
            "vi" -> "Chia sẻ cho tổ thợ, học viên hoặc chủ nhà — máy tính & công trình đã lưu dùng offline; AI, thời tiết, đồng bộ, thanh toán và giọng nói phụ thuộc mạng hoặc thiết bị."
            "zh" -> "分享给班组、学员或业主 — 计算器和已保存项目可离线使用；AI、天气、云同步、计费和语音取决于网络或设备支持。"
            "tl" -> "Ibahagi sa crew, estudyante o kliyente — gumagana offline ang calculators at saved jobs; ang AI, weather, sync, billing at speech ay nakadepende sa network o device support."
            "pl" -> "Udostępnij ekipie, uczniom lub inwestorom — kalkulatory i zapisane zlecenia działają offline; AI, pogoda, sync, płatności i głos zależą od sieci lub sprzętu."
            "it" -> "Condividi con squadra, studenti o clienti — calcolatrici e lavori salvati funzionano offline; AI, meteo, sync, pagamenti e voce dipendono da rete o dispositivo."
            "ja" -> "現場班・生徒・施主と共有 — 計算機と保存案件はオフライン対応。AI・天気・同期・課金・音声は通信や端末機能に依存します。"
            else -> "Pass it to your saw crew, students, or homeowners — calculators & saved jobs work offline; AI, weather, cloud sync, billing & speech depend on network or device support."
        }
        "SHARE_APP_TEXT_BTN" -> when (lang) {
            "es" -> "📤 Enviar enlace por SMS / WhatsApp"; "fr" -> "📤 Envoyer le lien par SMS / WhatsApp"; "de" -> "📤 App-Link per SMS / WhatsApp teilen"
            "pt" -> "📤 Enviar link por SMS / WhatsApp"; "vi" -> "📤 Gửi liên kết qua SMS / WhatsApp"; "zh" -> "📤 通过短信 / WhatsApp 发送链接"
            "tl" -> "📤 Send Link via Text / WhatsApp"; "pl" -> "📤 Wyślij link SMS / WhatsApp"; "it" -> "📤 Invia link via SMS / WhatsApp"
            "ja" -> "📤 SMS・WhatsAppでリンクを送信"; else -> "📤 Send App Link via Text / WhatsApp"
        }
        "DONE_BTN" -> when (lang) {
            "es" -> "Listo"; "fr" -> "Terminer"; "de" -> "Fertig"; "pt" -> "Concluir"
            "vi" -> "Xong"; "zh" -> "完成"; "tl" -> "Tapos"; "pl" -> "Gotowe"
            "it" -> "Fatto"; "ja" -> "完了"; else -> "Done"
        }
        "SETTINGS_LANG_LBL" -> when (lang) {
            "es" -> "🌐 Idioma de la app (11 idiomas)"; "fr" -> "🌐 Langue de l'appli (11 langues)"; "de" -> "🌐 App-Sprache (11 Sprachen)"
            "pt" -> "🌐 Idioma do app (11 idiomas)"; "vi" -> "🌐 Ngôn ngữ ứng dụng (11 ngôn ngữ)"; "zh" -> "🌐 应用语言（支持 11 种语言）"
            "tl" -> "🌐 Wika ng App (11 Wika)"; "pl" -> "🌐 Język aplikacji (11 języków)"; "it" -> "🌐 Lingua app (11 lingue)"
            "ja" -> "🌐 アプリ表示言語（11言語）"; else -> "🌐 App Language (11 Languages)"
        }
        "SETTINGS_OFFLINE_LANG_NOTE" -> when (lang) {
            "es" -> "Calculadoras, Blueprint Studios y obras guardadas funcionan sin señal. IA, clima, nube, cobros y voz dependen de red o equipo. Los 11 idiomas cubren la interfaz principal, Academia y Crew QR."
            "fr" -> "Calculatrices, Studios Plans et chantiers fonctionnent hors ligne. IA, météo, cloud, facturation et voix dépendent du réseau ou de l'appareil. Les 11 langues couvrent l'interface clé, l'Académie et QR Équipe."
            "de" -> "Rechner, Planungsstudios & gespeicherte Jobs laufen offline. KI, Wetter, Sync, Abrechnung & Sprache hängen von Netz oder Gerät ab. 11 Sprachen decken Kern-UI, Schule & Team-QR ab."
            "pt" -> "Calculadoras, Estúdios e obras salvas funcionam offline. IA, clima, nuvem, cobrança e voz dependem de rede ou aparelho. Os 11 idiomas cobrem a interface principal, Academia e QR."
            "vi" -> "Máy tính, Studio Bản vẽ & công trình lưu dùng offline. AI, thời tiết, đám mây, thanh toán & giọng nói phụ thuộc mạng hoặc thiết bị. 11 ngôn ngữ hỗ trợ giao diện chính, Học viện & QR."
            "zh" -> "计算器、图纸工作室和已保存项目可离线使用；AI、天气、云同步、计费和语音取决于网络或设备支持。11 种语言覆盖核心界面、学院与班组 QR。"
            "tl" -> "Gumagana offline ang calculators, Blueprint Studios at saved jobs. Nakadepende sa network o device ang AI, weather, sync, billing at speech. Saklaw ng 11 wika ang core UI, Academy at Crew QR."
            "pl" -> "Kalkulatory, Studio Planów i zapisane zlecenia działają offline. AI, pogoda, chmura, płatności i głos zależą od sieci lub sprzętu. 11 języków obejmuje główne UI, Szkołę i QR Ekipy."
            "it" -> "Calcolatrici, Studio Progetti e lavori salvati funzionano offline. AI, meteo, sync, pagamenti e voce dipendono da rete o dispositivo. Le 11 lingue coprono UI principale, Accademia e QR."
            "ja" -> "計算機・図面スタジオ・保存案件はオフライン対応。AI・天気・同期・課金・音声は通信や端末機能に依存します。11言語は主要UI・学習・職人QRに対応。"
            else -> "Calculators, Blueprint Studios & saved jobs work offline. AI, weather, cloud sync, billing & speech depend on network or device support. 11-language coverage spans core UI, Academy & Crew QR."
        }
        "ACADEMY_BANNER_SUB" -> when (lang) {
            "es" -> "Traza planos X-Y para álgebra y geometría, practica ejercicios y proyecta hojas QR sin señal (IA, clima, nube, cobros y voz dependen de red o equipo)."
            "fr" -> "Tracez des plans X-Y pour l'algèbre et la géométrie, révisez les exercices et projetez des fiches QR hors ligne (IA, météo, cloud, facturation et voix dépendent du réseau/appareil)."
            "de" -> "Plotten Sie X-Y-Pläne für Algebra & Geometrie, üben Sie Baucode-Drills und zeigen Sie QR-Blätter offline (KI, Wetter, Sync, Abrechnung & Sprache netz-/geräteabhängig)."
            "pt" -> "Trace planos X-Y para álgebra e geometria, pratique exercícios e projete folhas QR offline (IA, clima, sync, cobrança e voz dependem de rede ou aparelho)."
            "vi" -> "Vẽ đồ thị X-Y cho đại số & hình học, làm bài tập và chiếu phiếu QR ngoại tuyến (AI, thời tiết, đồng bộ, thanh toán & giọng nói phụ thuộc mạng hoặc thiết bị)."
            "zh" -> "支持离线绘制代数几何 X-Y 坐标图、完成学徒测验与投影 QR 实训单（AI、天气、云同步、计费和语音依赖网络或设备支持）。"
            "tl" -> "Mag-plot ng X-Y blueprints para sa algebra at geometry, mag-practice ng drills at mag-project ng QR sheets offline (ang AI, weather, sync, billing at speech ay nakadepende sa network o device)."
            "pl" -> "Rysuj plany X-Y dla algebry i geometrii, ćwicz zadania i wyświetlaj karty QR offline (AI, pogoda, sync, płatności i głos zależą od sieci lub urządzenia)."
            "it" -> "Traccia progetti X-Y per algebra e geometria, esercitati e proietta schede QR offline (AI, meteo, sync, pagamenti e voce dipendono da rete o dispositivo)."
            "ja" -> "代数・幾何のX-Y座標作図、見習い演習、QRシート投影がオフラインで利用可能（AI・天気・同期・課金・音声は通信・端末に依存）。"
            else -> "Plot real X-Y blueprints for algebra & geometry, run apprentice drills & project QR sheets offline (AI, weather, cloud sync, billing & speech depend on network or device support)."
        }
        else -> key
    }
}
