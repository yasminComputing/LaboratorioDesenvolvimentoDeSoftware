package dao;

import beans.Categoria;
import beans.Produto;
import conexao.Conexao;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProdutoDAO {

    private Conexao conexao;
    private Connection conn;

    String sql;
    PreparedStatement stmt;

    public ProdutoDAO() {
        this.conexao = new Conexao();
        this.conn = this.conexao.getConexao();
    }

    public void inserir(Produto produto) {
        sql = "INSERT INTO PRODUTO (nome,preco,quantidade,categoria_id) VALUES (?,?,?,?);";
        try {
            stmt = this.conn.prepareStatement(sql);
            stmt.setString(1, produto.getNome());
            stmt.setDouble(2, produto.getPreco());
            stmt.setInt(3, produto.getQuantidade());
            stmt.setInt(4, produto.getCategoriaId().getId());

            stmt.execute();
        } catch (SQLException ex) {
            System.out.println("Erro ao inserir produto: " + ex.getMessage());
        }
    }

    public void editar(Produto produto) {
        try {
            sql = "UPDATE PRODUTO SET nome = ?,preco = ?, quantidade = ?,categoria_id = ? WHERE id = ?;";
            stmt = conn.prepareStatement(sql);

            stmt.setString(1, produto.getNome());
            stmt.setDouble(2, produto.getPreco());
            stmt.setInt(3, produto.getQuantidade());
            stmt.setInt(4, produto.getCategoriaId().getId());
            stmt.setInt(5, produto.getId());

            stmt.execute();
        } catch (SQLException ex) {
            System.out.println("Erro ao editar dados do produto: " + ex.getMessage());
        }
    }

    public void excluir(int id) {
        try {
            sql = "DELETE FROM PRODUTO WHERE id = ?;";
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, id);
            stmt.execute();
        } catch (SQLException ex) {
            System.out.println("Erro ao excluir dados do produto: " + ex.getMessage());
        }
    }

    public Produto getProduto(int id) {
        sql = "SELECT * FROM PRODUTO WHERE id = ?;";
        try {
            stmt = conn.prepareStatement(sql, ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_UPDATABLE);

            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            Produto p = new Produto();

            rs.first();

            p.setId(id);
            p.setNome(rs.getString("nome"));
            p.setPreco(rs.getDouble("preco"));
            p.setQuantidade(rs.getInt("quantidade"));

            CategoriaDAO cDAO = new CategoriaDAO();
            Categoria c = cDAO.getCategoria(rs.getInt("categoria_id"));

            p.setCategoriaId(c);

            return p;

        } catch (SQLException ex) {
            System.out.println("Erro ao consultar dados do produto: " + ex.getMessage());
            return null;
        }
    }

    public List<Produto> getProdutos() {
        try {
            sql = "SELECT * FROM PRODUTO";
            stmt = conn.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();

            List<Produto> listaProduto = new ArrayList<>();

            while (rs.next()) {
                Produto p = new Produto();

                p.setId(rs.getInt("id"));
                p.setNome(rs.getString("nome"));
                p.setPreco(rs.getDouble("preco"));
                p.setQuantidade(rs.getInt("quantidade"));

                Categoria c = new Categoria();
                c.setId(rs.getInt("categoria_id"));

                CategoriaDAO cDAO = new CategoriaDAO();
                c = cDAO.getCategoria(c.getId());

                p.setCategoriaId(c);

                listaProduto.add(p);
            }

            return listaProduto;

        } catch (SQLException ex) {
            System.out.println("Erro ao consultar todos os produtos: " + ex.getMessage());
            return null;
        }
    }
    public List<Produto> getProdutos_Nome(String nome) {
        try {
            sql = "SELECT * FROM PRODUTO WHERE nome LIKE ?;";
            stmt = conn.prepareStatement(sql, ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_UPDATABLE);

            stmt.setString(1, "%" + nome + "%");
            ResultSet rs = stmt.executeQuery();

            List<Produto> lista = new ArrayList<>();

            while (rs.next()) {
                Produto p = new Produto();

                p.setId(rs.getInt("id"));
                p.setNome(rs.getString("nome"));
                p.setPreco(rs.getDouble("preco"));
                p.setQuantidade(rs.getInt("quantidade"));

                Categoria c = new Categoria();
                c.setId(rs.getInt("categoria_id"));

                CategoriaDAO cDAO = new CategoriaDAO();
                c = cDAO.getCategoria(c.getId());

                p.setCategoriaId(c);

                lista.add(p);
            }

            return lista;

        } catch (SQLException ex) {
            System.out.println("Erro ao filtrar produtos por nome: " + ex.getMessage());
            return null;
        }
    }
}
