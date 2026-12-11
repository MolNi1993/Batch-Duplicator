# -*- coding: utf-8 -*-
# Oberflächentexte in 11 Sprachen. Reihenfolge je Eintrag:
# de, en, zh, hi, es, fr, ar, bn, pt, ru, ur
LANGS = ["de", "en", "zh", "hi", "es", "fr", "ar", "bn", "pt", "ru", "ur"]

S = {}

def add(key, *vals):
    assert len(vals) == len(LANGS), key
    S[key] = dict(zip(LANGS, vals))

add("card_sources", "Quellen", "Sources", "来源", "स्रोत", "Orígenes", "Sources", "المصادر", "উৎস", "Origens", "Источники", "ماخذ")
add("card_sources_hint",
    "Ordner per Häkchen auswählen (mehrere möglich, auch Unterordner) und/oder einzelne Dateien hinzufügen.",
    "Tick folders (several at once, subfolders too) and/or add individual files.",
    "勾选文件夹（可多选，也可选子文件夹）和/或添加单个文件。",
    "फ़ोल्डरों पर टिक लगाएँ (एक साथ कई, सबफ़ोल्डर भी) और/या अलग-अलग फ़ाइलें जोड़ें।",
    "Marca carpetas (varias a la vez, también subcarpetas) y/o añade archivos sueltos.",
    "Cochez des dossiers (plusieurs à la fois, sous-dossiers compris) et/ou ajoutez des fichiers individuels.",
    "حدّد المجلدات بعلامة (عدة مجلدات معًا، والمجلدات الفرعية أيضًا) و/أو أضف ملفات منفردة.",
    "ফোল্ডারে টিক দিন (একসাথে একাধিক, সাবফোল্ডারও) এবং/অথবা আলাদা ফাইল যোগ করুন।",
    "Marque pastas (várias de uma vez, também subpastas) e/ou adicione arquivos individuais.",
    "Отметьте папки (сразу несколько, в том числе вложенные) и/или добавьте отдельные файлы.",
    "فولڈرز پر نشان لگائیں (ایک ساتھ کئی، ذیلی فولڈرز بھی) اور/یا الگ الگ فائلیں شامل کریں۔")
add("card_dests", "Ziele", "Destinations", "目标", "गंतव्य", "Destinos", "Destinations", "الوجهات", "গন্তব্য", "Destinos", "Назначения", "منزلیں")
add("card_dests_hint",
    "Basisordner freigeben, dann einen oder mehrere Zielordner per Häkchen markieren. „Alle hier“ übernimmt alle Unterordner auf einmal. Es wird in jedes Ziel kopiert.",
    "Grant access to a base folder, then tick one or more destination folders. “All here” takes all subfolders at once. Everything is copied into every destination.",
    "授权一个基础文件夹，然后勾选一个或多个目标文件夹。“全选此处”可一次选中所有子文件夹。内容会复制到每个目标。",
    "किसी मूल फ़ोल्डर की अनुमति दें, फिर एक या अधिक गंतव्य फ़ोल्डरों पर टिक लगाएँ। “यहाँ सभी” से सभी सबफ़ोल्डर एक साथ चुने जाते हैं। हर गंतव्य में कॉपी किया जाता है।",
    "Concede acceso a una carpeta base y marca una o varias carpetas de destino. «Todas aquí» toma todas las subcarpetas a la vez. Se copia en cada destino.",
    "Autorisez un dossier de base, puis cochez un ou plusieurs dossiers de destination. « Tous ici » prend tous les sous-dossiers d’un coup. La copie se fait dans chaque destination.",
    "امنح الإذن لمجلد أساسي، ثم حدّد مجلد وجهة أو أكثر. «الكل هنا» يختار جميع المجلدات الفرعية دفعة واحدة. يتم النسخ إلى كل وجهة.",
    "একটি মূল ফোল্ডারের অনুমতি দিন, তারপর এক বা একাধিক গন্তব্য ফোল্ডারে টিক দিন। “এখানে সব” একসাথে সব সাবফোল্ডার নেয়। প্রতিটি গন্তব্যে কপি হবে।",
    "Conceda acesso a uma pasta base e marque uma ou mais pastas de destino. “Todas aqui” seleciona todas as subpastas de uma vez. A cópia vai para cada destino.",
    "Предоставьте доступ к базовой папке, затем отметьте одну или несколько папок назначения. «Все здесь» выбирает сразу все вложенные папки. Копирование идёт в каждое назначение.",
    "کسی بنیادی فولڈر کی اجازت دیں، پھر ایک یا زیادہ منزل فولڈرز پر نشان لگائیں۔ ”یہاں سب“ ایک ساتھ تمام ذیلی فولڈرز منتخب کرتا ہے۔ ہر منزل میں کاپی کی جاتی ہے۔")
