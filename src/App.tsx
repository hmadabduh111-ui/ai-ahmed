import { useState } from 'react';
import {
  Zap,
  Cpu,
  Database,
  Calculator,
  ShieldCheck,
  GitBranch,
  CheckCircle2,
  FolderCode,
  Languages,
} from 'lucide-react';

const PROJECT_MODULES = [
  {
    path: '.github/workflows/build-apk.yml',
    titleAr: 'مسار بناء APK على GitHub Actions',
    titleEn: 'GitHub Actions APK Build Workflow',
    descAr: 'يجهز JDK 17 وAndroid SDK 35 وNDK 27 وCMake ويستنسخ llama.cpp ويشغّل الاختبارات ويُخرج ملف APK قابل للتثبيت.',
    descEn: 'Sets up JDK 17, Android SDK 35, NDK 27, CMake, clones llama.cpp, runs JUnit tests, and uploads installable APKs.',
  },
  {
    path: 'android/app/src/main/cpp/llama_jni.cpp',
    titleAr: 'محرك الذكاء الاصطناعي المحلي (llama.cpp JNI)',
    titleEn: 'Local LLM Engine (llama.cpp JNI / C++)',
    descAr: 'تشغيل نماذج GGUF (مثل Qwen2.5-0.5B-Instruct Q4_0) محلياً عبر mmap مع بث التوكنات بشكل آمن للغة العربية وزر إيقاف فوري.',
    descEn: 'Runs GGUF models locally via mmap with UTF-8 Arabic-safe token streaming and immediate generation cancellation.',
  },
  {
    path: 'android/app/src/main/assets/knowledge_packs/*.json',
    titleAr: 'موسوعة الإلكترونيات الشاملة (6 حزم JSON منفصلة)',
    titleEn: 'Modular Electronics Encyclopedia (6 Offline JSON Packs)',
    descAr: '26 مرجعاً موسوعياً مفصلاً (مكونات، دوائر، أجهزة، قياسات، أعطال، قوانين) بـ 13 محوراً ورسوم رموز متجهة، مع دعم استيراد حزم .json إضافية دون إنترنت.',
    descEn: '26 structured 13-point references (components, circuits, devices, measurements, faults, laws) with local Canvas schematic symbols and custom .json pack import.',
  },
  {
    path: 'android/app/src/main/java/com/electromind/ai/data/ElectroMindDatabase.kt & RagEngine.kt',
    titleAr: 'قاعدة SQLite FTS5 ومحرك البحث الدلالي المحلي (RAG)',
    titleEn: 'SQLite FTS5 & Strict Offline RagEngine',
    descAr: 'فهرسة FTS5 (وتوافق FTS4) مع المفضلة والمتصفح حديثاً، وتطبيع عربي/تقني (MOSFET/ESR/IC) لربط Qwen2.5 بالمراجع الدقيقة فقط دون مراجع وهمية.',
    descEn: 'FTS5 (with FTS4 fallback), favorites & recent history, plus Arabic/technical normalization connecting Qwen2.5 strictly to relevant references only.',
  },
  {
    path: 'android/app/src/main/java/com/electromind/ai/domain/ElectricalCalculator.kt',
    titleAr: 'محرك الحاسبات الكهربائية المستقل',
    titleEn: 'Deterministic Electrical Calculators',
    descAr: 'حسابات دقيقة لقانون أوم والقدرة والتوالي/التوازي ومجزئ الجهد ومقاومة LED وتحويل الوحدات مع التحقق الصارم من المدخلات.',
    descEn: 'Exact math for Ohm’s Law, Power, Series/Parallel resistors, Voltage Divider, LED resistor, and Unit Conversion.',
  },
  {
    path: 'android/app/src/main/java/com/electromind/ai/domain/SafetyGuard.kt',
    titleAr: 'درع السلامة والدقة التشخيصية',
    titleEn: 'Safety Guard & Diagnostic Integrity',
    descAr: 'يرصد دوائر الجهد العالي وكهرباء المنازل ويمنع التعليمات الخطرة، ويفصل الحقائق المؤكدة عن الاحتمالات ويطلب القياسات الناقصة.',
    descEn: 'Detects mains AC / high-voltage hazards, separates confirmed facts from probabilities, and requests missing multimeter readings.',
  },
  {
    path: 'android/app/src/main/java/com/electromind/ai/ui/screens/*',
    titleAr: '7 شاشات Jetpack Compose داكنة (RTL/LTR)',
    titleEn: '7 Dark Blue-Violet Jetpack Compose Screens',
    descAr: 'الرئيسية، المحادثة، موسوعة الإلكترونيات (مع رموز متجهة ومفضلة)، الحاسبات، سجل المحادثات، الإعدادات، وحول التطبيق.',
    descEn: 'Home, AI Chat, Electronics Encyclopedia (with vector symbols & favorites), Calculators, History, Settings, and About.',
  },
];

