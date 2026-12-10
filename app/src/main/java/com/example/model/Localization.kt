package com.example.model

data class LanguageOption(
    val code: String,
    val flag: String,
    val name: String,
    val nativeName: String
)

object Localization {
    val SUPPORTED_LANGUAGES = listOf(
        LanguageOption("en", "🇺🇸", "English", "English"),
        LanguageOption("es", "🇪🇸", "Spanish", "Español"),
        LanguageOption("fr", "🇫🇷", "French", "Français"),
        LanguageOption("de", "🇩🇪", "German", "Deutsch"),
        LanguageOption("pt", "🇵🇹", "Portuguese", "Português"),
        LanguageOption("vi", "🇻🇳", "Vietnamese", "Tiếng Việt"),
        LanguageOption("zh", "🇨🇳", "Chinese", "中文"),
        LanguageOption("tl", "🇵🇭", "Tagalog", "Tagalog"),
        LanguageOption("pl", "🇵🇱", "Polish", "Polski"),
        LanguageOption("it", "🇮🇹", "Italian", "Italiano"),
        LanguageOption("ja", "🇯🇵", "Japanese", "日本語")
    )

    const val TAGLINE_EN = "One app for every trade. Pick your trade — see the job, not just the number. Free, no signup, works offline — built for the jobsite."
    const val TAGLINE_ES = "Un app para cada oficio. Elige tu oficio — ve el trabajo, no solo el número. Gratis, sin registro, funciona sin señal — hecho para la obra."

    private val TAGLINES = mapOf(
        "es" to TAGLINE_ES,
        "fr" to "Une application pour chaque corps de métier. Choisissez votre métier — voyez le chantier, pas seulement le chiffre. Gratuit, sans inscription, fonctionne hors ligne.",
        "de" to "Eine App für jedes Gewerk. Wählen Sie Ihr Gewerk — sehen Sie die Baustelle, nicht nur die Zahl. Kostenlos, ohne Anmeldung, offline einsatzbereit.",
        "pt" to "Um aplicativo para cada ofício. Escolha seu ofício — veja a obra, não apenas o número. Grátis, sem cadastro, funciona offline.",
        "vi" to "Một ứng dụng cho mọi ngành nghề. Chọn nghề của bạn — xem công trường, không chỉ con số. Miễn phí, không cần đăng ký, hoạt động ngoại tuyến.",
        "zh" to "适用于每个行业的应用程序。选择您的行业——看工地，不只数字。免费，无需注册，离线可用。",
        "tl" to "Isang app para sa bawat propesyon. Piliin ang iyong propesyon — tingnan ang site, hindi lang ang numero. Libre, walang signup, gumagana offline.",
        "pl" to "Jedna aplikacja dla każdego fachowca. Wybierz swój fachu — zobacz budowę, a nie tylko cyfrę. Darmowe, bez rejestracji, działa offline.",
        "it" to "Un'app per ogni mestiere. Scegli il tuo mestiere — vedi il cantiere, non solo il numero. Gratuito, senza registrazione, funziona offline.",
        "ja" to "すべての職種のためのアプリ。職種を選んで、数字だけでなく現場を見よう。無料、登録不要、オフライン対応。"
    )

    fun tagline(langCode: String): String =
        TAGLINES[langCode] ?: TAGLINE_EN