add("card_options", "Optionen", "Options", "选项", "विकल्प", "Opciones", "Options", "الخيارات", "বিকল্প", "Opções", "Параметры", "اختیارات")
add("card_progress", "Fortschritt", "Progress", "进度", "प्रगति", "Progreso", "Progression", "التقدّم", "অগ্রগতি", "Progresso", "Ход выполнения", "پیش رفت")
add("btn_add_folder", "Ordner auswählen", "Choose folders", "选择文件夹", "फ़ोल्डर चुनें", "Elegir carpetas", "Choisir des dossiers", "اختيار مجلدات", "ফোল্ডার বেছে নিন", "Escolher pastas", "Выбрать папки", "فولڈر منتخب کریں")
add("btn_add_files", "Dateien hinzufügen", "Add files", "添加文件", "फ़ाइलें जोड़ें", "Añadir archivos", "Ajouter des fichiers", "إضافة ملفات", "ফাইল যোগ করুন", "Adicionar arquivos", "Добавить файлы", "فائلیں شامل کریں")
add("btn_add_dest", "Zielordner auswählen", "Choose destination folders", "选择目标文件夹", "गंतव्य फ़ोल्डर चुनें", "Elegir carpetas de destino", "Choisir les dossiers de destination", "اختيار مجلدات الوجهة", "গন্তব্য ফোল্ডার বেছে নিন", "Escolher pastas de destino", "Выбрать папки назначения", "منزل فولڈر منتخب کریں")
add("btn_start", "Kopieren starten", "Start copying", "开始复制", "कॉपी शुरू करें", "Empezar a copiar", "Lancer la copie", "بدء النسخ", "কপি শুরু করুন", "Iniciar cópia", "Начать копирование", "کاپی شروع کریں")
add("action_cancel", "Abbrechen", "Cancel", "取消", "रद्द करें", "Cancelar", "Annuler", "إلغاء", "বাতিল", "Cancelar", "Отмена", "منسوخ کریں")
add("btn_remove", "Entfernen", "Remove", "移除", "हटाएँ", "Quitar", "Retirer", "إزالة", "সরান", "Remover", "Удалить", "ہٹائیں")
add("btn_reset", "Zurücksetzen", "Reset", "重置", "रीसेट करें", "Restablecer", "Réinitialiser", "إعادة تعيين", "রিসেট", "Redefinir", "Сбросить", "ری سیٹ کریں")
add("btn_exit", "App beenden", "Exit app", "退出应用", "ऐप बंद करें", "Salir de la app", "Quitter l’appli", "إغلاق التطبيق", "অ্যাপ বন্ধ করুন", "Sair do app", "Выйти из приложения", "ایپ بند کریں")
add("empty_sources", "Noch keine Quelle ausgewählt.", "No source selected yet.", "尚未选择来源。", "अभी तक कोई स्रोत नहीं चुना गया।", "Aún no hay ningún origen seleccionado.", "Aucune source sélectionnée pour l’instant.", "لم يتم اختيار أي مصدر بعد.", "এখনও কোনো উৎস বেছে নেওয়া হয়নি।", "Nenhuma origem selecionada ainda.", "Источник ещё не выбран.", "ابھی کوئی ماخذ منتخب نہیں کیا گیا۔")
add("empty_dests", "Noch kein Ziel ausgewählt.", "No destination selected yet.", "尚未选择目标。", "अभी तक कोई गंतव्य नहीं चुना गया।", "Aún no hay ningún destino seleccionado.", "Aucune destination sélectionnée pour l’instant.", "لم يتم اختيار أي وجهة بعد.", "এখনও কোনো গন্তব্য বেছে নেওয়া হয়নি।", "Nenhum destino selecionado ainda.", "Назначение ещё не выбрано.", "ابھی کوئی منزل منتخب نہیں کی گئی۔")
add("opt_subfolder", "Quellordner im Ziel als Unterordner anlegen", "Create the source folder as a subfolder in the destination", "在目标中将来源文件夹创建为子文件夹", "गंतव्य में स्रोत फ़ोल्डर को सबफ़ोल्डर के रूप में बनाएँ", "Crear la carpeta de origen como subcarpeta en el destino", "Créer le dossier source comme sous-dossier dans la destination", "إنشاء مجلد المصدر كمجلد فرعي في الوجهة", "গন্তব্যে উৎস ফোল্ডারটি সাবফোল্ডার হিসেবে তৈরি করুন", "Criar a pasta de origem como subpasta no destino", "Создавать исходную папку как вложенную в назначении", "منزل میں ماخذ فولڈر کو ذیلی فولڈر کے طور پر بنائیں")
add("opt_subfolder_off", "Aus: Inhalte werden direkt in das Ziel gelegt.", "Off: contents go directly into the destination.", "关闭：内容直接放入目标。", "बंद: सामग्री सीधे गंतव्य में रखी जाती है।", "Desactivado: el contenido va directamente al destino.", "Désactivé : le contenu est placé directement dans la destination.", "إيقاف: يوضع المحتوى مباشرة في الوجهة.", "বন্ধ: বিষয়বস্তু সরাসরি গন্তব্যে রাখা হয়।", "Desligado: o conteúdo vai diretamente para o destino.", "Выкл.: содержимое кладётся прямо в назначение.", "بند: مواد براہِ راست منزل میں رکھی جاتی ہیں۔")
add("opt_conflict", "Wenn eine Datei bereits existiert", "If a file already exists", "如果文件已存在", "यदि फ़ाइल पहले से मौजूद है", "Si un archivo ya existe", "Si un fichier existe déjà", "إذا كان الملف موجودًا مسبقًا", "যদি ফাইলটি আগে থেকেই থাকে", "Se um arquivo já existir", "Если файл уже существует", "اگر فائل پہلے سے موجود ہو")
add("phase_idle", "Bereit", "Ready", "就绪", "तैयार", "Listo", "Prêt", "جاهز", "প্রস্তুত", "Pronto", "Готово к работе", "تیار")
add("phase_analyzing", "Analysiere Quellen …", "Analysing sources …", "正在分析来源…", "स्रोतों का विश्लेषण हो रहा है …", "Analizando orígenes …", "Analyse des sources …", "جارٍ تحليل المصادر …", "উৎস বিশ্লেষণ করা হচ্ছে …", "Analisando origens …", "Анализ источников …", "ماخذ کا تجزیہ ہو رہا ہے …")
add("phase_copying", "Kopiere …", "Copying …", "正在复制…", "कॉपी हो रहा है …", "Copiando …", "Copie en cours …", "جارٍ النسخ …", "কপি হচ্ছে …", "Copiando …", "Копирование …", "کاپی ہو رہی ہے …")
add("phase_finished", "Fertig", "Done", "已完成", "पूरा हुआ", "Terminado", "Terminé", "تم", "সম্পন্ন", "Concluído", "Готово", "مکمل")
add("phase_cancelled", "Abgebrochen", "Cancelled", "已取消", "रद्द किया गया", "Cancelado", "Annulé", "أُلغي", "বাতিল হয়েছে", "Cancelado", "Отменено", "منسوخ کر دیا گیا")
add("phase_timeout", "Von Android nach 6 Stunden beendet", "Stopped by Android after 6 hours", "6 小时后被 Android 停止", "6 घंटे बाद Android ने रोक दिया", "Detenido por Android tras 6 horas", "Arrêté par Android après 6 heures", "أوقفه Android بعد 6 ساعات", "৬ ঘণ্টা পর Android বন্ধ করেছে", "Interrompido pelo Android após 6 horas", "Остановлено Android через 6 часов", "6 گھنٹے بعد Android نے روک دیا")
add("phase_error", "Fehler", "Error", "错误", "त्रुटि", "Error", "Erreur", "خطأ", "ত্রুটি", "Erro", "Ошибка", "خرابی")
add("progress_scanning", "%1$d Dateien gefunden …", "%1$d files found …", "已找到 %1$d 个文件…", "%1$d फ़ाइलें मिलीं …", "%1$d archivos encontrados …", "%1$d fichiers trouvés …", "تم العثور على %1$d ملف …", "%1$dটি ফাইল পাওয়া গেছে …", "%1$d arquivos encontrados …", "Найдено файлов: %1$d …", "%1$d فائلیں ملیں …")
add("progress_detail",
    "%1$d %% · %2$d/%3$d Dateien · %4$s / %5$s",
    "%1$d %% · %2$d/%3$d files · %4$s / %5$s",
    "%1$d%% · %2$d/%3$d 个文件 · %4$s / %5$s",
    "%1$d%% · %2$d/%3$d फ़ाइलें · %4$s / %5$s",
    "%1$d %% · %2$d/%3$d archivos · %4$s / %5$s",
    "%1$d %% · %2$d/%3$d fichiers · %4$s / %5$s",
    "%1$d%% · %2$d/%3$d ملف · %4$s / %5$s",
    "%1$d%% · %2$d/%3$d ফাইল · %4$s / %5$s",
    "%1$d%% · %2$d/%3$d arquivos · %4$s / %5$s",
    "%1$d %% · %2$d/%3$d файлов · %4$s / %5$s",
    "%1$d%% · %2$d/%3$d فائلیں · %4$s / %5$s")
add("progress_errors", "%1$d Fehler", "%1$d errors", "%1$d 个错误", "%1$d त्रुटियाँ", "%1$d errores", "%1$d erreurs", "%1$d أخطاء", "%1$dটি ত্রুটি", "%1$d erros", "Ошибок: %1$d", "%1$d خرابیاں")
add("time_line", "Vergangene Zeit: %1$s · Restzeit: %2$s", "Elapsed: %1$s · Remaining: %2$s", "已用时间：%1$s · 剩余时间：%2$s", "बीता समय: %1$s · शेष समय: %2$s", "Transcurrido: %1$s · Restante: %2$s", "Écoulé : %1$s · Restant : %2$s", "الوقت المنقضي: %1$s · الوقت المتبقي: %2$s", "অতিবাহিত সময়: %1$s · বাকি সময়: %2$s", "Decorrido: %1$s · Restante: %2$s", "Прошло: %1$s · Осталось: %2$s", "گزرا وقت: %1$s · باقی وقت: %2$s")
add("time_elapsed_only", "Vergangene Zeit: %1$s", "Elapsed: %1$s", "已用时间：%1$s", "बीता समय: %1$s", "Transcurrido: %1$s", "Écoulé : %1$s", "الوقت المنقضي: %1$s", "অতিবাহিত সময়: %1$s", "Decorrido: %1$s", "Прошло: %1$s", "گزرا وقت: %1$s")
add("time_remaining_unknown", "wird berechnet …", "calculating …", "正在计算…", "गणना हो रही है …", "calculando …", "calcul en cours …", "جارٍ الحساب …", "হিসাব করা হচ্ছে …", "calculando …", "вычисляется …", "حساب ہو رہا ہے …")
add("time_remaining_about", "ca. %1$s", "about %1$s", "约 %1$s", "लगभग %1$s", "aprox. %1$s", "env. %1$s", "حوالي %1$s", "প্রায় %1$s", "aprox. %1$s", "около %1$s", "تقریباً %1$s")
add("current_to", "→ %1$s · %2$s", "→ %1$s · %2$s", "→ %1$s · %2$s", "→ %1$s · %2$s", "→ %1$s · %2$s", "→ %1$s · %2$s", "← %1$s · %2$s", "→ %1$s · %2$s", "→ %1$s · %2$s", "→ %1$s · %2$s", "← %1$s · %2$s")
add("last_log", "Protokoll: %1$s", "Log: %1$s", "日志：%1$s", "लॉग: %1$s", "Registro: %1$s", "Journal : %1$s", "السجل: %1$s", "লগ: %1$s", "Registro: %1$s", "Журнал: %1$s", "لاگ: %1$s")
add("summary_done",
    "%1$d Datei(en) kopiert · %2$d übersprungen · %3$s · Dauer %4$s · %5$d Fehler",
    "%1$d file(s) copied · %2$d skipped · %3$s · duration %4$s · %5$d errors",
    "已复制 %1$d 个文件 · 跳过 %2$d 个 · %3$s · 用时 %4$s · %5$d 个错误",
    "%1$d फ़ाइल(ें) कॉपी हुईं · %2$d छोड़ी गईं · %3$s · अवधि %4$s · %5$d त्रुटियाँ",
    "%1$d archivo(s) copiado(s) · %2$d omitido(s) · %3$s · duración %4$s · %5$d errores",
    "%1$d fichier(s) copié(s) · %2$d ignoré(s) · %3$s · durée %4$s · %5$d erreurs",
    "تم نسخ %1$d ملف · تم تخطي %2$d · %3$s · المدة %4$s · %5$d أخطاء",
    "%1$dটি ফাইল কপি হয়েছে · %2$dটি বাদ · %3$s · সময় %4$s · %5$dটি ত্রুটি",
    "%1$d arquivo(s) copiado(s) · %2$d ignorado(s) · %3$s · duração %4$s · %5$d erros",
    "Скопировано файлов: %1$d · пропущено: %2$d · %3$s · время %4$s · ошибок: %5$d",
    "%1$d فائل(یں) کاپی ہوئیں · %2$d چھوڑی گئیں · %3$s · دورانیہ %4$s · %5$d خرابیاں")
