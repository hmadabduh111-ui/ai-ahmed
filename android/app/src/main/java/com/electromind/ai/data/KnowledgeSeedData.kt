package com.electromind.ai.data

object KnowledgeSeedData {
    val articles: List<KnowledgeArticle> = listOf(
        // 1. PASSIVE COMPONENTS
        KnowledgeArticle(
            slug = "resistors-overview",
            category = KbCategory.PASSIVE,
            titleEn = "Resistors: Function, Color Codes & Testing",
            titleAr = "المقاومات: الوظيفة، الألوان، وطريقة الفحص",
            summaryEn = "Resistors limit current, divide voltage, and set bias points. Measured in Ohms (Ω) and rated by power dissipation (W).",
            summaryAr = "تحد المقاومات من التيار وتقسم الجهد وتضبط نقاط التشغيل. تُقاس بالأوم (Ω) ولها قدرة تحمل بالواط (W).",
            detailsEn = "Common types include carbon-film, metal-film (1% tolerance), wirewound (high power), and SMD chip resistors (e.g., 103 = 10 × 10^3 = 10 kΩ, 4R7 = 4.7 Ω). Exceeding rated wattage causes overheating, discoloration, or open-circuit failure.",
            detailsAr = "تشمل الأنواع الشائعة: الكربونية، الفيلم المعدني (دقة 1%)، السلكية للقدرات العالية، ومقاومات SMD السطحية (مثل 103 تعني 10 كيلو أوم و4R7 تعني 4.7 أوم). تجاوز قدرة التحمل يؤدي إلى سخونة وتغير اللون أو احتراق المقاومة وانقطاعها.",
            diagnosticsEn = "Test out-of-circuit or with power disconnected using the Ω range. An open resistor reads OL; a burned/discolored resistor often indicates excessive downstream current or a shorted semiconductor.",
            diagnosticsAr = "تُفحص بفصل الطاقة (ويفضل رفع أحد طرفيها من الدائرة). قراءة OL تعني تلفاً بالانقطاع، أما تغير اللون أو التفحم فيرجّح وجود سحب تيار زائد أو شورت في مرحلة تالية.",
            keywords = "resistor مقاومة ohms أوم smd color code ألوان 103 4r7 burned open"
        ),
        KnowledgeArticle(
            slug = "capacitors-electrolytic-ceramic",
            category = KbCategory.PASSIVE,
            titleEn = "Capacitors: Electrolytic, Ceramic & ESR Faults",
            titleAr = "المكثفات: الكيميائية والسيراميكية وأعطال ESR",
            summaryEn = "Capacitors store energy in an electric field, smooth DC rails, decouple noise, and block DC while passing AC.",
            summaryAr = "تخزن المكثفات الطاقة في مجال كهربائي وتنعم جهد التيار المستمر وترشح الضوضاء وتمنع مرور DC.",
            detailsEn = "Electrolytic capacitors are polarized and degrade with heat over time (drying electrolyte raises Equivalent Series Resistance - ESR). Multilayer ceramic capacitors (MLCCs) are non-polarized and commonly short-circuit if flexed or over-volted.",
            detailsAr = "المكثفات الكيميائية مستقطبة وتضعف مع الحرارة والزمن حيث ترتفع مقاومتها الداخلية المكافئة (ESR). أما المكثفات السيراميكية MLCC فغير مستقطبة وقد تصاب بقصر (Short) عند الصدمة أو الجهد الزائد.",
            diagnosticsEn = "Visual signs: bulging/leaking top vent on electrolytics. Multimeter check: discharge safely first! Continuity beep across a ceramic capacitor in-circuit often points to a shorted MLCC or shorted IC on the same rail.",
            diagnosticsAr = "علامات التلف الظاهرة: انتفاخ أو تسريب أعلى المكثف الكيميائي. تأكد من تفريغ المكثف بأمان قبل الفحص. وجود صفارة قصر على مكثف سيراميكي قد يعني تلفه أو وجود قصر في IC على نفس خط التغذية.",
            keywords = "capacitor مكثف electrolytic كيميائي ceramic سيراميك esr bulging منتفخ short"
        ),
        KnowledgeArticle(
            slug = "inductors-chokes-coils",
            category = KbCategory.PASSIVE,
            titleEn = "Inductors & Ferrite Chokes in Power Circuits",
            titleAr = "الملفات والخوانق المغناطيسية في دوائر القدرة",
            summaryEn = "Inductors store energy in a magnetic field, oppose sudden current changes, and form buck/boost power stages.",
            summaryAr = "تخزن الملفات الطاقة في مجال مغناطيسي وتقاوم التغير المفاجئ في التيار وتُستخدم في محولات Buck/Boost.",
            detailsEn = "Measured in Henries (µH, mH). A healthy power inductor has very low DC resistance (typically < 1 Ω). Ferrite beads suppress high-frequency EMI on signal and power lines.",
            detailsAr = "تُقاس بالهنري (µH وmH). يتميز ملف القدرة السليم بمقاومة DC منخفضة جداً (عادة أقل من 1 أوم). وتستخدم خرزات الفيريت لتقليل التداخل الكهرومغناطيسي عالي التردد.",
            diagnosticsEn = "An inductor normally beeps in continuity mode (low Ω). An OL reading indicates a broken winding or cracked ferrite pad. High resistance across a ferrite bead means it fused open due to an over-current fault.",
            diagnosticsAr = "الملف السليم يعطي استمرارية ومقاومة منخفضة جداً. قراءة OL تعني انقطاع السلك أو كسر اللحام. تلف خرزة الفيريت بالانقطاع يحدث غالباً بسبب تيار زائد.",
            keywords = "inductor coil ملف خنق choke ferrite buck boost continuity"
        ),

        // 2. SEMICONDUCTORS
        KnowledgeArticle(
            slug = "diodes-rectifier-schottky-zener",
            category = KbCategory.SEMICONDUCTORS,
            titleEn = "Diodes: Standard, Schottky & Zener Testing",
            titleAr = "الدايودات: العادي، شوتكي، وزينر وطريقة الفحص",
            summaryEn = "Diodes conduct current primarily in one direction. Schottky diodes have low forward drop (~0.2-0.35V); Zeners regulate voltage in reverse breakdown.",
            summaryAr = "يمرر الدايود التيار في اتجاه واحد غالباً. دايود شوتكي له هبوط جهد منخفض (~0.2-0.35V)، وزينر يُستخدم لتثبيت الجهد عكسياً.",
            detailsEn = "Silicon rectifiers (e.g., 1N4007) drop ~0.6–0.7V forward. Schottky diodes (e.g., SS34) are used in switching converters for speed and lower loss. Zener diodes clamp voltage to a rated breakdown voltage when reverse-biased through a limiting resistor.",
            detailsAr = "دايود السيليكون العادي يستهلك نحو 0.6–0.7 فولت في الانحياز الأمامي. دايود شوتكي سريع وذو هبوط جهد منخفض لدوائر التقطيع، بينما يثبت الزينر الجهد عند قيمة معينة في الانحياز العكسي.",
            diagnosticsEn = "Use Multimeter Diode Mode (power OFF): Forward-biased reads ~0.45–0.75V (silicon) or ~0.15–0.35V (Schottky); reverse-biased reads OL out-of-circuit. Reading ~0.00V in both directions indicates a shorted diode.",
            diagnosticsAr = "في وضع الدايود بالملتيميتر (مع فصل الطاقة): الاتجاه الأمامي يعطي 0.45–0.75V للسيليكون أو 0.15–0.35V لشوتكي، والاتجاه العكسي يعطي OL خارج الدائرة. قراءة 0.00V في الاتجاهين تعني قصر الدايود.",
            keywords = "diode دايود schottky شوتكي zener زينر 1n4007 ss34 diode mode"
        ),
        KnowledgeArticle(
            slug = "bjt-transistors-npn-pnp",
            category = KbCategory.SEMICONDUCTORS,
            titleEn = "BJT Transistors (NPN / PNP): Operation & Checks",
            titleAr = "الترانزستورات ثنائية القطبية (NPN / PNP)",
            summaryEn = "Bipolar Junction Transistors amplify current or act as low/medium-power electronic switches via Base-Emitter current.",
            summaryAr = "تعمل الترانزستورات ثنائية القطبية كمكبر للتيار أو كمفتاح إلكتروني عبر تيار القاعدة والمشع.",
            detailsEn = "NPN turns on when Base is ~0.7V higher than Emitter; PNP conducts when Base is ~0.7V lower than Emitter. Pins: Base (B), Collector (C), Emitter (E) — always confirm pinout from the datasheet.",
            detailsAr = "يعمل NPN عندما يكون جهد القاعدة أعلى من المشع بنحو 0.7V، ويعمل PNP عندما يكون أقل بنحو 0.7V. الأطراف هي القاعدة (B) والمجمع (C) والمشع (E) ويجب التأكد من ترتيبها من الداتاشيت.",
            diagnosticsEn = "In Diode Mode out-of-circuit, B-E and B-C behave like two diodes sharing the Base (~0.6-0.7V). C-E should read OL in both directions when unpowered. Shorted C-E is a common failure.",
            diagnosticsAr = "بوضع الدايود خارج الدائرة، يتصرف مسارا B-E وB-C كدايودين مشتركين في القاعدة (~0.6–0.7V)، بينما يجب أن تكون القراءة بين C وE هي OL في الاتجاهين.",
            keywords = "transistor ترانزستور bjt npn pnp base collector emitter"
        ),
        KnowledgeArticle(
            slug = "mosfet-testing-switching",
            category = KbCategory.SEMICONDUCTORS,
            titleEn = "MOSFETs: N-Channel / P-Channel & Safe Multimeter Test",
            titleAr = "الموسفت (MOSFET): مبدأ العمل وفحصه بأمان",
            summaryEn = "Voltage-controlled power switches with very low Rds(on), widely used in DC-DC converters, motor drivers, and battery protection.",
            summaryAr = "مفاتيح قدرة تعمل بالجهد ولها مقاومة توصيل منخفضة جداً، شائعة في محولات الجهد وحماية البطاريات.",
            detailsEn = "Pins: Gate (G), Drain (D), Source (S). An internal body diode exists between Source and Drain (S->D on N-channel). Gate oxide is sensitive to ESD and excessive Vgs (typically max ±20V).",
            detailsAr = "الأطراف: البوابة (G)، المصرف (D)، المنبع (S). يوجد دايود داخلي بين المنبع والمصرف. طبقة البوابة حساسة للشحنات الساكنة ESD وتجاوز جهد Vgs المسموح.",
            diagnosticsEn = "With power OFF and MOSFET removed: Gate must NOT be shorted to Drain or Source (OL). Body diode from S to D (N-ch) reads ~0.45–0.6V in diode mode, OL in reverse (after discharging Gate by touching G-S together).",
            diagnosticsAr = "مع فصل الطاقة وإخراج القطعة: يجب ألا يوجد قصر بين البوابة G وأي طرف آخر. الدايو الداخلي بين S وD يعطي ~0.5V في اتجاه وOL في الاتجاه المعاكس بعد تفريغ البوابة بملامسة G مع S.",
            keywords = "mosfet موسفت gate drain source body diode rds switching"
        ),

        // 3. INTEGRATED CIRCUITS
        KnowledgeArticle(
            slug = "voltage-regulators-ldo-buck",
            category = KbCategory.ICS,
            titleEn = "Voltage Regulators: Linear (LDO / 78xx) vs Buck Converters",
            titleAr = "منظمات الجهد: الخطية (LDO / 78xx) ومخفضات الجهد Buck",
            summaryEn = "Linear regulators burn excess voltage as heat; Buck converters switch an inductor at high frequency for 80–95% efficiency.",
            summaryAr = "المنظم الخطي يبدد فرق الجهد كحرارة، بينما محول Buck يقطع الجهد عبر ملف ليحقق كفاءة 80–95%.",
            detailsEn = "Example: dropping 12V to 5V at 1A wastes (12-5)*1 = 7W in an LM7805 (needs large heatsink), whereas a Buck IC loses < 0.7W. LDOs (like AMS1117-3.3) require a low dropout voltage (~1.1V) and proper output capacitors to prevent oscillation.",
            detailsAr = "مثلاً خفض 12V إلى 5V بتيار 1A يبدد 7 واط حرارة في LM7805، بينما في Buck تكون الخسارة أقل من 0.7 واط. المنظمات مثل AMS1117-3.3 تحتاج مكثفات خرج مناسبة لمنع التذبذب.",
            diagnosticsEn = "Check Input Vin, Enable (EN), Output Vout, and Ground continuity. If Vin is normal and EN is high, yet Vout is 0V and the IC gets hot immediately, suspect a downstream short on Vout rather than assuming the IC failed first.",
            diagnosticsAr = "افحص جهد الدخل Vin وإشارة التفعيل EN والخرج Vout. إذا كان Vin سليماً ولكن Vout=0V والـ IC يسخن فوراً، فغالباً يوجد قصر (Short) على خط الخرج وليس شرطاً أن يكون المنظم هو السبب الأول.",
            keywords = "ic regulator منظم جهد 7805 ams1117 ldo buck boost dc-dc"
        ),
        KnowledgeArticle(
            slug = "opamps-comparators-555",
            category = KbCategory.ICS,
            titleEn = "Op-Amps, Comparators & Timer ICs (LM358, LM393, NE555)",
            titleAr = "مكبرات العمليات والمقارنات ومؤقت 555",
            summaryEn = "Analog building blocks for sensor amplification, voltage monitoring, threshold switching, and PWM/oscillator generation.",
            summaryAr = "دوائر تماثلية أساسية لتكبير إشارات الحساسات، مراقبة الجهد، المقارنة، وتوليد النبضات والمؤقتات.",
            detailsEn = "LM358 is a dual op-amp; LM393 is an open-collector dual comparator (requires a pull-up resistor on output!). NE555 creates stable delays or astable square waves using external R and C timing components.",
            detailsAr = "LM358 مكبر عمليات مزدوج، وLM393 مقارن مخرج مفتوح المجمع (يحتاج مقاومة سحب للأعلى Pull-up في الخرج). مؤقت NE555 يولد نبضات أو تأخيراً زمنياً عبر مقاومة ومكثف.",
            diagnosticsEn = "Verify VCC and GND pins first, then check non-inverting (+) vs inverting (-) input voltages. Remember an open-collector comparator cannot pull high without an external pull-up resistor.",
            diagnosticsAr = "افحص تغذية VCC والأرضي أولاً، ثم قس الجهد على المدخلين (+) و(-). تذكّر أن المقارن ذو المخرج المفتوح لن يعطي جهداً عالياً إذا تلفَت مقاومة الـ Pull-up.",
            keywords = "ic opamp comparator 555 lm358 lm393 ne555 pull-up"
        ),

        // 4. BATTERIES & CHARGING
        KnowledgeArticle(
            slug = "lithium-ion-battery-bms",
            category = KbCategory.POWER_BATTERY,
            titleEn = "Li-Ion / LiPo Batteries & BMS Protection Circuits",
            titleAr = "بطاريات الليثيوم أيون ودوائر الحماية BMS",
            summaryEn = "Single-cell Li-Ion nominal voltage is 3.6–3.7V, full charge is 4.20V, and safe cutoff is ~2.8–3.0V.",
            summaryAr = "الجهد الاسمي لخلية الليثيوم 3.6–3.7V، والامتلاء 4.20V، وحد التفريغ الآمن 2.8–3.0V.",
            detailsEn = "Never exceed 4.25V per cell or charge below 0°C. A Battery Management System (BMS) uses dual back-to-back MOSFETs (DW01A + 8205A in 1S cells) to disconnect on over-charge, over-discharge, or over-current.",
            detailsAr = "لا تتجاوز 4.25V للخلية ولا تشحنها تحت الصفر المئوي. تعتمد دائرة BMS في الخلايا المفردة غالباً على متحكم حماية مع ترانزستورات موسفت مزدوجة لفصل الشحن أو التفريغ عند الخطر.",
            diagnosticsEn = "If battery pack output reads 0.0V at B+/B- terminals, measure directly on the raw cell tabs: if cell is < 2.5V, the BMS latched in protection mode. Swollen, punctured, or hot cells are a fire hazard—replace safely.",
            diagnosticsAr = "إذا قرأ خرج البطارية 0.0V عند أطراف BMS، قس الخلية نفسها مباشرة: إذا كانت أقل من 2.5V فالدائرة دخلت وضع الحماية. البطارية المنتفخة أو الساخنة تشكل خطر حريق ويجب استبدالها.",
            keywords = "battery بطارية lithium ليثيوم 18650 bms dw01a 4.2v charging شحن"
        ),
        KnowledgeArticle(
            slug = "usb-charging-tp4056-pd",
            category = KbCategory.POWER_BATTERY,
            titleEn = "USB Charging Circuits (TP4056 & USB-C CC Lines)",
            titleAr = "دوائر شحن USB (شريحة TP4056 وخطوط USB-C CC)",
            summaryEn = "Charging ICs regulate constant-current/constant-voltage (CC/CV) profiles; USB-C requires 5.1kΩ CC resistors for 5V negotiation.",
            summaryAr = "تنظم شرائح الشحن مرحلة التيار الثابت والجهد الثابت CC/CV، ويتطلب منفذ USB-C مقاومات 5.1kΩ على خطي CC لتفعيل 5V.",
            detailsEn = "TP4056 sets charge current via the PROG resistor (1.2kΩ ≈ 1A). In USB-C devices, missing or damaged 5.1kΩ pull-down resistors on CC1/CC2 cause smart USB-C chargers to output 0V instead of 5V.",
            detailsAr = "في TP4056 يتحدد تيار الشحن بمقاومة PROG (مثلاً 1.2kΩ تعطي قرابة 1A). في منافذ USB-C، تلف مقاومات 5.1kΩ على خطوط CC يجعل الشواحن الذكية لا تُخرج 5 فولت.",
            diagnosticsEn = "Verify VBUS (5V) at port and after input protection diode/fuse. If charger voltage drops under load (e.g., 5V -> 2.1V), suspect a weak adapter, damaged cable, high-resistance port pins, or a partial short on VBUS.",
            diagnosticsAr = "افحص وصول 5V بعد منفذ الشحن وفيوز الحماية. إذا هبط الجهد عند التوصيل (مثلاً من 5V إلى 2.1V) فقد يكون السبب شاحناً ضعيفاً أو كابلاً تالفاً أو مقاومة تلامس أو سحب تيار زائد.",
            keywords = "usb charging شاحن tp4056 type-c cc1 cc2 vbus 5v drop"
        ),

        // 5. FUNDAMENTALS
        KnowledgeArticle(
            slug = "ohms-law-power-basics",
            category = KbCategory.FUNDAMENTALS,
            titleEn = "Voltage, Current, Resistance & Power Fundamentals",
            titleAr = "أساسيات الجهد والتيار والمقاومة والقدرة",
            summaryEn = "V = I × R and P = V × I form the foundation of circuit analysis and component sizing.",
            summaryAr = "قانون أوم V = I × R والقدرة P = V × I هما أساس تحليل الدوائر واختيار المكونات.",
            detailsEn = "Voltage (V) is electrical potential difference; Current (I, Amperes) is charge flow rate; Resistance (R, Ohms) opposes flow; Power (P, Watts) is energy converted per second (often heat in resistive parts).",
            detailsAr = "الجهد (V) هو فرق الجهد الكهربائي، والتيار (I بالأمبير) هو معدل تدفق الشحنة، والمقاومة (R بالأوم) تعيق التدفق، والقدرة (P بالواط) تمثل الطاقة المستهلكة أو المبددة كحرارة في الثانية.",
            diagnosticsEn = "Always check both voltage AND current/resistance context: a rail having 5V with zero load might collapse when current is drawn if an upstream series resistor or trace is corroded.",
            diagnosticsAr = "لا تعتمد على قراءة الجهد بدون حمل فقط؛ فقد يظهر 5V بدون حمل ثم ينهار عند السحب إذا كان هناك تآكل أو مقاومة عالية في المسار.",
            keywords = "voltage current resistance power basics جهد تيار مقاومة قدرة أوم"
        ),
        KnowledgeArticle(
            slug = "ac-vs-dc-grounding",
            category = KbCategory.FUNDAMENTALS,
            titleEn = "AC vs DC, Ground Reference & Safety Isolation",
            titleAr = "التيار المتردد AC والمستمر DC والمرجع الأرضي والعزل",
            summaryEn = "DC maintains constant polarity; AC reverses periodically. Safe diagnostics require knowing isolated vs non-isolated stages.",
            summaryAr = "التيار المستمر ثابت القطبية بينما المتردد يعكس اتجاهه دورياً. التشخيص الآمن يتطلب التمييز بين المناطق المعزولة وغير المعزولة.",
            detailsEn = "In switch-mode power supplies (SMPS), the primary side connects to rectified mains (~310–340V DC on the bulk capacitor!) and is lethal. Only the secondary side after the isolation transformer and optocoupler is low-voltage isolated DC.",
            detailsAr = "في مزودات الطاقة SMPS، يتصل الجانب الابتدائي بكهرباء الشبكة (ويصل الجهد على المكثف الكبير إلى ~310–340V DC) وهو خطير جداً. الجانب الثانوي بعد المحول والفوتوكوبلر هو المنخفض الجهد والمعزول.",
            diagnosticsEn = "Safety rule: Beginners and uncertified users should never probe live primary-side mains circuits. Focus measurements on disconnected continuity checks or isolated low-voltage DC outputs.",
            diagnosticsAr = "قاعدة سلامة: لا تفحص الجانب الابتدائي المتصل بكهرباء المنازل وهو موصول بالتيار دون تأهيل ومعدات عزل. اقتصر على فحص الدوائر المنفصلة أو خرج الجهد المنخفض المعزول.",
            keywords = "ac dc ground isolation smps primary secondary safety عزل أرضي"
        ),

        // 6. COMMON FAULTS
        KnowledgeArticle(
            slug = "short-circuit-diagnosis",
            category = KbCategory.FAULTS,
            titleEn = "Diagnosing Short Circuits on Low-Voltage DC Rails",
            titleAr = "تشخيص القصر (Short Circuit) على خطوط الجهد المنخفض DC",
            summaryEn = "A low-resistance path to ground prevents rails from rising and trips power-supply overcurrent protection.",
            summaryAr = "وجود مسار منخفض المقاومة إلى الأرضي يمنع ارتفاع الجهد ويفعّل حماية التيار الزائد.",
            detailsEn = "Typical culprits on 3.3V/5V/12V rails are shorted ceramic MLCC capacitors, TVS protection diodes, switching MOSFETs, or damaged ICs. Note: CPU/GPU core rails naturally have low resistance (a few ohms), which is NOT always a short!",
            detailsAr = "الأسباب الأكثر احتمالاً على خطوط 3.3V/5V/12V هي مكثفات سيراميكية تالفة أو دايودات حماية TVS أو موسفتات أو ICs. تنبيه مهم: خطوط تغذية المعالجات تكون مقاومتها طبيعياً منخفضة (عدة أوم) ولا تُعد قصراً تلقائياً.",
            diagnosticsEn = "With power OFF, measure resistance to GND. Compare against normal rail impedance. Inspect visually for cracked MLCCs, warm areas under low current-limited bench supply (e.g., 1V, 0.5A max), or remove suspected parallel parts.",
            diagnosticsAr = "مع فصل الطاقة، قس المقاومة مع الأرضي وقارنها بالقيم المنطقية للخط. افحص المكثفات السيراميكية بصرياً بحثاً عن تشققات أو سخونة موضعية عند حقن جهد منخفض ومحدود التيار.",
            keywords = "short circuit قصر شورت gnd rail mlcc tvs diagnosis"
        ),
        KnowledgeArticle(
            slug = "voltage-drop-under-load",
            category = KbCategory.FAULTS,
            titleEn = "Voltage Collapsing Under Load (Brownout / Pulsing Rail)",
            titleAr = "انهيار الجهد عند التحميل أو تذبذب خط التغذية",
            summaryEn = "Healthy voltage at no-load that drops or pulses when loaded points to weak input supply, dried capacitors, or hiccup protection.",
            summaryAr = "ثبات الجهد بدون حمل ثم هبوطه أو تقطعه عند التحميل يشير غالباً إلى ضعف المصدر أو جفاف المكثفات أو تفعيل الحماية المتكرر.",
            detailsEn = "Switching supplies enter 'hiccup mode' when overloaded or when the auxiliary VCC startup capacitor has high ESR, causing the PWM controller to reset repeatedly.",
            detailsAr = "تدخل مزودات الطاقة في وضع التقطيع المتكرر (Hiccup) عند زيادة الحمل أو عند تلف مكثف تغذية شريحة التقطيع (Startup Cap) مما يسبب إعادة إقلاع مستمرة.",
            diagnosticsEn = "Confirmed vs probable: Confirmed if rail drops from e.g. 5.0V to 2.1V under load. Probabilities: (1) High-resistance cable/connector, (2) Aged electrolytic capacitor with high ESR, (3) Partial short downstream triggering current limit.",
            diagnosticsAr = "المعلومة المؤكدة هي هبوط الجهد عند التحميل. الاحتمالات: (1) مقاومة عالية في الكابل أو المقبس، (2) مكثف كيميائي ضعيف عالي ESR، (3) حمل زائد أو قصر جزئي في المرحلة التالية.",
            keywords = "voltage drop brownout pulsing hiccup load هبوط جهد تحميل تذبذب"
        ),
        KnowledgeArticle(
            slug = "cold-solder-thermal-faults",
            category = KbCategory.FAULTS,
            titleEn = "Cold Solder Joints, Cracked Pads & Intermittent Faults",
            titleAr = "اللحام البارد والتشققات والأعطال المتقطعة",
            summaryEn = "Devices that work when pressed, flexed, or cool—then fail when warm—often suffer from fractured solder joints.",
            summaryAr = "الأجهزة التي تعمل بالضغط عليها أو وهي باردة ثم تفصل عند السخونة تعاني غالباً من لحام بارد أو تشقق مسار.",
            detailsEn = "Heavy components (USB jacks, power inductors, relays, transformers, TO-220 regulators) experience mechanical and thermal stress that creates microscopic ring cracks around pins.",
            detailsAr = "المكونات الثقيلة أو المعرضة للحركة والحرارة (مقابس الشحن، الملفات، المرحلات، منظمات TO-220) تتعرض لإجهاد يسبب شروخاً حلقية دقيقة في اللحام.",
            diagnosticsEn = "Inspect under magnification for dull, grainy, or ringed solder joints. Gently check continuity from component pin directly to the PCB pad/trace (not just on the solder blob).",
            diagnosticsAr = "افحص بالعدسة المكبرة بحثاً عن لحام باهت أو مشروخ حول الأرجل، وتأكد من الاستمرارية بين رجل القطعة نفسها ومسار البورد وليس فقط نقطة اللحام.",
            keywords = "solder cold joint intermittent cracked pad لحام بارد متقطع"
        ),

        // 7. MEASUREMENT INTERPRETATION
        KnowledgeArticle(
            slug = "multimeter-reading-interpretation",
            category = KbCategory.MEASUREMENTS,
            titleEn = "Interpreting Multimeter Readings: 0.00V, OL, Floating & Beep",
            titleAr = "تفسير قراءات الملتيميتر: 0.00V وOL والقراءات العائمة",
            summaryEn = "Understanding what 0.00V, OL (Over Limit), fluctuating millivolts, and continuity beeps actually mean prevents misdiagnosis.",
            summaryAr = "فهم دلالة 0.00V وOL والقيم العائمة وصوت الجرس يمنع استنتاج أعطال خاطئة.",
            detailsEn = "OL in resistance mode means resistance exceeds meter range (open circuit), NOT necessarily broken if measuring an unpowered open switch or reverse diode. Continuity beep usually triggers below ~30–50 Ω—so a beep does NOT guarantee 0 Ω dead short (e.g., 15 Ω coil or 10 Ω heater will beep!).",
            detailsAr = "قراءة OL تعني مقاومة أعلى من مدى الجهاز (دائرة مفتوحة). أما صوت الجرس فيعمل عادة عند مقاومة أقل من ~30–50 أوم، لذا سماع الجرس لا يعني دائماً وجود قصر صفري لأن الملفات والسخانات والمحركات تصدر جرساً طبيعياً!",
            diagnosticsEn = "Always switch from Continuity Beep to exact Ω range when checking low-resistance rails. Floating mV on DC volts with disconnected leads is normal high-impedance meter pickup, not real circuit voltage.",
            diagnosticsAr = "انتقل دائماً من وضع الجرس إلى وضع الأوم Ω لقراءة القيمة الرقمية الدقيقة. تذبذب بضعة مللي فولت عند ترك المجسات حرة أمر طبيعي بسبب الممانعة العالية للجهاز وليس جهداً حقيقياً.",
            keywords = "multimeter ol 0.0v beep continuity reading قياس ملتيميتر جرس"
        ),
        KnowledgeArticle(
            slug = "in-circuit-vs-out-of-circuit",
            category = KbCategory.MEASUREMENTS,
            titleEn = "In-Circuit vs Out-of-Circuit Component Testing",
            titleAr = "الفحص داخل الدائرة مقابل الفحص خارج الدائرة",
            summaryEn = "Parallel paths, capacitors, and transformer windings inside a PCB distort resistance and diode readings.",
            summaryAr = "المسارات الموازية والمكثفات والملفات داخل اللوحة تغيّر قراءات المقاومة والدايود وتسبب التباساً.",
            detailsEn = "A healthy 10 kΩ resistor soldered in parallel with a 1 kΩ resistor will measure ~909 Ω in-circuit—making it look lower than its marking. Similarly, a diode across a transformer winding will beep in both directions until one leg is lifted.",
            detailsAr = "مثلاً مقاومة 10kΩ سليمة موصولة على التوازي مع مسار 1kΩ ستعطي ~909Ω داخل البورد. وكذلك الدايود الموصول عبر ملف محول سيعطي استمرارية في الاتجاهين ما لم يُفصل أحد طرفيه.",
            diagnosticsEn = "Rule of thumb: An in-circuit reading HIGHER than rated value usually indicates an open/drifted component; an in-circuit reading LOWER than rated value requires lifting one pin to verify before replacing.",
            diagnosticsAr = "قاعدة عملية: قراءة أعلى من القيمة المكتوبة غالباً تعني تلف القطعة بالانقطاع أو تغير قيمتها، أما قراءة أقل من القيمة المكتوبة فتتطلب فك أحد طرفي القطعة للتأكد من عدم تأثرها بمسار موازٍ.",
            keywords = "in-circuit out-of-circuit parallel test measurement فحص داخل الدائرة"
        )
    )
}
