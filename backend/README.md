# backend

## Cadastro e confirmacao de e-mail

Configure as variaveis de ambiente antes de iniciar a aplicacao:

- `DB_PASSWORD`: senha do PostgreSQL. `DB_USERNAME` e `DB_JDBC_URL` sao opcionais.
- `APP_CONFIRMATION_URL`: URL da pagina que recebera o link de confirmacao. Use HTTPS, ou HTTP apenas em `localhost` ou `127.0.0.1`.
- `APP_PASSWORD_RESET_URL`: URL da pagina que recebera o link de recuperacao de senha; segue as mesmas regras de seguranca da URL de confirmacao.
- `QUARKUS_MAILER_FROM`, `QUARKUS_MAILER_HOST`, `QUARKUS_MAILER_PORT`, `QUARKUS_MAILER_USERNAME` e `QUARKUS_MAILER_PASSWORD`: dados fornecidos pelo servidor SMTP.

O envio real esta habilitado e usa STARTTLS obrigatorio por padrao. Ajuste as configuracoes `QUARKUS_MAILER_TLS` e `QUARKUS_MAILER_START_TLS` se o provedor utilizar TLS direto.
Nao inclua credenciais no repositorio. Em desenvolvimento, ativar `QUARKUS_MAILER_MOCK=true` impede o envio real e pode registrar o conteudo da mensagem no console; use apenas dados de teste.

Envie `POST /auth/register` com JSON contendo `email` e `password`. Uma requisicao valida retorna `202`, inclusive quando o e-mail ja esta cadastrado; dados invalidos retornam `400` sem indicar o campo. A senha deve ter entre 8 e 72 caracteres e no maximo 72 bytes em UTF-8.

O link enviado termina em `#token=...`. A pagina de confirmacao, ainda nao implementada neste projeto, precisa ler o fragmento e enviar `POST /auth/confirm-email` com JSON `{"token":"..."}`. O token expira em 24 horas e so pode ser usado uma vez.

O envio ao SMTP ocorre antes da conclusao da transacao: uma falha no envio desfaz o cadastro, mas uma falha posterior na confirmacao da transacao pode invalidar um link ja enviado. Nao ha reenvio automatico neste momento.

Para recuperar a senha, envie `POST /auth/password/reset-request` com JSON `{"email":"..."}`. A resposta `202` e generica, inclusive quando o e-mail nao existe ou nao pode receber o link. Falhas de envio sao registradas no servidor. A duracao da resposta pode variar e ainda nao ha limitacao de frequencia.

O link de recuperacao tambem usa `#token=...` e expira em 30 minutos. A pagina de recuperacao, ainda nao implementada, deve enviar `POST /auth/password/reset` com JSON `{"token":"...","password":"..."}`. A troca retorna `204` em caso de sucesso e invalida os demais tokens de recuperacao do usuario; entradas ou tokens invalidos retornam `400`. A senha segue os mesmos limites do cadastro.

## Protecao de login

`POST /auth/login` recebe JSON com `email` e `password`. Em caso de sucesso, retorna um JWT Bearer com validade de 900 segundos; credenciais invalidas retornam `401`, dados invalidos `400` e IP bloqueado `429`. O bloqueio e aplicado apos tres falhas em 15 minutos e dura 30 minutos.

Configure `JWT_PRIVATE_KEY_LOCATION` e `JWT_PUBLIC_KEY_LOCATION` com os caminhos de um par de chaves RSA correspondente, e `JWT_ISSUER` com o identificador do emissor. A chave privada deve permanecer fora do repositorio e protegida. Use HTTPS no acesso a API e nunca registre tokens em logs.

O endereco usado para o bloqueio e o da conexao direta, sem confiar em cabecalhos fornecidos pelo cliente. Atras de um proxy, todos os usuarios podem compartilhar o mesmo IP; antes do uso nessa arquitetura, configure uma forma confiavel de identificar o cliente. Falhas no banco impedem a autenticacao.

Nao ha revogacao imediata de JWT: tokens ja emitidos continuam validos ate expirarem mesmo apos troca de senha ou alteracao de perfil. A integracao, a assinatura e a validacao de JWT e o bloqueio concorrente ainda precisam ser testados antes do uso.

## Fuso horario pessoal

Os endpoints `GET /personal/timezone` e `PUT /personal/timezone` exigem um JWT com perfil `USER`. O GET retorna o identificador IANA configurado pelo usuário; o padrão existente é `America/Sao_Paulo`.

No PUT, envie `{"timezone":"America/Sao_Paulo"}`. O valor deve ser um identificador IANA válido disponível no Java; identificadores inválidos ou vazios retornam `400`. O fuso é usado no cálculo do dia local para confirmação, retificação e fechamento automático das refeições.

Os dados pessoais corporais continuam disponíveis em `GET` e `PUT /personal/data`, preservando valores ausentes como `null` e separando gênero do parâmetro fisiológico usado em cálculos.

## Gasto energetico

`GET /personal/activity-levels` retorna os cinco niveis, fatores e descricoes. O nivel extremamente ativo usa `1.9` como referencia; fatores maiores ainda nao podem ser informados. Sem nivel escolhido, o fator e `1`.

`POST /personal/energy-expenditure` requer autenticacao e calcula para uma data informada, sem salvar. Exemplo do modo multiplicador:

```json
{
	"date": "2026-11-27",
	"weightKg": 70,
	"heightCm": 175,
	"birthDate": "1996-11-27",
	"calculationSex": "MALE",
	"mode": "FACTOR",
	"activityIntensity": "LIGHT"
}
```

