# MyPet — Android-приложение "LifePet"

## 📋 Обзор проекта

**MyPet** (отображаемое имя: **LifePet**) — это Android-приложение на Kotlin, разработанное как "дневник питомца" с интеграцией VK (ВКонтакте). Приложение использует VK SDK 4.1.0 для аутентификации, профиля пользователя и публикации фото питомца на стену. Локальное хранение — Room (6 сущностей, миграции 1→6), навигация — через `Intent` (Jetpack Navigation удалён как мёртвый код), тема — Material 3 с Dynamic Color, есть локализация ru/en.

- **Тип**: Мобильное Android-приложение
- **Язык**: Kotlin (с небольшой примесью Java)
- **Пакет**: `com.smock210.mypet`
- **Текущее имя**: `LifePet` (из `strings.xml`)

---

## 🏗 Архитектура

Проект имеет стандартную для Android-студии структуру Gradle с одним модулем `app`.

### Ключевые компоненты

| Компонент | Назначение |
|---|---|
| `SplashActivity` | Лаунчер на SplashScreen API (`core-splashscreen`, тема `Theme.SplashScreen`), сразу открывает `MainActivity`. |
| `MainActivity` | Список питомцев (RecyclerView + `NewPetAdapt`), свайп-удаление с Undo-Snackbar, поиск через `SearchView`, options-menu `title_menu.xml` (вход/выход, привязка VK). |
| `MainDetailActivity` | Карточка питомца: фото-галерея, запись видео, публикация в VK, график веса, переход в `health.HealthActivity`. |
| `AddPetActivity` | Хост `ui.AddPetFragment` — форма добавления **и редактирования** питомца (`EXTRA_PET_ID`). |
| `health.HealthActivity` | TabLayout + ViewPager: `VaccinationFragment`, `VetVisitFragment`. |
| `VkApplication` | Custom `Application`, обрабатывает истечение VK-токена, применяет Material 3 Dynamic Color. Зарегистрирован в манифесте. |
| `ToolsActivity` | Универсальный контейнер экранов: калькулятор кормления, экспорт данных, оценка состояния, карта клиник, диагностика VK. |
| `NewPetAdapt` | Адаптер RecyclerView списка питомцев (`ListAdapter` + `DiffUtil`). |
| `sqlClass/*` | Room-слой: `AppDatabase` (v6, миграции 1→6), сущности `PetData`, `Vaccination`, `VetVisit`, `PetPhoto`, `WeightRecord`; DAO `EmployeeDao` (insert возвращает id), `HealthDao`, `PetPhotoDao`, `WeightDao`. Есть Flow-варианты запросов. |
| `ui/auth/*` | Способы входа: `AuthProvider` (общий интерфейс), `LoginActivity` (email/пароль, VK ID через `VKID.instance.authorize` + `VKIDAuthCallback`; legacy VK-вход удалён 08.12.2026), `GoogleAuthProvider` (Google Sign-In), `HuaweiAuthProvider` (Huawei ID через OAuth 2.0/OIDC в браузере, PKCE S256, профиль из `id_token`), `AuthConfig` (учётные данные), `AuthProviders` — выбор провайдера по устройству. Эндпоинты Huawei: `oauth-login.cloud.huawei.com` (см. `/.well-known/openid-configuration`). |
| `auth/*` | Интеграция Auth API (`AUTH_API.md`, 06.11.2026): `AuthRepository` — единственная точка вызовов, `AuthValidation`, `AuthErrorText`; `auth/network/*` — Retrofit/OkHttp, DTO, `TokenStore` (`EncryptedSharedPreferences`), `AuthInterceptor` (Bearer), `TokenAuthenticator` (refresh при 401), `ApiClient` (таймауты, debug BASIC-логи, `sessionExpired`). VK: `VkLoginRequest(access_token?, id_token?)` → `POST /authApi/login/vk/`; VK ID шлёт `id_token` из `AccessToken.idToken`, `access_token` оставлен только для совместимости на уровне API (в UI legacy VK-вход и «Привязать ВК» удалены 08.12.2026). |
| `ui/auth/*Activity.kt` | Экраны Auth API: `LoginActivity`, `RegisterActivity`, `ProfileActivity`, `PasswordChangeActivity`, `PasswordResetActivity`, `PasswordResetConfirmActivity`. |
| `viewmodel/PetViewModel` | AndroidViewModel со StateFlow (`pets`, `vaccinations`, `visits`, `photos`, `weights`), реактивно из Room; снапшот для Undo-удаления. |

