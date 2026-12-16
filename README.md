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
| `PINYIN_API_TOKEN` | Token exigido pela API, com 32 caracteres ou mais | gere um valor aleatório |

Não há valores padrão: sem elas, a aplicação não sobe.

```bash
./mvnw spring-boot:run
```

No Windows, use `mvnw.cmd`. A API escuta apenas em `127.0.0.1`.

Testes:

```bash
./mvnw verify
```

O jar leva o SQLite de todos os sistemas. O que vai dentro do instalador do Windows é gerado com o perfil `desktop`, só com as bibliotecas nativas do Windows:

```bash
./mvnw package -Pdesktop
```

## Cópia de segurança do banco

Quando uma versão nova precisa alterar um banco que já existe, ele é copiado antes para a pasta `backups`, ao lado do arquivo do banco (no app instalado, `%APPDATA%\Bibliotecaackups`). O nome traz a data (UTC) e a versão do esquema, por exemplo `pinyin-20261208-153000-000-v2.db`, e ficam as 3 cópias mais recentes. Se a cópia falhar, o banco não é alterado e a aplicação não sobe.

Para restaurar: feche o aplicativo, apague `pinyin.db-wal` e `pinyin.db-shm`, se existirem, e substitua o `pinyin.db` pela cópia.

## API

Toda requisição precisa do cabeçalho `Authorization: Bearer <PINYIN_API_TOKEN>`. Sem ele, ou com outro valor, a resposta é `401`. No app instalado, o processo desktop gera o token a cada abertura.

### `POST /copies`

Cadastra um exemplar. Só `title` é obrigatório.

```json
{
  "title": "Uzumaki",
  "type": "MANGA",
  "authors": ["Junji Ito"],
  "publisher": "Devir",
  "isbn": "978-85-95084-74-2",
  "series": "Uzumaki",
  "editionName": "Deluxe",
  "volume": 0,
  "acquiredOn": "2026-11-20",
  "notes": "Presente",
  "collectionIds": [1],
  "purchasePlace": "Feira de quadrinhos",
  "price": 39.90
}
```

- `type`: `BOOK`, `COMIC` ou `MANGA`.
- `acquiredOn`, `purchasePlace` e `price`: quando, onde e por quanto o exemplar foi comprado.
- `price`: o que foi pago, sem negativo e com até duas casas.
- `editionName`: a edição em que a editora lançou, como `Perfect Edition` ou `Deluxe`; ausente, é a edição comum.
- `volume`: ausente = não informado, `0` = único, `1` em diante = numerado.
- `collectionIds`: coleções em que o exemplar fica. Ausente, não altera as coleções; `[]` retira de todas.

Responde `201` com o exemplar criado, ou `400` com os campos inválidos:

```json
{
  "message": "Há campos inválidos.",
  "fields": [{ "field": "title", "message": "O título é obrigatório." }]
}
```

### `GET /copies`

Lista e busca exemplares. Todos os parâmetros são opcionais.

| Parâmetro | Descrição | Padrão |
|---|---|---|
| `query` | Parte do título (ignora maiúsculas e acentos) ou ISBN completo | todos |
| `page` | Página, a partir de 0 | 0 |
| `size` | Itens por página, de 1 a 100 | 24 |
| `sort` | `SHELF`, `TITLE`, `TITLE_DESC`, `NEWEST` ou `MANUAL` (só com `collectionId`) | `SHELF` |
| `collectionId` | Só os exemplares desta coleção | — |
| `excludedCollectionId` | Só os que não estão nesta coleção | — |
| `unplaced` | `true`: só os que não estão em nenhuma estante | `false` |
| `searchAuthors` | `true` para `query` também procurar no nome dos autores | `false` |

Na ordem `SHELF`, os exemplares de uma série ficam juntos, ordenados pelo volume. `TITLE` e `TITLE_DESC` ordenam pelo título (A–Z e Z–A) e `NEWEST` traz primeiro os últimos cadastrados. `MANUAL` é a ordem que a pessoa fez na coleção; o que nunca foi movido vem no fim, como na estante.

```json
{
  "items": [
    {
      "id": 1,
      "title": "Uzumaki",
      "type": "MANGA",
      "authors": ["Junji Ito"],
      "series": "Uzumaki",
      "editionName": "Deluxe",
      "volume": 0,
      "isbn": "9788595084742",
      "fallbackCoverColor": "#214E32",
      "coverId": null,
      "lent": false,
      "collections": [{ "id": 1, "name": "Favoritos" }]
    }
  ],
  "page": 0,
  "size": 24,
  "totalElements": 1,
  "totalPages": 1
}
```

