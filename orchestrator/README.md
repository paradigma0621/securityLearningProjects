# orchestrator-simple

Versão **simple** (enxuta) do `orchestrator` — Spring Boot 3.5.15 / Spring Security 6.5.11 (Java 21).
**Sem roles e sem authorities**: o Resource Server apenas exige um JWT válido (`anyRequest().authenticated()`),
sem mapear o claim `authorities` nem usar `@PreAuthorize`/`@EnableMethodSecurity`.

Porta: `8081`.

Papel duplo:

1. **Resource Server**: valida o `access_token` (JWT) emitido pelo **AS simple** (`http://localhost:9000`).
2. **Orquestrador / token relay**: repassa o token do chamador para o **atômico simple**
   (`http://localhost:8082`) e devolve a resposta dele.

## Endpoints

| Método / rota                 | Protegido | O que faz                                                                 |
|-------------------------------|-----------|---------------------------------------------------------------------------|
| `GET /say-hello`              | ✅ token   | Retorna a String `Ola, mundo!`.                                           |
| `GET /orchestrate/say-hello`  | ✅ token   | Repassa o token e chama `GET /say-hello` do atômico simple; retorna a resposta. |

Sem token → `401`. Atômico fora do ar → `502` com mensagem.

## Validação do token (Resource Server)

```yaml
spring:
  security:
    oauth2:
      resourceserver:
        jwt:
          issuer-uri: http://localhost:9000          # AS simple
          jwk-set-uri: http://localhost:9000/oauth2/jwks
atomic:
  base-url: http://localhost:8082                    # atômico simple
```

`jwk-set-uri` baixa as chaves RSA do AS na primeira validação (lazy); `issuer-uri` valida o `iss`.
Sem `JwtAuthenticationConverter` custom — apenas `jwt(Customizer.withDefaults())`.

## Execução

```bash
export JAVA_HOME=~/.sdkman/candidates/java/21.0.9-amzn
# AS_ISSUER(http://localhost:9000)  AS_JWKS(http://localhost:9000/oauth2/jwks)
# ATOMIC_BASE_URL(http://localhost:8082)
mvn spring-boot:run
```

## Arquitetura (variante simple)

```
Client --(token do AS simple :9000)--> [orchestrator-simple :8081]
                                              |  token relay (mesmo JWT)
                                              v
                                      [atomic-service-simple :8082]
```
