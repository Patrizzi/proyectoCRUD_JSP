package controlador;

import dao.EstudianteDAO;
import modelo.Estudiante;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/EstudianteServlet")
public class EstudianteServlet extends HttpServlet {

    EstudianteDAO dao = new EstudianteDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        String accion = request.getParameter("accion");

        if (accion == null) {
            accion = "listar";
        }

        switch (accion) {
            case "listar":
                request.setAttribute("lista", dao.listar());
                request.getRequestDispatcher("listar.jsp").forward(request, response);
                break;

            case "nuevo":
                request.getRequestDispatcher("agregar.jsp").forward(request, response);
                break;

            case "editar":
                int idEditar = Integer.parseInt(request.getParameter("id"));
                Estudiante estudiante = dao.buscarPorId(idEditar);
                request.setAttribute("estudiante", estudiante);
                request.getRequestDispatcher("editar.jsp").forward(request, response);
                break;

            case "eliminar":
                int idEliminar = Integer.parseInt(request.getParameter("id"));
                dao.eliminar(idEliminar);
                response.sendRedirect("EstudianteServlet?accion=listar");
                break;

            default:
                response.sendRedirect("EstudianteServlet?accion=listar");
                break;
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        String accion = request.getParameter("accion");

        if ("agregar".equals(accion)) {
            String nombre = request.getParameter("nombre");
            String correo = request.getParameter("correo");
            String carrera = request.getParameter("carrera");

            Estudiante e = new Estudiante(nombre, correo, carrera);
            dao.agregar(e);

            response.sendRedirect("EstudianteServlet?accion=listar");
        }

        if ("actualizar".equals(accion)) {
            int id = Integer.parseInt(request.getParameter("id"));
            String nombre = request.getParameter("nombre");
            String correo = request.getParameter("correo");
            String carrera = request.getParameter("carrera");

            Estudiante e = new Estudiante(id, nombre, correo, carrera);
            dao.actualizar(e);

            response.sendRedirect("EstudianteServlet?accion=listar");
        }
    }
}