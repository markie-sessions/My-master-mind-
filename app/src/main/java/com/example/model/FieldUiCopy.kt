package com.example.model

/**
 * Compact 11-language UI copy bank for field timers, reminders, voice controls,
 * checklists, academy certificates, code violation drills, and Plans Studio chips.
 */
object FieldUiCopy {

    fun text(key: String, lang: String): String = when (key) {
        // Weather chart leftovers
        "MAX_RAIN" -> when (lang) {
            "es" -> "Lluvia máx"; "fr" -> "Pluie max"; "de" -> "Regen max"; "pt" -> "Chuva máx"
            "vi" -> "Mưa tối đa"; "zh" -> "最高降雨"; "tl" -> "Max ulan"; "pl" -> "Maks. deszcz"
            "it" -> "Pioggia max"; "ja" -> "最大降水"; else -> "Max Rain"
        }
        "OFFLINE_TAG" -> when (lang) {
            "es" -> "Sin conexión"; "fr" -> "Hors ligne"; "de" -> "Offline"; "pt" -> "Offline"
            "vi" -> "Ngoại tuyến"; "zh" -> "离线缓存"; "tl" -> "Offline"; "pl" -> "Offline"
            "it" -> "Offline"; "ja" -> "オフライン"; else -> "Offline"
        }

        // Cure Timers & OSHA Card
        "TAB_TIMERS" -> when (lang) {
            "es" -> "Temporizadores"; "fr" -> "Minuteurs"; "de" -> "Timer"; "pt" -> "Timers"
            "vi" -> "Đồng hồ"; "zh" -> "养护计时"; "tl" -> "Timers"; "pl" -> "Timery"
            "it" -> "Timer"; "ja" -> "タイマー"; else -> "Timers"
        }
        "TAB_OSHA" -> when (lang) {
            "es" -> "Charlas OSHA"; "fr" -> "Sécurité OSHA"; "de" -> "OSHA-Talks"; "pt" -> "Segurança OSHA"
            "vi" -> "An toàn OSHA"; "zh" -> "OSHA 安全"; "tl" -> "OSHA Talks"; "pl" -> "BHP / OSHA"
            "it" -> "Sicurezza OSHA"; "ja" -> "OSHA 安全"; else -> "OSHA Talks"
        }
        "PRESETS_HDR" -> when (lang) {
            "es" -> "Ajustes rápidos de obra (1 toque):"; "fr" -> "Préréglages rapides chantier :"; "de" -> "1-Tipp-Baustellen-Timer:"; "pt" -> "Atalhos de cura (1 toque):"
            "vi" -> "Mẫu đếm nhanh 1 chạm:"; "zh" -> "一键启动常用养护计时："; "tl" -> "1-tap jobsite timer presets:"; "pl" -> "Szybkie ustawienia (1 klik):"
            "it" -> "Preset rapidi cantiere:"; "ja" -> "ワンタップ養生タイマー："; else -> "1-Tap Jobsite Readiness Presets:"
        }
        "CUSTOM_TIMER_LBL" -> when (lang) {
            "es" -> "Nombre del temporizador"; "fr" -> "Nom du minuteur"; "de" -> "Timer-Name"; "pt" -> "Nome do timer"
            "vi" -> "Tên đồng hồ"; "zh" -> "自定义计时名称"; "tl" -> "Pangalan ng timer"; "pl" -> "Nazwa timera"
            "it" -> "Nome timer"; "ja" -> "カスタムタイマー名"; else -> "Custom Timer Name"
        }
        "HOURS_LBL" -> when (lang) {
            "es" -> "Horas"; "fr" -> "Heures"; "de" -> "Std."; "pt" -> "Horas"
            "vi" -> "Giờ"; "zh" -> "小时"; "tl" -> "Oras"; "pl" -> "Godz."
            "it" -> "Ore"; "ja" -> "時間"; else -> "Hours"
        }
        "AREA_NOTE_LBL" -> when (lang) {
            "es" -> "Área / Nota (opcional)"; "fr" -> "Zone / Note"; "de" -> "Bereich / Notiz"; "pt" -> "Área / Nota"
            "vi" -> "Khu vực / Ghi chú"; "zh" -> "区域 / 备注（可选）"; "tl" -> "Lugar / Tala"; "pl" -> "Strefa / Notatka"
            "it" -> "Area / Nota"; "ja" -> "場所・メモ（任意）"; else -> "Area / Note (optional)"
        }
        "START_BTN" -> when (lang) {
            "es" -> "Iniciar"; "fr" -> "Démarrer"; "de" -> "Start"; "pt" -> "Iniciar"
            "vi" -> "Bắt đầu"; "zh" -> "开始"; "tl" -> "Simulan"; "pl" -> "Start"
            "it" -> "Avvia"; "ja" -> "開始"; else -> "Start"
        }
        "ALERT_ARMED" -> when (lang) {
            "es" -> "Alerta activa — avisará al terminar"; "fr" -> "Alerte active — notification prête"; "de" -> "Alarm aktiv — meldet sich bei Ablauf"
            "pt" -> "Alerta ativo — avisará ao concluir"; "vi" -> "Đã bật chuông báo hoàn thành"; "zh" -> "已开启通知提醒 — 完成时弹出"
            "tl" -> "Naka-on ang alert kapag tapos"; "pl" -> "Alarm aktywny — powiadomi po czasie"; "it" -> "Avviso attivo — notifica a fine timer"
            "ja" -> "通知オン — 完了時にお知らせ"; else -> "Phone Alert Armed — Will notify when ready"
        }
        "ALERT_SET" -> when (lang) {
            "es" -> "Activar alerta en el teléfono"; "fr" -> "Activer l'alerte téléphone"; "de" -> "Handy-Benachrichtigung setzen"
            "pt" -> "Ativar aviso no celular"; "vi" -> "Đặt thông báo điện thoại"; "zh" -> "设置完成通知提醒"
            "tl" -> "Mag-set ng phone alert"; "pl" -> "Ustaw powiadomienie"; "it" -> "Imposta notifica telefono"
            "ja" -> "完了通知を設定"; else -> "Set Phone Notification Alert"
        }
        "CREW_PRESENT_LBL" -> when (lang) {
            "es" -> "Cuadrilla presente / firmada"; "fr" -> "Équipe présente / signée"; "de" -> "Anwesendes Team"
            "pt" -> "Equipe presente / assinada"; "vi" -> "Nhân công tham gia"; "zh" -> "到场签到班组人员"
            "tl" -> "Crew na dumalo"; "pl" -> "Obecna ekipa"; "it" -> "Squadra presente"; "ja" -> "参加作業員"
            else -> "Crew Present / Signed Off"
        }
        "HAZARD_NOTE_LBL" -> when (lang) {
            "es" -> "Riesgo / Nota EPP (opcional)"; "fr" -> "Risque / EPI (optionnel)"; "de" -> "Gefahr / PSA-Notiz"
            "pt" -> "Risco / EPI (opcional)"; "vi" -> "Ghi chú nguy cơ / PPE"; "zh" -> "现场隐患 / 劳保备注"
            "tl" -> "Hazard / PPE note"; "pl" -> "Zagrożenie / ŚOI"; "it" -> "Rischio / DPI"; "ja" -> "危険箇所・保護具メモ"
            else -> "Site Hazard / PPE Note (optional)"
        }
        "READY_WORD" -> when (lang) {
            "es" -> "LISTO"; "fr" -> "PRÊT"; "de" -> "FERTIG"; "pt" -> "PRONTO"
            "vi" -> "SẴN SÀNG"; "zh" -> "已就绪"; "tl" -> "HANDA"; "pl" -> "GOTOWE"
            "it" -> "PRONTO"; "ja" -> "完了"; else -> "READY"
        }
        "LEFT_WORD" -> when (lang) {
            "es" -> "rest."; "fr" -> "rest."; "de" -> "übrig"; "pt" -> "rest."
            "vi" -> "còn"; "zh" -> "剩余"; "tl" -> "natitira"; "pl" -> "zostało"
            "it" -> "rim."; "ja" -> "残り"; else -> "left"
        }
        "NOTIF_DISABLED_TOAST" -> when (lang) {
            "es" -> "Activa notificaciones en Ajustes de Android"; "fr" -> "Activez les notifications dans les réglages"
            "de" -> "Benachrichtigungen in Android-Einstellungen aktivieren"; "pt" -> "Ative as notificações nos Ajustes"
            "vi" -> "Bật thông báo trong Cài đặt Android"; "zh" -> "请在系统设置中开启通知权限"
            "tl" -> "I-enable ang notifications sa Android Settings"; "pl" -> "Włącz powiadomienia w ustawieniach Androida"
            "it" -> "Attiva le notifiche nelle impostazioni Android"; "ja" -> "Android設定で通知を許可してください"
            else -> "Enable Notifications in Android Settings for alerts"
        }

        // Invoice Reminder Controls
        "TEXT_DRAW_BTN" -> when (lang) {
            "es" -> "SMS Cobro"; "fr" -> "SMS Acompte"; "de" -> "Abschlag-SMS"; "pt" -> "SMS Fatura"
            "vi" -> "SMS Thu tiền"; "zh" -> "短信请款"; "tl" -> "Text Draw"; "pl" -> "SMS Faktura"
            "it" -> "SMS Acconto"; "ja" -> "SMS請求"; else -> "Text Draw"
        }
        "PRINT_PDF_BTN" -> when (lang) {
            "es" -> "Imprimir PDF"; "fr" -> "Imprimer PDF"; "de" -> "PDF drucken"; "pt" -> "Imprimir PDF"
            "vi" -> "In PDF"; "zh" -> "打印 PDF"; "tl" -> "Print PDF"; "pl" -> "Drukuj PDF"
            "it" -> "Stampa PDF"; "ja" -> "PDF印刷"; else -> "Print PDF"
        }
        "REMIND_BTN" -> when (lang) {
            "es" -> "Recordar"; "fr" -> "Rappel"; "de" -> "Erinnern"; "pt" -> "Lembrar"
            "vi" -> "Nhắc hẹn"; "zh" -> "提醒"; "tl" -> "Paalala"; "pl" -> "Przypomnij"
            "it" -> "Ricorda"; "ja" -> "リマインド"; else -> "Remind"
        }
        "ALERT_ON_BTN" -> when (lang) {
            "es" -> "Alerta On"; "fr" -> "Alerte On"; "de" -> "Alarm An"; "pt" -> "Alerta On"
            "vi" -> "Đã hẹn"; "zh" -> "已设提醒"; "tl" -> "Alert On"; "pl" -> "Alarm Wł."
            "it" -> "Avviso On"; "ja" -> "通知オン"; else -> "Alert On"
        }
        "REMIND_CANCEL_TOAST" -> when (lang) {
            "es" -> "Recordatorio cancelado"; "fr" -> "Rappel annulé"; "de" -> "Erinnerung gelöscht"; "pt" -> "Lembrete cancelado"
            "vi" -> "Đã hủy nhắc hẹn"; "zh" -> "已取消请款提醒"; "tl" -> "Nakansela ang paalala"; "pl" -> "Anulowano przypomnienie"
            "it" -> "Promemoria annullato"; "ja" -> "リマインダーを解除"; else -> "Invoice reminder canceled"
        }
        "REMIND_SET_TOAST" -> when (lang) {
            "es" -> "Recordatorio programado"; "fr" -> "Rappel programmé"; "de" -> "Erinnerung geplant"; "pt" -> "Lembrete agendado"
            "vi" -> "Đã đặt lịch nhắc"; "zh" -> "已安排提醒通知"; "tl" -> "Naka-set ang paalala"; "pl" -> "Ustawiono przypomnienie"
            "it" -> "Promemoria impostato"; "ja" -> "通知を設定しました"; else -> "Follow-up alert scheduled"
        }

        // Checklists & Voice Punch
        "CHECKED_LBL" -> when (lang) {
            "es" -> "Marcados:"; "fr" -> "Cochés :"; "de" -> "Geprüft:"; "pt" -> "Marcados:"
            "vi" -> "Đã kiểm:"; "zh" -> "已完成："; "tl" -> "Na-check:"; "pl" -> "Sprawdzone:"
            "it" -> "Controllati:"; "ja" -> "確認済："; else -> "Checked:"
        }
        "READY_INSP" -> when (lang) {
            "es" -> "Listo para inspección"; "fr" -> "Prêt pour inspection"; "de" -> "Bereit zur Abnahme"; "pt" -> "Pronto p/ inspeção"
            "vi" -> "Sẵn sàng nghiệm thu"; "zh" -> "可申请验收"; "tl" -> "Handa na sa inspeksyon"; "pl" -> "Gotowe do odbioru"
            "it" -> "Pronto per ispezione"; "ja" -> "検査準備完了"; else -> "Ready for Inspection"
        }
        "RESET_BTN" -> when (lang) {
            "es" -> "Reiniciar"; "fr" -> "Réinit."; "de" -> "Reset"; "pt" -> "Zerar"
            "vi" -> "Đặt lại"; "zh" -> "重置"; "tl" -> "I-reset"; "pl" -> "Resetuj"
            "it" -> "Azzera"; "ja" -> "リセット"; else -> "Reset"
        }
        "ADD_BTN" -> when (lang) {
            "es" -> "Agregar"; "fr" -> "Ajouter"; "de" -> "Plus"; "pt" -> "Adicionar"
            "vi" -> "Thêm"; "zh" -> "添加"; "tl" -> "Idagdag"; "pl" -> "Dodaj"
            "it" -> "Aggiungi"; "ja" -> "追加"; else -> "Add"
        }
        "ADD_PUNCH_HINT" -> when (lang) {
            "es" -> "+ Punto de revisión / pendiente"; "fr" -> "+ Point de contrôle / réserve"; "de" -> "+ Prüfpunkt / Mangel"
            "pt" -> "+ Item de checagem / pendência"; "vi" -> "+ Mục kiểm tra / tồn đọng"; "zh" -> "+ 添加检查 / 整改项"
            "tl" -> "+ Magdagdag ng punch item"; "pl" -> "+ Punkt kontroli / usterka"; "it" -> "+ Punto controllo / difetto"
            "ja" -> "+ 点検・手直し項目を追加"; else -> "+ Add punch / inspection item"
        }
        "SPEAK_PUNCH" -> when (lang) {
            "es" -> "Dictar punto"; "fr" -> "Dicter réserve"; "de" -> "Punkt einsprechen"; "pt" -> "Falar item"
            "vi" -> "Đọc mục kiểm"; "zh" -> "语音录入检查项"; "tl" -> "Voice Punch Item"; "pl" -> "Dyktuj punkt"
            "it" -> "Detta punto"; "ja" -> "音声で項目追加"; else -> "Speak Punch Item"
        }
        "VOICE_ADDED" -> when (lang) {
            "es" -> "Agregado:"; "fr" -> "Ajouté :"; "de" -> "Hinzugefügt:"; "pt" -> "Adicionado:"
            "vi" -> "Đã thêm:"; "zh" -> "已添加："; "tl" -> "Naidagdag:"; "pl" -> "Dodano:"
            "it" -> "Aggiunto:"; "ja" -> "追加しました："; else -> "Added:"
        }
        "VOICE_UNAVAILABLE" -> when (lang) {
            "es" -> "Dictado no disponible en este equipo — escribe arriba."; "fr" -> "Dictée indisponible — saisissez ci-dessus."
            "de" -> "Spracheingabe nicht verfügbar — oben eintippen."; "pt" -> "Voz indisponível — digite acima."
            "vi" -> "Thiết bị chưa hỗ trợ giọng nói — hãy nhập ở trên."; "zh" -> "当前设备不支持语音输入，请手动填写。"
            "tl" -> "Walang voice keyboard — i-type sa itaas."; "pl" -> "Brak dyktowania — wpisz powyżej."
            "it" -> "Dettatura non disponibile — digita sopra."; "ja" -> "音声入力は非対応です。上で手入力してください。"
            else -> "Speech keyboard unavailable on this device — type item above."
        }

        // Crew QR Voice Cut
        "ADD_CUT_HDR" -> when (lang) {
            "es" -> "+ Agregar corte a esta hoja"; "fr" -> "+ Ajouter une coupe"; "de" -> "+ Schnitt hinzufügen"; "pt" -> "+ Adicionar corte"
            "vi" -> "+ Thêm đường cắt"; "zh" -> "+ 添加下料尺寸"; "tl" -> "+ Magdagdag ng putol"; "pl" -> "+ Dodaj cięcie"
            "it" -> "+ Aggiungi taglio"; "ja" -> "+ カットを追加"; else -> "+ Add a Cut to This Sheet"
        }
        "VOICE_CUT_BTN" -> when (lang) {
            "es" -> "Corte por voz"; "fr" -> "Coupe vocale"; "de" -> "Sprach-Schnitt"; "pt" -> "Corte por voz"
            "vi" -> "Đọc kích thước"; "zh" -> "语音报尺寸"; "tl" -> "Voice Cut"; "pl" -> "Cięcie głosem"
            "it" -> "Taglio vocale"; "ja" -> "音声カット入力"; else -> "Voice Cut"
        }
        "VOICE_ENTER_LEN" -> when (lang) {
            "es" -> "Falta la medida — escríbela"; "fr" -> "Saisissez la longueur"; "de" -> "Bitte Länge eingeben"
            "pt" -> "Informe a medida"; "vi" -> "Nhập thêm chiều dài"; "zh" -> "请补充长度"
            "tl" -> "Ilagay ang haba"; "pl" -> "Wpisz długość"; "it" -> "Inserisci la lunghezza"; "ja" -> "長さを入力してください"
            else -> "enter length"
        }

        // Academy / Classroom Labs / Mastery Card
        "TOPIC_LBL" -> when (lang) {
            "es" -> "Tema técnico"; "fr" -> "Sujet métier"; "de" -> "Fachbereich"; "pt" -> "Tema técnico"
            "vi" -> "Chủ đề nghề"; "zh" -> "技能专题"; "tl" -> "Paksa ng trade"; "pl" -> "Temat branżowy"
            "it" -> "Argomento"; "ja" -> "分野トピック"; else -> "Trade skill topic"
        }
        "NEXT_PROBLEM" -> when (lang) {
            "es" -> "Siguiente problema →"; "fr" -> "Problème suivant →"; "de" -> "Nächste Aufgabe →"; "pt" -> "Próximo problema →"
            "vi" -> "Bài tiếp theo →"; "zh" -> "下一道计算题 →"; "tl" -> "Susunod na tanong →"; "pl" -> "Następne zadanie →"
            "it" -> "Prossimo esercizio →"; "ja" -> "次の問題へ →"; else -> "Next Trade Problem →"
        }
        "MASTERY_HDR" -> when (lang) {
            "es" -> "PROGRESO Y CONSTANCIA DE PRÁCTICA"; "fr" -> "PROGRESSION ET ATTESTATION DE PRATIQUE"; "de" -> "LERNFORTSCHRITT & TEILNAHMEBESCHEINIGUNG"
            "pt" -> "PROGRESSO E CERTIFICADO DE CONCLUSÃO"; "vi" -> "TIẾN ĐỘ & CHỨNG NHẬN HOÀN THÀNH"; "zh" -> "学院练习进度与完成证明"
            "tl" -> "ACADEMY PROGRESS & COMPLETION"; "pl" -> "POSTĘPY I ZAŚWIADCZENIE UKOŃCZENIA"; "it" -> "PROGRESSI E ATTESTATO DI COMPLETAMENTO"
            "ja" -> "アカデミー進捗・修了証"; else -> "ACADEMY PROGRESS & COMPLETION"
        }
        "STUDENT_NAME_LBL" -> when (lang) {
            "es" -> "Nombre del estudiante / aprendiz"; "fr" -> "Nom de l'apprenti"; "de" -> "Name des Schülers / Azubis"
            "pt" -> "Nome do aluno / aprendiz"; "vi" -> "Tên học viên / thợ học việc"; "zh" -> "学员 / 学徒姓名"
            "tl" -> "Pangalan ng estudyante"; "pl" -> "Imię i nazwisko ucznia"; "it" -> "Nome studente / apprendista"
            "ja" -> "受講生・見習い氏名"; else -> "Student / Apprentice Name (for certificate)"
        }
        "PRINT_CERT" -> when (lang) {
            "es" -> "Imprimir constancia / progreso"; "fr" -> "Imprimer attestation / progrès"; "de" -> "Abschluss- / Fortschrittsbeleg drucken"; "pt" -> "Imprimir certificado / progresso"
            "vi" -> "In giấy hoàn thành / tiến độ"; "zh" -> "打印完成与进度证明"; "tl" -> "Print Completion / Progress"; "pl" -> "Drukuj zaświadczenie / postęp"
            "it" -> "Stampa attestato / progresso"; "ja" -> "修了・進捗記録を印刷"; else -> "Print Completion / Progress Certificate"
        }
        "SHARE_BADGE" -> when (lang) {
            "es" -> "Compartir progreso"; "fr" -> "Partager progrès"; "de" -> "Fortschritt teilen"; "pt" -> "Compartilhar"
            "vi" -> "Chia sẻ tiến độ"; "zh" -> "分享进度"; "tl" -> "Share Progress"; "pl" -> "Udostępnij"
            "it" -> "Condividi progressi"; "ja" -> "進捗を共有"; else -> "Share Progress"
        }
        "GRADE_SLIP" -> when (lang) {
            "es" -> "Compartir resumen de práctica"; "fr" -> "Partager relevé de pratique"; "de" -> "Übungsbeleg teilen"; "pt" -> "Compartilhar resumo"
            "vi" -> "Gửi bảng tiến độ"; "zh" -> "分享练习记录单"; "tl" -> "Share Progress Slip"; "pl" -> "Udostępnij wynik"
            "it" -> "Invia riepilogo"; "ja" -> "練習記録を共有"; else -> "Share Progress Slip"
        }
        "CERT_TITLE" -> when (lang) {
            "es" -> "CONSTANCIA DE FINALIZACIÓN / PROGRESO"; "fr" -> "ATTESTATION DE FIN DE PARCOURS / PROGRESSION"; "de" -> "ABSCHLUSS- / FORTSCHRITTSBESCHEINIGUNG"
            "pt" -> "CERTIFICADO DE CONCLUSÃO / PROGRESSO"; "vi" -> "CHỨNG NHẬN HOÀN THÀNH / TIẾN ĐỘ"; "zh" -> "完成与进度证明"
            "tl" -> "CERTIFICATE OF COMPLETION / PROGRESS"; "pl" -> "ZAŚWIADCZENIE UKOŃCZENIA / POSTĘPU"; "it" -> "ATTESTATO DI COMPLETAMENTO / PROGRESSO"
            "ja" -> "修了・進捗記録書"; else -> "CERTIFICATE OF COMPLETION / PROGRESS"
        }
        "CERT_SUBTITLE" -> when (lang) {
            "es" -> "Constancia de Finalización / Progreso — Práctica en My Mastermind Academy: quiz de taller, ejercicios de código y retos de coordenadas X-Y."
            "fr" -> "Attestation de Fin de Parcours / Progression — Pratique My Mastermind Academy : quiz d'atelier, exercices de code et défis de coordonnées X-Y."
            "de" -> "Abschluss- / Fortschrittsbescheinigung — My Mastermind Academy Praxis: Werkstatt-Quiz, Baucode-Übungen und X-Y-Koordinatenaufgaben."
            "pt" -> "Certificado de Conclusão / Progresso — Prática My Mastermind Academy: quiz de obra, exercícios de código e desafios de coordenadas X-Y."
            "vi" -> "Chứng nhận Hoàn thành / Tiến độ — Thực hành My Mastermind Academy: trắc nghiệm nghề, bài tập quy chuẩn và thử thách tọa độ X-Y."
            "zh" -> "完成与进度证明 — My Mastermind Academy 练习：车间测验、规范纠错演练与 X-Y 坐标挑战。"
            "tl" -> "Certificate of Completion / Progress — My Mastermind Academy practice: shop quiz, code drills, at X-Y coordinate challenges."
            "pl" -> "Zaświadczenie Ukończenia / Postępu — Praktyka My Mastermind Academy: quiz warsztatowy, ćwiczenia normowe i zadania współrzędnych X-Y."
            "it" -> "Attestato di Completamento / Progresso — Pratica My Mastermind Academy: quiz di cantiere, esercizi normativi e sfide di coordinate X-Y."
            "ja" -> "修了・進捗記録書 — My Mastermind Academy 実践練習：作業クイズ・建築規準演習・X-Y座標チャレンジ。"
            else -> "Certificate of Completion / Progress — My Mastermind Academy practice: shop quiz, code drills, and X-Y coordinate challenges."
        }
        "CERT_ROW_RANK" -> when (lang) {
            "es" -> "Nivel de progreso"; "fr" -> "Niveau de progression"; "de" -> "Fortschrittsstufe"; "pt" -> "Nível de progresso"
            "vi" -> "Cấp độ tiến bộ"; "zh" -> "练习等级"; "tl" -> "Progress Rank"; "pl" -> "Poziom postępu"
            "it" -> "Livello di progresso"; "ja" -> "進捗ランク"; else -> "Progress Rank"
        }
        "CERT_ROW_QUIZ" -> when (lang) {
            "es" -> "Quiz de matemáticas de obra"; "fr" -> "Quiz maths de chantier"; "de" -> "Handwerks-Mathe-Quiz"; "pt" -> "Quiz de matemática de obra"
            "vi" -> "Trắc nghiệm toán nghề"; "zh" -> "工程数学测验"; "tl" -> "Trade Math Quiz"; "pl" -> "Quiz matematyki budowlanej"
            "it" -> "Quiz matematica di cantiere"; "ja" -> "建築数学クイズ"; else -> "Trade Math Quiz"
        }
        "CERT_ROW_DRILLS" -> when (lang) {
            "es" -> "Ejercicios de violaciones de código"; "fr" -> "Exercices d'anomalies de code"; "de" -> "Baucode-Prüfübungen"; "pt" -> "Exercícios de código"
            "vi" -> "Bài tập phát hiện lỗi quy chuẩn"; "zh" -> "规范隐患识别演练"; "tl" -> "Code Violation Drills"; "pl" -> "Ćwiczenia naruszeń norm"
            "it" -> "Esercizi violazioni normative"; "ja" -> "規準違反発見演習"; else -> "Code Violation Drills"
        }
        "CERT_ROW_XY" -> when (lang) {
            "es" -> "Retos de coordenadas X-Y"; "fr" -> "Défis de coordonnées X-Y"; "de" -> "X-Y-Koordinatenaufgaben"; "pt" -> "Desafios de coordenadas X-Y"
            "vi" -> "Thử thách tọa độ X-Y"; "zh" -> "X-Y 坐标挑战"; "tl" -> "X-Y Coordinate Challenges"; "pl" -> "Zadania współrzędnych X-Y"
            "it" -> "Sfide coordinate X-Y"; "ja" -> "X-Y 座標チャレンジ"; else -> "X-Y Coordinate Challenges"
        }
        "CERT_ROW_COURSE" -> when (lang) {
            "es" -> "Curso / Programa"; "fr" -> "Cours / Programme"; "de" -> "Kurs / Programm"; "pt" -> "Curso / Programa"
            "vi" -> "Khóa học / Chương trình"; "zh" -> "课程 / 项目"; "tl" -> "Course / Program"; "pl" -> "Kurs / Program"
            "it" -> "Corso / Programma"; "ja" -> "コース / 講座"; else -> "Course / Program"
        }
        "CERT_INSTRUCTOR" -> when (lang) {
            "es" -> "Instructor / Capataz"; "fr" -> "Formateur / Chef"; "de" -> "Ausbilder / Polier"; "pt" -> "Instrutor / Encarregado"
            "vi" -> "Giảng viên / Đội trưởng"; "zh" -> "指导教师 / 工长"; "tl" -> "Instructor / Foreman"; "pl" -> "Instruktor / Brygadzista"
            "it" -> "Docente / Capocantiere"; "ja" -> "指導者 / 職長"; else -> "Instructor / Foreman"
        }
        "CERT_DATE" -> when (lang) {
            "es" -> "Fecha de emisión"; "fr" -> "Date d'émission"; "de" -> "Ausstellungsdatum"; "pt" -> "Data de emissão"
            "vi" -> "Ngày cấp"; "zh" -> "签发日期"; "tl" -> "Date Issued"; "pl" -> "Data wystawienia"
            "it" -> "Data di rilascio"; "ja" -> "発行日"; else -> "Date Issued"
        }
        "RANK_APPRENTICE" -> when (lang) {
            "es" -> "🔨 Aprendiz"; "fr" -> "🔨 Apprenti"; "de" -> "🔨 Lehrling"; "pt" -> "🔨 Aprendiz"
            "vi" -> "🔨 Học việc"; "zh" -> "🔨 学徒"; "tl" -> "🔨 Apprentice"; "pl" -> "🔨 Czeladnik"
            "it" -> "🔨 Apprendista"; "ja" -> "🔨 見習い"; else -> "🔨 Apprentice"
        }
        "RANK_LEAD_HAND" -> when (lang) {
            "es" -> "⭐ Oficial Líder"; "fr" -> "⭐ Chef d'Équipe"; "de" -> "⭐ Vorarbeiter"; "pt" -> "⭐ Oficial Líder"
            "vi" -> "⭐ Thợ Chính"; "zh" -> "⭐ 班组骨干"; "tl" -> "⭐ Lead Hand"; "pl" -> "⭐ Starszy Fachowiec"
            "it" -> "⭐ Caposquadra"; "ja" -> "⭐ 職長補佐"; else -> "⭐ Lead Hand"
        }
        "RANK_MASTER_BUILDER" -> when (lang) {
            "es" -> "🏆 Maestro Constructor"; "fr" -> "🏆 Maître Bâtisseur"; "de" -> "🏆 Baumeister"; "pt" -> "🏆 Mestre Construtor"
            "vi" -> "🏆 Thợ Cả"; "zh" -> "🏆 首席建造师"; "tl" -> "🏆 Master Builder"; "pl" -> "🏆 Mistrz Budowy"
            "it" -> "🏆 Maestro Costruttore"; "ja" -> "🏆 マスタービルダー"; else -> "🏆 Master Builder"
        }
        "CERT_REQ_PREFIX" -> when (lang) {
            "es" -> "Falta para habilitar la constancia:"; "fr" -> "Requis pour débloquer l'attestation :"; "de" -> "Noch offen für die Bescheinigung:"
            "pt" -> "Falta para liberar o certificado:"; "vi" -> "Cần hoàn thành để in chứng nhận:"; "zh" -> "完成以下项即可解锁打印："
            "tl" -> "Kailangan bago mai-print ang certificate:"; "pl" -> "Wymagane do odblokowania zaświadczenia:"; "it" -> "Manca per sbloccare l'attestato:"
            "ja" -> "修了証の印刷に必要な残り項目："; else -> "Still required to unlock certificate:"
        }
        "CERT_REQ_NAME" -> when (lang) {
            "es" -> "ingresar nombre real"; "fr" -> "saisir un nom réel"; "de" -> "echten Namen eingeben"; "pt" -> "informar nome real"
            "vi" -> "nhập tên thật"; "zh" -> "输入真实姓名"; "tl" -> "maglagay ng pangalan"; "pl" -> "wpisać imię i nazwisko"
            "it" -> "inserire il nome"; "ja" -> "氏名を入力"; else -> "enter student name"
        }
        "CERT_REQ_QUIZ" -> when (lang) {
            "es" -> "8/8 preguntas únicas correctas"; "fr" -> "8/8 questions uniques réussies"; "de" -> "8/8 verschiedene Fragen richtig"; "pt" -> "8/8 questões únicas corretas"
            "vi" -> "đúng 8/8 câu hỏi riêng biệt"; "zh" -> "8/8 道独立测验题答对"; "tl" -> "8/8 unique quiz questions correct"; "pl" -> "8/8 unikalnych pytań poprawnych"
            "it" -> "8/8 domande uniche corrette"; "ja" -> "全8問の独立クイズ正解"; else -> "8/8 unique quiz questions correct"
        }
        "CERT_REQ_ACC" -> when (lang) {
            "es" -> "≥80% precisión al 1er intento"; "fr" -> "≥80% précision au 1er essai"; "de" -> "≥80% Genauigkeit im 1. Versuch"; "pt" -> "≥80% precisão na 1ª tentativa"
            "vi" -> "đạt ≥80% lần trả lời đầu"; "zh" -> "首次作答正确率 ≥80%"; "tl" -> "≥80% first-attempt accuracy"; "pl" -> "≥80% trafności w 1. próbie"
            "it" -> "≥80% accuratezza al 1° tentativo"; "ja" -> "初回正答率80%以上"; else -> "≥80% first-attempt accuracy"
        }
        "CERT_REQ_XY" -> when (lang) {
            "es" -> "4/4 retos X-Y resueltos"; "fr" -> "4/4 défis X-Y résolus"; "de" -> "4/4 X-Y-Aufgaben gelöst"; "pt" -> "4/4 desafios X-Y resolvidos"
            "vi" -> "giải đủ 4/4 bài tọa độ X-Y"; "zh" -> "完成 4/4 道 X-Y 坐标挑战"; "tl" -> "4/4 X-Y challenges solved"; "pl" -> "4/4 zadania X-Y rozwiązane"
            "it" -> "4/4 sfide X-Y completate"; "ja" -> "X-Yチャレンジ4/4完了"; else -> "4/4 X-Y challenges solved"
        }
        "ACCURACY_SHORT" -> when (lang) {
            "es" -> "1er intento"; "fr" -> "1er essai"; "de" -> "1. Versuch"; "pt" -> "1ª tent."
            "vi" -> "lần đầu"; "zh" -> "首答正确率"; "tl" -> "1st-try"; "pl" -> "1. próba"
            "it" -> "1° tent."; "ja" -> "初回正答率"; else -> "1st-try acc."
        }
        "UNIQUE_SHORT" -> when (lang) {
            "es" -> "únicas"; "fr" -> "uniques"; "de" -> "verschiedene"; "pt" -> "únicas"
            "vi" -> "câu riêng"; "zh" -> "独立题"; "tl" -> "unique"; "pl" -> "unikalne"
            "it" -> "uniche"; "ja" -> "独立問"; else -> "unique"
        }
        "DRILLS_SHORT" -> when (lang) {
            "es" -> "Código"; "fr" -> "Code"; "de" -> "Code"; "pt" -> "Código"
            "vi" -> "Quy chuẩn"; "zh" -> "规范演练"; "tl" -> "Drills"; "pl" -> "Normy"
            "it" -> "Codice"; "ja" -> "演習"; else -> "Drills"
        }
        "EXAM_LOCKED_HINT" -> when (lang) {
            "es" -> "Toca Siguiente problema antes de cambiar de modo."
            "fr" -> "Passez au problème suivant avant de changer de mode."
            "de" -> "Tippen Sie zuerst auf Nächste Aufgabe, um den Modus zu wechseln."
            "pt" -> "Toque em Próximo problema antes de alternar o modo."
            "vi" -> "Chạm Bài tiếp theo trước khi chuyển chế độ."
            "zh" -> "请先点击“下一道计算题”后再切换模式。"
            "tl" -> "I-tap muna ang Susunod na tanong bago magpalit ng mode."
            "pl" -> "Kliknij Następne zadanie przed zmianą trybu."
            "it" -> "Tocca Prossimo esercizio prima di cambiare modalità."
            "ja" -> "モード切替前に「次の問題へ」を押してください。"
            else -> "Tap Next Trade Problem before switching mode."
        }
        "QR_TOO_LONG_ERR" -> when (lang) {
            "es" -> "Texto demasiado largo para el código QR — acorta el título, escenario o preguntas (sin recortar automáticamente):"
            "fr" -> "Texte trop long pour le QR code — raccourcissez le titre, l'énoncé ou les questions (pas de troncature silencieuse) :"
            "de" -> "Zu lang für den QR-Code — kürzen Sie Titel, Aufgabenstellung oder Fragen (kein stilles Abschneiden):"
            "pt" -> "Texto longo demais para o QR Code — encurte o título, cenário ou perguntas (sem cortar automaticamente):"
            "vi" -> "Nội dung quá dài cho mã QR — hãy rút gọn tiêu đề, mô tả hoặc câu hỏi (không tự cắt ngắn):"
            "zh" -> "内容超过二维码容量上限——请缩短标题、说明或题目，系统不会静默截断："
            "tl" -> "Masyadong mahaba para sa QR code — paikliin ang pamagat, panuto, o mga tanong (walang awtomatikong putol):"
            "pl" -> "Tekst za długi na kod QR — skróć tytuł, opis lub pytania (bez cichego przycinania):"
            "it" -> "Testo troppo lungo per il codice QR — accorcia titolo, traccia o domande (nessun taglio silenzioso):"
            "ja" -> "QRコード容量の上限を超えています——自動切り詰めせずエラー表示します。タイトル・説明・問題を短くしてください："
            else -> "Too long for QR payload — shorten title, scenario, or questions instead of truncating:"
        }
        "ROSTER_EMPTY_HINT" -> when (lang) {
            "es" -> "Aún no hay alumnos registrados. Ingresa un nombre y toca + Nota para agregar uno."
            "fr" -> "Aucun élève enregistré. Saisissez un nom puis touchez + Noter pour en ajouter un."
            "de" -> "Noch keine Schüler eingetragen. Name eingeben und + Eintragen tippen."
            "pt" -> "Nenhum aluno registrado ainda. Digite um nome e toque em + Nota."
            "vi" -> "Chưa có học viên nào. Nhập tên rồi chạm + Lưu điểm để thêm."
            "zh" -> "暂无学员记录。输入姓名并点击“+ 记录”即可添加。"
            "tl" -> "Wala pang naka-log na estudyante. Maglagay ng pangalan at i-tap ang + I-log."
            "pl" -> "Brak zapisanych uczniów. Wpisz imię i kliknij + Zapisz, aby dodać."
            "it" -> "Nessuno studente registrato. Inserisci un nome e tocca + Salva."
            "ja" -> "まだ受講生が登録されていません。氏名を入力し「+ 記録」で追加してください。"
            else -> "No students logged yet. Enter a name and tap + Log Score to add a student."
        }
        "QR_STUDENT_SOLVE_HINT" -> when (lang) {
            "es" -> "Resuelve cada problema y muestra tu procedimiento."
            "fr" -> "Résolvez chaque problème et détaillez vos calculs."
            "de" -> "Lösen Sie jede Aufgabe und zeigen Sie den Rechenweg."
            "pt" -> "Resolva cada problema e mostre todos os cálculos."
            "vi" -> "Giải từng bài toán bên dưới và trình bày các bước."
            "zh" -> "请解答下列各题并写出计算步骤。"
            "tl" -> "Sagutin ang bawat problema at ipakita ang solusyon."
            "pl" -> "Rozwiąż każde zadanie i zapisz obliczenia."
            "it" -> "Risolvi ogni esercizio mostrando i passaggi."
            "ja" -> "各問題を解き、計算過程を記入してください。"
            else -> "Solve each problem below and show your work."
        }
        "QR_PROBLEM_PREFIX" -> when (lang) {
            "es" -> "Problema"; "fr" -> "Problème"; "de" -> "Aufgabe"; "pt" -> "Problema"
            "vi" -> "Bài"; "zh" -> "题目"; "tl" -> "Problema"; "pl" -> "Zadanie"
            "it" -> "Esercizio"; "ja" -> "問題"; else -> "Problem"
        }
        "QR_SHOW_WORK" -> when (lang) {
            "es" -> "Mostrar trabajo"; "fr" -> "Montrer calculs"; "de" -> "Rechenweg"; "pt" -> "Mostrar cálculo"
            "vi" -> "Ghi cách làm"; "zh" -> "写出步骤"; "tl" -> "Show Work"; "pl" -> "Pokaż obliczenia"
            "it" -> "Mostra calcoli"; "ja" -> "計算過程記入"; else -> "Show Work"
        }
        "BUILTIN_LABS" -> when (lang) {
            "es" -> "Labs integrados (1–6)"; "fr" -> "Labos intégrés (1–6)"; "de" -> "Labor-Übungen (1–6)"; "pt" -> "Labs prontos (1–6)"
            "vi" -> "Bài thực hành (1–6)"; "zh" -> "内置实训 (1–6)"; "tl" -> "Built-In Labs (1–6)"; "pl" -> "Lab. gotowe (1–6)"
            "it" -> "Lab pronti (1–6)"; "ja" -> "標準実習 (1–6)"; else -> "Built-In Labs (1–6)"
        }
        "CUSTOM_LAB_QR" -> when (lang) {
            "es" -> "Tarea personalizada QR"; "fr" -> "Devoir QR perso"; "de" -> "Eigene QR-Aufgabe"; "pt" -> "Tarefa QR própria"
            "vi" -> "Bài tập QR riêng"; "zh" -> "自定义任务 QR"; "tl" -> "Custom Task QR"; "pl" -> "Własne zadanie QR"
            "it" -> "Compito QR perso"; "ja" -> "独自課題 QR"; else -> "Custom Assignment QR"
        }
        "CLASS_APP_QR" -> when (lang) {
            "es" -> "🎓 QR Invitación Clase"; "fr" -> "🎓 QR Invitation Classe"; "de" -> "🎓 Klassen-QR-Einladung"; "pt" -> "🎓 Convite QR Turma"
            "vi" -> "🎓 Mời lớp học QR"; "zh" -> "🎓 班级邀请 QR"; "tl" -> "🎓 Class QR Invite"; "pl" -> "🎓 Zaproszenie QR klasy"
            "it" -> "🎓 Invito QR Classe"; "ja" -> "🎓 クラス招待QR"; else -> "🎓 Class QR Invite"
        }
        "PROJECT_QR" -> when (lang) {
            "es" -> "Proyectar QR a clase"; "fr" -> "Projeter QR classe"; "de" -> "QR an Klasse zeigen"; "pt" -> "Projetar QR"
            "vi" -> "Chiếu QR cho lớp"; "zh" -> "向班级投屏 QR"; "tl" -> "I-project ang QR"; "pl" -> "Wyświetl QR klasie"
            "it" -> "Proietta QR"; "ja" -> "QRをクラス投影"; else -> "Project QR to Class"
        }
        "WORKSHEET_BTN" -> when (lang) {
            "es" -> "Hoja de trabajo"; "fr" -> "Fiche élève"; "de" -> "Arbeitsblatt"; "pt" -> "Folha do aluno"
            "vi" -> "Phiếu học tập"; "zh" -> "学生练习纸"; "tl" -> "Worksheet"; "pl" -> "Karta pracy"
            "it" -> "Scheda studente"; "ja" -> "学生用シート"; else -> "Student Worksheet (Free)"
        }
        "ANSWER_KEY_BTN" -> when (lang) {
            "es" -> "Clave de respuestas"; "fr" -> "Corrigé"; "de" -> "Lösungsschlüssel"; "pt" -> "Gabarito"
            "vi" -> "Đáp án giảng viên"; "zh" -> "教师答案"; "tl" -> "Answer Key"; "pl" -> "Klucz odpowiedzi"
            "it" -> "Soluzioni docente"; "ja" -> "教員用解答"; else -> "Print Answer Key"
        }
        "RUBRIC_BTN" -> when (lang) {
            "es" -> "Rúbrica de evaluación"; "fr" -> "Grille d'évaluation"; "de" -> "Bewertungsbogen"; "pt" -> "Rubrica de notas"
            "vi" -> "Bảng tiêu chí điểm"; "zh" -> "高校评分量规"; "tl" -> "Grading Rubric"; "pl" -> "Kryteria oceny"
            "it" -> "Griglia di voto"; "ja" -> "採点ルーブリック"; else -> "Print College Grading Rubric"
        }

        // SpotViolationLabSection
        "ROSTER_SUB" -> when (lang) {
            "es" -> "Registra puntajes por estación y exporta CSV para tu libro de calificaciones."
            "fr" -> "Notez chaque apprenti et exportez le barème au format CSV."
            "de" -> "Leistungen pro Station erfassen und als CSV-Notenliste exportieren."
            "pt" -> "Registre notas da turma e exporte um CSV pronto para planilha."
            "vi" -> "Lưu điểm học viên theo từng bài và xuất bảng điểm CSV."
            "zh" -> "记录学员各实训站成绩，并导出 CSV 成绩表。"
            "tl" -> "I-log ang scores ng klase at mag-export ng CSV gradebook."
            "pl" -> "Zapisuj wyniki uczniów i eksportuj dziennik ocen do CSV."
            "it" -> "Registra i punteggi della classe ed esporta il registro CSV."
            "ja" -> "実習ごとのスコアを記録しCSV成績表を出力します。"
            else -> "Log apprentice/student scores across lab stations and export a spreadsheet-ready CSV gradebook."
        }
        "ROSTER_NAME_LBL" -> when (lang) {
            "es" -> "Nombre alumno"; "fr" -> "Nom élève"; "de" -> "Schülername"; "pt" -> "Nome do aluno"
            "vi" -> "Tên học viên"; "zh" -> "学员姓名"; "tl" -> "Pangalan"; "pl" -> "Imię ucznia"
            "it" -> "Nome studente"; "ja" -> "学生名"; else -> "Student Name"
        }
        "LOG_SCORE_BTN" -> when (lang) {
            "es" -> "+ Nota"; "fr" -> "+ Noter"; "de" -> "+ Eintragen"; "pt" -> "+ Nota"
            "vi" -> "+ Lưu điểm"; "zh" -> "+ 记录"; "tl" -> "+ I-log"; "pl" -> "+ Zapisz"
            "it" -> "+ Salva"; "ja" -> "+ 記録"; else -> "+ Log Score"
        }

        // Plans Studio chips
        "PLAN_BUILD_HOUSE" -> when (lang) {
            "es" -> "Construir Casa"; "fr" -> "Construire Maison"; "de" -> "Haus bauen"; "pt" -> "Construir Casa"
            "vi" -> "Xây Nhà"; "zh" -> "建房总控"; "tl" -> "Build-a-House"; "pl" -> "Budowa Domu"
            "it" -> "Costruisci Casa"; "ja" -> "住宅建築"; else -> "Build-a-House"
        }
        "PLAN_HOUSE" -> when (lang) {
            "es" -> "Casa"; "fr" -> "Maison"; "de" -> "Haus"; "pt" -> "Casa"
            "vi" -> "Nhà"; "zh" -> "房屋平面"; "tl" -> "Bahay"; "pl" -> "Dom"
            "it" -> "Casa"; "ja" -> "住宅"; else -> "House"
        }
        "PLAN_CUPBOARDS" -> when (lang) {
            "es" -> "Gabinetes"; "fr" -> "Armoires"; "de" -> "Schränke"; "pt" -> "Armários"
            "vi" -> "Tủ bếp"; "zh" -> "橱柜安装"; "tl" -> "Cabinets"; "pl" -> "Szafki"
            "it" -> "Pensili"; "ja" -> "キャビネット"; else -> "Cupboards"
        }
        "PLAN_POLE_BARN" -> when (lang) {
            "es" -> "Galpón"; "fr" -> "Hangar"; "de" -> "Halle"; "pt" -> "Galpão"
            "vi" -> "Nhà kho"; "zh" -> "钢木库房"; "tl" -> "Pole Barn"; "pl" -> "Hala"
            "it" -> "Capannone"; "ja" -> "納屋・倉庫"; else -> "Pole Barn"
        }
        "PLAN_LANDSCAPE" -> when (lang) {
            "es" -> "Jardín"; "fr" -> "Paysage"; "de" -> "Garten"; "pt" -> "Paisagismo"
            "vi" -> "Cảnh quan"; "zh" -> "庭院景观"; "tl" -> "Landscaping"; "pl" -> "Ogród"
            "it" -> "Giardino"; "ja" -> "外構"; else -> "Landscaping"
        }
        else -> key
    }

