# Diseño adaptable y usabilidad (CDW-33 · RNF-01, RNF-02)

Revisión hecha el 15 dic 2026 con el usuario demo, en 360 px (celular), 768 px (tableta) y 1440 px (escritorio).

## Cómo se revisó

En cada pantalla (dashboard, transacciones, cuentas, categorías, presupuestos, metas, detalle de meta,
ahorro, estadísticas y perfil) se midió en el navegador:

- Que `document.documentElement.scrollWidth` no pase del ancho de la ventana (sin desborde horizontal).
- Que toda tabla esté dentro de `.table-responsive` (se desplaza dentro de su tarjeta, no la página).
- La altura de los botones (los de 31 px son pequeños para el dedo).

## Hallazgos y correcciones

| Pantalla | Problema a 360 px | Corrección |
|---|---|---|
| Todas | Los avisos emergentes (toasts) miden 350 px + márgenes: al salir una alerta la página se desplazaba de lado (381 px). | `.toast` limitado a `100vw − 2rem` en `index.css`. |
| Todas | Botones de editar y eliminar (`btn-sm`) de 31 px, difíciles de tocar. | En pantallas < 992 px los `btn-sm` miden mínimo 40 × 40 px. También agranda las categorías del registro rápido. |
| Transacciones | La tabla tenía 6 columnas: en celular el monto y las acciones quedaban fuera de vista y había que desplazar. | En < 768 px se ocultan Fecha, Descripción y Cuenta; se muestran debajo de la categoría. Editar y eliminar van uno sobre otro. |
| Transacciones | Los 4 filtros ocupaban toda la primera pantalla (uno por fila). | Dos filtros por fila en celular. |

Sin cambios necesarios: cuentas, categorías, metas, ahorro, perfil y estadísticas ya cabían
(los gráficos usan `ResponsiveContainer`). El menú se colapsa en un botón en < 992 px (CDW-06).

## Conteo de clics del registro rápido (RNF-01)

Desde el dashboard, un gasto con la cuenta por defecto:

1. Clic en **+ Registrar** (el modal abre con Gasto elegido, el foco en el monto, la primera cuenta y la fecha de hoy).
2. Escribir el monto (teclado, no cuenta).
3. Clic en la **categoría**.
4. Clic en **Guardar**.

**Total: 3 clics + el monto.** Probado en vivo: el gasto de $ 600.000 se guardó, el saldo disponible bajó
exactamente $ 600.000 y salieron las alertas preventiva (global) y crítica (Comida)
(`../dashboard-registro-rapido-alertas.jpg`). En celular el modal entero cabe en la pantalla, con Guardar
visible sin desplazar (`registro-rapido-360.jpg`).

## Capturas

| Archivo | Qué muestra |
|---|---|
| `transacciones-360-antes.jpg` / `transacciones-360-despues.jpg` | Tabla de movimientos en celular |
| `transacciones-filtros-360-antes.jpg` | Filtros uno por fila (antes) |
| `presupuestos-360-antes.jpg` / `presupuestos-360-despues.jpg` | Botones de 31 px → 40 px |
| `dashboard-360.jpg`, `registro-rapido-360.jpg` | Dashboard y modal "+ Registrar" en celular |
| `estadisticas-360.jpg` | Tabla y barras mensuales en celular |
| `transacciones-768.jpg` | Tableta: la tabla completa cabe sin desplazar |
| `dashboard-1440.jpg`, `estadisticas-1440.jpg` | Escritorio |