    private val ES_H2 = mapOf(
        "Concrete Slab" to "Losa de Concreto",
        "Concrete Wall / Footing" to "Muro / Zapata de Concreto",
        "Block Wall — CMU & Mortar" to "Muro de Block — CMU y Mortero",
        "Rebar — Slab Grid" to "Varilla — Malla para Losa",
        "Fence Run — Panels or Pickets" to "Cerca — Paneles o Estacas",
        "Mulch, Gravel & Topsoil" to "Mantillo, Grava y Tierra",
        "Sod" to "Césped en Rollo",
        "Paver Patio" to "Patio de Adoquines",
        "Stud Wall" to "Muro de Montantes",
        "Board Feet" to "Pies Tabla",
        "Stair Stringer & Step Layout" to "Escalera — Zancas y Peldaños",
        "Floor Framing — Joists & Subfloor" to "Piso — Viguetas y Contrapiso",
        "Flooring Layout" to "Distribución de Piso",
        "On The 45 — Diagonal Floor Planner ⭐" to "On The 45 — Piso en Diagonal ⭐",
        "Tile" to "Azulejo",
        "Trim — Baseboard & Casing" to "Molduras — Zócalo y Marcos",
        "Paint" to "Pintura",
        "Drywall" to "Tablaroca",
        "Kitchen Cabinets & Countertop" to "Gabinetes y Encimera",
        "Kitchen Backsplash" to "Salpicadero de Cocina",
        "Shower / Tub Surround Tile" to "Azulejo de Ducha / Tina",
        "Bathroom Floor & Vanity Top" to "Piso de Baño y Tocador",
        "Pole Barn Estimator" to "Estimador de Granero",
        "Roofing — Shingles" to "Techo — Tejas",
        "Rafter & Roof Framing" to "Cabios y Estructura de Techo",
        "Wall Sheathing & House Wrap" to "Revestimiento y Membrana",
        "Siding & Soffit" to "Revestimiento Exterior y Sofito",
        "Insulation — Walls & Attic" to "Aislamiento — Muros y Ático",
        "Metal Roofing — Panels" to "Techo de Metal — Paneles",
        "Gutters & Downspouts" to "Canalones y Bajantes",
        "Excavation & Earthwork" to "Excavación y Tierra",
        "Deck Builder" to "Constructor de Terrazas",
        "Driveway — Gravel, Concrete or Asphalt" to "Entrada — Grava, Concreto o Asfalto",
        "Electrical — Service Load Estimate" to "Electricidad — Carga del Servicio",
        "Plumbing — Fixture Units & Pipe Size" to "Plomería — Unidades y Tubería",
        "HVAC — Size Estimate" to "Clima — Tamaño del Equipo",
        "Septic — Tank & Field Size" to "Séptico — Tanque y Campo",
        "Whole-House Budget Estimator" to "Presupuesto de Casa Completa",
        "Quote Check — for Homeowners" to "Revisar Cotización — para Propietarios",
        "Project Basket — the Whole Job, One List" to "Lista del Proyecto — Todo en Una Lista",
        "Your Price Book — Dollar Totals" to "Tus Precios — Totales en Dólares",
        "Mid-Job: What Am I Short?" to "A Mitad del Trabajo: ¿Qué Me Falta?",
        "Blueprint Studio — Pole Building" to "Estudio de Planos — Granero",
        "Blueprint Studio — House" to "Estudio de Planos — Casa",
        "Blueprint Studio — Landscaping" to "Estudio de Planos — Jardinería",
        "Labor & Bid Calculator" to "Calculadora de Mano de Obra y Cotización",
        "Short-Load & Pack Helper" to "Ayuda de Cargas y Paquetes",
        "Permit, Frost & 811 Checklist" to "Lista de Permisos, Helada y 811",
        "Crew QR — Cut Sheet & Blueprint Handoff" to "QR Equipo — Cortes e Instrucciones",
        "Sonotubes, Round Slabs & Arches" to "Cilindros, Losas Redondas y Arcos",
        "Square-Up 3-4-5 & Gable Rake Wall" to "Escuadra 3-4-5 y Muro en Pendiente",
        "Hip, Valley & Jack Rafters" to "Limatesas, Limahoyas y Cabios Cortos",
        "Digital Level, Plumb & Pitch Finder" to "Nivel Digital, Plomo e Inclinación",
        "Tape-Measure Math & Equal Spacer" to "Matemática de Cinta y Espaciador",
        "Jobsite Unit & Metric Converter" to "Conversor Métrico y de Obra",
        "Pocket Trade Cheat Sheets" to "Guía Rápida de Oficios",
        "Inspection & Punch-List Sign-Off" to "Lista de Inspección y Cierre",
        "Receipt & Profit Tracker" to "Recibos y Ganancia por Obra",
        "Laser Transit Grade & Cut/Fill Sheet" to "Nivel Láser — Corte y Relleno",
        "Conduit Offset, Saddle & 90° Stub-Up" to "Doblez de Tubería (Offset, Silla y 90°)",
        "Pre-Cover Photo Proof & Job Log" to "Bitácora Fotográfica de Obra"
    )

