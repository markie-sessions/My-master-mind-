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
            "es" -> "CERTIFICADO DE DOMINIO TÉCNICO"; "fr" -> "CERTIFICAT DE MAÎTRISE MÉTIER"; "de" -> "AUSBILDUNGS-ZERTIFIKAT"
            "pt" -> "CERTIFICADO DE DOMÍNIO"; "vi" -> "CHỨNG NHẬN THÀNH THẠO"; "zh" -> "学徒能力等级与证书"
            "tl" -> "APPRENTICE MASTERY CERTIFICATE"; "pl" -> "CERTYFIKAT UMIEJĘTNOŚCI"; "it" -> "ATTESTATO DI COMPETENZA"
            "ja" -> "技能習得ランク・認定証"; else -> "APPRENTICE MASTERY & CERTIFICATE"
        }
        "STUDENT_NAME_LBL" -> when (lang) {
            "es" -> "Nombre del estudiante / aprendiz"; "fr" -> "Nom de l'apprenti"; "de" -> "Name des Schülers / Azubis"
            "pt" -> "Nome do aluno / aprendiz"; "vi" -> "Tên học viên / thợ học việc"; "zh" -> "学员 / 学徒姓名"
            "tl" -> "Pangalan ng estudyante"; "pl" -> "Imię i nazwisko ucznia"; "it" -> "Nome studente / apprendista"
            "ja" -> "受講生・見習い氏名"; else -> "Student / Apprentice Name (for certificate)"
        }
        "PRINT_CERT" -> when (lang) {
            "es" -> "Imprimir certificado"; "fr" -> "Imprimer certificat"; "de" -> "Zertifikat drucken"; "pt" -> "Imprimir certificado"
            "vi" -> "In chứng nhận"; "zh" -> "打印进度证书"; "tl" -> "Print Certificate"; "pl" -> "Drukuj certyfikat"
            "it" -> "Stampa attestato"; "ja" -> "認定証を印刷"; else -> "Print Progress Certificate"
        }
        "SHARE_BADGE" -> when (lang) {
            "es" -> "Compartir insignia"; "fr" -> "Partager badge"; "de" -> "Abzeichen teilen"; "pt" -> "Compartilhar"
            "vi" -> "Chia sẻ huy hiệu"; "zh" -> "分享徽章"; "tl" -> "Share Badge"; "pl" -> "Udostępnij"
            "it" -> "Condividi badge"; "ja" -> "バッジ共有"; else -> "Share Badge"
        }
        "GRADE_SLIP" -> when (lang) {
            "es" -> "Boleta verificada"; "fr" -> "Relevé vérifié"; "de" -> "Notenbeleg teilen"; "pt" -> "Boletim verificado"
            "vi" -> "Gửi bảng điểm"; "zh" -> "分享成绩单"; "tl" -> "Share Grade Slip"; "pl" -> "Udostępnij ocenę"
            "it" -> "Invia voto"; "ja" -> "成績票を共有"; else -> "Share Verified Grade Slip"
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
            "es" -> "QR App para clase"; "fr" -> "QR App classe"; "de" -> "Klassen-App-QR"; "pt" -> "QR App turma"
            "vi" -> "QR ứng dụng lớp"; "zh" -> "班级应用 QR"; "tl" -> "Class App QR"; "pl" -> "QR aplikacji"
            "it" -> "QR App classe"; "ja" -> "クラス用アプリQR"; else -> "Share Class App QR"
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
            "zh" -> "踏步1：7.2\" · 2：7.2\" · 3：8.5\" · 4：7.2\""
            else -> "Step 1: 7.2\" · Step 2: 7.2\" · Step 3: 8.5\" · Step 4: 7.2\""
        }
        1 -> when (lang) {
            "es" -> "Vano ventana 6'-0\" · Dintel doble 2×10"
            "zh" -> "6'-0\" 窗洞 · 双拼 2×10 过梁"
            else -> "6'-0\" Window R.O. · Double 2×10 Header"
        }
        2 -> when (lang) {
            "es" -> "Montante 1 (Placa) · 2 (Placa) · 3 (<1-1/4\" borde)"
            "zh" -> "立柱1（护板）· 2（护板）· 3（距边<1-1/4\"）"
            else -> "Stud 1 (Plated) · Stud 2 (Plated) · Stud 3 (<1-1/4\" edge)"
        }
        else -> when (lang) {
            "es" -> "Luz vigueta 2×10 — Apoyo izq. a apoyo der."
            "zh" -> "2×10 搁栅跨度 — 左支座至右支座"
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