### Навигация

- Jetpack Navigation **удалён** (21.10.2026): графы `nav_graph`/`nav_graph2` и шаблонные фрагменты (`MainLoginForm`, `First*/Second*`) удалены как мёртвый код. Переходы между экранами — через `Intent`.

### Зависимости

| Зависимость | Версия |
|---|---|
| Android Gradle Plugin | `8.10.1` |
| Kotlin Gradle Plugin | `1.9.24` |
| Gradle | `8.11.1` |
| compileSdk / targetSdk | `36` |
| minSdk | `26` |
| Java | `11` |
| Material Components | `1.12.0` (темы на Material 3 + Dynamic Color) |
| SplashScreen | `1.0.1` |
| ViewPager2 | `1.1.0` (вкладки «Здоровье») |
| Room | `2.6.1` |
| Picasso | `2.8` |
| ExifInterface | `1.3.7` (поворот фото при импорте перед пережатием) |
| VK SDK | `4.1.0` (legacy: публикации на стену, App ID 54841026 «Жизнь петомца», scope PHOTOS/EMAIL/PHONE) |
| VK ID SDK | `com.vk.id:vkid:2.7.3` + плагин `vkid.manifest.placeholders:1.1.0` (вход через VK ID, Nexus-репозитории) |
| Auth API | Retrofit `2.11.0`, converter-gson `2.11.0`, OkHttp `4.12.0`, logging-interceptor `4.12.0` (URL — `BuildConfig.AUTH_BASE_URL`) |
| Firebase Auth | отключён (выбран VK; класс FirebaseAuthHelper удалён) |
| DataStore / security-crypto / Biometric | `1.1.6` / `1.1.0-alpha06` / `1.2.0-alpha05` |
| Корутины (+ play-services) | `1.9.0` / `1.9.0` |
| Maps / Location | `18.2.0` / `21.3.0` |
| Google Sign-In / Browser (Custom Tabs) | `play-services-auth:21.1.0` / `browser:1.8.0` |
| HMS SDK (Huawei ID) | `hwid:6.15.0.300`, `base:6.13.0.304`, `hmf:tasks:1.5.2.301` (репозиторий Huawei, `metadataSources { artifact() }` + явный тип `@aar`) |
| Локализация | `values` (ru) + `values-en` (en) |

---

## 🚀 Сборка и запуск

### Сборка (debug)

```bash
./gradlew assembleDebug
```

### Установка на устройство

```bash
./gradlew installDebug
```

### Сборка (release, подписанная)

```bash
./gradlew assembleRelease
# результат: app/build/outputs/apk/release/app-release.apk
```

Подпись читается из `keystore.properties` (в `.gitignore`):
`storeFile`, `storePassword`, `keyAlias`, `keyPassword`.
Сам keystore (`keystore/mypet-release.jks`) тоже не коммитится — **сохраните его**,
иначе обновления приложения будет невозможно подписать тем же ключом.

### Тесты

```bash
./gradlew test                # unit tests (JUnit4)
./gradlew connectedAndroidTest # instrumented tests (Espresso)
```

> ⚠️ **Примечание**: Перед сборкой убедитесь, что `local.properties` (Android SDK,
> `VK_APP_ID`, `VK_CLIENT_SECRET`, `AUTH_BASE_URL`) и `keystore.properties`
> настроены корректно. `google-services.json` не используется (Firebase отключён).

> 🔐 **Безопасность Huawei**: release-сборка должна быть подписана release-ключом,
> а не debug-сертификатом. В манифесте `allowBackup=false`, `MainActivity` не exported,
> `USE_EXACT_ALARM` не запрашивается, cleartext разрешён только для loopback Huawei ID.
> Trust-all TLS (`AUTH_INSECURE_DEBUG_TLS`) существует только в debug-исходниках.

