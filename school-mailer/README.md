# school-mailer — рассылка писем онлайн-школы программирования

Java 17+, Gradle (или Maven), JavaMail (javax.mail 1.6.2), Log4j2, JUnit 5.

## Структура
- `config.properties` — настройки SMTP, файлов и письма
- `data/recipients.csv` — адресаты, формат `email;имя`
- `data/start.png` — картинка школы, вставляется в каждое письмо (путь — параметр `image.file`)
- `data/message.txt` — основной текст письма (UTF-8)
- `data/credentials.enc` — зашифрованные логин и пароль (создаётся программой)
- `src/main/java/ru/school/mailer/` — исходный код
- `src/main/resources/log4j2.xml` — настройки журнала (консоль + файл `logs/mailer.log`)
- `src/test/java/ru/school/mailer/` — модульные тесты JUnit 5
- `build.gradle`, `pom.xml` — сборка (Gradle и Maven)
- `docs/` — HTML-документация JavaDoc (все методы, включая приватные)

## Подготовка почтового ящика
1. Создайте новый пустой ящик (Яндекс или Gmail).
2. Включите двухфакторную аутентификацию и создайте **пароль приложения** (основной пароль в программу не вводите).
3. Для Яндекса разрешите доступ к почте с почтовых клиентов (SMTP/IMAP). Адрес отправителя должен совпадать с логином.
4. Тестируйте на 2–3 собственных адресах: крупные сервисы ограничивают массовую рассылку.

## Запуск
1. Сохранить логин и пароль в зашифрованном виде:
   `mvn compile exec:java@setup`
2. Проверить рассылку без отправки (по умолчанию `dry.run=true`):
   `mvn compile exec:java@send`
3. В `config.properties` поставить `dry.run=false` и запустить снова — программа запросит мастер-пароль.

В IntelliJ IDEA можно запускать классы `SetupCredentials` и `Main` напрямую (пароль при вводе будет виден — консоли нет).
Для запуска по расписанию мастер-пароль можно передать переменной окружения `MAILER_MASTER_PASSWORD`.

Если в консоли Windows вместо русских букв «кракозябры» — выполните `chcp 65001`.

## Сборка, тесты, документация (Gradle)
- `gradle test` — модульные тесты;
- `gradle jar` — исполняемый JAR со всеми библиотеками: `build/libs/school-mailer-1.0.jar`;
- `java -jar build/libs/school-mailer-1.0.jar` — запуск рассылки из командной строки (из папки проекта);
- `gradle javadoc` — документация в `build/docs/javadoc` (с приватными методами);
- `gradle setup` / `gradle run` — то же, что `mvn compile exec:java@setup` / `@send`.

Если установленного Gradle нет, в IntelliJ IDEA откройте проект как Gradle-проект (File → Open → build.gradle).