### `GET /copies/selection` e `GET /copies/selection/ids`

Servem para marcar vários exemplares de uma vez sem trazer os dados deles. Os dois aceitam os filtros `query`, `searchAuthors`, `collectionId`, `excludedCollectionId` e `unplaced`, com o mesmo significado de `GET /copies`.

`GET /copies/selection` responde quantos podem ser marcados, no total, por série e por autor:

```json
{
  "total": 4,
  "series": [{ "name": "O Senhor dos Anéis", "count": 2 }],
  "authors": [{ "name": "J. R. R. Tolkien", "count": 2 }]
}
```

`GET /copies/selection/ids` responde só os identificadores, na ordem em que ficariam na estante (série por série, volume por volume; os sem série no fim). Com `series` ou `author` (nome exato), traz apenas os daquela série ou daquele autor. A série de uma edição própria é contada à parte e escrita como `Soul Eater (Perfect Edition)`.

```json
[3, 2, 4, 1]
```

### `GET /copies/{id}`

Devolve todos os dados do exemplar, no mesmo formato da resposta do cadastro, incluindo `collections`.

### `PUT /copies/{id}`

Substitui os dados do exemplar. Usa o mesmo corpo e as mesmas validações do cadastro: um campo opcional ausente ou vazio é apagado (menos `collectionIds`, que ausente não muda nada). A data de cadastro e a capa não mudam (veja `/copies/{id}/cover`).

Os dois respondem `404` quando o exemplar não existe.

### `POST /copies/deletion`

Exclui exemplares de vez, sem passar pelo histórico. Para venda, doação ou perda, use `/copies/{id}/removal`.

```json
{ "copyIds": [12, 13, 14] }
```

Vão junto a capa, o lugar na estante e o histórico de empréstimos e saídas de cada um. Um desejo que tinha virado um desses exemplares volta a ficar pendente.

Responde `204`; `400` sem nenhum exemplar, ou `404` se algum não existe, e nesse caso nada é excluído.

### `PUT`, `GET` e `DELETE /copies/{id}/cover`

A capa de um exemplar. No `PUT`, o corpo é a própria imagem (JPG, PNG ou WebP, até 5 MB), com o `Content-Type` correspondente; ela substitui a anterior. `PUT` e `DELETE` respondem `204`; o `GET` devolve a imagem.

Nas respostas dos exemplares, `coverId` é `null` quando não há capa e muda quando a imagem é trocada. `fallbackCoverColor` é a cor do livro: com capa em JPG ou PNG, a predominante da foto, escurecida até o texto claro ser legível; sem capa (ou com WebP, que o Java não lê), o tom sorteado.

| Resposta | Quando |
|---|---|
| `400` | o arquivo não é uma imagem aceita ou passa de 5 MB |
| `404` | o exemplar não existe, ou não tem capa (no `GET`) |
| `409` | o exemplar saiu do acervo (no `PUT` e no `DELETE`) |
| `415` | `Content-Type` diferente dos três formatos |

As imagens ficam na pasta `covers`, ao lado do arquivo do banco. A cópia de segurança do banco não as inclui.

### `POST /series/copies`

Cadastra de uma vez os volumes de uma série, numerados de 1 a `volumes` (no máximo 200), todos com os mesmos dados e o mesmo tom de capa. `title` e `volumes` são obrigatórios; sem `series`, o título dá nome à série. Aceita ainda `series`, `editionName`, `type`, `authors`, `publisher` e `collectionIds`, como em `POST /copies`. O que é de cada exemplar, como o ISBN e os dados da compra, se informa depois.

```json
{ "title": "Vinland Saga", "volumes": 27, "type": "MANGA", "authors": ["Makoto Yukimura"], "publisher": "Panini" }
```

Os volumes que a série já tem no acervo, na mesma edição, não são cadastrados de novo. A resposta (`201`) diz o que foi feito:

```json
{ "registered": 24, "skippedVolumes": [1, 2, 3] }
```

Responde `400` sem título, sem `volumes`, com mais de 200 ou com uma coleção que não existe; nesse caso nada é cadastrado.

### `GET /series`

Lista as séries salvas, cada edição à parte, em ordem alfabética (no máximo 20). O parâmetro opcional `query` filtra por parte do nome, ignorando maiúsculas e acentos.

Cada série traz os dados do último exemplar cadastrado nela, para preencher o próximo volume:

