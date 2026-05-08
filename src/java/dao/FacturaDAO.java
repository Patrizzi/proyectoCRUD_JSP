package dao;

import config.Conexion;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import modelo.Cliente;
import modelo.DetalleFactura;
import modelo.Factura;
import modelo.Producto;

public class FacturaDAO {

    public int guardarFactura(Factura factura) {
        String sql = "INSERT INTO facturas (id_cliente, fecha, total) VALUES (?, ?, ?)";
        int idFacturaGenerada = 0;

        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, factura.getIdCliente());
            ps.setString(2, factura.getFecha());
            ps.setDouble(3, factura.getTotal());
            ps.executeUpdate();

            try (ResultSet generatedKeys = ps.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    idFacturaGenerada = generatedKeys.getInt(1);
                }
            }
        } catch (Exception e) {
            System.out.println("Error al guardar factura: " + e.getMessage());
        }
        return idFacturaGenerada;
    }

    public void guardarDetalle(DetalleFactura detalle) {
        String sql = "INSERT INTO detalle_factura (id_factura, id_producto, cantidad, precio_venta) VALUES (?, ?, ?, ?)";

        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, detalle.getIdFactura());
            ps.setInt(2, detalle.getIdProducto());
            ps.setInt(3, detalle.getCantidad());
            ps.setDouble(4, detalle.getPrecioVenta());
            ps.executeUpdate();

        } catch (Exception e) {
            System.out.println("Error al guardar detalle de factura: " + e.getMessage());
        }
    }

    public List<Factura> listarTodas() {
        List<Factura> facturas = new ArrayList<>();
        String sql = "SELECT f.*, c.dni, c.nombres, c.apellidos, c.direccion FROM facturas f JOIN clientes c ON f.id_cliente = c.id";
        try (Connection con = Conexion.getConexion(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Factura f = new Factura(rs.getInt("id"), rs.getInt("id_cliente"), rs.getString("fecha"), rs.getDouble("total"));
                Cliente c = new Cliente(rs.getInt("id_cliente"), rs.getString("dni"), rs.getString("nombres"), rs.getString("apellidos"), rs.getString("direccion"));
                f.setCliente(c);
                facturas.add(f);
            }
        } catch (Exception e) {
            System.out.println("Error al listar todas las facturas: " + e.getMessage());
        }
        return facturas;
    }

    public List<Factura> listarPorCliente(int idCliente) {
        List<Factura> facturas = new ArrayList<>();
        String sql = "SELECT * FROM facturas WHERE id_cliente = ?";
        try (Connection con = Conexion.getConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idCliente);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    facturas.add(new Factura(rs.getInt("id"), rs.getInt("id_cliente"), rs.getString("fecha"), rs.getDouble("total")));
                }
            }
        } catch (Exception e) {
            System.out.println("Error al listar facturas por cliente: " + e.getMessage());
        }
        return facturas;
    }

    public void eliminarFactura(int idFactura) {
        // La BD está configurada con ON DELETE CASCADE, por lo que al borrar
        // una factura, se borrarán sus detalles automáticamente.
        String sql = "DELETE FROM facturas WHERE id = ?";
        try (Connection con = Conexion.getConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idFactura);
            ps.executeUpdate();
        } catch (Exception e) {
            System.out.println("Error al eliminar factura: " + e.getMessage());
        }
    }

    public void actualizarFactura(Factura factura) {
        String sql = "UPDATE facturas SET id_cliente = ?, fecha = ?, total = ? WHERE id = ?";
        try (Connection con = Conexion.getConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, factura.getIdCliente());
            ps.setString(2, factura.getFecha());
            ps.setDouble(3, factura.getTotal());
            ps.setInt(4, factura.getId());
            ps.executeUpdate();
        } catch (Exception e) {
            System.out.println("Error al actualizar factura: " + e.getMessage());
        }
    }

    public void eliminarDetallesPorFactura(int idFactura) {
        String sql = "DELETE FROM detalle_factura WHERE id_factura = ?";
        try (Connection con = Conexion.getConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idFactura);
            ps.executeUpdate();
        } catch (Exception e) {
            System.out.println("Error al eliminar detalles: " + e.getMessage());
        }
    }

    public Factura buscarFacturaPorId(int idFactura) {
        Factura factura = null;
        String sql = "SELECT * FROM facturas WHERE id = ?";
        try (Connection con = Conexion.getConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idFactura);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    factura = new Factura(rs.getInt("id"), rs.getInt("id_cliente"), rs.getString("fecha"), rs.getDouble("total"));
                }
            }
        } catch (Exception e) {
            System.out.println("Error al buscar factura por ID: " + e.getMessage());
        }
        return factura;
    }

    public List<DetalleFactura> buscarDetallesPorFactura(int idFactura) {
        List<DetalleFactura> detalles = new ArrayList<>();
        String sql = "SELECT df.*, p.nombre, p.stock FROM detalle_factura df JOIN productos p ON df.id_producto = p.id WHERE df.id_factura = ?";
        try (Connection con = Conexion.getConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idFactura);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    DetalleFactura det = new DetalleFactura();
                    det.setId(rs.getInt("id"));
                    det.setIdFactura(rs.getInt("id_factura"));
                    det.setIdProducto(rs.getInt("id_producto"));
                    det.setCantidad(rs.getInt("cantidad"));
                    det.setPrecioVenta(rs.getDouble("precio_venta"));
                    det.setProducto(new Producto(rs.getInt("id_producto"), rs.getString("nombre"), rs.getDouble("precio_venta"), rs.getInt("stock")));
                    detalles.add(det);
                }
            }
        } catch (Exception e) {
            System.out.println("Error al buscar detalles de factura: " + e.getMessage());
        }
        return detalles;
    }
}