"use strict";

const STORAGE_KEYS = {
  profile: "droneforge.web.profile.v1",
  builds: "droneforge.web.builds.v1",
  flights: "droneforge.web.flights.v1",
  progress: "droneforge.web.progress.v1"
};

const CATEGORY_KEYS = ["frame", "motor", "prop", "battery", "fc", "camera"];
const CATEGORY_SYMBOLS = {
  frame: "⬡",
  motor: "⚙",
  prop: "✦",
  battery: "▣",
  fc: "⌘",
  camera: "◎"
};

const TEXT = {
  en: {
    tagline: "Design. Tune. Fly.",
    offline: "Offline ready",
    storageProblem: "Browser storage is unavailable or contains invalid data. Saved builds and scores may not persist.",
    catalog: "Catalog",
    builder: "Builder",
    simulator: "Simulator",
    builds: "My Builds",
    profile: "Profile",
    catalogTitle: "Parts catalog",
    catalogDescription: "Browse the same 30 components as the Android app.",
    allCategories: "All categories",
    sortPrice: "Price: low to high",
    sortWeight: "Weight: low to high",
    partsFound: "{count} parts",
    category_frame: "Frame",
    category_motor: "Motor",
    category_prop: "Propeller",
    category_battery: "Battery",
    category_fc: "Flight controller",
    category_camera: "Camera",
    noParts: "No parts match this filter.",
    weight: "Weight",
    thrust: "Thrust / motor",
    capacity: "Capacity",
    builderTitle: "Build your drone",
    builderDescription: "Choose components and see the same estimated totals and compatibility checks as in DroneCalculator.",
    frame: "Frame",
    motor: "Motor (one per arm)",
    prop: "Propeller set",
    battery: "Battery",
    fc: "Flight controller",
    camera: "Camera (optional)",
    noCamera: "No camera",
    frameType: "Frame type",
    frameX: "X",
    frameH: "H",
    cinewhoop: "Cinewhoop",
    optionalModules: "Optional modules",
    gps: "GPS (+15 g, +20)",
    fpv: "FPV (+20 g, +25)",
    lights: "Lights",
    nightMode: "Night lighting (+10 g, +13)",
    motorPower: "Motor power",
    schedule: "Schedule a flight",
    buildName: "Build name",
    buildNamePlaceholder: "For example, SkyRacer",
    saveBuild: "Save build",
    chooseRequired: "Select a frame, motor, propeller, battery, and flight controller to calculate.",
    estimate: "Estimate only; the battery check assumes an 8C discharge rate.",
    totalWeight: "Total weight",
    totalThrust: "Total thrust",
    flightTime: "Flight time",
    totalPrice: "Total price",
    compatibility: "Compatibility",
    lowThrust: "Thrust is below twice the drone weight; there may not be enough power for a safe take-off.",
    weakBattery: "Battery may be too weak for the motors (estimated limit {limit} A vs. {draw} A).",
    compatible: "No obvious compatibility issues found.",
    savedBuild: "Build saved.",
    buildSaveError: "Could not save this build in browser storage.",
    buildsTitle: "Saved builds",
    buildsDescription: "Builds are stored in this browser on this device.",
    noBuilds: "No saved builds yet. Create one in the Builder.",
    rename: "Rename",
    delete: "Delete",
    exportTxt: "Export .txt",
    share: "Share",
    renamePrompt: "Enter a new build name:",
    deleteConfirm: "Delete this saved build?",
    renameEmpty: "Build name cannot be empty.",
    renamed: "Build renamed.",
    deleted: "Build deleted.",
    exported: "Report downloaded.",
    shareCopied: "Share is unavailable; report copied to clipboard.",
    shareError: "Could not share or copy the build report.",
    buildParts: "Frame {frame} · Motor {motor} · Battery {battery}",
    created: "Created",
    score: "Score",
    simTitle: "Flight simulator",
    simDescription: "Hold the canvas or press Space / ↑ to climb. Avoid the gates and try to beat your best score.",
    startFlight: "Start flight",
    resumeFlight: "Resume flight",
    restartFlight: "Fly again",
    pauseFlight: "Pause",
    touchHint: "Hold / press to climb",
    chooseBuild: "Use build (motor power)",
    noBuildAssociation: "No build association",
    scoreLabel: "Score: {score}",
    gameOver: "Flight ended",
    gameResult: "Flight saved: {score} points",
    gameStorageError: "Could not save the flight result.",
    droneModel: "3D drone preview",
    autoRotate: "Auto-rotate",
    resetView: "Reset view",
    profileTitle: "Pilot profile",
    profileDescription: "Preferences and achievements are saved locally in this browser.",
    pilotName: "Pilot name",
    saveName: "Save name",
    nameSaved: "Pilot name saved.",
    theme: "Dark theme",
    language: "Language",
    experience: "Experience",
    toNextLevel: "{xp} / {next} XP to next level",
    maxLevel: "{xp} XP · maximum level",
    level_rookie: "Rookie",
    level_pilot: "Pilot",
    level_ace: "Ace",
    achievements: "Achievements",
    achievementFirst: "First build",
    achievementFive: "5 builds",
    achievementScore: "Score 1,000 in one flight",
    achievementGuide: "Read the assembly guide",
    locked: "Locked",
    unlocked: "Unlocked",
    leaderboard: "Flight leaderboard",
    noScores: "No flight records yet. Start a flight in Simulator.",
    points: "pts",
    readGuide: "Assembly guide",
    guideTitle: "Quick assembly and safety notes",
    guideText: "Choose a frame that fits your propellers. Use four matching motors and verify the battery voltage and discharge rating. Secure propellers only after configuration checks. The values in this learning simulator are estimates, not real flight-safety advice.",
    markRead: "Mark guide as read",
    guideRead: "Guide achievement unlocked.",
    firstBuildUnlocked: "Achievement unlocked: First build",
    fiveBuildsUnlocked: "Achievement unlocked: 5 builds",
    scoreUnlocked: "Achievement unlocked: 1,000 points in one flight",
    tutorialUnlocked: "Achievement unlocked: Assembly guide read",
    shareTitle: "DroneForge build report",
    untitled: "Drone build",
    noSchedule: "Not scheduled",
    units: "units",
    flightSaved: "Flight saved to local leaderboard.",
    language_en: "English",
    language_ru: "Русский",
    language_kk: "Қазақша"
  },
  ru: {
    tagline: "Проектируй. Настраивай. Летай.",
    offline: "Работает офлайн",
    storageProblem: "Хранилище браузера недоступно или содержит некорректные данные. Сборки и результаты могут не сохраниться.",
    catalog: "Каталог",
    builder: "Конструктор",
    simulator: "Симулятор",
    builds: "Мои сборки",
    profile: "Профиль",
    catalogTitle: "Каталог деталей",
    catalogDescription: "Те же 30 деталей, что и в Android-приложении.",
    allCategories: "Все категории",
    sortPrice: "Цена: сначала дешевле",
    sortWeight: "Вес: сначала легче",
    partsFound: "Деталей: {count}",
    category_frame: "Рама",
    category_motor: "Мотор",
    category_prop: "Пропеллер",
    category_battery: "Аккумулятор",
    category_fc: "Полётный контроллер",
    category_camera: "Камера",
    noParts: "По этому фильтру деталей нет.",
    weight: "Вес",
    thrust: "Тяга / мотор",
    capacity: "Ёмкость",
    builderTitle: "Соберите дрон",
    builderDescription: "Выберите детали и получите те же расчёты и проверки совместимости, что и в DroneCalculator.",
    frame: "Рама",
    motor: "Мотор (по одному на луч)",
    prop: "Набор пропеллеров",
    battery: "Аккумулятор",
    fc: "Полётный контроллер",
    camera: "Камера (необязательно)",
    noCamera: "Без камеры",
    frameType: "Тип рамы",
    frameX: "X",
    frameH: "H",
    cinewhoop: "Cinewhoop",
    optionalModules: "Дополнительные модули",
    gps: "GPS (+15 г, +20)",
    fpv: "FPV (+20 г, +25)",
    lights: "Подсветка",
    nightMode: "Ночная подсветка (+10 г, +13)",
    motorPower: "Мощность моторов",
    schedule: "Запланировать полёт",
    buildName: "Название сборки",
    buildNamePlaceholder: "Например, SkyRacer",
    saveBuild: "Сохранить сборку",
    chooseRequired: "Для расчёта выберите раму, мотор, пропеллер, аккумулятор и контроллер.",
    estimate: "Расчёт приблизительный; для проверки батареи принято условное значение разряда 8C.",
    totalWeight: "Общий вес",
    totalThrust: "Суммарная тяга",
    flightTime: "Время полёта",
    totalPrice: "Общая цена",
    compatibility: "Совместимость",
    lowThrust: "Тяга меньше двойного веса дрона — мощности может не хватить для безопасного взлёта.",
    weakBattery: "Батарея может быть слабой для моторов (лимит {limit} А, расчётный ток {draw} А).",
    compatible: "Явных проблем совместимости не найдено.",
    savedBuild: "Сборка сохранена.",
    buildSaveError: "Не удалось сохранить сборку в хранилище браузера.",
    buildsTitle: "Сохранённые сборки",
    buildsDescription: "Сборки хранятся в этом браузере на этом устройстве.",
    noBuilds: "Сохранённых сборок пока нет. Создайте сборку в конструкторе.",
    rename: "Переименовать",
    delete: "Удалить",
    exportTxt: "Экспорт .txt",
    share: "Поделиться",
    renamePrompt: "Введите новое название сборки:",
    deleteConfirm: "Удалить эту сборку?",
    renameEmpty: "Название сборки не может быть пустым.",
    renamed: "Сборка переименована.",
    deleted: "Сборка удалена.",
    exported: "Отчёт скачан.",
    shareCopied: "Поделиться не удалось; отчёт скопирован в буфер обмена.",
    shareError: "Не удалось поделиться сборкой или скопировать отчёт.",
    buildParts: "Рама {frame} · Мотор {motor} · Аккумулятор {battery}",
    created: "Создано",
    score: "Счёт",
    simTitle: "Симулятор полёта",
    simDescription: "Удерживайте холст или нажмите Space / ↑, чтобы набирать высоту. Обходите препятствия и улучшайте результат.",
    startFlight: "Начать полёт",
    resumeFlight: "Продолжить полёт",
    restartFlight: "Лететь ещё раз",
    pauseFlight: "Пауза",
    touchHint: "Удерживайте / нажмите, чтобы подняться",
    chooseBuild: "Сборка (мощность моторов)",
    noBuildAssociation: "Без привязки к сборке",
    scoreLabel: "Счёт: {score}",
    gameOver: "Полёт завершён",
    gameResult: "Результат сохранён: {score} очков",
    gameStorageError: "Не удалось сохранить результат полёта.",
    droneModel: "Предпросмотр 3D-дрона",
    autoRotate: "Авто-вращение",
    resetView: "Сбросить вид",
    profileTitle: "Профиль пилота",
    profileDescription: "Настройки и достижения сохраняются в этом браузере.",
    pilotName: "Имя пилота",
    saveName: "Сохранить имя",
    nameSaved: "Имя пилота сохранено.",
    theme: "Тёмная тема",
    language: "Язык",
    experience: "Опыт",
    toNextLevel: "До следующего уровня: {xp} / {next} XP",
    maxLevel: "{xp} XP · максимальный уровень",
    level_rookie: "Новичок",
    level_pilot: "Пилот",
    level_ace: "Ас",
    achievements: "Достижения",
    achievementFirst: "Первая сборка",
    achievementFive: "5 сборок",
    achievementScore: "1000 очков за один полёт",
    achievementGuide: "Прочитал руководство по сборке",
    locked: "Не получено",
    unlocked: "Получено",
    leaderboard: "Таблица лидеров",
    noScores: "Записей пока нет. Начните полёт в симуляторе.",
    points: "очк.",
    readGuide: "Руководство по сборке",
    guideTitle: "Краткое руководство и безопасность",
    guideText: "Подбирайте раму под размер пропеллеров. Используйте четыре одинаковых мотора и проверяйте напряжение и ток разряда батареи. Устанавливайте пропеллеры только после проверки конфигурации. Значения симулятора учебные и не являются рекомендацией по безопасности реального полёта.",
    markRead: "Отметить как прочитанное",
    guideRead: "Получено достижение за руководство.",
    firstBuildUnlocked: "Достижение получено: Первая сборка",
    fiveBuildsUnlocked: "Достижение получено: 5 сборок",
    scoreUnlocked: "Достижение получено: 1000 очков за полёт",
    tutorialUnlocked: "Достижение получено: руководство прочитано",
    shareTitle: "Отчёт о сборке DroneForge",
    untitled: "Сборка дрона",
    noSchedule: "Не запланирован",
    units: "у.е.",
    flightSaved: "Результат добавлен в локальную таблицу лидеров.",
    language_en: "English",
    language_ru: "Русский",
    language_kk: "Қазақша"
  },
  kk: {
    tagline: "Жобала. Бапта. Ұшыр.",
    offline: "Офлайн жұмыс істейді",
    storageProblem: "Браузер қоймасы қолжетімсіз немесе деректері қате. Жинақтар мен нәтижелер сақталмауы мүмкін.",
    catalog: "Каталог",
    builder: "Құрастырғыш",
    simulator: "Симулятор",
    builds: "Жинақтарым",
    profile: "Профиль",
    catalogTitle: "Бөлшектер каталогы",
    catalogDescription: "Android қолданбасындағы 30 бөлшек те осында бар.",
    allCategories: "Барлық санат",
    sortPrice: "Бағасы: арзаны бірінші",
    sortWeight: "Салмағы: жеңілі бірінші",
    partsFound: "Бөлшек саны: {count}",
    category_frame: "Рама",
    category_motor: "Қозғалтқыш",
    category_prop: "Пропеллер",
    category_battery: "Аккумулятор",
    category_fc: "Ұшу контроллері",
    category_camera: "Камера",
    noParts: "Бұл сүзгі бойынша бөлшек жоқ.",
    weight: "Салмағы",
    thrust: "Тарту күші / мотор",
    capacity: "Сыйымдылығы",
    builderTitle: "Дронды құрастыру",
    builderDescription: "Бөлшектерді таңдаңыз. Есеп пен үйлесімділікті тексеру Android DroneCalculator логикасымен бірдей.",
    frame: "Рама",
    motor: "Қозғалтқыш (әр сәулеге біреу)",
    prop: "Пропеллер жинағы",
    battery: "Аккумулятор",
    fc: "Ұшу контроллері",
    camera: "Камера (міндетті емес)",
    noCamera: "Камерасыз",
    frameType: "Рама түрі",
    frameX: "X",
    frameH: "H",
    cinewhoop: "Cinewhoop",
    optionalModules: "Қосымша модульдер",
    gps: "GPS (+15 г, +20)",
    fpv: "FPV (+20 г, +25)",
    lights: "Жарық",
    nightMode: "Түнгі жарық (+10 г, +13)",
    motorPower: "Қозғалтқыш қуаты",
    schedule: "Ұшуды жоспарлау",
    buildName: "Жинақ атауы",
    buildNamePlaceholder: "Мысалы, SkyRacer",
    saveBuild: "Жинақты сақтау",
    chooseRequired: "Есептеу үшін рама, қозғалтқыш, пропеллер, аккумулятор және контроллерді таңдаңыз.",
    estimate: "Бұл — шамамен есеп; аккумуляторды тексергенде 8C разряд мәні алынады.",
    totalWeight: "Жалпы салмағы",
    totalThrust: "Жалпы тарту күші",
    flightTime: "Ұшу уақыты",
    totalPrice: "Жалпы бағасы",
    compatibility: "Үйлесімділігі",
    lowThrust: "Тарту күші дрон салмағынан екі есе аз — қауіпсіз ұшуға қуат жетпеуі мүмкін.",
    weakBattery: "Аккумулятор қозғалтқыштарға әлсіз болуы мүмкін (лимит {limit} А, есептік ток {draw} А).",
    compatible: "Айқын үйлесімділік мәселелері табылмады.",
    savedBuild: "Жинақ сақталды.",
    buildSaveError: "Жинақты браузер қоймасына сақтау мүмкін болмады.",
    buildsTitle: "Сақталған жинақтар",
    buildsDescription: "Жинақтар осы құрылғының браузерінде сақталады.",
    noBuilds: "Әзірше жинақ жоқ. Құрастырғышта жаңа жинақ жасаңыз.",
    rename: "Атауын өзгерту",
    delete: "Жою",
    exportTxt: ".txt экспорттау",
    share: "Бөлісу",
    renamePrompt: "Жинақтың жаңа атауын енгізіңіз:",
    deleteConfirm: "Осы жинақ жойылсын ба?",
    renameEmpty: "Жинақ атауы бос болмауы керек.",
    renamed: "Жинақ атауы өзгертілді.",
    deleted: "Жинақ жойылды.",
    exported: "Есеп жүктелді.",
    shareCopied: "Бөлісу қолжетімсіз; есеп алмасу буферіне көшірілді.",
    shareError: "Жинақты бөлісу немесе есепті көшіру мүмкін болмады.",
    buildParts: "Рама {frame} · Қозғалтқыш {motor} · Аккумулятор {battery}",
    created: "Жасалған күні",
    score: "Ұпай",
    simTitle: "Ұшу симуляторы",
    simDescription: "Көтерілу үшін холстты басып ұстап тұрыңыз немесе Space / ↑ пернесін басыңыз. Кедергілерден өтіп, ұпайды көбейтіңіз.",
    startFlight: "Ұшуды бастау",
    resumeFlight: "Ұшуды жалғастыру",
    restartFlight: "Қайта ұшу",
    pauseFlight: "Үзіліс",
    touchHint: "Көтерілу үшін басып ұстаңыз",
    chooseBuild: "Жинақ (қозғалтқыш қуаты)",
    noBuildAssociation: "Жинаққа тіркелмеген",
    scoreLabel: "Ұпай: {score}",
    gameOver: "Ұшу аяқталды",
    gameResult: "Нәтиже сақталды: {score} ұпай",
    gameStorageError: "Ұшу нәтижесін сақтау мүмкін болмады.",
    droneModel: "Дронның 3D көрінісі",
    autoRotate: "Автоматты айналдыру",
    resetView: "Көріністі қалпына келтіру",
    profileTitle: "Ұшқыш профилі",
    profileDescription: "Баптаулар мен жетістіктер осы браузерде сақталады.",
    pilotName: "Ұшқыштың аты",
    saveName: "Атын сақтау",
    nameSaved: "Ұшқыштың аты сақталды.",
    theme: "Қараңғы тақырып",
    language: "Тіл",
    experience: "Тәжірибе",
    toNextLevel: "Келесі деңгейге дейін: {xp} / {next} XP",
    maxLevel: "{xp} XP · ең жоғары деңгей",
    level_rookie: "Жаңадан бастаушы",
    level_pilot: "Ұшқыш",
    level_ace: "Ас",
    achievements: "Жетістіктер",
    achievementFirst: "Алғашқы жинақ",
    achievementFive: "5 жинақ",
    achievementScore: "Бір ұшуда 1000 ұпай",
    achievementGuide: "Құрастыру нұсқаулығын оқыды",
    locked: "Алынбаған",
    unlocked: "Алынған",
    leaderboard: "Ұшу көшбасшылары",
    noScores: "Әзірше нәтиже жоқ. Симуляторда ұшып көріңіз.",
    points: "ұпай",
    readGuide: "Құрастыру нұсқаулығы",
    guideTitle: "Қысқаша құрастыру және қауіпсіздік нұсқаулығы",
    guideText: "Пропеллер өлшеміне сай рама таңдаңыз. Төрт бірдей қозғалтқыш қолданып, аккумулятор кернеуі мен разряд тогын тексеріңіз. Пропеллерлерді конфигурацияны тексергеннен кейін ғана бекітіңіз. Бұл оқу симуляторының мәндері шамамен берілген және нақты ұшу қауіпсіздігі туралы кеңес емес.",
    markRead: "Оқылған деп белгілеу",
    guideRead: "Нұсқаулық жетістігі ашылды.",
    firstBuildUnlocked: "Жетістік ашылды: Алғашқы жинақ",
    fiveBuildsUnlocked: "Жетістік ашылды: 5 жинақ",
    scoreUnlocked: "Жетістік ашылды: бір ұшуда 1000 ұпай",
    tutorialUnlocked: "Жетістік ашылды: нұсқаулық оқылды",
    shareTitle: "DroneForge жинақ есебі",
    untitled: "Дрон жинағы",
    noSchedule: "Жоспарланбаған",
    units: "бірлік",
    flightSaved: "Нәтиже жергілікті көшбасшылар кестесіне қосылды.",
    language_en: "English",
    language_ru: "Русский",
    language_kk: "Қазақша"
  }
};

