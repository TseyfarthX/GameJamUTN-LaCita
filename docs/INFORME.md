# Informe técnico — La Cita (Game Jam Java II)

Equipo: ______________________  Fecha de entrega: ____ / ____ / 2026

## 1. El juego y para qué sirve cada estructura

Novela visual: una cita con Alex que termina en final bueno, neutro o malo. Cada estructura decide algo del juego; si se la saca, el juego cambia.

| Estructura | Qué decide en el juego |
| --- | --- |
| **Grafo** dirigido y ponderado | Es la historia: cada escena es un vértice y cada opción una arista con costo y cambio de afinidad. Varias aristas llegan a la misma escena (la historia converge). BFS cuenta cuántos finales siguen alcanzables y ordena el mapa por niveles; DFS recorre la historia; Dijkstra calcula la "intuición" (camino de menor costo al mejor final); la detección de ciclos desgasta la conversación al volver a una escena en bucle (+1 tensión). |
| **Árbol binario** (`ArbolBinario<Decision>`) | Árbol de decisión de finales: cada pregunta mira afinidad o tensión; izquierda = sí, derecha = no; las hojas son finales. La pantalla de fin muestra el camino recorrido. |
| **ABB** | La tabla de Markov (clave: contexto) y el vocabulario del texto libre (clave: palabra). El ranking es un ABB de marcas: al pasar de 5 se elimina el menor con `ABB.eliminar`, y se muestra con el in-orden iterativo (Pila). |
| **Trie** | Interpreta lo que escribe el jugador por coincidencia más larga ("me gusta tu sonrisa" vale 3 y gana sobre "me gusta", que vale 2). |
| **Markov** de orden k | Genera lo que dice Alex tras cada decisión. Hay tres modelos (reacción positiva, neutra, negativa), según cómo le cayó lo que hiciste. |
| **Lista** | Líneas de texto, opciones, recorrido de la partida, aristas de cada vértice, sucesores de Markov. |
| **Pila** | Deshacer (historial de decisiones) y el in-orden iterativo del ABB. |
| **Cola** | Las líneas de cada escena se muestran de a una sacándolas de una Cola (FIFO: se dicen en el orden en que se cargaron); recorrido por niveles del árbol y BFS del grafo. |

Por qué esa estructura y no otra: la Pila sirve para deshacer porque lo último que se hizo es lo primero que se revierte; la Cola para el diálogo porque las líneas deben salir en el mismo orden en que entraron; la lista de adyacencia para el grafo porque la historia tiene pocas aristas por escena (28 aristas sobre 16 vértices: una matriz de 16×16 tendría 256 celdas y 228 vacías).

## 2. Formato de cada archivo (carpeta `datos/`)

Las líneas vacías y las que empiezan con `//` se ignoran. Los campos se separan con `|`. Todos están documentados también en comentarios del código (`DatosIniciales`, `CodecDecision`, `PersistenciaArbol`).

| Archivo | Formato de una línea | Ejemplo |
| --- | --- | --- |
| `escenas.txt` | `S|id|tipo|fondo|titulo|valor|texto` (saltos de línea con `\n`) | `S|cierre|CIERRE|noche|Después de la cita|0|Volvés a casa...` |
| `aristas.txt` (el grafo) | `A|origen|destino|peso|valor|texto de la opción` | `A|charla|pasiones|1|2|Preguntarle qué cosas le apasionan` |
| `arbol_finales.txt` | pre-orden, una línea por nodo: `P|variable|operador|umbral`, `F|idFinal`, `#` (rama vacía) | `P|afinidad|>=|8` |
| `corpus.txt` | `TAG|frase` con TAG = `POS`, `NEU` o `NEG` | `NEG|Qué incómodo, no sé qué decir ahora.` |
| `vocabulario.txt` | `palabra o frase|valor` (de -3 a 3, sin tildes) | `no me gustas|-3` |
| `progreso.txt` | `PARTIDA|puntaje|idFinal|jugador` y `FINAL|idFinal` | `PARTIDA|230|final_bueno|Jugador` |

**Árbol en archivo.** Un nodo es su línea; un hijo ausente es `#`; después de cada nodo vienen su subárbol izquierdo y el derecho. Ejemplo con `A` raíz, `B` hijo izquierdo y sin derecho: `A`, `B`, `#`, `#`, `#`. Un árbol vacío es la línea `#`. Al cargar se detectan árboles truncados, líneas con formato desconocido y líneas de sobra.

