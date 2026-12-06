# SPM AutoTotem для Minecraft 26.3

Клиентский мод для Fabric, который переносит тотем бессмертия в левую руку. При включённой настройке хотбара мод сначала пополняет выбранный слот.

Доступны режимы «Всегда» и «Только при низком HP». Во втором режиме мод учитывает здоровье и поглощение. Автосвап работает на `spm.spworlds.ru` и `spm.spworlds.org`.

## Установка

1. Создайте профиль Minecraft Java 26.3 с Java 25 и Fabric Loader 0.19.5 или новее.
2. Поместите JAR мода в папку `mods` вместе с [Fabric API для 26.3](https://modrinth.com/mod/fabric-api/versions?g=26.3) и [Mod Menu 21.0.2](https://modrinth.com/mod/modmenu/version/Gu63yAGP).
3. Откройте настройки SPM AutoTotem через Mod Menu. Клавишу переключения можно назначить в настройках управления Minecraft.

Настройки хранятся в `config/spmautototem.json`. Файл из версии 1.0.3 совместим с портом.

## Сборка

С JDK 25 выполните `bash ./gradlew build` на macOS или Linux либо `gradlew.bat build` на Windows. Готовый файл `spmautototem-1.0.3+26.3.jar` появится в папке `build/libs`.

GitHub Actions собирает проект при пуше и открытии или обновлении pull request. JAR можно скачать из раздела **Artifacts** успешной сборки.

## Происхождение и лицензия

Исходники восстановлены из оригинального JAR SPM AutoTotem 1.0.3 и адаптированы к Minecraft 26.3. Авторы, указанные в оригинальном JAR, — ImPiglet, Алиса AI и nekita begimotov. Условия MIT и оригинальное уведомление об авторских правах сохранены в [LICENSE](LICENSE).