add("summary_cancelled",
    "Abgebrochen nach %1$d Datei(en) · Dauer %2$s · %3$d Fehler",
    "Cancelled after %1$d file(s) · duration %2$s · %3$d errors",
    "复制 %1$d 个文件后已取消 · 用时 %2$s · %3$d 个错误",
    "%1$d फ़ाइल(ों) के बाद रद्द · अवधि %2$s · %3$d त्रुटियाँ",
    "Cancelado tras %1$d archivo(s) · duración %2$s · %3$d errores",
    "Annulé après %1$d fichier(s) · durée %2$s · %3$d erreurs",
    "أُلغي بعد %1$d ملف · المدة %2$s · %3$d أخطاء",
    "%1$dটি ফাইলের পর বাতিল · সময় %2$s · %3$dটি ত্রুটি",
    "Cancelado após %1$d arquivo(s) · duração %2$s · %3$d erros",
    "Отменено после %1$d файл(ов) · время %2$s · ошибок: %3$d",
    "%1$d فائل(وں) کے بعد منسوخ · دورانیہ %2$s · %3$d خرابیاں")
add("summary_timeout",
    "Android hat den Hintergrundvorgang nach 6 Stunden beendet. %1$d Datei(en) kopiert. Zum Fortsetzen erneut starten – mit „Überspringen“ werden vorhandene Dateien nicht noch einmal kopiert.",
    "Android stopped the background run after 6 hours. %1$d file(s) copied. Start again to continue – with “Skip”, files that already exist are not copied again.",
    "Android 在 6 小时后停止了后台任务。已复制 %1$d 个文件。请重新开始以继续——选择“跳过”时，已存在的文件不会再次复制。",
    "Android ने 6 घंटे बाद बैकग्राउंड प्रक्रिया रोक दी। %1$d फ़ाइल(ें) कॉपी हुईं। जारी रखने के लिए फिर से शुरू करें – “छोड़ें” चुनने पर पहले से मौजूद फ़ाइलें दोबारा कॉपी नहीं होंगी।",
    "Android detuvo el proceso en segundo plano tras 6 horas. %1$d archivo(s) copiado(s). Vuelve a empezar para continuar: con «Omitir» no se vuelven a copiar los archivos que ya existen.",
    "Android a arrêté la tâche en arrière-plan après 6 heures. %1$d fichier(s) copié(s). Relancez pour continuer – avec « Ignorer », les fichiers déjà présents ne sont pas recopiés.",
    "أوقف Android العملية في الخلفية بعد 6 ساعات. تم نسخ %1$d ملف. ابدأ من جديد للمتابعة – مع «تخطي» لن تُنسخ الملفات الموجودة مرة أخرى.",
    "Android ৬ ঘণ্টা পর ব্যাকগ্রাউন্ড কাজটি বন্ধ করেছে। %1$dটি ফাইল কপি হয়েছে। চালিয়ে যেতে আবার শুরু করুন – “বাদ দিন” বেছে নিলে আগে থেকে থাকা ফাইল আবার কপি হবে না।",
    "O Android interrompeu a tarefa em segundo plano após 6 horas. %1$d arquivo(s) copiado(s). Inicie de novo para continuar – com “Ignorar”, os arquivos que já existem não são copiados outra vez.",
    "Android остановил фоновую задачу через 6 часов. Скопировано файлов: %1$d. Запустите снова, чтобы продолжить: с вариантом «Пропустить» уже существующие файлы не копируются повторно.",
    "Android نے 6 گھنٹے بعد بیک گراؤنڈ عمل روک دیا۔ %1$d فائل(یں) کاپی ہوئیں۔ جاری رکھنے کے لیے دوبارہ شروع کریں – ”چھوڑ دیں“ کے ساتھ پہلے سے موجود فائلیں دوبارہ کاپی نہیں ہوں گی۔")
