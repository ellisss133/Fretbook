# 🎸 Fretbook

Приложение для гитаристов: умный блокнот для разборов песен. Каждый разбор хранит название, исполнителя, описание, обложку, текст и аккорды, а встроенный режим практики включает метроном (с работой в фоне) и автопрокрутку текста под нужный темп.

Семестровая работа по дисциплине «Мобильная разработка». Стек: **Kotlin + Jetpack Compose + Hilt + Room + WorkManager**.

---

## Возможности

- Список разборов с поиском по названию и исполнителю
- Создание / редактирование / удаление разбора, обложка из галереи
- Режим практики: метроном в фоне (foreground Service) + визуальный маятник
- Автопрокрутка текста с регулировкой скорости
- Настройки: тема (светлая / тёмная / системная), кастомный цвет акцента, язык
- Ежедневное напоминание позаниматься (WorkManager)

---

## Архитектура

Проект разбит на 3 Gradle-модуля. Зависимости направлены строго внутрь:

```
:app   (presentation: Compose UI, ViewModel, Service, WorkManager)
  │
  ▼
:data  (Room, репозитории, маппинг DTO → Domain, DataStore)
  │
  ▼
:core  (domain: модели, интерфейсы репозиториев, UseCase'ы — чистый Kotlin)
```

`:core` не знает ни про Android, ни про базу. `:data` реализует контракты из `:core`. `:app` зависит от обоих, но вся бизнес-логика идёт через UseCase'ы.

---

## Где в коде каждый обязательный критерий

| Критерий | Где смотреть в коде |
|---|---|
| **Чистая архитектура (слои, ≥2 модуля, DI)** | модули `:core` / `:data` / `:app`; `core/domain/usecase/*` — UseCase'ы; `core/domain/repository/SongRepository.kt` — интерфейс; `data/repository/SongRepositoryImpl.kt` — реализация; `data/di/DataModule.kt` — Hilt-модуль (`@Provides`, `@Binds`) |
| **Маппинг DTO → Domain** | `data/mapper/SongMapper.kt` (`SongEntity.toDomain()` / `Song.toEntity()`) |
| **DI (Hilt)** | `FretbookApp.kt` (`@HiltAndroidApp`); `@HiltViewModel` во всех ViewModel; `@Inject constructor` в UseCase'ах и репозитории |
| **Фоновые задачи: Service** | `app/service/MetronomeService.kt` — foreground Service (метроном), нотификация с управлением |
| **Фоновые задачи: BroadcastReceiver** | `app/service/MetronomeActionReceiver.kt` — кнопка «Стоп» из нотификации |
| **Фоновые задачи: WorkManager + Constraints** | `app/work/PracticeReminderWorker.kt` (`@HiltWorker`), `app/work/ReminderScheduler.kt` (PeriodicWork, `setRequiresBatteryNotLow`) |
| **Анимации (тип 1)** | `app/ui/practice/PracticeScreen.kt` — пульс на удар (`Animatable`); `app/ui/practice/PendulumView.kt` — качание маятника (`ValueAnimator`) |
| **Анимации (тип 2)** | `app/ui/practice/PracticeScreen.kt` — автоскролл текста (`animateScrollBy`); `app/ui/settings/SettingsScreen.kt` — переходы цвета (`animateColorAsState`, `animateFloatAsState`) |
| **XML-разметка + Compose** | `app/res/layout/view_pendulum.xml` (нативная `PendulumView`), встроена в Compose через `AndroidView` в `PracticeScreen.kt`; передача BPM/состояния из Compose-стейта во View через `update` |
| **Gradle: buildTypes + R8** | `app/build.gradle.kts` — `release { isMinifyEnabled = true }` + ProGuard |
| **Gradle: ≥2 productFlavors** | `app/build.gradle.kts` — `free` / `pro` (разный `applicationIdSuffix`, feature-флаги `AI_ENABLED`, `MAX_SONGS`) |
| **Качество / UX** | состояния загрузки (`CircularProgressIndicator`), пустые состояния (`EmptyState`), валидация (`SaveSongUseCase`), подтверждение удаления (`AlertDialog`), запрос разрешения на уведомления (`MainActivity`) |

---

## Сборки (flavors)

| Вариант | Отличия |
|---|---|
| `freeDebug` / `freeRelease` | `applicationId` = `com.fretbook.app.free`, лимит разборов, AI выключен |
| `proDebug` / `proRelease` | полный функционал, AI-флаг включён |

Переключение: панель **Build Variants** в Android Studio.

---

## Скриншоты

![Главный экран](screenshots/home.png)
![Практика](screenshots/practice.png)
![Настройки](screenshots/settings.png)
![Редактор](screenshots/edit.png)

---

## Сборка и запуск

1. Android Studio (Narwhal+), JDK 17, Android SDK 36
2. Открыть проект, дождаться Gradle Sync
3. Выбрать вариант сборки `proDebug` в Build Variants
4. Run на эмуляторе (API 33+) или устройстве

APK release-сборки лежит в разделе **Releases** этого репозитория.
