# Java Swing + MySQL — Resumo para Estudo

> Laboratório de Desenvolvimento de Software · Aulas 07 a 10
>
> Ferramentas: **NetBeans (Java with Ant)** · **MySQL** · **JDBC** · **Swing**

---

## Índice

1. [Visão geral e arquitetura](#1-visão-geral-e-arquitetura)
2. [MySQL: comandos essenciais](#2-mysql-comandos-essenciais)
3. [Configuração do projeto e conexão](#3-configuração-do-projeto-e-conexão)
4. [Beans e DAO](#4-beans-e-dao)
5. [CRUD completo (Pessoa)](#5-crud-completo-pessoa)
6. [Interface Swing](#6-interface-swing)
7. [Relatório com JTable e filtros](#7-relatório-com-jtable-e-filtros)
8. [Menu principal](#8-menu-principal)
9. [Relacionamento entre tabelas (Pessoa × Veículo)](#9-relacionamento-entre-tabelas-pessoa--veículo)
10. [Atividades propostas](#10-atividades-propostas)
11. [Pontos de atenção](#11-pontos-de-atenção)
12. [Revisão rápida](#12-revisão-rápida)

---

## 1. Visão geral e arquitetura

| Pacote | Função | Regra |
|---|---|---|
| `conexao` | Classe `Conexao`, abre a conexão com o MySQL | Uma classe de conexão para o projeto |
| `beans` | Classes que **mapeiam tabelas** (atributos = colunas) | **1 bean por tabela** |
| `dao` | *Data Access Object*: executa o SQL (inserir, editar, excluir, pesquisar) | **1 DAO por tabela** |
| pacote principal | Telas (`JFrame Form`) e classe `main` | Telas chamam o DAO, nunca o SQL direto |

**Fluxo:** `Tela (Swing)` → monta/lê objeto `Bean` → chama `DAO` → `Conexao` → **MySQL**

---

## 2. MySQL: comandos essenciais

Acesso: **MySQL Command Line Client** (informar a senha do root). Alternativas ao MySQL nativo: XAMPP, WAMP, EasyPHP.

```sql
SHOW DATABASES;                      -- lista bancos
CREATE DATABASE BDAula01;            -- cria banco
USE bdaula01;                        -- seleciona banco
SHOW TABLES;                         -- lista tabelas do banco
DESC pessoa;                         -- mostra estrutura da tabela
```

### Criação da tabela `pessoa`

```sql
CREATE TABLE pessoa(
    id int AUTO_INCREMENT PRIMARY KEY,
    nome varchar(50) NOT NULL,
    sexo varchar(1) NOT NULL,
    idioma varchar(10) NOT NULL
);
```

### Inserção e consulta

```sql
INSERT INTO pessoa (nome, sexo, idioma) VALUES ("Ricardo", "M", "Português");

-- Vários registros em um único INSERT
INSERT INTO pessoa (nome, sexo, idioma) VALUES
    ("Gerald", "M", "Inglês"),
    ("William", "M", "Inglês");

SELECT * FROM pessoa;
```

### Banco `escola` (exercícios da Aula 07)

```sql
CREATE DATABASE escola;
USE escola;

CREATE TABLE alunos(
    id int AUTO_INCREMENT PRIMARY KEY,
    nome varchar(50),
    idade int,
    curso varchar(50)
);

CREATE TABLE professores(
    id int AUTO_INCREMENT PRIMARY KEY,
    nome varchar(50),
    idade int,
    disciplina varchar(50)
);

CREATE TABLE matriculas(
    id int AUTO_INCREMENT PRIMARY KEY,
    id_aluno int,
    id_professor int,
    data_matricula date,
    FOREIGN KEY (id_aluno) REFERENCES alunos(id),
    FOREIGN KEY (id_professor) REFERENCES professores(id)
);
```

Consultas pedidas: listar alunos e seus cursos; listar professores e suas disciplinas.

---

## 3. Configuração do projeto e conexão

### Passos no NetBeans

1. `New Project` → **Java with Ant** → **Java Application**.
2. Criar o pacote `conexao` e a classe `Conexao`.
3. Botão direito no projeto → **Open in System** → criar a pasta `drivers` e colocar o **driver JDBC do MySQL (.jar)**.
4. Botão direito em **Libraries** → **Add JAR/Folder** → selecionar o `.jar`.

### Classe `Conexao`

```java
public class Conexao {
    public Connection getConexao() {
        try {
            Connection conn = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/bdaula01?useTimezone=true&serverTimezone=UTC",
                "root", "SUA_SENHA");
            System.out.println("Conexão realizada com sucesso!");
            return conn;
        } catch (Exception e) {
            System.out.println("Erro ao conectar no BD" + e.getMessage());
            return null;
        }
    }
}
```

- Estrutura da URL: `jdbc:mysql://host:porta/nome_do_banco?parâmetros`
- Teste: na `main`, `new Conexao().getConexao();`. Se apenas a mensagem de sucesso aparecer, a conexão está OK.

---

## 4. Beans e DAO

### Bean `Pessoa`

Atributos privados + getters/setters. Espelha a tabela.

```java
public class Pessoa {
    private int id;
    private String nome;
    private String sexo;
    private String idioma;
    // getters e setters
}
```

### Estrutura padrão de um DAO

```java
public class PessoaDAO {
    private Conexao conexao;
    private Connection conn;

    public PessoaDAO() {
        this.conexao = new Conexao();
        this.conn = this.conexao.getConexao();
    }
    // métodos CRUD
}
```

### Inserir

```java
public void inserir(Pessoa pessoa) {
    String sql = "INSERT INTO pessoa (nome, sexo, idioma) VALUES (?,?,?);";
    try {
        PreparedStatement stmt = this.conn.prepareStatement(sql);
        stmt.setString(1, pessoa.getNome());
        stmt.setString(2, pessoa.getSexo());
        stmt.setString(3, pessoa.getIdioma());
        stmt.execute();
    } catch (SQLException ex) {
        System.out.println("Erro ao inserir pessoa: " + ex.getMessage());
    }
}
```

> **`PreparedStatement`**: os `?` são parâmetros posicionais (começam em **1**). Usar `setString`, `setInt` etc. conforme o tipo. Evita concatenar valores no SQL (previne SQL Injection).

---

## 5. CRUD completo (Pessoa)

### Consultar por ID — `getPessoa`

```java
public Pessoa getPessoa(int id) {
    String sql = "SELECT * FROM pessoa WHERE id = ?";
    try {
        PreparedStatement stmt = conn.prepareStatement(sql,
                ResultSet.TYPE_SCROLL_INSENSITIVE,
                ResultSet.CONCUR_UPDATABLE);
        stmt.setInt(1, id);
        ResultSet rs = stmt.executeQuery();
        Pessoa p = new Pessoa();
        rs.first();                       // posiciona no 1º resultado
        p.setId(id);
        p.setNome(rs.getString("nome"));
        p.setSexo(rs.getString("sexo"));
        p.setIdioma(rs.getString("idioma"));
        return p;
    } catch (SQLException ex) {
        System.out.println("Erro ao consultar pessoa: " + ex.getMessage());
        return null;                      // tela trata null = "não encontrada"
    }
}
```

**Parâmetros do `prepareStatement(sql, tipo, concorrência)`:**

| Parâmetro | Valor usado | Significado |
|---|---|---|
| 1º | `sql` | Comando SQL |
| 2º | `TYPE_SCROLL_INSENSITIVE` | Cursor navega para frente e para trás; **não** reflete alterações feitas no banco depois |
| 3º | `CONCUR_UPDATABLE` | `ResultSet` atualizável (a alternativa é somente leitura) |

### Editar — `editar` (UPDATE)

```java
public void editar(Pessoa pessoa) {
    try {
        String sql = "UPDATE pessoa set nome=?, sexo=?, idioma=? WHERE id=?";
        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setString(1, pessoa.getNome());
        stmt.setString(2, pessoa.getSexo());
        stmt.setString(3, pessoa.getIdioma());
        stmt.setInt(4, pessoa.getId());
        stmt.execute();
    } catch (SQLException ex) {
        System.out.println("Erro ao atualizar pessoa: " + ex.getMessage());
    }
}
```

### Excluir — `excluir` (DELETE)

```java
public void excluir(int id) {
    try {
        String sql = "delete from pessoa WHERE id=?";
        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setInt(1, id);
        stmt.execute();
    } catch (SQLException ex) {
        System.out.println("Erro ao excluir pessoa: " + ex.getMessage());
    }
}
```

> ⚠️ **Sempre usar `WHERE`** em `UPDATE` e `DELETE`; sem ele, afeta todas as linhas.

### Resumo das operações

| Operação | SQL | Método DAO | Retorno |
|---|---|---|---|
| Create | `INSERT` | `inserir(Pessoa)` | `void` |
| Read (um) | `SELECT ... WHERE id=?` | `getPessoa(int)` | `Pessoa` ou `null` |
| Read (todos) | `SELECT * FROM pessoa` | `getPessoas()` | `List<Pessoa>` |
| Update | `UPDATE ... WHERE id=?` | `editar(Pessoa)` | `void` |
| Delete | `DELETE ... WHERE id=?` | `excluir(int)` | `void` |

---

## 6. Interface Swing

### Cadastro (`JFrame Form`)

- Componentes: `JTextField` (nome), `JRadioButton` + `ButtonGroup` (sexo), `JComboBox` (idioma), `JButton` (salvar).
- Sexo: ler qual radio está selecionado e converter para `"M"` / `"F"`.

```java
private void btn_SalvarActionPerformed(java.awt.event.ActionEvent evt) {
    String sexo = null;
    if (rdo_Masculino.isSelected()) sexo = "M";
    else if (rdo_Feminino.isSelected()) sexo = "F";

    Pessoa p = new Pessoa();
    p.setNome(txt_Nome.getText());
    p.setSexo(sexo);
    p.setIdioma(cmb_Idioma.getSelectedItem().toString());

    PessoaDAO pDAO = new PessoaDAO();
    pDAO.inserir(p);
    limparFormulario();
}

private void limparFormulario() {
    txt_Nome.setText("");
    btnGrp_Sexo.clearSelection();       // limpa radios do ButtonGroup
    cmb_Idioma.setSelectedIndex(0);
}
```

### Consulta / edição / exclusão (tela "Editar e Excluir")

- Campo **ID de busca** + botão **Consultar**; campos de dados abaixo; botões **Atualizar** e **Excluir**.
- Dois campos de ID: um para **buscar** (`txt_IDPessoa`) e outro **somente leitura** com o ID carregado (`txt_ID`), usado no `UPDATE`/`DELETE`.

```java
// Consultar
int idPessoa = Integer.parseInt(txt_IDPessoa.getText());
Pessoa p = new PessoaDAO().getPessoa(idPessoa);
if (p == null) {
    limparFormulario();
    JOptionPane.showMessageDialog(this, "Pessoa não encontrada!");
} else {
    txt_ID.setText(String.valueOf(p.getId()));
    txt_Nome.setText(p.getNome());
    if (p.getSexo().equals("M")) rdo_Masculino.setSelected(true);
    else rdo_Feminino.setSelected(true);
    cmb_Idioma.setSelectedItem(p.getIdioma());
}
```

```java
// Excluir com confirmação
int resposta = JOptionPane.showConfirmDialog(null,
        "Deseja realmente excluir?", "Exclusão", JOptionPane.YES_NO_OPTION);
if (resposta == JOptionPane.YES_OPTION) {
    new PessoaDAO().excluir(Integer.parseInt(txt_ID.getText()));
    limparFormulario();
}
```

**Evolução da tela:** substituir `TextField` de sexo/idioma por **RadioButton** e **ComboBox**, ajustando `consultar` (`setSelected`/`setSelectedItem`), `atualizar` (ler o radio) e `limparFormulario` (`clearSelection`, `setSelectedIndex(0)`).

---

## 7. Relatório com JTable e filtros

### Listar todos — `getPessoas`

Mesma estrutura do `getPessoa`, mas com `while (rs.next())` e uma `List<Pessoa>`:

```java
public List<Pessoa> getPessoas() {
    String sql = "SELECT * FROM pessoa";
    try {
        PreparedStatement stmt = conn.prepareStatement(sql,
                ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_UPDATABLE);
        ResultSet rs = stmt.executeQuery();
        List<Pessoa> listaPessoas = new ArrayList();
        while (rs.next()) {
            Pessoa p = new Pessoa();
            p.setId(rs.getInt("id"));
            p.setNome(rs.getString("nome"));
            p.setSexo(rs.getString("sexo"));
            p.setIdioma(rs.getString("idioma"));
            listaPessoas.add(p);
        }
        return listaPessoas;
    } catch (SQLException ex) {
        System.out.println("Erro ao consultar todas as pessoas: " + ex.getMessage());
        return null;
    }
}
```

> `getPessoa` usa `rs.first()` (1 resultado). `getPessoas` usa `while (rs.next())` (vários).

### Preencher a `JTable`

Tela `RelatorioPessoas` com `JTable` de colunas ID, Nome, Sexo, Idioma.

```java
public RelatorioPessoas() {
    initComponents();
    preencheTabela();          // chamar no construtor
}

public void preencheTabela() {
    List<Pessoa> listaPessoas = new PessoaDAO().getPessoas();
    DefaultTableModel tabelaPessoas = (DefaultTableModel) tbl_Pessoas.getModel();
    for (Pessoa p : listaPessoas) {
        Object[] obj = new Object[]{ p.getId(), p.getNome(), p.getSexo(), p.getIdioma() };
        tabelaPessoas.addRow(obj);
    }
}
```

### Filtro por nome (`LIKE`)

```java
public List<Pessoa> getPessoasNome(String nome) {
    String sql = "SELECT * FROM pessoa WHERE nome LIKE ?";
    // ...
    stmt.setString(1, "%" + nome + "%");   // % = qualquer sequência de caracteres
    // restante igual ao getPessoas()
}
```

- Adicionar um `JTextField` (`txtNome`) na tela.
- Evento: botão direito no campo → **Events → Caret → caretUpdate** → chama `preencheTabela()` (filtra enquanto digita).
- `preencheTabela()` passa a usar `getPessoasNome(txtNome.getText())`.
- **Limpar a tabela antes de preencher**, senão as linhas se acumulam: `tabelaPessoas.setNumRows(0);`

### Filtro combinado (nome + sexo)

```java
// DAO
String sql = "SELECT * FROM pessoa WHERE nome LIKE ? and sexo LIKE ?";
stmt.setString(1, "%" + nome + "%");
stmt.setString(2, "%" + sexo + "%");
```

```java
// Tela
public void preencheTabela() {
    String sexo = "";
    if (rdo_Masculino.isSelected()) sexo = "M";
    else if (rdo_Feminino.isSelected()) sexo = "F";
    else sexo = "";                        // vazio => LIKE "%%" => traz todos

    List<Pessoa> listaPessoas = new PessoaDAO().getPessoasNome(txtNome.getText(), sexo);
    DefaultTableModel tabelaPessoas = (DefaultTableModel) tbl_Pessoas.getModel();
    tabelaPessoas.setNumRows(0);           // limpa antes
    for (Pessoa p : listaPessoas) { /* addRow(...) */ }
}
```

- Eventos dos radios: `stateChanged` de `rdo_Masculino` e `rdo_Feminino` → `preencheTabela()`.
- Botão **Limpar**: `txtNome.setText(""); btnGrp_Sexo.clearSelection();`

---

## 8. Menu principal

Criar `MenuPrincipal` (`JFrame Form`) com **MenuBar**:

| Menu | Itens |
|---|---|
| Arquivo | Sair |
| Cadastro | Cadastro de Pessoas · Editar e excluir Pessoas |
| Relatórios | Relatório de pessoas |

Cada item abre sua tela pelo evento `actionPerformed`:

```java
private void menuRelatorioActionPerformed(java.awt.event.ActionEvent evt) {
    RelatorioPessoas rel = new RelatorioPessoas();
    rel.setVisible(true);
}

private void menuSairActionPerformed(java.awt.event.ActionEvent evt) {
    System.exit(0);          // encerra o programa
    // this.dispose();       // apenas fecha a tela atual
}
```

**Ajustes importantes**

- Nas telas filhas, mudar a propriedade `defaultCloseOperation` de `EXIT_ON_CLOSE` para **`DISPOSE`**. Com `EXIT_ON_CLOSE`, fechar qualquer tela encerra **todo** o programa.
- Definir a **classe principal**: botão direito no projeto → **Properties → Run → Main Class → Browse** → selecionar `MenuPrincipal`.

---

## 9. Relacionamento entre tabelas (Pessoa × Veículo)

Regra do exemplo: **cada veículo pertence a uma pessoa** (relação N:1 de veículo para pessoa).

### Tabela com chave estrangeira

```sql
CREATE TABLE veiculo(
    id int AUTO_INCREMENT PRIMARY KEY,
    modelo varchar(30),
    placa varchar(7),
    id_pessoa int NOT NULL,
    FOREIGN KEY (id_pessoa) REFERENCES pessoa(id)
);
```

### Bean `Veiculo` — a FK vira um **objeto**

```java
public class Veiculo {
    private int id;
    private String modelo;
    private String placa;
    private Pessoa pessoaid;     // objeto Pessoa, não int
    // getters e setters
}
```

> No banco a FK é um `int` (`id_pessoa`); no Java, o atributo é do tipo **`Pessoa`**. O DAO faz a conversão nos dois sentidos.

### `VeiculoDAO`

| Método | Ponto-chave |
|---|---|
| `inserir` | `INSERT INTO veiculo (modelo, placa, id_pessoa) VALUES (?,?,?)` → `stmt.setInt(3, veiculo.getPessoaid().getId())` |
| `editar` | `UPDATE veiculo set modelo=?, placa=?, id_pessoa=? WHERE id=?` (4 parâmetros; o `id` do veículo é o último) |
| `excluir` | `delete from veiculo WHERE id=?` |
| `getVeiculos` | Lê `id_pessoa` do `ResultSet` e chama `new PessoaDAO().getPessoa(rs.getInt("id_pessoa"))` para montar o objeto `Pessoa` do veículo |
| `getVeiculo(int id)` | Mesma lógica, para um único veículo (`rs.first()`) |

```java
// Trecho-chave de getVeiculos / getVeiculo
Veiculo v = new Veiculo();
v.setId(rs.getInt("id"));
v.setModelo(rs.getString("modelo"));
v.setPlaca(rs.getString("placa"));
Pessoa p = new PessoaDAO().getPessoa(rs.getInt("id_pessoa"));
v.setPessoaid(p);
```

### Carregar `JComboBox` com objetos

1. Limpar os itens do model do combo (Combo Box Model Editor).
2. Em **Properties → Code → Type Parameters**, remover `<String>` para o combo aceitar qualquer objeto (no caso, `Pessoa`).
3. Preencher a partir do banco:

```java
public FormVeiculo() {
    initComponents();
    preencherComboPessoas();
}

public void preencherComboPessoas() {
    List<Pessoa> listaP = new PessoaDAO().getPessoas();
    for (Pessoa p : listaP) {
        cmbPessoas.addItem(p);       // adiciona o OBJETO
    }
}
```

### `toString()` — o que o combo exibe

Sem `toString()`, o combo mostra `beans.Pessoa@7406227a` (nome da classe + hash). Sobrescrever no bean:

```java
@Override
public String toString() {
    return this.id + " - " + this.nome;     // ex.: "2 - Ricardo"
}
```

### Salvar veículo

```java
private void btnSalvarActionPerformed(java.awt.event.ActionEvent evt) {
    Pessoa p = (Pessoa) cmbPessoas.getSelectedItem();   // cast do objeto selecionado
    Veiculo v = new Veiculo();
    v.setModelo(txtModelo.getText());
    v.setPlaca(txtPlaca.getText());
    v.setPessoaid(p);

    new VeiculoDAO().inserir(v);
    limparFormulario();
}
```

### Relatório de veículos

Mesma ideia do relatório de pessoas, usando `getVeiculos()`. Colunas: ID, Modelo, Placa, Pessoa. Ao adicionar `v.getPessoaid()` na linha, a `JTable` exibe o `toString()` da pessoa.

### Tela de consulta/edição de veículo

- Campo ID + **Buscar**; campos Modelo, Placa e `JComboBox` de Pessoa; botão **Atualizar**.
- Ao buscar, selecionar a pessoa no combo: `cmbPessoa.setSelectedItem(v.getPessoaid())`.
- Ao atualizar, montar o `Veiculo` com `(Pessoa) cmbPessoa.getSelectedItem()` e chamar `vDAO.editar(v)`.

### `equals()` — necessário para `setSelectedItem`

`setSelectedItem(objeto)` procura no combo um item **igual** ao objeto informado. O `equals()` padrão de `Object` compara **referência de memória**; como a `Pessoa` vinda de `getVeiculo` é uma instância diferente da que está no combo, **não é encontrada**. Solução: sobrescrever `equals()` comparando pelo **id**.

```java
@Override
public boolean equals(Object obj) {
    if (this == obj) return true;                              // mesmo objeto
    if (obj == null || getClass() != obj.getClass()) return false;  // nulo/classe diferente
    Pessoa pessoa = (Pessoa) obj;
    return id == pessoa.id;                                    // compara pelo id
}
```

---

## 10. Atividades propostas

| Aula | Atividade |
|---|---|
| 07 | Criar banco `escola` com tabelas `alunos`, `professores`, `matriculas` + inserts + 2 consultas. Novo projeto conectado a `escola` com **cadastro de Alunos e Professores** (em 1 ou 2 formulários). |
| 08 | Implementar **consultar, editar e excluir** para Alunos e Professores. |
| 09 | Criar **menu** com todos os cadastros/telas e **uma tela de relatório por tabela**, com pelo menos **filtro por nome**. |
| 10 | Criar tabela **`disciplina`** (`nome`, `carga_horaria`, FK para `professores`). Fazer **cadastro de Disciplina** (combo com professores) e **tela de edição** que permita trocar o professor. |

---

## 11. Pontos de atenção

| Problema | Causa | Solução |
|---|---|---|
| Combo exibe `beans.Pessoa@hash` | Falta `toString()` | Sobrescrever `toString()` no bean |
| Combo não seleciona a pessoa ao consultar | Falta `equals()` (compara referência) | Sobrescrever `equals()` comparando o `id` |
| Combo não aceita objeto `Pessoa` | Type Parameters fixo em `<String>` | Remover `<String>` nas propriedades do combo |
| Linhas se acumulam ao filtrar | Tabela não é limpa | `setNumRows(0)` antes de preencher |
| Fechar uma tela encerra o programa | `EXIT_ON_CLOSE` | Usar `DISPOSE` |
| `NullPointerException` ao listar | DAO retorna `null` em caso de erro | Verificar conexão/SQL e tratar `null` na tela |
| `NumberFormatException` | `Integer.parseInt` com campo vazio ou não numérico | Validar o campo antes de converter |
| `UPDATE`/`DELETE` afeta todos os registros | Falta `WHERE` | Sempre filtrar por `id` |
| Erro de FK ao excluir pessoa | Existem veículos vinculados a ela | Excluir/alterar os veículos antes |
| Erro de FK ao inserir veículo | `id_pessoa` inexistente | Selecionar uma pessoa válida no combo |

**Boas práticas**

- 1 bean + 1 DAO por tabela.
- Telas não escrevem SQL; apenas chamam o DAO.
- Usar sempre `PreparedStatement` com `?`.
- Não versionar a senha do banco no GitHub (usar placeholder ou arquivo de configuração).

---
## Resumo

1. `beans` = classes que espelham as tabelas; `dao` = classes que executam o SQL.
2. Data Access Object (Objeto de Acesso a Dados).
3. Evita SQL Injection e simplifica o uso de tipos de dados.
4. `first()` posiciona no 1º resultado (consulta única); `next()` percorre todos.
5. Cursor navegável sem refletir alterações do banco / `ResultSet` atualizável.
6. Como atributo do tipo `Pessoa`.
7. Falta `toString()`; sobrescrevê-lo.
8. O `equals()` padrão compara referências; sobrescrever comparando o `id`.
9. Busca por padrão; `%` representa qualquer sequência de caracteres.
10. Para não acumular as linhas das consultas anteriores.
11. `dispose()` fecha só a tela; `exit(0)` encerra o programa.
12. Fechar a tela não encerra mais a aplicação inteira.
13. Properties → Run → Main Class.
14. `caretUpdate` (campo de texto) e `stateChanged` (radio button).