const app = document.getElementById("app");
const state = {
  language: "en",
  theme: "light",
  activeTab: "catalog",
  pilotName: "",
  parts: [],
  catalogFilter: "all",
  catalogSort: "price",
  builds: [],
  flights: [],
  progress: {
    xp: 0,
    totalBuilds: 0,
    achievements: {
      firstBuild: false,
      fiveBuilds: false,
      score: false,
      guide: false
    }
  },
  builder: {
    selected: {},
    frameType: "X",
    gps: false,
    fpv: false,
    lights: false,
    nightMode: false,
    power: 70,
    schedule: ""
  },
  game: {
    running: false,
    started: false,
    over: false,
    recorded: false,
    touching: false,
    score: 0,
    elapsed: 0,
    droneY: 0.5,
    velocity: 0,
    obstacles: [],
    width: 0,
    height: 0,
    lastFrame: 0,
    buildId: "",
    motorPower: 70
  },
  drone3d: {
    angle: 0,
    autoRotate: true
  },
  storageProblem: false,
  pendingToast: ""
};

let partsLoaded = false;
let simFrame = 0;
let simLoopToken = 0;
let toastTimer = 0;
let resizeTimer = 0;

function tr(key, values = {}) {
  const language = TEXT[state.language] || TEXT.en;
  const template = language[key] || TEXT.en[key] || key;
  return template.replace(/\{([a-zA-Z0-9_]+)\}/g, (_, name) =>
    Object.prototype.hasOwnProperty.call(values, name) ? String(values[name]) : ""
  );
}

