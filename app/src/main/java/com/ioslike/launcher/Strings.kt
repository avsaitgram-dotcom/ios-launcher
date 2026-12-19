package com.ioslike.launcher

import android.content.Context
import java.util.Locale

/** Локализация экранов настройки: 11 языков, как в списке iOS. */
object L {
    val langs = listOf(
        "en" to "English", "es" to "Español", "zh-Hans" to "简体中文", "zh-Hant" to "繁體中文",
        "ja" to "日本語", "fr" to "Français", "de" to "Deutsch", "it" to "Italiano",
        "pt" to "Português", "ru" to "Русский", "uk" to "Українська"
    )
    var cur = "en"
    var region = ""
    var sysCountry = ""

    fun init(c: Context) {
        val sys = Locale.getDefault()
        sysCountry = sys.country
        val saved = Prefs.get(c, "lang")
        cur = if (saved.isNotEmpty()) saved else when {
            sys.language == "zh" -> if (sys.script == "Hant" || sys.country == "TW" || sys.country == "HK") "zh-Hant" else "zh-Hans"
            langs.any { it.first == sys.language } -> sys.language
            else -> "en"
        }
        region = Prefs.get(c, "region")
        apply()
    }

    fun locale(): Locale =
        Locale.forLanguageTag(if (region.isNotEmpty()) "$cur-$region" else cur)

    fun apply() = Locale.setDefault(locale())

    fun t(k: String): String {
        val row = table[k] ?: return k
        val i = langs.indexOfFirst { it.first == cur }.coerceAtLeast(0)
        return row.getOrNull(i) ?: row[0]
    }

    private val table: Map<String, List<String>> by lazy {
        RAW.trim().lines().filter { it.contains("=") }.associate {
            val p = it.indexOf('=')
            it.substring(0, p).trim() to it.substring(p + 1).split("|").map { s -> s.trim() }
        }
    }

