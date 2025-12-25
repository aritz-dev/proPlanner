/**
 * proPlanner - Kanban Board con jQuery UI
 *
 * Implementa drag & drop para mover tareas entre columnas.
 * Al mover una tarea:
 * - A DOING: Se registra fecha_inicio_real
 * - A DONE: Se registra fecha_fin_real
 */

$(document).ready(function() {
    'use strict';

    // Configuracion - URL base de la API (siempre desde la raiz)
    const API_BASE = '/api/tareas';

    /**
     * Inicializa el Kanban Board con drag & drop.
     */
    function initKanban() {
        // Hacer las tarjetas arrastrables
        $('.kanban-card').draggable({
            revert: 'invalid',
            helper: 'clone',
            cursor: 'grabbing',
            opacity: 0.7,
            zIndex: 1000,
            start: function(event, ui) {
                $(this).addClass('dragging');
                ui.helper.css('transform', 'rotate(3deg)');
            },
            stop: function(event, ui) {
                $(this).removeClass('dragging');
            }
        });

        // Hacer las columnas receptoras (droppable)
        $('.kanban-column-body').droppable({
            accept: '.kanban-card',
            hoverClass: 'column-hover',
            drop: function(event, ui) {
                handleDrop(ui.draggable, $(this));
            }
        });

        // Tambien hacer sortable dentro de cada columna
        $('.kanban-column-body').sortable({
            connectWith: '.kanban-column-body',
            placeholder: 'kanban-card-placeholder',
            cursor: 'grabbing',
            opacity: 0.7,
            receive: function(event, ui) {
                const card = ui.item;
                const newColumn = $(this);
                const newEstado = newColumn.closest('.kanban-column').data('estado');

                // Cambiar estado via API
                cambiarEstado(card.data('id'), newEstado, function(success) {
                    if (success) {
                        updateCardAppearance(card, newEstado);
                        updateColumnCounts();
                    } else {
                        // Revertir si hay error
                        $(ui.sender).sortable('cancel');
                    }
                });
            },
            update: function(event, ui) {
                // Actualizar orden de las tareas
                if (ui.sender === null) {
                    const column = $(this);
                    const tareasIds = column.find('.kanban-card').map(function() {
                        return $(this).data('id');
                    }).get();

                    reordenarTareas(tareasIds);
                }
            }
        }).disableSelection();
    }

    /**
     * Maneja el drop de una tarjeta en una columna.
     */
    function handleDrop(card, targetColumn) {
        const cardId = card.data('id');
        const newEstado = targetColumn.closest('.kanban-column').data('estado');
        const currentEstado = card.closest('.kanban-column').data('estado');

        if (newEstado === currentEstado) return;

        cambiarEstado(cardId, newEstado, function(success) {
            if (success) {
                // Mover la tarjeta a la nueva columna
                card.detach().appendTo(targetColumn);
                updateCardAppearance(card, newEstado);
                updateColumnCounts();
            }
        });
    }

    /**
     * Cambia el estado de una tarea via API REST.
     */
    function cambiarEstado(tareaId, nuevoEstado, callback) {
        $.ajax({
            url: API_BASE + '/' + tareaId + '/estado',
            method: 'PUT',
            contentType: 'application/json',
            data: JSON.stringify({ estado: nuevoEstado }),
            success: function(response) {
                console.log('Estado cambiado:', response);
                showNotification('Tarea movida a ' + getEstadoLabel(nuevoEstado), 'success');
                callback(true);
            },
            error: function(xhr, status, error) {
                console.error('Error al cambiar estado:', error);
                showNotification('Error al mover la tarea', 'error');
                callback(false);
            }
        });
    }

    /**
     * Reordena las tareas en una columna.
     */
    function reordenarTareas(tareasIds) {
        $.ajax({
            url: API_BASE + '/reordenar',
            method: 'PUT',
            contentType: 'application/json',
            data: JSON.stringify(tareasIds),
            success: function() {
                console.log('Tareas reordenadas');
            },
            error: function(xhr, status, error) {
                console.error('Error al reordenar:', error);
            }
        });
    }

    /**
     * Actualiza la apariencia de una tarjeta segun su nuevo estado.
     */
    function updateCardAppearance(card, estado) {
        // Quitar clases de estado anteriores
        card.removeClass('doing done on-time delayed');

        // Agregar clase del nuevo estado
        switch (estado) {
            case 'TODO':
                card.css('border-left-color', '#94a3b8');
                break;
            case 'DOING':
                card.addClass('doing');
                card.css('border-left-color', '#3b82f6');
                // Actualizar texto de fecha inicio
                const now = new Date();
                const dateStr = formatDateTime(now);
                let footer = card.find('.card-date');
                if (footer.length === 0) {
                    card.find('.card-footer').prepend('<span class="card-date started">Iniciado: ' + dateStr + '</span>');
                } else {
                    footer.addClass('started').text('Iniciado: ' + dateStr);
                }
                break;
            case 'DONE':
                card.addClass('done');
                // Actualizar fecha completado
                const nowDone = new Date();
                const dateStrDone = formatDateTime(nowDone);
                let footerDone = card.find('.card-date');
                if (footerDone.length === 0) {
                    card.find('.card-footer').prepend('<span class="card-date completed">Completado: ' + dateStrDone + '</span>');
                } else {
                    footerDone.removeClass('started').addClass('completed').text('Completado: ' + dateStrDone);
                }
                break;
        }
    }

    /**
     * Actualiza los contadores de tareas en cada columna.
     */
    function updateColumnCounts() {
        $('.kanban-column').each(function() {
            const column = $(this);
            const count = column.find('.kanban-card').length;
            column.find('.task-count').text(count);
        });
    }

    /**
     * Muestra una notificacion temporal.
     */
    function showNotification(message, type) {
        // Eliminar notificaciones anteriores
        $('.kanban-notification').remove();

        const notification = $('<div class="kanban-notification ' + type + '">' + message + '</div>');
        $('body').append(notification);

        // Estilos inline para la notificacion
        notification.css({
            position: 'fixed',
            top: '80px',
            right: '20px',
            padding: '12px 24px',
            borderRadius: '8px',
            color: 'white',
            fontWeight: '500',
            zIndex: '9999',
            boxShadow: '0 4px 6px rgba(0, 0, 0, 0.1)',
            animation: 'slideIn 0.3s ease'
        });

        if (type === 'success') {
            notification.css('backgroundColor', '#22c55e');
        } else if (type === 'error') {
            notification.css('backgroundColor', '#ef4444');
        }

        // Agregar keyframes de animacion
        if (!$('#kanban-animations').length) {
            $('head').append(`
                <style id="kanban-animations">
                    @keyframes slideIn {
                        from { transform: translateX(100%); opacity: 0; }
                        to { transform: translateX(0); opacity: 1; }
                    }
                    @keyframes slideOut {
                        from { transform: translateX(0); opacity: 1; }
                        to { transform: translateX(100%); opacity: 0; }
                    }
                    .column-hover {
                        background-color: #e0f2fe !important;
                    }
                    .kanban-card-placeholder {
                        background-color: #e2e8f0;
                        border: 2px dashed #94a3b8;
                        border-radius: 8px;
                        height: 80px;
                        margin-bottom: 0.75rem;
                    }
                    .kanban-card.dragging {
                        opacity: 0.5;
                    }
                </style>
            `);
        }

        // Ocultar despues de 3 segundos
        setTimeout(function() {
            notification.css('animation', 'slideOut 0.3s ease');
            setTimeout(function() {
                notification.remove();
            }, 300);
        }, 3000);
    }

    /**
     * Obtiene la etiqueta legible de un estado.
     */
    function getEstadoLabel(estado) {
        const labels = {
            'TODO': 'Por Hacer',
            'DOING': 'En Progreso',
            'DONE': 'Completada'
        };
        return labels[estado] || estado;
    }

    /**
     * Formatea fecha y hora.
     */
    function formatDateTime(date) {
        const day = String(date.getDate()).padStart(2, '0');
        const month = String(date.getMonth() + 1).padStart(2, '0');
        const hours = String(date.getHours()).padStart(2, '0');
        const minutes = String(date.getMinutes()).padStart(2, '0');
        return day + '/' + month + ' ' + hours + ':' + minutes;
    }

    // Inicializar
    initKanban();

    // Ocultar alertas despues de 5 segundos
    setTimeout(function() {
        $('.alert').fadeOut(500);
    }, 5000);

});
