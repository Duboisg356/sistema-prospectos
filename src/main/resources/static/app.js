// Variable global para la URL de la API
const API_URL = 'http://localhost:8080';

// Variable para guardar el ID del prospecto que se está evaluando
let currentProspectoId = null;

// --- INICIALIZACIÓN ---
// Se ejecuta cuando el DOM está completamente cargado
document.addEventListener('DOMContentLoaded', () => {

    // Vistas (secciones)
    const listadoView = document.getElementById('listado-view');
    const capturaView = document.getElementById('captura-view');
    const evaluacionView = document.getElementById('evaluacion-view');

    // --- Navegación ---
    const btnIrCaptura = document.getElementById('btn-ir-captura');
    const btnSalirCaptura = document.getElementById('btn-salir-captura');
    const btnRegresarListado = document.getElementById('btn-regresar-listado');

    // --- Formulario Captura ---
    const formCaptura = document.getElementById('form-captura');
    const btnAddDocumento = document.getElementById('btn-add-documento');

    // --- Panel Evaluación ---
    const btnAutorizar = document.getElementById('btn-autorizar');
    const btnRechazar = document.getElementById('btn-rechazar');

    // Función para cambiar de vista
    function showView(viewId) {
        document.querySelectorAll('.view').forEach(view => {
            view.classList.remove('active');
        });
        document.getElementById(viewId).classList.add('active');
    }

    // --- EVENT LISTENERS DE NAVEGACIÓN ---

    btnIrCaptura.addEventListener('click', () => {
        formCaptura.reset(); // Limpia el formulario
        document.getElementById('documentos-container').innerHTML = `
            <div class="documento-row">
                <input type="text" placeholder="Nombre del documento" class="input-doc-nombre" required>
                <input type="file" class="input-doc-file" required>
            </div>`;
        showView('captura-view');
    });

    btnSalirCaptura.addEventListener('click', () => {
        // Muestra advertencia antes de salir [cite: 14]
        if (confirm('¿Estás seguro de que deseas salir? Perderás toda la información capturada.')) {
            showView('listado-view');
        }
    });

    btnRegresarListado.addEventListener('click', () => {
        showView('listado-view');
    });

    // --- LÓGICA DE CAPTURA [cite: 3] ---

    btnAddDocumento.addEventListener('click', () => {
        const container = document.getElementById('documentos-container');
        const newDocRow = document.createElement('div');
        newDocRow.classList.add('documento-row');
        newDocRow.innerHTML = `
            <input type="text" placeholder="Nombre del documento" class="input-doc-nombre" required>
            <input type="file" class="input-doc-file" required>
            <button type="button" class="btn-remove-doc">X</button>
        `;
        // Añade evento para el botón de eliminar
        newDocRow.querySelector('.btn-remove-doc').addEventListener('click', () => {
            newDocRow.remove();
        });
        container.appendChild(newDocRow);
    });

    formCaptura.addEventListener('submit', async (e) => {
        e.preventDefault(); // Evita el envío tradicional

        // Usamos FormData para enviar archivos (multipart/form-data)
        const formData = new FormData();

        // Añade los campos del prospecto [cite: 6, 7, 8, 9]
        formData.append('nombre', document.getElementById('nombre').value);
        formData.append('primerApellido', document.getElementById('primerApellido').value);
        formData.append('segundoApellido', document.getElementById('segundoApellido').value);
        formData.append('telefono', document.getElementById('telefono').value);

        // Añade los documentos [cite: 10]
        const docRows = document.querySelectorAll('.documento-row');
        let hasFiles = false;

        docRows.forEach(row => {
            const nombreDoc = row.querySelector('.input-doc-nombre').value;
            const fileInput = row.querySelector('.input-doc-file');

            if (fileInput.files.length > 0) {
                formData.append('nombresDocumentos', nombreDoc);
                formData.append('archivos', fileInput.files[0]);
                hasFiles = true;
            }
        });

        if (!hasFiles) {
            alert('Debes adjuntar al menos un documento.');
            return;
        }

        try {
            const response = await fetch(`${API_URL}/api/prospectos`, {
                method: 'POST',
                body: formData // No se necesita 'Content-Type', FormData lo gestiona
            });

            if (response.ok) {
                alert('Prospecto creado y enviado exitosamente.');
                await cargarProspectos(); // Recarga la lista
                showView('listado-view'); // Regresa al listado [cite: 11]
            } else {
                throw new Error('Error al crear el prospecto.');
            }
        } catch (error) {
            console.error('Error en captura:', error);
            alert('No se pudo enviar el prospecto. Revisa la consola.');
        }
    });

    // --- LÓGICA DE LISTADO [cite: 15] ---

    async function cargarProspectos() {
        try {
            const response = await fetch(`${API_URL}/api/prospectos`);
            if (!response.ok) throw new Error('Error al cargar prospectos.');

            const prospectos = await response.json();
            const tbody = document.getElementById('prospectos-tbody');
            tbody.innerHTML = ''; // Limpia la tabla

            prospectos.forEach(p => {
                const tr = document.createElement('tr');
                // Campos requeridos en el listado [cite: 16]
                tr.innerHTML = `
                    <td>${p.nombre}</td>
                    <td>${p.primerApellido}</td>
                    <td>${p.segundoApellido || ''}</td>
                    <td>
                        <span class="estatus estatus-${p.estatus}">${p.estatus}</span>
                    </td>
                    <td>
                        <button class="btn btn-secondary btn-ver-detalle" data-id="${p.id}">
                            Ver / Evaluar
                        </button>
                    </td>
                `;
                tbody.appendChild(tr);
            });

            // Añade listeners a los botones "Ver / Evaluar"
            document.querySelectorAll('.btn-ver-detalle').forEach(btn => {
                btn.addEventListener('click', (e) => {
                    const id = e.target.getAttribute('data-id');
                    cargarDetalleProspecto(id);
                });
            });

        } catch (error) {
            console.error('Error cargando lista:', error);
            alert('No se pudo cargar la lista de prospectos.');
        }
    }

    // --- LÓGICA DE EVALUACIÓN [cite: 18] ---

    async function cargarDetalleProspecto(id) {
        currentProspectoId = id; // Guarda el ID actual
        try {
            const response = await fetch(`${API_URL}/api/prospectos/${id}`);
            if (!response.ok) throw new Error('Prospecto no encontrado.');

            const p = await response.json();

            // Rellena la información básica [cite: 19]
            document.getElementById('eval-nombre').textContent = p.nombre;
            document.getElementById('eval-apellidos').textContent = `${p.primerApellido} ${p.segundoApellido || ''}`;
            document.getElementById('eval-telefono').textContent = p.telefono;

            const estatusSpan = document.getElementById('eval-estatus');
            estatusSpan.textContent = p.estatus;
            estatusSpan.className = `estatus estatus-${p.estatus}`; // Limpia clases y añade la nueva

            // Rellena la lista de documentos [cite: 19]
            const listaDocs = document.getElementById('eval-lista-documentos');
            listaDocs.innerHTML = '';
            p.documentos.forEach(doc => {
                const li = document.createElement('li');
                // Enlace para descargar/ver el archivo
                li.innerHTML = `<a href="${API_URL}/api/documentos/${doc.rutaArchivo}" target="_blank">${doc.nombreDocumento}</a>`;
                listaDocs.appendChild(li);
            });

            // Contenedores de acciones y observaciones
            const panelAcciones = document.getElementById('evaluacion-panel-acciones');
            const obsContainer = document.getElementById('eval-observaciones-container');

            // Limpia el campo de observaciones
            document.getElementById('eval-input-observaciones').value = '';

            // Lógica de visibilidad
            if (p.estatus === 'ENVIADO') {
                // Si está ENVIADO, muestra el panel para evaluar
                panelAcciones.classList.remove('hidden');
                obsContainer.classList.add('hidden');
            } else {
                // Si ya está Autorizado o Rechazado, oculta el panel
                panelAcciones.classList.add('hidden');

                // Si está RECHAZADO, muestra las observaciones [cite: 17]
                if (p.estatus === 'RECHAZADO') {
                    document.getElementById('eval-observaciones-texto').textContent = p.observacionesRechazo || 'N/A';
                    obsContainer.classList.remove('hidden');
                } else {
                    obsContainer.classList.add('hidden');
                }
            }

            // Muestra la vista de evaluación
            showView('evaluacion-view');

        } catch (error) {
            console.error('Error cargando detalle:', error);
            alert('No se pudo cargar el detalle del prospecto.');
        }
    }

    // Listeners para botones de Autorizar/Rechazar [cite: 19]
    btnAutorizar.addEventListener('click', () => {
        evaluarProspecto('AUTORIZADO');
    });

    btnRechazar.addEventListener('click', () => {
        evaluarProspecto('RECHAZADO');
    });

    async function evaluarProspecto(decision) {
        const observaciones = document.getElementById('eval-input-observaciones').value;

        // Validación: Observaciones obligatorias si se rechaza [cite: 19]
        if (decision === 'RECHAZADO' && !observaciones.trim()) {
            alert('Las observaciones son obligatorias para rechazar al prospecto.');
            return;
        }

        try {
            const body = {
                estatus: decision,
                observaciones: observaciones
            };

            const response = await fetch(`${API_URL}/api/prospectos/${currentProspectoId}/evaluar`, {
                method: 'PUT',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(body)
            });

            if (response.ok) {
                alert(`Prospecto ${decision.toLowerCase()} exitosamente.`);
                await cargarProspectos(); // Recarga la lista
                showView('listado-view'); // Regresa al listado
            } else {
                throw new Error('Error al evaluar el prospecto.');
            }
        } catch (error) {
            console.error('Error evaluando:', error);
            alert('No se pudo completar la evaluación.');
        }
    }

    // --- CARGA INICIAL ---
    // Carga la lista de prospectos al abrir la página
    cargarProspectos();
});