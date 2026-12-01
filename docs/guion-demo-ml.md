# Guion de la demo · Conteo automático (experimental)

> **Para los asistentes de IA:** guion de la presentación del miércoles 2 de diciembre. Jesús lo ajusta a la
> presentación; no cambiar las métricas sin volver a medir (`evaluar_tflite.py`). Lámina de métricas: la envía Lucas
> (`lamina-metricas-model-v2.png`, no va al repo porque lleva una foto).

**Duración:** 5 minutos. **Quién:** Ramón maneja el teléfono, Jesús el portal (en el computador proyectado), Lucas
explica el modelo y las métricas.

**Qué llevar:** teléfono de prueba con el APK de demo (`MusselApp-demo-ml.apk`, release `model-v2` de MusselApp-ML),
cuadrado de 40 mm impreso (verificado con regla), las 2 fotos de respaldo impresas (`MusselApp-imprimir-demo.pdf`),
computador con el portal abierto y con internet. Si la empresa presta una bandeja, choritos repartidos sobre fondo claro.

## Antes de empezar (10 min antes)

- [ ] Teléfono con internet y la app abierta en la pantalla de nueva muestra, sesión iniciada como operario.
- [ ] Portal abierto en la lista de muestras, sesión de supervisor iniciada.
- [ ] Probar una foto de la bandeja (o del respaldo impreso): que aparezcan los recuadros y el conteo.
- [ ] Bandeja: cuadrado en una esquina, sin tapar conchas; foto desde arriba con la bandeja completa en el cuadro.

## Guion

| Tiempo | Quién | Qué se muestra | Qué se dice (idea, no textual) |
|---|---|---|---|
| 0:00–0:40 | Lucas | Problema | Hoy el operario cuenta a mano 150–280 choritos por muestra (caso ALDEMAR). Es lento y cansa. MusselApp propone un **conteo automático experimental**: el teléfono cuenta y el operario revisa. |
| 0:40–1:40 | Ramón | App: foto de la bandeja | Saca la foto. En menos de un par de segundos aparecen los recuadros: verde chorito, ámbar cholga, azul la referencia de 40 mm. Muestra el total y el calibre. Todo corre **en el teléfono, sin internet** (modelo RF-DETR Nano, 30 MB). |
| 1:40–2:30 | Ramón | App: corregir | Toca una concha y la cambia de chorito a cholga; quita un recuadro de más y agrega uno que faltó. "El modelo propone, el operario decide." Guarda: la muestra queda **Pendiente**, como siempre. |
| 2:30–3:30 | Jesús | Portal | Abre la muestra que acaba de llegar: tarjeta **"Conteo automático (experimental)"**, choritos y cholgas con %, calibre por especie, histograma y "Ver detecciones" con los recuadros sobre la foto. Valida la muestra (Pendiente → Validado). |
| 3:30–4:30 | Lucas | Lámina de métricas | Entrenado con 132 fotos reales del equipo (5.538 conchas marcadas). En 21 fotos que el modelo nunca vio: error de conteo **6 %**, encuentra el **88 %** de los choritos, la referencia **siempre**. La cholga todavía no (15 %): por eso es experimental y el operario corrige la especie. Siguiente paso: más fotos de cholga. |
| 4:30–5:00 | Lucas | Cierre | Gratis (Firebase plan Spark, sin servicios de pago), funciona sin señal en el mar y no reemplaza al operario: le ahorra el conteo. |

## Si algo falla en vivo (plan B)

| Falla | Qué hacer |
|---|---|
| La bandeja no da buen conteo (luz, conchas encimadas) | Fotografiar la hoja de respaldo impresa (M101). Ya se sabe que funciona. |
| La app no detecta nada o se cierra | Seguir con el conteo manual de siempre (la app sigue funcionando igual que la v1.3.2) y mostrar la lámina de métricas y una captura de los recuadros. |
| No hay internet | Guardar igual: la muestra queda en el teléfono y se sube sola al volver la señal. En el portal mostrar una muestra de prueba ya cargada. |
| El portal no carga | Mostrar capturas de la tarjeta y del histograma. |

## Preguntas probables

- **¿Por qué "experimental"?** Cuenta bien, pero distingue mal la cholga; el operario revisa la especie antes de guardar.
- **¿Cuánto tarda?** 0,22 s por foto en un computador; en el teléfono lo mide Ramón (meta ≤ 1,5 s).
- **¿Necesita internet?** No para contar. Solo para subir la muestra al portal; si no hay, se sube después.
- **¿Cómo mide el calibre?** Con el cuadrado de 40 mm de la foto: sabe cuántos milímetros mide cada píxel.
- **¿Qué datos se usaron?** Fotos propias del equipo, etiquetadas a mano con ayuda del modelo. Nada interno de la empresa.
- **¿Cuesta algo?** No: el modelo corre en el teléfono y la nube es el plan gratuito de Firebase.
