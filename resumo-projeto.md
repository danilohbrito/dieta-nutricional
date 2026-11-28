# Resumo do projeto de gestao alimentar

Atualizado em 27/11/2026. Este arquivo e local e nao e versionado pelo Git.

## Objetivo e arquitetura

- Desenvolver uma aplicacao de gestao alimentar com backend Java/Quarkus e frontend Angular separado.
- Usar um monolito modular, organizado por funcionalidades. No backend, o modulo de autenticacao esta dividido em `dto`, `entity`, `resource` e `service`.
- Utilizar PostgreSQL, Hibernate ORM com Panache e Flyway. O frontend, o catalogo e o planejamento alimentar ainda nao estao implementados.
- Os arquivos em `arquivos base/` sao informativos e nao devem ser usados automaticamente como dados da aplicacao.

## Situacao do ambiente

- Backend configurado com Quarkus 4.0.1, Maven e Java 25.
- PostgreSQL 18 instalado e em execucao; banco local `dieta` criado e autenticacao validada por variavel de ambiente.
- O acesso ao Maven Central nesta maquina foi bloqueado por autenticacao de proxy. Algumas dependencias e componentes do Surefire nao estao no cache, impedindo o build e os testes completos pelo Maven.
- A utilizacao de outra maquina sera adiada ao maximo. Continuar com validacoes locais viaveis e registrar o que nao puder ser verificado.
- Docker nao sera utilizado nesta fase.

## O que ja foi desenvolvido

### Estrutura e banco

- Projeto Quarkus, configuracao do datasource, verificacao de liveness e migracao Flyway V1.
- A migracao define as tabelas `users`, `personal_data`, `email_confirmation_tokens`, `password_reset_tokens`, `login_attempts` e `blocked_ips`, com restricoes e indices.
- Existem entidades JPA para essas tabelas. A estrutura de dados pessoais admite campos ausentes, que nao devem ser interpretados como zero.
- O calculo de IMC foi iniciado como funcao independente: usa peso em kg e altura em cm, retorna duas casas decimais e nao gera resultado quando algum dado estiver ausente. Ainda nao esta integrado a API.
- A formula Mifflin-St Jeor estima metabolismo basal em kcal/dia, usando idade completa na data de referencia e o parametro fisiologico informado. Faltando algum dado, nao retorna resultado.
- `GET /personal/activity-levels` disponibiliza os cinco niveis com fatores e descricoes. Sem selecao, o fator e 1; para atividade extrema, usa-se 1,9 como referencia.
- `POST /personal/energy-expenditure` calcula para uma data informada usando basal multiplicado pelo fator ou basal somado as calorias de atividade informadas manualmente. Os modos sao exclusivos. O valor informado manualmente deve representar apenas atividade, nao um total do relogio que ja inclua o basal.
- A migracao V2 e os endpoints `PUT /personal/energy-expenditure/daily` e `GET /personal/energy-expenditure/daily/{date}` preveem um registro por usuario e data. Uma nova gravacao para a mesma data substitui os valores anteriores; os dados e fator utilizados ficam guardados no registro.
- A V3 criou `food_catalog_items` e `food_catalog_snapshots`: o primeiro guarda origem, codigo, versao, categoria, nome, peso e medida caseira; o segundo preserva nutrientes e referencia da fonte por efetivacao.
- `GET /catalog/foods` busca ate 100 itens ativos por nome/categoria e `GET /catalog/foods/{id}` consulta um item. Atualizacao administrativa, importacao TACO e snapshot atual ainda nao foram implementados.
- Catalogo interno iniciado na V3 com itens e snapshots nutricionais; busca publica por nome/categoria e UUID implementada, sem importacao TACO.
- Planejamento alimentar iniciado na V4 com planos, refeicoes e itens. CRUD basico, atualizacao, exclusao e normalizacao de posicoes implementados para refeicoes e itens vinculados ao usuario.
- Consumo iniciado na V5 com registro confirmado/pendente/cancelado e snapshots dos alimentos. Confirmacao manual e fechamento automatico por usuario/fuso estao implementados; agendador ainda precisa da dependencia quarkus-scheduler e testes integrados.
- Cinco testes locais de planejamento/retificacao e seis testes de fechamento/planos passaram em parte das execucoes locais; V3, V4 e V5 foram validadas em tabelas temporarias no PostgreSQL sem persistencia permanente.

### Autenticacao e cadastro