---

## 📁 Структура ключевых файлов

```
MyPet-master/
├── build.gradle              # Корневой buildscript (AGP, Kotlin) + VKID manifest placeholders
├── settings.gradle           # pluginManagement/dependencyResolutionManagement (Nexus VK ID), include ':app'
├── gradle.properties          # AndroidX, Jetifier, Kotlin code style
├── gradle/wrapper/
│   └── gradle-wrapper.properties  # Gradle 7.4
├── app/
│   ├── build.gradle          # Модуль app (аггрегация зависимостей)
│   ├── google-services.json  # Firebase конфигурация
│   ├── proguard-rules.pro    # Пустой (minifyEnabled=false)
│   ├── src/main/
│   │   ├── AndroidManifest.xml   # активности приложения + Auth API, разрешения (INTERNET, камера, календарь, уведомления, геолокация)
│   │   ├── java/com/smock210/mypet/  # Исходники
│   │   │   ├── auth/             # Auth API: Repository, validation, network/* (Retrofit, JWT, Authenticator)
│   │   │   ├── ui/auth/          # экраны входа/регистрации/профиля/паролей + провайдеры Google/Huawei
│   │   └── res/                   # Ресурсы
│   ├── src/test/             # Unit-тесты (ExampleUnitTest)
│   └── src/androidTest/      # Instrumented-тесты (ExampleInstrumentedTest)
└── GIGACODE.md               # Текущий файл
```

---

## 🧩 Обнаруженные проблемы (дефекты)

Статус на 21.10.2026 (частично исправлено, см. FIX_PLAN.md):

