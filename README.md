# Locadora Rota Segura — TP2

Aplicação desktop desenvolvida em Java para gerenciamento de clientes, veículos e locações, com interface gráfica Swing e persistência de dados em SQLite.

## Tecnologias utilizadas
- Java 17
- Java Swing (interface gráfica)
- SQLite (banco de dados relacional local)
- JDBC (conexão com o banco de dados)
- Maven (gerenciamento de dependências e execução)
- Padrão DAO (acesso aos dados)

## Requisitos
- JDK 17 ou superior.
- Visual Studio Code com o Extension Pack for Java, ou outra IDE compatível com projetos Maven.
- Maven instalado e configurado no PATH para executar pelo terminal.
- Conexão com a internet na primeira execução para baixar as dependências do projeto.

## Como executar pelo Visual Studio Code
1. Extraia os arquivos do projeto.
2. No VS Code, selecione **Arquivo > Abrir Pasta**.
3. Abra a pasta `LocadoraRotaSegura`, que contém o arquivo `pom.xml`.
4. Aguarde o VS Code reconhecer o projeto Maven e carregar as dependências.
5. Abra `src/rotasegura/Main.java`.
6. Execute o método `main` pelo botão **Run**.

## Como executar pelo terminal
1. Abra o terminal na pasta `LocadoraRotaSegura`, onde está localizado o arquivo `pom.xml`.
2. Execute:

   ```bash
   mvn clean compile exec:java
   ```

## Banco de dados
O sistema utiliza SQLite, que não exige a instalação ou configuração de um servidor de banco de dados.

Na inicialização do sistema, as tabelas são criadas automaticamente caso ainda não existam. O arquivo `locadora_rota_segura.db` é gerado localmente na pasta de execução do projeto.

O script SQL de criação das tabelas está disponível em `database/schema.sql`.

Para visualizar o banco de dados, pode ser utilizado o DB Browser for SQLite: https://sqlitebrowser.org/.

## Organização do projeto
- `src/rotasegura/view`: interface gráfica.
- `src/rotasegura/modelo`: classes de modelo e regras polimórficas dos veículos.
- `src/rotasegura/servico`: coordenação das regras de negócio.
- `src/rotasegura/dao`: conexão com o banco de dados e operações de persistência.
- `src/rotasegura/documentos`: geração de recibos e relatórios.
- `database`: script SQL de criação das tabelas.

## Observações
O banco SQLite é armazenado localmente. O arquivo `.db` é ignorado pelo Git para evitar o envio de dados locais ou gerados durante a execução.
