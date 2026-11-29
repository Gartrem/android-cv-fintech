# Резюме как Android-приложение · FinTech-демо на Kotlin

![CI](../../actions/workflows/ci.yml/badge.svg)

Моё резюме в виде нативного Android-приложения. Первая вкладка — резюме, остальные — рабочие демо на стеке продуктовой Android-разработки и на задачах из финтеха.

> Разработано в AI-first процессе: архитектуру, требования и ревью задавал я, код генерировал и проверял вместе с AI-ассистентом (Claude Code). Каждое решение ниже я могу объяснить и защитить.

## Экраны
| Резюме | Кредитный калькулятор | Курсы ЦБ |
|---|---|---|
| <img src="docs/resume.png" width="260"> | <img src="docs/loan.png" width="260"> | <img src="docs/rates.png" width="260"> |
| Карточки, контакты, ключевые цифры | Аннуитет / дифференцированный, досрочное погашение, два анимированных графика | Офлайн-кэш, обновление жестом «потянуть вниз», поиск с debounce |

Есть светлая и тёмная тема (Material 3, DayNight).

## Архитектура

```
:core:domain   чистый Kotlin, без Android SDK
  LoanCalculator, RateFilter, модели
:app
  data/   Retrofit API · Room DAO · Repository (offline-first)
  di/     Hilt-модули: сеть, БД, диспетчеры, Rx-планировщики
  ui/     Fragment + ViewModel (MVVM), ViewBinding, кастомные View
```

- **MVVM + Repository.** UI зависит только от ViewModel, ViewModel — от интерфейса `RateRepository`.
- **Offline-first.** Экран курсов всегда читает из Room (`Flow`), сеть только обновляет кэш. При ошибке сети на экране остаются сохранённые данные и показывается баннер.
- **Деньги в `BigDecimal`.** Расчёт ведётся с округлением `HALF_EVEN` до копеек, последний платёж гасит остаток ровно до нуля. Сумма тел платежей равна сумме кредита, это проверяется тестом.
- **Coroutines и RxJava 2 вместе, каждое по назначению.** Данные идут через корутины и Flow, пользовательский ввод — через Rx (`debounce` + `distinctUntilChanged`). `Scheduler` и `CoroutineDispatcher` внедряются через DI, поэтому тесты идут на виртуальном времени.
- **LiveData и StateFlow.** LiveData в калькуляторе (простое однократное состояние), StateFlow + `repeatOnLifecycle` в курсах (объединение нескольких потоков).

### Кастомные View
- `DonutChartView` — кольцо «долг / переплата». Свой `onMeasure` (квадрат), анимация через `ValueAnimator`, сохранение состояния при повороте, `contentDescription`.
- `BalanceChartView` — график остатка долга: по графику (пунктир) и с досрочкой (линия с заливкой). Прорисовка анимирована через `PathMeasure.getSegment`, пути пересчитываются только при смене данных или размера, в `onDraw` нет аллокаций.

## Стек
Kotlin · MVVM · ViewModel · LiveData · StateFlow · Coroutines/Flow · RxJava 2 · Retrofit 2 · OkHttp 4 · Gson · Room · Hilt (Dagger 2) · ViewBinding · RecyclerView/DiffUtil · Material 3

## Качество
| Что | Чем |
|---|---|
| Unit-тесты (21) | JUnit 4, kotlinx-coroutines-test, RxJava `TestScheduler`, `InstantTaskExecutorRule`, MockWebServer, фейки вместо моков |
| Инструментальные (2) | Room in-memory DAO, Espresso UI-тест навигации и расчёта, прогнаны на эмуляторе Android 14 |
| Статический анализ | detekt, Android Lint (сборка падает при ошибках) |
| CI | GitHub Actions: detekt → тесты → Lint → APK как артефакт |

## Сборка
```
./gradlew detekt test :app:lintDebug :app:assembleDebug
./gradlew connectedDebugAndroidTest   # нужен эмулятор или устройство
```
Нужны JDK 17–21 и Android SDK 34.
