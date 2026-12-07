# Pinyin — Back-end

API local do Pinyin, um aplicativo desktop para organizar livros, HQs e mangás.

**Situação:** início do MVP 1.

## Como rodar

Requer o JDK 25 (`JAVA_HOME` apontando para ele).

Copie o `.env.example` para `.env`, na raiz do projeto, e preencha:

| Variável | Para que serve | Exemplo |
|---|---|---|
| `PINYIN_DATABASE` | Arquivo do banco SQLite (a pasta precisa existir) | `pinyin.db` |
| `SERVER_PORT` | Porta da API | `8092` |

Não há valores padrão: sem elas, a aplicação não sobe.

```bash
./mvnw spring-boot:run
```

No Windows, use `mvnw.cmd`. A API escuta apenas em `127.0.0.1`.

Testes:

```bash
./mvnw verify
```

## Documentos

- [Documento do back-end](docs/BACKEND.md)
- [Front-end](https://github.com/FagnerRumenigg/PinyinFrontend)
