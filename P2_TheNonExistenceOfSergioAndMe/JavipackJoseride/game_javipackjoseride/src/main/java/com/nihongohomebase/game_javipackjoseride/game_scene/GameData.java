package com.nihongohomebase.game_javipackjoseride.game_scene;


/** Conserva los récords, objetivos y resultados entre escenas del juego. */
public class GameData {
    GameSceneType previousGameType = GameSceneType.Self;
    int lastLevelMeters = 0; //Metros en este juego
    int lastLevelCoins = 0; //Monedeas en este juego
    int maxMetersRecord = 0;
    int maxCoinsRecord = 0;

    boolean lastLevelWasVictory = false;
    int lastLevelObjectiveMeters = 0;
    int lastLevelObjectiveCoins = 0;
    public int nextChallengeIndex = Integer.MAX_VALUE;
    public boolean isGamePaused = false;
}
