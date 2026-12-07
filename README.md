# Pinyin — Back-end

API local do Pinyin, um aplicativo desktop para organizar livros, HQs e mangás.

**Situação:** início do MVP 1.

## Como rodar

Requer o JDK 25 (`JAVA_HOME` apontando para ele).

```bash
./mvnw spring-boot:run
```

No Windows, use `mvnw.cmd`. A API responde em `http://127.0.0.1:8092`. O banco é criado no arquivo `pinyin.db`; para usar outro caminho, defina `PINYIN_DATABASE` (a pasta precisa existir).

Testes:

```bash
./mvnw verify
```

## Documentos

- [Documento do back-end](docs/BACKEND.md)
- [Front-end](https://github.com/FagnerRumenigg/PinyinFrontend)