function escapeHtml(value) {
  return String(value ?? "").replace(/[&<>"']/g, (character) => ({
    "&": "&amp;",
    "<": "&lt;",
    ">": "&gt;",
    "\"": "&quot;",
    "'": "&#39;"
  })[character]);
}

function loadStore(key, fallback) {
  try {
    const raw = localStorage.getItem(key);
    return raw === null ? fallback : JSON.parse(raw);
  } catch (error) {
    state.storageProblem = true;
    console.warn("DroneForge storage read failed:", error);
    return fallback;
  }
}

function saveStore(key, value) {
  try {
    localStorage.setItem(key, JSON.stringify(value));
    return true;
  } catch (error) {
    state.storageProblem = true;
    console.error("DroneForge storage write failed:", error);
    notify(tr("storageProblem"));
    return false;
  }
}

function loadPreferences() {
  const profile = loadStore(STORAGE_KEYS.profile, {});
  const builds = loadStore(STORAGE_KEYS.builds, []);
  const flights = loadStore(STORAGE_KEYS.flights, []);
  const progress = loadStore(STORAGE_KEYS.progress, state.progress);
  state.language = ["en", "ru", "kk"].includes(profile.language)
    ? profile.language
    : "en";
  state.theme = profile.theme === "dark" ? "dark" : "light";
  state.pilotName = typeof profile.pilotName === "string" ? profile.pilotName : "";
  state.builds = Array.isArray(builds) ? builds : [];
  state.flights = Array.isArray(flights) ? flights : [];
  if (progress && typeof progress === "object") {
    state.progress = {
      xp: Math.max(0, Number(progress.xp) || 0),
      totalBuilds: Math.max(0, Number(progress.totalBuilds) || 0),
      achievements: {
        firstBuild: Boolean(progress.achievements?.firstBuild),
        fiveBuilds: Boolean(progress.achievements?.fiveBuilds),
        score: Boolean(progress.achievements?.score),
        guide: Boolean(progress.achievements?.guide)
      }
    };
  }
}

function saveProfile() {
  return saveStore(STORAGE_KEYS.profile, {
    language: state.language,
    theme: state.theme,
    pilotName: state.pilotName
  });
}

function formatNumber(value, digits = 1) {
  try {
    return new Intl.NumberFormat(state.language, {
      maximumFractionDigits: digits,
      minimumFractionDigits: digits
    }).format(Number(value) || 0);
  } catch {
    return Number(value || 0).toFixed(digits);
  }
}

function formatPrice(value) {
  return `${formatNumber(value, 2)} ${tr("units")}`;
}

function categoryName(category) {
  return tr(`category_${category}`);
}

function getPart(id) {
  return state.parts.find((part) => part.id === Number(id)) || null;
}

function allBuilds() {
  return Array.isArray(state.builds) ? state.builds : [];
}

function allFlights() {
  return Array.isArray(state.flights) ? state.flights : [];
}

function notify(message) {
  const host = document.getElementById("toast-region");
  if (!host) {
    state.pendingToast = message;
    return;
  }
  host.textContent = message;
  host.classList.add("toast");
  window.clearTimeout(toastTimer);
  toastTimer = window.setTimeout(() => {
    host.textContent = "";
    host.className = "";
  }, 3200);
}

function unlockAchievement(key) {
  if (state.progress.achievements[key]) {
    return false;
  }
  state.progress.achievements[key] = true;
  return true;
}

function saveProgress() {
  return saveStore(STORAGE_KEYS.progress, state.progress);
}

function recordBuild() {
  state.progress.totalBuilds += 1;
  state.progress.xp += 100;
  const messages = [];
  if (unlockAchievement("firstBuild")) {
    messages.push(tr("firstBuildUnlocked"));
  }
  if (state.progress.totalBuilds >= 5 && unlockAchievement("fiveBuilds")) {
    messages.push(tr("fiveBuildsUnlocked"));
  }
  saveProgress();
  return messages;
}

function recordFlight(score, buildId) {
  const playedAt = new Date().toISOString();
  const flight = {
    id: `${Date.now()}-${Math.random().toString(16).slice(2, 8)}`,
    buildId: buildId || "",
    pilotName: state.pilotName.trim() || tr("pilotName"),
    score,
    playedAt
  };
  state.flights = [...allFlights(), flight]
    .sort((left, right) => right.score - left.score)
    .slice(0, 100);
  state.progress.xp += score;
  const messages = [];
  if (score >= 1000) {
    if (unlockAchievement("score")) {
      messages.push(tr("scoreUnlocked"));
    }
  }
  const flightsSaved = saveStore(STORAGE_KEYS.flights, state.flights);
  const progressSaved = saveProgress();
  return { flight, messages, saved: flightsSaved && progressSaved };
}

function recordGuideRead() {
  if (!unlockAchievement("guide")) return null;
  state.progress.xp += 50;
  return saveProgress();
}

function levelInfo() {
  const xp = state.progress.xp;
  if (xp >= 1500) {
    return { name: tr("level_ace"), progress: 100, next: 1500, max: true };
  }
  const start = xp >= 500 ? 500 : 0;
  const next = xp >= 500 ? 1500 : 500;
  return {
    name: xp >= 500 ? tr("level_pilot") : tr("level_rookie"),
    progress: Math.max(0, Math.min(100, ((xp - start) / (next - start)) * 100)),
    next,
    max: false
  };
}

function saveBuild() {
  const calculation = calculateBuild();
  if (!calculation) {
    notify(tr("chooseRequired"));
    return;
  }

  const form = document.getElementById("build-name");
  const requestedName = form?.value.trim();
  const name = requestedName || `${tr("untitled")} ${state.progress.totalBuilds + 1}`;
  const selected = Object.fromEntries(
    CATEGORY_KEYS.map((key) => [key, Number(state.builder.selected[key]) || 0])
  );
  const build = {
    id: `${Date.now()}-${Math.random().toString(16).slice(2, 7)}`,
    name,
    createdAt: new Date().toISOString(),
    selected,
    frameType: state.builder.frameType,
    motorPower: state.builder.power,
    gps: state.builder.gps,
    fpv: state.builder.fpv,
    lights: state.builder.lights,
    nightMode: state.builder.nightMode,
    schedule: state.builder.schedule,
    totalWeight: calculation.totalWeight,
    totalThrust: calculation.totalThrust,
    totalPrice: calculation.totalPrice,
    flightTimeMin: calculation.flightTimeMin
  };
  const nextBuilds = [...allBuilds(), build];
  if (!saveStore(STORAGE_KEYS.builds, nextBuilds)) {
    notify(tr("buildSaveError"));
    return;
  }
  state.builds = nextBuilds;
  const achievementMessages = recordBuild();
  render();
  notify([...achievementMessages, tr("savedBuild")].join(" "));
}

