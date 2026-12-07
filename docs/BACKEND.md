# Minha biblioteca — Entrada do back-end

Documento 1 de 2 · Proposta para revisão · 21/11/2026

## Objetivo e limites

Aplicativo desktop de acervo pessoal para livros, HQs e mangás. Acervo, empréstimos, desejos, estantes e coleções funcionam offline. A busca por metadados em catálogos públicos pode usar internet. O produto não requer conta, servidor hospedado ou banco compartilhado. Leitura de ebooks, sincronização, estatísticas, status de leitura e recursos de recuperação ficam fora do MVP. O segundo documento cobre front-end, UX e integração com o desktop.

## Stack

| Área | Escolha | Motivo |
|---|---|---|
| Linguagem | Java 25 | Base aprovada. Compilar e testar explicitamente nessa versão. |
| Framework | Spring Boot 4.0.x estável como baseline compatível | Spring MVC para REST/JSON, Bean Validation para entradas e transações declarativas nos casos de uso. Conferir a linha mantida e travar o patch estável ao iniciar o repositório. [1] |
| Build | Maven Wrapper | Build reproduzível e familiar no mercado Java. O levantamento da JetBrains de 2025 aponta Maven como a ferramenta de build mais usada entre os respondentes do recorte Java. [2] |
| Persistência | PostgreSQL 18.x como baseline, pgJDBC, Spring Data JPA/Hibernate | Modelo relacional com integridade e transações. Usar projeções nas listagens e SQL dedicado quando a consulta se beneficiar dele. PostgreSQL 18 tem suporte previsto até 2030. [3] |
| Migrações | Flyway, incluindo o módulo PostgreSQL | SQL versionado como fonte do esquema. Hibernate valida o esquema. Fixar o major do PostgreSQL na distribuição para tratar atualizações de major à parte. [4] |
| HTTP de saída | Spring RestClient | Cliente síncrono alinhado ao MVC. Aplicar timeouts e mapear catálogo indisponível separadamente de busca sem resultados. [5] |
| Testes | JUnit Jupiter, Mockito quando necessário, MockMvc, Testcontainers com PostgreSQL | Testes unitários para regras e testes de integração para migrações e invariantes no banco real. Docker é ferramenta de desenvolvimento e CI. [6] |

Usar versões gerenciadas pelo Spring Boot sempre que disponíveis. Spring, Maven e PostgreSQL dão experiência transferível sem introduzir mensageria, cache externo ou orquestração.

## Arquitetura e distribuição desktop

Um monólito modular, um processo Spring Boot e um banco PostgreSQL local. Organizar pacotes por funcionalidade: acervo, estantes, coleções, empréstimos, desejos, catálogo e importação por foto. Controllers recebem DTOs, serviços executam casos de uso, repositórios fazem persistência. As operações entre módulos que precisam ser atômicas usam uma transação no mesmo banco.

O executável desktop inicia o banco local e o back-end, espera o sinal de prontidão e disponibiliza a interface. O back-end e o PostgreSQL escutam apenas em loopback, com portas disponíveis escolhidas no arranque. Usar credenciais locais próprias para o banco, processo Java sem privilégios elevados e token de sessão gerado no arranque para chamadas à API. Restringir as origens permitidas e testar que processos de outros usuários e páginas web não ganham acesso só por estarem na mesma máquina.

| Cenário | Abordagem |
|---|---|
| Desenvolvimento | Maven Wrapper e PostgreSQL via Docker Compose ou instalação local. Testcontainers para integração. |
| Distribuição Windows | Priorizar uma prova de conceito com runtime Java 25 e binários PostgreSQL distribuídos com o app, diretório de dados separado do instalador e configuração por usuário. O projeto PostgreSQL aponta um ZIP de binários para integração em instaladores. Inicializar uma vez com initdb e gerenciar o processo com pg_ctl. [7][8] |
| Runtime Java | Avaliar a imagem de runtime do JDK 25 no pacote. O jpackage pode produzir uma imagem de aplicativo com runtime, mas o instalador final depende da tecnologia desktop escolhida. [9] |

**Validação antes de firmar o empacotamento.** Instalar em Windows limpo, com usuário comum, caminho com espaços e acentos, sem Java, PostgreSQL ou Docker pré-instalados. Validar primeira execução offline, reinício, conflito de portas, encerramento, atualização preservando dados e falha de migração sem sinalizar sucesso. Medir tamanho instalado e tempo de abertura. A instalação avulsa do PostgreSQL serve para desenvolvimento enquanto esse teste não for concluído.

## Modelo e invariantes

