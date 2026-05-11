<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html>
    <head>
        <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
        <title>Formulario de Factura</title>
        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
    </head>
    <body>
        <div class="container mt-4">
            <h1 class="mb-4 text-center">Formulario de Factura</h1>

            <c:if test="${not empty sessionScope.mensajeError}">
                <script>
                    document.addEventListener("DOMContentLoaded", function() {
                        Swal.fire({
                            icon: 'error',
                            title: 'Error',
                            text: '${mensajeError}',
                            confirmButtonText: 'Aceptar'
                        });
                    });
                </script>
                <c:remove var="mensajeError" scope="session"/>
            </c:if>

            <form action="FacturaServlet" method="POST">
                <div class="row">
                    <!-- Columna Izquierda: Cliente y Producto -->
                    <div class="col-md-5">
                        
                        <!-- Tarjeta Cliente -->
                        <div class="card mb-4 shadow-sm">
                            <div class="card-header bg-primary text-white">
                                <h5 class="card-title mb-0">Datos del Cliente</h5>
                            </div>
                            <div class="card-body">
                                <div class="row g-2">
                                    <div class="col-sm-4">
                                        <label class="form-label fw-bold">DNI:</label>
                                        <input type="text" name="dni" value="${sessionScope.cliente.dni}" class="form-control" required maxlength="8">
                                    </div>
                                    <div class="col-sm-8">
                                        <label class="form-label fw-bold">Nombres:</label>
                                        <input type="text" name="nombres" value="${sessionScope.cliente.nombres}" class="form-control" required>
                                    </div>
                                    <div class="col-sm-6 mt-2">
                                        <label class="form-label fw-bold">Apellidos:</label>
                                        <input type="text" name="apellidos" value="${sessionScope.cliente.apellidos}" class="form-control" required>
                                    </div>
                                    <div class="col-sm-6 mt-2">
                                        <label class="form-label fw-bold">Dirección:</label>
                                        <input type="text" name="direccion" value="${sessionScope.cliente.direccion}" class="form-control" required>
                                    </div>
                                </div>
                            </div>
                        </div>
                        
                        <!-- Tarjeta Producto -->
                        <div class="card mb-4 shadow-sm">
                            <div class="card-header bg-success text-white">
                                <h5 class="card-title mb-0">Datos del Producto</h5>
                            </div>
                            <div class="card-body">
                                <div class="d-flex gap-2 align-items-end mb-3">
                                    <div class="flex-grow-1">
                                        <label class="form-label fw-bold">ID Producto:</label>
                                        <input type="text" name="idproducto" value="${sessionScope.producto.id}" class="form-control">
                                    </div>
                                    <button type="submit" name="accion" value="BuscarProducto" class="btn btn-success" formnovalidate>Buscar</button>
                                </div>
                                
                                <div class="row g-2 mb-3">
                                    <div class="col-12">
                                        <label class="form-label fw-bold">Producto:</label>
                                        <input type="text" value="${sessionScope.producto.nombre}" class="form-control" readonly>
                                    </div>
                                    <div class="col-4">
                                        <label class="form-label fw-bold">Precio:</label>
                                        <input type="text" value="${sessionScope.producto.precio}" class="form-control" readonly>
                                    </div>
                                    <div class="col-4">
                                        <label class="form-label fw-bold">Stock:</label>
                                        <input type="text" value="${sessionScope.producto.stock}" class="form-control" readonly>
                                    </div>
                                    <div class="col-4">
                                        <label class="form-label fw-bold">Cantidad:</label>
                                        <input type="number" name="cantidad" value="1" min="1" class="form-control">
                                    </div>
                                </div>
                                <div class="d-grid">
                                    <button type="submit" name="accion" value="AgregarProducto" class="btn btn-outline-success" formnovalidate>Agregar a la Factura</button>
                                </div>
                            </div>
                        </div>
                    </div>

                    <!-- Columna Derecha: Detalle de Factura -->
                    <div class="col-md-7">
                        <div class="card shadow-sm">
                            <div class="card-header bg-dark text-white">
                                <h5 class="card-title mb-0">Detalle de la Factura</h5>
                            </div>
                            <div class="card-body">
                                <div class="table-responsive">
                                    <table class="table table-bordered table-striped align-middle">
                                        <thead class="table-light">
                                            <tr>
                                                <th>Nro</th>
                                                <th>Producto</th>
                                                <th>Cant.</th>
                                                <th>P. Unit.</th>
                                                <th>Subtotal</th>
                                                <th>Acción</th>
                                            </tr>
                                        </thead>
                                        <tbody>
                                            <c:forEach var="item" items="${sessionScope.listaDetalle}" varStatus="loop">
                                                <tr>
                                                    <td>${loop.count}</td>
                                                    <td>${item.producto.nombre}</td>
                                                    <td>${item.cantidad}</td>
                                                    <td>${item.precioVenta}</td>
                                                    <td>${item.cantidad * item.precioVenta}</td>
                                                    <td>
                                                        <button type="button" name="accion" value="QuitarProducto_${loop.index}" class="btn btn-danger btn-sm" onclick="confirmarAccionFormulario(this, '¿Quitar producto?', 'El producto será removido de la factura.', false)">Quitar</button>
                                                    </td>
                                                </tr>
                                            </c:forEach>
                                        </tbody>
                                    </table>
                                </div>
                                
                                <div class="d-flex flex-column align-items-end mt-3">
                                    <h3 class="text-primary mb-3">Total a Pagar: S/ ${sessionScope.totalPagar}</h3>
                                    <div class="d-flex gap-2">
                                        <a href="FacturaServlet?accion=cancelar" class="btn btn-secondary" onclick="confirmarEnlace(event, this.href, '¿Cancelar factura?', 'Se perderán todos los datos no guardados.')">Cancelar</a>
                                        <button type="button" name="accion" value="${sessionScope.accionFactura}" class="btn btn-primary btn-lg shadow" onclick="confirmarAccionFormulario(this, '¿Guardar factura?', '¿Estás seguro de que deseas guardar esta factura?', true)">Guardar Factura</button>
                                    </div>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>
            </form>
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
                    confirmButtonColor: '#3085d6',
                    cancelButtonColor: '#d33',
                    confirmButtonText: 'Sí, continuar',
                    cancelButtonText: 'Cancelar'
                }).then((result) => {
                    if (result.isConfirmed) {
                        window.location.href = url;
                    }
                });
            }

            function confirmarAccionFormulario(boton, titulo, texto, requiereValidacion) {
                let form = boton.closest('form');
                
                if (requiereValidacion && !form.checkValidity()) {
                    form.reportValidity();
                    return;
                }

                Swal.fire({
                    title: titulo,
                    text: texto,
                    icon: 'warning',
                    showCancelButton: true,
                    confirmButtonColor: '#3085d6',
                    cancelButtonColor: '#d33',
                    confirmButtonText: 'Sí, continuar',
                    cancelButtonText: 'Cancelar'
                }).then((result) => {
                    if (result.isConfirmed) {
                        let inputHidden = document.createElement('input');
                        inputHidden.type = 'hidden';
                        inputHidden.name = boton.name;
                        inputHidden.value = boton.value;
                        form.appendChild(inputHidden);
                        form.submit();
                    }
                });
            }
        </script>
    </body>
</html>