function calculateBuild() {
  const selected = {};
  for (const key of CATEGORY_KEYS) {
    selected[key] = getPart(state.builder.selected[key]);
  }
  if (!selected.frame || !selected.motor || !selected.prop
      || !selected.battery || !selected.fc) {
    return null;
  }

  let extraWeight = 0;
  let extraPrice = 0;
  if (state.builder.gps) {
    extraWeight += 15;
    extraPrice += 20;
  }
  if (state.builder.fpv) {
    extraWeight += 20;
    extraPrice += 25;
  }
  if (state.builder.lights) {
    extraWeight += state.builder.nightMode ? 10 : 8;
    extraPrice += state.builder.nightMode ? 13 : 10;
  }

  const totalWeight = selected.frame.weightG
    + selected.motor.weightG * 4
    + selected.prop.weightG
    + selected.battery.weightG
    + selected.fc.weightG
    + (selected.camera?.weightG || 0)
    + extraWeight;
  const totalPrice = selected.frame.price
    + selected.motor.price * 4
    + selected.prop.price
    + selected.battery.price
    + selected.fc.price
    + (selected.camera?.price || 0)
    + extraPrice;
  const power = Math.max(0, Math.min(100, Number(state.builder.power) || 0));
  const maximumThrust = selected.motor.thrustG * 4;
  const totalThrust = maximumThrust * power / 100;
  const estimatedCurrentA = 0.4 + totalThrust * 0.004 + totalWeight * 0.0005;
  const flightTimeMin = selected.battery.capacityMah / 1000 / estimatedCurrentA * 60;
  const warnings = [];
  if (totalThrust < totalWeight * 2) {
    warnings.push({ kind: "error", text: tr("lowThrust") });
  }
  const estimatedMotorCurrentA = maximumThrust * 0.01;
  const estimatedBatteryLimitA = selected.battery.capacityMah / 1000 * 8;
  if (estimatedMotorCurrentA > estimatedBatteryLimitA) {
    warnings.push({
      kind: "warning",
      text: tr("weakBattery", {
        limit: formatNumber(estimatedBatteryLimitA, 1),
        draw: formatNumber(estimatedMotorCurrentA, 1)
      })
    });
  }
  if (warnings.length === 0) {
    warnings.push({ kind: "ok", text: tr("compatible") });
  }
  return {
    selected,
    totalWeight,
    totalThrust,
    totalPrice,
    flightTimeMin,
    warnings
  };
}

function renderHeader() {
  return `
    <header class="topbar">
      <div class="brand">
        <div class="brand-mark" aria-hidden="true">✦</div>
        <div>
          <p class="brand-name">DroneForge</p>
          <p class="brand-subtitle">${escapeHtml(tr("tagline"))}</p>
        </div>
      </div>
      <div class="topbar-right">
        <span class="offline-pill"><span class="offline-dot"></span>${escapeHtml(tr("offline"))}</span>
      </div>
    </header>`;
}

function renderNav() {
  const items = [
    ["catalog", "⌕"],
    ["builder", "⚒"],
    ["simulator", "➤"],
    ["builds", "▤"],
    ["profile", "●"]
  ];
  return `<nav class="bottom-nav" aria-label="${escapeHtml(tr("profile"))}">
    ${items.map(([key, icon]) => `
      <button class="nav-button ${state.activeTab === key ? "active" : ""}"
          type="button" data-tab="${key}"
          aria-current="${state.activeTab === key ? "page" : "false"}">
        <span class="nav-icon" aria-hidden="true">${icon}</span>
        <span>${escapeHtml(tr(key))}</span>
      </button>`).join("")}
  </nav>`;
}

function pageHeading(title, description, eyebrow = "DroneForge") {
  return `<div class="page-heading">
    <div>
      <p class="eyebrow">${escapeHtml(eyebrow)}</p>
      <h1>${escapeHtml(title)}</h1>
      <p class="page-description">${escapeHtml(description)}</p>
    </div>
  </div>`;
}

function renderCatalog() {
  const filtered = state.parts
    .filter((part) => state.catalogFilter === "all" || part.category === state.catalogFilter)
    .sort((left, right) => state.catalogSort === "price"
      ? left.price - right.price
      : left.weightG - right.weightG);
  return `
    ${pageHeading(tr("catalogTitle"), tr("catalogDescription"), tr("catalog"))}
    <div class="toolbar">
      <label class="toolbar-control">
        <span class="toolbar-label">${escapeHtml(tr("allCategories"))}</span>
        <select id="catalog-filter">
          <option value="all">${escapeHtml(tr("allCategories"))}</option>
          ${CATEGORY_KEYS.map((key) => `<option value="${key}" ${state.catalogFilter === key ? "selected" : ""}>${escapeHtml(categoryName(key))}</option>`).join("")}
        </select>
      </label>
      <label class="toolbar-control">
        <span class="toolbar-label">${escapeHtml(tr("sortPrice"))}</span>
        <select id="catalog-sort">
          <option value="price" ${state.catalogSort === "price" ? "selected" : ""}>${escapeHtml(tr("sortPrice"))}</option>
          <option value="weight" ${state.catalogSort === "weight" ? "selected" : ""}>${escapeHtml(tr("sortWeight"))}</option>
        </select>
      </label>
      <span class="muted">${escapeHtml(tr("partsFound", { count: filtered.length }))}</span>
    </div>
    <div class="part-grid">
      ${filtered.length ? filtered.map((part) => `
        <article class="part-card">
          <div class="part-symbol" aria-hidden="true">${CATEGORY_SYMBOLS[part.category] || "◇"}</div>
          <div class="part-info">
            <span class="part-category">${escapeHtml(categoryName(part.category))}</span>
            <h2 class="part-name">${escapeHtml(part.name)}</h2>
            <div class="part-meta">
              <span class="part-price">${escapeHtml(formatPrice(part.price))}</span>
              <span>${escapeHtml(tr("weight"))}: ${escapeHtml(formatNumber(part.weightG))} g</span>
              ${part.thrustG ? `<span>${escapeHtml(tr("thrust"))}: ${escapeHtml(formatNumber(part.thrustG, 0))} g</span>` : ""}
              ${part.capacityMah ? `<span>${escapeHtml(tr("capacity"))}: ${escapeHtml(formatNumber(part.capacityMah, 0))} mAh</span>` : ""}
            </div>
          </div>
        </article>`).join("") : `<div class="empty-state">${escapeHtml(tr("noParts"))}</div>`}
    </div>`;
}

function renderPartOptions(category, selectedId, optional = false) {
  const options = state.parts.filter((part) => part.category === category);
  return `
    ${optional ? `<option value="">${escapeHtml(tr("noCamera"))}</option>` : ""}
    ${options.map((part) => `<option value="${part.id}" ${Number(selectedId) === part.id ? "selected" : ""}>${escapeHtml(part.name)} · ${escapeHtml(formatPrice(part.price))}</option>`).join("")}`;
}

function renderBuilder() {
  const calc = calculateBuild();
  const categories = [
    ["frame", "frame", false],
    ["motor", "motor", false],
    ["prop", "prop", false],
    ["battery", "battery", false],
    ["fc", "fc", false],
    ["camera", "camera", true]
  ];
  return `
    ${pageHeading(tr("builderTitle"), tr("builderDescription"), tr("builder"))}
    <div class="builder-grid">
      <section class="panel form-stack">
        <div class="component-grid">
          ${categories.map(([category, label, optional]) => `
            <label class="field">
              <span class="field-label">${escapeHtml(tr(label))}</span>
              <select data-part-category="${category}">
                ${renderPartOptions(category, state.builder.selected[category], optional)}
              </select>
            </label>`).join("")}
        </div>
        <fieldset class="field">
          <legend class="field-label">${escapeHtml(tr("frameType"))}</legend>
          <div class="radio-row">
            ${[
              ["X", tr("frameX")],
              ["H", tr("frameH")],
              ["Cinewhoop", tr("cinewhoop")]
            ].map(([value, label]) => `
              <label class="choice">
                <input type="radio" name="frame-type" value="${value}" ${state.builder.frameType === value ? "checked" : ""}>
                ${escapeHtml(label)}
              </label>`).join("")}
          </div>
        </fieldset>
        <div>
          <span class="field-label">${escapeHtml(tr("optionalModules"))}</span>
          <div class="check-grid">
            <label class="choice"><input type="checkbox" data-module="gps" ${state.builder.gps ? "checked" : ""}>${escapeHtml(tr("gps"))}</label>
            <label class="choice"><input type="checkbox" data-module="fpv" ${state.builder.fpv ? "checked" : ""}>${escapeHtml(tr("fpv"))}</label>
            <label class="choice"><input type="checkbox" data-module="lights" ${state.builder.lights ? "checked" : ""}>${escapeHtml(tr("lights"))}</label>
            <label class="choice"><input type="checkbox" data-module="nightMode" ${state.builder.nightMode ? "checked" : ""} ${state.builder.lights ? "" : "disabled"}>${escapeHtml(tr("nightMode"))}</label>
          </div>
        </div>
        <label class="field">
          <span class="range-heading">
            <span class="field-label">${escapeHtml(tr("motorPower"))}</span>
            <output id="power-value">${state.builder.power}%</output>
          </span>
          <input id="motor-power" type="range" min="0" max="100" step="1" value="${state.builder.power}">
        </label>
        <label class="field">
          <span class="field-label">${escapeHtml(tr("schedule"))}</span>
          <input id="flight-schedule" type="datetime-local" value="${escapeHtml(state.builder.schedule)}">
        </label>
        <label class="field">
          <span class="field-label">${escapeHtml(tr("buildName"))}</span>
          <input id="build-name" type="text" maxlength="60" placeholder="${escapeHtml(tr("buildNamePlaceholder"))}">
        </label>
        <p class="inline-help">${escapeHtml(tr("estimate"))}</p>
        <button type="button" data-action="save-build">${escapeHtml(tr("saveBuild"))}</button>
      </section>
      ${renderCalculation(calc)}
    </div>`;
}

