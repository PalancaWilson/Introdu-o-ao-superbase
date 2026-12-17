# Memorando

*Aplicações Móveis, 2026/2027*

**De:** Willfredy Vieira Dias<br>
**Nº de Matrícula:** ____________

**Assunto:** Lab 5 — Network (Servidor via API REST): servidor REST em Spring Boot e cliente Android<br>
**Data:** 16/12/2026

## 1. Introdução

O objectivo do laboratório foi implementar um **servidor REST** seguindo o tutorial *Building REST services
with Spring* e um **cliente Android** que o consome pela rede.

O servidor gere dois recursos — **funcionários** (`/employees`) e **encomendas** (`/orders`) — e evolui, tal
como no tutorial, de um CRUD simples para uma API **RESTful com HATEOAS** (cada resposta traz links para as
acções possíveis). Foi ainda acrescentada **segurança baseada em expressões** (Spring Security,
`hasRole(...)`, `@PreAuthorize`), segundo a documentação *Expression-Based Access Control*.

Restrições e observações:

- A base de dados é H2 **em memória**: os dados voltam ao estado inicial sempre que o servidor reinicia.
- O emulador Android acede ao computador pelo endereço especial **`10.0.2.2`**, não por `localhost`.
- O Android bloqueia HTTP sem cifra por omissão; foi preciso autorizá-lo só para `10.0.2.2` e `localhost`
  através de `network_security_config.xml`.
- Os utilizadores (`user`/`password` e `admin`/`admin`) são de demonstração e ficam em memória.

## 2. Experiências Realizadas

### 2.1 Configuração e build

| Componente | Tecnologia |
|---|---|
| Servidor | Spring Boot 3.5.7, Java 21, Gradle 9.4.1 (wrapper) |
| Dependências do servidor | `starter-web`, `starter-hateoas`, `starter-data-jpa`, `starter-security`, `h2` |
| Cliente | Android (Kotlin), Jetpack Compose, Material 3, `compileSdk 37`, `minSdk 24` |
| Dependências do cliente | Retrofit 2.11 + Gson, `lifecycle-viewmodel-compose` |

*Tabela 1 — Tecnologias usadas.*

Comandos usados:

```
cd server
gradlew.bat test        (corre os 12 testes automáticos)
gradlew.bat bootRun     (arranca o servidor em http://localhost:8080)
```

A app é compilada e instalada pelo Android Studio (**Run**) ou por `gradlew.bat :app:assembleDebug`.

Durante o build da app surgiu o erro *"Dependency androidx.core:core-ktx:1.19.1 requires ... compileSdk 37"*:
as bibliotecas AndroidX actuais exigem compilar contra a API 37, por isso o `compileSdk` passou de 36.1 para 37.

### 2.2 Servidor: do CRUD ao HATEOAS

**Entidade e repositório.** `Employee` é uma entidade JPA (`@Entity`). O `EmployeeRepository` estende
`JpaRepository<Employee, Long>`, e o Spring Data gera sozinho `findAll`, `findById`, `save` e `deleteById`.
A classe `LoadDatabase` pré-carrega dados de exemplo ao arrancar (`CommandLineRunner`).

**Controlador e erros.** O `EmployeeController` mapeia `GET/POST/PUT/DELETE` em `/employees`. Quando um id
não existe é lançada `ResourceNotFoundException`, que o `NotFoundAdvice` (`@RestControllerAdvice`) converte
numa resposta **HTTP 404**.

**HATEOAS.** Em vez de devolver o objecto simples, cada resposta é um `EntityModel` com links. O
`EmployeeModelAssembler` junta os links `self` e `employees`:

```java
return EntityModel.of(employee,
        linkTo(methodOn(EmployeeController.class).findOne(employee.getId())).withSelfRel(),
        linkTo(methodOn(EmployeeController.class).findAll()).withRel("employees"));
```

