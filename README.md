# Lab 5 — Network (Servidor via API REST)

Servidor REST em **Spring Boot** (tutorial [Building REST services with Spring](https://spring.io/guides/tutorials/rest))
e cliente **Android** (Kotlin + Jetpack Compose) que o consome.

```
Lab5/
├── server/   → API REST (Spring Boot, Java 21, H2, HATEOAS, Spring Security)
├── app/      → cliente Android (Compose, Retrofit, ViewModel)
└── docs/     → memorando, capturas de ecrã e sessão de testes com curl
```

## 1. Arrancar o servidor

```powershell
cd server
.\gradlew.bat bootRun
```

O servidor fica em `http://localhost:8080`. Os dados vivem em memória (H2) e voltam ao início a cada arranque.

Testes automáticos (12 testes):

```powershell
cd server
.\gradlew.bat test
```

## 2. Correr a app Android

1. Abrir a pasta `Lab5` no Android Studio.
2. Com o servidor a correr, carregar em **Run** num emulador.
3. A app liga a `http://10.0.2.2:8080` (endereço do computador visto a partir do emulador).

Para um telemóvel real: trocar `BASE_URL` em `app/.../data/remote/ApiClient.kt` pelo IP do computador
e juntar esse IP a `app/src/main/res/xml/network_security_config.xml`.

## 3. Utilizadores de demonstração

| Utilizador | Palavra-passe | Papel        |
|------------|---------------|--------------|
| `user`     | `password`    | USER         |
| `admin`    | `admin`       | USER + ADMIN |

## 4. Endpoints e permissões

| Método   | Endpoint                 | Quem pode        |
|----------|--------------------------|------------------|
| `GET`    | `/employees`, `/employees/{id}` | todos (público) |
| `POST`   | `/employees`             | USER ou ADMIN    |
| `PUT`    | `/employees/{id}`        | USER ou ADMIN    |
| `DELETE` | `/employees/{id}`        | só ADMIN         |
| `GET`    | `/orders`, `/orders/{id}` | todos (público) |
| `POST`   | `/orders`                | USER ou ADMIN    |
| `PUT`    | `/orders/{id}/complete`  | só ADMIN         |
| `DELETE` | `/orders/{id}/cancel`    | só ADMIN         |
| `GET`    | `/me`                    | qualquer utilizador com login |

Exemplo:

```powershell
curl.exe -u admin:admin -X PUT http://localhost:8080/orders/2/complete
```
