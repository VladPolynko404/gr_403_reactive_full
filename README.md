# Лабораторна робота: "Кава-машина" (Spring Reactive Web)

## Опис
Demo-проєкт на Spring WebFlux: система "Кава-машина".
Показані:
- реактивні маршрути (Router + Handler),
- просте in-memory збереження користувачів, напоїв, інгредієнтів,
- операції купівлі та адміністрування (додавання порцій/інгредієнтів),
- Freemarker template для головної сторінки.

## Запуск
1. Відкрий проект у IntelliJ IDEA (File → Open → папка проекту).
2. Збірка та запуск (має бути встановлений Maven і JDK 17+):
```bash
mvn clean package
mvn spring-boot:run
```
або
```bash
java -jar target/gr_403_reactive-0.0.1-SNAPSHOT.jar
```

3. Відкрий браузер:
- http://localhost:8080/index — головна сторінка (Freemarker)
- http://localhost:8080/drinks — список напоїв (JSON)
- http://localhost:8080/users — список користувачів (JSON)
- http://localhost:8080/ingredients — склад інгредієнтів

### Приклади запитів
POST http://localhost:8080/purchase
Content-Type: application/json
Body:
{
  "userId": 1,
  "drinkIds": ["espresso","latte"]
}

POST http://localhost:8080/admin/refill
Body example to add portions:
{"drinkId":"latte","addPortions":5}
Body example to add ingredient:
{"ingredient":"milk","add":10}