**Evolução sem partir clientes.** Como no tutorial, o nome passou a ser guardado em `firstName` e
`lastName`, mas `getName()`/`setName()` mantêm o campo `name` no JSON, para os clientes antigos continuarem
a funcionar.

**Encomendas e links condicionais.** A `Order` tem um `Status` (`IN_PROGRESS`, `COMPLETED`, `CANCELLED`).
O `OrderModelAssembler` só junta os links `cancel` e `complete` quando a encomenda está em curso. Se alguém
tentar mudar uma encomenda já fechada, o servidor responde **405 Method Not Allowed** com um `ProblemDetail`.

### 2.3 Segurança baseada em expressões

A `SecurityConfig` define: `GET` público; tudo o resto exige login HTTP Basic; sessão *stateless* e CSRF
desligado (API sem formulários nem cookies). As regras finas ficam nos métodos, com expressões SpEL
reunidas na classe `AccessRules`:

```java
public static final String USER_OR_ADMIN = "hasAnyRole('USER', 'ADMIN')";
public static final String ADMIN_ONLY    = "hasRole('ADMIN')";

@PreAuthorize(AccessRules.ADMIN_ONLY)
@DeleteMapping("/{id}")
public ResponseEntity<Void> delete(@PathVariable Long id) { ... }
```

As palavras-passe são guardadas com `BCryptPasswordEncoder`. O endpoint `GET /me` devolve o utilizador
autenticado e os seus papéis; a app usa-o para validar o login.

### 2.4 Testes da API

A classe `PayrollApiTests` (MockMvc) tem 12 testes que passam: listagem pública com links, 404, 401 sem
login, 401 com palavra-passe errada, 201 ao criar como `user`, 403 ao apagar como `user`, 204 ao apagar
como `admin`, links `cancel`/`complete` só em encomendas em curso, 405 ao cancelar uma encomenda concluída.

Teste manual com `curl` (excerto de `docs/curl-session.txt`):

```
$ curl -X POST http://localhost:8080/employees ...                (sem login)
HTTP 401
$ curl -u user:password -X DELETE http://localhost:8080/employees/3
HTTP 403
$ curl -u admin:admin -X DELETE http://localhost:8080/employees/3
HTTP 204
$ curl http://localhost:8080/orders/2
{"id":2,"description":"iPhone","status":"IN_PROGRESS","_links":{"self":{...},"orders":{...},
 "cancel":{"href":"http://localhost:8080/orders/2/cancel"},"complete":{"href":"http://localhost:8080/orders/2/complete"}}}
$ curl -u admin:admin -X DELETE http://localhost:8080/orders/2/cancel   (já concluída)
{"title":"Método não permitido","status":405,"detail":"Não é possível passar a encomenda para CANCELLED ..."}
```

*Figura 1 — Sessão de testes da API com curl.*

### 2.5 Execução no emulador

| | |
|---|---|
| ![Login](img/01-login.png) | ![Funcionários](img/02-funcionarios.png) |
| *Figura 2 — Ecrã de login.* | *Figura 3 — Lista de funcionários vinda do servidor (admin).* |
| ![Encomendas](img/04-encomendas.png) | ![Sem permissão](img/06-sem-permissao.png) |
| *Figura 4 — Encomendas: só a que está em curso mostra "Concluir"/"Cancelar".* | *Figura 5 — O `user` tenta cancelar e o servidor responde 403.* |

### 2.6 Respostas às questões

- **O que torna uma API "RESTful" e não apenas "HTTP + JSON"?** Os recursos trazem **hipermédia** (links):
  o cliente descobre o que pode fazer a seguir pelas respostas, sem URLs fixos no código.
- **Porquê `ResponseEntity.created(...)` no POST?** Devolve **201 Created** com o cabeçalho `Location` a apontar
  para o novo recurso.
- **Porquê 405 ao cancelar uma encomenda concluída?** A acção existe, mas não é permitida no estado actual
  do recurso.
