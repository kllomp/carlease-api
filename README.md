# Carlease API

Backend API voor het Sogeti Carlease assessment.\
Beheert **auto's**, **klanten** en berekent **leaseprijzen** op basis
van opgegeven of opgezochte autogegevens.

## ✨ Functionaliteiten

-   **Spring Boot 3** (Java 17, Maven)
-   **H2 in-memory database** (met seeddata bij opstart)
-   **JWT-authenticatie** (login endpoint geeft Bearer token)
-   **CRUD**-endpoints voor *Customers* en *Cars*
-   **Leaseberekening** die via een interne HTTP call de nettoprijs van
    een auto ophaalt
-   **Swagger/OpenAPI** documentatie
-   **Unit tests** voor kernfunctionaliteit

## 🚀 Installatie & Runnen

Vereist **Java 17+** en **Maven**.

1.  **Build & run**

    ``` bash
    mvn spring-boot:run
    ```

2.  **H2 database console**\
    URL: <http://localhost:8080/h2-console>\
    JDBC URL: `jdbc:h2:mem:testdb`\
    User: `sa`\
    Password: *(leeg)*

3.  **Swagger UI**\
    <http://localhost:8080/swagger-ui/index.html>

## 🔐 Authenticatie

1.  **Login**\
    POST `/auth/login`\
    Body:

    ``` json
    { "username": "user", "password": "password" }
    ```

2.  **Gebruik token**\
    Voeg de ontvangen JWT toe in de `Authorization` header:

        Authorization: Bearer <jouw_token>

## 📊 Voorbeeld Leaseberekening

**Endpoint:** `POST /lease/calculate`\
**Body:**

``` json
{
  "carId": 1,
  "mileage": 45000,
  "duration": 60,
  "interestRate": 4.5
}
```

-   Als `carId` bestaat, wordt de `netPrice` automatisch opgehaald.
-   Je kunt ook direct `netPrice` meegeven in de body.

## 🧪 Testen

Unit tests draaien met:

``` bash
mvn test
```