    fun curePresetLabel(idx: Int, lang: String): String = when (idx) {
        0 -> when (lang) {
            "es" -> "24h Quitar cimbra"; "fr" -> "24h Décoffrage"; "de" -> "24h Ausschalen"; "pt" -> "24h Desforma"
            "vi" -> "24h Tháo cốp pha"; "zh" -> "24h 拆模"; "tl" -> "24h Form Strip"; "pl" -> "24h Rozszalowanie"
            "it" -> "24h Disarmo"; "ja" -> "24h 型枠脱型"; else -> "24h Form Strip"
        }
        1 -> when (lang) {
            "es" -> "48h Tránsito losa"; "fr" -> "48h Passage dalle"; "de" -> "48h Begehbar"; "pt" -> "48h Tráfego laje"
            "vi" -> "48h Đi lại sàn"; "zh" -> "48h 上人养护"; "tl" -> "48h Slab Traffic"; "pl" -> "48h Ruch pieszy"
            "it" -> "48h Calpestabile"; "ja" -> "48h 歩行養生"; else -> "48h Foot/Slab Traffic"
        }
        2 -> when (lang) {
            "es" -> "7 días Curado est."; "fr" -> "7j Prise structure"; "de" -> "7 Tage Aushärtung"; "pt" -> "7 dias Cura est."
            "vi" -> "7 ngày Bảo dưỡng"; "zh" -> "7天 结构养护"; "tl" -> "7-Day Cure"; "pl" -> "7 dni Dojrzewanie"
            "it" -> "7 gg Stagionatura"; "ja" -> "7日間 構造養生"; else -> "7-Day Structural Cure"
        }
        3 -> when (lang) {
            "es" -> "24h Adhesivo loseta"; "fr" -> "24h Colle carrelage"; "de" -> "24h Fliesenkleber"; "pt" -> "24h Argamassa"
            "vi" -> "24h Keo dán gạch"; "zh" -> "24h 瓷砖胶"; "tl" -> "24h Tile Thinset"; "pl" -> "24h Klej do płytek"
            "it" -> "24h Colla piastrelle"; "ja" -> "24h タイル接着"; else -> "24h Tile Thinset"
        }
        4 -> when (lang) {
            "es" -> "4h Repintado"; "fr" -> "4h Recouvrement"; "de" -> "4h Überstreichen"; "pt" -> "4h Demão tinta"
            "vi" -> "4h Sơn lớp 2"; "zh" -> "4h 油漆重涂"; "tl" -> "4h Paint Recoat"; "pl" -> "4h Druga warstwa"
            "it" -> "4h Seconda mano"; "ja" -> "4h 塗装重ね塗り"; else -> "4h Paint Recoat"
        }
        else -> when (lang) {
            "es" -> "12h Nivelador/Sellador"; "fr" -> "12h Ragréage"; "de" -> "12h Ausgleich"; "pt" -> "12h Autonivelante"
            "vi" -> "12h San phẳng"; "zh" -> "12h 自流平/封底"; "tl" -> "12h Self-Leveler"; "pl" -> "12h Wylewka"
            "it" -> "12h Autolivellante"; "ja" -> "12h レベラー乾燥"; else -> "12h Self-Leveler / Sealer"
        }
    }