function renderCalculation(calc) {
  if (!calc) {
    return `<aside class="summary-card" id="builder-summary">
      <div class="summary-heading"><h2>${escapeHtml(tr("compatibility"))}</h2><span class="part-symbol" aria-hidden="true">◇</span></div>
      <p class="muted">${escapeHtml(tr("chooseRequired"))}</p>
    </aside>`;
  }
  const scheduled = state.builder.schedule
    ? new Date(state.builder.schedule).toLocaleString(state.language)
    : tr("noSchedule");
  return `<aside class="summary-card" id="builder-summary">
    <div class="summary-heading">
      <div><p class="eyebrow">${escapeHtml(tr("frameType"))}</p><h2>${escapeHtml(state.builder.frameType)}</h2></div>
      <span class="part-symbol" aria-hidden="true">✦</span>
    </div>
    <div class="stats-grid">
      ${statCell(tr("totalWeight"), `${formatNumber(calc.totalWeight)} g`)}
      ${statCell(tr("totalThrust"), `${formatNumber(calc.totalThrust, 0)} g`)}
      ${statCell(tr("flightTime"), `${formatNumber(calc.flightTimeMin)} min`)}
      ${statCell(tr("totalPrice"), formatPrice(calc.totalPrice))}
    </div>
    <h3>${escapeHtml(tr("compatibility"))}</h3>
    <ul class="compatibility section-spacer">
      ${calc.warnings.map((warning) => `<li class="${warning.kind}">${escapeHtml(warning.text)}</li>`).join("")}
    </ul>
    <p class="schedule-note">${escapeHtml(tr("schedule"))}: ${escapeHtml(scheduled)}</p>
  </aside>`;
}

function statCell(label, value) {
  return `<div class="stat"><span class="stat-label">${escapeHtml(label)}</span><span class="stat-value">${escapeHtml(value)}</span></div>`;
}

function buildReport(build) {
  const selected = build.selected || {};
  const getName = (category) => getPart(selected[category])?.name || tr("noCamera");
  return [
    "DroneForge",
    `${tr("buildName")}: ${build.name}`,
    `${tr("frame")}: ${getName("frame")} (${build.frameType})`,
    `${tr("motor")}: ${getName("motor")}`,
    `${tr("prop")}: ${getName("prop")}`,
    `${tr("battery")}: ${getName("battery")}`,
    `${tr("fc")}: ${getName("fc")}`,
    `${tr("camera")}: ${getName("camera")}`,
    `${tr("totalWeight")}: ${formatNumber(build.totalWeight)} g`,
    `${tr("totalThrust")}: ${formatNumber(build.totalThrust, 0)} g`,
    `${tr("flightTime")}: ${formatNumber(build.flightTimeMin)} min`,
    `${tr("totalPrice")}: ${formatPrice(build.totalPrice)}`,
    `${tr("schedule")}: ${build.schedule ? new Date(build.schedule).toLocaleString(state.language) : tr("noSchedule")}`,
    `${tr("created")}: ${new Date(build.createdAt).toLocaleString(state.language)}`
  ].join("\n");
}

function renderBuilds() {
  const builds = allBuilds().slice().reverse();
  return `
    ${pageHeading(tr("buildsTitle"), tr("buildsDescription"), tr("builds"))}
    <div class="build-list">
      ${builds.length ? builds.map((build) => `
        <article class="build-card">
          <div>
            <h2>${escapeHtml(build.name || tr("untitled"))}</h2>
            <p>${escapeHtml(tr("buildParts", {
              frame: getPart(build.selected?.frame)?.name || "—",
              motor: getPart(build.selected?.motor)?.name || "—",
              battery: getPart(build.selected?.battery)?.name || "—"
            }))}</p>
            <p>${escapeHtml(tr("totalWeight"))}: ${escapeHtml(formatNumber(build.totalWeight))} g · ${escapeHtml(tr("totalPrice"))}: ${escapeHtml(formatPrice(build.totalPrice))} · ${escapeHtml(tr("flightTime"))}: ${escapeHtml(formatNumber(build.flightTimeMin))} min</p>
            <p>${escapeHtml(tr("created"))}: ${escapeHtml(new Date(build.createdAt).toLocaleString(state.language))}</p>
          </div>
          <div class="card-actions">
            <button type="button" class="secondary small" data-action="rename-build" data-id="${escapeHtml(build.id)}">${escapeHtml(tr("rename"))}</button>
            <button type="button" class="secondary small" data-action="export-build" data-id="${escapeHtml(build.id)}">${escapeHtml(tr("exportTxt"))}</button>
            <button type="button" class="secondary small" data-action="share-build" data-id="${escapeHtml(build.id)}">${escapeHtml(tr("share"))}</button>
            <button type="button" class="danger small" data-action="delete-build" data-id="${escapeHtml(build.id)}">${escapeHtml(tr("delete"))}</button>
          </div>
        </article>`).join("") : `<div class="empty-state">${escapeHtml(tr("noBuilds"))}</div>`}
    </div>`;
}

function renderGameResult() {
  if (!state.game.over) {
    return "";
  }
  return `<div class="game-result visible" id="game-result">
    <strong>${escapeHtml(tr("gameOver"))}</strong>
    <p>${escapeHtml(tr("gameResult", { score: state.game.score }))}</p>
  </div>`;
}

function renderSimulator() {
  const selectedBuildId = state.game.buildId || "";
  return `
    ${pageHeading(tr("simTitle"), tr("simDescription"), tr("simulator"))}
    <div class="simulator-grid">
      <section class="panel">
        <div class="panel-heading">
          <h2>${escapeHtml(tr("simTitle"))}</h2>
          <span class="muted" id="game-score">${escapeHtml(tr("scoreLabel", { score: state.game.score }))}</span>
        </div>
        <canvas id="game-canvas" class="game-canvas" aria-label="${escapeHtml(tr("simTitle"))}"></canvas>
        <p class="inline-help">${escapeHtml(tr("touchHint"))} · ${escapeHtml(tr("simDescription"))}</p>
        <div class="sim-controls">
          <button type="button" data-action="game-start">${escapeHtml(state.game.started && !state.game.over ? tr("resumeFlight") : tr("startFlight"))}</button>
          <button type="button" class="secondary" data-action="game-pause">${escapeHtml(tr("pauseFlight"))}</button>
          <button type="button" class="secondary" data-action="game-restart">${escapeHtml(tr("restartFlight"))}</button>
        </div>
        <label class="field section-spacer">
          <span class="field-label">${escapeHtml(tr("chooseBuild"))}</span>
          <select id="game-build">
            <option value="" ${selectedBuildId ? "" : "selected"}>${escapeHtml(tr("noBuildAssociation"))}</option>
            ${allBuilds().map((build) => `<option value="${escapeHtml(build.id)}" ${selectedBuildId === build.id ? "selected" : ""}>${escapeHtml(build.name)} · ${build.motorPower}%</option>`).join("")}
          </select>
        </label>
        ${renderGameResult()}
      </section>
      <div class="form-stack">
        <section class="panel canvas-panel">
          <div class="panel-heading"><h2>${escapeHtml(tr("droneModel"))}</h2></div>
          <canvas id="drone-canvas" class="drone-canvas" aria-label="${escapeHtml(tr("droneModel"))}"></canvas>
          <div class="sim-controls">
            <button type="button" class="secondary small" data-action="toggle-rotation">${escapeHtml(tr("autoRotate"))}: ${state.drone3d.autoRotate ? "✓" : "—"}</button>
            <button type="button" class="secondary small" data-action="reset-rotation">${escapeHtml(tr("resetView"))}</button>
          </div>
        </section>
        <details class="panel guide">
          <summary>${escapeHtml(tr("guideTitle"))}</summary>
          <div class="guide-body">
            <p>${escapeHtml(tr("guideText"))}</p>
            <button type="button" class="secondary small" data-action="mark-guide">${escapeHtml(tr("markRead"))}</button>
          </div>
        </details>
      </div>
    </div>`;
}

