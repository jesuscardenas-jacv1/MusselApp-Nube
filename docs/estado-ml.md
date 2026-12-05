# Estado de la fase final · Bitácora

> **Para los asistentes de IA:** lee esto **primero**. Dice qué está hecho, dónde está cada cosa y qué sigue.
> Al terminar una sesión de trabajo, **agrega una entrada al final** (fecha, quién, qué hiciste, qué quedó pendiente)
> y actualiza las tablas si cambió algo. El plan completo está en [`plan-fase-final.md`](plan-fase-final.md).

**Última actualización:** 2026-12-01 (Lucas y Ramón)

## Plan final: presentación adelantada al miércoles 2 en Camanchaca (leer primero)

**Estado (martes 1, noche):** model_v2 listo y **todo fusionado en `feature/ml-conteo`**: portal (#61), revisión (#60), subida a la nube (#62) y modelo (#63). 267 pruebas en verde y CI (unitarias e instrumentadas) en verde.

**v2.0.0 publicada (miércoles 2, madrugada, con el OK de los tres):** https://github.com/jesuscardenas-jacv1/MusselApp-Nube/releases/tag/v2.0.0 (versionCode 7). El workflow de publicación baja `model_v2.tflite` del release de MusselApp-ML, verifica su SHA-256 y comprueba que el APK lo trae (#66, #67). Probado antes con la pre-release `v2.0.0-rc.1`. Ojo: firma distinta del APK de demo (hay que desinstalar para cambiar de uno a otro).

**Publicado (martes 1, noche, con el OK de los tres):** reglas de Firestore y portal (Hosting) desde `feature/ml-conteo` (ce46718). https://musselapp-demo.web.app ya muestra la tarjeta "Conteo automático (experimental)". Rollback de reglas: `git show c8a1d3e:firestore.rules`. Falta la prueba de punta a punta con un teléfono: foto → guardar → la muestra aparece en el portal con la tarjeta.
APK de demo: [release model-v2](https://github.com/lucsaldivia-ux/MusselApp-ML/releases/tag/model-v2).

| Quién | Hoy martes 1 (noche) | Mañana miércoles 2 (antes de presentar) |
|---|---|---|
| **Ramón** | Probar el APK en el teléfono de prueba (foto → recuadros y tiempo → corregir → guardar → portal). Si todo sale bien, fusionar **#60 → #62 → #63** en ese orden | Teléfono cargado, app abierta, sesión de operario |
| **Jesús** | Ajustar el guion ([`guion-demo-ml.md`](guion-demo-ml.md)) y la presentación con la lámina de métricas | Portal abierto, sesión de supervisor; ensayo rápido con los tres |
| **Lucas** | Lámina de métricas y guion hechos. Imprimir `MusselApp-imprimir-demo.pdf` (cuadrado de 40 mm verificado con regla + fotos de respaldo) | Llevar las hojas impresas; explicar el modelo y las métricas |

**Plan B:** si la app falla en vivo, seguir con el conteo manual (la app funciona igual que la v1.3.2) y mostrar la
lámina de métricas. **No se publica v2.0.0 ni se toca `main` antes de presentar:** se presenta desde la rama.

## Novedades (léelas antes de empezar)

Lo que cambió el 25-nov y qué hace cada uno. Cuando lo hayas hecho, no hace falta borrarlo: la próxima persona que
cambie algo reemplaza esta sección por sus propias novedades (lo anterior queda en la bitácora, §6).

| Para | Qué cambió | Qué hacer |
|---|---|---|
| **Lucas** | **Paso 6 hecho** en `feature/ml-revision` (sale de `feature/ml-app`, PR cuando se acepte el #59). Al confirmar una muestra con conteo automático, `RoomMuestraRepository.agregarMuestra(muestra, conteoMl)` guarda en **una transacción** la muestra (con `ml_*`), y sus detecciones (`origen` MODELO/OPERARIO, quitadas con `eliminada = true`) **antes** de lanzar la subida | En `NubeSync`: leer `deteccionDao().deMuestra(id)` y las columnas `ml_*`; `ml_editado` ya viene calculado. Sin conteo automático todo queda igual que antes |
| **Lucas** | **Pasos 4 y 5 hechos** en `feature/ml-app` (aún sin PR): `DeteccionEntity` / `DeteccionDao` (`deMuestra`, `reemplazar`, `borrarDeMuestra`), columnas `ml_*` en `MuestraEntity` y Room v8. Detalle en la bitácora (§6) | Para la subida en `NubeSync`: las vigentes son `eliminada = false` y `especie != REFERENCIA`; `origen = OPERARIO` → `agregadaPorOperario` |
| **Todos** | `BuildConfig.CONTEO_ML` existe (true en debug, false en release). Ojo: el APK de GitHub Releases se compila en **debug**, así que ahí quedaría **encendido** | Decidir antes de publicar la v2.0.0 |
| **Todos** | **Protocolo de fotos nuevo** (`instrucciones-ml/equipo.md` §3): luz difusa **desde los dos costados**, nunca solo la del techo; fondo blanco o blanco hueso mate; ninguna concha cortada en el borde; escurrir las mojadas. Imita el montaje que propuso el profesor para Aldemar. También hay una tabla para distinguir chorito y cholga y cuándo usar `duda` | Leer §3 **antes de sacar fotos**. Los PDF de instrucciones que se enviaron antes tienen el protocolo antiguo |
| **Todos** | Foto `_cal` del set de calibre: los 5 medidos en fila, en el orden de la planilla | Ver `equipo.md` §3 |
| **Todos** | `src/revisar_etiquetas.py` (MusselApp-ML) revisa tu lote contra la planilla | Correrlo antes de entregar cada lote (`equipo.md` §4) |
| **Todos** | Lista de la prueba final del 3-dic: [`prueba-final-ml.md`](prueba-final-ml.md) | Revisar qué filas te tocan |
| **Todos** | **Regla del caso ALDEMAR:** el conteo con ML es **experimental** (nunca "cuenta automáticamente"); título "Conteo automático (experimental)" en la app y el portal. Muestreo real: tramo de ~20 cm esparcido en mesa, 100–200 choritos encimados | Ver aviso al inicio de `equipo.md`, `ramon.md` y `jesus.md`; sacar algunas bandejas densas |
| **Todos** | **Pre-etiquetado:** la sección 3b del notebook dibuja los recuadros con el modelo pre-entrenado; en Label Studio solo se corrigen. Bandejas: 2 de 3 de una sola especie y 1 de 3 mezclada (`equipo.md` §3) | Usarlo antes de etiquetar (README de MusselApp-ML) |
| **Todos** | Informe técnico y atlas de chorito/cholga en Drive `MusselApp-ML/referencias/` | Hojear el atlas antes de etiquetar |
| **Lucas** | **Fotos nuevas de Ramón con cholgas (1-dic, noche):** 28 fotos `M106–M110_RO` (5 bandejas, **51 cholgas y 42 choritos**, todas con el cuadrado de 40 mm, hoja A3 mate) + 2 de detalle sin cuadrado (`detalle_RO_01/02`). Subidas a `dataset_v1/subidas_lucas/` con el conteo a mano en `conteos_RO.csv`. model_v2 cuenta bien el total pero **casi no reconoce la cholga** (0–1 por foto) | Pre-etiquetar (sección 3b, `AUTOR = "RO"`), corregir la especie en Label Studio y sumarlas al entrenamiento de `model_v3` |
| **Jesús** | Datos de prueba del emulador corregidos (las detecciones no se subían; conchas ahora 45–75 mm). Revisión de tu rama | `git merge origin/feature/ml-conteo`, `npm run cargar` otra vez y ver "Revisión de Lucas" en `jesus.md` |
| **Ramón** | **Muestras densas necesitan teselado** (foto real de ALDEMAR: 0 detecciones sin teselas, 150 con 3×3). Afecta el tiempo en el teléfono | Ver `ramon.md` paso 10, punto 7 |
| **Ramón** | El modelo tarda ~0,22 s en un PC con XNNPACK (antes decía ~5 s: estaba mal medido). No apagar XNNPACK | Ver `ramon.md` paso 10, punto 5 |
| **Todos** | **El modelo no va en git (1-dic):** `app/src/main/assets/ml/*.tflite` está en `.gitignore` (30 MB). Para compilar con el conteo real hay que bajarlo: `gh release download model-v2 -R lucsaldivia-ux/MusselApp-ML -D app/src/main/assets/ml`. Sin el archivo la app compila igual y la Vista previa no muestra el botón de conteo automático | Bajarlo antes de armar el APK de demo. Lucas: para un modelo nuevo, cambia `archivo` y `version` en `modelo.json` (la app lee el nombre del modelo desde ahí) |
| **Jesús** | **Guion de la demo listo:** [`guion-demo-ml.md`](guion-demo-ml.md) (5 min, quién hace qué, plan B y preguntas probables) y lámina de métricas de model_v2 (te la pasa Lucas) | Ajustarlo a la presentación de mañana miércoles 2 |
| **Ramón** | **PR #62 (Lucas): la subida de `ml` y `detecciones` ya está hecha**, depende de tu #59. Fusiona primero el #59 | Al guardar el conteo, llena en la muestra `ml_total`, `ml_choritos`, `ml_cholgas`, `ml_modelo_version`, `ml_mm_por_px`, `ml_editado` y guarda las detecciones con `deteccionDao().reemplazar(id, …)`. Con eso se sube sola |
| **Ramón** | **Usar model_v2** ([release](https://github.com/lucsaldivia-ux/MusselApp-ML/releases/tag/model-v2)): igual a v1 pero mejor en todo (conteo 6,0 %, chorito 88 %, cholga 15 %). **model_v1 (1-dic):** primer modelo con fotos reales, publicado como pre-release en [MusselApp-ML › model-v1](https://github.com/lucsaldivia-ux/MusselApp-ML/releases/tag/model-v1) (`model_v1.tflite` INT8 30 MB, `labels.txt`, `modelo.json`). Mismo formato que v0 (salidas por posición 0 = puntajes, 1 = cajas). Test: conteo 6,4 % de error, recall chorito 87 %, referencia 100 %; **cholga casi no la reconoce (10 %)** | Reemplazar el v0 en `assets/`, medir el tiempo en el teléfono (meta ≤ 1,5 s) y mostrar el conteo como **experimental**: el operario corrige la especie |
| **Todos** | **Fotos de Ramón (29-nov):** 89 en `crudas/` como `M100–M105_RO` (6 bandejas, **todas con el cuadrado de 40 mm**, fondo blanco; M102–M105 densas). Pre-etiquetadas en `preetiquetas/tareas_RO.json`. Algunas conchas con **costillas radiales = cholga** (M101–M104): quedaron como chorito y hay que cambiarlas en Label Studio | **Ramón:** llenar la planilla (choritos y cholgas a mano por bandeja). Todos: al etiquetar, revisar especie concha por concha |
| **Todos** | **Primeras fotos del dataset (28-nov):** 75 de Jesús en `crudas/` como `M001–M035_JC` (solo choritos, sin referencia). **Faltan cholgas** y fotos con el cuadrado de 40 mm. Jesús y Ramón son editores del Drive `MusselApp-ML` | Subir fotos nuevas a `dataset_v1/subidas_lucas/` y avisar. Prioridad: **bandejas de cholgas** con referencia |
| **Ramón y Jesús** | PR #55 fusionado: `Calibre.kt`, `SalidaRfDetr.kt` y `ResultadoMlNube.kt` ya están en la rama base | `git merge origin/feature/ml-conteo` en tu rama |

## 1. Dónde está cada cosa

| Qué | Dónde |
|---|---|
| Plan, calendario y contrato | `docs/plan-fase-final.md` |
| Instrucciones por persona | `docs/instrucciones-ml/` (`equipo.md`, `ramon.md`, `jesus.md`, `lucas.md`) |
| Reglas para la IA | `CLAUDE.md` (raíz) |
| Código ya hecho de Lucas (calibre, post-proceso del modelo, formato para Firestore, reglas) | Ya en `feature/ml-conteo` (PR #55, fusionado) |
| Entrenamiento (notebook, split, dataset sintético, contrato del `.tflite`, `validar_calibre.py`, `evaluar_tflite.py`) | https://github.com/lucsaldivia-ux/MusselApp-ML |
| Modelo de prueba para integrar la app | Release `model-v0-sintetico` de MusselApp-ML |
| Datos de prueba para el portal (emulador) | `scripts/datos-prueba-emulador/` (`npm run cargar`; supervisor RUT 22.222.222-2, PIN 1234, solo en el emulador) |
| Fotos, etiquetas y checkpoints | Drive `MusselApp-ML` (`dataset_v1/crudas`, `dataset_v1/etiquetas`, `checkpoints`, planilla `planilla_fotos`) |

## 2. Estado por paso

| Paso | Qué | Quién | Estado |
|---|---|---|---|
| 0 | Respaldo de Firestore | Lucas | Script listo; falta que Lucas genere la clave y lo ejecute |
| 1–2 | Fotos y etiquetado | Los 3 | En `crudas/`: Jesús 75 (M001–M035_JC, solo choritos, sin referencia) y Ramón 89 (M100–M105_RO, **con referencia**, algunas cholgas). Todas pre-etiquetadas. **Planilla de Ramón llena (1-dic): 281 choritos y 33 cholgas.** Falta: corregir en Label Studio y más cholgas. Lucas: pendiente |
| 3 | Split sin fuga + notebook | Lucas | Listo y probado con datos sintéticos. Falta correrlo con fotos reales |
| 3a | Pre-entrenar con datos públicos | Lucas | **Hecho** (25-nov): pesos en Drive `checkpoints/preentreno_externo/checkpoint_best_total.pth`; la sección 4 los usa sola |
| 4 | Detector simulado + `CONTEO_ML` | Ramón | **Hecho** en `feature/ml-app` (5 pruebas unitarias). PR #59 en revisión |
| 5 | Room 7 → 8 | Ramón | **Hecho** en `feature/ml-app`. Pruebas instrumentadas compilan; las corre el CI. PR #59 en revisión |
| 6 | Pantalla de revisión | Ramón | **Hecho**, PR #60 en revisión (20 pruebas unitarias nuevas). Prueba de interfaz compilada, sin correr (sin emulador) |
| 7 | `Calibre.kt` + medición de su error | Lucas | **Hecho** (PR #55). `validar_calibre.py` listo; espera las fotos `_cal` |
| 8 | Reglas `ml`/`detecciones` + formato para Firestore | Lucas | **Hecho** (PR #55) y subida en `NubeSync` (PR #62, espera el #59) |
| 9 | Entrenar `model_v1` y go/no-go | Lucas | Pipeline probado. `evaluar_tflite.py` mide el `.tflite` de la app contra las metas. Espera las fotos etiquetadas |
| 10 | `DetectorLiteRt` | Ramón | **Hecho y fusionado (#63).** Funciona en el A33 (LiteRT 1.4.2, `model_v2`): 0,7–0,8 s por conteo (1,2 s el primero; medido con v1, v2 tiene la misma arquitectura y tamaño). Teselado: decidir con Lucas (densas cuentan de menos) |
| 11 | Portal: tarjeta, histograma y recuadros | Jesús | **Hecho** en `feature/ml-portal` (pasos 1 a 6 y ajustes de la revisión de Lucas, 1-dic). Probado en el emulador. Falta el PR hacia `feature/ml-conteo` |
| 12 | Prueba final, `main` y `v2.0.0` | Los 3 | Jue 3 dic |

## 3. Piezas ya hechas que los demás usan (PR #55)

El PR #55 se fusionó el 25-nov: estos archivos ya están en `feature/ml-conteo`. Para tenerlos en tu rama:
`git fetch origin && git merge origin/feature/ml-conteo`.

> **`main` ya tiene `feature/ml-conteo` (PR #56, fusionado por error el 25-nov).** No se publicó nada y la app se
> comporta igual (el código nuevo aún no se usa). Se decidió **no revertirlo**: revertir una fusión complica la
> fusión final. Sigue valiendo: **ningún PR hacia `main`** hasta el paso 12.

| Archivo | Para qué sirve | Quién lo usa |
|---|---|---|
| `data/ml/SalidaRfDetr.kt` | `decodificar(cajas, puntajes, columnas = 4)` convierte la salida del `.tflite` en `CajaDetectada(clase, confianza, x, y, ancho, alto)` normalizadas 0..1, ya con umbral (0,40) y sin duplicados. `etiqueta(clase, labels)` da `chorito`, `cholga` o `referencia` | Ramón, paso 10 |
| `data/ml/Calibre.kt` | `mmPorPixel(anchoRefPx, altoRefPx)` con el recuadro de la referencia (null si no es cuadrado); `largoMm(luminancia, ancho, alto, mmPorPixel)` mide una concha dentro de su recuadro (luminancia 0..255 del recorte); `esBorrosa(...)` avisa si la foto está desenfocada; `ResumenCalibre.de(largos)` da promedio, mínimo, máximo y rangos de 5 mm | Ramón, paso 6 (calcular `mm` de cada detección) |
| `data/nube/ResultadoMlNube.kt` | `aCampos(version, detecciones, mmPorPx, editado)` arma `ml` y `detecciones` con el formato del contrato | Lucas, en `NubeSync` |
| `data/nube/ProteccionDictamen.kt` | Si la muestra ya tiene dictamen, el teléfono no reescribe `ml` ni `detecciones` | Automático |
| `firestore.rules` | Acepta y valida `ml` (conteos 0..2000) y `detecciones` (máx. 600). **No publicadas** | Todos (emulador) |

## 4. Datos verificados del modelo (no adivinar)

- Modelo: **RF-DETR Nano** (Apache 2.0), `rfdetr==1.12.0`. Se cambió desde MediaPipe Model Maker porque no instala en Colab.
- Entrada `[1, 384, 384, 3]` **float32**: RGB `/255` y luego `(x − [0.485, 0.456, 0.406]) / [0.229, 0.224, 0.225]`.
- Salida 0 = puntajes `[1, 300, 4]` (logits; columnas **0 = chorito, 1 = cholga, 2 = referencia, 3 sin uso**).
  Salida 1 = cajas `[1, 300, 4]` como `cx, cy, w, h` normalizadas 0..1. En INT8 no tienen nombre: **tomarlas por posición**.
- El `.tflite` INT8 pesa ~30 MB.
- Con `foto_prueba_sintetica.jpg`, el modelo de prueba encuentra 28 de 28 individuos con la especie correcta.

## 5. Decisiones abiertas

- Teléfono de prueba para medir el tiempo de inferencia (meta ≤ 1,5 s). En PC con XNNPACK el INT8 tarda 0,22 s, así
  que la meta se ve alcanzable.
- Ver también `plan-fase-final.md` §10.

## 6. Bitácora

Formato: `### AAAA-MM-DD · Nombre` y debajo qué se hizo, qué quedó pendiente y cualquier sorpresa.

### 2026-11-25 · Lucas
- Rama `feature/ml-conteo` con el plan, `CLAUDE.md` e instrucciones por persona. Repo MusselApp-ML y Drive compartidos.
- Script de respaldo de Firestore (`scripts/respaldo-firestore/`).
- PR #55: `Calibre.kt`, `SalidaRfDetr.kt`, `ResultadoMlNube.kt`, `ProteccionDictamen` y reglas para `ml`/`detecciones`.
  224 pruebas unitarias y 27 de reglas en verde; CI en verde.
- Notebook de RF-DETR probado de punta a punta (entrenar, reanudar, evaluar, exportar a TFLite) con un dataset sintético.
  Publicado `model-v0-sintetico` para que Ramón integre la app sin esperar el modelo real.
- **Sorpresa:** al principio supuse que la columna 0 del modelo no se usaba; con un modelo exportado se vio que es
  chorito. Ya corregido en el código, el notebook y las instrucciones.
- Pendiente: generar la clave y correr el respaldo; descargar el dataset público; subida en `NubeSync`.
- Decisión: el PR #55 lo revisan y fusionan Jesús o Ramón cuando terminen su parte. Lo que sigue de Lucas
  (subida en `NubeSync`, `model_v1`) irá en PR nuevos.

### 2026-11-25 (tarde) · Lucas
- `scripts/datos-prueba-emulador/`: carga 6 muestras con `ml` y `detecciones`, fotos dibujadas con los recuadros
  calzando y un supervisor de prueba. Probado: el portal (con `useEmulator`) entra y muestra las 6, y los recuadros
  calzan con las conchas.
- **Sorpresa:** `firebase.json` no tenía configurado el emulador de Auth, así que no arrancaba y el portal no podía
  iniciar sesión. Agregados los puertos de Auth (9099) y Hosting (5000). Además, el emulador debe iniciarse con
  `--project musselapp-demo` (el `projectId` del portal); `jesus.md` decía otro nombre.
- `ramon.md`: orden sugerido si tiene pocos tokens (pasos 4 y 5 primero).

### 2026-11-25 (noche) · Lucas
- **Cambio de protocolo (avisar a todos):** el set de calibre lleva una foto extra `_cal` con solo los 5 individuos
  medidos, en fila de izquierda a derecha en el orden de la planilla. Ver `instrucciones-ml/equipo.md` §3.
- MusselApp-ML: `src/validar_calibre.py` mide el error del calibre (meta ≤ 3 mm) con el mismo cálculo de la app.
  Autoprueba con fotos dibujadas: error máximo 0,3 mm.
- **Sorpresa:** si una concha vecina asoma en el recuadro, el largo salía inflado (+3,1 mm). `Calibre.kt` ahora mide
  solo la mancha oscura más grande (commit en `feature/ml-reglas`, PR #55; 225 pruebas en verde).
- **Sorpresa 2:** RF-DETR lee las fotos sin aplicar la rotación EXIF, pero Label Studio etiqueta la foto ya girada:
  con fotos verticales del celular las etiquetas quedarían corridas. El notebook ahora endereza cada foto al
  prepararla y avisa si un tamaño no calza. Lo mismo vale para la app (nota en `ramon.md`, paso 10).

### 2026-11-25 · Jesús
- Rama `feature/ml-portal` creada desde `feature/ml-conteo`.
- Paso 1: el portal usa el emulador de Firestore (8080) y Auth (9099) solo en `localhost`/`127.0.0.1`. Probado con los
  datos de Lucas: entra con el supervisor de prueba y muestra las 6.
- Paso 3: `normalizar()` lee `ml` (por defecto `null`) y `detecciones` (por defecto `[]`). Se descartan detecciones con
  especie distinta de `C`/`K` o recuadro inválido; `mm` ≤ 0 cuenta como sin medida.
- Paso 4: tarjeta "Conteo automático" en el detalle (columna de la foto): choritos y cholgas con %, barra de proporción,
  calibre promedio, mínimo, máximo y cantidad medida por especie (desde `detecciones[].mm`), aviso si `ml.editado` con las
  agregadas a mano (`o: "O"`) y versión del modelo. Sin `mm` dice que faltó la referencia. Una muestra sin `ml` no cambia.
- Paso 5: histograma de calibres dentro de la tarjeta (Chart.js, `g-calibres`): rangos de 5 mm de 30 a 95, choritos
  `#0F766E` y cholgas `#C76C05`. Agrega "<30" y "≥95" solo si hay individuos fuera; no aparece si nada trae `mm`.
- **Aviso para Lucas:** en `scripts/datos-prueba-emulador/cargar.mjs` (línea 166) `detecciones: b.dets` quedó dentro de
  un comentario y no se sube; corregido solo en la copia local de Jesús, sin commit.
- Paso 6: interruptor "Ver detecciones" sobre la foto del detalle y `<canvas>` con los recuadros (chorito verde, cholga
  ámbar, agregados por el operario con línea punteada). Con `object-fit: cover` se calcula la parte visible de la foto
  (escala = máx(ancho/anchoNatural, alto/altoNatural) y centrado) antes de dibujar; en "Ampliar" se usa `contain` y la
  foto se ve entera con los mismos recuadros. Se redibuja al cambiar el tamaño de la ventana. Probado con una foto
  16:9 en el marco 4:3: los recuadros calzan en ambas vistas, en computador y celular.
- Pendiente: probarlo en el emulador y abrir el PR hacia `feature/ml-conteo`.

### 2026-11-25 (después de mediodía) · Lucas
- Jesús encontró un error en `scripts/datos-prueba-emulador/cargar.mjs`: `detecciones` había quedado dentro de un
  comentario y no se subía (por eso su portal decía "Sin calibre"). Corregido. Además, las conchas dibujadas medían
  ~27 mm y quedaban fuera del histograma (30–95 mm): ahora miden 45–75 mm, cada foto tiene su escala (como en la
  realidad) y la referencia va arriba a la derecha (a la izquierda la tapaba el botón "Ver detecciones").
  Probado con el portal de `feature/ml-portal` en el emulador: tarjeta, histograma, aviso de corrección y recuadros OK.
- PR #55 fusionado por Jesús en `feature/ml-conteo`. PR #56 (`feature/ml-conteo` → `main`) fusionado por error;
  no se revierte (ver §3). `CLAUDE.md` ahora lo dice explícito.
- MusselApp-ML: `src/evaluar_tflite.py` mide el `.tflite` (el archivo que corre en el teléfono) contra las metas del
  go/no-go, con el mismo pre y post-proceso que la app; compara INT8 con FP16/FP32 y exporta predicciones COCO para
  `validar_calibre.py`. Con `model-v0-sintetico`: INT8 error de conteo 1,4 %, recall de chorito 98,3 %, confusión 0 %.
- **Sorpresa:** en Windows, el intérprete de `ai-edge-litert` corre sin XNNPACK: 2,5–5 s por foto en vez de 0,22 s, y
  con el FP16 daba resultados erróneos. El "~5 s en PC" que decía `ramon.md` venía de ahí; corregido. En Android
  XNNPACK viene activo por defecto (no apagarlo).

### 2026-11-25 (tarde) · Lucas
- Protocolo de fotos y etiquetado actualizado en `equipo.md` con el montaje que propuso el profesor (cámara a 90°,
  luz difusa a ambos lados, fondo blanco mate, borde libre, separadas) y con el informe técnico y el atlas de Lucas
  (luz de costado para ver las costillas, color de la cholga chica, contorno, casos para `duda`). PDF en Drive
  `MusselApp-ML/referencias/`.
- En Aldemar se acordó bandeja blanco hueso y muestreo **por kilo**. Contar por kilo sería un campo nuevo: queda para
  después de esta fase (anotado en `plan-fase-final.md` §10).
- MusselApp-ML: `src/revisar_etiquetas.py` (compara cada lote con la planilla: faltantes, sin referencia, duplicados,
  exceso de `duda`, nombres, fotos `_cal`). Autoprueba OK. Licencia del dataset de Stephen confirmada: CC BY 4.0.
- `docs/prueba-final-ml.md`: lista de la prueba del 3-dic por bloques (app sana, conteo, sincronización, portal,
  demo, publicación) con responsable.
- Revisada la rama `feature/ml-portal`: funciona con los datos de prueba; notas para Jesús en `jesus.md`.
- Nueva sección "Novedades" al inicio de este archivo y `CLAUDE.md` pide leerla primero.

### 2026-11-25 (atardecer) · Lucas
- El pre-entrenamiento del notebook dependía de la sección 2 (que exige nuestras etiquetas) y usaba las 3 clases del
  dataset de Stephen. Ahora la sección 3 corre sola y `src/preparar_externo.py` deja solo la clase mejillón.
- Probado en CPU con un export falso al estilo Roboflow: pre-entreno de 1 clase → entrenamiento de 3 clases desde esos
  pesos → predicción con chorito, cholga y referencia. RF-DETR amplía la capa de clases solo (avisa con un WARNING).
- `lucas.md`: lista de lo que Lucas hace al llegar a casa (respaldo, dataset, pre-entreno en Colab, referencia, fotos).
- Recomendado: un entrenamiento de ensayo el dom 29 o lun 30 con el primer lote etiquetado, para no descubrir
  problemas recién el mar 1.

### 2026-11-25 (noche) · Lucas
- **Pre-entrenamiento hecho** en Colab (T4) con el dataset "mussel" de Stephen (CC BY 4.0), solo la clase mejillón:
  400 fotos de entrenamiento, 50 de validación, 51 de prueba. 15 épocas en ~13 minutos (no 1–2 horas).
  Validación: mAP@50 0,97, mAP@50:95 0,88, mAR 0,96. Pesos en Drive `checkpoints/preentreno_externo/`.
- **Sorpresa:** el export de Roboflow trae solo `train/`; `preparar_externo.py` ahora lo separa en 80/10/10.
- No se usaron fotos de cholgas cocidas: el modelo debe aprender conchas crudas, cerradas y sueltas.
- La pauta de la EFT (esta fase) aún no existe; las de las evaluaciones 4 y 5 pedían defensa individual y una
  modificación en vivo (ejemplo: campo "peso de muestra"). Conviene que cada uno pueda explicar la parte ML.
- **Pre-etiquetado** (`src/preetiquetar.py` + sección 3b del notebook): el modelo pre-entrenado dibuja las conchas, un
  detector clásico la referencia, y la especie sale de la planilla si la bandeja es de una sola especie. Exporta
  tareas para Label Studio. Probado en Colab con 4 fotos reales de cholgas (en olla): acercamientos perfectos; en
  montones propone ~10 de ~20 con umbral 0,15–0,20. **Falta probar** la importación en Label Studio.
- Protocolo: 2 de cada 3 bandejas de una sola especie (se pre-etiquetan con especie) y 1 de 3 mezclada.
- Informe de Lucas sobre el caso ALDEMAR (desde el AVA): el caso **prohíbe afirmar conteo automático real**; el ML va
  como "conteo experimental de imágenes", con corrección del operario y su error contra conteos a mano. Agregado a
  `equipo.md`, `ramon.md`, `jesus.md` y al plan.
- El muestreo real es un tramo de ~20 cm de cuerda esparcido en una mesa (en las fotos del caso, metálica) con 100–200
  choritos encimados. El protocolo ahora pide algunas bandejas densas. Las **14 fotos reales** de la carpeta del
  profesor serán la **prueba externa** (paso 9a de Lucas); no están en el Drive del equipo todavía.

### 2026-11-25 (noche, más tarde) · Lucas
- Las **14 fotos reales del caso ALDEMAR** ya están en Drive `dataset_v1/aldemar_terreno/`. Qué son:
  1 muestra completa amontonada sobre bandeja blanca (~200+ choritos), 2 fotos de los **30 medidos en filas** (una con
  regla), 9 de un chorito en el **pie de metro**, 1 con 2 choritos y 1 del **cuaderno de terreno**:
  "Línea PT=2 = 207 · N choros = 282 · medidos 30 · N cholgas = 10" y 30 largos (≈ 29–44 mm, promedio ≈ 35 mm; lectura
  a mano de la letra, revisar). O sea: cuentan todo, separan cholgas, y miden 30 en fila: igual a nuestra foto `_cal`.
- Pre-etiquetado sobre ellas: los 30 en fila salen exactos; la muestra densa da **0 sin teselas y 150 con 3×3**.
  Agregado `--teselas` (con la foto completa y descarte de pedazos de conchas cortadas). Ver README de MusselApp-ML.
- **Riesgo nuevo:** el teléfono también necesitará teselar las muestras densas (más tiempo). Se decide el mié 2.
- Los choritos del caso son chicos (≈ 29–44 mm): el histograma del portal (30–95 mm) igual sirve; el `<30` existe.

### 2026-11-25 (noche) · Ramón
- **Paso 4** (`feature/ml-app`): `Deteccion.kt` (`Especie`, `Deteccion`, `ResultadoDeteccion`), `DetectorMuestra`,
  `DetectorSimulado` (36 choritos + 4 cholgas + referencia; siempre igual para el mismo tamaño de foto; la referencia
  es cuadrada **en píxeles** para que `Calibre.mmPorPixel` la acepte). `BuildConfig.CONTEO_ML` true en debug y false
  en release (verificado en el `BuildConfig` generado). `AppContainer.detector`; ninguna pantalla lo usa todavía.
- **Paso 5:** Room 7 → 8 con el SQL de `ramon.md` tal cual. `DeteccionEntity` + `OrigenDeteccion` (`MODELO`,
  `OPERARIO`), `DeteccionDao` con `insertar`, `deMuestra`, `borrarDeMuestra` y `reemplazar` (transacción, para
  volver a contar). Seis columnas `ml_*` en `MuestraEntity`, con valores por defecto: el código existente no cambia.
- Pruebas: `./gradlew assembleDebug testDebugUnitTest compileDebugAndroidTestKotlin` en verde, **230 unitarias**
  (225 + 5). La migración se comparó en SQLite contra `schemas/8.json`: columnas, tipos, valores por defecto,
  claves foráneas e índices iguales. `MigracionesTest.de7a8_…` y `DeteccionDaoTest` (4) **compilan y no se han
  corrido aquí** (sin emulador; no en teléfonos personales): las corre el job "instrumentadas" del CI.
- PR #57 (mensajes al sincronizar) y #58 (no volver a pedir el tramo) abiertos hacia `feature/ml-conteo`. **#58 debe
  entrar antes del paso 6**: toca `ConteoSobreFoto.kt` y `VistaPreviaScreen.kt`.
- Pendiente: paso 6 (sáb 28 – lun 30), fotos para el vie 27.

### 2026-11-28 · Lucas
- Fotos de la feria (26-nov): montones en puestos, con personas y letreros. **No van al dataset**; sirven solo como
  referencia de especie (letreros "choritos" / "cholga").
- Fotos de **Jesús** (28-nov, subidas a `dataset_v1/subidas_lucas/`): **100 fotos**. Descartadas 20 borrosas y 5
  repetidas o casi iguales → **75 útiles**, agrupadas en **35 bandejas** (por parecido de imagen) y copiadas a
  `dataset_v1/crudas/` como `M001_JC_01.jpg` … `M035_JC_02.jpg` (el número final es la foto dentro de la bandeja).
  Paño blanco, desde arriba, mucho fouling, separadas y densas. **Solo choritos** (confirmado). Ninguna trae el
  cuadrado de 40 mm: sirven para contar y especie, **no para calibre**. Conteo a mano: no hay; se cuenta al etiquetar.
- Ojo: muchas fotos de una misma bandeja son las mismas conchas reordenadas. Al separar train/valid/test, **toda la
  bandeja va al mismo lado** (si no, el test sale optimista). La prueba externa siguen siendo las 14 fotos de ALDEMAR.
- Corrección: una entrada anterior de hoy las llamó "M200–M208 de Lucas" (13 copias); estaban mal atribuidas y se
  borraron. Las fotos son de Jesús.
- Jesús y Ramón ya son editores de toda la carpeta `MusselApp-ML` del Drive: pueden subir directo a `subidas_lucas/`
  (o a una carpeta con su nombre) y avisar.
- Para pre-etiquetarlas: sección 3b con `AUTOR = "JC"`, `--especie chorito` y `TESELAS = 3` en las bandejas densas.
- **Pre-etiquetado hecho (Colab, T4, ~3 min):** las 75 fotos de Jesús con `AUTOR = "JC"`, `TESELAS = 3` y
  `--especie chorito`. Salida en Drive `dataset_v1/preetiquetas/tareas_JC.json` (3091 recuadros; mediana 32 por
  foto, de 16 a 85) y vistas previas en `preetiquetas/vista/`. Revisión a ojo: bandeja separada (M027, 16 conchas)
  **exacta**; bandeja densa (M002_JC_05, 85) encuentra casi todas pero con **recuadros repetidos y algunos corridos**:
  en Label Studio, en las densas, borrar duplicados y ajustar bordes con calma. Ninguna trae referencia (esperado).
- **Falta lo más importante: cholgas.** Sin ellas el modelo no aprende a distinguir especies.

### 2026-11-29 · Ramón
- **Fotos subidas** a Drive `dataset_v1/subidas_lucas/`: **89 fotos**, bandejas **M100–M105_RO**, todas con el
  cuadrado de 40 mm (hecho a mano en cartulina negra, comprobado con regla), cámara del iPhone en JPG, desde arriba,
  sobre fondo blanco. M100: esparcidas, casi solo choritos. M101: en filas, mezcladas con cholgas. M102–M104:
  montones densos (como en ALDEMAR). M105: densas algo más esparcidas.
- Se descartaron 16 antes de subir (concha cortada en el borde, fotos inclinadas, primeros planos sin referencia).
- Ojo para el split: son **ráfagas** (muchas casi iguales) y **todas las bandejas son del mismo lote de conchas**:
  conviene dejarlas juntas del mismo lado. En algunas se ve el borde del congelador.
- Conteo a mano por bandeja en `planilla_fotos`: pendiente (si no, se cuenta al etiquetar).
- `feature/ml-app` al día con `feature/ml-conteo` (conflicto solo en esta bitácora; se dejaron ambas entradas).
  Pruebas: 235 unitarias en verde. PR de los pasos 4 y 5 aún sin abrir.

### 2026-11-30 · Lucas
- **Fotos de Ramón:** 89 (M100–M105_RO, subidas el 29-nov con el nombre del protocolo), muy buenas: fondo blanco, luz
  pareja y **cuadrado de 40 mm en todas**. M100–M101 separadas (~30 conchas), M102–M105 amontonadas (~55–70). En
  M101–M104 se ven algunas conchas con costillas radiales (cholga). Ramón no llenó la planilla. Copiadas a `crudas/`.
- **Pre-etiquetado** (Colab, `AUTOR = "RO"`, `TESELAS = 3`, `--especie chorito`): `preetiquetas/tareas_RO.json`,
  4727 recuadros (mediana 57 por foto). Conteos estables dentro de cada bandeja (M100: 28–32; M104: 65–73).
- **Arreglo en `preetiquetar.py`** (MusselApp-ML c005b61): el cuadrado de Ramón es gris oscuro y recortado a mano;
  el detector exigía luminancia ≤ 90 y relleno ≥ 0,90 y lo encontraba en 43 de 89. Ahora prueba umbrales 90/110/130
  y relleno ≥ 0,85 (una concha llega a ~0,78): **83 de 89**, y 0 falsos en las 75 fotos de Jesús (que no tienen cuadrado).
- **Label Studio local** (Lucas): instalado en un venv aparte (`label-studio` 1.23 necesita `sentry-sdk<3`, si no, no
  arranca). Proyecto "Choritos JC" con las 75 fotos de Jesús y sus predicciones importadas (fotos servidas desde
  `C:\MusselApp-fotos\fotos`). Proyecto "Choritos RO" con las 89 de Ramón (bajadas en 6 zips por bandeja, `preetiquetas/RO_M10x.zip`) también importado y revisado: recuadros y referencia calzan.
- Pendiente: que Ramón llene la planilla; corregir etiquetas (las densas toman tiempo); cholgas siguen siendo pocas.
- **Etiquetado (Label Studio, proyecto "Choritos RO"):** **M100 (15 fotos) y M101 (7) entregadas**, 22 de 89.
  M100: 29 conchas (28 desde la foto 12), siempre **3 cholgas** + referencia. M101: 26 conchas, **4 cholgas**,
  1 muy cubierta de fouling que Lucas confirmó como chorito (22 choritos) + referencia.
  Errores típicos del pre-etiquetado que hubo que corregir: concha partida en dos recuadros (mitad y mitad),
  recuadro que corta la punta de la concha, pedazos sueltos, un recuadro que tomaba 2 conchas y el cuadrado de 40 mm
  marcado como "chorito". En Label Studio los recuadros se borran con **Backspace** (no con Supr).
- **M102 (densa, 55 conchas, 4 cholgas):** fotos 1–16 entregadas (13–15: 54, una queda tapada). Total: **38 de 89**
  fotos de Ramón. En las densas el pre-etiquetado falla mucho más: en cada foto hubo 3–7 conchas partidas en dos,
  1–3 recuadros que tomaban 2 conchas, 0–3 conchas sin recuadro y 2 fotos sin cuadrado detectado.
- M102 fotos 17–19 saltadas (primer plano, recuadros inservibles). **M103 completa (26 fotos)**: ~50–53 conchas
  visibles por foto, 3–4 cholgas (en algunas fotos una cholga queda tapada). Total Ramón: **64 de 89** entregadas.
- **2026-12-01 · Ramón completo:** M104 (10 fotos, ~62 conchas, **2 cholgas**) y M105 (12 fotos, ~65 conchas,
  **3 cholgas**) entregadas. Proyecto "Choritos RO": **86 fotos etiquetadas + 3 saltadas**, 3918 choritos,
  290 cholgas y 86 referencias. Export COCO en el PC de Lucas: `C:\MusselApp-fotos\etiquetas_RO_coco.json`
  (falta subirlo a Drive `dataset_v1/etiquetas/`; el conector de Drive no sube archivos de ese tamaño).
- **Jesús (75 fotos):** limpieza automática de las pre-etiquetas (se quita el recuadro de menor puntaje cuando dos
  se solapan > 60 %). Entregadas las **46 fotos espaciadas (≤ 40 conchas)**; las **29 densas** (60–85 conchas en paño
  arrugado) se saltaron: corregirlas a mano no cabía en el plazo y con errores ensucian el entrenamiento.
- **Entrenamiento model_v1 (1-dic, PC de Lucas, GTX 1650 4 GB):** Colab sin GPU (cuota gratis agotada), así que se
  entrenó local (torch 2.14.1+cu130 en `venv-train`). Dataset: 132 fotos / 5538 recuadros, separado por bandeja:
  train 93 · valid 18 (M100, M012, M013, M017) · test 21 (M101, M104, M007, M014, M023), con cholgas y referencia en
  valid y test. RF-DETR Nano desde pesos COCO, 40 épocas, batch 2 × 4. ~1 min por época.
  Archivos en `C:\MusselApp-fotos\` (dataset/, entreno_v1/, export_v1/, scripts *_v1.py).
- **Resultado model_v1 (test, 21 fotos, mismo post-proceso que la app, `evaluar_tflite.py`):**

  | Métrica | Meta | INT8 (app) | FP16 |
  |---|---|---|---|
  | Error medio del conteo | ≤ 10 % | 6,4 % ✓ | 4,6 % ✓ |
  | Recall de chorito | ≥ 85 % | 87,2 % ✓ | 89,7 % ✓ |
  | Confusión de especie | ≤ 10 % | 5,7 % ✓ | 5,6 % ✓ |
  | Recall de cholga | — | 10,4 % ✗ | 10,4 % |
  | Referencia encontrada | — | 100 % | 100 % |
  | Tiempo en PC (XNNPACK) | — | 220 ms | 211 ms |

  mAP@50 PyTorch en test 0,761 (mAP@50:95 0,651). **Go para el conteo; no-go para la especie**: en M101 las 4 cholgas
  salen como chorito. Causa: pocas cholgas en el entrenamiento (197 recuadros de 3 bandejas). En la app y la demo:
  "Conteo automático (experimental)" y el operario corrige la especie (plan B parcial). Calibre: sin medidas a mano
  de Ramón, `validar_calibre.py` no se pudo correr; `pred_v1_int8.json` queda listo para cuando estén.
- Publicado como pre-release `model-v1` en MusselApp-ML (INT8 + labels.txt + modelo.json).
- Pendiente: Ramón integra v1 y mide tiempo en teléfono; más fotos de cholga si hay tiempo (reentrenar toma ~45 min
  en la GTX 1650 del PC de Lucas, script `C:\MusselApp-fotos\entrenar_v1.py`); subir `etiquetas_coco.json` a Drive.
- **model_v2 (1-dic):** mismo dataset con las 54 fotos de train que tienen cholga repetidas ×4; 20 épocas (~55 min).
  Test INT8: conteo 6,0 %, recall chorito 88,3 %, confusión 5,5 %, **recall cholga 14,6 %** (v1: 10,4 %), referencia
  100 %, mAP@50 0,783. Mejor que v1 en todo → publicado como pre-release `model-v2`; **es el que va en la app**.
  La cholga sigue débil: hacen falta más fotos de cholga (no más repeticiones).
- Revisado el PR #59 de Ramón (Room v8, `CONTEO_ML`, detector simulado): migración 7→8 solo agrega columnas y tabla,
  con prueba de `MigrationTestHelper`; `CONTEO_ML = false` en release; CI en verde. Sin observaciones.
- Revisado el PR #61 de Jesús (portal): sin conflictos, CI verde, JS sin errores de sintaxis. Lo fusiona Jesús.
- **PR #62 (`feature/ml-sync`, parte de `feature/ml-app`):** `ResultadoMlNube.desdeLocal` + `NubeSync(camposMl)` +
  una línea en `AppContainer`. Sube `ml`/`detecciones` solo con `CONTEO_ML` y si `ml_total` no es null; sin las
  detecciones eliminadas ni la referencia. 237 pruebas en verde. Las reglas no cambian; localmente no se pudieron
  correr porque `firebase-tools` ahora pide Java 21 (este PC tiene 17): las corre el CI.

### 2026-12-01 · Jesús

- `git merge origin/feature/ml-conteo` en `feature/ml-portal` (trae el #59 y la bitácora; sin conflictos: nadie más toca `web-supervisor/index.html`).
- Ajustes de la revisión de Lucas en la tarjeta del detalle (`conteoMlHtml`):
  - Título **"Conteo automático (experimental)"** (regla del caso ALDEMAR).
  - **Plan B:** si todas las detecciones traen `o: "O"`, la tarjeta se titula **"Conteo asistido"**, dice "individuos marcados" y no muestra el aviso "agregó N a mano".
  - Los dos porcentajes suman siempre 100 (se redondea el de choritos y el de cholgas es el resto).
  - Opcional hecho: línea "Bajo talla mínima legal" por especie (chorito < 50 mm, cholga < 70 mm), calculada desde `detecciones[].mm`. Solo aparece si hay medidas.
- La tarjeta experimental se destaca: cabecera ámbar con la insignia **EXPERIMENTAL**. El texto accesible sigue siendo "Conteo automático (experimental)". En "Conteo asistido" no aparece.
- Probado en el emulador con `npm run cargar` (P001 a P006) y en una copia local con datos inyectados (todo `o: "O"`; 1 chorito + 2 cholgas → 33 % + 67 %). Sin errores en la consola.
- Pendiente: abrir el PR hacia `feature/ml-conteo` (no a `main`). El miércoles, presentación y guion de la demo con las métricas de `model_v1`.
- **Presentación adelantada al miércoles 2.** Integración local (rama `integracion`, sin subir) de `feature/ml-conteo`
  + #60 (revisión) + #62 (subida) + #63 (DetectorLiteRt con model_v2): sin conflictos, `assembleDebug
  testDebugUnitTest` en verde con **267 pruebas**. La revisión guarda `ml_*` y las detecciones, NubeSync las sube y el
  portal las muestra: el circuito queda completo en código.
- APK de demo con `model_v2.tflite` adentro: `C:\MusselApp-fotos\demo\MusselApp-demo-ml.apk` (80 MB, debug, CONTEO_ML encendido).
- No se pudo probar en el emulador Android de este PC (sin aceleración por hardware). **Ramón lo prueba en el teléfono
  de prueba** (foto → recuadros y tiempo → corregir especie, quitar y agregar → guardar → portal) y, si sale bien,
  fusiona #60, #62 y #63 en ese orden.

### 2026-12-01 · Ramón
- **Planilla `planilla_fotos` llena** para M100–M105 (conteo a mano marcando cada concha sobre una foto):
  M100 26+3, M101 22+4, M102 51+4, **M103 58+8**, M104 61+7, M105 63+7 (choritos + cholgas; 281 + 33 en total).
  Ojo Lucas: en M103 hay **8 cholgas**; la bitácora del 30-nov dice 3–4 en las fotos 1–17, puede que algunas hayan
  quedado como chorito. En M103 hay 4 choritos casi tapados (solo se ve un borde).
- **Paso 6 hecho** en la rama nueva `feature/ml-revision` (sale de `feature/ml-app`, porque necesita Room v8):
  - `data/ml/RevisionConteo.kt` (Kotlin puro): detecciones en revisión, tocar = chorito → cholga → quitar, mantener
    presionado = agregar de la especie elegida (tamaño típico de las detectadas), deshacer, totales, por metro (las
    cholgas pueden ser 0) y avisos ("Revisa el conteo" con confianza promedio < 0,55 o sin referencia; foto inclinada;
    foto borrosa). Las del modelo que se quitan quedan con `eliminada = true`; las agregadas a mano y luego quitadas se borran.
  - `data/ml/AnalisisFoto.kt`: corre el detector en `Dispatchers.Default`, mm por píxel con la referencia más segura,
    largo de cada concha con `Calibre.largoMm` (recorte en luminancia) y `Calibre.esBorrosa` sobre la foto.
  - `ui/muestra/ConteoAutomaticoSobreFoto.kt`: pantalla "Conteo automático (experimental)" con zoom, recuadros y puntos
    (chorito `#0F766E`, cholga `#C76C05`, referencia azul sin contar), chips "Agregar: Chorito | Cholga", resumen
    "N choritos · M cholgas" y "Usar el conteo", que llena **choritos y cholgas** por metro con el tramo.
    Es un archivo aparte de `ConteoSobreFoto` para que el conteo manual quede intacto.
  - Vista previa: botón "Contar automáticamente (experimental)" solo si `CONTEO_ML` y hay foto (el `NavHost` pasa el
    detector; con el interruptor apagado pasa `null` y la pantalla queda como en la v1.3.2). Si después se escribe el
    conteo a mano o se usa el conteo con marcas, el automático se descarta; si cambia el tramo, se recalcula; si cambia
    la foto, se borra.
  - Guardado: `BorradorMuestra.conteoMl` → `MuestraRepository.agregarMuestra(muestra, conteoMl)`; en Room, muestra +
    `ml_*` + detecciones en una sola transacción. Sin conteo automático se llama al `agregarMuestra(muestra)` de siempre.
  - Pruebas: `RevisionConteoTest` (14), `AnalisisFotoTest` (4), 2 nuevas en `BorradorConfirmarTest`; 255 unitarias en
    verde. `ConteoAutomaticoUiTest` (5) compila, pero no se corrió: no hay emulador y no se usan teléfonos personales.
- Pendiente: probar la pantalla en un emulador o teléfono de pruebas; PR de `feature/ml-revision` cuando se acepte el
  #59; paso 10 (`DetectorLiteRt`).

### 2026-12-01 · Ramón (tarde)

- PR #59 fusionado. Abierto el **PR #60** (paso 6, `feature/ml-revision` → `feature/ml-conteo`), con lo último de la base
  fusionado y 255 pruebas en verde.
- **Paso 10 en `feature/ml-modelo`** (sale de `feature/ml-revision`):
  - `DetectorLiteRt.kt`: carga el `.tflite` mapeado desde `assets/ml/` (lee `archivo`, `version` y `umbral_confianza`
    de `modelo.json` y las etiquetas de `labels.txt`), entrada 384×384 float32 normalizada como ImageNet, 4 hilos y
    XNNPACK por defecto. Salidas por posición (0 = puntajes, 1 = cajas) → `SalidaRfDetr.decodificar`. Anota en Logcat
    (`DetectorLiteRt`) cuántas detecciones y cuántos ms tardó cada conteo. La foto ya llega derecha:
    `Fotos.decodificar` la gira según el EXIF.
  - `AppContainer.detector` es `DetectorLiteRt` si el modelo está en assets, y si no, `null` (no se ofrece el conteo).
  - **LiteRT 1.4.2**, no 2.x: las 2.1.6–2.2.0 chocan con AGP 9 (dos librerías con el mismo namespace) y la 2.3.2 está
    compilada con Kotlin 2.4 (el proyecto usa 2.2). La 1.4.2 tiene la misma API `Interpreter`.
  - `noCompress "tflite"` en `build.gradle.kts`. El APK debug pasa de 30 a 80 MB (30 del modelo + ~20 de las
    librerías nativas de 4 arquitecturas); el release, 55 MB.
  - 3 pruebas nuevas (`DetectorLiteRtTest`: normalización, etiquetas → especie, salida de 4 columnas): **258 en verde**.
- Pendiente: correr el modelo en un emulador o teléfono de pruebas (no se ha visto ninguna inferencia real),
  medir el tiempo (≤ 1,5 s) y decidir el teselado con Lucas. El release sigue con `CONTEO_ML = false` pero lleva el
  modelo dentro: si no entra a la demo, se puede sacar de assets para achicarlo.
- **Prueba en el A33 (Samsung, gama media):** el conteo corre en **0,69–0,78 s** (el primero 1,24 s): cumple la meta
  de 1,5 s sin teselado. Se probó la app de punta a punta con fotos de la galería (sin guardar muestras).
- **Ajustes a la pantalla de revisión tras probarla** (Ramón no podía tocar una cholga: el toque solo servía a
  18 dp del punto y en conchas grandes con zoom el punto quedaba lejos o fuera de la pantalla):
  - Tocar dentro de una concha (parte central del recuadro, sin el 15 % de cada borde) la cambia; si hay recuadros
    encimados gana el de centro más cercano. Tocar donde no hay ninguna agrega una de la especie elegida;
    mantener presionado agrega siempre.
  - Solo puntos; los recuadros se ven con el botón de la barra superior. La última concha tocada lleva recuadro blanco.
  - "Talla media: choritos N mm · cholgas M mm" (promedio de `largoMm` de las vigentes) y **"Usar el conteo" llena
    también la Talla media** del formulario con la de los choritos (el campo es el largo promedio de los choritos).
  - Aviso fijo: "El modelo aún no distingue bien las cholgas: tócalas para marcarlas."
  - 6 pruebas nuevas en `RevisionConteoTest`: **264 en verde**.
- **Evaluación de model_v1 con las 89 fotos de Ramón** (en el Mac, mismo post-proceso y misma preparación de la foto
  que la app; conteo real de la planilla):

  | Bandeja | Fotos | Real | Modelo (mediana) | Error medio | Cholgas real / modelo |
  |---|---|---|---|---|---|
  | M100 | 15 | 29 | 29 | 1 % | 3 / 0 |
  | M101 (test) | 7 | 26 | 26 | 0 % | 4 / 0 |
  | M102 | 19 | 55 | 54 | 3 % | 4 / 4 |
  | M103 | 26 | 66 | 48,5 | 27 % | 8 / 3 |
  | M104 (test) | 10 | 68 | 54,5 | 19 % | 7 / 1 |
  | M105 | 12 | 70 | 67,5 | 7,5 % | 7 / 3 |

  Referencia encontrada en 89 de 89. Error medio total 11,9 %. En las espaciadas el conteo es casi exacto; en las
  densas (M103, M104) faltan 12–18 conchas (parte están tapadas: al etiquetar se veían ~50–53 y ~62). **Para Lucas:**
  probar el teselado con estas mismas fotos antes de decidirlo el mié 2.
- Pendiente: validar la talla con regla (10 conchas de una bandeja con foto) antes de mostrarla en la demo; PR del
  paso 10 (abierto como borrador). Corregido: el resumen ya dice "1 cholga" / "1 chorito". **Para Lucas:** la talla media por especie no tiene columna en Room;
  `NubeSync` puede calcular `tallaChoritoMm` y `tallaCholgaMm` con el `largoMm` de las detecciones vigentes.
- **Cambio a model_v2** (lo pidió Lucas): solo se reemplazó el `.tflite` en assets (`modelo.json` y `labels.txt` del
  release) y el nombre por defecto en `DetectorLiteRt`. Con las 89 fotos de Ramón: error medio 11,0 % (v1: 11,9 %);
  M103 51 de 66 (v1: 48,5), M104 55 de 68, M105 66 de 70; cholgas casi igual que v1. Sin probar aún en el A33.
- **APK integrado en el A33 (1-dic, 14:43):** rama local (sin subir) con `feature/ml-modelo` (#63, incluye #60) +
  `feature/ml-sync` (#62) y `model_v2.tflite`; 267 pruebas en verde. Falta que Ramón haga el recorrido del guion
  (foto → corregir → guardar → portal) antes de fusionar #60, #62 y #63 en ese orden.
- **Para conversar en el grupo:** al mover la cinta del tramo cambian los campos de choritos y cholgas. Es correcto
  (son ind/m = conteo de la foto ÷ tramo, igual que el conteo asistido de v1.3.2), pero confunde porque el formulario no
  muestra el total contado. Idea: texto bajo el campo, p. ej. "52 choritos en 55 cm → 95 ind/m". No implementado.
  Opciones: (1) dejarlo y mostrar la cuenta bajo el campo; (2) no recalcular y avisar que el conteo quedó con otro
  tramo; (3) pedir el tramo antes de contar y bloquearlo después. **Ramón prefiere la 3**; se decide con el grupo. El
  recálculo viene de `b1e1126` (conteo asistido, #58) y `2c1ac44` (conteo automático, #60). No implementado.

### 2026-12-01 (noche) · Lucas

- Jesús fusionó #60 y #62. El #63 había quedado en conflicto con la base: se fusionó `feature/ml-conteo` en `feature/ml-modelo` (sin choques), 267 pruebas en verde en local y CI en verde; se marcó listo y se fusionó (Ramón no podía).
- Guion de la demo (`guion-demo-ml.md`) y lámina de métricas (fuera del repo, por WhatsApp).
- **Sorpresa:** las reglas publicadas rechazan las muestras con `ml`/`detecciones` (`hasOnly(camposDelTelefono())`) y el Hosting es el portal de `main`. Pendiente decidir: publicar desde la rama o portal local.
- Pendiente: medir el tiempo en el teléfono; teselado para bandejas densas no está hecho (repartir las conchas en la demo).

### 2026-12-01 (noche) · Ramón

- **Fotos nuevas con cholgas** sobre una hoja A3 con el cuadrado de 40 mm y una regla de 30 cm (PDF hecho en la
  sesión, fuera del repo). Ramón las sube a `dataset_v1/subidas_lucas/` del Drive con `conteos_RO.csv`:

  | Bandeja | Fotos | Choritos | Cholgas | Cómo | model_v2 (total · cholgas) |
  |---|---|---|---|---|---|
  | M106 | 5 | 5 | 7 | separadas en dos filas | 10–12 de 12 · 0 |
  | M107 | 9 | 7 | 7 | separadas (08 y 09 con la hoja apaisada) | 12–14 de 14 · 0 |
  | M108 | 5 | 9 | 11 | separadas | 20 de 20 · 0 |
  | M109 | 4 | 9 | 11 | las de M108 desordenadas | 20 de 20 · 0–1 |
  | M110 | 5 | 12 | 15 | desordenadas y juntas | 26–27 de 27 · 0–1 |

  El total sale casi exacto, incluso con conchas tocándose; la especie no: de 51 cholgas reconoce como mucho una
  por foto. Referencia encontrada en 27 de 28 (falla `M107_RO_04`; el cuadrado salió gris oscuro en el lado mate del
  papel fotográfico: repasarlo con plumón o imprimirlo en papel normal).
- **Para conversar en el grupo:** al mover el tramo cambian choritos/m y cholgas/m (correcto: ind/m = conteo ÷
  tramo, igual que el conteo asistido de v1.3.2), pero confunde. Opciones: mostrar la cuenta bajo el campo, no
  recalcular y avisar, o pedir el tramo antes de contar y bloquearlo después. **Ramón prefiere la última.** No implementado.
- **Prueba de model_v2 en el A33** (APK con #60 + #62 + #63, fotos M108–M110 desde la galería): **694–807 ms** por
  conteo (meta 1,5 s), totales exactos (M110 27 de 27, M109 20 de 20, M108 20 de 20). Cambiar especie, deshacer,
  agregar con toque y con presión larga, y "Usar el conteo" (tramo 19 cm → 137 choritos/m, 60 mm, 5 cholgas/m):
  todo bien. Observación: al cambiar la foto se borran las detecciones, pero los campos del formulario quedan con los
  números de la foto anterior hasta volver a usar el conteo. No se guardó ninguna muestra (falta la prueba de punta
  a punta con el portal).
- **Prueba de punta a punta OK (2-dic, 00:05):** Ramón guardó en el A33 una muestra con conteo automático (Muestra
  036, tramo 14 cm, foto densa, corregida a mano: 12 conchas agregadas). Llegó al portal publicado con reglas nuevas:
  recuadros con "Ver detecciones" (agregadas por el operario en punteado), tarjeta **Conteo automático
  (EXPERIMENTAL)** con 66 individuos (59 choritos 89 %, 7 cholgas 11 %), calibre por especie (53,2 / 60,2 mm; medidos
  48 y 6: las 12 agregadas a mano no se miden), histograma y aviso "El operario corrigió el conteo automático y agregó
  12 individuos a mano". Formulario coherente: 59 ÷ 0,14 = 421 ind/m, 7 ÷ 0,14 = 50 cholgas/m.
- Pendiente: pre-etiquetar y corregir la especie de M106–M110 para `model_v3`; medir 10 conchas con regla para
  validar la talla.
- Después, con el OK del equipo, se publicaron reglas y Hosting desde `feature/ml-conteo` (`npx firebase-tools deploy --only firestore:rules,hosting`); el portal en línea ya trae la tarjeta de ML.
- Pendiente: prueba de punta a punta con teléfono; medir el tiempo en el teléfono; teselado para bandejas densas no está hecho (repartir las conchas en la demo).

### 2026-12-02 (madrugada) · Lucas

- **Prueba de punta a punta OK** en un Xiaomi (Android 17) con el APK de demo: foto → `model_v2: 48 detecciones en 174 ms` → corrección → `NubeSync: Subida OK` → la muestra 016 aparece en el portal con la tarjeta de conteo automático (46 choritos, 1 cholga), calibre por especie (choritos 40–75 mm), histograma, aviso de corrección y "model_v2". Sin errores en la consola.
- Fotografiar la pantalla con la M104 dio 47 de 62: el PC con el mismo modelo da 48–50 sobre esas mismas fotos, así que la app procesa igual; la pérdida viene de la foto de pantalla (contraste, conchas fundidas, bordes cortados).
- **Detalle del portal (Jesús):** en la foto chica del detalle los recuadros no calzan del todo (la foto se recorta para llenar el cuadro); en "Ampliar" sí calzan. En la demo, mostrar las detecciones con "Ampliar".
- **v2.0.0 publicada** (#66 → feature/ml-conteo, #67 → main, etiqueta `v2.0.0`), con el modelo verificado dentro del APK.
- Bandeja del portal limpia: se borraron de Firestore 107 "Muestra 012" (Carla Vera, 65 mm, 410 ind/m, "Muestreo preliminar", sin foto), con respaldo local en `C:\MusselApp-fotos\respaldos\` (fuera del repo). Quedan 22 pendientes, todas pruebas del equipo con foto.
- **Causa (pendiente de arreglar, Ramón):** la muestra de ejemplo 012 (`sincronizada = false`) se sube a la nube en cada instalación nueva, también en las del CI. Cada instalación vuelve a agregar una.

### 2026-12-02 (tarde) · Lucas · pruebas en terreno (Camanchaca)

Conteo con la app en terreno (50 choritos salvo la prueba 7):

| Prueba | Disposición | Resultado |
|---|---|---|
| 1 | Ordenadas | 50/50 |
| 2 | Desordenadas | 50/50 |
| 3 | Desordenadas, unas sobre otras | 43/50 |
| 4 | Unas sobre otras, con luz | 42/50 |
| 5 | Ordenadas pero más juntas, sin luz | 49/50 |
| 6 | Ordenadas pero más juntas, con luz | 50/50 |
| 7 | 2 choritos + 1 cholga | 3 choritos (no reconoció la cholga) |

- Confirma lo medido: separadas cuenta bien; **encimadas pierde ~15 %** (falta teselado y fotos encimadas en el entrenamiento); la cholga sigue siendo la debilidad.
- Medidas a mano de 30 choritos del centro (conteo 1): promedio **61,7 mm** (55–75 mm, desv. 4,8 mm). Datos en `C:\MusselApp-fotos\terreno-2026-12-02\medidas_conteo1.csv` (fuera del repo). Sirven para validar el calibre de la app si hay foto de esos 30 con el cuadrado de 40 mm.
- Fotos de terreno en Drive (`dataset_v1/Subidas_lucas_terreno`); antes de usarlas para entrenar, confirmar que la empresa lo autoriza.

### 2026-12-05 · Ramón · ideas para después de la v2.0.0

La presentación y la prueba en terreno salieron muy bien. Ideas que surgieron, para una versión futura (no
implementadas; cada una necesita plan y OK del equipo):

| Idea | Qué haría | Punto de partida |
|---|---|---|
| **Indicar si la foto sirve** | Apenas se saca la foto, un semáforo "Foto apta / Repetir foto" con el motivo: sin cuadrado de 40 mm, foto inclinada, borrosa, oscura o con conchas encimadas | Ya existen los avisos de `RevisionConteo` (sin referencia, inclinada, confianza baja). Faltan nitidez (varianza del laplaciano), luz y una medida de traslape entre recuadros |
| **Calibre de cada chorito sobre la foto** | Mostrar los mm junto a cada recuadro (con un interruptor, como "Ver recuadros") y destacar las que están bajo la talla mínima | Cada detección ya guarda `largoMm` en Room y `mm` en Firestore: es solo dibujarlo, en la app y en "Ver detecciones" del portal |
| **Notificaciones urgentes** | Avisar al supervisor al instante cuando llega una muestra con alerta grave (cholgas altas, bajo talla, fuera del área) | Push real al teléfono necesita Cloud Functions (plan Blaze, no permitido). Gratis: notificación del navegador mientras el portal está abierto, o una alerta destacada en la bandeja |