1. ~~`VkApplication` не зарегистрирован в манифесте~~ — **исправлено**.
2. ~~Room-сущности непубличные~~ — **исправлено** (`sqlClass/*` — top-level).
3. ~~`SQLPetDatabase` — заглушка~~ — **удалён** (заменён Room).
4. Пустой `proguard-rules.pro` — при `minifyEnabled=false` не критично, но при замене на `true` — сломается.
5. ~~Пакет `clasess`~~ — **исправлено** (`classes`).
6. ~~`FirstFragment` отсутствует~~ — граф `nav_graph` и `First/SecondFragment` **удалены** как неиспользуемые.
7. **Баг pet_id**: `MainActivity` не передавал `EXTRA_PET_ID` → записи писались с `petId = 0`. **Исправлено 21.10.2026**.
8. Не хватало разрешений `POST_NOTIFICATIONS`/`SCHEDULE_EXACT_ALARM`/`WRITE_EXTERNAL_STORAGE` (maxSdk 28)/`CAMERA` — **добавлены в манифест** (runtime-запросы ещё не везде сделаны).
9. Напоминания не планируются (никто не вызывает `NotificationHelper`) — см. FIX_PLAN.md, фаза 3.
10. Экраны без точек входа: `ExportDataFragment`, `FeedingCalculatorFragment`, `HealthScaleFragment`, `MapsFragment` — см. FIX_PLAN.md, фаза 2.
11. ~~`MainLoginForm`/`RegistrActivity` — мёртвые точки входа~~ — оба удалены; `menu_toggle_theme` теперь реализован (тема из DataStore).
12. **Firebase**: зависимости отключены (плагина `google-services` в проекте нет, вход через VK). `google-services.json` остался в `app/` — можно удалить.
13. `maps/ClinicRepository` возвращает mock-данные клиник (демо), но их адреса геокодируются через `Geocoder` — реальный поиск по Places API требует ключа Google.
15. **Авторизация VK**: ошибка «Invalid request: application is blocked» приходит от сервера VK — приложение 51420569 должно быть опубликовано (или тестовый аккаунт добавлен в разработчики), а в его настройках Android должны совпадать пакет `com.smock210.mypet` и SHA-1 подписи. Точные значения показывает экран «Диагностика VK».
16. **Auth API — блокеры на сервере (06.11.2026)**: TLS-сертификат самоподписанный и просрочен (27.10.2025), SAN только `www.` → в debug временно включён `AUTH_INSECURE_DEBUG_TLS`; `GOOGLE_CLIENT_ID` на сервере — плейсхолдер (Google-вход вернёт `401`); эндпоинта Huawei нет; письма сброса не уходят (`EMAIL_BACKEND=console`, только `debug_code`). Подробно — `FIX_PLAN.md`, запись 06.11.2026.
17. **Huawei security (26.11.2026)**: предупреждение на устройстве Huawei → release подписан release-ключом, `allowBackup=false`, `MainActivity exported=false`, `USE_EXACT_ALARM` убран, trust-all TLS только в debug. Sideload-APK всё равно может показывать предупреждение; полностью — только через AppGallery. Release-вход в Auth API требует валидного TLS-сертификата сервера. Подробно — `FIX_PLAN.md`, запись 26.11.2026.
18. **Аудит безопасности (08.12.2026)**: на сервере публично отдавались `settings.pyc` (`SECRET_KEY`, пароль БД), `debug.log` (хэши паролей, email, refresh-токены) и работал `DEBUG=True` (код сброса пароля в ответе). Исправлено: `DEBUG=False`, ротация `SECRET_KEY`, консольный лог, `.htaccess`, удаление файлов; привязка по email — только при `email_verified is True`. В клиенте: удалён несуществующий `VKIDRedirectActivity` (SDK сам ловит `vk54841027://vk.ru`), Huawei Base64 совместим с API 23, диагностика и userID-лог только в debug. Осталось: сменить пароль БД, сбросить пароли пользователей, валидный TLS. Подробно — `FIX_PLAN.md`, запись 08.12.2026.
19. **Target API 36 (23.12.2026)**: подняты `compileSdk`/`targetSdk` до 36, AGP 8.10.1, Gradle 8.11.1; release APK/AAB собраны и подписаны. Yandex MapKit `4.7.0-lite → 4.19.0-lite` (16-КБ выравнивание `libmaps-mobile.so`), `minSdk 23 → 26`. В более новых MapKit 4.22+ классы собраны под Java 21 (class major 65) и требуют Kotlin 2.x — остаёмся на 4.19.0-lite. Подробно — `FIX_PLAN.md`, запись 23.12.2026.
14. ~~Тест миграции Room не написан~~ — **исправлено**: `MigrationTest.kt` (3 теста) прогоняет `MIGRATION_4_5` и `MIGRATION_5_6` вручную через `SupportSQLiteOpenHelper`, без `exportSchema = true`.

---

## 💡 Разработческие конвенции (выводы)

- **Именование**: Котлин-стиль `camelCase` для функций/переменных, `PascalCase` для классов.
- **ViewBinding**: Используется в `MainLoginForm` и части фрагментов (`First2Fragment`, `Second2Fragment`).
- **RecyclerView**: Адаптеры используют внутренний интерфейс колбэков (`OnItemClickListener`, `OnLongClickListener`).
- **Тестирование**: Минимальное — `ExampleUnitTest.kt` (JUnit) и `ExampleInstrumentedTest.kt` (Espresso).
- **Git**: Игнорируются файлы `.iml`, `.gradle`, `.idea/`, `build/`, `local.properties`.

---

## 🛠 Использование GIGACODE.md

Данный файл является контекстом для GigaCode-агента при последующих интеракциях с проектом. Агент использует его для:

- Понимания архитектуры и структуры проекта
- Выбора корректных команд сборки
- Следования существующим конвенциям при модификации кода
- Определения точек интеграции (навигация, VK, Firebase, Room, Picasso)

---

*Сгенерировано: 25 июня 2026 г.*

## GigaCode Added Memories
- Проект MyPet (LifePet) — дневник питомца. Полный функционал: аутентификация (VK + Firebase), питомцы (Room + CRUD), прививки (Vaccination), записи к ветеринару (VetVisit), календарь (CalendarContract), свайп-удаление, DataStore, Splash Screen, тесты (DatabaseTest + NavigationTest), 2 nav-графа. Все 10 задач по health-функционалу выполнены.
