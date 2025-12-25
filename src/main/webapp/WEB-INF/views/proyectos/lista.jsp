<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>proPlanner - Proyectos</title>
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
            <h1>Proyectos</h1>
            <a href="${pageContext.request.contextPath}/proyectos/nuevo" class="btn btn-primary">
                + Nuevo Proyecto
            </a>
        </header>

        <!-- Mensajes flash -->
        <c:if test="${not empty mensaje}">
            <div class="alert alert-success">${mensaje}</div>
        </c:if>
        <c:if test="${not empty error}">
            <div class="alert alert-error">${error}</div>
        </c:if>

        <!-- Tabla de proyectos -->
        <c:choose>
            <c:when test="${empty proyectos}">
                <div class="empty-state">
                    <p>No hay proyectos todavia.</p>
                    <a href="${pageContext.request.contextPath}/proyectos/nuevo" class="btn btn-primary">
                        Crear tu primer proyecto
                    </a>
                </div>
            </c:when>
            <c:otherwise>
                <div class="table-responsive">
                    <table class="table">
                        <thead>
                            <tr>
                                <th>ID</th>
                                <th>Nombre</th>
                                <th>Descripcion</th>
                                <th>Fecha Inicio</th>
                                <th>Fecha Fin</th>
                                <th>Acciones</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach items="${proyectos}" var="proyecto">
                                <tr>
                                    <td>${proyecto.id}</td>
                                    <td><strong>${proyecto.nombre}</strong></td>
                                    <td>
                                        <c:choose>
                                            <c:when test="${not empty proyecto.descripcion}">
                                                ${proyecto.descripcion}
                                            </c:when>
                                            <c:otherwise>
                                                <span class="text-muted">-</span>
                                            </c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td>
                                        <c:choose>
                                            <c:when test="${not empty proyecto.fechaInicio}">
                                                ${proyecto.fechaInicio}
                                            </c:when>
                                            <c:otherwise>
                                                <span class="text-muted">-</span>
                                            </c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td>
                                        <c:choose>
                                            <c:when test="${not empty proyecto.fechaFin}">
                                                ${proyecto.fechaFin}
                                            </c:when>
                                            <c:otherwise>
                                                <span class="text-muted">-</span>
                                            </c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td class="actions">
                                        <a href="${pageContext.request.contextPath}/tareas/kanban/${proyecto.id}"
                                           class="btn btn-secondary btn-sm" title="Ver Kanban">Kanban</a>
                                        <a href="${pageContext.request.contextPath}/tareas/gantt/${proyecto.id}"
                                           class="btn btn-secondary btn-sm" title="Ver Gantt">Gantt</a>
                                        <a href="${pageContext.request.contextPath}/proyectos/editar/${proyecto.id}"
                                           class="btn btn-warning btn-sm" title="Editar">Editar</a>
                                        <a href="${pageContext.request.contextPath}/proyectos/eliminar/${proyecto.id}"
                                           class="btn btn-danger btn-sm"
                                           onclick="return confirm('¿Estas seguro de eliminar este proyecto?')"
                                           title="Eliminar">Eliminar</a>
                                    </td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </div>
            </c:otherwise>
        </c:choose>
    </main>

    <footer class="footer">
        <p>&copy; 2024 proPlanner - Planificador de Proyectos Personal</p>
    </footer>
</body>
</html>
