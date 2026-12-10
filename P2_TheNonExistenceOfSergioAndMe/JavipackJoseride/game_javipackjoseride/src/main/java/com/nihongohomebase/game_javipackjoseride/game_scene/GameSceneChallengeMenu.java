package com.nihongohomebase.game_javipackjoseride.game_scene;

import com.nihongohomebase.engine.Engine;
import com.nihongohomebase.engine.api.Color4_u8;
import com.nihongohomebase.engine.api.FontStyle;
import com.nihongohomebase.engine.api.InputEvent;
import com.nihongohomebase.engine.api.TimeInfo;
import com.nihongohomebase.engine.api.Vector2_i16;
import com.nihongohomebase.engine.api.shape.Rect4_i16;
import com.nihongohomebase.game_javipackjoseride.game_scene.drawable.DrawingParameters;
import com.nihongohomebase.game_javipackjoseride.game_scene.drawable.Text;
import com.nihongohomebase.game_javipackjoseride.game_scene.drawable.Texture;
import com.nihongohomebase.game_javipackjoseride.game_scene.run_scripted.GameSceneRunScriptedDescriptor;
import com.nihongohomebase.engine.api.touchevent.InputEventType;

import java.util.ArrayList;
import java.util.List;

public class GameSceneChallengeMenu {
    private static final Color4_u8 BACKGROUND_TINT = Color4_u8.makeBlue();
    private static final Color4_u8 BUTTON_COLOR = Color4_u8.fromComponents(238, 212, 244, 255);
    private static final Color4_u8 TITLE_COLOR = Color4_u8.fromComponents(251, 92, 145, 255);
    private static final Color4_u8 TEXT_COLOR = Color4_u8.fromComponents(100, 100, 100, 255);

    private final GameConstants constants;
    private final GameData gameData;
    private final List<Drawable> drawables = new ArrayList<>();
    private Drawable backButton;
    private GameSceneChallengeOption[] challenges = new GameSceneChallengeOption[0];

    /**
     * Crea el menú de retos usando los recursos compartidos del juego.
     *
     * @param constants constantes y recursos gráficos compartidos
     * @param gameData datos compartidos entre las escenas del juego
     */
    public GameSceneChallengeMenu(GameConstants constants, GameData gameData) {
        this.constants = constants;
        this.gameData = gameData;
    }

    /**
     * Prepara el fondo, la navegación y una tarjeta por cada reto disponible.
     *
     * @param time información temporal de la escena
     * @param engine motor que proporciona gráficos y entrada
     */
    public void onEnter(TimeInfo time, Engine engine) {
        drawables.clear();
        drawables.add(Drawable.fromTexture(
                new Texture(
                        constants.generalImageMiscScolipedeId,
                        new Rect4_i16(Vector2_i16.makeZero(), GameConstants.RESOLUTION),
                        new Rect4_i16(Vector2_i16.makeZero(), engine.getGraphicsEngine()
                                .getTextureSize(constants.generalImageMiscScolipedeId))
                ),
                DrawingParameters.withFill(BACKGROUND_TINT)
        ));

        drawables.add(Drawable.fromText(
                Text.createFromPivot(
                        constants.generalDefaultFontId,
                        new Vector2_i16(940, 40),
                        FontStyle.CreateBold(152),
                        "RETOS"
                ),
                DrawingParameters.withFill(TITLE_COLOR)
        ));

        backButton = Drawable.fromRect(
                new Rect4_i16(new Vector2_i16(40, 40), new Vector2_i16(500, 130)),
                DrawingParameters.withFill(Color4_u8.fromComponents(50, 50, 50, 255))
        );
        drawables.add(backButton);
        drawables.add(Drawable.fromText(
                Text.createFromRect(
                        constants.generalDefaultFontId,
                        backButton.getRect(),
                        FontStyle.CreateBold(100),
                        "VOLVER"
                ),
                DrawingParameters.withFill(Color4_u8.makeWhite())
        ));

        int challengeCount = GameConstants.GAME_SCRIPTED_LEVELS.length;
        challenges = new GameSceneChallengeOption[challengeCount];
        int columnWidth = 1150;
        int rowHeight = 280;
        for (int i = 0; i < challengeCount; ++i) {
            int column = i / 3;
            int row = i % 3;
            challenges[i] = new GameSceneChallengeOption(
                    new Vector2_i16(100 + columnWidth * column, 220 + rowHeight * row),
                    GameConstants.GAME_SCRIPTED_LEVELS[i],
                    i,
                    constants
            );
            for (Drawable drawable : challenges[i].drawables()) {
                drawables.add(drawable);
            }
        }

        engine.getGraphicsEngine().setClearColor(BACKGROUND_TINT);
    }