- **Obra → edição → exemplar.** Um cadastro apenas com título cria o mínimo necessário para representar a cópia e sua edição de dados incompletos. O mesmo ISBN normalizado ajuda a identificar uma edição. Título igual gera no máximo uma sugestão de correspondência. Cópias da mesma edição são permitidas.
- **Volume.** Proposta de representação: inteiro positivo para volume numerado, zero para avulso (**Único**) e nulo para desconhecido. Validar os valores no banco e separar o estado desconhecido na API.
- **Correção.** Distinguir corrigir os dados compartilhados de uma obra ou edição de vincular uma cópia a outra edição. Informar as outras cópias afetadas antes da confirmação.
- **Estantes.** Um exemplar tem no máximo uma localização. Validar que a prateleira de destino existe e permanece após a edição das dimensões. Mover em lote, reordenar e reduzir com remanejamento são operações atômicas. Excluir uma estante limpa as localizações e mantém as cópias no acervo.
- **Coleções.** Associação entre coleção e exemplar com ordenação própria e sem associação duplicada. Série é agrupamento editorial.
- **Empréstimos.** Uma cópia pode ter um empréstimo ativo. Garantir isso no PostgreSQL com índice único parcial por exemplar para linhas ainda ativas. Salvar o nome informado no empréstimo. A devolução encerra o registro. Para dar saída a uma cópia emprestada, registrar o encerramento com o desfecho real e gravar a remoção na mesma transação.
- **Remoção lógica.** Persistir data e motivo opcional da saída. Consultas do acervo ativo excluem registros removidos. Históricos preservam o vínculo.
- **Desejos.** Ativo, realizado ou desistido. Confirmar aquisição cria a cópia e marca o desejo realizado na mesma transação, com proteção contra repetir a aquisição por duplo clique ou reenvio.
- **Busca local.** Normalizar ISBN como texto. Começar com busca paginada e insensível a caixa por título. Medir busca por acento e aproximação com dados reais antes de adicionar extensões ou índices especializados.
- **Capas.** Capa externa é opcional. Proposta: manter capas aceitas em cache local quando a fonte permitir e guardar a referência no banco. A capa de fallback usa cor aleatória escolhida uma vez e reaproveitada entre sessões.

## Catálogo e foto

| Candidato | O que avaliar |
|---|---|
| Google Books API | Busca de volumes, metadados, identificadores e imagens disponíveis. Verificar chave, cotas e condições de armazenamento no fluxo de distribuição. [10] |
| Open Library | Busca, dados de obras e edições e acesso a capas. Considerar identificação do cliente, limites e regras de uso. [11] |
| Tesseract local | Testar reconhecimento de recortes de lombadas e orientação, inicialmente via executável para medir qualidade. Tess4J é uma alternativa de integração via Java/JNA se o teste justificar. [12][13] |

Usar uma interface simples de provedor no módulo de catálogo. Comparar os catálogos com uma amostra própria de livros, HQs e mangás brasileiros, incluindo diferentes volumes e edições. Medir proporção de ISBNs encontrados, acerto de edição, presença de capa e qualidade dos resultados por título. Escolher o primeiro provedor com base na amostra. Cobertura brasileira e disponibilidade de capas permanecem sem validação prática.

No fluxo de foto, testar primeiro recorte manual e rotação de lombadas, depois medir se vale automatizar a separação da imagem. OCR local dispensa assinatura e a foto fica no computador. A consulta externa de metadados é uma ação separada da leitura da foto. Salvar apenas títulos confirmados e manter preenchimento manual mesmo sem reconhecimento. Medir quantos títulos aparecem corretos e quantas correções ainda são necessárias em fotos reais com reflexos, texto vertical e fontes estilizadas.

## Ordem de validação

1. **Distribuição local:** validar Java 25, Spring Boot e PostgreSQL no Windows limpo. Essa decisão afeta a entrega de todos os fluxos.
2. **Acervo básico:** migrações, cadastro só pelo título, edição, busca local e remoção lógica.
3. **Regras transacionais:** empréstimos, devolução, saída de emprestado, aquisição de desejo e movimentação de prateleiras.
4. **Integrações:** comparar catálogos e testar OCR em fotos reais. Conferir que as indisponibilidades preservam o caminho manual.
5. **Contrato com o front-end:** fechar DTOs, erros, paginação, arranque e prontidão com base nos fluxos aprovados.

## Referências

1. [Spring Boot 4.0 — requisitos](https://docs.spring.io/spring-boot/4.0/system-requirements.html)
2. [JetBrains — The State of Java 2025](https://lp.jetbrains.com/the-state-of-java-2025/)
3. [PostgreSQL — política de versões](https://www.postgresql.org/support/versioning/)
4. [Spring Boot — inicialização do banco e Flyway](https://docs.spring.io/spring-boot/how-to/data-initialization.html)
5. [Spring Framework — clientes REST](https://docs.spring.io/spring/reference/7.0/integration/rest-clients.html)
6. [Spring Boot — Testcontainers](https://docs.spring.io/spring-boot/reference/testing/testcontainers.html)
7. [PostgreSQL — distribuições Windows](https://www.postgresql.org/download/windows/)
8. [PostgreSQL 18 — utilitários do servidor](https://www.postgresql.org/docs/18/reference-server.html)
9. [JDK 25 — empacotamento](https://docs.oracle.com/en/java/javase/25/jpackage/packaging-overview.html)
10. [Google Books — uso da API](https://developers.google.com/books/docs/v1/using)
11. [Open Library — APIs e limites](https://openlibrary.org/developers/api)
12. [Tesseract — qualidade do OCR](https://tesseract-ocr.github.io/tessdoc/ImproveQuality.html)
13. [Tess4J — integração Java](https://tess4j.sourceforge.net/)