    fun drillCaption(drillIdx: Int, lang: String): String = when (drillIdx) {
        0 -> when (lang) {
            "es" -> "Peldaño 1: 7.2\" · 2: 7.2\" · 3: 8.5\" · 4: 7.2\""
            "fr" -> "Marche 1 : 7,2\" · 2 : 7,2\" · 3 : 8,5\" · 4 : 7,2\""
            "de" -> "Stufe 1: 7,2\" · 2: 7,2\" · 3: 8,5\" · 4: 7,2\""
            "pt" -> "Degrau 1: 7,2\" · 2: 7,2\" · 3: 8,5\" · 4: 7,2\""
            "vi" -> "Bậc 1: 7.2\" · 2: 7.2\" · 3: 8.5\" · 4: 7.2\""
            "zh" -> "踏步1：7.2\" · 2：7.2\" · 3：8.5\" · 4：7.2\""
            "tl" -> "Step 1: 7.2\" · 2: 7.2\" · 3: 8.5\" · 4: 7.2\""
            "pl" -> "Stopień 1: 7,2\" · 2: 7,2\" · 3: 8,5\" · 4: 7,2\""
            "it" -> "Gradino 1: 7,2\" · 2: 7,2\" · 3: 8,5\" · 4: 7,2\""
            "ja" -> "1段: 7.2\" · 2段: 7.2\" · 3段: 8.5\" · 4段: 7.2\""
            else -> "Step 1: 7.2\" · Step 2: 7.2\" · Step 3: 8.5\" · Step 4: 7.2\""
        }
        1 -> when (lang) {
            "es" -> "Vano 6'-0\" · Dintel de carga · Ver Tablas IRC R602.7(1)/(2)"
            "fr" -> "Baie 6'-0\" · Linteau porteur · Voir Tables IRC R602.7(1)/(2)"
            "de" -> "6'-0\" Öffnung · Tragender Sturz · IRC Tab. R602.7(1)/(2)"
            "pt" -> "Vão 6'-0\" · Verga estrutural · Ver Tabelas IRC R602.7(1)/(2)"
            "vi" -> "Cửa 6'-0\" · Lanh tô chịu lực · Tra Bảng IRC R602.7(1)/(2)"
            "zh" -> "6'-0\" 窗洞 · 承重过梁 · 查 IRC 表 R602.7(1)/(2)"
            "tl" -> "6'-0\" R.O. · Load-Bearing Header · IRC Tables R602.7(1)/(2)"
            "pl" -> "Otwór 6'-0\" · Nadproże nośne · Tabele IRC R602.7(1)/(2)"
            "it" -> "Foro 6'-0\" · Architrave portante · Tab. IRC R602.7(1)/(2)"
            "ja" -> "6'-0\" 開口 · 耐力まぐさ · IRC表 R602.7(1)/(2)"
            else -> "6'-0\" R.O. · Load-Bearing Header · Check IRC Tables R602.7(1)/(2)"
        }
        2 -> when (lang) {
            "es" -> "Poste 1 (Placa) · 2 (Placa) · 3 (<1-1/4\" del borde de madera)"
            "fr" -> "Montant 1 (Plaque) · 2 (Plaque) · 3 (<1-1/4\" du bord bois)"
            "de" -> "Ständer 1 (Platte) · 2 (Platte) · 3 (<1-1/4\" zur Holzkante)"
            "pt" -> "Montante 1 (Chapa) · 2 (Chapa) · 3 (<1-1/4\" borda madeira)"
            "vi" -> "Cột 1 (Thép) · 2 (Thép) · 3 (<1-1/4\" mép gỗ)"
            "zh" -> "立柱1（护板）· 2（护板）· 3（距木边缘<1-1/4\"）"
            "tl" -> "Stud 1 (Plated) · 2 (Plated) · 3 (<1-1/4\" wood edge)"
            "pl" -> "Słupek 1 (Płytka) · 2 (Płytka) · 3 (<1-1/4\" krawędź drewna)"
            "it" -> "Montante 1 (Piastra) · 2 (Piastra) · 3 (<1-1/4\" bordo legno)"
            "ja" -> "柱1（保護板）· 2（保護板）· 3（木材端から1-1/4\"未満）"
            else -> "Stud 1 (Plated) · Stud 2 (Plated) · Stud 3 (<1-1/4\" wood edge)"
        }
        else -> when (lang) {
            "es" -> "Luz vigueta 2×10 — Apoyo izq. a apoyo der."
            "fr" -> "Portée solive 2×10 — Appui G à Appui D"
            "de" -> "2×10 Balken — Auflager L bis Auflager R"
            "pt" -> "Vão viga 2×10 — Apoio Esq. a Apoio Dir."
            "vi" -> "Nhịp dầm 2×10 — Gối trái đến gối phải"
            "zh" -> "2×10 搁栅跨度 — 左支座至右支座"
            "tl" -> "2×10 Joist Span — Bearing L to Bearing R"
            "pl" -> "Belka 2×10 — Podpora L do Podpory P"
            "it" -> "Luce trave 2×10 — Appoggio Sx a Appoggio Dx"
            "ja" -> "2×10 根太スパン — 左支点〜右支点"
            else -> "2×10 Joist Span — Bearing L to Bearing R"
        }
    }

    fun delayChipLabel(hours: Int): String = when (hours) {
        24 -> "24h"
        48 -> "48h"
        168 -> "7d"
        else -> "${hours}h"
    }
}