```json
[
  {
    "name": "Locke & Key",
    "editionName": null,
    "authors": ["Joe Hill", "Gabriel Rodríguez"],
    "type": "COMIC",
    "publisher": "Panini"
  }
]
```

Sem séries correspondentes, responde `200` com uma lista vazia.

### Cadastros: `/series/registry`, `/authors` e `/people`

Séries, autores e pessoas não têm cadastro próprio: são os nomes escritos nos exemplares e nos empréstimos, o mesmo nome ignorando maiúsculas e acentos.

Os três `GET` vêm em páginas, por ordem de nome: `query` (parte do nome), `page` (começa em 0) e `size` (padrão 24, máximo 100), no formato `{ "items": [], "page": 0, "size": 24, "totalElements": 0, "totalPages": 0 }`.

| Caminho | Cada item |
|---|---|
| `/series/registry` | `name`, `editionName`, `authors`, `type`, `publisher` (do último volume cadastrado) e `volumes` |
| `/authors` | `name` e `books` |
| `/people` | `name`, `loans` e `openLoans` |

`PUT` e `DELETE` recebem o nome atual no parâmetro `name` e respondem `204`. Na série, a edição atual vai em `editionName`; sem ele, é a edição comum.

```
PUT /series/registry?name=Vinland
{ "name": "Vinland Saga", "editionName": "Deluxe", "authors": ["Makoto Yukimura"], "type": "MANGA", "publisher": "Panini", "merge": false }

PUT /authors?name=Yukimura      { "name": "Makoto Yukimura", "merge": false }
PUT /people?name=Ana            { "name": "Ana Lima", "merge": false }
```

- Na série, só o que difere do último volume é gravado, em todos os volumes; o resto continua como está em cada um. Volume com o título igual ao nome da série acompanha o nome novo.
- A mesma série em outra edição é outra série: cadastrar, excluir e organizar na estante não misturam as duas.
- Trocar um nome (na série, nome e edição) por outro que já existe responde `409`; com `"merge": true`, junta os dois.
- `DELETE /series/registry` exclui de vez todos os volumes, como em `POST /copies/deletion`.
- `DELETE /authors` tira o nome dos livros, que ficam.
- `DELETE /people` apaga o histórico de empréstimos da pessoa; com um empréstimo em aberto, responde `409`.

Nome que não existe responde `404`.

### `GET /suggestions`

Lista os valores já salvos em um campo, para escolher em vez de digitar de novo (no máximo 20). `field` é obrigatório: `PUBLISHER`, `EDITION_NAME`, `AUTHOR` ou `PURCHASE_PLACE`. O parâmetro opcional `query` filtra por parte do valor, ignorando maiúsculas e acentos.

```json
["Panini", "Devir"]
```

Cada valor aparece uma vez, como foi escrito por último, e os dos exemplares mais recentes vêm primeiro. Exemplares que saíram do acervo também contam.

### `POST /copies/{id}/removal`

Tira o exemplar do acervo, sem apagá-lo. Só `removedOn` é obrigatório e não pode ser futuro.

```json
{ "removedOn": "2026-11-17", "reason": "DONATED", "note": "Para a biblioteca do bairro." }
```

`reason`: `DONATED`, `SOLD` ou `LOST`.

Se o exemplar estiver emprestado, `loanOutcome` (`RETURNED` ou `NOT_RETURNED`) é obrigatório, e o empréstimo é encerrado junto com a saída.

Responde `201`. O exemplar deixa de aparecer na listagem, na busca e nas séries, mas `GET /copies/{id}` continua a abri-lo, com o campo `removal` preenchido (nos demais ele é `null`).

### `DELETE /copies/{id}/removal`

Restaura o mesmo exemplar ao acervo e responde `204`. O registro da saída continua no banco.

Remover ou editar um exemplar que já saiu, ou restaurar um que está no acervo, responde `409`.

### `GET /removals`

Histórico dos exemplares que saíram e não foram restaurados. Todos os parâmetros são opcionais.

| Parâmetro | Descrição | Padrão |
|---|---|---|
| `query` | Parte do título (ignora maiúsculas e acentos) | todos |
| `reason` | `DONATED`, `SOLD` ou `LOST` | todos |
| `page` | Página, a partir de 0 | 0 |
| `size` | Itens por página, de 1 a 100 | 10 |
| `sort` | `RECENT`, `OLDEST` ou `TITLE` | `RECENT` |

Cada item traz `copy` (o mesmo resumo da listagem) e `removal` (`removedOn`, `reason`, `note`), além de `page`, `size`, `totalElements` e `totalPages`.

### `POST /copies/{id}/loan`

