<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>proPlanner - ${esNueva ? 'Nueva' : 'Editar'} Tarea</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/styles.css">
</head>
<body>
    <nav class="navbar">
        <div class="nav-brand">
            <a href="${pageContext.request.contextPath}/">proPlanner</a>
        </div>
        <ul class="nav-links">
            <li><a href="${pageContext.request.contextPath}/">Dashboard</a></li>
            <li><a href="${pageContext.request.contextPath}/proyectos">Proyectos</a></li>
            <li>
                <a href="${pageContext.request.contextPath}/tareas/kanban/${proyecto.id}">
                    Kanban
                </a>
            </li>
        </ul>
    </nav>

    <main class="container">
        <header class="page-header">
            <h1>${esNueva ? 'Nueva Tarea' : 'Editar Tarea'}</h1>
            <p class="subtitle">Proyecto: ${proyecto.nombre}</p>
        </header>

        <div class="form-container">
            <form:form action="${pageContext.request.contextPath}/tareas/guardar"
                       method="post" modelAttribute="tarea" class="form">

                <form:hidden path="id"/>
                <input type="hidden" name="proyectoId" value="${proyecto.id}"/>

                <div class="form-group">
                    <label for="nombre">Nombre de la Tarea *</label>
                    <form:input path="nombre" id="nombre" class="form-control"
                                placeholder="Ej: Implementar login de usuarios" required="true"/>
                    <form:errors path="nombre" class="error-message"/>
                </div>

                <div class="form-group">
                    <label for="descripcion">Descripcion</label>
                    <form:textarea path="descripcion" id="descripcion" class="form-control"
                                   rows="3" placeholder="Describe la tarea"/>
                </div>

                <c:if test="${!esNueva}">
                    <div class="form-group">
                        <label for="estado">Estado</label>
                        <form:select path="estado" id="estado" class="form-control">
                            <c:forEach items="${estados}" var="e">
                                <form:option value="${e}" label="${e.descripcion}"/>
                            </c:forEach>
                        </form:select>
                    </div>
                </c:if>

                <fieldset class="form-fieldset">
                    <legend>Fechas Estimadas (para Gantt)</legend>

                    <div class="form-row">
                        <div class="form-group">
                            <label for="fechaInicioEst">Fecha Inicio Estimada</label>
                            <form:input path="fechaInicioEst" id="fechaInicioEst" type="date"
                                        class="form-control"/>
                        </div>

                        <div class="form-group">
                            <label for="fechaFinEst">Fecha Fin Estimada</label>
                            <form:input path="fechaFinEst" id="fechaFinEst" type="date"
                                        class="form-control"/>
                        </div>
                    </div>
                </fieldset>

                <div class="form-actions">
                    <button type="submit" class="btn btn-primary">
                        ${esNueva ? 'Crear Tarea' : 'Guardar Cambios'}
                    </button>
                    <a href="${pageContext.request.contextPath}/tareas/kanban/${proyecto.id}"
                       class="btn btn-secondary">
                        Cancelar
                    </a>
                </div>
            </form:form>
        </div>
    </main>

    <footer class="footer">
        <p>&copy; 2024 proPlanner - Planificador de Proyectos Personal</p>
    </footer>

    <script>
        // Validar que fecha fin >= fecha inicio
        document.getElementById('fechaFinEst').addEventListener('change', function() {
            var inicio = document.getElementById('fechaInicioEst').value;
            var fin = this.value;
            if (inicio && fin && fin < inicio) {
                alert('La fecha de fin debe ser posterior a la fecha de inicio');
                this.value = '';
            }
        });
    </script>
</body>
</html>