add("summary_error", "Fehler: %1$s", "Error: %1$s", "错误：%1$s", "त्रुटि: %1$s", "Error: %1$s", "Erreur : %1$s", "خطأ: %1$s", "ত্রুটি: %1$s", "Erro: %1$s", "Ошибка: %1$s", "خرابی: %1$s")
add("channel_name", "Kopiervorgang", "Copy run", "复制任务", "कॉपी प्रक्रिया", "Copia en curso", "Copie", "عملية النسخ", "কপি প্রক্রিয়া", "Cópia", "Копирование", "کاپی کا عمل")
add("channel_desc", "Zeigt den Fortschritt laufender Kopiervorgänge.", "Shows the progress of running copy jobs.", "显示正在进行的复制任务的进度。", "चल रही कॉपी प्रक्रियाओं की प्रगति दिखाता है।", "Muestra el progreso de las copias en curso.", "Affiche la progression des copies en cours.", "يعرض تقدّم عمليات النسخ الجارية.", "চলমান কপির অগ্রগতি দেখায়।", "Mostra o progresso das cópias em andamento.", "Показывает ход выполняемого копирования.", "جاری کاپی کے عمل کی پیش رفت دکھاتا ہے۔")
add("channel_done_name", "Kopiervorgang abgeschlossen", "Copy run finished", "复制任务完成", "कॉपी प्रक्रिया पूरी", "Copia terminada", "Copie terminée", "اكتمل النسخ", "কপি সম্পন্ন", "Cópia concluída", "Копирование завершено", "کاپی مکمل")
add("notif_done", "Kopieren abgeschlossen", "Copying complete", "复制完成", "कॉपी पूरी हुई", "Copia completada", "Copie terminée", "اكتمل النسخ", "কপি সম্পূর্ণ", "Cópia concluída", "Копирование завершено", "کاپی مکمل ہو گئی")
add("notif_done_warn", "Kopieren beendet", "Copying ended", "复制已结束", "कॉपी समाप्त", "Copia finalizada", "Copie interrompue", "انتهى النسخ", "কপি শেষ হয়েছে", "Cópia encerrada", "Копирование прекращено", "کاپی ختم ہو گئی")
add("notif_progress", "%1$d %% · %2$d/%3$d Dateien", "%1$d %% · %2$d/%3$d files", "%1$d%% · %2$d/%3$d 个文件", "%1$d%% · %2$d/%3$d फ़ाइलें", "%1$d %% · %2$d/%3$d archivos", "%1$d %% · %2$d/%3$d fichiers", "%1$d%% · %2$d/%3$d ملف", "%1$d%% · %2$d/%3$d ফাইল", "%1$d%% · %2$d/%3$d arquivos", "%1$d %% · %2$d/%3$d файлов", "%1$d%% · %2$d/%3$d فائلیں")
add("need_source", "Bitte mindestens eine Quelle auswählen.", "Please select at least one source.", "请至少选择一个来源。", "कृपया कम से कम एक स्रोत चुनें।", "Selecciona al menos un origen.", "Veuillez sélectionner au moins une source.", "يرجى اختيار مصدر واحد على الأقل.", "অনুগ্রহ করে অন্তত একটি উৎস বেছে নিন।", "Selecione pelo menos uma origem.", "Выберите хотя бы один источник.", "براہ کرم کم از کم ایک ماخذ منتخب کریں۔")
add("need_dest", "Bitte mindestens einen Zielordner auswählen.", "Please select at least one destination folder.", "请至少选择一个目标文件夹。", "कृपया कम से कम एक गंतव्य फ़ोल्डर चुनें।", "Selecciona al menos una carpeta de destino.", "Veuillez sélectionner au moins un dossier de destination.", "يرجى اختيار مجلد وجهة واحد على الأقل.", "অনুগ্রহ করে অন্তত একটি গন্তব্য ফোল্ডার বেছে নিন।", "Selecione pelo menos uma pasta de destino.", "Выберите хотя бы одну папку назначения.", "براہ کرم کم از کم ایک منزل فولڈر منتخب کریں۔")
add("running_already", "Es läuft bereits ein Kopiervorgang.", "A copy run is already in progress.", "已有复制任务正在进行。", "एक कॉपी प्रक्रिया पहले से चल रही है।", "Ya hay una copia en curso.", "Une copie est déjà en cours.", "هناك عملية نسخ جارية بالفعل.", "একটি কপি ইতিমধ্যে চলছে।", "Já há uma cópia em andamento.", "Копирование уже выполняется.", "ایک کاپی کا عمل پہلے سے جاری ہے۔")
add("notif_denied", "Ohne Benachrichtigungen ist der Fortschritt im Hintergrund nicht sichtbar. Kopiert wird trotzdem.", "Without notifications, progress is not visible in the background. Copying still works.", "没有通知权限时，后台进度不可见，但复制仍会进行。", "सूचनाओं के बिना बैकग्राउंड में प्रगति नहीं दिखेगी। फिर भी कॉपी होगी।", "Sin notificaciones, el progreso no se ve en segundo plano. La copia funciona igualmente.", "Sans notifications, la progression n’est pas visible en arrière-plan. La copie fonctionne quand même.", "بدون الإشعارات لن يظهر التقدّم في الخلفية. لكن النسخ يستمر.", "নোটিফিকেশন ছাড়া ব্যাকগ্রাউন্ডে অগ্রগতি দেখা যাবে না। তবুও কপি হবে।", "Sem notificações, o progresso não aparece em segundo plano. A cópia funciona mesmo assim.", "Без уведомлений ход работы в фоне не виден. Копирование всё равно выполняется.", "اطلاعات کے بغیر بیک گراؤنڈ میں پیش رفت نظر نہیں آئے گی۔ کاپی پھر بھی ہوگی۔")
add("error_generic", "Fehler: %1$s", "Error: %1$s", "错误：%1$s", "त्रुटि: %1$s", "Error: %1$s", "Erreur : %1$s", "خطأ: %1$s", "ত্রুটি: %1$s", "Erro: %1$s", "Ошибка: %1$s", "خرابی: %1$s")
add("reset_confirm_title", "Eingaben zurücksetzen?", "Reset all inputs?", "重置所有输入？", "सभी इनपुट रीसेट करें?", "¿Restablecer todas las entradas?", "Réinitialiser toutes les saisies ?", "إعادة تعيين كل المدخلات؟", "সব ইনপুট রিসেট করবেন?", "Redefinir todas as entradas?", "Сбросить все введённые данные?", "تمام اندراجات ری سیٹ کریں؟")
add("reset_confirm_msg",
    "Quellen, Ziele, Optionen und die letzte Fortschrittsanzeige werden zurückgesetzt. Sprache und Protokoll-Einstellungen bleiben erhalten.",
    "Sources, destinations, options and the last progress display will be reset. Language and log settings are kept.",
    "来源、目标、选项和上次的进度显示将被重置。语言和日志设置会保留。",
    "स्रोत, गंतव्य, विकल्प और पिछली प्रगति रीसेट हो जाएँगे। भाषा और लॉग सेटिंग्स बनी रहेंगी।",
    "Se restablecerán los orígenes, destinos, opciones y el último progreso mostrado. El idioma y los ajustes del registro se conservan.",
    "Les sources, destinations, options et le dernier affichage de progression seront réinitialisés. La langue et les réglages du journal sont conservés.",
    "ستتم إعادة تعيين المصادر والوجهات والخيارات وآخر عرض للتقدّم. تبقى إعدادات اللغة والسجل كما هي.",
    "উৎস, গন্তব্য, বিকল্প ও শেষ অগ্রগতি রিসেট হবে। ভাষা ও লগ সেটিংস থাকবে।",
    "Origens, destinos, opções e o último progresso exibido serão redefinidos. O idioma e as configurações do registro são mantidos.",
    "Источники, назначения, параметры и последний ход выполнения будут сброшены. Язык и настройки журнала сохранятся.",
    "ماخذ، منزلیں، اختیارات اور آخری پیش رفت ری سیٹ ہو جائیں گی۔ زبان اور لاگ کی ترتیبات برقرار رہیں گی۔")
add("reset_done", "Eingaben zurückgesetzt.", "Inputs reset.", "输入已重置。", "इनपुट रीसेट हो गए।", "Entradas restablecidas.", "Saisies réinitialisées.", "تمت إعادة تعيين المدخلات.", "ইনপুট রিসেট হয়েছে।", "Entradas redefinidas.", "Данные сброшены.", "اندراجات ری سیٹ ہو گئیں۔")
add("exit_confirm_title", "App beenden", "Exit app", "退出应用", "ऐप बंद करें", "Salir de la app", "Quitter l’appli", "إغلاق التطبيق", "অ্যাপ বন্ধ করুন", "Sair do app", "Выйти из приложения", "ایپ بند کریں")
add("exit_confirm_msg",
    "Laufenden Kopiervorgang abbrechen und die App beenden? Bereits vollständig kopierte Dateien bleiben erhalten.",
    "Cancel the running copy and exit the app? Files that were copied completely are kept.",
    "取消正在进行的复制并退出应用？已完整复制的文件会保留。",
    "चल रही कॉपी रद्द करके ऐप बंद करें? पूरी तरह कॉपी हो चुकी फ़ाइलें बनी रहेंगी।",
    "¿Cancelar la copia en curso y salir de la app? Los archivos ya copiados por completo se conservan.",
    "Annuler la copie en cours et quitter l’appli ? Les fichiers entièrement copiés sont conservés.",
    "إلغاء النسخ الجاري وإغلاق التطبيق؟ تبقى الملفات التي نُسخت بالكامل.",
    "চলমান কপি বাতিল করে অ্যাপ বন্ধ করবেন? সম্পূর্ণ কপি হওয়া ফাইলগুলো থাকবে।",
    "Cancelar a cópia em andamento e sair do app? Os arquivos já copiados por completo são mantidos.",
    "Отменить текущее копирование и выйти? Полностью скопированные файлы сохранятся.",
    "جاری کاپی منسوخ کر کے ایپ بند کریں؟ مکمل کاپی شدہ فائلیں محفوظ رہیں گی۔")