- `POST /auth/register`: cadastro com e-mail e senha, senha armazenada com bcrypt e perfil inicial `USER` pendente de confirmacao.
- Envio de e-mail com link de confirmacao. O token e aleatorio, fica armazenado somente como hash e tem validade de 24 horas.
- `POST /auth/confirm-email`: processamento do token de confirmacao, verificando validade, uso e situacao do usuario.
- `POST /auth/password/reset-request`: solicitacao de recuperacao com resposta generica. O token e armazenado como hash e vale por 30 minutos.
- `POST /auth/password/reset`: troca de senha e invalidacao dos demais tokens de recuperacao do usuario.
- `POST /auth/login`: verificacao bcrypt e emissao de JWT Bearer com validade de 15 minutos para usuario confirmado.
- Controle de tentativas por IP: tres falhas em 15 minutos geram bloqueio por 30 minutos, sem bloquear a conta diretamente. O servico usa bloqueio transacional do PostgreSQL para serializar tentativas do mesmo IP.
- Perfis `USER` e `ADMIN`; o JWT do administrador recebe tambem a permissao `USER`.
- A configuracao de SMTP, URLs de confirmacao/recuperacao e chaves JWT esta descrita no `README.md`. Nao armazenar senhas, tokens ou chaves privadas no repositorio.

## Validacoes realizadas e limites

- Partes do codigo e testes unitarios foram compilados diretamente com bibliotecas presentes no cache local; testes de validacao, tokens, links, permissoes e regras de bloqueio foram executados pelo JUnit local.
- O SQL da migracao V1 foi executado no PostgreSQL em tabelas temporarias, com transacao revertida. Foram verificadas unicidade de e-mail, dados pessoais opcionais, restricao de perfil e chave estrangeira.
- As consultas basicas da regra de bloqueio e a normalizacao de enderecos IPv4/IPv6 tambem foram verificadas no PostgreSQL em testes isolados.
- Tres testes locais do calculo de IMC passaram, cobrindo arredondamento, dados ausentes e medidas nao positivas.
- Quatro testes locais da estimativa basal passaram, cobrindo os dois parametros da formula, idade no aniversario, dados ausentes e entradas invalidas.
- Os 18 testes locais dos calculos pessoais e da validacao passaram, incluindo os cinco fatores, a ausencia de nivel, o valor manual e a separacao entre os modos. Os endpoints ainda nao foram testados em execucao.
- A migracao V2 e consultas equivalentes de gravacao foram verificadas em tabelas temporarias no PostgreSQL; unicidade por usuario/data, troca de modo e separacao de usuarios passaram. O teste nao cobre Hibernate, JWT ou acesso HTTP.
- A migracao V3 foi executada em tabelas temporarias no PostgreSQL, validando a unicidade da combinacao origem/codigo e peso positivo. Importacao TACO, snapshots atuais e execucao HTTP ainda nao foram testados.
- Isso nao comprova a aplicacao da migracao pelo Flyway nem a inicializacao do Quarkus. O mapeamento Hibernate, os endpoints e os fluxos completos ainda precisam de testes de integracao.
- A branch local e `main` e acompanha `origin/main`. O commit `224dbaa` (login e acompanhamento energetico) foi enviado ao remoto; a branch estava sincronizada apos o push. Este arquivo de resumo e ignorado pelo Git, nao entra no commit e nao sera levado automaticamente ao outro computador.

## Pendencias prioritarias

### Integracao e seguranca

- Obter as dependencias faltantes por um meio autorizado quando possivel; executar build, testes Maven/Surefire e inicializacao real do backend.
- Aplicar a migracao pelo Flyway e validar o esquema com Hibernate em um banco adequado para testes. Nao executar a V1 manualmente no banco definitivo e depois presumir que o Flyway a registrou.
- Testar cadastro, e-mail duplicado e concorrencia; confirmar que somente usuarios confirmados conseguem fazer login.
- Testar envio SMTP, falhas de envio e confirmacao de e-mail, incluindo token expirado, inexistente, consumido e requisicoes simultaneas.
- Testar recuperacao de senha, resposta generica, tokens expirados e de uso unico, invalidacao dos demais tokens e concorrencia.
- Testar login com senha correta e incorreta, limites da janela, bloqueio, expiracao, IPv4/IPv6 e requisicoes simultaneas.
- Testar emissao e verificacao de JWT com chaves RSA configuradas externamente, incluindo expiracao, emissor e permissoes USER/ADMIN.
- Definir e implementar protecao contra excesso de pedidos de recuperacao e mitigar a possibilidade de identificar contas pelo tempo de resposta.
- Revisar a identificacao confiavel do IP quando houver proxy. Nao confiar em cabecalhos de IP enviados diretamente pelo cliente.
- Avaliar revogacao de JWT: atualmente tokens emitidos podem permanecer validos ate a expiracao, inclusive depois de troca de senha ou alteracao de perfil.
- Tratar confiabilidade do envio de e-mail e possibilidade de reenvio. O envio atual ocorre antes do commit: uma falha posterior na transacao pode deixar um link enviado invalido.
- Verificar protecao dos endpoints que exigirem autenticacao e autorizacao; nao considerar o sistema pronto para producao antes das validacoes de seguranca.

