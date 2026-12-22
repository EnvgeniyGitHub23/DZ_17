# ДЗ 17 — «Кинобаза»

Учебное Android-приложение: каталог фильмов с рейтингами Кинопоиска.
Данные берутся из публичного API **«ПоискКино»** (poiskkino.dev), который
агрегирует информацию о фильмах из Кинопоиска, TMDb и IMDb.

## Идея

Три экрана по условиям задания:

1. **Экран 1 — фильтрованный список** (вкладка «Фильтры»). Панель фильтров:
   жанр, рейтинг Кинопоиска, диапазон годов, сортировка (по рейтингу /
   по году). Результаты — запрос `GET /v1.5/movie` с параметрами
   `genres.name`, `rating.kp`, `year`, `sortField`, `sortType`.
   Выбор фильтров переживает поворот экрана (`onSaveInstanceState`).
2. **Экран 2 — список фильмов с картинками** (вкладка «Каталог»).
   Топ-30 работ по рейтингу КП; сетка `GridLayoutManager` на 2 колонки:
   каждая плитка — квадратная `CardView` с постером на всю карточку и
   названием/годом/рейтингом поверх затемняющей подложки снизу.
3. **Экран 3 — detailed-фрагмент** (третья вкладка «Фильм»). Фильм
   выбирается тапом по карточке в «Фильтрах» или «Каталоге»:
   `MainActivity` запоминает id и переключает вкладку; до выбора
   показывается заглушка, выбранный id переживает поворот экрана.
   Загружает развернутую информацию по id:
   `GET /v1.5/movie/{id}` — постер, год, страна, длительность, рейтинги
   КП/IMDb, жанры, описание, кнопка «Смотреть трейлер» (открывает YouTube).
   Системная кнопка «Назад» с этого экрана возвращает на вкладку,
   с которой был переход («Фильтры» или «Каталог»).

## Пункты задания

| Пункт | Как выполнен |
|---|---|
| 1. Три и более фрагмента | `FiltersFragment` (экран 1), `CatalogFragment` (экран 2), `DetailFragment` (экран 3) |
| 2. BottomNavigationView | `binding.bottomNav` + меню `res/menu/bottom_nav_menu.xml`, показ/скрытие фрагментов через `show/hide` |
| 3. Иконка и splash screen | адаптивная иконка `ic_launcher` (треугольник «плей»), splash через `androidx.core:core-splashscreen` |
| 4. ViewBinding | `buildFeatures { viewBinding = true }`, binding во всех активностях и фрагментах |

## API

База: `https://api.poiskkino.dev`, авторизация — заголовок `X-API-KEY`.

| Метод | Назначение |
|---|---|
| `GET /v1.5/movie?sortField=rating.kp&sortType=-1&rating.kp=7-10&limit=30` | каталог (экран 2) |
| `GET /v1.5/movie?genres.name=комедия&rating.kp=8-10&year=1990-2000&sortField=…` | фильтрованный список (экран 1) |
| `GET /v1.5/movie/{id}` | развернутая информация (экран 3) |

Токен API получен в личном кабинете [dashboard.poiskkino.dev](https://dashboard.poiskkino.dev/)
и прокинут в код через `buildConfigField` в `app/build.gradle.kts`
(`BuildConfig.KINO_API_KEY`); заголовок добавляет OkHttp-интерцептор
в `api/ApiProvider.kt`.

## Технологии

- Kotlin, ViewBinding, Fragments + BottomNavigationView
- Retrofit 2 + Gson converter (модели в `model/Movie.kt`)
- Coroutines для сетевых запросов
- Glide для отображения постеров; загрузка байтов — через `util/ImageLoader`
  (скачивание частями с ретраями: сеть оператора обрывает длинные
  соединения к CDN картинок, обычная загрузка не завершается)
- `androidx.core:core-splashscreen` для splash screen
- `CardView` (material) для карточек списка

## Структура

```
app/src/main/java/ru/homework/dz_17/
├── MainActivity.kt          # три вкладки BottomNavigationView
├── api/
│   ├── ApiProvider.kt       # Retrofit + заголовок X-API-KEY
│   └── KinoApi.kt           # описание эндпоинтов
├── model/Movie.kt           # модели ответа API
├── ui/
│   ├── common/MovieAdapter.kt   # общий адаптер карточек фильмов
│   ├── filters/FiltersFragment.kt  # экран 1: фильтрованный список
│   ├── catalog/CatalogFragment.kt  # экран 2: список с картинками
│   └── detail/DetailFragment.kt    # экран 3: detailed-фрагмент
└── util/
    ├── ImageLoader.kt       # загрузка картинок частями + кэш
    └── ImageLoading.kt      # ImageView.loadPoster(url)
```

## План работы

1. Изучить документацию API «ПоискКино», получить токен, проверить запросы
   и параметры фильтров (жанр, рейтинги, годы, сортировка).
2. Спроектировать модели ответа и API-слой (Retrofit).
3. Сверстать экраны: фильтрованный список, каталог карточек, карточка фильма.
4. Подключить BottomNavigationView и навигацию между фрагментами.
5. Реализовать загрузку постеров с ретраями и сохранение фильтров
   при повороте экрана.
6. Иконка + splash screen, ViewBinding, проверка на эмуляторе.