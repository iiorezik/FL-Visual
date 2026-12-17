# FL Visual (Minecraft 1.21.4, Fabric, client-only)

Меню: **Right Shift**. Настройки сохраняются в `config/flvisual.json`.

## Сборка
Нужны JDK 21 и доступ в интернет.

    gradle wrapper --gradle-version 8.12     # один раз (или открой папку в IntelliJ IDEA — он всё настроит)
    ./gradlew build                          # Windows: gradlew.bat build

Готовый файл: `build/libs/FL-Visual-1.0.0.jar` → положить в `.minecraft/mods` вместе с Fabric API 0.119.2+1.21.4.

## Модули
Visual: China Hat, Jump Circles · World: Sky Color, Custom Fog, World Time, Brightness · Client: Interface (цвет меню).
