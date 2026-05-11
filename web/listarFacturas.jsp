<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html>
    <head>
        <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
        <title>Mantenimiento de Facturas</title>
        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
    </head>
    <body>
        <div class="container mt-4">
            <h2 class="mb-4">Mantenimiento General de Facturas</h2>
            
            <a href="FacturaServlet?accion=nuevo" class="btn btn-success mb-3">Agregar Nueva Factura</a>
            <a href="index.jsp" class="btn btn-secondary mb-3 ms-2">Volver al Inicio</a>
            
            <div class="table-responsive">
                <table class="table table-bordered table-striped table-hover">
                    <thead class="table-dark">
                        <tr>
                            <th>ID Factura</th>
                            <th>ID Cliente</th>
                            <th>DNI Cliente</th>
                            <th>Nombre del Cliente</th>
                            <th>Fecha</th>
                            <th>Total a Pagar</th>
                            <th>Acciones</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="factura" items="${listaFacturas}">
                            <tr>
                                <td>${factura.id}</td>
                                <td>${factura.idCliente}</td>
                                <td>${factura.cliente.dni}</td>
                                <td>${factura.cliente.nombres} ${factura.cliente.apellidos}</td>
                                <td>${factura.fecha}</td>
                                <td>S/ ${factura.total}</td>
                                <td>
                                    <a href="FacturaServlet?accion=editar&idFactura=${factura.id}" class="btn btn-warning btn-sm">Editar</a>
                                    <a href="FacturaServlet?accion=eliminar&idFactura=${factura.id}" class="btn btn-danger btn-sm" onclick="confirmarEnlace(event, this.href, '¿Eliminar factura?', '¡No podrás revertir esto!')">Eliminar</a>
                                </td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </div>
        </div>
        <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/js/bootstrap.bundle.min.js"></script>
        <script src="https://cdn.jsdelivr.net/npm/sweetalert2@11"></script>
        <script>
            function confirmarEnlace(event, url, titulo, texto) {
                event.preventDefault();
                Swal.fire({
                    title: titulo,
                    text: texto,
                    icon: 'warning',
                    showCancelButton: true,
                    confirmButtonColor: '#d33',
                    cancelButtonColor: '#3085d6',
                    confirmButtonText: 'Sí, continuar',
                    cancelButtonText: 'Cancelar'
                }).then((result) => {
                    if (result.isConfirmed) {
                        window.location.href = url;
                    }
                });
            }
        </script>
    </body>
</html>