function renderAchievements() {
  const items = [
    ["firstBuild", "achievementFirst", "Build your first drone"],
    ["fiveBuilds", "achievementFive", "Save five builds"],
    ["score", "achievementScore", "Reach 1,000 points in a single flight"],
    ["guide", "achievementGuide", "Read the assembly and safety guide"]
  ];
  const descriptions = {
    en: ["Save a build in the Builder.", "Create five builds in total.", "Reach a score of at least 1,000 in one flight.", "Open the guide in Simulator and mark it as read."],
    ru: ["Сохраните сборку в конструкторе.", "Создайте пять сборок.", "Наберите не менее 1000 очков за один полёт.", "Откройте руководство в симуляторе и отметьте прочтение."],
    kk: ["Құрастырғышта жинақты сақтаңыз.", "Барлығы бес жинақ жасаңыз.", "Бір ұшуда кемінде 1000 ұпай жинаңыз.", "Симулятордағы нұсқаулықты ашып, оқылған деп белгілеңіз."]
  };
  return items.map(([key, titleKey], index) => {
    const unlocked = state.progress.achievements[key];
    return `<div class="achievement-card ${unlocked ? "" : "locked"}">
      <span class="achievement-icon" aria-hidden="true">${unlocked ? "✓" : "◇"}</span>
      <div>
        <div class="achievement-title">${escapeHtml(tr(titleKey))}</div>
        <p class="achievement-description">${escapeHtml(descriptions[state.language][index])}</p>
        <p class="achievement-description">${escapeHtml(unlocked ? tr("unlocked") : tr("locked"))}</p>
      </div>
    </div>`;
  }).join("");
}

function renderLeaderboard() {
  const scores = allFlights().slice().sort((left, right) => right.score - left.score).slice(0, 10);
  if (!scores.length) {
    return `<div class="empty-state">${escapeHtml(tr("noScores"))}</div>`;
  }
  return `<div class="leader-list">${scores.map((flight, index) => {
    const build = allBuilds().find((item) => item.id === flight.buildId);
    return `<article class="leader-card">
      <span class="leader-rank">${index + 1}</span>
      <div>
        <div class="leader-name">${escapeHtml(flight.pilotName || tr("pilotName"))}</div>
        <div class="leader-meta">${escapeHtml(new Date(flight.playedAt).toLocaleString(state.language))}${build ? ` · ${escapeHtml(build.name)}` : ""}</div>
      </div>
      <span class="leader-score">${escapeHtml(formatNumber(flight.score, 0))} ${escapeHtml(tr("points"))}</span>
    </article>`;
  }).join("")}</div>`;
}

function renderProfile() {
  const level = levelInfo();
  const xpLabel = level.max
    ? tr("maxLevel", { xp: formatNumber(state.progress.xp, 0) })
    : tr("toNextLevel", {
      xp: formatNumber(state.progress.xp, 0),
      next: formatNumber(level.next, 0)
    });
  return `
    ${pageHeading(tr("profileTitle"), tr("profileDescription"), tr("profile"))}
    <div class="profile-grid">
      <section class="panel form-stack">
        <div class="profile-name-row">
          <label class="field">
            <span class="field-label">${escapeHtml(tr("pilotName"))}</span>
            <input id="pilot-name" type="text" maxlength="40" value="${escapeHtml(state.pilotName)}" placeholder="${escapeHtml(tr("pilotName"))}">
          </label>
          <button type="button" data-action="save-name">${escapeHtml(tr("saveName"))}</button>
        </div>
        <label class="theme-toggle">
          <input id="theme-toggle" type="checkbox" ${state.theme === "dark" ? "checked" : ""}>
          <span>${escapeHtml(tr("theme"))}</span>
        </label>
        <label class="field">
          <span class="field-label">${escapeHtml(tr("language"))}</span>
          <select id="language-select">
            ${["en", "ru", "kk"].map((language) => `<option value="${language}" ${state.language === language ? "selected" : ""}>${escapeHtml(tr(`language_${language}`))}</option>`).join("")}
          </select>
        </label>
        <div>
          <p class="eyebrow">${escapeHtml(tr("experience"))}</p>
          <p class="level-title">${escapeHtml(level.name)}</p>
          <p class="level-subtitle">${escapeHtml(xpLabel)}</p>
          <div class="progress-track" role="progressbar" aria-valuenow="${Math.round(level.progress)}" aria-valuemin="0" aria-valuemax="100">
            <div class="progress-fill" style="width:${level.progress}%"></div>
          </div>
        </div>
      </section>
      <section class="panel">
        <div class="panel-heading"><h2>${escapeHtml(tr("achievements"))}</h2></div>
        <div class="achievement-list">${renderAchievements()}</div>
      </section>
    </div>
    <section class="panel leaderboard-panel">
      <div class="panel-heading"><h2>${escapeHtml(tr("leaderboard"))}</h2></div>
      ${renderLeaderboard()}
    </section>`;
}

function renderCurrentScreen() {
  if (!partsLoaded) {
    return `<div class="empty-state">${escapeHtml(tr("offline"))} · …</div>`;
  }
  switch (state.activeTab) {
    case "builder": return renderBuilder();
    case "simulator": return renderSimulator();
    case "builds": return renderBuilds();
    case "profile": return renderProfile();
    default: return renderCatalog();
  }
}

function stopSimulatorAnimation() {
  simLoopToken += 1;
  if (simFrame) {
    cancelAnimationFrame(simFrame);
    simFrame = 0;
  }
}

function render() {
  stopSimulatorAnimation();
  document.body.dataset.theme = state.theme;
  document.documentElement.lang = state.language;
  const themeColor = state.theme === "dark" ? "#101725" : "#101a33";
  document.querySelector('meta[name="theme-color"]')?.setAttribute("content", themeColor);
  app.innerHTML = `
    <div class="app-shell">
      ${renderHeader()}
      <main class="main-content" id="screen">
        ${state.storageProblem ? `<div class="status-banner" role="status">${escapeHtml(tr("storageProblem"))}</div>` : ""}
        ${renderCurrentScreen()}
      </main>
      ${renderNav()}
      <div id="toast-region" aria-live="assertive"></div>
    </div>`;
  bindScreenEvents();
  if (state.activeTab === "simulator") {
    startSimulatorAnimation();
  }
  if (state.pendingToast) {
    const message = state.pendingToast;
    state.pendingToast = "";
    notify(message);
  }
}

function bindScreenEvents() {
  const screen = document.getElementById("screen");
  screen?.addEventListener("change", handleChange);
  screen?.addEventListener("input", handleInput);
  screen?.addEventListener("click", handleClick);
  screen?.addEventListener("submit", (event) => event.preventDefault());
  document.querySelectorAll("[data-tab]").forEach((button) => {
    button.addEventListener("click", () => {
      if (state.activeTab === "simulator" && state.game.running) {
        state.game.running = false;
      }
      state.activeTab = button.dataset.tab;
      render();
    });
  });
}

function handleChange(event) {
  const target = event.target;
  if (target.matches("#catalog-filter")) {
    state.catalogFilter = target.value;
    render();
  } else if (target.matches("#catalog-sort")) {
    state.catalogSort = target.value;
    render();
  } else if (target.matches("[data-part-category]")) {
    state.builder.selected[target.dataset.partCategory] = Number(target.value) || 0;
    render();
  } else if (target.matches('input[name="frame-type"]')) {
    state.builder.frameType = target.value;
    render();
  } else if (target.matches("[data-module]")) {
    state.builder[target.dataset.module] = target.checked;
    if (target.dataset.module === "lights" && !target.checked) {
      state.builder.nightMode = false;
    }
    render();
  } else if (target.matches("#flight-schedule")) {
    state.builder.schedule = target.value;
    render();
  } else if (target.matches("#game-build")) {
    state.game.buildId = target.value;
    const build = allBuilds().find((item) => item.id === target.value);
    state.game.motorPower = build ? build.motorPower : state.builder.power;
  } else if (target.matches("#theme-toggle")) {
    state.theme = target.checked ? "dark" : "light";
    saveProfile();
    render();
  } else if (target.matches("#language-select")) {
    state.language = ["en", "ru", "kk"].includes(target.value) ? target.value : "en";
    saveProfile();
    render();
  }
}

function handleInput(event) {
  const target = event.target;
  if (target.matches("#motor-power")) {
    state.builder.power = Number(target.value);
    const output = document.getElementById("power-value");
    if (output) {
      output.textContent = `${state.builder.power}%`;
    }
    const summary = document.getElementById("builder-summary");
    if (summary) {
      summary.outerHTML = renderCalculation(calculateBuild());
    }
  }
}

function findBuild(id) {
  return allBuilds().find((build) => build.id === id);
}

function downloadText(filename, text) {
  const blob = new Blob([text], { type: "text/plain;charset=utf-8" });
  const url = URL.createObjectURL(blob);
  const anchor = document.createElement("a");
  anchor.href = url;
  anchor.download = filename;
  document.body.appendChild(anchor);
  anchor.click();
  anchor.remove();
  window.setTimeout(() => URL.revokeObjectURL(url), 1000);
}

async function shareBuild(build) {
  const text = buildReport(build);
  try {
    if (navigator.share) {
      await navigator.share({ title: tr("shareTitle"), text });
      return;
    }
    if (navigator.clipboard?.writeText) {
      await navigator.clipboard.writeText(text);
      notify(tr("shareCopied"));
      return;
    }
    throw new Error("No share or clipboard API available");
  } catch (error) {
    if (error?.name === "AbortError") {
      return;
    }
    console.error("Build sharing failed:", error);
    notify(tr("shareError"));
  }
}