Empresta o exemplar. `recipient` e `lentOn` são obrigatórios; a data não pode ser futura e a previsão não pode ser anterior a ela.

```json
{ "recipient": "Mariana", "lentOn": "2026-12-01", "dueOn": "2026-12-20", "note": "Cuidado com a sobrecapa." }
```

Responde `201`, ou `409` se o exemplar já estiver emprestado ou fora do acervo. `GET /copies/{id}` traz o empréstimo aberto no campo `loan` (nos demais ele é `null`).

### `POST /copies/{id}/loan/return`

Registra a devolução: `returnedOn` (obrigatório) e `note`. Responde `200`, ou `409` se não estiver emprestado.

### `GET /loans` e `GET /loans/history`

Empréstimos em aberto e encerrados. Todos os parâmetros são opcionais: `query` (título ou pessoa), `page` e `size` (padrão 10).

| Lista | Filtro | Ordem |
|---|---|---|
| `/loans` | `status`: `ON_TIME`, `OVERDUE` ou `NO_DUE_DATE` | previsão mais antiga primeiro, sem prazo por último |
| `/loans/history` | `outcome`: `RETURNED` ou `NOT_RETURNED` | encerrados mais recentes primeiro |

Cada item traz `copy` e `loan`. O empréstimo fica `OVERDUE` a partir do dia seguinte à previsão.

### `GET /loans/recipients`

Até 5 nomes já usados que contenham `query`, sem repetir.

### `GET /collections`

Lista as coleções. `query` filtra por parte do nome, ignorando maiúsculas e acentos; `sort` aceita `NAME` (padrão), `NAME_DESC` ou `NEWEST`.

```json
{
  "items": [
    {
      "id": 1,
      "name": "Favoritos",
      "description": "As histórias que ficaram comigo.",
      "copyCount": 8,
      "preview": []
    }
  ],
  "page": 0,
  "size": 24,
  "totalElements": 1,
  "totalPages": 1
}
```

`preview` traz até 3 exemplares, no formato da listagem, os últimos cadastrados primeiro. Quem saiu do acervo não aparece nem conta; ao ser restaurado, volta.

A resposta vem em páginas: `page` (começa em 0) e `size` (padrão 24, máximo 100), no formato `{ "items": [], "page": 0, "size": 24, "totalElements": 0, "totalPages": 0 }`. Com `ids` (repetido ou separado por vírgula), traz apenas aquelas coleções.

### `POST /collections`, `GET`, `PUT` e `DELETE /collections/{id}`

Corpo: `name` (obrigatório e sem repetir, ignorando maiúsculas e acentos) e `description`. Criar responde `201`; excluir responde `204` e apaga só a coleção, os exemplares ficam. Os exemplares de uma coleção são listados em `GET /copies?collectionId={id}`.

### `PUT /collections/{id}/copies/{copyId}/position`

Leva o exemplar a um lugar da ordem manual da coleção. `position` começa em zero e, além do fim, significa último. Responde `204`; `400` se o exemplar não está na coleção.

```json
{ "position": 0 }
```

### `POST /collections/{id}/copies` e `POST /collections/{id}/copies/removal`

Colocam exemplares na coleção, sem repetir, ou os retiram dela sem removê-los do acervo.

```json
{ "copyIds": [1, 2] }
```

Respondem a coleção atualizada. Colocar um exemplar fora do acervo responde `409`.

### `GET /shelves`

Lista as estantes por nome: `id`, `name`, `rowCount` (prateleiras) e `copyCount` (só exemplares que estão no acervo). A lista vem em páginas, por ordem de nome: `page` (começa em 0) e `size` (padrão 24, máximo 100), no mesmo formato de `GET /collections`.

### `POST /shelves`, `GET`, `PUT` e `DELETE /shelves/{id}`

Corpo: `name` (obrigatório e sem repetir, ignorando maiúsculas e acentos). Uma estante nova nasce com uma prateleira. Criar responde `201`. `GET` e as demais respostas trazem `rows`: cada prateleira com `id`, `position` (a partir de 1), `name` (nulo se não tiver nome) e `copies`, no formato resumido (com `lent`, se o exemplar está emprestado, e `startsPile`, se uma nova pilha começa nele) e na ordem em que estão. Não há limite de exemplares por prateleira. Excluir responde `204` e os exemplares ficam na biblioteca, sem estante.

### `POST /shelves/{id}/rows` e `DELETE /shelves/{id}/rows/{rowId}`