    private val ES_SUB = mapOf(
        "Concrete Slab" to "Bolsas o yardas — con la losa dibujada a escala.",
        "Concrete Wall / Footing" to "Un tramo recto — muro de cimentación, zapata o bordillo.",
        "Block Wall — CMU & Mortar" to "Cantidad de blocks, bolsas de mortero y relleno de celdas.",
        "Rebar — Slab Grid" to "Varillas en ambos sentidos, pies totales, piezas de 20 pies y peso.",
        "Fence Run — Panels or Pickets" to "Postes, paneles o estacas, rieles y concreto — dibujado a escala.",
        "Mulch, Gravel & Topsoil" to "Yardas para camas, caminos y relleno.",
        "Sod" to "Rollos o pies cuadrados de césped para el área.",
        "Paver Patio" to "Adoquines, base y arena para tu patio.",
        "Stud Wall" to "Montantes, placas y revestimiento para un muro.",
        "Board Feet" to "Pies tabla para madera en bruto.",
        "Stair Stringer & Step Layout" to "Contrahuellas, huellas y zancas — dibujado y verificado.",
        "Floor Framing — Joists & Subfloor" to "Viguetas con verificación de claro, viga central si hace falta, y hojas de contrapiso.",
        "Flooring Layout" to "Tablones dibujados fila por fila en tu cuarto.",
        "On The 45 — Diagonal Floor Planner ⭐" to "El insignia. Piso en diagonal a 45°, dibujado fila por fila — tablones, cajas y el desperdicio contado con honestidad.",
        "Tile" to "Azulejos, adhesivo y boquilla para pisos y duchas.",
        "Trim — Baseboard & Casing" to "Pies lineales y la mejor mezcla de piezas.",
        "Paint" to "Galones por cuarto, con las capas contadas.",
        "Drywall" to "Hojas, lodo y cinta para el cuarto.",
        "Kitchen Cabinets & Countertop" to "Pies lineales de gabinete y encimera.",
        "Kitchen Backsplash" to "Azulejo para el salpicadero.",
        "Shower / Tub Surround Tile" to "Azulejo para ducha o tina.",
        "Bathroom Floor & Vanity Top" to "Piso y encimera del baño.",
        "Pole Barn Estimator" to "Postes, correas, láminas y tornillos para el granero completo.",
        "Roofing — Shingles" to "Cuadrados, paquetes, membrana, barrera de hielo, cumbrera y borde — techo dibujado con su pendiente.",
        "Rafter & Roof Framing" to "Largo del cabio con cola, cantidad, cumbrera y viguetas — triángulo dibujado exacto.",
        "Wall Sheathing & House Wrap" to "Hojas para los muros exteriores, con gabletes, más rollos de membrana.",
        "Siding & Soffit" to "Cuadrados de revestimiento sin las aberturas, más sofito, fascia y canal J.",
        "Insulation — Walls & Attic" to "Rollos para los muros y bolsas sopladas para el ático.",
        "Metal Roofing — Panels" to "Paneles, largos, molduras y tornillos.",
        "Gutters & Downspouts" to "Pies de canalón, secciones, bajantes, codos y ganchos.",
        "Excavation & Earthwork" to "Volumen de excavación, yardas sueltas y viajes de camión.",
        "Deck Builder" to "Tablones dibujados fila por fila, viguetas, vigas, postes, concreto y barandal.",
        "Driveway — Gravel, Concrete or Asphalt" to "Toneladas o yardas para toda la entrada, dibujada a escala.",
        "Electrical — Service Load Estimate" to "Cálculo de carga nivel planificación: qué tamaño de panel pide la casa.",
        "Plumbing — Fixture Units & Pipe Size" to "Cuenta los muebles y obtén las unidades y tamaños de tubería.",
        "HVAC — Size Estimate" to "Tamaño aproximado de horno y aire por clima y aislamiento.",
        "Septic — Tank & Field Size" to "Galones del tanque y largo del campo por recámaras y suelo.",
        "Whole-House Budget Estimator" to "La casa completa, fase por fase, en dólares.",
        "Quote Check — for Homeowners" to "¿Tienes una cotización? Revisa las cantidades contra las matemáticas.",
        "Project Basket — the Whole Job, One List" to "Junta las listas de cada herramienta en una sola lista para el aserradero.",
        "Your Price Book — Dollar Totals" to "Pon TUS precios y la lista del proyecto suma los dólares sola.",
        "Mid-Job: What Am I Short?" to "La calculadora del segundo viaje: lo que falta, exacto.",
        "Blueprint Studio — Pole Building" to "Diseña el edificio completo: planta, elevaciones, techo y lista de materiales.",
        "Blueprint Studio — House" to "Diseña una casa completa: planta, 4 elevaciones, techo, sitio, cimentación y materiales.",
        "Blueprint Studio — Landscaping" to "El lote completo: casa, entrada, patio, camas y cerca en un plano, con materiales.",
        "Labor & Bid Calculator" to "Convierte una cantidad en horas-hombre, costo de mano de obra y precio de oferta.",
        "Short-Load & Pack Helper" to "La tienda cobra por cómo lo vende, no por cómo lo necesitas. Revisa el pedido antes de llamar.",
        "Permit, Frost & 811 Checklist" to "Antes de excavar o pedir: cimientos bajo la helada, permisos y líneas enterradas.",
        "Crew QR — Cut Sheet & Blueprint Handoff" to "Escanea el QR del encargado para recibir cortes e instrucciones al instante — o genera un QR para tu equipo.",
        "Sonotubes, Round Slabs & Arches" to "Pilotes, patios circulares y radio exacto de arcos — dibujado a escala.",
        "Square-Up 3-4-5 & Gable Rake Wall" to "Diagonal exacta para escuadrar y largo de cada montante inclinado — listo para QR.",
        "Hip, Valley & Jack Rafters" to "Largos de limatesa/limahoya, ángulos y cada cabio corto — dibujado y listo para QR.",
        "Digital Level, Plumb & Pitch Finder" to "Nivel de burbuja en vivo, plomo y lector de pendiente x/12 con Hold y Cero.",
        "Tape-Measure Math & Equal Spacer" to "Suma, resta o divide medidas en pulgadas/fracciones y reparte espacios iguales.",
        "Jobsite Unit & Metric Converter" to "Convierte mm/cm a fracciones de 1/16\", áreas, volúmenes, pendientes y pesos.",
        "Pocket Trade Cheat Sheets" to "Referencia rápida sin señal: cables, brocas, clavos, pendientes de drenaje y mezclas.",
        "Inspection & Punch-List Sign-Off" to "Listas pre-colado, estructura, terraza, instalaciones y entrega final — imprimible con membrete Pro.",
        "Receipt & Profit Tracker" to "Registra recibos, subcontratistas y gastos por obra para ver tu margen de ganancia en vivo.",
        "Laser Transit Grade & Cut/Fill Sheet" to "Anota lecturas de estadal por esquina y obtén corte o relleno exacto en pulgadas y yardas.",
        "Conduit Offset, Saddle & 90° Stub-Up" to "Multiplicadores exactos, encogimiento, sillas de 3 puntos y marcas de doblez listas para QR.",
        "Pre-Cover Photo Proof & Job Log" to "Fotos con fecha antes de colar o cerrar muros — exporta PDF con membrete Pro."
    )

