# Devolución — Game Jam Java II

Programación II · Tecnicatura Universitaria en Programación · UTN FRRe

## Equipo Doki Doki (La Cita)

- **Integrantes:** Salas, María del Mar; Seyfarth, Alan; Limberti, Helena; Monticeli, Guido; Ovalle, Ivan
- **Compila:** Sí, de cero con javac
- **Requisitos de aprobación (sección 4):** cumplidos en el código
- **Nota sin defensa:** 0,77 (escala 0 a 1) · 71 de 92 puntos

_La nota final se completa con la defensa oral individual (8 puntos). Revisión hecha sobre el código del repositorio, compilado de cero con javac._

## Calificación por criterio

| Criterio | Puntaje | Escala 0–1 | Comentario |
|---|:-:|:-:|---|
| Árboles | 14 / 15 | 0,93 | ArbolBinario y ABB con eliminación, los cuatro recorridos; el árbol de finales se reconstruye desde arbol_finales.txt. |
| Grafos | 8 / 12 | 0,67 | BFS, DFS, niveles y detección de ciclos bien usados en la historia. Falta Dijkstra: la «intuición» que describe el informe no está implementada (la variable nunca se calcula). |
| Markov y tokens | 12 / 13 | 0,92 | Modelo de orden k con token de fin; Trie con coincidencia más larga y tokenización. |
| Persistencia | 11 / 12 | 0,92 | Cuatro archivos con respaldo y tolerancia a datos ausentes. |
| POO y diseño | 9 / 10 | 0,90 | Buen diseño con clases abstractas, interfaces y excepciones propias. |
| Lista, Pila y Cola | 5 / 5 | 1,00 | Lista, Pila y Cola con función real (la Cola de líneas de diálogo, por ejemplo). |
| Juego | 7 / 8 | 0,88 | Novela visual con arte propio, clara de jugar. |
| Informe y pruebas | 5 / 7 | 0,71 | Batería de pruebas amplia; el informe afirma un Dijkstra que el código no tiene. |
| Descuentos | 0 | 0,00 | Sin descuentos. |
| **Subtotal sin defensa** | **71 / 92** | **0,77** | Suma de los ocho criterios menos los descuentos. |
| Defensa oral individual | __ / 8 | | A completar en la defensa. |

## Lo que está bien

- El grafo como historia ramificada, con ciclos que modifican la tensión: idea original.
- Arte y presentación cuidados.
- Pruebas extensas.

## Lo que hay que mejorar

- Implementar el camino mínimo (Dijkstra) y usarlo en la «intuición», o corregir el informe.
- Revisar que el informe describa solo lo que el código hace.

## Preguntas posibles en la defensa

- ¿Dónde se calcula la intuición? Muéstrenlo en el código.
- ¿Qué pasa al volver a una escena ya visitada? ¿Cómo detectan el ciclo?
- Borren arbol_finales.txt y vuelvan a abrir el juego.

---

Prof. Ing. Juan Manuel Goya
