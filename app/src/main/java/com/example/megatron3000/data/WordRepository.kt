package com.example.megatron3000.data

import android.content.Context
import org.json.JSONArray

object WordRepository {

    // Заглушка из 100 русских слов.
    // Когда появится файл app/src/main/assets/words.json, достаточно раскомментировать чтение из assets.
    private val fallbackWords = listOf(
        "Мишка", "Черемша", "Космос", "Ракета", "Горизонт", "Планета", "Океан", "Волна", "Шторм", "Маяк",
        "Компас", "Карта", "Остров", "Вулкан", "Ледник", "Пустыня", "Оазис", "Караван", "Верблюд", "Сфинкс",
        "Пирамида", "Загадка", "Секрет", "Ключ", "Замок", "Башня", "Рыцарь", "Дракон", "Легенда", "Свиток",
        "Алхимия", "Кристалл", "Изумруд", "Рубин", "Сапфир", "Алмаз", "Золото", "Серебро", "Бронза", "Железо",
        "Механизм", "Шестерня", "Пружина", "Маятник", "Секунда", "Минута", "Вечность", "Память", "Мечта", "Идея",
        "Творчество", "Музыка", "Мелодия", "Аккорд", "Ритм", "Гитара", "Пианино", "Скрипка", "Флейта", "Барабан",
        "Художник", "Палитра", "Холст", "Краски", "Пейзаж", "Портрет", "Силуэт", "Контур", "Оттенок", "Блик",
        "Скорость", "Движение", "Импульс", "Энергия", "Молния", "Искра", "Пламя", "Пепел", "Ветер", "Облако",
        "Радуга", "Туман", "Рассвет", "Закат", "Сумерки", "Звезда", "Комета", "Галактика", "Орбита", "Спутник",
        "Телескоп", "Микроскоп", "Формула", "Теорема", "Вектор", "Матрица", "Алгоритм", "Программа", "Клавиша", "Победа"
    )

    fun getRandomWords(context: Context, count: Int): List<String> {
        val pool = loadWordsFromJsonOrFallback(context)
        val result = mutableListOf<String>()
        while (result.size < count) {
            result.addAll(pool.shuffled())
        }
        return result.take(count)
    }

    private fun loadWordsFromJsonOrFallback(context: Context): List<String> {
        return try {
            // Ожидаемый формат файла assets/words.json: ["Слово1", "Слово2", ...]
            val jsonString = context.assets.open("words.json").bufferedReader().use { it.readText() }
            val jsonArray = JSONArray(jsonString)
            val list = List(jsonArray.length()) { index -> jsonArray.getString(index) }
            list.ifEmpty { fallbackWords }
        } catch (e: Exception) {
            fallbackWords
        }
    }
}