add("exit_confirm_yes", "Abbrechen und beenden", "Cancel and exit", "取消并退出", "रद्द करें और बंद करें", "Cancelar y salir", "Annuler et quitter", "إلغاء وإغلاق", "বাতিল করে বন্ধ করুন", "Cancelar e sair", "Отменить и выйти", "منسوخ کریں اور بند کریں")
add("exit_back", "Zurück", "Back", "返回", "वापस", "Volver", "Retour", "رجوع", "ফিরে যান", "Voltar", "Назад", "واپس")
add("exit_wait_title", "App wird beendet", "Closing the app", "正在退出应用", "ऐप बंद हो रहा है", "Cerrando la app", "Fermeture de l’appli", "جارٍ إغلاق التطبيق", "অ্যাপ বন্ধ হচ্ছে", "Fechando o app", "Закрытие приложения", "ایپ بند ہو رہی ہے")
add("exit_wait_msg", "Kopiervorgang wird beendet …", "Stopping the copy run …", "正在停止复制…", "कॉपी प्रक्रिया रोकी जा रही है …", "Deteniendo la copia …", "Arrêt de la copie …", "جارٍ إيقاف النسخ …", "কপি বন্ধ করা হচ্ছে …", "Interrompendo a cópia …", "Остановка копирования …", "کاپی کا عمل روکا جا رہا ہے …")
add("menu_settings", "Einstellungen", "Settings", "设置", "सेटिंग्स", "Ajustes", "Paramètres", "الإعدادات", "সেটিংস", "Configurações", "Настройки", "ترتیبات")
add("menu_logs", "Debug-Protokolle", "Debug logs", "调试日志", "डीबग लॉग", "Registros de depuración", "Journaux de débogage", "سجلات التصحيح", "ডিবাগ লগ", "Registros de depuração", "Журналы отладки", "ڈیبگ لاگز")
add("menu_last_log", "Letztes Protokoll öffnen", "Open latest log", "打开最新日志", "नवीनतम लॉग खोलें", "Abrir el último registro", "Ouvrir le dernier journal", "فتح آخر سجل", "সর্বশেষ লগ খুলুন", "Abrir o último registro", "Открыть последний журнал", "تازہ ترین لاگ کھولیں")
add("menu_reset", "Eingaben zurücksetzen", "Reset inputs", "重置输入", "इनपुट रीसेट करें", "Restablecer entradas", "Réinitialiser les saisies", "إعادة تعيين المدخلات", "ইনপুট রিসেট করুন", "Redefinir entradas", "Сбросить данные", "اندراجات ری سیٹ کریں")
add("menu_about", "Über", "About", "关于", "परिचय", "Acerca de", "À propos", "حول", "সম্পর্কে", "Sobre", "О приложении", "تعارف")
add("about_text",
    "%1$s\n\nKopiert ganze Ordner (inklusive aller Unterordner) und einzelne Dateien in beliebig viele Zielordner – in einem Durchgang und offline.\n\n• Fortschritt mit vergangener Zeit und Restzeit\n• Läuft im Hintergrund weiter\n• Debug-Protokoll (.txt) über das Menü\n• 11 Sprachen\n\nVersion %2$s",
    "%1$s\n\nCopies whole folders (including all subfolders) and individual files into any number of destination folders – in one go and offline.\n\n• Progress with elapsed and remaining time\n• Keeps running in the background\n• Debug log (.txt) via the menu\n• 11 languages\n\nVersion %2$s",
    "%1$s\n\n将整个文件夹（含所有子文件夹）和单个文件一次性复制到任意多个目标文件夹，完全离线。\n\n• 显示已用时间和剩余时间的进度\n• 可在后台继续运行\n• 通过菜单查看调试日志（.txt）\n• 11 种语言\n\n版本 %2$s",
    "%1$s\n\nपूरे फ़ोल्डर (सभी सबफ़ोल्डरों सहित) और अलग-अलग फ़ाइलें एक ही बार में कितने भी गंतव्य फ़ोल्डरों में कॉपी करता है – ऑफ़लाइन।\n\n• बीते और शेष समय के साथ प्रगति\n• बैकग्राउंड में चलता रहता है\n• मेनू से डीबग लॉग (.txt)\n• 11 भाषाएँ\n\nसंस्करण %2$s",
    "%1$s\n\nCopia carpetas enteras (con todas sus subcarpetas) y archivos sueltos en tantas carpetas de destino como quieras, de una sola vez y sin conexión.\n\n• Progreso con tiempo transcurrido y restante\n• Sigue funcionando en segundo plano\n• Registro de depuración (.txt) desde el menú\n• 11 idiomas\n\nVersión %2$s",
    "%1$s\n\nCopie des dossiers entiers (avec tous leurs sous-dossiers) et des fichiers individuels vers autant de dossiers de destination que souhaité – en une seule fois et hors ligne.\n\n• Progression avec temps écoulé et restant\n• Continue en arrière-plan\n• Journal de débogage (.txt) depuis le menu\n• 11 langues\n\nVersion %2$s",
    "%1$s\n\nينسخ مجلدات كاملة (مع كل مجلداتها الفرعية) وملفات منفردة إلى أي عدد من مجلدات الوجهة – دفعة واحدة ودون اتصال.\n\n• تقدّم مع الوقت المنقضي والمتبقي\n• يواصل العمل في الخلفية\n• سجل تصحيح (.txt) من القائمة\n• 11 لغة\n\nالإصدار %2$s",
    "%1$s\n\nপুরো ফোল্ডার (সব সাবফোল্ডারসহ) ও আলাদা ফাইল একবারে যত খুশি গন্তব্য ফোল্ডারে কপি করে – অফলাইনে।\n\n• অতিবাহিত ও বাকি সময়সহ অগ্রগতি\n• ব্যাকগ্রাউন্ডে চলতে থাকে\n• মেনু থেকে ডিবাগ লগ (.txt)\n• ১১টি ভাষা\n\nসংস্করণ %2$s",
    "%1$s\n\nCopia pastas inteiras (com todas as subpastas) e arquivos individuais para quantas pastas de destino quiser – de uma só vez e offline.\n\n• Progresso com tempo decorrido e restante\n• Continua em segundo plano\n• Registro de depuração (.txt) pelo menu\n• 11 idiomas\n\nVersão %2$s",
    "%1$s\n\nКопирует целые папки (со всеми вложенными) и отдельные файлы в любое количество папок назначения – за один раз и без интернета.\n\n• Ход выполнения с прошедшим и оставшимся временем\n• Продолжает работать в фоне\n• Журнал отладки (.txt) через меню\n• 11 языков\n\nВерсия %2$s",
    "%1$s\n\nپورے فولڈرز (تمام ذیلی فولڈرز سمیت) اور الگ الگ فائلیں ایک ہی بار میں جتنے چاہیں منزل فولڈرز میں کاپی کرتا ہے – آف لائن۔\n\n• گزرے اور باقی وقت کے ساتھ پیش رفت\n• بیک گراؤنڈ میں چلتا رہتا ہے\n• مینو سے ڈیبگ لاگ (.txt)\n• 11 زبانیں\n\nورژن %2$s")
