# Резюме как Android-приложение (Kotlin)

Моё резюме в виде нативного Android-приложения. Первая вкладка — резюме, остальные — рабочие демо на стеке продуктовой Android-разработки и на задачах из финтеха.

> Разработано в AI-first процессе: архитектуру, требования и ревью задавал я, код генерировал и проверял вместе с AI-ассистентом (Claude Code).

## Возможности
- **Кредитный калькулятор**: аннуитетный и дифференцированный график платежей. Расчёт в `BigDecimal` с округлением до копеек, последний платёж гасит остаток долга ровно до нуля.
- **Кастомный View** `DonutChartView`: анимированная кольцевая диаграмма «долг / переплата». В ней свои `onMeasure`, нет аллокаций в `onDraw`, состояние сохраняется при повороте экрана, есть `contentDescription` для доступности.
- **Курсы ЦБ РФ**: загрузка через Retrofit + OkHttp и кэш в Room. Работает по схеме offline-first: экран читает из БД, сеть только обновляет кэш. Обновление жестом «потянуть вниз», при ошибке показываются сохранённые данные.

## Архитектура
MVVM + Repository, слои `domain` / `data` / `ui`.

| Что | Чем |
|---|---|
| UI | Fragments, ViewBinding, RecyclerView + ListAdapter/DiffUtil, Material 3 |
| Состояние | ViewModel; LiveData (калькулятор), StateFlow + `repeatOnLifecycle` (курсы) |
| Асинхронность | Kotlin Coroutines, Flow, инжектируемый `IoDispatcher` |
| Сеть | Retrofit 2, OkHttp 4, Gson |
| БД | Room (DAO, Flow, `@Transaction`) |
| DI | Hilt (Dagger 2) |
| Тесты | JUnit 4, kotlinx-coroutines-test, фейки вместо моков |

## Сборка
```
./gradlew testDebugUnitTest
./gradlew assembleDebug
```
Нужен JDK 17–21 и Android SDK 34.