Acrescentam uma prateleira no fim, `201`, ou removem uma, renumerando as outras. Os exemplares da prateleira removida ficam sem estante. A estante mantém ao menos uma prateleira (`400` ao tentar remover a última).

### `PUT /shelves/{id}/rows/{rowId}`

Dá nome a uma prateleira, com até 60 caracteres. Em branco, ela volta a ser chamada pelo número (`name` nulo nas respostas).

```json
{ "name": "Mangás" }
```

Responde a estante atualizada. Prateleira que não é da estante responde `404`.

### `POST /shelves/{id}/rows/{rowId}/copies` e `POST /shelves/{id}/copies/removal`

Colocam exemplares no fim de uma prateleira, tirando-os de onde estavam, ou os tiram da estante sem removê-los do acervo.

```json
{ "copyIds": [1, 2] }
```

Respondem a estante atualizada. Colocar um exemplar fora do acervo responde `409`. Quem saiu do acervo não aparece nem conta na estante; ao ser restaurado, volta ao lugar.

### `PUT /shelves/{id}/layout`

Grava como a estante está arrumada: cada prateleira com seus exemplares, na ordem em que estão. Serve para reordenar e para mover livros entre prateleiras.

```json
{ "rows": [ { "rowId": 1, "copyIds": [3, 1], "pileStarts": [1] }, { "rowId": 2, "copyIds": [2] } ] }
```

`pileStarts` diz em quais exemplares da prateleira começa uma nova pilha (o primeiro já começa uma, sem precisar marcar). Sem o campo, as pilhas ficam como estão.

Todos os exemplares da estante que estão no acervo devem vir, cada um uma vez; senão responde `400` (campo `rows`), para que uma tela desatualizada não perca livros. Prateleira inexistente responde `404`. Responde a estante atualizada.

### `POST /shelves/{id}/organization`

Organiza a estante sozinha, sem corpo: por série, edição, volume e depois título (quem não tem série vem depois). Cada prateleira mantém a quantidade de livros que já tinha, e cada série vira uma pilha. Responde a estante atualizada.

### `GET` e `PUT /cover-tones`

As cores das capas sem imagem. O `GET` devolve a paleta inteira (`available`) e os tons em uso (`selected`); enquanto nada for escolhido, são os seis originais. O `PUT` recebe `{"selected": ["#1F4260"]}`, com ao menos um tom da paleta ou salvo pela pessoa; só os livros cadastrados depois sorteiam entre eles.

### `GET`, `POST` e `DELETE /cover-tones/saved`

Os tons que a pessoa fez e guardou. O `GET` lista em páginas (`page` começa em zero; `size` vai de 1 a 100, padrão 24), na ordem em que foram salvos. O `POST` recebe `{"color": "#FFD9B3"}` e responde `200` com `{"id": 1, "color": "#FFD9B3"}`; salvar de novo devolve o mesmo, e um tom da paleta responde `400`. O `DELETE /cover-tones/saved/{id}` responde `204`, desmarca o tom e não muda a cor dos livros já pintados.

### `POST /cover-tones/application`

Sorteia de novo, entre os tons em uso, a cor de todos os livros já cadastrados e dos desejos. Responde `204`.

### `GET /catalog/search`

Procura edições pelo título (`title`, obrigatório) na Open Library. Responde `200` com até 5 resultados, no mesmo formato da busca por ISBN, ou uma lista vazia. Só edições com ISBN brasileiro entram; a editora e a edição podem não ser as do seu exemplar. Responde `400` sem título e `503` com o catálogo indisponível.

### `GET /catalog/isbn/{isbn}`

Procura uma edição pelo ISBN nos catálogos externos. Nada é salvo: os dados servem para preencher o cadastro.

```json
{
  "isbn": "9788581050485",
  "title": "O iluminado",
  "authors": ["Stephen King"],
  "publisher": "Suma das Letras",
  "cover": { "contentType": "image/jpeg", "data": "<imagem em Base64>", "source": "Open Library" }
}
```

Os dados vêm da [BrasilAPI](https://brasilapi.com.br) (cadastro da CBL). A capa, e os autores quando faltarem, vêm da [Open Library](https://openlibrary.org); `cover` é `null` quando não há imagem. Só o ISBN, ou o título pesquisado, é enviado a esses serviços.

| Resposta | Quando |
|---|---|
| `400` | o ISBN não tem 10 ou 13 dígitos |
| `404` | o catálogo não conhece o ISBN |
| `503` | o catálogo está indisponível |

## Documentos

- [Documento do back-end](docs/BACKEND.md)
- [Front-end](https://github.com/FagnerRumenigg/PinyinFrontend)
