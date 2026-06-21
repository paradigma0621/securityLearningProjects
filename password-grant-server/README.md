# password-grant-server-simple

Versão **simple** (enxuta) do `password-grant-server`. Authorization Server Spring Boot 3.5.15 /
Spring Security 6.5.11 (Java 21) que expõe **apenas** o `grant_type=password` (RFC 6749 §4.3),
autenticando usuários contra o **MySQL 8**.

**Diferença para o original:** NÃO usa nenhuma ROLE nem a tabela `authorities`. Os usuários
autenticam com lista de authorities **vazia** e o access token **não** carrega o claim
`authorities`.

Porta: `9000`. Banco: `eazybank_simple` (somente a tabela `user_account`).

## O que muda vs. `password-grant-server`

- Sem entidade/tabela `Authority` (e sem `customer`); só `user_account`.
- `UserAccountDetailsService` retorna `authorities` vazias.
- Sem `OAuth2TokenCustomizer` — o `tokenGenerator` não injeta claim algum extra.

## Igual ao original

- Grant custom **password-only** (Token + Converter + Provider), sem refresh token.
- Cliente `tf-client` / `tf-secret` (`client_secret_basic` + `client_secret_post`).
- `DelegatingPasswordEncoder` (`{noop}`, `{bcrypt}`), chave RSA gerada no startup, scopes
  `read`/`write` opcionais, `InMemoryOAuth2AuthorizationService`.

## Usuários do seed (`db/init.sql`)

| email (username)    | senha             | encoder    |
|---------------------|-------------------|------------|
| `happy@example.com` | `EazyBytes@12345` | `{noop}`   |
| `admin@example.com` | `987`             | `{bcrypt}` |
| `tf`                | `123`             | `{bcrypt}` |

## Execução

```bash
mysql -uroot -p < db/init.sql      # cria o database `eazybank_simple` + user_account

export JAVA_HOME=~/.sdkman/candidates/java/21.0.9-amzn
# DB_HOST(localhost) DB_PORT(3306) DB_NAME(eazybank_simple) DB_USER(root) DB_PASSWORD(root)
mvn spring-boot:run
```

## Teste rápido (curl)

```bash
curl -u tf-client:tf-secret -X POST http://localhost:9000/oauth2/token \
  -d grant_type=password \
  --data-urlencode "username=happy@example.com" \
  --data-urlencode "password=EazyBytes@12345" \
  -d "scope=read write"
```

Retorna `access_token` (JWT com `sub`, `scope`, **sem** `authorities`), `token_type=Bearer`,
`expires_in`. Sem `refresh_token`. Senha/usuário inválidos → `invalid_grant`; secret errado →
`invalid_client`.