### Dados pessoais e calculos

- Implementar cadastro, consulta e atualizacao dos dados pessoais do usuario autenticado, respeitando a separacao entre genero e parametro fisiologico.
- Integrar os calculos de IMC e gasto energetico aos dados pessoais, validar o armazenamento por data em execucao e criar a interface para informar as calorias manuais. Nao presumir dados ausentes.
- Definir se a opcao de atividade extrema deve permitir fator maior que 1,9; por enquanto usa o valor fixo 1,9.
- Definir o uso apropriado e as restricoes de idade da formula Mifflin-St Jeor antes de expor resultados, e utilizar a data local do usuario como referencia para idade.
- Nao gerar IMC ou gasto energetico quando faltarem os dados necessarios; validar unidades, limites e testes de calculo antes de expor resultados.

### Alimentos e planejamento

- Definir a rotina administrativa para cadastrar itens, atualizar pesos e medidas caseiras e criar snapshots nutricionais.
- Importar periodicamente os dados TACO sem substituir os registros historicos; preservar a origem, versao e referencia.
- O TACO pode ser importado por arquivo em uma etapa inicial ou por API externa depois; nao foi escolhido um metodo definitivo.
- Implementar planejamento alimentar, refeicoes e registro de consumo conforme os requisitos funcionais.
- Permitir confirmacao manual de refeicoes e fechamento automatico das pendentes apos o termino do dia no fuso local do usuario.
- Permitir retificacao ate o fim do setimo dia apos o consumo; bloquear a partir do oitavo dia e preservar historico com exclusao logica quando aplicavel.

### Frontend e API externa

- Criar o frontend Angular e as telas de cadastro, login, confirmacao, recuperacao e fluxos alimentares.
- As paginas de confirmacao e recuperacao devem ler o token do fragmento do link e envia-lo ao endpoint correspondente; elas ainda nao existem.
- Planejar e implementar o acesso a API externa quando chegar essa etapa. Detalhar o que estiver sendo feito, o papel das funcoes, as escolhas e suas alternativas, para permitir perguntas e aprendizado antes de avancar.

## Ordem sugerida

1. Continuar as etapas locais possiveis, sem tratar funcionalidades nao testadas como concluidas para producao.
2. Implementar dados pessoais e calculos; depois catalogo, planejamento e historico, respeitando as decisoes acima e uma etapa por vez.
3. Implementar frontend e integracao externa na etapa apropriada, com explicacoes detalhadas da API externa.
4. Quando as dependencias estiverem disponiveis, executar o backend, Flyway e os testes integrados; revisar as pendencias de seguranca antes de uso real.

- A importação TACO foi iniciada pelo arquivo `Taco-4a-Edicao.xlsx`. Apache POI 5.4.1 foi adicionado ao Maven; `TacoFoodRow` representa temporariamente uma linha da planilha e `TacoExcelReader` extrai código, categoria, nome, peso de referência de 100 g e energia/proteína/carboidrato/gordura. Células `NA`, `Tr` e vazias ficam como `null`, não como zero. O teste unitário em memória passou via Maven em 28/11/2026.
- A persistência da importação TACO foi iniciada em `TacoCatalogImportService`: upsert por `TACO + source_code`, atualização dos dados cadastrais e criação de snapshot nutricional apenas quando energia, proteína, carboidrato ou gordura mudarem. `TacoImportResult` informa criados, atualizados, snapshots e itens sem alteração. A regra de comparação passou pelo Maven em 28/11/2026; execução real com PostgreSQL e endpoint administrativo ainda não existem.