    private val ES_BTN = mapOf(
        "🧺 Add to Basket" to "🧺 Añadir a la Lista",
        "📋 Copy list to text" to "📋 Copiar la Lista",
        "📤 Share this verdict" to "📤 Compartir el Resultado",
        "📋 Copy the question" to "📋 Copiar la Pregunta",
        "📋 Copy the whole list" to "📋 Copiar Toda la Lista",
        "🖨️ Print the whole list" to "🖨️ Imprimir Toda la Lista",
        "Clear basket" to "Vaciar la Lista",
        "📋 GENERATE FULL BLUEPRINT PACKET" to "📋 GENERAR EL PAQUETE DE PLANOS",
        "📋 GENERATE HOUSE BLUEPRINT PACKET" to "📋 GENERAR EL PAQUETE DE LA CASA",
        "📋 GENERATE LANDSCAPING PACKET" to "📋 GENERAR EL PAQUETE DE JARDINERÍA",
        "🖨️ Print this blueprint" to "🖨️ Imprimir este Plano",
        "🧾 Check a contractor’s number" to "🧾 Revisar número del contratista",
        "📲 Send to Crew QR" to "📲 Enviar a QR Equipo",
        "📲 Scan Foreman QR" to "📲 Escanear QR",
        "▸ Show all tools" to "▸ Mostrar todas",
        "▾ Hide all tools" to "▾ Ocultar todas",
        "Pick your trade: " to "Elige tu oficio: ",
        "+ New Job" to "+ Nuevo Trabajo",
        "💼 Build Customer Quote PDF" to "💼 Crear Cotización PDF",
        "+ New Cut Sheet" to "+ Nueva Hoja",
        "📷 Scan Foreman QR" to "📷 Escanear QR"
    )