**Archivos ausentes o dañados.** Falta un archivo: se usan (y se recrean) los datos iniciales y el menú lo avisa. Línea dañada: se omite con un aviso que dice archivo y número de entrada. Árbol dañado: se usa el árbol inicial. Historia no jugable (sin inicio o sin final alcanzable): se usa la historia inicial. Antes de sobrescribir un archivo se copia a `.bak` (línea por línea, sin arreglos de bytes). Todas las lecturas y escrituras usan try-with-resources y solo el paquete `persistencia` usa `java.io`.

## 3. Costo (Big-O) de cada estructura

n = elementos, h = altura, V = vértices, E = aristas, L = largo de la palabra, a = hijos por nodo del trie, k = orden de Markov, t = contextos en la tabla, s = sucesores de un contexto.

| Estructura | Operación | Costo | Qué domina |
| --- | --- | --- | --- |
| Lista enlazada | `agregar` | O(1) | referencia al último nodo |
| | `obtener`, `insertar(i)`, `eliminar(i)` | O(n) | recorrido desde el extremo más cercano (≤ n/2 pasos) |
| | `indiceDe`, `contiene`, `quitar` | O(n) | búsqueda lineal por nodos |
| | recorrer con for-each | O(n) | el iterador avanza por nodos, no por índice |
| Pila, Cola | `apilar`, `desapilar`, `tope`, `encolar`, `desencolar`, `frente` | O(1) | solo se toca un extremo |
| Cola de prioridad (Lista ordenada) | `insertar` | O(n) | buscar el lugar |
| | `extraerMinimo` | O(1) | el menor está al frente |
| Árbol binario | `insertar` (por niveles) | O(n) | Cola recorriendo niveles |
| | `buscar`, `altura`, `cantidadNodos`, `cantidadHojas`, 4 recorridos | O(n) | se visita cada nodo una vez |
| ABB | `insertar`, `buscar`, `eliminar` | O(h) | h = log n balanceado, n degenerado |
| | in-orden iterativo | O(n) | cada nodo entra y sale una vez de la Pila |
| Trie | `insertar`, `contiene` | O(L·a) | en cada nivel se busca entre los hijos (Lista) |
| | `conPrefijo` | O(P·a + tamaño de la salida) | |
| | `tokenizar` texto de n caracteres | O(n·L·a) peor caso | cada posición prueba una coincidencia |
| Grafo (lista de adyacencia) | `agregarArista` | O(V) | buscar el vértice de origen |
| | BFS, DFS, ciclos | O(V·(V+E)) | cada arista busca su destino en O(V) |
| | Dijkstra | O(E·(V+E)) peor caso | búsquedas O(V) y cola ordenada O(E) |
| Markov | `entrenar` línea de m unidades | O(m·k·log t) | búsqueda en el ABB con claves de k unidades |
| | `generar` g unidades | O(g·(k·log t + s)) | elegir sucesor: `obtener` en Lista O(s) |
| Persistencia | leer/guardar árbol de n nodos | O(n) | un recorrido en pre-orden con iterador |
| Libreto | `getPaso` | O(P) | búsqueda lineal entre P escenas |

**Peor caso del ABB.** Si se insertan claves ya ordenadas el ABB queda como una lista: altura n y buscar cuesta O(n) (probado en `PruebaEstructuras`). En el juego las claves de Markov llegan desordenadas, y en cualquier caso los tamaños son chicos (≈ 400 contextos). Para evitarlo en un caso real haría falta un árbol balanceado (AVL o rojinegro).

**Lista de adyacencia vs. matriz.** La lista ocupa O(V+E) y recorrer los vecinos de un vértice cuesta O(g). La matriz ocupa O(V²) y consultar una arista cuesta O(1). Con 16 vértices y 28 aristas la lista usa 44 elementos; la matriz, 256.

## 4. Markov: comparación de k y control de calidad

Entrenado con las 12 frases `POS` del corpus. Con k chico el texto se parece poco a las frases originales; con k grande las reproduce casi enteras.