add("nav_back", "Zurück", "Back", "返回", "वापस", "Atrás", "Retour", "رجوع", "ফিরে যান", "Voltar", "Назад", "واپس")
add("fb_title_source", "Quellordner markieren", "Tick source folders", "勾选来源文件夹", "स्रोत फ़ोल्डरों पर टिक लगाएँ", "Marcar carpetas de origen", "Cocher les dossiers sources", "تحديد مجلدات المصدر", "উৎস ফোল্ডারে টিক দিন", "Marcar pastas de origem", "Отметить исходные папки", "ماخذ فولڈرز پر نشان لگائیں")
add("fb_title_dest", "Zielordner markieren", "Tick destination folders", "勾选目标文件夹", "गंतव्य फ़ोल्डरों पर टिक लगाएँ", "Marcar carpetas de destino", "Cocher les dossiers de destination", "تحديد مجلدات الوجهة", "গন্তব্য ফোল্ডারে টিক দিন", "Marcar pastas de destino", "Отметить папки назначения", "منزل فولڈرز پر نشان لگائیں")
add("fb_up", "Eine Ebene höher", "One level up", "上一级", "एक स्तर ऊपर", "Subir un nivel", "Niveau supérieur", "مستوى أعلى", "এক ধাপ উপরে", "Subir um nível", "На уровень выше", "ایک درجہ اوپر")
add("fb_all", "Alle hier", "All here", "全选此处", "यहाँ सभी", "Todas aquí", "Tous ici", "الكل هنا", "এখানে সব", "Todas aqui", "Все здесь", "یہاں سب")
add("fb_none", "Keine", "None", "全不选", "कोई नहीं", "Ninguna", "Aucun", "لا شيء", "কোনোটি না", "Nenhuma", "Ничего", "کوئی نہیں")
add("fb_open", "Öffnen", "Open", "打开", "खोलें", "Abrir", "Ouvrir", "فتح", "খুলুন", "Abrir", "Открыть", "کھولیں")
add("fb_apply", "Übernehmen", "Apply", "确定", "लागू करें", "Aplicar", "Valider", "تطبيق", "প্রয়োগ করুন", "Aplicar", "Применить", "لاگو کریں")
add("fb_loading", "Ordner werden geladen …", "Loading folders …", "正在加载文件夹…", "फ़ोल्डर लोड हो रहे हैं …", "Cargando carpetas …", "Chargement des dossiers …", "جارٍ تحميل المجلدات …", "ফোল্ডার লোড হচ্ছে …", "Carregando pastas …", "Загрузка папок …", "فولڈرز لوڈ ہو رہے ہیں …")
add("fb_hint", "Häkchen wählen Ordner aus. „Öffnen“ zeigt Unterordner.", "Ticks select folders. “Open” shows subfolders.", "勾选即可选择文件夹。“打开”显示子文件夹。", "टिक से फ़ोल्डर चुने जाते हैं। “खोलें” सबफ़ोल्डर दिखाता है।", "Las marcas seleccionan carpetas. «Abrir» muestra las subcarpetas.", "Les coches sélectionnent les dossiers. « Ouvrir » affiche les sous-dossiers.", "العلامات تختار المجلدات. «فتح» يعرض المجلدات الفرعية.", "টিক দিলে ফোল্ডার বাছাই হয়। “খুলুন” সাবফোল্ডার দেখায়।", "As marcas selecionam pastas. “Abrir” mostra as subpastas.", "Галочки выбирают папки. «Открыть» показывает вложенные папки.", "نشان فولڈرز منتخب کرتے ہیں۔ ”کھولیں“ ذیلی فولڈرز دکھاتا ہے۔")
add("fb_count", "%1$d Ordner markiert (auch auf anderen Ebenen)", "%1$d folders ticked (on other levels too)", "已勾选 %1$d 个文件夹（含其他层级）", "%1$d फ़ोल्डर चुने गए (अन्य स्तरों पर भी)", "%1$d carpetas marcadas (también en otros niveles)", "%1$d dossiers cochés (y aux autres niveaux)", "تم تحديد %1$d مجلد (في مستويات أخرى أيضًا)", "%1$dটি ফোল্ডার বাছাই হয়েছে (অন্য স্তরেও)", "%1$d pastas marcadas (também em outros níveis)", "Отмечено папок: %1$d (включая другие уровни)", "%1$d فولڈرز منتخب (دوسرے درجوں پر بھی)")
add("fb_this_folder", "Diesen Ordner: %1$s", "This folder: %1$s", "当前文件夹：%1$s", "यह फ़ोल्डर: %1$s", "Esta carpeta: %1$s", "Ce dossier : %1$s", "هذا المجلد: %1$s", "এই ফোল্ডার: %1$s", "Esta pasta: %1$s", "Эта папка: %1$s", "یہ فولڈر: %1$s")
add("fb_no_subfolders", "Keine weiteren Unterordner.", "No further subfolders.", "没有更多子文件夹。", "कोई और सबफ़ोल्डर नहीं।", "No hay más subcarpetas.", "Aucun autre sous-dossier.", "لا توجد مجلدات فرعية أخرى.", "আর কোনো সাবফোল্ডার নেই।", "Não há mais subpastas.", "Других вложенных папок нет.", "مزید کوئی ذیلی فولڈر نہیں۔")
add("fb_added", "%1$d Ordner hinzugefügt", "%1$d folders added", "已添加 %1$d 个文件夹", "%1$d फ़ोल्डर जोड़े गए", "%1$d carpetas añadidas", "%1$d dossiers ajoutés", "تمت إضافة %1$d مجلد", "%1$dটি ফোল্ডার যোগ হয়েছে", "%1$d pastas adicionadas", "Добавлено папок: %1$d", "%1$d فولڈرز شامل ہوئے")
add("fb_error_title", "Ordnerzugriff fehlgeschlagen", "Folder access failed", "文件夹访问失败", "फ़ोल्डर तक पहुँच विफल", "Error al acceder a la carpeta", "Échec de l’accès au dossier", "فشل الوصول إلى المجلد", "ফোল্ডারে প্রবেশ ব্যর্থ", "Falha ao acessar a pasta", "Не удалось открыть папку", "فولڈر تک رسائی ناکام")
add("fb_error_msg", "Der Ordner konnte nicht gelesen werden. Bitte erneut freigeben.\n\n%1$s", "The folder could not be read. Please grant access again.\n\n%1$s", "无法读取该文件夹。请重新授权。\n\n%1$s", "फ़ोल्डर पढ़ा नहीं जा सका। कृपया फिर से अनुमति दें।\n\n%1$s", "No se pudo leer la carpeta. Vuelve a conceder el acceso.\n\n%1$s", "Le dossier n’a pas pu être lu. Veuillez l’autoriser à nouveau.\n\n%1$s", "تعذّرت قراءة المجلد. يرجى منح الإذن مرة أخرى.\n\n%1$s", "ফোল্ডারটি পড়া যায়নি। অনুগ্রহ করে আবার অনুমতি দিন।\n\n%1$s", "Não foi possível ler a pasta. Conceda o acesso novamente.\n\n%1$s", "Не удалось прочитать папку. Предоставьте доступ ещё раз.\n\n%1$s", "فولڈر پڑھا نہیں جا سکا۔ براہ کرم دوبارہ اجازت دیں۔\n\n%1$s")
add("fb_default_name", "Ordner", "Folder", "文件夹", "फ़ोल्डर", "Carpeta", "Dossier", "مجلد", "ফোল্ডার", "Pasta", "Папка", "فولڈر")
add("log_view", "Anzeigen", "View", "查看", "देखें", "Ver", "Afficher", "عرض", "দেখুন", "Ver", "Просмотр", "دیکھیں")
add("log_share", "Teilen", "Share", "分享", "साझा करें", "Compartir", "Partager", "مشاركة", "শেয়ার করুন", "Compartilhar", "Поделиться", "شیئر کریں")
add("log_save", "Speichern unter …", "Save as …", "另存为…", "इस रूप में सहेजें …", "Guardar como …", "Enregistrer sous …", "حفظ باسم …", "এভাবে সেভ করুন …", "Salvar como …", "Сохранить как …", "بطور محفوظ کریں …")
add("log_delete", "Löschen", "Delete", "删除", "हटाएँ", "Eliminar", "Supprimer", "حذف", "মুছুন", "Excluir", "Удалить", "حذف کریں")
add("log_delete_all", "Alle Protokolle löschen", "Delete all logs", "删除所有日志", "सभी लॉग हटाएँ", "Eliminar todos los registros", "Supprimer tous les journaux", "حذف كل السجلات", "সব লগ মুছুন", "Excluir todos os registros", "Удалить все журналы", "تمام لاگز حذف کریں")
add("log_delete_all_confirm", "Alle Protokolle löschen?", "Delete all logs?", "删除所有日志？", "सभी लॉग हटाएँ?", "¿Eliminar todos los registros?", "Supprimer tous les journaux ?", "حذف كل السجلات؟", "সব লগ মুছবেন?", "Excluir todos os registros?", "Удалить все журналы?", "تمام لاگز حذف کریں؟")
add("log_empty",
    "Es sind noch keine Protokolle vorhanden. Protokolliert wird in den ersten 24 Stunden nach der Installation, danach kurz nach jedem App-Start – oder wenn du es in den Einstellungen einschaltest.",
    "There are no logs yet. Logging is active for the first 24 hours after installation, then briefly after every app start – or whenever you switch it on in Settings.",
    "暂无日志。安装后的前 24 小时会记录日志，之后在每次启动应用后短时记录——也可以在设置中开启。",
    "अभी कोई लॉग नहीं है। इंस्टॉल के बाद पहले 24 घंटे लॉग बनता है, फिर हर ऐप-शुरुआत के बाद थोड़ी देर – या जब आप सेटिंग्स में इसे चालू करें।",
    "Todavía no hay registros. Se registra durante las primeras 24 horas tras la instalación y después brevemente tras cada inicio de la app, o cuando lo actives en Ajustes.",
    "Aucun journal pour l’instant. La journalisation est active pendant les 24 premières heures après l’installation, puis brièvement après chaque démarrage – ou quand vous l’activez dans les paramètres.",
    "لا توجد سجلات بعد. يعمل التسجيل في أول 24 ساعة بعد التثبيت، ثم لفترة قصيرة بعد كل تشغيل للتطبيق – أو عند تفعيله من الإعدادات.",
    "এখনও কোনো লগ নেই। ইনস্টলের পর প্রথম ২৪ ঘণ্টা লগ হয়, তারপর প্রতিবার অ্যাপ চালুর পর অল্প সময় – অথবা সেটিংসে চালু করলে।",
    "Ainda não há registros. O registro fica ativo nas primeiras 24 horas após a instalação e depois por pouco tempo após cada abertura do app – ou quando você o ativar nas configurações.",
    "Журналов пока нет. Запись ведётся первые 24 часа после установки, затем недолго после каждого запуска приложения – или когда вы включите её в настройках.",
    "ابھی کوئی لاگ نہیں ہے۔ انسٹال کے بعد پہلے 24 گھنٹے لاگ بنتا ہے، پھر ہر بار ایپ شروع ہونے کے بعد تھوڑی دیر – یا جب آپ ترتیبات میں اسے آن کریں۔")
