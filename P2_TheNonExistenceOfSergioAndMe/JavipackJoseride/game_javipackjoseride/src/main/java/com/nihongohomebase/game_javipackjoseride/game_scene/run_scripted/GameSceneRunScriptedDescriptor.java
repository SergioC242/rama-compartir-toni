package com.nihongohomebase.game_javipackjoseride.game_scene.run_scripted;

public class GameSceneRunScriptedDescriptor {
    public final CoursePartDescriptor[] courseParts;
    public int objectiveMeters = 0;
    public int objectiveCoins = 0;

    /**
     * Guarda el curso y los objetivos de distancia y monedas para un reto.
     *
     * @param courseParts eventos que componen el recorrido
     * @param objectiveMeters distancia que se debe recorrer
     * @param objectiveCoins monedas que se deben recoger
     */
    public GameSceneRunScriptedDescriptor(
            CoursePartDescriptor[] courseParts,
            int objectiveMeters,
            int objectiveCoins
    ) {
        this.courseParts = courseParts;
        this.objectiveMeters = objectiveMeters;
        this.objectiveCoins = objectiveCoins;
    }
}