| k | Por caracteres (contextos) | Por palabras (contextos) |
| --- | --- | --- |
| 1 | `Men megar to me to men gamuios s, vo mentes acon mue qués vilue cida d` (39) | `Ja, de verdad que esperaba.` (73) |
| 2 | `Tengo con hicitanta pron hicista, de más, mucho po segusta verdad.` (180) | `Con vos todo es muy fácil, me hiciste reír, no me reía` (119) |
| 3 | `Esta cita muy fácil, me pasaron alguido lugar, vamos todo esperaba.` (323) | `Se me pasaron los nervios, estoy muy a gusto con vos.` (128) |
| 4 | `Esta cita me reía tanto contame más de verdad.` (408) | (no se probó: con 12 frases k=3 ya reproduce frases enteras) |

Lectura: por caracteres, k=1 inventa palabras ininteligibles; k=2 y k=3 mezclan sílabas y sugieren palabras reales ("hicitanta", "alguido") con frases a medias; k=4 ya encadena fragmentos de frases reales. Por palabras, k=1 mezcla pocas palabras con sentido local; k=3 devuelve casi una frase del corpus. El corpus es chico: con más frases, un k mayor daría más variedad sin copiar. El juego usa **palabras con k = 2**, que equilibra variedad y coherencia. La salida se obtiene con `ejecutar.sh pruebas.PruebaEstructuras`.

**Estado sin sucesores.** Estrategia: *token de fin + reintento + respaldo*. (1) Si el contexto actual no tiene sucesores, la secuencia se corta ahí (se cuenta en `getCortes()`). (2) Si lo generado es más corto que el mínimo pedido, se reintenta hasta 25 veces (`getReintentos()`). (3) Si no alcanza, se devuelve la primera línea del corpus. Un modelo sin entrenar devuelve `...`. Nunca se devuelve una cadena vacía (probado).

## 5. Decisiones sobre repetidos, empates y casos borde

- **ABB:** no admite valores repetidos; `insertar` devuelve `false` y deja el árbol igual.
- **Ranking:** las marcas se ordenan por puntaje, luego por id de final y luego por jugador. Dos marcas con los tres datos iguales son la misma y no se duplican. Con más de 5 se elimina la menor.
- **Vocabulario:** si una palabra se repite en `vocabulario.txt` vale la primera. El total de un mensaje se limita a ±3 para que un solo mensaje no decida el final.
- **Trie:** una coincidencia solo vale si termina en fin de palabra (`no` no se reconoce dentro de `nombre`). Lo no reconocido sale como token desconocido.
- **Valor de afinidad negativo:** una opción con valor negativo también suma 1 de tensión. Volver a una escena que está en un ciclo suma 1 de tensión.
- **Puntaje:** `afinidad·10 − tensión·5 − 5 por cada deshacer − 5 por cada intuición + bonus del final`, nunca menor que 0.
- **`instanceof`:** solo dentro de `equals`. La lógica del juego usa polimorfismo: `Paso` es abstracta y `PasoNormal`, `PasoLibre`, `PasoCierre` y `PasoFinal` deciden qué opciones ofrecen y qué pasa al entrar. `Codec<T>` es una interfaz con dos implementaciones (`CodecTexto`, `CodecDecision`) y `Narrable` es otra interfaz propia.
- **Excepciones propias:** `PartidaException`, `DatosInvalidosException`, `ErrorArchivo`, `EstructuraVaciaException`.
- **Sin dependencias circulares:** `estructuras` ← `arboles`, `tokens`, `grafos`, `markov` ← `persistencia` ← `juego.reglas` ← `juego.pantallas` ← `juego.Main`. `persistencia` no conoce a `juego`: por eso recibe un `Codec<T>`.

## 6. Pruebas

`pruebas.PruebaEstructuras`: 91 comprobaciones, incluidas árbol vacío, árbol de un nodo, grafo sin aristas, camino inexistente, Markov sin sucesores, trie sin coincidencias, archivos ausentes y dañados, y tres partidas completas que llegan a cada final. `verificador.PruebaMisEstructuras` pasa Lista, Pila y Cola por el verificador del kit.

## 7. Integrantes

| Integrante | Paquetes que programó | Clases que puede explicar |
| --- | --- | --- |
| ______________ | `arboles`, `tokens` | `ArbolBinario`, `ABB`, `Trie` |
| ______________ | `grafos`, `persistencia` | `Grafo`, `PersistenciaArbol`, `ArchivoTexto` |
| ______________ | `markov` | `ModeloMarkov`, `Transicion` |
| ______________ | `juego.reglas`, `juego.pantallas`, `estructuras` | `Partida`, `Paso` y subclases, `ListaEnlazada`, `PilaEnlazada`, `ColaEnlazada` |

(Completar con los nombres del equipo.)