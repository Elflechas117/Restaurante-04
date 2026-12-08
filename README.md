# 4 Restaurante — Sistema Integral de Gestión (Proyecto Final)

**Materia:** 2026B Estructuras de Datos I  
**Equipo:** E4 Restaurante  
**Integrantes (orden alfabético por primer apellido):**

- Moreno Sotelo, Santiago
- Pedraza Alvarez, Oscar Uriel
- Piña Becerra, Victor Osvaldo

## Características Técnicas
- **100% Nodos Dinámicos Propios y Genéricos (`<T>`):** Cero uso de `java.util.*` y cero bases de datos.
  - `estructuras.Nodo<T>`
  - `estructuras.ListaCircularOrdenada<T extends Comparable<T>>`
  - `estructuras.FilaPrioridad<T>`
  - `estructuras.PilaAcotada<T>` (LIFO acotada a 10 movimientos con descarte en base)
  - `estructuras.ArbolBST<T extends Comparable<T>>` + `estructuras.NodoArbol<T>`
  - `estructuras.GrafoDirigido<T>` + `estructuras.ColaSimple<T>` (dirigido, ponderado, BFS y DFS)
- **Herencia de Nivel 1:**
  - `Persona` → `Empleado`, `Cliente`
  - `MovimientoComanda` → `ConsumoPlatillo`, `ConsultaCuenta`, `CortesiaDescuento`, `TransferenciaComanda`
- **Interfaz Gráfica (Apache NetBeans GUI Builder / Swing):**
  - `VentanaPrincipal.java` / `VentanaPrincipal.form` con 5 módulos integrados y actualización en tiempo real.
  - Lienzos vectoriales personalizados (`JPanel`): `PanelArbolBST`, `PanelGrafoTransferencias`, `PanelFilaPrioridad`.
- **Persistencia (`java.io`):**
  - Lectura al iniciar y guardado automático al cerrar en `datos/` (`empleados.txt`, `clientes.txt`, `comandas.txt`, `movimientos_comanda.txt`, `recepcion.txt`).

## Cómo abrir y ejecutar en Apache NetBeans
1. Abrir **Apache NetBeans** → **File → Open Project...**
2. Seleccionar la carpeta `ProyectoFinal_Restaurante`.
3. Clic derecho sobre el proyecto → **Clean and Build** (o `Shift + F11`).
4. Ejecutar el proyecto con **Run (`F6`)** (clase principal: `restaurante.RestauranteApp`).
5. Para ejecutar la suite de pruebas automatizadas: clic derecho en `pruebas/PruebasSistemaRestaurante.java` → **Run File (`Shift + F6`)**.

## Compilación y ejecución desde terminal (JDK 21+)
```powershell
cd ProyectoFinal_Restaurante
javac -encoding UTF-8 --release 21 -d build/classes (Get-ChildItem src -Recurse -Filter *.java | % FullName)
java -cp build/classes restaurante.RestauranteApp
```
