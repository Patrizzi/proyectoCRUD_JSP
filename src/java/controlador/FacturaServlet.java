package controlador;

import dao.ClienteDAO;
import dao.FacturaDAO;
import dao.ProductoDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import modelo.Cliente;
import modelo.DetalleFactura;
import modelo.Factura;
import modelo.Producto;

@WebServlet(name = "FacturaServlet", urlPatterns = { "/FacturaServlet" })
public class FacturaServlet extends HttpServlet {

    ClienteDAO clienteDAO = new ClienteDAO();
    ProductoDAO productoDAO = new ProductoDAO();
    FacturaDAO facturaDAO = new FacturaDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String accion = request.getParameter("accion");
        if (accion == null) {
            accion = "listar";
        }

        HttpSession session = request.getSession();

        switch (accion) {
            case "listar":
                request.setAttribute("listaFacturas", facturaDAO.listarTodas());
                request.getRequestDispatcher("listarFacturas.jsp").forward(request, response);
                break;

            case "nuevo":
                limpiarSesionFactura(session);
                session.setAttribute("accionFactura", "guardarNueva");
                response.sendRedirect("formularioFactura.jsp");
                break;

            case "editar":
                limpiarSesionFactura(session);
                int idFacturaEditar = Integer.parseInt(request.getParameter("idFactura"));
                Factura factura = facturaDAO.buscarFacturaPorId(idFacturaEditar);
                List<DetalleFactura> detalles = facturaDAO.buscarDetallesPorFactura(idFacturaEditar);

                session.setAttribute("cliente", clienteDAO.buscarPorId(factura.getIdCliente()));
                session.setAttribute("listaDetalle", detalles);
                session.setAttribute("totalPagar", factura.getTotal());
                session.setAttribute("idFactura", idFacturaEditar);
                session.setAttribute("accionFactura", "actualizar");

                response.sendRedirect("formularioFactura.jsp");
                break;

            case "eliminar":
                int idFacturaEliminar = Integer.parseInt(request.getParameter("idFactura"));
                facturaDAO.eliminarFactura(idFacturaEliminar);
                response.sendRedirect("FacturaServlet?accion=listar");
                break;

            case "cancelar":
                limpiarSesionFactura(session);
                response.sendRedirect("FacturaServlet?accion=listar");
                break;

            default:
                response.sendRedirect("FacturaServlet?accion=listar");
                break;
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String accion = request.getParameter("accion");
        if (accion == null) {
            response.sendRedirect("FacturaServlet?accion=listar");
            return;
        }

        int indexQuitar = -1;
        if (accion.startsWith("QuitarProducto_")) {
            indexQuitar = Integer.parseInt(accion.split("_")[1]);
            accion = "QuitarProducto";
        }

        HttpSession session = request.getSession();

        // Guardar estado del cliente en sesión
        String dni = request.getParameter("dni");
        if (dni != null && !dni.isEmpty()) {
            Cliente c = (Cliente) session.getAttribute("cliente");
            if (c == null)
                c = new Cliente();
            c.setDni(dni);
            c.setNombres(request.getParameter("nombres"));
            c.setApellidos(request.getParameter("apellidos"));
            c.setDireccion(request.getParameter("direccion"));
            session.setAttribute("cliente", c);
        }

        switch (accion) {
            case "BuscarProducto":
                try {
                    int idProducto = Integer.parseInt(request.getParameter("idproducto"));
                    Producto producto = productoDAO.buscarPorId(idProducto);
                    session.setAttribute("producto", producto);
                } catch (NumberFormatException e) {
                    session.setAttribute("mensajeError", "Debe ingresar un ID válido.");
                }
                response.sendRedirect("formularioFactura.jsp");
                break;

            case "AgregarProducto":
                List<DetalleFactura> lista = (List<DetalleFactura>) session.getAttribute("listaDetalle");
                if (lista == null)
                    lista = new ArrayList<>();

                double totalPagar = session.getAttribute("totalPagar") != null
                        ? (double) session.getAttribute("totalPagar")
                        : 0.0;

                try {
                    int idProd = Integer.parseInt(request.getParameter("idproducto"));
                    int cantidad = Integer.parseInt(request.getParameter("cantidad"));
                    Producto prodAgregado = productoDAO.buscarPorId(idProd);

                    if (prodAgregado != null && prodAgregado.getStock() >= cantidad) {
                        DetalleFactura detalle = new DetalleFactura();
                        detalle.setIdProducto(prodAgregado.getId());
                        detalle.setProducto(prodAgregado);
                        detalle.setCantidad(cantidad);
                        detalle.setPrecioVenta(prodAgregado.getPrecio());

                        lista.add(detalle);
                        totalPagar += (cantidad * prodAgregado.getPrecio());

                        session.setAttribute("listaDetalle", lista);
                        session.setAttribute("totalPagar", totalPagar);
                    } else {
                        session.setAttribute("mensajeError", "Stock insuficiente o producto no encontrado.");
                    }
                } catch (NumberFormatException e) {
                    session.setAttribute("mensajeError", "Debe completar los campos del producto.");
                }
                response.sendRedirect("formularioFactura.jsp");
                break;

            case "QuitarProducto":
                List<DetalleFactura> listaActual = (List<DetalleFactura>) session.getAttribute("listaDetalle");
                double totalActual = session.getAttribute("totalPagar") != null
                        ? (double) session.getAttribute("totalPagar")
                        : 0.0;
                int index = indexQuitar;

                if (listaActual != null && index >= 0 && index < listaActual.size()) {
                    DetalleFactura itemEliminado = listaActual.remove(index);
                    totalActual -= (itemEliminado.getCantidad() * itemEliminado.getPrecioVenta());

                    session.setAttribute("listaDetalle", listaActual);
                    session.setAttribute("totalPagar", totalActual);
                }
                response.sendRedirect("formularioFactura.jsp");
                break;

            case "guardarNueva":
                guardarFactura(request, response);
                break;

            case "actualizar":
                actualizarFactura(request, response);
                break;
        }
    }