add("log_saved", "Protokoll gespeichert.", "Log saved.", "日志已保存。", "लॉग सहेजा गया।", "Registro guardado.", "Journal enregistré.", "تم حفظ السجل.", "লগ সেভ হয়েছে।", "Registro salvo.", "Журнал сохранён.", "لاگ محفوظ ہو گیا۔")
add("log_none", "Noch kein Protokoll vorhanden.", "No log available yet.", "暂无日志。", "अभी कोई लॉग उपलब्ध नहीं।", "Aún no hay ningún registro.", "Aucun journal disponible pour l’instant.", "لا يوجد سجل بعد.", "এখনও কোনো লগ নেই।", "Ainda não há registro.", "Журнала пока нет.", "ابھی کوئی لاگ دستیاب نہیں۔")
add("log_truncated", "… (gekürzt – vollständige Datei über „Teilen“ oder „Speichern unter“)", "… (shortened – full file via “Share” or “Save as”)", "…（已截断——完整文件请用“分享”或“另存为”）", "… (छोटा किया गया – पूरी फ़ाइल “साझा करें” या “इस रूप में सहेजें” से)", "… (acortado: archivo completo con «Compartir» o «Guardar como»)", "… (tronqué – fichier complet via « Partager » ou « Enregistrer sous »)", "… (مختصر – الملف الكامل عبر «مشاركة» أو «حفظ باسم»)", "… (সংক্ষিপ্ত – পুরো ফাইল “শেয়ার করুন” বা “এভাবে সেভ করুন” দিয়ে)", "… (encurtado – arquivo completo via “Compartilhar” ou “Salvar como”)", "… (сокращено – полный файл через «Поделиться» или «Сохранить как»)", "… (مختصر – مکمل فائل ”شیئر کریں“ یا ”بطور محفوظ کریں“ سے)")
add("log_read_error", "Protokoll konnte nicht gelesen werden: %1$s", "Log could not be read: %1$s", "无法读取日志：%1$s", "लॉग पढ़ा नहीं जा सका: %1$s", "No se pudo leer el registro: %1$s", "Impossible de lire le journal : %1$s", "تعذّرت قراءة السجل: %1$s", "লগ পড়া যায়নি: %1$s", "Não foi possível ler o registro: %1$s", "Не удалось прочитать журнал: %1$s", "لاگ پڑھا نہیں جا سکا: %1$s")
add("settings_title", "Einstellungen", "Settings", "设置", "सेटिंग्स", "Ajustes", "Paramètres", "الإعدادات", "সেটিংস", "Configurações", "Настройки", "ترتیبات")
add("settings_language", "Sprache der Oberfläche", "App language", "界面语言", "ऐप की भाषा", "Idioma de la app", "Langue de l’appli", "لغة التطبيق", "অ্যাপের ভাষা", "Idioma do app", "Язык интерфейса", "ایپ کی زبان")
add("settings_language_header", "Aktuell: %1$s", "Current: %1$s", "当前：%1$s", "वर्तमान: %1$s", "Actual: %1$s", "Actuelle : %1$s", "الحالية: %1$s", "বর্তমান: %1$s", "Atual: %1$s", "Сейчас: %1$s", "موجودہ: %1$s")
add("settings_language_expand", "Sprachliste aufklappen", "Expand language list", "展开语言列表", "भाषा सूची खोलें", "Desplegar la lista de idiomas", "Déplier la liste des langues", "توسيع قائمة اللغات", "ভাষার তালিকা খুলুন", "Expandir a lista de idiomas", "Развернуть список языков", "زبانوں کی فہرست کھولیں")
add("settings_language_collapse", "Sprachliste einklappen", "Collapse language list", "收起语言列表", "भाषा सूची बंद करें", "Plegar la lista de idiomas", "Replier la liste des langues", "طي قائمة اللغات", "ভাষার তালিকা বন্ধ করুন", "Recolher a lista de idiomas", "Свернуть список языков", "زبانوں کی فہرست بند کریں")
add("settings_log", "Debug-Protokoll", "Debug log", "调试日志", "डीबग लॉग", "Registro de depuración", "Journal de débogage", "سجل التصحيح", "ডিবাগ লগ", "Registro de depuração", "Журнал отладки", "ڈیبگ لاگ")
add("settings_log_rule",
    "Aktiv in den ersten 24 Stunden nach der Erstinstallation, danach nur kurz nach jedem App-Start (Dauer unten einstellbar).",
    "Active for the first 24 hours after installation, then only briefly after each app start (duration adjustable below).",
    "首次安装后的前 24 小时内启用，之后仅在每次启动应用后短时启用（时长可在下方设置）。",
    "पहली बार इंस्टॉल के बाद पहले 24 घंटे सक्रिय, फिर हर ऐप-शुरुआत के बाद थोड़ी देर (अवधि नीचे बदली जा सकती है)।",
    "Activo durante las primeras 24 horas tras la instalación y después solo brevemente tras cada inicio de la app (duración ajustable abajo).",
    "Actif pendant les 24 premières heures après l’installation, puis seulement brièvement après chaque démarrage (durée réglable ci-dessous).",
    "يعمل في أول 24 ساعة بعد التثبيت، ثم لفترة قصيرة فقط بعد كل تشغيل للتطبيق (يمكن ضبط المدة أدناه).",
    "প্রথম ইনস্টলের পর প্রথম ২৪ ঘণ্টা সক্রিয়, তারপর প্রতিবার অ্যাপ চালুর পর অল্প সময় (সময়কাল নিচে বদলানো যায়)।",
    "Ativo nas primeiras 24 horas após a instalação e depois só por pouco tempo após cada abertura do app (duração ajustável abaixo).",
    "Включён первые 24 часа после установки, затем лишь ненадолго после каждого запуска (длительность настраивается ниже).",
    "پہلی بار انسٹال کے بعد پہلے 24 گھنٹے فعال، پھر ہر بار ایپ شروع ہونے کے بعد تھوڑی دیر (دورانیہ نیچے بدلا جا سکتا ہے)۔")
