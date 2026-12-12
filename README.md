# Galact Rumbler
es un Juego arcade 2D de naves espaciales (*shoot-'em-up*) desarrollado en Java con Swing, con progresión por oleadas/niveles, jefes, potenciadores de disparo etc...
## Estructura del proyecto

- `src/com/galacta_ru/` — Código fuente del juego:
  - `core/` — `GameEngine`, `GamePanel`, `InputHandler`, `SoundManager`, `ScoreBoardStorage`
  - `entities/` — `Player`, `LilEnemy`, `MedEnemy`, `BossEnemy`, `Projectile`, `PowerUp`, `GameObject`
  - `game/` — `CollisionSystem`, `GameState`, `ScoreManager`, `WaveManager`
  - `ui/` — `MenuScreen`, `HudRenderer`, `GameOverScreen`
- `resources/` — Recursos del juego:
  - `sprites/` — Sprites y fondos por nivel (`bg_level1.png`, `bg_level2.png`, `bg_level3.png`, etc.)
  - `sounds/` — Archivos de audio en formato `.wav` (`bgm.wav`, `shoot.wav`, `explosion.wav`, `wave_clear.wav`, `death.wav`, `victory.wav`)

## Características principales

- **Modos de disparo:** Disparo simple, *Triple Shot* y *Quintuple Shot*  son *power-ups*
- **Oleadas y niveles:** la Progresión de oleadas con enemigos ligeros, medianos y jefes junto a transiciones entre niveles
- **Audio:** Música de fondo con pausa/reanudación/detención según el estado de partida
- **Tabla de puntuaciones:** Al finalizar una partida (por derrota o victoria) con puntaje mayor a 0, el registro se ordena y guarda en formato binario (`scores.dat`) dentro de la carpeta galact_ru

## Ejecución y compilación

1. Abra la carpeta del proyecto en VS Code con la extensión de Java (o su de preferencia IDE cola capacidad de compilar java) 
2. Ejecute la clase principal `Main` (dentro del paquete `com.galacta_ru`).
3. Al iniciar, presione **Enter** para comenzar una partida y use **P** o **Esc** para pausar/reanudar y **wasd** para moverte .