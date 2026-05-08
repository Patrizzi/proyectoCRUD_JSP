<%@page import="java.util.List"%>
<%@page import="modelo.Estudiante"%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>

<%
    List<Estudiante> lista = (List<Estudiante>) request.getAttribute("lista");
%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Lista de estudiantes</title>
</head>
<body>

    <h1>Lista de estudiantes</h1>

    <a href="EstudianteServlet?accion=nuevo">Agregar nuevo estudiante</a>
    <br><br>

    <table border="1" cellpadding="8">
        <tr>
            <th>ID</th>
            <th>Nombre</th>
            <th>Correo</th>
            <th>Carrera</th>
            <th>Acciones</th>
        </tr>

        <%
            if (lista != null) {
                for (Estudiante e : lista) {
        %>

        <tr>
            <td><%= e.getId() %></td>
            <td><%= e.getNombre() %></td>
            <td><%= e.getCorreo() %></td>
            <td><%= e.getCarrera() %></td>
            <td>
                <a href="EstudianteServlet?accion=editar&id=<%= e.getId() %>">Editar</a>
                |
                <a href="EstudianteServlet?accion=eliminar&id=<%= e.getId() %>"
                   onclick="return confirm('¿Está seguro de eliminar este estudiante?')">
                   Eliminar
                </a>
            </td>
        </tr>

        <%
                }
            }
        %>

    </table>

</body>
</html>