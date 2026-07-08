# Sistema de Estoque

Aplicação de controle de estoque com frontend estático em Nginx, backend Spring Boot e banco MySQL em Docker.

## Acesso

Depois de iniciar o sistema, acesse:

```text
http://localhost:8080
```

A tela inicial é de login. Como não existe usuário pré-cadastrado, o primeiro acesso deve ser feito pela aba **Cadastro**. O cadastro é salvo no banco MySQL e, depois disso, o sistema volta para a aba **Login** com os campos vazios. A pessoa deve digitar usuário e senha manualmente para entrar.

## Requisitos

- Docker Desktop instalado
- Docker Compose disponível no terminal
- Porta `8080` livre no computador
- Porta `3307` livre caso precise acessar o MySQL pelo host

## Scripts Windows

### Iniciar

Execute:

```text
iniciar.bat
```

Esse script tenta iniciar o Docker Desktop, espera o Docker responder, constrói as imagens se necessário, sobe os containers e abre o sistema em `http://localhost:8080`.

### Encerrar

Execute:

```text
parar.bat
```

Esse script para e remove os containers da aplicação, mantendo o volume do MySQL. Os dados cadastrados continuam salvos para o próximo `iniciar.bat`.

### Encerrar e apagar tudo

Execute:

```text
apagar-tudo.bat
```

Esse script para a aplicação e remove containers, rede, imagens locais criadas pelo Compose e o volume do MySQL. Use quando quiser zerar o banco de dados.

## Containers

| Serviço | Container | Função |
| --- | --- | --- |
| `frontend` | `estoque-frontend` | Serve a interface web e encaminha `/api` para o backend |
| `backend` | `estoque-backend` | API Spring Boot do sistema |
| `mysql` | `estoque-mysql` | Banco de dados MySQL |

## Portas

| Porta | Uso |
| --- | --- |
| `8080` | Sistema completo no navegador |
| `3307` | MySQL exposto no host |

O backend não expõe mais a porta `8080` diretamente no host para não conflitar com a tela do sistema. A API continua acessível pelo frontend usando o caminho:

```text
http://localhost:8080/api
```

## Banco de dados

Dados do MySQL configurados no Docker Compose:

```text
Banco: estoque_db
Usuário: estoque_user
Senha: estoque123
Porta no host: 3307
```

O arquivo [docker/init.sql](/home/desktop/Music/projetoEstoque/projetoEstoque/docker/init.sql) cria as tabelas iniciais, categorias e produtos de exemplo quando o volume do banco é criado pela primeira vez.

As tabelas principais são:

- `usuarios`
- `categorias`
- `produtos`
- `movimentacoes`

## Autenticação

Endpoints principais:

```text
POST /api/auth/cadastro
POST /api/auth/login
```

O cadastro inclui os campos solicitados:

- Nome
- Sobrenome
- Matrícula
- CPF
- Sexo
- Data de nascimento
- E-mail
- Telefone
- Usuário
- Senha
- Função
- CEP
- Endereço
- Cidade
- Bairro
- Estado
- Número
- Complemento

A senha é salva no banco como hash PBKDF2 com salt.

Depois de um cadastro bem-sucedido, o sistema não entra automaticamente no dashboard e não preenche o campo de usuário. Ele volta para a aba **Login** e aguarda o login manual.

## Comandos Docker equivalentes

Iniciar manualmente:

```bash
docker compose -p projeto -f docker-compose.windows.yml up -d --build
```

Parar mantendo dados:

```bash
docker compose -p projeto -f docker-compose.windows.yml down
```

Parar e apagar tudo:

```bash
docker compose -p projeto -f docker-compose.windows.yml down -v --rmi local --remove-orphans
```

Ver logs do backend:

```bash
docker logs -f estoque-backend
```

Ver logs do frontend:

```bash
docker logs -f estoque-frontend
```

Ver logs do MySQL:

```bash
docker logs -f estoque-mysql
```

## Observações

Se `http://localhost:8080` não abrir, verifique se outro programa já está usando a porta `8080`. Nesse caso, pare o programa conflitante ou altere o mapeamento do serviço `frontend` nos arquivos Docker Compose.

Se quiser começar com o banco limpo, execute `apagar-tudo.bat` e depois `iniciar.bat`.
