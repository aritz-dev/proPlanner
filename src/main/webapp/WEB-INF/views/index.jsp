<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>proPlanner - Dashboard</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/styles.css">
</head>
<body>
    <nav class="navbar">
        <div class="nav-brand">
            <a href="${pageContext.request.contextPath}/">proPlanner</a>
        </div>
        <ul class="nav-links">
            <li><a href="${pageContext.request.contextPath}/" class="active">Dashboard</a></li>
            <li><a href="${pageContext.request.contextPath}/proyectos">Proyectos</a></li>
        </ul>
    </nav>

    <main class="container">
        <header class="page-header">
            <h1>Dashboard</h1>
            <p class="subtitle">Resumen general de tus proyectos y tareas</p>
        </header>

        <!-- Tarjetas de estadisticas -->
        <section class="stats-grid">
            <div class="stat-card">
                <div class="stat-icon projects-icon">P</div>
                <div class="stat-info">
                    <span class="stat-value">${totalProyectos}</span>
                    <span class="stat-label">Proyectos</span>
                </div>
            </div>

            <div class="stat-card">
                <div class="stat-icon todo-icon">T</div>
                <div class="stat-info">
                    <span class="stat-value">${tareasTodo}</span>
                    <span class="stat-label">Por Hacer</span>
                </div>
            </div>

            <div class="stat-card">
                <div class="stat-icon doing-icon">D</div>
                <div class="stat-info">
                    <span class="stat-value">${tareasDoing}</span>
                    <span class="stat-label">En Progreso</span>
                </div>
            </div>

            <div class="stat-card">
                <div class="stat-icon done-icon">C</div>
                <div class="stat-info">
                    <span class="stat-value">${tareasDone}</span>
                    <span class="stat-label">Completadas</span>
                </div>
            </div>
        </section>

        <!-- Lista de proyectos recientes -->
        <section class="section">
            <div class="section-header">
                <h2>Proyectos Recientes</h2>
                <a href="${pageContext.request.contextPath}/proyectos/nuevo" class="btn btn-primary">
                    + Nuevo Proyecto
                </a>
            </div>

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
                    <div class="projects-grid">
                        <c:forEach items="${proyectos}" var="proyecto" end="5">
                            <div class="project-card">
                                <h3 class="project-title">${proyecto.nombre}</h3>
                                <p class="project-description">
                                    <c:choose>
                                        <c:when test="${not empty proyecto.descripcion}">
                                            ${proyecto.descripcion}
                                        </c:when>
                                        <c:otherwise>
                                            Sin descripcion
                                        </c:otherwise>
                                    </c:choose>
                                </p>
                                <div class="project-dates">
                                    <c:if test="${not empty proyecto.fechaInicio}">
                                        <span>Inicio: ${proyecto.fechaInicio}</span>
                                    </c:if>
                                    <c:if test="${not empty proyecto.fechaFin}">
                                        <span>Fin: ${proyecto.fechaFin}</span>
                                    </c:if>
                                </div>
                                <div class="project-actions">
                                    <a href="${pageContext.request.contextPath}/tareas/kanban/${proyecto.id}"
                                       class="btn btn-secondary btn-sm">Kanban</a>
                                    <a href="${pageContext.request.contextPath}/tareas/gantt/${proyecto.id}"
                                       class="btn btn-secondary btn-sm">Gantt</a>
                                </div>
                            </div>
                        </c:forEach>
                    </div>
                </c:otherwise>
            </c:choose>
        </section>

    </main>

    <footer class="footer">
        <p>&copy; 2024 proPlanner - Planificador de Proyectos Personal</p>
    </footer>
</body>
</html>
