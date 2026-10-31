package dao;

import beans.Categoria;
import conexao.Conexao;
import java.sql.Connection;
import java.sql.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import java.util.logging.Level;
import java.util.logging.Logger;

public class CategoriaDAO {
    private Conexao conexao;
    private Connection conn;
    
    String sql;
    PreparedStatement stmt;
    
    public CategoriaDAO(){
        this.conexao = new Conexao();
        this.conn = this.conexao.getConexao();
    }
    
    public void inserir(Categoria categoria){
        sql = "INSERT INTO CATEGORIA (nome) VALUES (?);";
        try{
            stmt = this.conn.prepareStatement(sql);
            stmt.setString(1,categoria.getNome());
        
            stmt.execute();
        }catch(SQLException ex){
            System.out.println("Erro ao inserir categoria: " + ex.getMessage());
        }
    }
    public Categoria getCategoria(int id){
        sql = "SELECT * FROM CATEGORIA WHERE id = ?;";
        try{
            stmt = conn.prepareStatement(sql,ResultSet.TYPE_SCROLL_INSENSITIVE,ResultSet.CONCUR_UPDATABLE);
            
            stmt.setInt(1,id);
            ResultSet rs = stmt.executeQuery();
            Categoria c = new Categoria();
            
            rs.first();
            c.setId(id);
            c.setNome(rs.getString("nome"));
            
            return c;
            
        }catch(SQLException ex){
            System.out.println("Erro ao consultar dados da categoria: " + ex.getMessage());
            return null;
        }
    }
    
    public void editar(Categoria categoria){
        try{
            sql = "UPDATE CATEGORIA SET nome = ? WHERE id = ?;";
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, categoria.getNome());
            stmt.setInt(2, categoria.getId());
            
            stmt.execute();
        }catch(SQLException ex){
            System.out.println("Erro ao editar dados da categoria: " + ex.getMessage());
        }
    }
    
    public void excluir(int id){
        try{
            sql = "DELETE FROM CATEGORIA WHERE id = ?;";
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1,id);
            stmt.execute();
        }catch(SQLException ex){
            System.out.println("Erro ao excluir dados da categoria: " + ex.getMessage());
        }
    }
    
    public List<Categoria> getCategorias(){
        try{
            sql = "SELECT * FROM CATEGORIA";
            stmt = conn.prepareStatement(sql,ResultSet.TYPE_SCROLL_INSENSITIVE,ResultSet.CONCUR_UPDATABLE);
            ResultSet rs = stmt.executeQuery();
            
            List<Categoria> listaCategoria = new ArrayList<>();
            
            while(rs.next()){
            Categoria c = new Categoria();
            c.setId(rs.getInt("id"));
            c.setNome(rs.getString("nome"));
            
            listaCategoria.add(c);
           }
            return listaCategoria;
        
        }catch(SQLException ex){
            System.out.println("Erro ao consultar todas as categorias: " + ex.getMessage());
            return null;
        }
    }
   
}
