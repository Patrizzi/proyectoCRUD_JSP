<%@page import="modelo.Estudiante"%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>

<%
    Estudiante e = (Estudiante) request.getAttribute("estudiante");
%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Editar estudiante</title>
</head>
<body>

    <h1>Editar estudiante</h1>

    <form action="EstudianteServlet" method="post">
        <input type="hidden" name="accion" value="actualizar">
        <input type="hidden" name="id" value="<%= e.getId() %>">

        <label>Nombre:</label><br>
        <input type="text" name="nombre" value="<%= e.getNombre() %>" required>
        <br><br>

        <label>Correo:</label><br>
        <input type="email" name="correo" value="<%= e.getCorreo() %>" required>
        <br><br>

        <label>Carrera:</label><br>
        <input type="text" name="carrera" value="<%= e.getCarrera() %>" required>
        <br><br>

        <button type="submit">Actualizar</button>
        <a href="EstudianteServlet?accion=listar">Cancelar</a>
    </form>

</body>
</html>