    private val H2_MAPS = mapOf(
        "es" to ES_H2,
        "fr" to mapOf(
            "Concrete Slab" to "Dalle en Béton",
            "Concrete Wall / Footing" to "Mur / Semelle en Béton",
            "Block Wall — CMU & Mortar" to "Mur en Bloc — Béton & Mortier",
            "Rebar — Slab Grid" to "Ferraillage — Treillis de Dalle",
            "Fence Run — Panels or Pickets" to "Clôture — Panneaux ou Piquets",
            "Mulch, Gravel & Topsoil" to "Paillis, Gravier & Terre",
            "Sod" to "Gazon en Rouleau",
            "Paver Patio" to "Terrasse en Pavés",
            "Stud Wall" to "Cloison en Bois/Métal",
            "Board Feet" to "Pieds-Planches",
            "Stair Stringer & Step Layout" to "Escalier — Limons & Marches",
            "Floor Framing — Joists & Subfloor" to "Plancher — Solives & Sous-plancher",
            "Flooring Layout" to "Plan de Pose de Revêtement",
            "Tile" to "Carrelage",
            "Trim — Baseboard & Casing" to "Moulures — Plinthes & Cadres",
            "Paint" to "Peinture",
            "Drywall" to "Plaques de Plâtre (Placo)",
            "Roofing — Shingles" to "Toiture — Bardeaux",
            "Deck Builder" to "Constructeur de Terrasse",
            "Electrical — Service Load Estimate" to "Électricité — Charge de Service",
            "Plumbing — Fixture Units & Pipe Size" to "Plomberie — Unités & Diamètres",
            "HVAC — Size Estimate" to "Climatisation / Chauffage — Dimension",
            "Whole-House Budget Estimator" to "Estimateur Budgétaire Complet",
            "Crew QR — Cut Sheet & Blueprint Handoff" to "QR Équipe — Coupes & Plans",
            "Digital Level, Plumb & Pitch Finder" to "Niveau Numérique & Pente",
            "Pre-Cover Photo Proof & Job Log" to "Journal Photo de Chantier"
        ),
        "de" to mapOf(
            "Concrete Slab" to "Betonplatte",
            "Concrete Wall / Footing" to "Betonwand / Fundament",
            "Block Wall — CMU & Mortar" to "Mauerwerk — Hohlblock & Mörtel",
            "Rebar — Slab Grid" to "Bewehrung — Plattengitter",
            "Fence Run — Panels or Pickets" to "Zaun — Elemente oder Latten",
            "Mulch, Gravel & Topsoil" to "Mulch, Kies & Mutterboden",
            "Sod" to "Rollrasen",
            "Paver Patio" to "Pflasterterrasse",
            "Stud Wall" to "Ständerwand",
            "Board Feet" to "Fuss-Brett",
            "Stair Stringer & Step Layout" to "Treppe — Wangen & Stufen",
            "Floor Framing — Joists & Subfloor" to "Bodenbalken & Unterboden",
            "Tile" to "Fliesen",
            "Paint" to "Farbe & Anstrich",
            "Drywall" to "Trockenbau",
            "Roofing — Shingles" to "Dacheindeckung",
            "Deck Builder" to "Terrassenbau",
            "Electrical — Service Load Estimate" to "Elektro — Lastberechnung",
            "Plumbing — Fixture Units & Pipe Size" to "Sanitär — Einheiten & Rohre",
            "HVAC — Size Estimate" to "Heizung & Klima — Dimension",
            "Whole-House Budget Estimator" to "Haus-Budgets",
            "Crew QR — Cut Sheet & Blueprint Handoff" to "Team-QR — Zuschnitte & Pläne",
            "Digital Level, Plumb & Pitch Finder" to "Digitale Wasserwaage & Neigung",
            "Pre-Cover Photo Proof & Job Log" to "Bau-Fotoprotokoll"
        ),
        "pt" to mapOf(
            "Concrete Slab" to "Laje de Concreto",
            "Concrete Wall / Footing" to "Muro / Sapata de Concreto",
            "Block Wall — CMU & Mortar" to "Parede de Bloco — CMU & Argamassa",
            "Rebar — Slab Grid" to "Armadura — Malha de Laje",
            "Fence Run — Panels or Pickets" to "Cerca — Painéis ou Estacas",
            "Mulch, Gravel & Topsoil" to "Mulch, Brita & Terra",
            "Sod" to "Grama em Rolo",
            "Paver Patio" to "Pátio de Paver",
            "Stud Wall" to "Parede de Montantes",
            "Board Feet" to "Pés-Tabua",
            "Tile" to "Azulejo",
            "Paint" to "Pintura",
            "Drywall" to "Drywall / Gesso Acartonado",
            "Roofing — Shingles" to "Telhado — Telhas",
            "Deck Builder" to "Construtor de Decks",
            "Electrical — Service Load Estimate" to "Elétrica — Carga",
            "Plumbing — Fixture Units & Pipe Size" to "Hidráulica — Tubos",
            "HVAC — Size Estimate" to "Climatização",
            "Whole-House Budget Estimator" to "Orçamento da Casa",
            "Crew QR — Cut Sheet & Blueprint Handoff" to "QR da Equipe — Cortes",
            "Digital Level, Plumb & Pitch Finder" to "Nível Digital & Inclinação",
            "Pre-Cover Photo Proof & Job Log" to "Registro Fotográfico da Obra"
        )
    )

