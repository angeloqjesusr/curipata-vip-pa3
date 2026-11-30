const dbCuripata = db.getSiblingDB("curipata_nosql");
dbCuripata.ordenes_detalle.drop();

// 1. Carga masiva de 15,000 órdenes con documentos embebidos (sin $lookup)
const prefijos = ["A1B", "B2C", "C3D", "D4E", "E5F"];
const bulkOps = [];
for (let i = 1; i <= 15000; i++) {
  const idVeh = ((i - 1) % 5000) + 1;
  const prefijo = prefijos[Math.floor((idVeh - 1) / 1000)];
  const numero = String((idVeh - 1) % 1000).padStart(3, "0");
  bulkOps.push({
    codigo_orden: `ORD-${String(i).padStart(6, "0")}`,
    servicio: "Lavado Detailing VIP + Descontaminado",
    categoria: "EXTERIOR",
    precio: 120 + (i % 5) * 50,
    estado: i % 3 === 0 ? "EN_PROCESO" : (i % 3 === 1 ? "PENDIENTE" : "COMPLETADO"),
    fecha_ingreso: new Date(Date.now() - i * 60000),
    vehiculo: {
      placa: `${prefijo}-${numero}`,
      marca: "Toyota",
      modelo: "Land Cruiser Prado"
    },
    cliente: {
      dni: `${10000000 + idVeh}`,
      nombre_completo: `Cliente Detailing ${idVeh}`
    }
  });
}
dbCuripata.ordenes_detalle.insertMany(bulkOps);
print("Total documentos insertados:", dbCuripata.ordenes_detalle.countDocuments());

// 2. ANTES: Consulta sin índice (COLLSCAN sobre 15,000 documentos)
const antes = dbCuripata.ordenes_detalle.find(
  { estado: "EN_PROCESO", "vehiculo.placa": "E5F-999" }
).explain("executionStats");

print("\n=== ANTES (SIN ÍNDICE - COLLSCAN) ===");
print("Stage:", antes.queryPlanner.winningPlan.stage);
print("Docs devueltos (nReturned):", antes.executionStats.nReturned);
print("Docs examinados (totalDocsExamined):", antes.executionStats.totalDocsExamined);
print("Tiempo ejecucion (ms):", antes.executionStats.executionTimeMillis);

// 3. OPTIMIZACIÓN: Índice compuesto selectivo + Proyección explícita (_id: 0)
dbCuripata.ordenes_detalle.createIndex(
  { estado: 1, "vehiculo.placa": 1 },
  { name: "idx_estado_placa" }
);

// 4. DESPUÉS: Consulta optimizada (IXSCAN + Proyección)
const despues = dbCuripata.ordenes_detalle.find(
  { estado: "EN_PROCESO", "vehiculo.placa": "E5F-999" },
  { _id: 0, codigo_orden: 1, servicio: 1, precio: 1, estado: 1, "vehiculo.placa": 1, "cliente.nombre_completo": 1 }
).explain("executionStats");

print("\n=== DESPUÉS (CON ÍNDICE COMPUESTO + PROYECCIÓN - IXSCAN) ===");
print("Stage proyección:", despues.queryPlanner.winningPlan.stage);
print("Stage acceso:", despues.queryPlanner.winningPlan.inputStage.inputStage.stage);
print("Índice usado:", despues.queryPlanner.winningPlan.inputStage.inputStage.indexName);
print("Docs devueltos (nReturned):", despues.executionStats.nReturned);
print("Keys examinadas (totalKeysExamined):", despues.executionStats.totalKeysExamined);
print("Docs examinados (totalDocsExamined):", despues.executionStats.totalDocsExamined);
print("Tiempo ejecucion (ms):", despues.executionStats.executionTimeMillis);