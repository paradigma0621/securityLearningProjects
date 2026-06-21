# atomic-service-simple

Versão **simple** (enxuta) do componente atômico — Spring Boot 3.5.15 / Spring Security 6.5.11
(Java 21). **Sem roles, sem authorities**: apenas validação básica de JWT.

Resource Server minimalista: expõe `GET /say-hello` → `Ola, mundo!`, e só responde com um
**token válido**.

Porta: `8082`. Valida o token contra o **AS simple** (`password-grant-server-simple`, porta `9000`).

## Diferenças vs. `atomic-service`

- Sem `JwtAuthenticationConverter` (nenhum mapeamento do claim `authorities`).
- Sem `@EnableMethodSecurity` (não há `@PreAuthorize`/roles).
- Resource Server usa `jwt(Customizer.withDefaults())` — o mais básico possível.

## Endpoint

| Método / rota    | Protegido | Resposta      |
|------------------|-----------|---------------|
| `GET /say-hello` | ✅ token   | `Ola, mundo!` |

Sem token / token inválido → `401 Unauthorized`.

## Execução

```bash
export JAVA_HOME=~/.sdkman/candidates/java/21.0.9-amzn
# AS_ISSUER(http://localhost:9000)  AS_JWKS(http://localhost:9000/oauth2/jwks)
mvn spring-boot:run
```

## Teste rápido (curl)

```bash
curl -i http://localhost:8082/say-hello   # sem token -> 401
# com um token válido emitido pelo AS simple (9000):
curl -H "Authorization: Bearer <TOKEN>" http://localhost:8082/say-hello   # -> Ola, mundo!
```