    /** Procesa la selección de la pantalla anterior o de un reto. */
    public GameSceneType update(TimeInfo time, Engine engine) {
        var input = engine.getInputEngine();
        InputEvent event = InputEvent.makeNone();
        while (input.count() > 0) {
            input.pop(event);
            if (event.getType() != InputEventType.InputEventTypeTouchUp) {
                continue;
            }
            if (backButton.getRect().contains(event.getPosition())) {
                return GameSceneType.TitleMenu;
            }
            for (int i = 0; i < challenges.length; ++i) {
                if (challenges[i].button().getRect().contains(event.getPosition())) {
                    gameData.nextChallengeIndex = i;
                    return GameSceneType.GameScripted;
                }
            }
        }
        return GameSceneType.Self;
    }

    public void onExit(TimeInfo time, Engine engine) {
    }

    public void prerender(TimeInfo time, Engine engine) {
    }

    public void render(TimeInfo time, Engine engine) {
        GraphicsStrategy.renderScene(engine.getGraphicsEngine(), drawables);
    }

    private static final class GameSceneChallengeOption {
        private final Drawable button;
        private final Drawable[] drawables;

        GameSceneChallengeOption(
                Vector2_i16 position,
                GameSceneRunScriptedDescriptor descriptor,
                int index,
                GameConstants constants
        ) {
            button = Drawable.fromRect(
                    new Rect4_i16(position, new Vector2_i16(1050, 260)),
                    DrawingParameters.withFill(BUTTON_COLOR)
            );
            Drawable title = Drawable.fromText(
                    Text.createFromPivot(
                            constants.generalDefaultFontId,
                            new Vector2_i16(position.x + 20, position.y + 20),
                            FontStyle.CreateBold(90),
                            "RETO " + (index + 1)
                    ),
                    DrawingParameters.withFill(TITLE_COLOR)
            );
            final String objectiveText;
            if (descriptor.objectiveMeters > 0 && descriptor.objectiveCoins > 0) {
                objectiveText = descriptor.objectiveMeters + " m & " + descriptor.objectiveCoins + " coins!";
            } else if (descriptor.objectiveMeters > 0) {
                objectiveText = descriptor.objectiveMeters + " m!";
            } else if (descriptor.objectiveCoins > 0) {
                objectiveText = descriptor.objectiveCoins + " coins!";
            } else {
                objectiveText = "No objectives! ERROR!";
            }
            Drawable objective = Drawable.fromText(
                    Text.createFromPivot(
                            constants.generalDefaultFontId,
                            new Vector2_i16(position.x + 25, position.y + 145),
                            FontStyle.CreateBold(42),
                            objectiveText
                    ),
                    DrawingParameters.withFill(TEXT_COLOR)
            );
            Drawable check = Drawable.fromRect(
                    new Rect4_i16(new Vector2_i16(position.x + 850, position.y + 60), new Vector2_i16(140, 140)),
                    DrawingParameters.withFill(TEXT_COLOR)
            );
            drawables = new Drawable[]{button, title, objective, check};
        }

        Drawable button() {
            return button;
        }

        Drawable[] drawables() {
            return drawables;
        }
    }
}
