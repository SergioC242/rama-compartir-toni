# Javipack Joseride

Juego de scroll lateral tipo Jetpack Joyride para Android y escritorio,
hecho en Java sobre un motor propio.

## Capturas

| Menú                      | Nivel                       |
|---                        |---                          |
| ![Menú](doc/img/menu.png) | ![Nivel](doc/img/nivel.png) |

## Descripción del juego

Mantén pulsada la pantalla para subir y suéltala para caer. Recoge
monedas y esquiva misiles, láseres y zappers. La velocidad aumenta
con el tiempo y tu puntuación es la distancia recorrida.

## Características

- Monedas en líneas rectas o con pendiente
- Misiles y láseres con aviso previo y colisiones
- Contador de monedas y distancia
- Modo infinito y modo retos

## Controles

- **Tocar / mantener:** subir
- **Soltar:** caer
- **Click(PC)** subir

## Arquitectura

- `engine`: API del motor (gráficos, input, audio)
- `engine_desktop` / `engine_android`: implementaciones por plataforma
- `game_javipackjoseride`: lógica del juego (escenas, jugador, monedas, peligros)

## Autores

- Sergio Croche Trigo
- José Narciso Robles Durán
- Javier Fueyo

Proyecto de la asignatura Videojuegos para Dispositivos Moviles, Universidad Complutense de Madrid.