add("settings_log_status_active_until", "Status: aktiv bis %1$s", "Status: active until %1$s", "状态：启用至 %1$s", "स्थिति: %1$s तक सक्रिय", "Estado: activo hasta las %1$s", "État : actif jusqu’à %1$s", "الحالة: فعّال حتى %1$s", "অবস্থা: %1$s পর্যন্ত সক্রিয়", "Status: ativo até %1$s", "Состояние: включён до %1$s", "حالت: %1$s تک فعال")
add("settings_log_status_permanent", "Status: dauerhaft aktiv", "Status: always active", "状态：始终启用", "स्थिति: हमेशा सक्रिय", "Estado: siempre activo", "État : toujours actif", "الحالة: فعّال دائمًا", "অবস্থা: সবসময় সক্রিয়", "Status: sempre ativo", "Состояние: включён постоянно", "حالت: ہمیشہ فعال")
add("settings_log_status_manual", "Status: manuell aktiviert", "Status: switched on manually", "状态：已手动启用", "स्थिति: मैन्युअल रूप से चालू", "Estado: activado manualmente", "État : activé manuellement", "الحالة: مفعّل يدويًا", "অবস্থা: ম্যানুয়ালি চালু", "Status: ativado manualmente", "Состояние: включён вручную", "حالت: دستی طور پر آن")
add("settings_log_status_inactive", "Status: inaktiv", "Status: inactive", "状态：未启用", "स्थिति: निष्क्रिय", "Estado: inactivo", "État : inactif", "الحالة: غير فعّال", "অবস্থা: নিষ্ক্রিয়", "Status: inativo", "Состояние: выключен", "حالت: غیر فعال")
add("settings_log_manual", "Jetzt sofort protokollieren", "Start logging now", "立即开始记录", "अभी लॉग करना शुरू करें", "Registrar ahora mismo", "Journaliser dès maintenant", "بدء التسجيل الآن", "এখনই লগ শুরু করুন", "Registrar agora", "Включить запись сейчас", "ابھی لاگ شروع کریں")
add("settings_log_manual_hint", "Gilt bis zum Beenden der App oder bis zum Ausschalten.", "Stays on until the app is closed or you switch it off.", "保持启用，直到退出应用或手动关闭。", "ऐप बंद होने या इसे बंद करने तक चालू रहता है।", "Sigue activo hasta cerrar la app o desactivarlo.", "Reste actif jusqu’à la fermeture de l’appli ou jusqu’à sa désactivation.", "يبقى مفعّلًا حتى إغلاق التطبيق أو إيقافه.", "অ্যাপ বন্ধ করা বা এটি বন্ধ করা পর্যন্ত চালু থাকে।", "Fica ativo até fechar o app ou desligá-lo.", "Действует до выхода из приложения или до выключения.", "ایپ بند ہونے یا اسے بند کرنے تک آن رہتا ہے۔")
add("settings_log_minutes", "Dauer nach jedem App-Start (Minuten)", "Duration after each app start (minutes)", "每次启动后的时长（分钟）", "हर ऐप-शुरुआत के बाद अवधि (मिनट)", "Duración tras cada inicio (minutos)", "Durée après chaque démarrage (minutes)", "المدة بعد كل تشغيل (بالدقائق)", "প্রতিবার চালুর পর সময়কাল (মিনিট)", "Duração após cada abertura (minutos)", "Длительность после запуска (минуты)", "ہر بار شروع ہونے کے بعد دورانیہ (منٹ)")
add("settings_log_minutes_hint", "1 bis 525600 Minuten (1 Jahr)", "1 to 525600 minutes (1 year)", "1 至 525600 分钟（1 年）", "1 से 525600 मिनट (1 वर्ष)", "De 1 a 525600 minutos (1 año)", "De 1 à 525600 minutes (1 an)", "من 1 إلى 525600 دقيقة (سنة واحدة)", "১ থেকে 525600 মিনিট (১ বছর)", "De 1 a 525600 minutos (1 ano)", "От 1 до 525600 минут (1 год)", "1 سے 525600 منٹ (1 سال)")
add("settings_log_minutes_invalid", "Bitte eine Zahl von 1 bis 525600 eingeben.", "Please enter a number from 1 to 525600.", "请输入 1 至 525600 之间的数字。", "कृपया 1 से 525600 तक की संख्या दर्ज करें।", "Introduce un número del 1 al 525600.", "Veuillez saisir un nombre de 1 à 525600.", "يرجى إدخال رقم من 1 إلى 525600.", "অনুগ্রহ করে 1 থেকে 525600 এর মধ্যে একটি সংখ্যা লিখুন।", "Digite um número de 1 a 525600.", "Введите число от 1 до 525600.", "براہ کرم 1 سے 525600 تک کوئی عدد درج کریں۔")
add("settings_log_permanent", "Dauerhaft protokollieren", "Log permanently", "始终记录", "हमेशा लॉग करें", "Registrar siempre", "Journaliser en permanence", "التسجيل الدائم", "সবসময় লগ করুন", "Registrar sempre", "Вести журнал постоянно", "ہمیشہ لاگ کریں")
add("settings_log_open", "Protokolle anzeigen", "Show logs", "查看日志", "लॉग दिखाएँ", "Ver registros", "Afficher les journaux", "عرض السجلات", "লগ দেখুন", "Ver registros", "Показать журналы", "لاگز دکھائیں")
add("lang_pick_title", "Sprache wählen", "Choose your language", "选择语言", "अपनी भाषा चुनें", "Elige tu idioma", "Choisissez votre langue", "اختر لغتك", "আপনার ভাষা বেছে নিন", "Escolha seu idioma", "Выберите язык", "اپنی زبان منتخب کریں")
add("lang_pick_hint", "Du kannst die Sprache später jederzeit in den Einstellungen ändern.", "You can change the language at any time later in Settings.", "之后可以随时在设置中更改语言。", "आप बाद में कभी भी सेटिंग्स में भाषा बदल सकते हैं।", "Puedes cambiar el idioma más tarde en cualquier momento en Ajustes.", "Vous pourrez changer la langue à tout moment dans les paramètres.", "يمكنك تغيير اللغة لاحقًا في أي وقت من الإعدادات.", "পরে যেকোনো সময় সেটিংসে ভাষা বদলাতে পারবেন।", "Você pode mudar o idioma a qualquer momento nas configurações.", "Язык можно в любой момент изменить в настройках.", "آپ بعد میں کسی بھی وقت ترتیبات میں زبان بدل سکتے ہیں۔")
add("lang_pick_continue", "Weiter", "Continue", "继续", "जारी रखें", "Continuar", "Continuer", "متابعة", "এগিয়ে যান", "Continuar", "Продолжить", "جاری رکھیں")

# String-Array: Verhalten bei Namenskonflikt
CONFLICT = {
    "de": ["Überschreiben", "Überspringen", "Umbenennen (Kopie anlegen)"],
    "en": ["Overwrite", "Skip", "Rename (keep both)"],
    "zh": ["覆盖", "跳过", "重命名（保留两者）"],
    "hi": ["अधिलेखित करें", "छोड़ें", "नाम बदलें (दोनों रखें)"],
    "es": ["Sobrescribir", "Omitir", "Renombrar (conservar ambos)"],
    "fr": ["Écraser", "Ignorer", "Renommer (garder les deux)"],
    "ar": ["استبدال", "تخطي", "إعادة التسمية (الاحتفاظ بالاثنين)"],
    "bn": ["ওভাররাইট করুন", "বাদ দিন", "নাম বদলান (দুটোই রাখুন)"],
    "pt": ["Substituir", "Ignorar", "Renomear (manter ambos)"],
    "ru": ["Перезаписать", "Пропустить", "Переименовать (сохранить оба)"],
    "ur": ["اوور رائٹ کریں", "چھوڑ دیں", "نام بدلیں (دونوں رکھیں)"],
}
