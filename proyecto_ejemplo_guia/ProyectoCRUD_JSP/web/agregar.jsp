<%@page contentType="text/html" pageEncoding="UTF-8"%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Agregar estudiante</title>
</head>
<body>

    <h1>Agregar estudiante</h1>

    <form action="EstudianteServlet" method="post">
        <input type="hidden" name="accion" value="agregar">

        <label>Nombre:</label><br>
        <input type="text" name="nombre" required>
        <br><br>

        <label>Correo:</label><br>
        <input type="email" name="correo" required>
        <br><br>

        <label>Carrera:</label><br>
        <input type="text" name="carrera" required>
        <br><br>

        <button type="submit">Guardar</button>
        <a href="EstudianteServlet?accion=listar">Cancelar</a>
    </form>

</body>
</html>