- **Diferença entre 401 e 403?** 401 = não autenticado (falta login ou está errado); 403 = autenticado, mas
  sem o papel exigido pela expressão `hasRole('ADMIN')`.

## 3. Desafios

O projecto tem duas partes no mesmo repositório: `server/` (API) e `app/` (cliente Android). O cliente
segue a arquitectura recomendada pela Google: **UI (Compose) → ViewModel → Repositório → Retrofit**.

### 3.1 Desenho da interface móvel

```
 ┌──────────────────────┐        ┌───────────────────────────────┐
 │       Payroll        │ Entrar │ Olá, admin   Atualizar  Sair   │
 │ [ Utilizador       ] │ ─────► │ [Funcionários] [Encomendas]   │
 │ [ Palavra-passe    ] │        │ [ Nome completo            ]  │
 │ [      Entrar      ] │ ◄───── │ [ Função                   ]  │
 └──────────────────────┘  Sair  │ [  Adicionar funcionário   ]  │
                                 │ ┌───────────────────────────┐ │
                                 │ │ Bilbo Baggins     Apagar  │ │
                                 │ │ #1 · burglar              │ │
                                 │ └───────────────────────────┘ │
                                 └───────────────────────────────┘
```

*Figura 6 — Wireframe da aplicação.*

Há uma só Activity. Sem sessão mostra o **login**; depois mostra dois **separadores**: *Funcionários*
(formulário + lista; o botão "Apagar" só aparece a administradores) e *Encomendas* (formulário + lista; os
botões "Concluir"/"Cancelar" só aparecem quando o servidor envia esses links). Mensagens de sucesso e erro
aparecem num *Snackbar*.

### 3.2 Detalhes de implementação

| Camada | Classe | Responsabilidade |
|---|---|---|
| UI | `LoginScreen`, `EmployeesScreen`, `OrdersScreen`, `PayrollApp` | Desenhar o estado e enviar eventos |
| Estado | `PayrollViewModel` + `PayrollUiState` | Guardar o estado do ecrã (`StateFlow`) e chamar o repositório em corrotinas |
| Dados | `PayrollRepository` | Ponto único de acesso ao servidor; traduz erros HTTP em mensagens |
| Rede | `PayrollApi` (Retrofit), `ApiClient` | Pedidos HTTP; o `BasicAuthInterceptor` junta `Authorization: Basic ...` |
| Modelos | `Employee`, `Order`, `Account`, `EmployeeListResponse`... | Espelham o JSON HAL (`_embedded`, `_links`) |

*Tabela 2 — Arquitectura do cliente Android.*

Pormenores técnicos:

- **HATEOAS no cliente:** para concluir/cancelar, a app não monta o URL; segue o `href` recebido
  (`@PUT suspend fun completeOrder(@Url completeLink: String)`).
- **Listas HAL:** o Spring devolve `{"_embedded": {"employeeList": [...]}}`; os modelos usam
  `@SerializedName("_embedded")` para ler este formato.
- **Erros:** a função `toUserMessage()` converte 401/403/404/405 e falhas de rede em mensagens simples.

## 4. Referências Bibliográficas

1. Spring. *Building REST services with Spring*. https://spring.io/guides/tutorials/rest
2. Spring Security 5.0.7 Reference. *Expression-Based Access Control*.
   https://docs.spring.io/spring-security/site/docs/5.0.7.RELEASE/reference/html/el-access.html
3. Spring HATEOAS Reference Documentation. https://docs.spring.io/spring-hateoas/docs/current/reference/html/
4. Square. *Retrofit*. https://square.github.io/retrofit/
5. Android Developers. *Network security configuration*.
   https://developer.android.com/privacy-and-security/security-config
6. Android Developers. *Guide to app architecture*. https://developer.android.com/topic/architecture

## 5. Repositório GitHub

https://github.com/KazenWilver/lab5

(Convite de colaborador enviado ao utilizador **joaojdacosta**.)
