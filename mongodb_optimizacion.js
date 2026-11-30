// (MongoDB) - Curipata VIP Car Detailing
db = db.getSiblingDB("curipata_nosql");

// 1. Inserción masiva de documentos embebidos
const bulkOps = [];
for (let i = 1; i <= 15000; i++) {
  bulkOps.push({
    insertOne: {
      document: {
        codigo_orden: "ORD-" + String(i).padStart(6, "0"),
        estado: i % 3 === 0 ? "PENDIENTE" : (i % 3 === 1 ? "EN_PROCESO" : "COMPLETADO"),
        fecha_ingreso: new Date(),
        precio: 120 + (i % 3) * 130,
        vehiculo: { placa: "ABC-" + String((i % 5000) + 1).padStart(4, "0"), marca: "Toyota", modelo: "Land Cruiser Prado" },
        cliente: { dni: String(10000000 + (i % 5000) + 1), nombre: "Cliente Detailing " + ((i % 5000) + 1) }
      }
    }
  });
}
db.ordenes_detalle.bulkWrite(bulkOps);

// 2. ANTES DE OPTIMIZAR: Collection Scan (COLLSCAN)
db.ordenes_detalle.find(
  { estado: "EN_PROCESO", "vehiculo.placa": "ABC-499" }
).explain("executionStats");

// 3. ESTRATEGIA DE OPTIMIZACIÓN: Índice compuesto + Proyección selectiva
db.ordenes_detalle.createIndex({ estado: 1, "vehiculo.placa": 1 });

// 4. DESPUÉS DE OPTIMIZAR: Index Scan (IXSCAN) con proyección de campos
db.ordenes_detalle.find(
  { estado: "EN_PROCESO", "vehiculo.placa": "ABC-499" },
  { _id: 0, codigo_orden: 1, precio: 1, "vehiculo.placa": 1, "cliente.nombre": 1 }
).explain("executionStats");