    // порядок: en|es|zh-Hans|zh-Hant|ja|fr|de|it|pt|ru|uk
    private val RAW = """
swipe=Swipe up to begin|Desliza hacia arriba para empezar|向上轻扫以开始|向上輕掃以開始|上にスワイプして開始|Balayez vers le haut pour commencer|Zum Starten nach oben wischen|Scorri verso l'alto per iniziare|Deslize para cima para começar|Проведите вверх, чтобы начать|Проведіть вгору, щоб почати
continue=Continue|Continuar|继续|繼續|続ける|Continuer|Fortfahren|Continua|Continuar|Продолжить|Продовжити
back=Back|Atrás|返回|返回|戻る|Retour|Zurück|Indietro|Voltar|Назад|Назад
region=Select Your Country or Region|Selecciona tu país o región|选择您的国家或地区|選擇你的國家或地區|国または地域を選択|Sélectionnez votre pays ou région|Land oder Region auswählen|Seleziona il tuo paese o area geografica|Selecione seu país ou região|Выбор страны или региона|Виберіть країну або регіон
search=Search|Buscar|搜索|搜尋|検索|Rechercher|Suchen|Cerca|Buscar|Поиск|Пошук
appearance=Appearance|Apariencia|外观|外觀|外観|Apparence|Darstellung|Aspetto|Aparência|Оформление|Вигляд
appearanceSub=Choose how text and icons look.|Elige el aspecto del texto y los iconos.|选择文本和图标的显示方式。|選擇文字和圖像的顯示方式。|テキストとアイコンの表示を選択します。|Choisissez l'apparence du texte et des icônes.|Wähle, wie Text und Symbole aussehen sollen.|Scegli l'aspetto di testo e icone.|Escolha a aparência do texto e dos ícones.|Выберите вид текста и значков.|Виберіть вигляд тексту та піктограм.
sizeDefault=Default|Predeterminado|默认|預設|標準|Par défaut|Standard|Predefinito|Padrão|Стандарт|Стандартний
sizeMedium=Medium|Mediano|中|中|中|Moyen|Mittel|Medio|Médio|Средний|Середній
sizeLarge=Large|Grande|大|大|大|Grand|Groß|Grande|Grande|Крупный|Великий
quickTitle=Quick Start|Inicio rápido|快速开始|快速開始|クイックスタート|Démarrage rapide|Schnellstart|Avvio rapido|Início rápido|Быстрое начало|Швидкий старт
quickLooking=Looking for nearby devices…|Buscando dispositivos cercanos…|正在查找附近的设备…|正在尋找附近的裝置…|近くのデバイスを探しています…|Recherche d'appareils à proximité…|Suche nach Geräten in der Nähe …|Ricerca di dispositivi nelle vicinanze…|Procurando dispositivos próximos…|Поиск ближайших устройств…|Пошук пристроїв поблизу…
quickSub=Bring your current phone near this one to sign in and set up.|Acerca tu teléfono actual a este para iniciar sesión y configurar.|将您当前的手机靠近此设备以登录并设置。|將你目前的手機靠近此裝置以登入並設定。|現在お使いのスマートフォンをこのデバイスに近づけて、サインインとセットアップを行います。|Approchez votre téléphone actuel de celui-ci pour vous connecter et le configurer.|Halte dein aktuelles Telefon in die Nähe, um dich anzumelden und einzurichten.|Avvicina il tuo telefono attuale a questo per accedere e configurare.|Aproxime seu telefone atual deste para entrar e configurar.|Поднесите текущий телефон к этому, чтобы войти и настроить.|Піднесіть поточний телефон до цього, щоб увійти та налаштувати.
manual=Set Up Without Another Device|Configurar sin otro dispositivo|不使用其他设备进行设置|不使用其他裝置進行設定|他のデバイスなしで設定|Configurer sans autre appareil|Ohne anderes Gerät einrichten|Configura senza un altro dispositivo|Configurar sem outro dispositivo|Настроить вручную|Налаштувати вручну
wifiTitle=Choose a Wi-Fi Network|Elige una red Wi-Fi|选取 Wi-Fi 网络|選擇 Wi-Fi 網絡|Wi-Fiネットワークを選択|Choisir un réseau Wi-Fi|WLAN auswählen|Scegli una rete Wi-Fi|Escolha uma rede Wi-Fi|Выбор сети Wi-Fi|Вибір мережі Wi-Fi
wifiOpen=Open Wi-Fi Settings|Abrir ajustes de Wi-Fi|打开 Wi-Fi 设置|開啟 Wi-Fi 設定|Wi-Fi設定を開く|Ouvrir les réglages Wi-Fi|WLAN-Einstellungen öffnen|Apri impostazioni Wi-Fi|Abrir configurações de Wi-Fi|Открыть настройки Wi-Fi|Відкрити налаштування Wi-Fi
wifiNone=Allow location access to list nearby networks.|Permite el acceso a la ubicación para ver redes cercanas.|允许访问位置信息以列出附近的网络。|允許存取位置以列出附近的網絡。|近くのネットワークを表示するには位置情報へのアクセスを許可してください。|Autorisez l'accès à la position pour lister les réseaux proches.|Standortzugriff erlauben, um Netzwerke in der Nähe aufzulisten.|Consenti l'accesso alla posizione per elencare le reti vicine.|Permita o acesso à localização para listar redes próximas.|Разрешите доступ к геопозиции, чтобы увидеть сети поблизости.|Дозвольте доступ до геолокації, щоб побачити мережі поблизу.
next=Next|Siguiente|下一步|下一步|次へ|Suivant|Weiter|Avanti|Avançar|Далее|Далі
activating=It may take a few minutes to activate your device.|Activar tu dispositivo puede tardar unos minutos.|激活您的设备可能需要几分钟。|啟用你的裝置可能需要幾分鐘。|デバイスのアクティベーションには数分かかる場合があります。|L'activation de votre appareil peut prendre quelques minutes.|Die Aktivierung deines Geräts kann einige Minuten dauern.|L'attivazione del dispositivo potrebbe richiedere qualche minuto.|A ativação do seu dispositivo pode levar alguns minutos.|Активация устройства может занять несколько минут.|Активація пристрою може тривати кілька хвилин.
privTitle=Data & Privacy|Datos y privacidad|数据与隐私|資料與私隱|データとプライバシー|Données et confidentialité|Daten & Datenschutz|Dati e privacy|Dados e privacidade|Данные и конфиденциальность|Дані та конфіденційність
privBody=This device may use your information to improve features and personalize services. Your data stays on this device unless you choose otherwise.|Este dispositivo puede usar tu información para mejorar funciones y personalizar servicios. Tus datos permanecen en el dispositivo salvo que decidas lo contrario.|此设备可能会使用您的信息来改进功能并提供个性化服务。除非您另行选择，数据将保留在此设备上。|此裝置可能會使用你的資料來改進功能並提供個人化服務。除非你另行選擇，資料將保留在此裝置上。|このデバイスは、機能の改善やサービスの最適化のためにあなたの情報を使用することがあります。特に指定しない限り、データはこのデバイスに保存されます。|Cet appareil peut utiliser vos informations pour améliorer les fonctionnalités et personnaliser les services. Vos données restent sur cet appareil sauf indication contraire.|Dieses Gerät kann deine Daten nutzen, um Funktionen zu verbessern und Dienste zu personalisieren. Deine Daten bleiben auf diesem Gerät, sofern du nichts anderes festlegst.|Questo dispositivo può usare le tue informazioni per migliorare le funzioni e personalizzare i servizi. I dati restano sul dispositivo salvo diversa scelta.|Este dispositivo pode usar suas informações para melhorar recursos e personalizar serviços. Seus dados permanecem no dispositivo, a menos que você decida o contrário.|Это устройство может использовать вашу информацию для улучшения функций и персонализации сервисов. Данные остаются на устройстве, если вы не решите иначе.|Цей пристрій може використовувати вашу інформацію для покращення функцій і персоналізації сервісів. Дані залишаються на пристрої, якщо ви не вирішите інакше.
bioTitle=Biometrics|Biometría|生物识别|生物辨識|生体認証|Biométrie|Biometrie|Biometria|Biometria|Биометрия|Біометрія
bioBody=Use your fingerprint or face to unlock. Requires a passcode to be set.|Usa tu huella o rostro para desbloquear. Requiere un código.|使用指纹或面容解锁。需要先设置密码。|使用指紋或面容解鎖。需先設定密碼。|指紋または顔でロック解除します。パスコードの設定が必要です。|Utilisez votre empreinte ou votre visage pour déverrouiller. Nécessite un code.|Mit Fingerabdruck oder Gesicht entsperren. Ein Code ist erforderlich.|Usa impronta o volto per sbloccare. Richiede un codice.|Use sua digital ou rosto para desbloquear. Requer um código.|Разблокировка по отпечатку или лицу. Требуется код-пароль.|Розблокування за відбитком або обличчям. Потрібен пароль.
bioEnable=Enable Biometrics|Activar biometría|启用生物识别|啟用生物辨識|生体認証を有効にする|Activer la biométrie|Biometrie aktivieren|Attiva biometria|Ativar biometria|Включить биометрию|Увімкнути біометрію
later=Set Up Later|Configurar más tarde|稍后设置|稍後設定|あとで設定|Configurer plus tard|Später einrichten|Configura più tardi|Configurar depois|Настроить позже|Налаштувати пізніше
passTitle=Create a Passcode|Crea un código|创建密码|建立密碼|パスコードを作成|Créer un code|Code erstellen|Crea un codice|Criar um código|Создание код-пароля|Створення пароля
passBody=A passcode protects your data on this device.|Un código protege tus datos en este dispositivo.|密码可保护此设备上的数据。|密碼可保護此裝置上的資料。|パスコードはこのデバイスのデータを保護します。|Un code protège vos données sur cet appareil.|Ein Code schützt deine Daten auf diesem Gerät.|Un codice protegge i tuoi dati su questo dispositivo.|Um código protege seus dados neste dispositivo.|Код-пароль защищает ваши данные на этом устройстве.|Пароль захищає ваші дані на цьому пристрої.
passConfirm=Re-enter Your Passcode|Vuelve a introducir el código|请重新输入密码|請重新輸入密碼|パスコードを再入力|Saisissez à nouveau le code|Code erneut eingeben|Reinserisci il codice|Digite o código novamente|Повторите код-пароль|Повторіть пароль
passMismatch=Passcodes didn't match. Try again.|Los códigos no coinciden. Inténtalo de nuevo.|两次输入的密码不一致，请重试。|兩次輸入的密碼不一致，請重試。|パスコードが一致しません。もう一度お試しください。|Les codes ne correspondent pas. Réessayez.|Codes stimmen nicht überein. Erneut versuchen.|I codici non corrispondono. Riprova.|Os códigos não coincidem. Tente novamente.|Код-пароли не совпали. Повторите попытку.|Паролі не збігаються. Спробуйте ще раз.
dataTitle=Apps & Data|Apps y datos|App 与数据|App 與資料|Appとデータ|Apps et données|Apps & Daten|App e dati|Apps e dados|Приложения и данные|Програми та дані
dataBody=Choose how you want to set up your device.|Elige cómo configurar tu dispositivo.|选择设置设备的方式。|選擇設定裝置的方式。|デバイスのセットアップ方法を選択します。|Choisissez comment configurer votre appareil.|Wähle, wie du dein Gerät einrichten möchtest.|Scegli come configurare il dispositivo.|Escolha como configurar seu dispositivo.|Выберите способ настройки устройства.|Виберіть спосіб налаштування пристрою.
dataNew=Don't Transfer Apps & Data|No transferir apps ni datos|不传输 App 与数据|不傳輸 App 與資料|Appとデータを転送しない|Ne rien transférer|Nichts übertragen|Non trasferire app e dati|Não transferir apps e dados|Не переносить приложения и данные|Не переносити програми та дані
dataRestore=Restore from Backup|Restaurar desde copia|从备份恢复|從備份回復|バックアップから復元|Restaurer depuis une sauvegarde|Aus Backup wiederherstellen|Ripristina da backup|Restaurar do backup|Восстановить из копии|Відновити з копії
unavailable=No backups found.|No se encontraron copias.|未找到备份。|找不到備份。|バックアップが見つかりません。|Aucune sauvegarde trouvée.|Keine Backups gefunden.|Nessun backup trovato.|Nenhum backup encontrado.|Копии не найдены.|Копій не знайдено.
acctTitle=Create Account|Crear cuenta|创建账户|建立帳戶|アカウントを作成|Créer un compte|Account erstellen|Crea account|Criar conta|Создание учётной записи|Створення облікового запису
acctSub=Sign up to keep your settings with this device.|Regístrate para guardar tus ajustes en este dispositivo.|注册以将您的设置保存在此设备上。|註冊以將你的設定保存在此裝置上。|登録して設定をこのデバイスに保存します。|Inscrivez-vous pour conserver vos réglages sur cet appareil.|Registriere dich, um deine Einstellungen auf diesem Gerät zu behalten.|Registrati per conservare le impostazioni su questo dispositivo.|Cadastre-se para manter suas configurações neste dispositivo.|Зарегистрируйтесь, чтобы сохранить настройки на этом устройстве.|Зареєструйтесь, щоб зберегти налаштування на цьому пристрої.
fName=Name|Nombre|姓名|姓名|名前|Nom|Name|Nome|Nome|Имя|Ім'я
fEmail=Email|Correo electrónico|电子邮件|電郵|メール|E-mail|E-Mail|Email|E-mail|Эл. почта|Ел. пошта
fPass=Password|Contraseña|密码|密碼|パスワード|Mot de passe|Passwort|Password|Senha|Пароль|Пароль
fPass2=Confirm Password|Confirmar contraseña|确认密码|確認密碼|パスワード（確認）|Confirmer le mot de passe|Passwort bestätigen|Conferma password|Confirmar senha|Подтвердите пароль|Підтвердіть пароль
errName=Enter your name.|Introduce tu nombre.|请输入姓名。|請輸入姓名。|名前を入力してください。|Saisissez votre nom.|Gib deinen Namen ein.|Inserisci il tuo nome.|Digite seu nome.|Введите имя.|Введіть ім'я.
errEmail=Enter a valid email address.|Introduce un correo válido.|请输入有效的电子邮件地址。|請輸入有效的電郵地址。|有効なメールアドレスを入力してください。|Saisissez une adresse e-mail valide.|Gib eine gültige E-Mail-Adresse ein.|Inserisci un indirizzo email valido.|Digite um e-mail válido.|Введите корректный адрес почты.|Введіть дійсну адресу пошти.
errPass=Password must be at least 8 characters.|La contraseña debe tener al menos 8 caracteres.|密码至少需要 8 个字符。|密碼至少需要 8 個字元。|パスワードは8文字以上にしてください。|Le mot de passe doit contenir au moins 8 caractères.|Das Passwort muss mindestens 8 Zeichen haben.|La password deve avere almeno 8 caratteri.|A senha deve ter pelo menos 8 caracteres.|Пароль должен содержать не менее 8 символов.|Пароль має містити щонайменше 8 символів.
errPass2=Passwords don't match.|Las contraseñas no coinciden.|两次输入的密码不一致。|兩次輸入的密碼不一致。|パスワードが一致しません。|Les mots de passe ne correspondent pas.|Passwörter stimmen nicht überein.|Le password non corrispondono.|As senhas não coincidem.|Пароли не совпадают.|Паролі не збігаються.
termsTitle=Terms and Conditions|Términos y condiciones|条款与条件|條款及細則|利用規約|Conditions générales|Allgemeine Bedingungen|Termini e condizioni|Termos e condições|Условия и положения|Умови та положення
termsBody=By continuing you agree to the terms of use. Your settings, passcode and account details are stored only on this device. You can reset them at any time by long-pressing the greeting on the home screen.|Al continuar aceptas los términos de uso. Tus ajustes, código y datos de cuenta se guardan solo en este dispositivo. Puedes restablecerlos manteniendo pulsado el saludo en la pantalla de inicio.|继续即表示您同意使用条款。您的设置、密码和账户信息仅存储在此设备上。您可以随时在主屏幕上长按问候语来重置。|繼續即表示你同意使用條款。你的設定、密碼和帳戶資料僅儲存於此裝置。你可隨時在主畫面長按問候語來重設。|続行すると利用規約に同意したことになります。設定、パスコード、アカウント情報はこのデバイスにのみ保存されます。ホーム画面のあいさつを長押しすると、いつでもリセットできます。|En continuant, vous acceptez les conditions d'utilisation. Vos réglages, votre code et vos informations de compte sont stockés uniquement sur cet appareil. Vous pouvez les réinitialiser en appuyant longuement sur le message d'accueil.|Mit „Weiter“ stimmst du den Nutzungsbedingungen zu. Einstellungen, Code und Kontodaten werden nur auf diesem Gerät gespeichert. Du kannst sie jederzeit durch langes Drücken auf die Begrüßung zurücksetzen.|Continuando accetti i termini d'uso. Impostazioni, codice e dati dell'account sono salvati solo su questo dispositivo. Puoi reimpostarli in qualsiasi momento tenendo premuto il saluto nella schermata Home.|Ao continuar, você concorda com os termos de uso. Suas configurações, código e dados da conta ficam salvos apenas neste dispositivo. Você pode redefini-los pressionando e segurando a saudação na tela inicial.|Продолжая, вы принимаете условия использования. Настройки, код-пароль и данные учётной записи хранятся только на этом устройстве. Сбросить их можно в любой момент долгим нажатием на приветствие на главном экране.|Продовжуючи, ви приймаєте умови використання. Налаштування, пароль і дані облікового запису зберігаються лише на цьому пристрої. Скинути їх можна в будь-який момент довгим натисканням на привітання на головному екрані.
agree=Agree|Aceptar|同意|同意|同意する|Accepter|Zustimmen|Accetta|Concordar|Принять|Прийняти
updTitle=Automatic Updates|Actualizaciones automáticas|自动更新|自動更新|自動アップデート|Mises à jour automatiques|Automatische Updates|Aggiornamenti automatici|Atualizações automáticas|Автообновление|Автооновлення
updBody=Keep your device up to date by installing updates automatically overnight.|Mantén tu dispositivo al día instalando actualizaciones automáticamente por la noche.|在夜间自动安装更新，让设备保持最新。|在夜間自動安裝更新，讓裝置保持最新。|夜間に自動でアップデートをインストールして、デバイスを最新に保ちます。|Gardez votre appareil à jour grâce aux mises à jour automatiques de nuit.|Halte dein Gerät aktuell, indem Updates nachts automatisch installiert werden.|Mantieni aggiornato il dispositivo con aggiornamenti automatici notturni.|Mantenha seu dispositivo atualizado com atualizações automáticas durante a noite.|Устанавливайте обновления автоматически ночью, чтобы устройство всегда было актуальным.|Встановлюйте оновлення автоматично вночі, щоб пристрій був актуальним.
locTitle=Location Services|Servicios de ubicación|定位服务|定位服務|位置情報サービス|Localisation|Ortungsdienste|Localizzazione|Serviços de localização|Службы геолокации|Служби геолокації
locBody=Let apps and services use your location for maps, weather and nearby networks.|Permite que apps y servicios usen tu ubicación para mapas, clima y redes cercanas.|允许 App 和服务使用您的位置信息，用于地图、天气和附近网络。|允許 App 和服務使用你的位置，用於地圖、天氣和附近網絡。|マップ、天気、近くのネットワークのために、Appとサービスが位置情報を使用できるようにします。|Autorisez les apps et services à utiliser votre position pour les plans, la météo et les réseaux proches.|Apps und Dienste dürfen deinen Standort für Karten, Wetter und Netzwerke in der Nähe nutzen.|Consenti ad app e servizi di usare la posizione per mappe, meteo e reti vicine.|Permita que apps e serviços usem sua localização para mapas, clima e redes próximas.|Разрешите приложениям и сервисам использовать геопозицию для карт, погоды и сетей поблизости.|Дозвольте програмам і сервісам використовувати геопозицію для карт, погоди та мереж поблизу.
locEnable=Enable Location Services|Activar ubicación|开启定位服务|開啟定位服務|位置情報サービスをオンにする|Activer la localisation|Ortungsdienste aktivieren|Attiva localizzazione|Ativar localização|Включить службу геолокации|Увімкнути геолокацію
locDisable=Disable Location Services|Desactivar ubicación|关闭定位服务|關閉定位服務|位置情報サービスをオフにする|Désactiver la localisation|Ortungsdienste deaktivieren|Disattiva localizzazione|Desativar localização|Не включать|Не вмикати
stTitle=Screen Time|Tiempo de uso|屏幕使用时间|螢幕使用時間|スクリーンタイム|Temps d'écran|Bildschirmzeit|Tempo di utilizzo|Tempo de uso|Экранное время|Екранний час
stBody=Get weekly reports of how you use your device and set limits for apps you want to use less.|Recibe informes semanales de cómo usas tu dispositivo y fija límites para las apps que quieres usar menos.|获取每周设备使用报告，并为想少用的 App 设置限额。|取得每週裝置使用報告，並為想少用的 App 設定限額。|デバイスの使用状況の週間レポートを受け取り、使用を減らしたいAppに制限を設定できます。|Recevez des rapports hebdomadaires sur votre usage et fixez des limites pour certaines apps.|Erhalte wöchentliche Berichte zur Nutzung und lege Limits für Apps fest.|Ricevi report settimanali sull'uso del dispositivo e imposta limiti per le app.|Receba relatórios semanais de uso e defina limites para apps.|Получайте еженедельные отчёты об использовании и задавайте лимиты для приложений.|Отримуйте щотижневі звіти про використання та встановлюйте ліміти для програм.
anTitle=Analytics|Analíticas|分析|分析|解析|Analyse|Analyse|Analisi|Análises|Аналитика|Аналітика
anBody=Share anonymous usage data to help improve the launcher.|Comparte datos de uso anónimos para ayudar a mejorar el launcher.|共享匿名使用数据，帮助改进启动器。|分享匿名使用資料，協助改進啟動器。|匿名の使用状況データを共有して、ランチャーの改善に協力します。|Partagez des données d'usage anonymes pour améliorer le launcher.|Teile anonyme Nutzungsdaten, um den Launcher zu verbessern.|Condividi dati d'uso anonimi per migliorare il launcher.|Compartilhe dados de uso anônimos para melhorar o launcher.|Делитесь анонимными данными об использовании, чтобы улучшить лаунчер.|Діліться анонімними даними про використання, щоб покращити лаунчер.
anShare=Share Analytics|Compartir analíticas|共享分析数据|分享分析資料|解析を共有|Partager|Analyse teilen|Condividi|Compartilhar|Делиться|Ділитися
anNo=Don't Share|No compartir|不共享|不分享|共有しない|Ne pas partager|Nicht teilen|Non condividere|Não compartilhar|Не делиться|Не ділитися
dispTitle=Display|Pantalla|显示|顯示|ディスプレイ|Affichage|Anzeige|Schermo|Tela|Экран|Екран
light=Light|Claro|浅色|淺色|ライト|Clair|Hell|Chiaro|Claro|Светлая|Світла
dark=Dark|Oscuro|深色|深色|ダーク|Sombre|Dunkel|Scuro|Escuro|Тёмная|Темна
zoom=Zoomed Icons|Iconos ampliados|放大图标|放大圖像|アイコンを拡大|Icônes agrandies|Vergrößerte Symbole|Icone ingrandite|Ícones ampliados|Увеличенные значки|Збільшені піктограми
welcome=Welcome|Bienvenido|欢迎|歡迎|ようこそ|Bienvenue|Willkommen|Benvenuto|Bem-vindo|Добро пожаловать|Ласкаво просимо
ready=Your device is ready.|Tu dispositivo está listo.|您的设备已准备就绪。|你的裝置已準備就緒。|デバイスの準備ができました。|Votre appareil est prêt.|Dein Gerät ist bereit.|Il dispositivo è pronto.|Seu dispositivo está pronto.|Ваше устройство готово.|Ваш пристрій готовий.
start=Get Started|Comenzar|开始使用|開始使用|はじめる|Commencer|Los geht's|Inizia|Começar|Начать|Почати
hi=Hello, %s|Hola, %s|你好，%s|你好，%s|こんにちは、%s さん|Bonjour, %s|Hallo, %s|Ciao, %s|Olá, %s|Привет, %s|Привіт, %s
enterPass=Enter Passcode|Introduce el código|输入密码|輸入密碼|パスコードを入力|Saisissez le code|Code eingeben|Inserisci il codice|Digite o código|Введите код-пароль|Введіть пароль
wrong=Wrong passcode|Código incorrecto|密码错误|密碼錯誤|パスコードが違います|Code incorrect|Falscher Code|Codice errato|Código incorreto|Неверный код-пароль|Неправильний пароль
resetQ=Reset setup and start over?|¿Restablecer y empezar de nuevo?|重置设置并重新开始？|重設並重新開始？|セットアップをリセットしますか？|Réinitialiser la configuration ?|Einrichtung zurücksetzen?|Reimpostare la configurazione?|Redefinir a configuração?|Сбросить настройку и начать заново?|Скинути налаштування та почати заново?
reset=Reset|Restablecer|重置|重設|リセット|Réinitialiser|Zurücksetzen|Reimposta|Redefinir|Сбросить|Скинути
cancel=Cancel|Cancelar|取消|取消|キャンセル|Annuler|Abbrechen|Annulla|Cancelar|Отмена|Скасувати
appInfo=App Info|Info de la app|App 信息|App 資訊|App情報|Infos sur l'app|App-Info|Info app|Info do app|О приложении|Про програму
uninstall=Uninstall|Desinstalar|卸载|解除安裝|アンインストール|Désinstaller|Deinstallieren|Disinstalla|Desinstalar|Удалить|Видалити
imTitle=iMessage & FaceTime|iMessage y FaceTime|iMessage 与 FaceTime|iMessage 與 FaceTime|iMessageとFaceTime|iMessage et FaceTime|iMessage & FaceTime|iMessage e FaceTime|iMessage e FaceTime|iMessage и FaceTime|iMessage і FaceTime
imBody=Send messages and make video calls with friends and family. Your phone number and email may be shared with the service.|Envía mensajes y haz videollamadas con amigos y familia. Tu número y correo pueden compartirse con el servicio.|与亲友收发信息、进行视频通话。您的电话号码和电子邮件可能会与该服务共享。|與親友收發訊息、進行視訊通話。你的電話號碼和電郵可能會與該服務共享。|友人や家族とメッセージやビデオ通話ができます。電話番号とメールアドレスがサービスと共有される場合があります。|Envoyez des messages et passez des appels vidéo à vos proches. Votre numéro et votre e-mail peuvent être partagés avec le service.|Sende Nachrichten und führe Videoanrufe mit Freunden und Familie. Deine Telefonnummer und E-Mail können mit dem Dienst geteilt werden.|Invia messaggi e fai videochiamate ad amici e familiari. Numero ed email possono essere condivisi con il servizio.|Envie mensagens e faça chamadas de vídeo com amigos e família. Seu número e e-mail podem ser compartilhados com o serviço.|Отправляйте сообщения и звоните по видеосвязи друзьям и близким. Ваш номер и почта могут передаваться сервису.|Надсилайте повідомлення та телефонуйте по відео друзям і родині. Ваш номер і пошта можуть передаватися сервісу.
siriTitle=Siri|Siri|Siri|Siri|Siri|Siri|Siri|Siri|Siri|Siri|Siri
siriBody=Ask for help, get suggestions and do things hands-free. You can set this up later in Settings.|Pide ayuda, recibe sugerencias y haz cosas sin manos. Puedes configurarlo más tarde en Ajustes.|寻求帮助、获取建议，解放双手。您可以稍后在设置中进行配置。|尋求協助、取得建議，解放雙手。你可以稍後在設定中進行設定。|手を使わずに、ヘルプや提案を受けられます。あとで設定からセットアップできます。|Demandez de l'aide, recevez des suggestions et agissez sans les mains. Vous pourrez le configurer plus tard dans les Réglages.|Frag nach Hilfe, erhalte Vorschläge und steuere freihändig. Du kannst das später in den Einstellungen einrichten.|Chiedi aiuto, ricevi suggerimenti e fai le cose a mani libere. Puoi configurarlo più tardi in Impostazioni.|Peça ajuda, receba sugestões e faça tudo sem as mãos. Você pode configurar depois em Ajustes.|Просите о помощи, получайте подсказки и управляйте без рук. Siri можно настроить позже в настройках.|Просіть про допомогу, отримуйте підказки та керуйте без рук. Siri можна налаштувати пізніше в налаштуваннях.
appAnTitle=App Analytics|Analíticas de apps|App 分析|App 分析|App解析|Analyse des apps|App-Analyse|Analisi delle app|Análises de apps|Аналитика приложений|Аналітика програм
appAnBody=Let app developers see anonymous usage and crash data to improve their apps.|Permite que los desarrolladores vean datos anónimos de uso y fallos para mejorar sus apps.|让 App 开发者查看匿名使用和崩溃数据，以改进其 App。|讓 App 開發者查看匿名使用和當機資料，以改進其 App。|Appの開発者が匿名の使用状況とクラッシュデータを確認し、Appを改善できるようにします。|Permettez aux développeurs de voir des données anonymes d'usage et de plantage pour améliorer leurs apps.|Entwickler dürfen anonyme Nutzungs- und Absturzdaten sehen, um ihre Apps zu verbessern.|Consenti agli sviluppatori di vedere dati anonimi di utilizzo e arresti anomali per migliorare le app.|Permita que desenvolvedores vejam dados anônimos de uso e falhas para melhorar seus apps.|Разрешите разработчикам видеть анонимные данные об использовании и сбоях, чтобы улучшать приложения.|Дозвольте розробникам бачити анонімні дані про використання та збої, щоб покращувати програми.
unlock=Unlock|Desbloquear|解锁|解鎖|ロック解除|Déverrouiller|Entsperren|Sblocca|Desbloquear|Разблокировать|Розблокувати
"""
}
