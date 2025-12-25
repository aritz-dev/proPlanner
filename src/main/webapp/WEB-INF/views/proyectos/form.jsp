<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>proPlanner - ${esNuevo ? 'Nuevo' : 'Editar'} Proyecto</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/styles.css">
</head>
<body>
    <nav class="navbar">
        <div class="nav-brand">
            <a href="${pageContext.request.contextPath}/">proPlanner</a>
        </div>
        <ul class="nav-links">
            <li><a href="${pageContext.request.contextPath}/">Dashboard</a></li>
            <li><a href="${pageContext.request.contextPath}/proyectos" class="active">Proyectos</a></li>
        </ul>
    </nav>

    <main class="container">
        <header class="page-header">
            <h1>${esNuevo ? 'Nuevo Proyecto' : 'Editar Proyecto'}</h1>
        </header>

        <div class="form-container">
            <form:form action="${pageContext.request.contextPath}/proyectos/guardar"
                       method="post" modelAttribute="proyecto" class="form">

                <form:hidden path="id"/>

                <div class="form-group">
                    <label for="nombre">Nombre del Proyecto *</label>
                    <form:input path="nombre" id="nombre" class="form-control"
                                placeholder="Ej: Proyecto Web 2024" required="true"/>
                    <form:errors path="nombre" class="error-message"/>
                </div>

                <div class="form-group">
                    <label for="descripcion">Descripcion</label>
                    <form:textarea path="descripcion" id="descripcion" class="form-control"
                                   rows="4" placeholder="Describe brevemente el proyecto"/>
                </div>

                <div class="form-row">
                    <div class="form-group">
                        <label for="fechaInicio">Fecha de Inicio</label>
                        <form:input path="fechaInicio" id="fechaInicio" type="date"
                                    class="form-control"/>
                    </div>

                    <div class="form-group">
                        <label for="fechaFin">Fecha de Fin</label>
                        <form:input path="fechaFin" id="fechaFin" type="date"
                                    class="form-control"/>
                    </div>
                </div>

                <div class="form-actions">
                    <button type="submit" class="btn btn-primary">
                        ${esNuevo ? 'Crear Proyecto' : 'Guardar Cambios'}
                    </button>
                    <a href="${pageContext.request.contextPath}/proyectos" class="btn btn-secondary">
                        Cancelar
                    </a>
                </div>
            </form:form>
        </div>
    </main>

    <footer class="footer">
        <p>&copy; 2024 proPlanner - Planificador de Proyectos Personal</p>
    </footer>
</body>
</html>