function handleClick(event) {
  const button = event.target.closest("[data-action]");
  if (!button) {
    return;
  }
  const id = button.dataset.id;
  switch (button.dataset.action) {
    case "save-build":
      saveBuild();
      break;
    case "rename-build": {
      const build = findBuild(id);
      if (!build) return;
      const newName = window.prompt(tr("renamePrompt"), build.name || "");
      if (newName === null) return;
      if (!newName.trim()) {
        notify(tr("renameEmpty"));
        return;
      }
      const oldName = build.name;
      build.name = newName.trim();
      if (saveStore(STORAGE_KEYS.builds, state.builds)) {
        render();
        notify(tr("renamed"));
      } else {
        build.name = oldName;
      }
      break;
    }
    case "delete-build": {
      if (!window.confirm(tr("deleteConfirm"))) return;
      const nextBuilds = allBuilds().filter((build) => build.id !== id);
      if (saveStore(STORAGE_KEYS.builds, nextBuilds)) {
        state.builds = nextBuilds;
        render();
        notify(tr("deleted"));
      }
      break;
    }
    case "export-build": {
      const build = findBuild(id);
      if (!build) return;
      const safeName = (build.name || "drone-build").replace(/[^a-z0-9_-]+/gi, "_").slice(0, 40);
      downloadText(`${safeName || "drone-build"}.txt`, buildReport(build));
      notify(tr("exported"));
      break;
    }
    case "share-build": {
      const build = findBuild(id);
      if (build) shareBuild(build);
      break;
    }
    case "save-name": {
      const input = document.getElementById("pilot-name");
      state.pilotName = input?.value.trim() || "";
      saveProfile();
      render();
      notify(tr("nameSaved"));
      break;
    }
    case "game-start":
      startGame();
      break;
    case "game-pause":
      state.game.running = false;
      state.game.touching = false;
      break;
    case "game-restart":
      resetGame();
      startGame();
      break;
    case "toggle-rotation":
      state.drone3d.autoRotate = !state.drone3d.autoRotate;
      render();
      break;
    case "reset-rotation":
      state.drone3d.angle = 0;
      drawDroneCanvas();
      break;
    case "mark-guide":
      const guideSaved = recordGuideRead();
      if (guideSaved === null) return;
      render();
      notify(guideSaved ? tr("guideRead") : tr("storageProblem"));
      break;
    default:
      break;
  }
}

function resetGame() {
  const canvas = document.getElementById("game-canvas");
  const width = canvas?.clientWidth || 640;
  const height = canvas?.clientHeight || 340;
  state.game = {
    ...state.game,
    running: false,
    started: false,
    over: false,
    recorded: false,
    touching: false,
    score: 0,
    elapsed: 0,
    droneY: height * 0.5,
    velocity: 0,
    obstacles: [{ x: width + 140, gapY: height * 0.5, passed: false }],
    width,
    height,
    lastFrame: 0
  };
  const result = document.getElementById("game-result");
  if (result) {
    result.remove();
  }
  updateGameScore();
  drawGameCanvas();
}

function startGame() {
  const canvas = document.getElementById("game-canvas");
  if (!canvas) return;
  if (!state.game.started || state.game.over) {
    resetGame();
  }
  if (!state.game.obstacles.length) {
    const height = canvas.clientHeight || 340;
    state.game.obstacles = [{
      x: (canvas.clientWidth || 640) + 140,
      gapY: height * (0.32 + Math.random() * 0.36),
      passed: false
    }];
  }
  state.game.started = true;
  state.game.over = false;
  state.game.recorded = false;
  state.game.running = true;
  state.game.lastFrame = 0;
}

function updateGameScore() {
  const label = document.getElementById("game-score");
  if (label) {
    label.textContent = tr("scoreLabel", { score: state.game.score });
  }
}

function finishGame() {
  if (state.game.over) return;
  state.game.over = true;
  state.game.running = false;
  state.game.touching = false;
  if (!state.game.recorded) {
    const savedResult = recordFlight(state.game.score, state.game.buildId);
    const flight = savedResult.flight;
    state.game.recorded = true;
    if (!savedResult.saved) {
      notify(tr("gameStorageError"));
    } else {
      notify([...savedResult.messages, tr("flightSaved")].join(" "));
    }
    const resultElement = document.createElement("div");
    resultElement.className = "game-result visible";
    resultElement.id = "game-result";
    resultElement.innerHTML = `<strong>${escapeHtml(tr("gameOver"))}</strong><p>${escapeHtml(tr("gameResult", { score: flight.score }))}</p>`;
    document.querySelector(".sim-controls")?.after(resultElement);
  }
}

function setupCanvas(canvas) {
  const rect = canvas.getBoundingClientRect();
  const dpr = Math.min(window.devicePixelRatio || 1, 2);
  const width = Math.max(1, rect.width);
  const height = Math.max(1, rect.height);
  if (canvas.width !== Math.round(width * dpr) || canvas.height !== Math.round(height * dpr)) {
    canvas.width = Math.round(width * dpr);
    canvas.height = Math.round(height * dpr);
  }
  const context = canvas.getContext("2d");
  context.setTransform(dpr, 0, 0, dpr, 0, 0);
  return { context, width, height };
}

function fitGameCanvas(canvas) {
  const { width, height } = setupCanvas(canvas);
  if (!state.game.width || !state.game.height) {
    state.game.width = width;
    state.game.height = height;
    state.game.droneY = height * 0.5;
    if (!state.game.obstacles.length) {
      state.game.obstacles = [{ x: width + 140, gapY: height * 0.5, passed: false }];
    }
  } else if (Math.abs(width - state.game.width) > 1 || Math.abs(height - state.game.height) > 1) {
    const widthRatio = width / state.game.width;
    const heightRatio = height / state.game.height;
    state.game.obstacles.forEach((obstacle) => {
      obstacle.x *= widthRatio;
      obstacle.gapY *= heightRatio;
    });
    state.game.droneY *= heightRatio;
    state.game.width = width;
    state.game.height = height;
  }
  return { width, height };
}

function drawGameCanvas() {
  const canvas = document.getElementById("game-canvas");
  if (!canvas) return;
  const { context: ctx, width, height } = setupCanvas(canvas);
  ctx.clearRect(0, 0, width, height);
  const dark = state.theme === "dark";
  const sky = ctx.createLinearGradient(0, 0, 0, height);
  sky.addColorStop(0, dark ? "#1c3550" : "#cfe7f4");
  sky.addColorStop(1, dark ? "#102035" : "#eff7fa");
  ctx.fillStyle = sky;
  ctx.fillRect(0, 0, width, height);

  ctx.strokeStyle = dark ? "rgb(176 205 232 / 10%)" : "rgb(47 91 127 / 10%)";
  ctx.lineWidth = 1;
  for (let x = 20; x < width; x += 38) {
    ctx.beginPath();
    ctx.moveTo(x, 0);
    ctx.lineTo(x, height);
    ctx.stroke();
  }

  const game = state.game;
  const obstacleWidth = 38;
  const gap = Math.min(154, height * 0.47);
  game.obstacles.forEach((obstacle) => {
    const topHeight = Math.max(0, obstacle.gapY - gap / 2);
    const bottomY = obstacle.gapY + gap / 2;
    ctx.fillStyle = dark ? "#42a783" : "#267e61";
    ctx.fillRect(obstacle.x, 0, obstacleWidth, topHeight);
    ctx.fillRect(obstacle.x, bottomY, obstacleWidth, height - bottomY);
    ctx.fillStyle = dark ? "#69c69e" : "#46a27b";
    ctx.fillRect(obstacle.x - 4, topHeight - 8, obstacleWidth + 8, 8);
    ctx.fillRect(obstacle.x - 4, bottomY, obstacleWidth + 8, 8);
  });

  const droneX = Math.min(90, width * 0.2);
  const droneY = game.droneY || height * 0.5;
  ctx.save();
  ctx.translate(droneX, droneY);
  ctx.strokeStyle = dark ? "#c4dcff" : "#173f71";
  ctx.lineWidth = 5;
  ctx.lineCap = "round";
  ctx.beginPath();
  ctx.moveTo(-20, -8);
  ctx.lineTo(15, 8);
  ctx.moveTo(-20, 8);
  ctx.lineTo(15, -8);
  ctx.stroke();
  ctx.fillStyle = dark ? "#8db4ff" : "#2868d7";
  ctx.beginPath();
  drawRoundedRect(ctx, -14, -8, 29, 16, 6);
  ctx.fill();
  ctx.fillStyle = "#ffcc66";
  ctx.beginPath();
  ctx.arc(14, 0, 3, 0, Math.PI * 2);
  ctx.fill();
  ctx.restore();

  ctx.fillStyle = dark ? "#f0f5ff" : "#203753";
  ctx.font = "800 18px system-ui, sans-serif";
  ctx.fillText(tr("scoreLabel", { score: game.score }), 16, 28);
  if (!game.started && !game.over) {
    ctx.fillStyle = dark ? "rgb(237 243 252 / 74%)" : "rgb(23 36 59 / 68%)";
    ctx.font = "700 14px system-ui, sans-serif";
    ctx.textAlign = "center";
    ctx.fillText(tr("touchHint"), width / 2, height - 19);
    ctx.textAlign = "left";
  }
  if (game.over) {
    ctx.fillStyle = "rgb(8 17 31 / 52%)";
    ctx.fillRect(0, 0, width, height);
    ctx.fillStyle = "#fff";
    ctx.textAlign = "center";
    ctx.font = "800 22px system-ui, sans-serif";
    ctx.fillText(tr("gameOver"), width / 2, height / 2);
    ctx.textAlign = "left";
  }
}

function drawRoundedRect(ctx, x, y, width, height, radius) {
  const r = Math.min(radius, width / 2, height / 2);
  ctx.moveTo(x + r, y);
  ctx.lineTo(x + width - r, y);
  ctx.quadraticCurveTo(x + width, y, x + width, y + r);
  ctx.lineTo(x + width, y + height - r);
  ctx.quadraticCurveTo(x + width, y + height, x + width - r, y + height);
  ctx.lineTo(x + r, y + height);
  ctx.quadraticCurveTo(x, y + height, x, y + height - r);
  ctx.lineTo(x, y + r);
  ctx.quadraticCurveTo(x, y, x + r, y);
  ctx.closePath();
}