export default function App() {
  const [lang, setLang] = useState<'ar' | 'en'>('ar');
  const isAr = lang === 'ar';

  return (
    <div
      dir={isAr ? 'rtl' : 'ltr'}
      className="min-h-screen bg-[#070B14] text-slate-100 selection:bg-sky-500/30"
    >
      <div className="mx-auto max-w-5xl px-5 py-8 space-y-8">
        {/* Header */}
        <header className="flex flex-wrap items-center justify-between gap-4 rounded-2xl border border-[#233252] bg-[#0F172A]/90 p-5">
          <div className="flex items-center gap-3.5">
            <div className="flex h-12 w-12 items-center justify-center rounded-xl bg-gradient-to-br from-blue-600 to-violet-600 shadow-lg shadow-blue-950/60">
              <Zap className="h-6 w-6 text-white" />
            </div>
            <div>
              <h1 className="text-xl font-bold tracking-tight text-white">ElectroMind AI</h1>
              <p className="text-sm text-slate-400">
                {isAr
                  ? 'مشروع Android كامل جاهز للبناء عبر GitHub Actions'
                  : 'Complete Android Studio Project Ready for GitHub Actions APK Build'}
              </p>
            </div>
          </div>

          <button
            type="button"
            onClick={() => setLang(isAr ? 'en' : 'ar')}
            className="inline-flex items-center gap-2 rounded-xl border border-[#233252] bg-[#162038] px-3.5 py-2 text-sm font-medium text-sky-400 hover:border-sky-500/50 transition"
          >
            <Languages className="h-4 w-4" />
            {isAr ? 'English' : 'العربية'}
          </button>
        </header>

        {/* Highlight Banner */}
        <section className="rounded-2xl border border-sky-500/30 bg-gradient-to-br from-[#0F172A] via-[#131C33] to-[#1D1538] p-6 space-y-4">
          <div className="inline-flex items-center gap-2 rounded-lg bg-sky-500/15 px-3 py-1 text-xs font-semibold text-sky-300">
            <GitBranch className="h-3.5 w-3.5" />
            {isAr ? 'جاهز للرفع إلى GitHub وبناء APK تلقائياً' : 'Ready to Push to GitHub & Build APK'}
          </div>
          <h2 className="text-2xl font-bold text-white">
            {isAr
              ? 'تم إنشاء كامل شيفرة تطبيق Android في مجلد android/ مع مسار البناء'
              : 'Full Native Android Source Created in android/ with CI APK Workflow'}
          </h2>
          <p className="text-sm leading-relaxed text-slate-300">
            {isAr
              ? 'يتضمن المشروع تطبيق Kotlin + Jetpack Compose لنظام Android 10 فما فوق (مضبوط لهاتف LT S40)، وطبقة C++/JNI لتشغيل Qwen2.5-0.5B-Instruct GGUF Q4_0 محلياً دون إنترنت، وقاعدة معرفة SQLite FTS5، ومحرك حاسبات كهربائية مستقل، واختبارات JUnit.'
              : 'Includes a Kotlin + Jetpack Compose app for Android 10+ (tuned for LT S40), C++/JNI bridge for offline Qwen2.5-0.5B-Instruct GGUF Q4_0 inference, SQLite FTS5 knowledge base, deterministic electrical calculators, and JUnit tests.'}
          </p>

          <div className="grid gap-3 pt-2 sm:grid-cols-4">
            <StatChip icon={<Cpu className="h-4 w-4 text-sky-400" />} label={isAr ? 'نموذج GGUF < 500MB' : 'GGUF < 500MB'} />
            <StatChip icon={<Database className="h-4 w-4 text-violet-400" />} label="SQLite FTS5" />
            <StatChip icon={<Calculator className="h-4 w-4 text-emerald-400" />} label={isAr ? 'حاسبات دقيقة' : 'Exact Math'} />
            <StatChip icon={<ShieldCheck className="h-4 w-4 text-amber-400" />} label={isAr ? '0 أذونات إنترنت' : 'Zero Internet Perm'} />
          </div>
        </section>

        {/* GitHub Actions Steps */}
        <section className="rounded-2xl border border-[#233252] bg-[#0F172A] p-6 space-y-4">
          <h3 className="text-lg font-semibold text-sky-400">
            {isAr ? 'خطوات بناء ملف APK على GitHub:' : 'Steps to Build the APK on GitHub:'}
          </h3>
          <ol className="space-y-2.5 text-sm text-slate-300 list-decimal list-inside">
            <li>
              {isAr
                ? 'حمّل ملفات المشروع من مساحة العمل وارفعها إلى مستودع جديد على GitHub (تأكد من وجود مجلد .github/workflows/ ومجلد android/ في الجذر).'
                : 'Download/export the workspace files and push them to a GitHub repository (keeping .github/workflows/ and android/ at the root).'}
            </li>
            <li>
              {isAr
                ? 'افتح تبويب Actions داخل مستودعك على GitHub؛ سيعمل مسار Build ElectroMind AI Android APK تلقائياً عند الدفع إلى main/master.'
                : 'Open the Actions tab in your GitHub repository; Build ElectroMind AI Android APK runs automatically on push to main/master.'}
            </li>
            <li>
              {isAr
                ? 'بعد انتهاء البناء بنجاح، نزّل ملف ElectroMindAI-debug-apk من قسم Artifacts وثبّته على هاتفك (LT S40).'
                : 'Once complete, download ElectroMindAI-debug-apk from Artifacts and install it on your Android 10+ phone (LT S40).'}
            </li>
            <li>
              {isAr
                ? 'انسخ ملف النموذج Qwen2.5-0.5B-Instruct بصيغة GGUF Q4_0 إلى ذاكرة الهاتف، ثم اختره من شاشة الإعدادات داخل التطبيق.'
                : 'Copy a Qwen2.5-0.5B-Instruct Q4_0 .gguf model to phone storage and select it inside Settings.'}
            </li>
          </ol>
        </section>

        {/* Project Modules */}
        <section className="space-y-3">
          <h3 className="text-lg font-semibold text-white flex items-center gap-2">
            <FolderCode className="h-5 w-5 text-violet-400" />
            {isAr ? 'مكونات المشروع المنفّذة' : 'Implemented Project Modules'}
          </h3>
          <div className="grid gap-3 md:grid-cols-2">
            {PROJECT_MODULES.map((mod) => (
              <div
                key={mod.path}
                className="rounded-xl border border-[#233252] bg-[#0F172A] p-4 space-y-2"
              >
                <div className="flex items-start justify-between gap-2">
                  <span className="text-sm font-semibold text-slate-100">
                    {isAr ? mod.titleAr : mod.titleEn}
                  </span>
                  <CheckCircle2 className="h-4 w-4 shrink-0 text-emerald-400" />
                </div>
                <p className="font-mono text-xs text-sky-400 break-all" dir="ltr">
                  {mod.path}
                </p>
                <p className="text-xs leading-relaxed text-slate-400">
                  {isAr ? mod.descAr : mod.descEn}
                </p>
              </div>
            ))}
          </div>
        </section>
      </div>
    </div>
  );
}

function StatChip({ icon, label }: { icon: React.ReactNode; label: string }) {
  return (
    <div className="flex items-center gap-2 rounded-xl border border-[#233252] bg-[#070B14]/70 px-3 py-2 text-xs font-medium text-slate-200">
      {icon}
      <span>{label}</span>
    </div>
  );
}
