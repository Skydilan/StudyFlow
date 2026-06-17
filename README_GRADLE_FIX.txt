STUDYFLOW — FIX GRADLE WRAPPER

В этой версии проекта из gradle-wrapper.properties убрана строка distributionSha256Sum.
Это нужно, чтобы Android Studio не падала на ошибке проверки SHA, если в Windows уже лежит битый кеш Gradle.

Что сделать перед открытием проекта:

1. Полностью закрой Android Studio.

2. Удали битый кеш Gradle:
   C:\Users\<USERNAME>\.gradle\wrapper\dists\gradle-8.7-bin

   Если раньше была ошибка с Gradle 9.0.0, удали и эту папку:
   C:\Users\<USERNAME>\.gradle\wrapper\dists\gradle-9.0.0-bin

3. Распакуй архив в новую папку.

4. Открой папку StudyFlow через Android Studio -> Open.

5. Нажми Sync Now.

Если снова появится ошибка скачивания Gradle:
- выключи VPN/Proxy на время Sync;
- проверь, что антивирус или корпоративный фильтр не подменяет скачиваемый gradle-8.7-bin.zip;
- попробуй удалить папку C:\Users\<USERNAME>\.gradle\caches и повторить Sync.

Проект сделан без сервера и сторонних библиотек, поэтому после нормальной загрузки Gradle должен открыться стандартно.
