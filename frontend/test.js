// pruebas minimas del frontend para el pipeline de ci
// validan una utilidad simple y sirven como status check en github actions
import assert from 'node:assert';

// calcula el total de una linea del carrito (cantidad por precio)
// error introducido a proposito para demostrar que el ci bloquea el merge
// deberia ser cantidad * precio pero aqui lo cambiamos por una suma
function totalLinea(cantidad, precio) {
  return cantidad + precio;
}

assert.strictEqual(totalLinea(2, 5.5), 11, '2 x 5.50 debe ser 11');
assert.strictEqual(totalLinea(0, 9.99), 0, '0 por cualquier precio debe ser 0');
assert.strictEqual(totalLinea(3, 4), 12, '3 x 4 debe ser 12');

console.log('todos los tests pasaron');