Para usar calorias de atividade informadas no dia, use `"mode": "MANUAL"` e `"activityCalories": 250`, sem `activityIntensity`. Esse valor representa apenas o gasto adicional de atividade; nao informe um total do relogio que ja inclua o basal, pois isso o contaria duas vezes. Os dois modos nao podem ser combinados.

O resultado informa `basalCalories` e `totalCalories`. Dados basais ausentes resultam em valores nulos; no modo manual, calorias de atividade ausentes deixam o total nulo. O calculo usa a data informada para idade e a formula Mifflin-St Jeor para estimativa basal; sua faixa etaria de aplicacao ainda precisa ser definida antes do uso real.

Para guardar o calculo, use `PUT /personal/energy-expenditure/daily` com o mesmo JSON. Ha um registro por usuario e data; um novo envio para a mesma data substitui os valores anteriores. O registro preserva os dados e o fator utilizados no calculo para nao mudar automaticamente quando o perfil for alterado. `GET /personal/energy-expenditure/daily/2026-11-27` consulta o registro do usuario autenticado para a data.

A migracao V2 e os endpoints diarios ainda precisam ser testados com Flyway, Hibernate e JWT em execucao. Peso, altura, nascimento, parametro fisiologico e intensidade podem ser herdados do perfil pessoal quando estiverem ausentes na requisicao; valores explicitamente enviados prevalecem. O modo manual nao utiliza intensidade do perfil. Dados ausentes continuam representados como ausentes, nao como zero.

## Catalogo nutricional

`GET /catalog/foods?name=arroz&category=Grupo%201` busca itens ativos pelos parametros informados. O nome aceita busca parcial, a categoria exige correspondencia exata e o retorno esta limitado a 100 itens.

`GET /catalog/foods/{id}` consulta um item ativo pelo UUID. Os registros contem nome, categoria, origem, codigo e versao da fonte, peso da porcao e medida caseira.

Os valores nutricionais ficam em snapshots separados, ligados ao item por `catalog_item_id`. Assim, atualizar um alimento nao altera os dados historicos ja registrados em refeicoes ou consumo.

## Importacao administrativa da TACO

`POST /catalog/admin/import/taco` exige um JWT com perfil `ADMIN` e recebe o arquivo `.xlsx` no corpo como `application/octet-stream`. Opcionalmente, envie `X-Source-Reference` para identificar o arquivo ou lote importado. Em caso de sucesso, a resposta informa quantidade recebida, itens criados/atualizados, snapshots criados e linhas sem alteracao.

Arquivo invalido, planilha nao reconhecida ou dados nutricionais invalidos retornam `400`. Itens existentes sao atualizados por origem `TACO` e codigo, enquanto o snapshot anterior permanece no historico. Um snapshot novo e criado somente quando os quatro nutrientes principais mudarem.

This project uses Quarkus, the Supersonic Subatomic Java Framework.

If you want to learn more about Quarkus, please visit its website: <https://quarkus.io/>.

## Running the application in dev mode

You can run your application in dev mode that enables live coding using:

```shell script
./mvnw quarkus:dev
```

> **_NOTE:_**  Quarkus now ships with a Dev UI, which is available in dev mode only at <http://localhost:8080/q/dev/>.

## Packaging and running the application

The application can be packaged using:

```shell script
./mvnw package
```

It produces the `quarkus-run.jar` file in the `target/quarkus-app/` directory.
Be aware that it’s not an _über-jar_ as the dependencies are copied into the `target/quarkus-app/lib/` directory.

The application is now runnable using `java -jar target/quarkus-app/quarkus-run.jar`.

If you want to build an _über-jar_, execute the following command:

```shell script
./mvnw package -Dquarkus.package.jar.type=uber-jar
```

The application, packaged as an _über-jar_, is now runnable using `java -jar target/*-runner.jar`.

## Creating a native executable

You can create a native executable using:

```shell script
./mvnw package -Dnative
```

Or, if you don't have GraalVM installed, you can run the native executable build in a container using:

```shell script
./mvnw package -Dnative -Dquarkus.native.container-build=true
```

You can then execute your native executable with: `./target/backend-1.0.0-SNAPSHOT-runner`

If you want to learn more about building native executables, please consult <https://quarkus.io/guides/maven-tooling>.

## Related Guides

- Hibernate ORM with Panache ([guide](https://quarkus.io/guides/hibernate-orm-panache)): Simplified JPA/Hibernate data access layer with active record and repository patterns
- REST Jackson ([guide](https://quarkus.io/guides/rest#json-serialisation)): Jackson serialization support for Quarkus REST. This extension is not compatible with the quarkus-resteasy extension, or any of the extensions that depend on it
- SmallRye Health ([guide](https://quarkus.io/guides/smallrye-health)): Monitor service health
- Hibernate Validator ([guide](https://quarkus.io/guides/validation)): Bean validation using Hibernate Validator and Jakarta Validation annotations
- Flyway ([guide](https://quarkus.io/guides/flyway)): Handle your database schema migrations
- JDBC Driver - PostgreSQL ([guide](https://quarkus.io/guides/datasource)): Connect to the PostgreSQL database via JDBC

## Provided Code

### Hibernate ORM

Create your first JPA entity

[Related guide section...](https://quarkus.io/guides/hibernate-orm)


[Related Hibernate with Panache section...](https://quarkus.io/guides/hibernate-orm-panache)


### REST

Easily start your REST Web Services

[Related guide section...](https://quarkus.io/guides/getting-started-reactive#reactive-jax-rs-resources)

### SmallRye Health

Monitor your application's health using SmallRye Health

[Related guide section...](https://quarkus.io/guides/smallrye-health)
