# Relatório da atividade

## Integrantes

- Davi Kenzo Isomura

## Prompts utilizados

- Solicitação para ler `AGENTS.md` e as instruções do repositório, e explicar arquitetura, regras de domínio e uso das Skills, sem alterar arquivos.
- Solicitação para explicar o fluxo completo de `POST /api/tasks`, do JSON à gravação no H2, sem alterações.
- Solicitação para analisar impactos do requisito de prioridade `LOW`, `MEDIUM` ou `HIGH` e apresentar plano antes de implementar.
- Autorização para implementar a prioridade incrementalmente, mantendo a arquitetura e sem dependências desnecessárias.
- Solicitação para revisar `TaskServiceTest`, acrescentar testes da prioridade com Arrange/Act/Assert e executar `mvn test`.
- Solicitação para investigar a falha da listagem sem editar; depois, autorização para corrigir a URL.
- Solicitação para revisar o diff sem editar, classificando achados por severidade e avaliando aderência ao `AGENTS.md`.
- Solicitação para planejar a busca parcial por título e filtro de status, isolados ou combinados, sem implementar.
- Solicitação para implementar a etapa backend com `TaskRepository`, `TaskService` e `TaskController`.
- Solicitação para adicionar busca e filtro à interface e enviar `title` e `status` como query params.
- Solicitação para testar no Service os quatro casos de listagem: sem filtros, por título, por status e combinados.
- Solicitação para revisar todas as alterações antes do commit, incluindo tratamento de parâmetros vazios/nulos e testes faltantes.

## Plano proposto pelo Copilot

1. Preservar o fluxo `Controller -> Service -> Repository` e manter os DTOs existentes.
2. Adicionar consultas derivadas do Spring Data JPA para título parcial sem diferenciar caixa, status e a combinação.
3. Roteá-las no Service de acordo com os parâmetros opcionais; tratar título nulo, vazio ou com espaços como ausência de filtro.
4. Expor `title` e `status` como query params no endpoint `GET /api/tasks`.
5. Incluir controles de busca na interface e construir a URL com `URLSearchParams`.
6. Adicionar testes unitários das quatro combinações e executar `mvn test`.
7. Revisar o diff e registrar recomendações restantes antes do commit.

## Alterações aceitas e rejeitadas

### Aceitas e implementadas

- Prioridade obrigatória de tarefa com os valores `LOW`, `MEDIUM` e `HIGH`, propagada pela entidade, DTOs, Service e interface.
- Busca parcial por título sem diferenciar maiúsculas/minúsculas e filtro opcional por status, podendo ser usados separadamente ou em conjunto.
- Título de busca nulo, vazio ou formado por espaços é tratado como filtro ausente.
- A interface busca ao enviar o formulário; a seleção de status também atualiza a listagem. A ação de limpar filtros retorna à lista sem filtros.
- Manutenção da arquitetura e das tecnologias existentes, sem adicionar frameworks ou dependências.
- Correção da URL base da API para `/api/tasks`.

### Rejeitadas ou fora do escopo

- Nenhuma alternativa técnica foi explicitamente rejeitada.
- Durante as etapas de análise e revisão, foi pedido que não houvesse edição; essas restrições foram respeitadas até a autorização correspondente.
- As recomendações posteriores do code review — normalizar erro de `status` inválido, proteger contra respostas concorrentes e adicionar testes de integração/normalização — ainda não foram implementadas.

## Evidências de testes

- Após a inclusão dos testes de prioridade, `mvn test` passou com 6 testes, sem falhas.
- Após a inclusão dos cenários de listagem, `mvn test` passou com 10 testes, sem falhas.
- Os testes do Service cobrem listagem sem filtros, filtro por título, filtro por status e combinação.
- O build apresentou avisos do Mockito/JDK sobre carregamento dinâmico de agente; não causaram falhas.
- `node --check` não pôde ser executado porque Node.js não estava disponível no ambiente. Não foi feita validação visual automatizada em navegador.

## Erro investigado e causa raiz

A URL base no frontend estava definida como `/api/task`, enquanto o Controller mapeia a API em `/api/tasks`. A listagem solicitava uma rota inexistente. Após autorização, a URL em `app.js` foi corrigida para `/api/tasks`; os testes Maven passaram depois da correção.

## Resultado do code review

Não foram identificados achados CRITICAL ou HIGH. O code review registrou:

- **LOW:** um valor de `status` inválido pode receber a resposta genérica de erro do Spring, em vez do formato `ApiError` usado pelo handler da aplicação.
- **LOW:** respostas de requisições de filtro concorrentes podem chegar fora de ordem e misturar resultados na lista.
- **SUGGESTION:** adicionar teste para título vazio/só com espaços.
- **SUGGESTION:** complementar testes unitários com teste de Repository/H2 que confirme a busca parcial case-insensitive real.

## Aprendizados

- Conferir o contrato entre frontend e backend, inclusive a URL completa, ajuda a encontrar falhas simples que interrompem a listagem.
- Parâmetros opcionais devem ter comportamento definido para nulo e vazio, tanto no Service como na interface.
- Métodos derivados do Spring Data mantêm a consulta dentro do Repository e preservam a arquitetura em camadas.
- Testes unitários com Mockito verificam o roteamento do Service; testes de integração são necessários para comprovar o comportamento efetivo da consulta JPA no banco.
- Revisar erros de entrada, concorrência de requisições e cobertura de casos de borda antes do commit complementa os testes de caminho feliz.
