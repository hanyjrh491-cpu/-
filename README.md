```html
<!DOCTYPE html>
<html lang="ar" dir="rtl">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no" />
  <meta name="mobile-web-app-capable" content="yes" />
  <meta name="apple-mobile-web-app-capable" content="yes" />
  <meta name="theme-color" content="#090A0D" />
  <title>بوابة الموارد البشرية التنفيذية | شركة مطاعم المذاق اليمني المحدودة</title>
  <link id="pwaManifestLink" rel="manifest" />

  <!-- Typography: Cairo & Tajawal -->
  <link rel="preconnect" href="https://fonts.googleapis.com" />
  <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin />
  <link href="https://fonts.googleapis.com/css2?family=Cairo:wght@400;500;600;700;800;900&family=Tajawal:wght@400;500;700;800&display=swap" rel="stylesheet" />

  <!-- Tailwind CSS -->
  <script src="https://cdn.tailwindcss.com"></script>

  <!-- Font Awesome 6 -->
  <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.1/css/all.min.css" />

  <!-- Firebase v10 Compat SDK -->
  <script src="https://www.gstatic.com/firebasejs/10.12.2/firebase-app-compat.js"></script>
  <script src="https://www.gstatic.com/firebasejs/10.12.2/firebase-auth-compat.js"></script>
  <script src="https://www.gstatic.com/firebasejs/10.12.2/firebase-firestore-compat.js"></script>

  <style>
    :root {
      --obsidian: #090A0D;
      --charcoal: #12141A;
      --slate-surface: #1A1D26;
      --gold-primary: #C59B27;
      --gold-light: #E2B842;
      --ivory-bg: #F6F7F9;
    }

    body {
      font-family: 'Cairo', 'Tajawal', sans-serif;
      background-color: var(--ivory-bg);
      color: #111827;
      overflow-x: hidden;
      -webkit-tap-highlight-color: transparent;
    }

    .exec-dark-gradient {
      background: radial-gradient(circle at top left, rgba(197, 155, 39, 0.14), transparent 48%),
                  linear-gradient(155deg, #14171F 0%, #090A0D 100%);
    }

    .gold-gradient-btn {
      background: linear-gradient(135deg, #E2B842 0%, #C59B27 100%);
      color: #090A0D;
    }
    .gold-gradient-btn:hover {
      background: linear-gradient(135deg, #EBC454 0%, #B38A1E 100%);
    }

    /* Custom Scrollbar */
    ::-webkit-scrollbar { width: 5px; height: 5px; }
    ::-webkit-scrollbar-track { background: transparent; }
    ::-webkit-scrollbar-thumb { background: #CBD5E1; border-radius: 9999px; }
    ::-webkit-scrollbar-thumb:hover { background: #C59B27; }

    @keyframes pulseRing {
      0% { box-shadow: 0 0 0 0 rgba(239, 68, 68, 0.65); }
      70% { box-shadow: 0 0 0 14px rgba(239, 68, 68, 0); }
      100% { box-shadow: 0 0 0 0 rgba(239, 68, 68, 0); }
    }
    .voice-active-ring {
      animation: pulseRing 1.3s infinite;
      background-color: #EF4444 !important;
      color: #FFFFFF !important;
    }

    /* Print / PDF Styles */
    @media print {
      .no-print { display: none !important; }
      body { background: #FFFFFF !important; color: #000000 !important; }
      .print-container { box-shadow: none !important; border: none !important; width: 100% !important; max-width: 100% !important; }
    }
  </style>
</head>
<body class="min-h-screen flex flex-col antialiased selection:bg-[#C59B27] selection:text-white">

  <!-- ==================== GLOBAL TOAST NOTIFICATIONS ==================== -->
  <div id="toastStack" class="no-print fixed bottom-5 left-5 z-[70] flex flex-col gap-2.5 max-w-sm w-full pointer-events-none px-4 sm:px-0"></div>

  <!-- ===================================================================== -->
  <!-- 1. EXECUTIVE AUTHENTICATION PORTAL                                    -->
  <!-- ===================================================================== -->
  <div id="authScreen" class="min-h-screen flex flex-col lg:flex-row bg-[#090A0D]">
    <!-- Left / Top Brand Showcase Panel -->
    <div class="lg:w-5/12 exec-dark-gradient text-white p-6 sm:p-10 lg:p-12 flex flex-col justify-between border-b lg:border-b-0 lg:border-l border-white/10">
      <div>
        <!-- Top Cloud & Utility Strip -->
        <div class="flex flex-wrap items-center justify-between gap-2 pb-6 border-b border-white/10">
          <div class="flex items-center gap-2 text-xs">
            <span id="authCloudDot" class="w-2.5 h-2.5 rounded-full bg-emerald-400"></span>
            <span id="authCloudLabel" class="text-slate-300 font-semibold">السحابة مهيأة • المزامنة الفورية جاهزة</span>
          </div>
          <div class="flex items-center gap-2">
            <button onclick="openModal('firebaseModal')" class="text-xs text-[#E2B842] hover:underline font-bold flex items-center gap-1">
              <i class="fa-solid fa-cloud"></i>
              <span>ربط Firebase</span>
            </button>
            <span class="text-white/20">|</span>
            <button onclick="openModal('guideModal')" class="text-xs text-slate-300 hover:text-white font-bold flex items-center gap-1">
              <i class="fa-solid fa-book"></i>
              <span>الدليل</span>
            </button>
          </div>
        </div>

        <!-- Corporate Emblem & Title -->
        <div class="mt-8 sm:mt-12">
          <div class="inline-flex items-center gap-3.5 bg-white/[0.04] border border-white/10 rounded-2xl p-3.5 mb-6">
            <div class="w-12 h-12 rounded-xl bg-gradient-to-br from-[#E2B842] to-[#9E7716] flex items-center justify-center text-[#090A0D] shadow-lg shrink-0">
              <svg viewBox="0 0 64 64" class="w-8 h-8">
                <path d="M14 28 C14 16, 50 16, 50 28 Z" fill="#090A0D" />
                <circle cx="32" cy="14" r="3.5" fill="#090A0D" />
                <rect x="10" y="30" width="44" height="4" rx="2" fill="#090A0D" />
                <path d="M15 36 L49 36 L44 49 C43 52, 21 52, 20 49 Z" fill="#090A0D" />
              </svg>
            </div>
            <div>
              <span class="block text-xs text-[#E2B842] font-bold tracking-wide">AL-MATHAQ AL-YAMANI</span>
              <span class="block text-base font-black text-white">شركة مطاعم المذاق اليمني المحدودة</span>
            </div>
          </div>

          <h1 class="text-2xl sm:text-4xl font-black leading-tight text-white">
            نظام إدارة الموارد البشرية
            <span class="block text-[#E2B842] mt-1">والحوكمة المؤسسية</span>
          </h1>
          <p class="text-slate-400 text-xs sm:text-sm leading-relaxed mt-4 max-w-md">
            منظومة مركزية متكاملة لإدارة شؤون الموظفين، الانضباط الوظيفي، مسير الرواتب الآلي، وصلاحيات مدراء الفروع والأقسام بمزامنة سحابية لحظية.
          </p>
        </div>

        <!-- Executive Metrics Summary -->
        <div class="grid grid-cols-3 gap-3 mt-8">
          <div class="bg-white/[0.04] border border-white/10 rounded-2xl p-3.5">
            <span class="text-[11px] text-slate-400 block">الفروع</span>
            <span id="loginStatBranches" class="text-lg sm:text-xl font-black text-[#E2B842] mt-0.5 block">4</span>
          </div>
          <div class="bg-white/[0.04] border border-white/10 rounded-2xl p-3.5">
            <span class="text-[11px] text-slate-400 block">الأقسام</span>
            <span id="loginStatDepts" class="text-lg sm:text-xl font-black text-[#E2B842] mt-0.5 block">6</span>
          </div>
          <div class="bg-white/[0.04] border border-white/10 rounded-2xl p-3.5">
            <span class="text-[11px] text-slate-400 block">الكادر المسجل</span>
            <span id="loginStatEmps" class="text-lg sm:text-xl font-black text-[#E2B842] mt-0.5 block">6</span>
          </div>
        </div>
      </div>

      <div class="hidden lg:flex items-center justify-between text-xs text-slate-500 pt-8 border-t border-white/10">
        <span>إصدار المؤسسات v5.0 Enterprise</span>
        <span>جميع الحقوق محفوظة © 2026</span>
      </div>
    </div>

    <!-- Right / Bottom Authentication Form Panel -->
    <div class="lg:w-7/12 bg-[#F6F7F9] flex items-center justify-center p-5 sm:p-10">
      <div class="w-full max-w-md">
        <!-- Cloned Invitation Alert (if opened via custom link) -->
        <div id="inviteBanner" class="hidden mb-5 bg-amber-50 border border-[#C59B27] rounded-2xl p-4 shadow-sm">
          <div class="flex items-start gap-3">
            <i class="fa-solid fa-link text-[#C59B27] text-lg mt-0.5"></i>
            <div>
              <h4 class="font-black text-sm text-slate-900">رابط دعوة مخصص لمسؤول قسم</h4>
              <p id="inviteBannerText" class="text-xs text-slate-600 mt-1"></p>
            </div>
          </div>
        </div>

        <div class="bg-white rounded-3xl shadow-xl border border-slate-200/80 p-6 sm:p-8">
          <div class="mb-6">
            <h2 class="text-xl sm:text-2xl font-black text-slate-900">بوابة الدخول والتسجيل</h2>
            <p class="text-xs text-slate-500 mt-1">اختر تسجيل الدخول لحسابك المعتمد أو قدّم طلب تفعيل جديد للإدارة</p>
          </div>

          <!-- Clean Segmented Switcher -->
          <div class="grid grid-cols-2 bg-slate-100 p-1 rounded-xl mb-6">
            <button id="authTabLogin" onclick="switchAuthMode('login')" class="py-2.5 rounded-lg text-xs sm:text-sm font-bold bg-[#090A0D] text-[#E2B842] shadow-sm transition">
              تسجيل الدخول
            </button>
            <button id="authTabRegister" onclick="switchAuthMode('register')" class="py-2.5 rounded-lg text-xs sm:text-sm font-bold text-slate-600 hover:text-slate-900 transition">
              طلب حساب مسؤول قسم
            </button>
          </div>

          <!-- LOGIN FORM -->
          <form id="formLogin" onsubmit="submitLogin(event)" novalidate class="space-y-4">
            <div>
              <label class="block text-xs font-bold text-slate-700 mb-1.5">البريد الإلكتروني الوظيفي</label>
              <div class="relative">
                <input type="text" inputmode="email" autocomplete="email" autocapitalize="off" spellcheck="false" id="inputLoginEmail" oninput="this.value = this.value.replace(/\s+/g, '')" placeholder="hr@almathaq.com" class="w-full rounded-xl border border-slate-300 px-4 py-3 text-sm focus:outline-none focus:border-[#C59B27] transition" />
                <i class="fa-regular fa-envelope absolute left-3.5 top-3.5 text-slate-400"></i>
              </div>
            </div>

            <div>
              <label class="block text-xs font-bold text-slate-700 mb-1.5">كلمة المرور</label>
              <div class="relative">
                <input type="password" id="inputLoginPass" placeholder="••••••••" class="w-full rounded-xl border border-slate-300 px-4 py-3 text-sm focus:outline-none focus:border-[#C59B27] transition" />
                <i class="fa-solid fa-lock absolute left-3.5 top-3.5 text-slate-400"></i>
              </div>
            </div>

            <button type="submit" class="w-full py-3.5 rounded-xl gold-gradient-btn font-black text-sm shadow-md transition flex items-center justify-center gap-2">
              <span>تسجيل الدخول للنظام</span>
              <i class="fa-solid fa-arrow-left"></i>
            </button>
          </form>

          <!-- REGISTER FORM -->
          <form id="formRegister" onsubmit="submitRegister(event)" novalidate class="hidden space-y-3.5">
            <div class="grid grid-cols-1 sm:grid-cols-2 gap-3">
              <div>
                <label class="block text-xs font-bold text-slate-700 mb-1">الاسم الكامل</label>
                <input type="text" id="inputRegName" placeholder="مثال: م. سالم باحاج" class="w-full rounded-xl border border-slate-300 px-3.5 py-2.5 text-sm focus:outline-none focus:border-[#C59B27]" />
              </div>
              <div>
                <label class="block text-xs font-bold text-slate-700 mb-1">الرقم الوظيفي</label>
                <input type="text" id="inputRegEmpId" placeholder="مثال: 2045" class="w-full rounded-xl border border-slate-300 px-3.5 py-2.5 text-sm focus:outline-none focus:border-[#C59B27]" />
              </div>
            </div>

            <div class="grid grid-cols-1 sm:grid-cols-2 gap-3">
              <div>
                <label class="block text-xs font-bold text-slate-700 mb-1">الفرع / موقع العمل</label>
                <select id="inputRegBranch" class="branch-options w-full rounded-xl border border-slate-300 px-3 py-2.5 text-sm bg-white focus:outline-none focus:border-[#C59B27]"></select>
              </div>
              <div>
                <label class="block text-xs font-bold text-slate-700 mb-1">القسم المسؤول عنه</label>
                <select id="inputRegDept" class="dept-options w-full rounded-xl border border-slate-300 px-3 py-2.5 text-sm bg-white focus:outline-none focus:border-[#C59B27]"></select>
              </div>
            </div>

            <div>
              <label class="block text-xs font-bold text-slate-700 mb-1">البريد الإلكتروني</label>
              <input type="text" inputmode="email" autocapitalize="off" spellcheck="false" id="inputRegEmail" oninput="this.value = this.value.replace(/\s+/g, '')" placeholder="manager@almathaq.com" class="w-full rounded-xl border border-slate-300 px-3.5 py-2.5 text-sm focus:outline-none focus:border-[#C59B27]" />
            </div>

            <div>
              <label class="block text-xs font-bold text-slate-700 mb-1">كلمة المرور</label>
              <input type="password" id="inputRegPass" placeholder="6 خانات على الأقل" class="w-full rounded-xl border border-slate-300 px-3.5 py-2.5 text-sm focus:outline-none focus:border-[#C59B27]" />
            </div>

            <button type="submit" class="w-full py-3.5 rounded-xl bg-[#090A0D] hover:bg-slate-900 text-[#E2B842] font-black text-sm shadow-md transition flex items-center justify-center gap-2">
              <i class="fa-solid fa-paper-plane"></i>
              <span>إرسال الطلب لاعتماد الموارد البشرية</span>
            </button>
          </form>

          <!-- Discreet Executive Preview Bar -->
          <div class="mt-6 pt-5 border-t border-slate-100">
            <p class="text-[11px] text-slate-400 font-bold text-center mb-2.5">وضع المعاينة التنفيذية الفورية</p>
            <div class="grid grid-cols-2 gap-2.5">
              <button type="button" onclick="instantLogin('hr_admin')" class="py-2.5 px-3 rounded-xl bg-slate-900 hover:bg-black text-[#E2B842] font-bold text-xs flex items-center justify-center gap-1.5 transition">
                <i class="fa-solid fa-crown"></i>
                <span>مدير الموارد البشرية</span>
              </button>
              <button type="button" onclick="instantLogin('dept_manager')" class="py-2.5 px-3 rounded-xl bg-slate-100 hover:bg-slate-200 text-slate-800 font-bold text-xs flex items-center justify-center gap-1.5 transition">
                <i class="fa-solid fa-user-tie"></i>
                <span>مدير قسم الإنتاج</span>
              </button>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>

  <!-- ===================================================================== -->
  <!-- 2. ENTERPRISE APPLICATION SHELL (SIDEBAR + HEADER + WORKSPACE)        -->
  <!-- ===================================================================== -->
  <div id="appShell" class="hidden min-h-screen flex bg-[#F6F7F9]">
    <!-- Mobile Sidebar Backdrop -->
    <div id="sidebarBackdrop" onclick="toggleMobileSidebar(false)" class="no-print hidden fixed inset-0 bg-black/60 z-40 lg:hidden backdrop-blur-xs"></div>

    <!-- RIGHT RTL EXECUTIVE SIDEBAR -->
    <aside id="appSidebar" class="no-print fixed lg:static inset-y-0 right-0 z-50 w-72 bg-[#090A0D] text-white flex flex-col justify-between transform translate-x-full lg:translate-x-0 transition-transform duration-300 border-l border-white/10 shrink-0">
      <div>
        <!-- Brand Header inside Sidebar -->
        <div class="p-5 border-b border-white/10 flex items-center justify-between">
          <div class="flex items-center gap-3">
            <div class="w-10 h-10 rounded-xl gold-gradient-btn flex items-center justify-center font-black text-base shadow">
              HR
            </div>
            <div>
              <h2 class="font-black text-sm text-white leading-tight">المذاق اليمني</h2>
              <span class="text-[11px] text-[#E2B842] font-semibold">إدارة الموارد البشرية</span>
            </div>
          </div>
          <button onclick="toggleMobileSidebar(false)" class="lg:hidden text-slate-400 hover:text-white p-1">
            <i class="fa-solid fa-xmark text-lg"></i>
          </button>
        </div>

        <!-- Organized 4-Module Corporate Navigation -->
        <nav class="p-4 space-y-6 overflow-y-auto max-h-[calc(100vh-170px)]">
          <!-- Module 1 -->
          <div>
            <p class="px-3 text-[10px] font-extrabold uppercase tracking-wider text-slate-500 mb-2">1. القيادة والرقابة</p>
            <div class="space-y-1">
              <button onclick="navigateTo('overview')" data-nav="overview" class="nav-item w-full flex items-center justify-between px-3.5 py-2.5 rounded-xl text-xs font-bold transition">
                <span class="flex items-center gap-2.5"><i class="fa-solid fa-chart-pie w-4 text-center"></i> لوحة القيادة التنفيذية</span>
                <span id="sidebarPendingBadge" class="hidden px-2 py-0.5 rounded-full bg-red-600 text-white text-[10px] font-black">0</span>
              </button>
            </div>
          </div>

          <!-- Module 2 -->
          <div>
            <p class="px-3 text-[10px] font-extrabold uppercase tracking-wider text-slate-500 mb-2">2. شؤون الموظفين</p>
            <div class="space-y-1">
              <button onclick="navigateTo('directory')" data-nav="directory" class="nav-item w-full flex items-center gap-2.5 px-3.5 py-2.5 rounded-xl text-xs font-bold transition">
                <i class="fa-solid fa-users w-4 text-center"></i> سجل الموظفين والبحث
              </button>
              <button id="navShiftsHealth" onclick="navigateTo('shifts')" data-nav="shifts" class="nav-item w-full flex items-center gap-2.5 px-3.5 py-2.5 rounded-xl text-xs font-bold transition">
                <i class="fa-solid fa-id-card-clip w-4 text-center"></i> الورديات والشهادات الصحية
              </button>
            </div>
          </div>

          <!-- Module 3 -->
          <div>
            <p class="px-3 text-[10px] font-extrabold uppercase tracking-wider text-slate-500 mb-2">3. الانضباط والرواتب</p>
            <div class="space-y-1">
              <button onclick="navigateTo('discipline')" data-nav="discipline" class="nav-item w-full flex items-center gap-2.5 px-3.5 py-2.5 rounded-xl text-xs font-bold transition">
                <i class="fa-solid fa-gavel w-4 text-center"></i> المخالفات والغياب والتقييم
              </button>
              <button onclick="navigateTo('leaves')" data-nav="leaves" class="nav-item w-full flex items-center gap-2.5 px-3.5 py-2.5 rounded-xl text-xs font-bold transition">
                <i class="fa-solid fa-calendar-check w-4 text-center"></i> الإجازات والاستئذان
              </button>
              <button id="navPayroll" onclick="navigateTo('payroll')" data-nav="payroll" class="nav-item w-full flex items-center gap-2.5 px-3.5 py-2.5 rounded-xl text-xs font-bold transition">
                <i class="fa-solid fa-money-check-dollar w-4 text-center"></i> مسير الرواتب والخصومات
              </button>
            </div>
          </div>

          <!-- Module 4 (HR Governance) -->
          <div id="navGovernanceSection">
            <p class="px-3 text-[10px] font-extrabold uppercase tracking-wider text-slate-500 mb-2">4. الحوكمة والصلاحيات</p>
            <div class="space-y-1">
              <button onclick="navigateTo('governance')" data-nav="governance" class="nav-item w-full flex items-center gap-2.5 px-3.5 py-2.5 rounded-xl text-xs font-bold transition">
                <i class="fa-solid fa-user-shield w-4 text-center"></i> صلاحيات مسؤولي الأقسام
              </button>
              <button onclick="navigateTo('organization')" data-nav="organization" class="nav-item w-full flex items-center gap-2.5 px-3.5 py-2.5 rounded-xl text-xs font-bold transition">
                <i class="fa-solid fa-sitemap w-4 text-center"></i> الفروع والأقسام والتعاميم
              </button>
            </div>
          </div>
        </nav>
      </div>

      <!-- Bottom User Profile & Sign Out -->
      <div class="p-4 border-t border-white/10 bg-white/[0.02]">
        <div class="flex items-center gap-2.5 mb-3">
          <div class="w-9 h-9 rounded-xl bg-white/10 text-[#E2B842] flex items-center justify-center font-black text-sm shrink-0">
            <i id="sidebarUserIcon" class="fa-solid fa-crown"></i>
          </div>
          <div class="min-w-0">
            <p id="sidebarUserName" class="text-xs font-black text-white truncate">مدير الموارد البشرية</p>
            <p id="sidebarUserRole" class="text-[11px] text-slate-400 truncate">المتحكم الأعلى</p>
          </div>
        </div>
        <button onclick="handleLogout()" class="w-full py-2 rounded-xl bg-red-500/10 hover:bg-red-500/20 text-red-400 font-bold text-xs flex items-center justify-center gap-2 transition">
          <i class="fa-solid fa-right-from-bracket"></i>
          <span>تسجيل الخروج</span>
        </button>
      </div>
    </aside>

    <!-- MAIN CONTENT COLUMN -->
    <div class="flex-1 flex flex-col min-w-0">
      <!-- TOP EXECUTIVE HEADER BAR (Zero Floating Overlaps) -->
      <header class="no-print sticky top-0 z-30 bg-white border-b border-slate-200 px-4 sm:px-6 py-3 flex items-center justify-between gap-3">
        <div class="flex items-center gap-3">
          <button onclick="toggleMobileSidebar(true)" class="lg:hidden p-2 rounded-xl bg-slate-100 text-slate-800 hover:bg-slate-200">
            <i class="fa-solid fa-bars"></i>
          </button>
          <div>
            <h1 id="topPageTitle" class="font-black text-base sm:text-lg text-slate-900">لوحة القيادة التنفيذية</h1>
            <p id="topPageSubtitle" class="text-[11px] text-slate-500 hidden sm:block">شركة مطاعم المذاق اليمني المحدودة</p>
          </div>
        </div>

        <!-- Integrated Header Tools (Search, AI Voice Command, Cloud, Export) -->
        <div class="flex items-center gap-2">
          <button onclick="openGlobalSearch()" class="flex items-center gap-2 px-3 py-2 rounded-xl bg-slate-100 hover:bg-slate-200 text-slate-700 text-xs font-bold transition">
            <i class="fa-solid fa-magnifying-glass text-[#C59B27]"></i>
            <span class="hidden md:inline">بحث بالاسم أو الرقم...</span>
          </button>

          <button onclick="openAiCommandDrawer()" class="flex items-center gap-2 px-3 py-2 rounded-xl bg-[#090A0D] hover:bg-slate-800 text-[#E2B842] text-xs font-bold shadow-xs transition">
            <i class="fa-solid fa-microphone"></i>
            <span class="hidden sm:inline">مساعد AI</span>
          </button>

          <button onclick="openModal('firebaseModal')" title="حالة الاتصال السحابي" class="p-2 rounded-xl bg-emerald-50 text-emerald-700 border border-emerald-200 hover:bg-emerald-100 text-xs font-bold flex items-center gap-1.5">
            <span id="headerCloudDot" class="w-2 h-2 rounded-full bg-emerald-500"></span>
            <span class="hidden xl:inline">السحابة</span>
          </button>

          <button onclick="downloadStandaloneHtml()" title="تنزيل نسخة التطبيق للتغليف" class="p-2 rounded-xl bg-slate-100 hover:bg-slate-200 text-slate-700 text-xs font-bold">
            <i class="fa-solid fa-download"></i>
          </button>
        </div>
      </header>

      <!-- OFFICIAL ANNOUNCEMENT TICKER -->
      <div id="topAnnouncementBar" class="no-print bg-[#12141A] text-white px-4 sm:px-6 py-2.5 flex items-center justify-between gap-3 text-xs border-b border-white/10">
        <div class="flex items-center gap-2.5 min-w-0">
          <span class="px-2 py-0.5 rounded bg-[#C59B27] text-[#090A0D] font-black text-[10px] shrink-0">تعميم إداري</span>
          <p id="topAnnouncementText" class="truncate text-slate-200 font-medium"></p>
        </div>
        <button onclick="document.getElementById('topAnnouncementBar').classList.add('hidden')" class="text-slate-400 hover:text-white shrink-0">
          <i class="fa-solid fa-xmark"></i>
        </button>
      </div>

      <!-- WORKSPACE PAGES CONTAINER -->
      <main class="flex-1 p-4 sm:p-6 lg:p-8 max-w-7xl w-full mx-auto space-y-6">

        <!-- =============================================================== -->
        <!-- PAGE 1: EXECUTIVE OVERVIEW & LIVE APPROVAL INBOX                -->
        <!-- =============================================================== -->
        <section id="page_overview" class="workspace-page space-y-6">
          <!-- KPI Cards Grid -->
          <div class="grid grid-cols-2 lg:grid-cols-4 gap-3 sm:gap-4">
            <div class="bg-white rounded-2xl p-4 sm:p-5 border border-slate-200/80 shadow-xs">
              <div class="flex items-center justify-between">
                <span class="text-xs font-bold text-slate-500">إجمالي الكادر</span>
                <span class="w-8 h-8 rounded-lg bg-amber-50 text-[#C59B27] flex items-center justify-center"><i class="fa-solid fa-users"></i></span>
              </div>
              <p id="kpiTotalEmps" class="text-2xl sm:text-3xl font-black text-slate-900 mt-2">0</p>
              <span class="text-[11px] text-slate-400 mt-1 block">موظف مسجل بالنظام</span>
            </div>

            <div class="bg-white rounded-2xl p-4 sm:p-5 border border-slate-200/80 shadow-xs">
              <div class="flex items-center justify-between">
                <span class="text-xs font-bold text-slate-500">طلبات الحسابات</span>
                <span class="w-8 h-8 rounded-lg bg-red-50 text-red-600 flex items-center justify-center"><i class="fa-solid fa-user-clock"></i></span>
              </div>
              <p id="kpiPendingAccounts" class="text-2xl sm:text-3xl font-black text-red-600 mt-2">0</p>
              <span class="text-[11px] text-slate-400 mt-1 block">بانتظار اعتماد HR</span>
            </div>

            <div class="bg-white rounded-2xl p-4 sm:p-5 border border-slate-200/80 shadow-xs">
              <div class="flex items-center justify-between">
                <span class="text-xs font-bold text-slate-500">سجلات معلقة</span>
                <span class="w-8 h-8 rounded-lg bg-blue-50 text-blue-600 flex items-center justify-center"><i class="fa-solid fa-file-signature"></i></span>
              </div>
              <p id="kpiPendingRecords" class="text-2xl sm:text-3xl font-black text-slate-900 mt-2">0</p>
              <span class="text-[11px] text-slate-400 mt-1 block">مخالفات وتقييمات للمراجعة</span>
            </div>

            <div class="bg-white rounded-2xl p-4 sm:p-5 border border-slate-200/80 shadow-xs">
              <div class="flex items-center justify-between">
                <span class="text-xs font-bold text-slate-500">إجمالي الرواتب</span>
                <span class="w-8 h-8 rounded-lg bg-emerald-50 text-emerald-600 flex items-center justify-center"><i class="fa-solid fa-sack-dollar"></i></span>
              </div>
              <p id="kpiTotalPayroll" class="text-xl sm:text-2xl font-black text-emerald-700 mt-2">0</p>
              <span class="text-[11px] text-slate-400 mt-1 block">ريال شهرياً</span>
            </div>
          </div>

          <!-- Two-Column Executive Center: Pending Approvals Inbox + Department Distribution -->
          <div class="grid grid-cols-1 lg:grid-cols-12 gap-6">
            <!-- Live Approval Inbox -->
            <div class="lg:col-span-7 bg-white rounded-2xl border border-slate-200/80 shadow-xs p-5">
              <div class="flex flex-wrap items-center justify-between gap-2 pb-4 border-b border-slate-100 mb-4">
                <div>
                  <h3 class="font-black text-base text-slate-900">صندوق الاعتماد الفوري (الحسابات والسجلات)</h3>
                  <p class="text-xs text-slate-500">تصل هنا طلبات تسجيل مسؤولي الأقسام وتقاريرهم فور إرسالها</p>
                </div>
                <button id="btnOpenImportCode" onclick="openModal('importRequestModal')" class="hidden px-3 py-1.5 rounded-xl bg-slate-900 text-[#E2B842] text-xs font-bold flex items-center gap-1.5">
                  <i class="fa-solid fa-qrcode"></i>
                  <span>استيراد كود طلب وارد</span>
                </button>
              </div>
              <div id="executiveInboxList" class="space-y-3"></div>
            </div>

            <!-- Workforce Distribution Analytics -->
            <div class="lg:col-span-5 bg-white rounded-2xl border border-slate-200/80 shadow-xs p-5">
              <h3 class="font-black text-base text-slate-900 pb-4 border-b border-slate-100 mb-4">توزيع الموظفين حسب الأقسام</h3>
              <div id="overviewDeptChart" class="space-y-3.5"></div>
            </div>
          </div>
        </section>

        <!-- =============================================================== -->
        <!-- PAGE 2: EMPLOYEE DIRECTORY & BI-DIRECTIONAL SEARCH            -->
        <!-- =============================================================== -->
        <section id="page_directory" class="workspace-page hidden space-y-5">
          <div class="bg-white rounded-2xl border border-slate-200/80 shadow-xs p-5">
            <div class="flex flex-col sm:flex-row sm:items-center justify-between gap-4 pb-5 border-b border-slate-100">
              <div>
                <h2 class="font-black text-lg text-slate-900">سجل الموظفين والبحث الفوري</h2>
                <p class="text-xs text-slate-500">ابحث بالاسم ليظهر الرقم الوظيفي ومكان العمل، أو بالرقم الوظيفي ليظهر الاسم الكامل</p>
              </div>
              <div id="directoryActionButtons" class="hidden flex flex-wrap gap-2">
                <button onclick="openModal('bulkImportModal')" class="px-3.5 py-2.5 rounded-xl bg-slate-100 hover:bg-slate-200 text-slate-800 font-bold text-xs flex items-center gap-1.5 transition">
                  <i class="fa-solid fa-file-import text-[#C59B27]"></i>
                  <span>استيراد جماعي (Excel/CSV)</span>
                </button>
                <button onclick="openModal('addEmployeeModal')" class="px-4 py-2.5 rounded-xl gold-gradient-btn font-black text-xs flex items-center gap-1.5 shadow-xs transition">
                  <i class="fa-solid fa-user-plus"></i>
                  <span>إضافة موظف جديد</span>
                </button>
              </div>
            </div>

            <!-- Search & Filter Bar -->
            <div class="grid grid-cols-1 md:grid-cols-12 gap-3 my-5">
              <div class="md:col-span-6 relative">
                <input type="text" id="dirSearchInput" oninput="renderDirectoryTable()" placeholder="ابحث باسم الموظف أو رقمه الوظيفي..." class="w-full rounded-xl border border-slate-300 focus:border-[#C59B27] pr-10 pl-4 py-2.5 text-sm focus:outline-none" />
                <i class="fa-solid fa-magnifying-glass absolute right-3.5 top-3.5 text-slate-400"></i>
              </div>
              <div class="md:col-span-3">
                <select id="dirFilterBranch" onchange="renderDirectoryTable()" class="w-full rounded-xl border border-slate-300 px-3 py-2.5 text-sm bg-white focus:outline-none focus:border-[#C59B27]"></select>
              </div>
              <div class="md:col-span-3">
                <select id="dirFilterDept" onchange="renderDirectoryTable()" class="w-full rounded-xl border border-slate-300 px-3 py-2.5 text-sm bg-white focus:outline-none focus:border-[#C59B27]"></select>
              </div>
            </div>

            <!-- Data Table -->
            <div class="overflow-x-auto rounded-xl border border-slate-200">
              <table class="w-full text-right text-xs sm:text-sm">
                <thead class="bg-[#090A0D] text-[#E2B842]">
                  <tr>
                    <th class="py-3.5 px-4 font-bold">الرقم الوظيفي</th>
                    <th class="py-3.5 px-4 font-bold">اسم الموظف</th>
                    <th class="py-3.5 px-4 font-bold">المسمى الوظيفي</th>
                    <th class="py-3.5 px-4 font-bold">القسم</th>
                    <th class="py-3.5 px-4 font-bold">الفرع / مكان العمل</th>
                    <th class="py-3.5 px-4 font-bold text-center">الإجراءات</th>
                  </tr>
                </thead>
                <tbody id="directoryTableBody" class="divide-y divide-slate-200 bg-white"></tbody>
              </table>
            </div>
          </div>
        </section>

        <!-- =============================================================== -->
        <!-- PAGE 3: SHIFTS & HEALTH CERTIFICATES (HR)                       -->
        <!-- =============================================================== -->
        <section id="page_shifts" class="workspace-page hidden">
          <div class="bg-white rounded-2xl border border-slate-200/80 shadow-xs p-5">
            <div class="pb-4 border-b border-slate-100 mb-5">
              <h2 class="font-black text-lg text-slate-900">جدول الورديات والشهادات الصحية (كرت البلدية)</h2>
              <p class="text-xs text-slate-500">إدارة أوقات الدوام ومراقبة صلاحية الشهادات الصحية للعاملين في جميع الفروع</p>
            </div>
            <div class="overflow-x-auto rounded-xl border border-slate-200">
              <table class="w-full text-right text-xs sm:text-sm">
                <thead class="bg-[#090A0D] text-[#E2B842]">
                  <tr>
                    <th class="py-3.5 px-4 font-bold">الموظف</th>
                    <th class="py-3.5 px-4 font-bold">القسم والفرع</th>
                    <th class="py-3.5 px-4 font-bold">الوردية المعتمدة</th>
                    <th class="py-3.5 px-4 font-bold">تاريخ انتهاء الشهادة الصحية</th>
                    <th class="py-3.5 px-4 font-bold">الحالة</th>
                  </tr>
                </thead>
                <tbody id="shiftsTableBody" class="divide-y divide-slate-200 bg-white"></tbody>
              </table>
            </div>
          </div>
        </section>

        <!-- =============================================================== -->
        <!-- PAGE 4: DISCIPLINE, VIOLATIONS, ABSENCE, DELAY & EVALUATIONS    -->
        <!-- =============================================================== -->
        <section id="page_discipline" class="workspace-page hidden space-y-6">
          <div class="grid grid-cols-1 lg:grid-cols-12 gap-6">
            <!-- Left Form: Submit Action -->
            <div class="lg:col-span-5 bg-white rounded-2xl border border-slate-200/80 shadow-xs p-5 h-fit">
              <h3 class="font-black text-base text-slate-900 pb-3 border-b border-slate-100 mb-4">رفع مخالفة / غياب / تأخير / تقييم</h3>
              <form onsubmit="submitDisciplineRecord(event)" class="space-y-3.5">
                <div>
                  <label class="block text-xs font-bold text-slate-700 mb-1">الموظف المعني</label>
                  <select id="discEmpSelect" required onchange="updateDiscEmpCard()" class="w-full rounded-xl border border-slate-300 px-3 py-2.5 text-sm bg-white focus:outline-none focus:border-[#C59B27]"></select>
                </div>

                <div id="discEmpPreview" class="hidden bg-slate-50 border border-slate-200 rounded-xl p-2.5 text-[11px] text-slate-600 flex justify-between"></div>

                <div>
                  <label class="block text-xs font-bold text-slate-700 mb-1">نوع الإجراء (حسب صلاحياتك)</label>
                  <select id="discTypeSelect" required onchange="toggleDiscExtraInputs()" class="w-full rounded-xl border border-slate-300 px-3 py-2.5 text-sm bg-white focus:outline-none focus:border-[#C59B27]"></select>
                </div>

                <div id="discScoreBox" class="hidden">
                  <label class="block text-xs font-bold text-slate-700 mb-1">درجة التقييم (من 100)</label>
                  <input type="number" id="discScoreInput" min="0" max="100" value="92" class="w-full rounded-xl border border-slate-300 px-3 py-2 text-sm" />
                </div>

                <div id="discDelayBox" class="hidden">
                  <label class="block text-xs font-bold text-slate-700 mb-1">مدة التأخير (بالدقائق)</label>
                  <input type="number" id="discDelayInput" min="1" max="480" value="20" class="w-full rounded-xl border border-slate-300 px-3 py-2 text-sm" />
                </div>

                <div id="discAmountBox" class="hidden">
                  <label class="block text-xs font-bold text-slate-700 mb-1">المبلغ المالي (ريال)</label>
                  <input type="number" id="discAmountInput" min="0" value="5000" class="w-full rounded-xl border border-slate-300 px-3 py-2 text-sm" />
                </div>

                <div class="grid grid-cols-2 gap-3">
                  <div>
                    <label class="block text-xs font-bold text-slate-700 mb-1">التاريخ</label>
                    <input type="date" id="discDateInput" required class="w-full rounded-xl border border-slate-300 px-3 py-2 text-sm" />
                  </div>
                  <div>
                    <label class="block text-xs font-bold text-slate-700 mb-1">الأهمية</label>
                    <select id="discSeverityInput" class="w-full rounded-xl border border-slate-300 px-3 py-2 text-sm bg-white">
                      <option value="عادي">عادي</option>
                      <option value="متوسط">متوسط</option>
                      <option value="عاجل">عاجل</option>
                    </select>
                  </div>
                </div>

                <div>
                  <label class="block text-xs font-bold text-slate-700 mb-1">التفاصيل والمبررات</label>
                  <textarea id="discNotesInput" rows="3" required placeholder="اكتب تفاصيل الواقعة أو التقييم بوضوح..." class="w-full rounded-xl border border-slate-300 px-3 py-2 text-sm focus:outline-none focus:border-[#C59B27]"></textarea>
                </div>

                <button type="submit" class="w-full py-3 rounded-xl gold-gradient-btn font-black text-xs shadow-sm transition">
                  إرسال واعتماد في السجل
                </button>
              </form>
            </div>

            <!-- Right List: All Submitted Records -->
            <div class="lg:col-span-7 bg-white rounded-2xl border border-slate-200/80 shadow-xs p-5">
              <div class="flex flex-wrap items-center justify-between gap-2 pb-4 border-b border-slate-100 mb-4">
                <h3 class="font-black text-base text-slate-900">سجل الحركات والتقييمات المرفوعة</h3>
                <div class="flex items-center gap-2">
                  <select id="discFilterType" onchange="renderDisciplineRecords()" class="rounded-xl border border-slate-300 px-2.5 py-1.5 text-xs font-bold bg-white">
                    <option value="all">الكل</option>
                    <option value="مخالفة">المخالفات</option>
                    <option value="غياب">الغياب</option>
                    <option value="تأخير">التأخير</option>
                    <option value="تقييم">التقييمات</option>
                    <option value="مكافأة">المكافآت</option>
                    <option value="خصم مالي">الخصومات</option>
                  </select>
                  <button onclick="exportRecordsCsv()" class="px-3 py-1.5 rounded-xl bg-emerald-600 hover:bg-emerald-700 text-white text-xs font-bold">
                    تصدير CSV
                  </button>
                </div>
              </div>
              <div id="disciplineRecordsList" class="space-y-3 max-h-[600px] overflow-y-auto"></div>
            </div>
          </div>
        </section>

        <!-- =============================================================== -->
        <!-- PAGE 5: LEAVES & PERMISSIONS                                    -->
        <!-- =============================================================== -->
        <section id="page_leaves" class="workspace-page hidden">
          <div class="grid grid-cols-1 lg:grid-cols-12 gap-6">
            <div class="lg:col-span-5 bg-white rounded-2xl border border-slate-200/80 shadow-xs p-5 h-fit">
              <h3 class="font-black text-base text-slate-900 pb-3 border-b border-slate-100 mb-4">تقديم طلب إجازة لموظف</h3>
              <form onsubmit="submitLeaveForm(event)" class="space-y-3.5">
                <div>
                  <label class="block text-xs font-bold text-slate-700 mb-1">الموظف</label>
                  <select id="leaveEmployeeSelect" required class="w-full rounded-xl border border-slate-300 px-3 py-2.5 text-sm bg-white"></select>
                </div>
                <div class="grid grid-cols-2 gap-3">
                  <div>
                    <label class="block text-xs font-bold text-slate-700 mb-1">نوع الإجازة</label>
                    <select id="leaveKindSelect" class="w-full rounded-xl border border-slate-300 px-3 py-2 text-sm bg-white">
                      <option value="إجازة سنوية">إجازة سنوية</option>
                      <option value="إجازة مرضية">إجازة مرضية</option>
                      <option value="إجازة طارئة">إجازة طارئة</option>
                      <option value="بدون راتب">بدون راتب</option>
                    </select>
                  </div>
                  <div>
                    <label class="block text-xs font-bold text-slate-700 mb-1">عدد الأيام</label>
                    <input type="number" id="leaveDaysCount" min="1" max="60" value="3" required class="w-full rounded-xl border border-slate-300 px-3 py-2 text-sm" />
                  </div>
                </div>
                <div>
                  <label class="block text-xs font-bold text-slate-700 mb-1">تاريخ البداية</label>
                  <input type="date" id="leaveBeginDate" required class="w-full rounded-xl border border-slate-300 px-3 py-2 text-sm" />
                </div>
                <div>
                  <label class="block text-xs font-bold text-slate-700 mb-1">السبب</label>
                  <input type="text" id="leaveReasonText" required placeholder="مثال: ظروف عائلية" class="w-full rounded-xl border border-slate-300 px-3 py-2 text-sm" />
                </div>
                <button type="submit" class="w-full py-3 rounded-xl bg-[#090A0D] text-[#E2B842] font-black text-xs">
                  رفع طلب الإجازة
                </button>
              </form>
            </div>

            <div class="lg:col-span-7 bg-white rounded-2xl border border-slate-200/80 shadow-xs p-5">
              <h3 class="font-black text-base text-slate-900 pb-3 border-b border-slate-100 mb-4">سجل طلبات الإجازات</h3>
              <div id="leavesRecordsList" class="space-y-3"></div>
            </div>
          </div>
        </section>

        <!-- =============================================================== -->
        <!-- PAGE 6: AUTOMATED PAYROLL (HR)                                  -->
        <!-- =============================================================== -->
        <section id="page_payroll" class="workspace-page hidden">
          <div class="bg-white rounded-2xl border border-slate-200/80 shadow-xs p-5">
            <div class="flex flex-wrap items-center justify-between gap-3 pb-4 border-b border-slate-100 mb-5">
              <div>
                <h2 class="font-black text-lg text-slate-900">مسير الرواتب الشهري الآلي</h2>
                <p class="text-xs text-slate-500">يحتسب صافي الراتب تلقائياً (الأساسي + المكافآت المعتمدة - الخصومات وأيام الغياب المعتمدة)</p>
              </div>
              <button onclick="exportPayrollCsv()" class="px-4 py-2 rounded-xl bg-emerald-600 hover:bg-emerald-700 text-white font-bold text-xs flex items-center gap-1.5">
                <i class="fa-solid fa-file-excel"></i>
                <span>تصدير كشف الرواتب CSV</span>
              </button>
            </div>

            <div class="overflow-x-auto rounded-xl border border-slate-200">
              <table class="w-full text-right text-xs sm:text-sm">
                <thead class="bg-[#090A0D] text-[#E2B842]">
                  <tr>
                    <th class="py-3.5 px-4 font-bold">الرقم الوظيفي</th>
                    <th class="py-3.5 px-4 font-bold">الموظف</th>
                    <th class="py-3.5 px-4 font-bold">القسم والفرع</th>
                    <th class="py-3.5 px-4 font-bold">الأساسي</th>
                    <th class="py-3.5 px-4 font-bold text-emerald-400">المكافآت (+)</th>
                    <th class="py-3.5 px-4 font-bold text-red-400">الخصومات (-)</th>
                    <th class="py-3.5 px-4 font-bold">صافي المستحق</th>
                  </tr>
                </thead>
                <tbody id="payrollBody" class="divide-y divide-slate-200 bg-white"></tbody>
              </table>
            </div>
          </div>
        </section>

        <!-- =============================================================== -->
        <!-- PAGE 7: DEPARTMENT MANAGERS GOVERNANCE & CLONING (HR)           -->
        <!-- =============================================================== -->
        <section id="page_governance" class="workspace-page hidden space-y-6">
          <div class="bg-white rounded-2xl border border-slate-200/80 shadow-xs p-5">
            <div class="flex flex-col md:flex-row md:items-center justify-between gap-4 pb-5 border-b border-slate-100 mb-5">
              <div>
                <h2 class="font-black text-lg text-slate-900">حوكمة مسؤولي الأقسام وصلاحياتهم الدقيقة</h2>
                <p class="text-xs text-slate-500">اعتمد الحسابات الواردة، تحكم بصلاحيات كل مسؤول، أو استنسخ رابطاً مخصصاً لأي قسم</p>
              </div>
              <div class="flex flex-wrap gap-2">
                <button onclick="openModal('importRequestModal')" class="px-3.5 py-2 rounded-xl bg-slate-100 hover:bg-slate-200 text-slate-800 font-bold text-xs flex items-center gap-1.5">
                  <i class="fa-solid fa-file-import text-[#C59B27]"></i>
                  <span>استيراد طلب حساب وارد</span>
                </button>
                <button onclick="openModal('createManagerModal')" class="px-3.5 py-2 rounded-xl bg-emerald-600 hover:bg-emerald-700 text-white font-bold text-xs flex items-center gap-1.5">
                  <i class="fa-solid fa-user-plus"></i>
                  <span>إنشاء حساب مسؤول مباشرة</span>
                </button>
                <button onclick="openModal('cloneVersionModal')" class="px-3.5 py-2 rounded-xl gold-gradient-btn font-black text-xs flex items-center gap-1.5">
                  <i class="fa-solid fa-clone"></i>
                  <span>استنساخ رابط مخصص لقسم</span>
                </button>
              </div>
            </div>

            <div id="governanceManagersGrid" class="grid grid-cols-1 md:grid-cols-2 gap-4"></div>
          </div>
        </section>

        <!-- =============================================================== -->
        <!-- PAGE 8: BRANCHES, DEPARTMENTS & ANNOUNCEMENTS (HR)              -->
        <!-- =============================================================== -->
        <section id="page_organization" class="workspace-page hidden space-y-6">
          <div class="grid grid-cols-1 lg:grid-cols-3 gap-6">
            <!-- Branches -->
            <div class="bg-white rounded-2xl border border-slate-200/80 shadow-xs p-5">
              <h3 class="font-black text-base text-slate-900 mb-3">فروع الشركة</h3>
              <div class="flex gap-2 mb-4">
                <input type="text" id="addBranchInput" placeholder="اسم الفرع الجديد..." class="flex-1 rounded-xl border border-slate-300 px-3 py-2 text-xs" />
                <button onclick="createBranch()" class="px-3.5 py-2 rounded-xl bg-[#090A0D] text-[#E2B842] font-bold text-xs">إضافة</button>
              </div>
              <div id="orgBranchesList" class="space-y-2"></div>
            </div>

            <!-- Departments -->
            <div class="bg-white rounded-2xl border border-slate-200/80 shadow-xs p-5">
              <h3 class="font-black text-base text-slate-900 mb-3">الأقسام والإدارات</h3>
              <div class="flex gap-2 mb-4">
                <input type="text" id="addDeptInput" placeholder="اسم القسم الجديد..." class="flex-1 rounded-xl border border-slate-300 px-3 py-2 text-xs" />
                <button onclick="createDepartment()" class="px-3.5 py-2 rounded-xl bg-[#090A0D] text-[#E2B842] font-bold text-xs">إضافة</button>
              </div>
              <div id="orgDeptsList" class="space-y-2"></div>
            </div>

            <!-- Official Circulars -->
            <div class="bg-white rounded-2xl border border-slate-200/80 shadow-xs p-5">
              <h3 class="font-black text-base text-slate-900 mb-3">إصدار تعميم إداري</h3>
              <textarea id="orgAnnouncementInput" rows="4" placeholder="اكتب نص التعميم ليظهر في أعلى شاشة جميع الفروع والأقسام..." class="w-full rounded-xl border border-slate-300 p-3 text-xs mb-3 focus:outline-none focus:border-[#C59B27]"></textarea>
              <button onclick="sendAnnouncement()" class="w-full py-2.5 rounded-xl gold-gradient-btn font-black text-xs">
                نشر التعميم فوراً
              </button>
            </div>
          </div>
        </section>

      </main>
    </div>
  </div>

  <!-- ===================================================================== -->
  <!-- MODALS & DRAWERS (CLEAN, STRUCTURED, ZERO OVERLAPS)                   -->
  <!-- ===================================================================== -->

  <!-- MODAL: REGISTRATION EXPORT BRIDGE (FOR NEW DEPT MANAGERS) -->
  <div id="registerExportBridgeModal" class="no-print hidden fixed inset-0 z-50 bg-black/75 backdrop-blur-xs flex items-center justify-center p-4">
    <div class="bg-white rounded-3xl max-w-md w-full p-6 shadow-2xl border border-slate-200">
      <div class="flex items-center justify-between pb-3 border-b border-slate-100 mb-4">
        <h3 class="font-black text-base text-slate-900">تم تسجيل طلبك • خطوة الإرسال للموارد</
