package dao;

import config.Conexion;
import modelo.Estudiante;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class EstudianteDAO {

    Connection con;
    PreparedStatement ps;
    ResultSet rs;

    public List<Estudiante> listar() {
        List<Estudiante> lista = new ArrayList<>();
        String sql = "SELECT * FROM estudiantes";

        try {
            con = Conexion.getConexion();
            ps = con.prepareStatement(sql);
            rs = ps.executeQuery();

            while (rs.next()) {
                Estudiante e = new Estudiante();
                e.setId(rs.getInt("id"));
                e.setNombre(rs.getString("nombre"));
                e.setCorreo(rs.getString("correo"));
                e.setCarrera(rs.getString("carrera"));
                lista.add(e);
            }

        } catch (Exception ex) {
            System.out.println("Error al listar: " + ex.getMessage());
        }

        return lista;
    }

    public boolean agregar(Estudiante estudiante) {
        String sql = "INSERT INTO estudiantes(nombre, correo, carrera) VALUES (?, ?, ?)";

        try {
            con = Conexion.getConexion();
            ps = con.prepareStatement(sql);
            ps.setString(1, estudiante.getNombre());
            ps.setString(2, estudiante.getCorreo());
            ps.setString(3, estudiante.getCarrera());
            ps.executeUpdate();
            return true;

        } catch (Exception ex) {
            System.out.println("Error al agregar: " + ex.getMessage());
            return false;
        }
    }

    public Estudiante buscarPorId(int id) {
        Estudiante e = new Estudiante();
        String sql = "SELECT * FROM estudiantes WHERE id = ?";

        try {
            con = Conexion.getConexion();
            ps = con.prepareStatement(sql);
            ps.setInt(1, id);
            rs = ps.executeQuery();

            if (rs.next()) {
                e.setId(rs.getInt("id"));
                e.setNombre(rs.getString("nombre"));
                e.setCorreo(rs.getString("correo"));
                e.setCarrera(rs.getString("carrera"));
            }

        } catch (Exception ex) {
            System.out.println("Error al buscar: " + ex.getMessage());
        }

        return e;
    }

    public boolean actualizar(Estudiante estudiante) {
        String sql = "UPDATE estudiantes SET nombre = ?, correo = ?, carrera = ? WHERE id = ?";

        try {
            con = Conexion.getConexion();
            ps = con.prepareStatement(sql);
            ps.setString(1, estudiante.getNombre());
            ps.setString(2, estudiante.getCorreo());
            ps.setString(3, estudiante.getCarrera());
            ps.setInt(4, estudiante.getId());
            ps.executeUpdate();
            return true;

        } catch (Exception ex) {
            System.out.println("Error al actualizar: " + ex.getMessage());
            return false;
        }
    }

    public boolean eliminar(int id) {
        String sql = "DELETE FROM estudiantes WHERE id = ?";

        try {
            con = Conexion.getConexion();
            ps = con.prepareStatement(sql);
            ps.setInt(1, id);
            ps.executeUpdate();
            return true;

        } catch (Exception ex) {
            System.out.println("Error al eliminar: " + ex.getMessage());
            return false;
        }
    }
}