function updateGame(deltaSeconds) {
  const game = state.game;
  const width = game.width;
  const height = game.height;
  game.elapsed += deltaSeconds;
  const powerRatio = Math.max(0, Math.min(100, Number(game.motorPower) || 70)) / 70;
  const gravity = 640;
  const climbAcceleration = 980 * powerRatio;
  game.velocity += (game.touching ? -climbAcceleration : gravity) * deltaSeconds;
  game.velocity = Math.max(-440, Math.min(440, game.velocity));
  game.droneY += game.velocity * deltaSeconds;

  const scrollSpeed = 190 + game.elapsed * 5;
  game.obstacles.forEach((obstacle) => {
    obstacle.x -= scrollSpeed * deltaSeconds;
    if (!obstacle.passed && obstacle.x + 38 < Math.min(90, width * 0.2)) {
      obstacle.passed = true;
      game.score += 1;
      updateGameScore();
    }
  });
  game.obstacles = game.obstacles.filter((obstacle) => obstacle.x > -50);
  const last = game.obstacles[game.obstacles.length - 1];
  if (!last || last.x < width - 255) {
    game.obstacles.push({
      x: width + 20,
      gapY: height * (0.3 + Math.random() * 0.4),
      passed: false
    });
  }

  const droneX = Math.min(90, width * 0.2);
  const radius = 13;
  const gap = Math.min(154, height * 0.47);
  const hitBoundary = game.droneY < radius || game.droneY > height - radius;
  const hitObstacle = game.obstacles.some((obstacle) =>
    droneX + radius > obstacle.x
    && droneX - radius < obstacle.x + 38
    && (game.droneY - radius < obstacle.gapY - gap / 2
      || game.droneY + radius > obstacle.gapY + gap / 2)
  );
  if (hitBoundary || hitObstacle) {
    finishGame();
  }
}

function drawDroneCanvas() {
  const canvas = document.getElementById("drone-canvas");
  if (!canvas) return;
  const { context: ctx, width, height } = setupCanvas(canvas);
  ctx.clearRect(0, 0, width, height);
  const angle = state.drone3d.angle;
  const pitch = -0.32;
  const scale = Math.min(width, height) * 0.23;
  const project = (point) => {
    const [x0, y0, z0] = point;
    const x = x0 * Math.cos(angle) - z0 * Math.sin(angle);
    const z = x0 * Math.sin(angle) + z0 * Math.cos(angle);
    const y = y0 * Math.cos(pitch) - z * Math.sin(pitch);
    const depth = y0 * Math.sin(pitch) + z * Math.cos(pitch);
    const perspective = 3.8 / (3.8 + depth);
    return [width / 2 + x * scale * perspective, height / 2 + y * scale * perspective];
  };
  const arms = [
    [-1, -0.62, -1],
    [1, -0.62, -1],
    [-1, -0.62, 1],
    [1, -0.62, 1]
  ];
  ctx.lineCap = "round";
  ctx.lineJoin = "round";
  ctx.strokeStyle = state.theme === "dark" ? "#d6e5ff" : "#264769";
  ctx.lineWidth = 7;
  arms.forEach((arm) => {
    const end = project(arm);
    const center = project([0, 0, 0]);
    ctx.beginPath();
    ctx.moveTo(center[0], center[1]);
    ctx.lineTo(end[0], end[1]);
    ctx.stroke();
    ctx.fillStyle = "#2868d7";
    ctx.beginPath();
    ctx.arc(end[0], end[1], 9, 0, Math.PI * 2);
    ctx.fill();
    ctx.strokeStyle = state.theme === "dark" ? "#8db4ff" : "#4381d6";
    ctx.lineWidth = 2;
    ctx.beginPath();
    ctx.ellipse(end[0], end[1], 19, 5, angle + (arm[0] * arm[2]) * 0.3, 0, Math.PI * 2);
    ctx.stroke();
    ctx.strokeStyle = state.theme === "dark" ? "#d6e5ff" : "#264769";
    ctx.lineWidth = 7;
  });

  const bodyPoints = [
    [-0.38, -0.12, -0.25], [0.38, -0.12, -0.25],
    [0.38, -0.12, 0.25], [-0.38, -0.12, 0.25],
    [-0.38, 0.12, -0.25], [0.38, 0.12, -0.25],
    [0.38, 0.12, 0.25], [-0.38, 0.12, 0.25]
  ].map(project);
  const faces = [
    [0, 1, 2, 3],
    [0, 1, 5, 4],
    [1, 2, 6, 5],
    [2, 3, 7, 6],
    [3, 0, 4, 7]
  ];
  faces.forEach((face, index) => {
    ctx.beginPath();
    face.forEach((pointIndex, position) => {
      const point = bodyPoints[pointIndex];
      if (position === 0) ctx.moveTo(point[0], point[1]);
      else ctx.lineTo(point[0], point[1]);
    });
    ctx.closePath();
    ctx.fillStyle = ["#3479df", "#5296ee", "#2763bd", "#1e4f9d", "#4184df"][index];
    ctx.fill();
    ctx.strokeStyle = state.theme === "dark" ? "#e4eeff" : "#18385d";
    ctx.lineWidth = 1.5;
    ctx.stroke();
  });
}

function startSimulatorAnimation() {
  const token = ++simLoopToken;
  const gameCanvas = document.getElementById("game-canvas");
  if (!gameCanvas) return;
  fitGameCanvas(gameCanvas);
  drawGameCanvas();
  drawDroneCanvas();

  const tick = (timestamp) => {
    if (token !== simLoopToken) return;
    const canvas = document.getElementById("game-canvas");
    if (!canvas) return;
    fitGameCanvas(canvas);
    if (state.game.running) {
      if (!state.game.lastFrame) state.game.lastFrame = timestamp;
      const deltaSeconds = Math.min((timestamp - state.game.lastFrame) / 1000, 0.05);
      state.game.lastFrame = timestamp;
      updateGame(deltaSeconds);
      drawGameCanvas();
    }
    if (state.drone3d.autoRotate) {
      state.drone3d.angle = (state.drone3d.angle + 0.009) % (Math.PI * 2);
      drawDroneCanvas();
    }
    simFrame = requestAnimationFrame(tick);
  };
  simFrame = requestAnimationFrame(tick);

  gameCanvas.addEventListener("pointerdown", (event) => {
    event.preventDefault();
    state.game.touching = true;
    gameCanvas.setPointerCapture?.(event.pointerId);
  });
  const release = () => {
    state.game.touching = false;
  };
  gameCanvas.addEventListener("pointerup", release);
  gameCanvas.addEventListener("pointercancel", release);
  gameCanvas.addEventListener("lostpointercapture", release);
}

async function loadParts() {
  const response = await fetch("./data/parts.json", { cache: "no-cache" });
  if (!response.ok) {
    throw new Error(`Could not load parts data (${response.status})`);
  }
  const parts = await response.json();
  if (!Array.isArray(parts) || parts.length < 30) {
    throw new Error("Parts data is incomplete.");
  }
  state.parts = parts;
  for (const category of CATEGORY_KEYS) {
    const first = state.parts.find((part) => part.category === category);
    state.builder.selected[category] = first?.id || 0;
  }
  state.builder.selected.camera = 0;
  partsLoaded = true;
}

function showStartupError(error) {
  console.error("DroneForge startup failed:", error);
  const message = state.language === "ru"
    ? "Не удалось загрузить каталог. Запустите PWA через локальный HTTP-сервер или откройте её по HTTPS."
    : state.language === "kk"
      ? "Каталогты жүктеу мүмкін болмады. PWA қолданбасын жергілікті HTTP сервері немесе HTTPS арқылы ашыңыз."
      : "Could not load the catalog. Serve the PWA over local HTTP or HTTPS.";
  app.innerHTML = `<main class="main-content"><div class="status-banner">${escapeHtml(message)}</div></main>`;
}

function setupKeyboardControls() {
  window.addEventListener("keydown", (event) => {
    if (state.activeTab !== "simulator" || !state.game.running) return;
    if (event.code === "Space" || event.code === "ArrowUp") {
      event.preventDefault();
      state.game.touching = true;
    }
  });
  window.addEventListener("keyup", (event) => {
    if (event.code === "Space" || event.code === "ArrowUp") {
      state.game.touching = false;
    }
  });
  window.addEventListener("blur", () => {
    state.game.touching = false;
    if (state.activeTab === "simulator") {
      state.game.running = false;
    }
  });
  window.addEventListener("resize", () => {
    window.clearTimeout(resizeTimer);
    resizeTimer = window.setTimeout(() => {
      if (state.activeTab === "simulator") {
        const canvas = document.getElementById("game-canvas");
        if (canvas) fitGameCanvas(canvas);
        drawGameCanvas();
        drawDroneCanvas();
      }
    }, 100);
  });
}

async function registerServiceWorker() {
  if (!("serviceWorker" in navigator) || location.protocol === "file:") {
    return;
  }
  try {
    await navigator.serviceWorker.register("./service-worker.js", { scope: "./" });
  } catch (error) {
    console.error("Service worker registration failed:", error);
  }
}

async function boot() {
  loadPreferences();
  setupKeyboardControls();
  try {
    await loadParts();
    render();
    await registerServiceWorker();
  } catch (error) {
    showStartupError(error);
  }
}

document.addEventListener("visibilitychange", () => {
  if (document.hidden) {
    state.game.touching = false;
    state.game.running = false;
    stopSimulatorAnimation();
  } else if (state.activeTab === "simulator") {
    startSimulatorAnimation();
  }
});

boot();