    private val BTN_MAPS = mapOf(
        "es" to ES_BTN,
        "fr" to mapOf(
            "🧺 Add to Basket" to "🧺 Ajouter au Panier",
            "📋 Copy list to text" to "📋 Copier la Liste",
            "📲 Send to Crew QR" to "📲 Envoyer au QR Équipe",
            "📲 Scan Foreman QR" to "📲 Scanner le QR",
            "+ New Job" to "+ Nouveau Chantier",
            "+ New Cut Sheet" to "+ Nouvelle Coupe",
            "📷 Scan Foreman QR" to "📷 Scanner le QR"
        ),
        "de" to mapOf(
            "🧺 Add to Basket" to "🧺 Zur Liste hinzufügen",
            "📋 Copy list to text" to "📋 Liste kopieren",
            "📲 Send to Crew QR" to "📲 An Team-QR senden",
            "+ New Job" to "+ Neuer Auftrag",
            "+ New Cut Sheet" to "+ Neuer Zuschnitt",
            "📷 Scan Foreman QR" to "📲 QR scannen"
        ),
        "pt" to mapOf(
            "🧺 Add to Basket" to "🧺 Adicionar à Lista",
            "📋 Copy list to text" to "📋 Copiar Lista",
            "📲 Send to Crew QR" to "📲 Enviar para QR da Equipe",
            "+ New Job" to "+ Novo Trabalho",
            "+ New Cut Sheet" to "+ Novo Corte",
            "📷 Scan Foreman QR" to "📷 Escanear QR"
        )
    )

    // Overloaded methods supporting both Boolean (isSpanish) and String (langCode) for 100% backward compatibility
    fun toolTitle(tool: ToolId, isSpanish: Boolean): String =
        if (isSpanish) ES_H2[tool.titleEn] ?: tool.titleEn else tool.titleEn

    fun toolTitle(tool: ToolId, langCode: String): String {
        if (langCode == "en") return tool.titleEn
        return H2_MAPS[langCode]?.get(tool.titleEn) ?: tool.titleEn
    }

    fun toolSub(tool: ToolId, isSpanish: Boolean): String =
        if (isSpanish) ES_SUB[tool.titleEn] ?: tool.subEn else tool.subEn

    fun toolSub(tool: ToolId, langCode: String): String = tool.subEn

    fun btn(labelEn: String, isSpanish: Boolean): String =
        if (isSpanish) ES_BTN[labelEn] ?: labelEn else labelEn

    fun btn(labelEn: String, langCode: String): String {
        if (langCode == "en") return labelEn
        return BTN_MAPS[langCode]?.get(labelEn) ?: labelEn
    }
}
