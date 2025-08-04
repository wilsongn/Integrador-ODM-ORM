# 🚀 Integrador‑ODM‑ORM

Projeto Java/Maven multi‑módulo que demonstra como integrar o mesmo modelo de domínio via **ODM (MongoDB)** e via **ORM (SQLite)**, permitindo persistência cruzada e sincronização entre bancos NoSQL e SQL.

---

## 📘 Documentação Geral

### 🧩 1. Introdução  
Este repositório contém uma solução de integração que demonstra como um **mesmo modelo de domínio** pode ser persistido em bancos de dados **relacionais (via ORM/SQLite)** e **orientados a documentos (via ODM/MongoDB)**.  
O principal objetivo é fornecer um esqueleto reutilizável para projetos híbridos ou de migração entre os dois estilos com **mínimo acoplamento**.

---

### 📚 2. Conceitos  
- **ORM (Object‑Relational Mapping)**: Converte objetos Java em **tabelas relacionais** usando ferramentas como JPA ou JDBC.  
- **ODM (Object‑Document Mapping)**: Converte objetos Java em **documentos JSON/BSON** usados em bancos NoSQL como o MongoDB.  

#### ✨ Dualidade no Projeto:
- `persistence-sqlite/` → ORM com SQLite via JDBC/JPA  
- `persistence-mongo/` → ODM com MongoDB  
- `integrator/` → módulo que intermedia e realiza a sincronização entre as duas persistências

---

### 🧱 3. Modelagem

```
📦 projeto/
├── integrator/
│   └── src/main/java/...        → Lógica de integração & abstrações
├── persistence-sqlite/
│   └── src/main/java/...        → ORM com JPA/JDBC e SQLite
├── persistence-mongo/
│   └── src/main/java/...        → ODM com MongoDB driver
├── pom.xml
└── docker-compose.yml
```

#### 🧩 3.1. Modelo de Domínio  
- Exemplo de entidades: `Cliente`, `Pedido`, `ItemPedido`  
- Compartilhadas entre os módulos  
- Interface comum como `@DomainEntity` para padronizar o mapeamento

#### 🔄 3.2. Repositórios & Mapeamento  
Cada tipo de persistência implementa a interface `PersistenceMapper<T>` com métodos como:

```java
T findById(ID id)
List<T> findAll()
void save(T entity)
void delete(ID id)
```

---

### ⚙️ 4. Compilação, Execução e Docker

#### ✅ 4.1. Pré-requisitos
- Java 11+
- Maven 3.6+
- Docker + Docker Compose (opcional para MongoDB)

---

#### 🏗️ 4.2. Build do Projeto

```bash
mvn clean install
```

Gera os JARs dos três módulos:

- `integrator-<version>.jar`  
- `persistence-mongo-<version>.jar`  
- `persistence-sqlite-<version>.jar`

---

#### 🐳 4.3. Rodando com Docker

```bash
mvn clean
docker-compose up --build
```

> Isso sobe um container com MongoDB e inicializa a aplicação integradora com as configurações definidas no `docker-compose.yml`.

---

#### 💻 4.4. Execução Local (sem Docker)

```bash
cd integrator
java -jar target/integrator-*.jar \
  --source=sqlite \
  --database-url=jdbc:sqlite:database/db.sqlite \
  --target=mongo \
  --mongo-uri=mongodb://localhost:27017/integratordb
```

---

### 🧪 5. Testes

#### 🧼 Limpeza e build sem executar testes
```bash
mvn clean install -DskipTests
```

#### ✅ Rodando todos os testes

```bash
mvn test
```

#### 🔍 Testando apenas o módulo `integrator`
```bash
mvn test -pl integrator
```

#### 🧪 Testes individuais por módulo:
- `persistence-sqlite`: Testa operações CRUD com SQLite  
- `persistence-mongo`: Testa operações com MongoDB (requer Docker ativo)  
- `integrator`: Testa sincronização e mapeamento cruzado de dados

---

### ✅ 6. Exemplos de Execução

#### 🔄 Sincronização SQLite → MongoDB

```bash
integrator --mode=sync --direction=sqlite-to-mongo
```

```
[INFO] Lendo 42 clientes do SQLite...
[INFO] Gravando 42 documentos no MongoDB...
[INFO] Sincronização concluída com sucesso!
```

#### 🔁 MongoDB → SQLite

```bash
integrator --mode=sync --direction=mongo-to-sqlite
```

```
[INFO] Lendo 30 registros do MongoDB...
[INFO] Atualizando 30 registros no SQLite...
```

#### 📊 Verificação via CLI

```bash
sqlite3 database/db.sqlite "SELECT COUNT(*) FROM Cliente;"
# Resultado: 42

mongosh integratordb --eval "db.cliente.countDocuments()"
# Resultado: 42
```

---

## 🤝 Contribuição

Contribuições são bem-vindas!  
Sinta-se livre para abrir uma *issue*, enviar sugestões ou um *pull request*.

---

## 📄 Licença

Este projeto está licenciado sob a **MIT License**.  
Consulte o arquivo `LICENSE` para mais detalhes.

---

## 🛠️ Tecnologias

- Java 11+
- Maven
- MongoDB
- SQLite
- Docker & Docker Compose
