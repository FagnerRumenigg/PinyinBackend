# Pinyin — Entrada do back-end

Documento 1 de 2 · Proposta para revisão · 21/11/2026

## Objetivo e limites

Aplicativo desktop de acervo pessoal para livros, HQs e mangás. Acervo, empréstimos, desejos e coleções funcionam offline. A busca por metadados em catálogos públicos pode usar internet. O produto não requer conta, servidor hospedado ou banco compartilhado. Leitura de ebooks, sincronização, estatísticas, status de leitura e recursos de recuperação ficam fora do MVP, assim como os itens de **Depois do MVP**. O front-end, a UX e a integração com o desktop estão no repositório [PinyinFrontend](https://github.com/FagnerRumenigg/PinyinFrontend). **Quando este documento e as telas divergirem, valem as telas.**

## Stack

| Área | Escolha | Motivo |
|---|---|---|
| Linguagem | Java 25 | Base aprovada. Compilar e testar explicitamente nessa versão. |
| Framework | Spring Boot 4.2.x | Spring MVC para REST/JSON, Bean Validation para entradas e transações declarativas nos casos de uso. Conferir a linha mantida e travar o patch estável ao iniciar o repositório. [1] |
| Build | Maven Wrapper | Build reproduzível e familiar no mercado Java. O levantamento da JetBrains de 2025 aponta Maven como a ferramenta de build mais usada entre os respondentes do recorte Java. [2] |
| Persistência | SQLite com o driver sqlite-jdbc, Spring Data JPA/Hibernate com o dialeto SQLite (hibernate-community-dialects) | Banco em um único arquivo, sem processo separado, adequado a um app local de um usuário. Ligar a verificação de chaves estrangeiras, que vem desativada, e usar o modo WAL. Usar projeções nas listagens e SQL dedicado quando a consulta se beneficiar dele. [3][7][8] |
| Migrações | Flyway | SQL versionado como fonte do esquema. Hibernate valida o esquema. [4] |
| HTTP de saída | Spring RestClient | Cliente síncrono alinhado ao MVC. Aplicar timeouts e mapear catálogo indisponível separadamente de busca sem resultados. [5] |
| Testes | JUnit Jupiter, Mockito quando necessário, MockMvc | Testes unitários para regras e testes de integração para migrações e invariantes em um arquivo SQLite temporário. [6] |

Usar versões gerenciadas pelo Spring Boot sempre que disponíveis. Spring e Maven dão experiência transferível sem introduzir mensageria, cache externo ou orquestração.

## Arquitetura e distribuição desktop

Um único processo Spring Boot e um banco SQLite local, em **arquitetura em camadas**:

```text
controller ──► service ──► mapper ──► repository
   (dto)       (domain)               (entity)
```

| Pacote | Responsabilidade |
|---|---|
| `controller` | Endpoints REST. |
| `dto` | Entrada e saída da API. |
| `service` | Casos de uso e transações. |
| `domain` | Regras de negócio em classes Java puras, sem anotações de JPA ou Spring. |
| `mapper` | Conversão entre domínio e entidade, escrita à mão. |
| `repository` | Persistência com Spring Data. |
| `entity` | Somente o mapeamento das tabelas. |
| `exception` | Exceções e tratamento de erros. |
| `config` | Configuração da aplicação. |

Todos os DTOs são `record`, validados com Hibernate Validator (Bean Validation). As operações que precisam ser atômicas usam uma transação no mesmo banco.

O executável desktop inicia o back-end, espera o sinal de prontidão e disponibiliza a interface. O back-end escuta apenas em loopback, com porta disponível escolhida no arranque. Rodar o processo Java sem privilégios elevados e usar um token de sessão gerado no arranque para chamadas à API. Restringir as origens permitidas e testar que processos de outros usuários e páginas web não ganham acesso só por estarem na mesma máquina.

| Cenário | Abordagem |
|---|---|
| Desenvolvimento | Maven Wrapper e um arquivo SQLite local. Não precisa de Docker nem de servidor de banco. |
| Distribuição Windows | Priorizar uma prova de conceito com runtime Java 25 distribuído com o app, arquivo do banco em diretório de dados do usuário, separado do instalador. |
| Runtime Java | Avaliar a imagem de runtime do JDK 25 no pacote. O jpackage pode produzir uma imagem de aplicativo com runtime, mas o instalador final depende da tecnologia desktop escolhida. [9] |

**Validação antes de firmar o empacotamento.** Instalar em Windows limpo, com usuário comum, caminho com espaços e acentos, sem Java pré-instalado. Validar primeira execução offline, reinício, conflito de portas, encerramento, atualização preservando dados e falha de migração sem sinalizar sucesso. Medir tamanho instalado e tempo de abertura.

## Modelo e invariantes

- **Obra → edição → exemplar.** Um cadastro apenas com título cria o mínimo necessário para representar a cópia e sua edição de dados incompletos. O mesmo ISBN normalizado ajuda a identificar uma edição. Título igual gera no máximo uma sugestão de correspondência. Cópias da mesma edição são permitidas.
- **Volume.** Três situações, como na tela de edição: não informado, único ou numerado. Proposta de representação: inteiro positivo para numerado, zero para único e nulo para não informado.
- **Dados do exemplar.** Só o título é obrigatório. Opcionais: autores (um ou mais), tipo (livro, HQ ou mangá), editora, idioma, formato, ISBN, série, volume, capa, coleções, data de aquisição e observações.
- **Correção.** Distinguir corrigir os dados compartilhados de uma obra ou edição de vincular uma cópia a outra edição. Informar as outras cópias afetadas antes da confirmação.
- **Coleções.** Nome obrigatório e descrição opcional; pode ficar vazia. Associação entre coleção e exemplar sem duplicidade. Retirar um exemplar da coleção não o remove do acervo. Série é agrupamento editorial.
- **Empréstimos.** Uma cópia pode ter um empréstimo ativo. Garantir isso no banco com índice único parcial por exemplar para linhas ainda ativas. Campos: destinatário (obrigatório), data do empréstimo, previsão de devolução (opcional) e observação. A situação do empréstimo aberto é derivada da previsão: **No prazo**, **Em atraso** ou **Sem prazo**. A devolução registra data (obrigatória) e observação. Um empréstimo encerrado fica como **Devolvido** ou **Sem devolução**. Para dar saída a uma cópia emprestada, encerrar o empréstimo com o desfecho real e gravar a remoção na mesma transação.
- **Remoção lógica.** Persistir data da saída, motivo opcional (**Doado**, **Vendido** ou **Perdido**) e observação. Consultas do acervo ativo excluem registros removidos. Históricos preservam o vínculo.
- **Restauração.** Restaurar devolve o mesmo exemplar ao acervo, com suas informações e histórico. Uma nova compra é outro exemplar.
- **Desejos.** Pendente, realizado ou desistido. Só o título é obrigatório; opcionais: autores, edição desejada, link de compra e observação. Desejos não contam no acervo. Confirmar aquisição cria a cópia e marca o desejo realizado na mesma transação, com proteção contra repetir a aquisição por duplo clique ou reenvio.
- **Busca local.** Normalizar ISBN como texto. Começar com busca paginada e insensível a caixa por título. Medir busca por acento e aproximação com dados reais antes de adicionar extensões ou índices especializados.
- **Capas.** Capa externa é opcional. Proposta: manter capas aceitas em cache local quando a fonte permitir e guardar a referência no banco. A capa de fallback usa cor aleatória escolhida uma vez e reaproveitada entre sessões.

## Catálogo

**Escolha:** BrasilAPI (dados da CBL) para os dados da edição e Open Library para a capa e para os autores quando faltarem. Nenhuma das duas pede chave. A busca por título usa só a Open Library: em 8 títulos testados, o primeiro resultado foi o livro certo em 6.

Comparação feita com 33 ISBNs de livros brasileiros do acervo:

| Fonte | Encontrados | Com autor | Com capa |
|---|---|---|---|
| BrasilAPI (CBL) | 33 | 5 | 0 |
| Open Library | 21 | 13 | 13 |
| Inventaire | 1 | não medido | não medido |

- As 4 capas conferidas eram da edição brasileira.
- A Open Library costuma devolver o título original, por isso o título vem da BrasilAPI.
- A CBL pode listar tradutores como autores e ter erros de digitação: os dados passam pela revisão antes de salvar.
- A amostra não tinha HQs nem mangás.
- Google Books ficou de fora por exigir chave. A API do Mercado Editorial foi descontinuada.
- Uso responsável: uma consulta por pedido de quem usa o app, sem buscas em massa. [10] [11]

Cada fonte fica atrás de uma interface. Sem o catálogo, o cadastro manual continua funcionando.

## Cadastro por foto

**Escolha:** o Claude (`claude-haiku-5-5`) lê a foto de um livro e devolve título, autores, editora, ISBN e volume; o resultado passa pelo catálogo acima e só preenche o formulário, como a busca por título.

- **Chave:** é do usuário, colada nas Configurações e guardada só no banco local. Uma chave dentro do instalador seria pública, porque o repositório é aberto.
- **Sem o SDK oficial:** a chamada vai direto à API de mensagens, pelo `RestClient` que o projeto já usa. O SDK em Java acrescenta cerca de 49 MB ao jar (52,7 → 109 MiB), o que desfaria o ganho do instalador menor.
- **Saída estruturada:** a resposta segue um esquema JSON e, mesmo assim, é tratada como dado de fora: textos cortados, ISBN conferido pelo formato e volume só se for um número.
- **Privacidade:** só a foto vai à Anthropic; nada é registrado em log além do código do erro.
- **Pelo chat do usuário:** `POST /catalog/reading` aceita o que a pessoa leu com a IA de chat que já usa (a interface mostra um prompt pronto e recebe o JSON colado). Não há chave nem custo extra; a resposta passa pelas mesmas conferências.
- **Sem a IA:** o cadastro manual e a busca por catálogo continuam como antes.

## Ordem de validação

1. **Distribuição local:** validar Java 25, Spring Boot e SQLite no Windows limpo. Essa decisão afeta a entrega de todos os fluxos.
2. **Acervo básico:** migrações, cadastro só pelo título, edição, busca local e remoção lógica.
3. **Regras transacionais:** empréstimos, devolução, saída de emprestado, restauração e aquisição de desejo.
4. **Integrações:** comparar catálogos. Conferir que as indisponibilidades preservam o caminho manual.
5. **Contrato com o front-end:** fechar DTOs, erros, paginação, arranque e prontidão com base nos fluxos aprovados.

## Depois do MVP

Ideias mantidas para mais tarde, ainda sem tela:

- **Estantes.** Um exemplar tem no máximo uma localização. Validar que a prateleira de destino existe e permanece após a edição das dimensões. Mover em lote, reordenar e reduzir com remanejamento são operações atômicas. Excluir uma estante limpa as localizações e mantém as cópias no acervo.
- **Cadastro por foto.** OCR local (Tesseract, ou Tess4J se justificar) sobre recortes de lombadas, com revisão manual antes de salvar.
- **Campos Estado, Localização e Preço** no exemplar.
- **Ordenação manual** dentro de uma coleção.

## Referências

1. [Spring Boot — requisitos](https://docs.spring.io/spring-boot/system-requirements.html)
2. [JetBrains — The State of Java 2025](https://lp.jetbrains.com/the-state-of-java-2025/)
3. [SQLite — quando usar](https://www.sqlite.org/whentouse.html)
4. [Spring Boot — inicialização do banco e Flyway](https://docs.spring.io/spring-boot/how-to/data-initialization.html)
5. [Spring Framework — clientes REST](https://docs.spring.io/spring/reference/7.0/integration/rest-clients.html)
6. [Spring Boot — testes](https://docs.spring.io/spring-boot/reference/testing/index.html)
7. [sqlite-jdbc](https://github.com/xerial/sqlite-jdbc)
8. [SQLite — chaves estrangeiras](https://www.sqlite.org/foreignkeys.html)
9. [JDK 25 — empacotamento](https://docs.oracle.com/en/java/javase/25/jpackage/packaging-overview.html)
10. [BrasilAPI — consulta de ISBN](https://brasilapi.com.br/docs)
11. [Open Library — APIs e limites](https://openlibrary.org/developers/api)
12. (depois do MVP) [Tesseract — qualidade do OCR](https://tesseract-ocr.github.io/tessdoc/ImproveQuality.html)
13. (depois do MVP) [Tess4J — integração Java](https://tess4j.sourceforge.net/)

