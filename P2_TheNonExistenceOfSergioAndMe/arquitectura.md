# Arquitectura

Se sigue la arquitectura multiplataforma explicada en clase, indagando en algunos aspectos cómo los gráficos para soportar más operaciones y el audio con optimización y *pooling* para mejorar la eficiencia y permitir la polifonía en PC.

## Módulos

- `app_android`: Punto de entrada de la aplicación en android. Crea una vista y la pasa al motor.
- `app_desktop`: Punto de entrada de la aplicación de Pc. Crea un *Jframe* e inicia el motor. Además, afín a Android establece el **icono de la aplicación en desktop**.
- `engine`: Módulo común a todas las plataformas dónde el motor da soporte. Principalmente alberga la **interfaces que abstraen las funcionalidades** del motor para que pueda ser usado independientemente de la plataforma. Contiene además **tipos comunes publicos** que se usan como tipos de la **API** del motor; en directorio `api/`. También contiene estructuras de datos auxiliares cuya de *uso interno* para las implementaciones de cada motor de tecnología; estas no son API pública, se encuentra en `data/`. El motor se compone de tres sub-motores principales: gráficos `GraphicsEngine`, audio `AudioEngine` e input `InputEngine`.
- `engine_android`: Implementación de la API del motor para la plataforma Android.
- `engine_desktop`: Implementación de la API del motor para la plataforma Android. Destaca la gestion de clips y lectura y guardado en "streams persistentes" del audio.
- `game_javipackjoseride`: Juego multiplataforma estilo *jetpack-joyride*. La única escena que gestiona el motor es `Game`. Esta funciona como nuestro "*scene manager*". Y gestiona el cambio entre las 5 escenas de juego: *Título*, *Retos*, *Juego Infinito*, *Juego por Script (reto)*, *Pantalla de fin*. Hay una clase de variables compartidas en el juego `GameData` que posteriormente puede set útil para (de)serilizar y otras nociones sobre persitencia. Análogamente existe `GameConstants` con constantes para configurar el juego y recoger los id de recursos como las fuentes o los audios que nos ofrece el motor.

## Opcionales y Extras

- [ ] Fade In - Fade Out de las pantallas al transicionar de una a otra.
- [x] Zappers rotados y/o que roten en tiempo de juego.
- [ ] Animaciones para cuando muere el jugador o se consiguen monedas.

En la versión de escritorio:

- [ ] Inicio del juego en pantalla completa y opción en el menú de cambiar el modo.
- [ ] Pausa del juego (sin consumir recursos) cuando la aplicación pierda el foco.
- [x] Cambio de icono de la aplicación en desktop.