    private void guardarFactura(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession();
        Cliente cli = (Cliente) session.getAttribute("cliente");
        List<DetalleFactura> detalles = (List<DetalleFactura>) session.getAttribute("listaDetalle");
        double total = session.getAttribute("totalPagar") != null ? (double) session.getAttribute("totalPagar") : 0.0;

        if (cli != null && detalles != null && !detalles.isEmpty()) {
            int idCliente = clienteDAO.guardarOActualizarCliente(cli);

            Factura factura = new Factura();
            factura.setIdCliente(idCliente);
            factura.setFecha(LocalDate.now().toString());
            factura.setTotal(total);
            int idFacturaGenerada = facturaDAO.guardarFactura(factura);

            for (DetalleFactura det : detalles) {
                det.setIdFactura(idFacturaGenerada);
                facturaDAO.guardarDetalle(det);
                productoDAO.actualizarStock(det.getIdProducto(), det.getCantidad());
            }

            limpiarSesionFactura(session);
            response.sendRedirect("FacturaServlet?accion=listar");
        } else {
            session.setAttribute("mensajeError", "Faltan datos para generar la venta.");
            response.sendRedirect("formularioFactura.jsp");
        }
    }

    private void actualizarFactura(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession();
        Cliente cli = (Cliente) session.getAttribute("cliente");
        List<DetalleFactura> detalles = (List<DetalleFactura>) session.getAttribute("listaDetalle");
        double total = session.getAttribute("totalPagar") != null ? (double) session.getAttribute("totalPagar") : 0.0;
        int idFactura = session.getAttribute("idFactura") != null ? (int) session.getAttribute("idFactura") : 0;

        if (cli != null && detalles != null && !detalles.isEmpty() && idFactura > 0) {
            int idCliente = clienteDAO.guardarOActualizarCliente(cli);

            Factura factura = new Factura();
            factura.setId(idFactura);
            factura.setIdCliente(idCliente);
            factura.setFecha(LocalDate.now().toString());
            factura.setTotal(total);

            facturaDAO.actualizarFactura(factura);
            facturaDAO.eliminarDetallesPorFactura(idFactura);

            for (DetalleFactura det : detalles) {
                det.setIdFactura(idFactura);
                facturaDAO.guardarDetalle(det);
            }

            limpiarSesionFactura(session);
            response.sendRedirect("FacturaServlet?accion=listar");
        } else {
            session.setAttribute("mensajeError", "Faltan datos para actualizar la factura.");
            response.sendRedirect("formularioFactura.jsp");
        }
    }

    private void limpiarSesionFactura(HttpSession session) {
        session.removeAttribute("cliente");
        session.removeAttribute("producto");
        session.removeAttribute("listaDetalle");
        session.removeAttribute("totalPagar");
        session.removeAttribute("idFactura");
        session.removeAttribute("accionFactura");
        session.removeAttribute("mensajeError");
    }

    @Override
    public String getServletInfo() {
        return "Servlet para gestionar el CRUD de facturas estructurado de forma limpia";
    }
}