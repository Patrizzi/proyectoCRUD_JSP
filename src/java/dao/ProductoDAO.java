package dao;

import config.Conexion;
import modelo.Producto;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class ProductoDAO {

    public Producto buscarPorId(int id) {
        Producto producto = null;
        String sql = "SELECT * FROM productos WHERE id = ?";

        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    producto = new Producto();
                    producto.setId(rs.getInt("id"));
                    producto.setNombre(rs.getString("nombre"));
                    producto.setPrecio(rs.getDouble("precio"));
                    producto.setStock(rs.getInt("stock"));
                }
            }
        } catch (Exception e) {
            System.out.println("Error al buscar producto: " + e.getMessage());
        }
        return producto;
    }

    public void actualizarStock(int idProducto, int cantidadComprada) {
        String sql = "UPDATE productos SET stock = stock - ? WHERE id = ?";
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            
            ps.setInt(1, cantidadComprada);
            ps.setInt(2, idProducto);
            ps.executeUpdate();
        } catch (Exception e) {
            System.out.println("Error al actualizar stock: " + e.getMessage());
        }
    }
}