package dao;

import config.Conexion;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import modelo.Cliente;

public class ClienteDAO {

    public int guardarOActualizarCliente(Cliente cliente) {
        Cliente existente = buscarPorDni(cliente.getDni());
        if (existente != null) {
            cliente.setId(existente.getId());
            actualizar(cliente);
            return existente.getId();
        } else {
            return agregarRetornandoId(cliente);
        }
    }

    public int agregarRetornandoId(Cliente cliente) {
        String sql = "INSERT INTO clientes (dni, nombres, apellidos, direccion) VALUES (?, ?, ?, ?)";
        int idGenerado = 0;
        try (Connection con = Conexion.getConexion(); PreparedStatement ps = con.prepareStatement(sql, java.sql.Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, cliente.getDni());
            ps.setString(2, cliente.getNombres());
            ps.setString(3, cliente.getApellidos());
            ps.setString(4, cliente.getDireccion());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    idGenerado = rs.getInt(1);
                }
            }
        } catch (Exception e) {
            System.out.println("Error al agregar cliente: " + e.getMessage());
        }
        return idGenerado;
    }

    public void actualizar(Cliente cliente) {
        String sql = "UPDATE clientes SET dni=?, nombres=?, apellidos=?, direccion=? WHERE id=?";
        try (Connection con = Conexion.getConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, cliente.getDni());
            ps.setString(2, cliente.getNombres());
            ps.setString(3, cliente.getApellidos());
            ps.setString(4, cliente.getDireccion());
            ps.setInt(5, cliente.getId());
            ps.executeUpdate();
        } catch (Exception e) {
            System.out.println("Error al actualizar cliente: " + e.getMessage());
        }
    }

    public Cliente buscarPorId(int id) {
        Cliente cliente = null;
        String sql = "SELECT * FROM clientes WHERE id = ?";
        try (Connection con = Conexion.getConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    cliente = new Cliente(rs.getInt("id"), rs.getString("dni"), rs.getString("nombres"), rs.getString("apellidos"), rs.getString("direccion"));
                }
            }
        } catch (Exception e) {
            System.out.println("Error al buscar cliente por ID: " + e.getMessage());
        }
        return cliente;
    }

    public Cliente buscarPorDni(String dni) {
        Cliente cliente = null;
        String sql = "SELECT * FROM clientes WHERE dni = ?";
        try (Connection con = Conexion.getConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, dni);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    cliente = new Cliente();
                    cliente.setId(rs.getInt("id"));
                    cliente.setDni(rs.getString("dni"));
                    cliente.setNombres(rs.getString("nombres"));
                    cliente.setApellidos(rs.getString("apellidos"));
                    cliente.setDireccion(rs.getString("direccion"));
                }
            }
        } catch (Exception e) {
            System.out.println("Error al buscar cliente por DNI: " + e.getMessage());
        }
        return cliente;
    }
}