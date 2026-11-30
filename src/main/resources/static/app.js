const API_URL = '/api/ordenes';
let paginaActual = 0;
const tamanioPagina = 10;
let totalPaginas = 1;

const form = document.getElementById('ordenForm');
const ordenIdInput = document.getElementById('ordenId');
const formHeading = document.getElementById('formHeading');
const btnGuardar = document.getElementById('btnGuardar');
const btnCancelarEdicion = document.getElementById('btnCancelarEdicion');
const ordenesBody = document.getElementById('ordenesBody');
const perfTimer = document.getElementById('perfTimer');
const totalInfo = document.getElementById('totalInfo');
const pageInfo = document.getElementById('pageInfo');

function mostrarToast(mensaje) {
    const toast = document.getElementById('toast');
    toast.textContent = mensaje;
    toast.classList.add('toast--visible');
    setTimeout(() => toast.classList.remove('toast--visible'), 3000);
}

async function cargarOrdenes(page = 0) {
    const estado = document.getElementById('filtroEstado').value;
    const placa = document.getElementById('filtroPlaca').value.trim();

    const params = new URLSearchParams({ page, size: tamanioPagina });
    if (estado) params.append('estado', estado);
    if (placa) params.append('placa', placa);

    const res = await fetch(`${API_URL}?${params.toString()}`);
    const data = await res.json();

    paginaActual = data.paginaActual;
    totalPaginas = Math.max(data.totalPaginas, 1);

    perfTimer.textContent = `${data.tiempoConsultaMs.toFixed(2)} ms`;
    totalInfo.textContent = `Mostrando 10 por página de ${data.totalRegistros.toLocaleString()} registros totales en PostgreSQL`;
    pageInfo.textContent = `Página ${paginaActual + 1} de ${totalPaginas}`;

    document.getElementById('btnPrev').disabled = paginaActual === 0;
    document.getElementById('btnNext').disabled = paginaActual + 1 >= totalPaginas;

    ordenesBody.innerHTML = data.ordenes.map(o => `
        <tr class="table__row">
            <td class="table__td"><strong>${o.codigoOrden}</strong></td>
            <td class="table__td">${o.placa} <br><small style="color:#9ca3af">${o.marca} ${o.modelo} (${o.anio})</small></td>
            <td class="table__td">${o.nombreCompleto} <br><small style="color:#9ca3af">DNI: ${o.dni}</small></td>
            <td class="table__td">${o.servicio}</td>
            <td class="table__td">S/ ${Number(o.precio).toFixed(2)}</td>
            <td class="table__td"><span class="badge badge--${o.estado}">${o.estado}</span></td>
            <td class="table__td">
                <button class="btn btn--ghost btn--sm" onclick="editarOrden(${o.idOrden})">Editar</button>
                <button class="btn btn--danger btn--sm" onclick="eliminarOrden(${o.idOrden})">Eliminar</button>
            </td>
        </tr>
    `).join('');
}

form.addEventListener('submit', async (e) => {
    e.preventDefault();
    const id = ordenIdInput.value;
    const payload = {
        dni: document.getElementById('dni').value,
        nombreCompleto: document.getElementById('nombreCompleto').value,
        telefono: document.getElementById('telefono').value,
        email: document.getElementById('email').value,
        placa: document.getElementById('placa').value,
        marca: document.getElementById('marca').value,
        modelo: document.getElementById('modelo').value,
        anio: parseInt(document.getElementById('anio').value, 10),
        color: document.getElementById('color').value,
        servicio: document.getElementById('servicio').value,
        categoria: document.getElementById('categoria').value,
        precio: parseFloat(document.getElementById('precio').value),
        estado: document.getElementById('estado').value,
        observaciones: document.getElementById('observaciones').value
    };

    const url = id ? `${API_URL}/${id}` : API_URL;
    const method = id ? 'PUT' : 'POST';

    const res = await fetch(url, {
        method,
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(payload)
    });

    if (res.ok) {
        mostrarToast(id ? 'Orden actualizada correctamente' : 'Orden registrada en PostgreSQL');
        resetearFormulario();
        cargarOrdenes(0);
    }
});

async function editarOrden(id) {
    const res = await fetch(`${API_URL}/${id}`);
    const o = await res.json();

    ordenIdInput.value = o.idOrden;
    document.getElementById('dni').value = o.dni;
    document.getElementById('nombreCompleto').value = o.nombreCompleto;
    document.getElementById('telefono').value = o.telefono;
    document.getElementById('email').value = o.email || '';
    document.getElementById('placa').value = o.placa;
    document.getElementById('marca').value = o.marca;
    document.getElementById('modelo').value = o.modelo;
    document.getElementById('anio').value = o.anio;
    document.getElementById('color').value = o.color;
    document.getElementById('servicio').value = o.servicio;
    document.getElementById('categoria').value = o.categoria;
    document.getElementById('precio').value = o.precio;
    document.getElementById('estado').value = o.estado;
    document.getElementById('observaciones').value = o.observaciones || '';

    formHeading.textContent = `Editando Orden ${o.codigoOrden}`;
    btnGuardar.textContent = 'Actualizar Orden';
    btnCancelarEdicion.hidden = false;
    window.scrollTo({ top: 0, behavior: 'smooth' });
}

async function eliminarOrden(id) {
    if (!confirm('¿Desea eliminar esta orden de trabajo de la base de datos?')) return;
    const res = await fetch(`${API_URL}/${id}`, { method: 'DELETE' });
    if (res.ok) {
        mostrarToast('Orden eliminada correctamente');
        cargarOrdenes(paginaActual);
    }
}

function resetearFormulario() {
    form.reset();
    ordenIdInput.value = '';
    formHeading.textContent = 'Registrar Nueva Orden de Servicio';
    btnGuardar.textContent = 'Guardar Orden en PostgreSQL';
    btnCancelarEdicion.hidden = true;
}

btnCancelarEdicion.addEventListener('click', resetearFormulario);
document.getElementById('btnFiltrar').addEventListener('click', () => cargarOrdenes(0));
document.getElementById('btnPrev').addEventListener('click', () => { if (paginaActual > 0) cargarOrdenes(paginaActual - 1); });
document.getElementById('btnNext').addEventListener('click', () => { if (paginaActual + 1 < totalPaginas) cargarOrdenes(paginaActual + 1); });

cargarOrdenes(0);