package com.nihongohomebase.game_javipackjoseride.game_scene;

import com.nihongohomebase.engine.api.Color4_u8;
import com.nihongohomebase.engine.api.Vector2_i16;
import com.nihongohomebase.game_javipackjoseride.Game;
import com.nihongohomebase.game_javipackjoseride.game_scene.run_scripted.CoursePartDescriptor;
import com.nihongohomebase.game_javipackjoseride.game_scene.run_scripted.GameSceneRunScriptedDescriptor;
import com.nihongohomebase.game_javipackjoseride.game_scene.run_scripted.descriptor.CoursePartLaserRayDescriptor;
import com.nihongohomebase.game_javipackjoseride.game_scene.run_scripted.descriptor.CoursePartMissileDescriptor;
import com.nihongohomebase.game_javipackjoseride.game_scene.run_scripted.descriptor.CoursePartZapperDescriptor;
import java.util.Random;

public class GameConstants {
    // public static final Vector2_i16 RESOLUTION = new Vector2_i16(1920, 1080);
    public static final Vector2_i16 RESOLUTION = new Vector2_i16(2400, 1080);

    static final Random random = new Random();

    public static final Color4_u8 MAIN_MENU_CLEAR_COLOR = Color4_u8.fromU32(0xfefefeff);
    public static final Color4_u8 MAIN_MENU_BUTTONS_COLOR = Color4_u8.fromU32(0xd34d25ff);
    public static final Color4_u8 MAIN_MENU_FONT_COLOR = Color4_u8.makeBlack();

    public static final Color4_u8 GAME_CLEAR_COLOR = Color4_u8.fromU32(0x8c4968ff);
    // public static final Color4_u8 GAME_CLEAR_COLOR = Color4_u8.fromComponents(0xe3, 0x57, 0x69, 0xff);
    // public static final Color4_u8 GAME_CLEAR_COLOR = Color4_u8.fromU32(0xfdb9a4ff);
    public static final Color4_u8 GAME_LASER_RAY_COLOR = Color4_u8.fromComponents(0xdf, 0x11, 0x23, 0xff);
    public static final Color4_u8 GAME_MISSILE_BODY_COLOR = Color4_u8.fromComponents(0xed, 0xf0, 0xf4, 0xff);
    public static final Color4_u8 GAME_MISSILE_HEAD_COLOR = Color4_u8.fromComponents(0xdf, 0x11, 0x23, 0xff);
    public static final Color4_u8 GAME_MISSILE_WARNING_COLOR = Color4_u8.fromComponents(0xf2, 0xa1, 0x1d, 0xff);

    public static final Color4_u8 GAME_ZAPPER_ENDPOINT_COLOR = Color4_u8.fromComponents(0xc3, 0xbe, 0x9c, 0xff);
    public static final Color4_u8 GAME_ZAPPER_LINE_COLOR = Color4_u8.fromComponents(0xde, 0xd7, 0x12, 0xff);
    public static final byte GAME_ZAPPER_STROKE = 24;


    public static final Color4_u8 GAME_TEXT_COINS_COLOR = Color4_u8.makeYellow();
    public static final Color4_u8 GAME_TEXT_METERS_COLOR = Color4_u8.makeWhite();
    public static final Color4_u8 GAME_PROGRESS_BAR_BG_COLOR = Color4_u8.makeRed();
    public static final Color4_u8 GAME_PROGRESS_BAR_FG_COLOR = Color4_u8.makeYellow();


    public static final int GAME_DEFAULT_LEVEL_SPEED_BASE = 200; //luego se multiplica por 0.x * distance
    public static final int GAME_DEFAULT_MAX_SPEED = 800;
    public static final float GAME_DEFAULT_HALF_TIME = 180f;


    public static final int GAME_SCRIPTED_DEFAULT_POOL_SIZE = 8;
    public static final int GAME_SCRIPTED_COIN_POOL_SIZE = 32;


    public static final String GENERAL_FONT_MINCHO_PATH = "/font/Zen_Old_Mincho/ZenOldMincho-Regular.ttf";
    public static final String GENERAL_DEFAULT_FONT_PATH = GENERAL_FONT_MINCHO_PATH;


    public static final String GENERAL_IMAGE_MISC_PLAP_PLAP_PATH = "/image/plap-plap-plap-plap-get-gluten-get-gluten-get-gluten.png";
    public static final String GENERAL_IMAGE_MISC_SCOLIPEDE_PATH = "/image/scolipede.png";
    public static final String GAME_IMAGE_PAUSE_BUTTON_PATH = "/image/pause.png";

    ///Sonidos
    public static final String GAME_SOUND_DEATH_PATH = "/sound/sfx-death-sound.wav";
    public static final String GAME_SOUND_WIN_PATH = "/sound/sfx-win-sound.wav";
    public static final String PRESS_BUTTON_PATH = "/sound/sfx-button-sound.wav";

    public static final String GENERAL_IMAGE_PARALLAX_1_PATH = "/image/parallax/1.png";
    public static final String GENERAL_IMAGE_PARALLAX_2_PATH = "/image/parallax/2.png";
    public static final String GENERAL_IMAGE_PARALLAX_3_PATH = "/image/parallax/3.png";
    public static final String GENERAL_IMAGE_PARALLAX_4_PATH = "/image/parallax/4.png";
    public static final String GENERAL_IMAGE_PARALLAX_5_PATH = "/image/parallax/5.png";
    public static final String GENERAL_IMAGE_PARALLAX_6_PATH = "/image/parallax/6.png";
    public static final String GENERAL_IMAGE_PARALLAX_7_PATH = "/image/parallax/7.png";
    // public static final String GENERAL_IMAGE_PARALLAX_8_PATH = "/image/parallax/8.png";
    // public static final String GENERAL_IMAGE_PARALLAX_9_PATH = "/image/parallax/9.png";
    public static final String GENERAL_IMAGE_PARALLAX_10_PATH = "/image/parallax/10.png";

    // XXX: comment in-out as many layers as we need
    public static final String[] GENERAL_IMAGE_PARALLAX_PATHS = new String[]{
            GENERAL_IMAGE_PARALLAX_1_PATH,
            GENERAL_IMAGE_PARALLAX_2_PATH,
            GENERAL_IMAGE_PARALLAX_3_PATH,
            GENERAL_IMAGE_PARALLAX_4_PATH,
            // GENERAL_IMAGE_PARALLAX_5_PATH,
            // GENERAL_IMAGE_PARALLAX_6_PATH,

            // GENERAL_IMAGE_PARALLAX_7_PATH, // no alpha

            // GENERAL_IMAGE_PARALLAX_8_PATH, // doesn't exist
            // GENERAL_IMAGE_PARALLAX_9_PATH, // doesn't exist

            // GENERAL_IMAGE_PARALLAX_10_PATH, // no alpha
    };

    public long generalDefaultFontId = Long.MAX_VALUE;
    public final long[] generalImageParallaxIds = new long[GENERAL_IMAGE_PARALLAX_PATHS.length];
    public long generalImageMiscPlapPlapId = Long.MAX_VALUE;
    public long generalImageMiscScolipedeId = Long.MAX_VALUE;
    public long gameImagePauseButtonId = Long.MAX_VALUE;

    /// IDs de sonidos
    public long gameDeathSoundId = Long.MAX_VALUE;
    public long gameWinSoundId = Long.MAX_VALUE;
    public long pressButtonSoundId = Long.MAX_VALUE;



    /** Crea la configuración de un misil con colores, tamaño y duración de aviso predeterminados. */
    static CoursePartMissileDescriptor createDefaultMissileDescriptor(int spawnPositionY, int velocityX) {
        return new CoursePartMissileDescriptor(
                GAME_MISSILE_HEAD_COLOR,
                GAME_MISSILE_BODY_COLOR,
                3.0,
                (short)50 /* head radius */, (short)161 /* body length */,
                (short)spawnPositionY, (short)velocityX
        );
    }
    /** Crea la configuración predeterminada de un láser para la altura indicada. */
    static CoursePartLaserRayDescriptor createDefaultLaserDescriptor(int spawnPivotY) {
        return new CoursePartLaserRayDescriptor(
                3.0, 2.0,
                (short)spawnPivotY, (short)200 /* size (width) */
        );
    }
    /** Crea la configuración de un zapper con la geometría y movimiento especificados. */
    static CoursePartZapperDescriptor createDefaultZapperDescriptor(int spawnPositionY, int length, int radius, int velocityX, double angle, double angularSpeed) {
        return new CoursePartZapperDescriptor(
                (short)spawnPositionY, (short)length, (short)radius, (short)velocityX, angle,
                angularSpeed, 0.5, GAME_ZAPPER_ENDPOINT_COLOR, GAME_ZAPPER_LINE_COLOR
        );
    }
    /** Convierte una fracción de la altura de pantalla a coordenadas enteras. */
    static short resolutionPercentY(double percent) {
        return (short)(RESOLUTION.y * percent);
    }
    public static GameSceneRunScriptedDescriptor[] GAME_SCRIPTED_LEVELS = {
        new GameSceneRunScriptedDescriptor(
            new CoursePartDescriptor[]{
                    CoursePartDescriptor.fromCoin(resolutionPercentY(0.1), 0),
                    CoursePartDescriptor.fromCoin(resolutionPercentY(0.15), 2),
                    CoursePartDescriptor.fromCoin(resolutionPercentY(0.2), 4),
                    CoursePartDescriptor.fromCoin(resolutionPercentY(0.3), 6),

                    CoursePartDescriptor.fromLaser(createDefaultLaserDescriptor(resolutionPercentY(0.2)), 6),
                    CoursePartDescriptor.fromLaser(createDefaultLaserDescriptor(resolutionPercentY(0.8)), 10),

                    CoursePartDescriptor.fromMissile(createDefaultMissileDescriptor(resolutionPercentY(0.5), -1000), 15),
                    CoursePartDescriptor.fromMissile(createDefaultMissileDescriptor(resolutionPercentY(0.3), -1000), 20),
                    CoursePartDescriptor.fromMissile(createDefaultMissileDescriptor(resolutionPercentY(0.7), -1000), 22),

                    CoursePartDescriptor.fromCoin(resolutionPercentY(1.0 - 0.1), 26),
                    CoursePartDescriptor.fromCoin(resolutionPercentY(1.0 - 0.15), 28),
                    CoursePartDescriptor.fromCoin(resolutionPercentY(1.0 - 0.2), 30),
                    CoursePartDescriptor.fromCoin(resolutionPercentY(1.0 - 0.3), 33),

                    CoursePartDescriptor.fromZapper(
                            createDefaultZapperDescriptor(resolutionPercentY(0.9), 200, 50, -1200, -Math.PI / 4.0, 0.0), 35),
                    CoursePartDescriptor.fromZapper(
                            createDefaultZapperDescriptor(resolutionPercentY(0.3), 500, 80, -1800, 0.0, -Math.PI / 16.0), 36),


                    CoursePartDescriptor.fromCoin(resolutionPercentY(0.4), 37),
                    CoursePartDescriptor.fromCoin(resolutionPercentY(0.5), 38),
                    CoursePartDescriptor.fromCoin(resolutionPercentY(0.6), 39),
                    CoursePartDescriptor.fromCoin(resolutionPercentY(0.1), 40),
                    CoursePartDescriptor.fromCoin(resolutionPercentY(0.9), 40),

                    CoursePartDescriptor.fromLaser(createDefaultLaserDescriptor(resolutionPercentY(0.4)), 40),
                    CoursePartDescriptor.fromLaser(createDefaultLaserDescriptor(resolutionPercentY(0.6)), 41),

                    CoursePartDescriptor.fromZapper(
                            createDefaultZapperDescriptor(resolutionPercentY(0.2), 200, 50, -600, 0.0, Math.PI), 45),
                    CoursePartDescriptor.fromZapper(
                            createDefaultZapperDescriptor(resolutionPercentY(0.5), 300, 50, -800, 0.0, -Math.PI), 48),

                    CoursePartDescriptor.fromCoin(resolutionPercentY(0.2), 49),
                    CoursePartDescriptor.fromCoin(resolutionPercentY(0.3), 50),

                    CoursePartDescriptor.fromMissile(createDefaultMissileDescriptor(resolutionPercentY(0.4), -1000), 52),
                    CoursePartDescriptor.fromMissile(createDefaultMissileDescriptor(resolutionPercentY(0.1), -1000), 54),
                    CoursePartDescriptor.fromZapper(
                            createDefaultZapperDescriptor(resolutionPercentY(0.2), 200, 50, -800, Math.PI / 4.0, 0.0), 55),
                    CoursePartDescriptor.fromZapper(
                            createDefaultZapperDescriptor(resolutionPercentY(0.9), 500, 80, -1200, 0.0, -Math.PI / 8.0), 58),

                    CoursePartDescriptor.fromCoin(resolutionPercentY(0.2), 60),
                    CoursePartDescriptor.fromCoin(resolutionPercentY(0.3), 61),
                    CoursePartDescriptor.fromCoin(resolutionPercentY(1.0 - 0.1), 62),
                    CoursePartDescriptor.fromCoin(resolutionPercentY(1.0 - 0.15), 63),

                    CoursePartDescriptor.fromLaser(createDefaultLaserDescriptor(resolutionPercentY(0.2)), 64),
                    CoursePartDescriptor.fromLaser(createDefaultLaserDescriptor(resolutionPercentY(0.8)), 70),

                    CoursePartDescriptor.fromMissile(createDefaultMissileDescriptor(resolutionPercentY(0.5), -1000), 80),
                    CoursePartDescriptor.fromMissile(createDefaultMissileDescriptor(resolutionPercentY(0.3), -1000), 90),
            },
            0, 10
        ),
        new GameSceneRunScriptedDescriptor(
                new CoursePartDescriptor[]{
                        CoursePartDescriptor.fromZapper(createDefaultZapperDescriptor(350, 550, 40, -600, Math.PI / 2.0, 150),5),
                        CoursePartDescriptor.fromZapper(createDefaultZapperDescriptor( 950, 550, 40, -600, Math.PI / 2.0, 150),11),
                        CoursePartDescriptor.fromZapper(createDefaultZapperDescriptor(350, 550, 40, -600, Math.PI / 2.0, 150),17),
                        CoursePartDescriptor.fromZapper(createDefaultZapperDescriptor( 950, 550, 40, -600, Math.PI / 2.0, 150),23),
                        CoursePartDescriptor.fromZapper(createDefaultZapperDescriptor(350, 550, 40, -600, Math.PI / 2.0, 150),29),
                        CoursePartDescriptor.fromZapper(createDefaultZapperDescriptor( 950, 550, 40, -600, Math.PI / 2.0, 150),35),
                        CoursePartDescriptor.fromZapper(createDefaultZapperDescriptor(350, 550, 40, -600, Math.PI / 2.0, 150),41),
                        CoursePartDescriptor.fromZapper(createDefaultZapperDescriptor( 950, 550, 40, -600, Math.PI / 2.0, 150),47),
                        CoursePartDescriptor.fromZapper(createDefaultZapperDescriptor(350, 550, 40, -600, Math.PI / 2.0, 150),53),
                        CoursePartDescriptor.fromZapper(createDefaultZapperDescriptor( 950, 550, 40, -600, Math.PI / 2.0, 150),59),
                        CoursePartDescriptor.fromZapper(createDefaultZapperDescriptor(350, 550, 40, -600, Math.PI / 2.0, 150),65),
                        CoursePartDescriptor.fromZapper(createDefaultZapperDescriptor( 950, 550, 40, -600, Math.PI / 2.0, 150),71),
                        CoursePartDescriptor.fromZapper(createDefaultZapperDescriptor(350, 550, 40, -600, Math.PI / 2.0, 150),77),
                        CoursePartDescriptor.fromZapper(createDefaultZapperDescriptor( 950, 550, 40, -600, Math.PI / 2.0, 150),83),
                        CoursePartDescriptor.fromZapper(createDefaultZapperDescriptor(350, 550, 40, -600, Math.PI / 2.0, 150),89),
                        CoursePartDescriptor.fromZapper(createDefaultZapperDescriptor( 950, 550, 40, -600, Math.PI / 2.0, 150),95),
                        CoursePartDescriptor.fromZapper(createDefaultZapperDescriptor(350, 550, 40, -600, Math.PI / 2.0, 150),101),
                        CoursePartDescriptor.fromZapper(createDefaultZapperDescriptor( 950, 550, 40, -600, Math.PI / 2.0, 150),1000),
                    }, 100, 0
                ),
        // Laser metronome: five sections alternate compact coin rows with
        // hazards whose timestamps leave a readable beat between lane changes.
        // The generous coin count lets the player miss an entire small row.
        new GameSceneRunScriptedDescriptor(
                new CoursePartDescriptor[]{
                        // Section 1: the opening pulse climbs, then drops.
                        CoursePartDescriptor.fromCoin(resolutionPercentY(0.18), 4),
                        CoursePartDescriptor.fromCoin(resolutionPercentY(0.22), 6),
                        CoursePartDescriptor.fromCoin(resolutionPercentY(0.26), 8),
                        CoursePartDescriptor.fromCoin(resolutionPercentY(0.30), 10),
                        CoursePartDescriptor.fromCoin(resolutionPercentY(0.78), 12),
                        CoursePartDescriptor.fromCoin(resolutionPercentY(0.82), 14),
                        CoursePartDescriptor.fromCoin(resolutionPercentY(0.86), 16),
                        CoursePartDescriptor.fromLaser(createDefaultLaserDescriptor(resolutionPercentY(0.05)), 18),
                        CoursePartDescriptor.fromLaser(createDefaultLaserDescriptor(resolutionPercentY(0.75)), 25),
                        // Section 2: laser gates coincide with the two coin lanes.
                        CoursePartDescriptor.fromCoin(resolutionPercentY(0.34), 30),
                        CoursePartDescriptor.fromCoin(resolutionPercentY(0.40), 33),
                        CoursePartDescriptor.fromCoin(resolutionPercentY(0.46), 36),
                        CoursePartDescriptor.fromCoin(resolutionPercentY(0.66), 40),
                        CoursePartDescriptor.fromCoin(resolutionPercentY(0.72), 43),
                        CoursePartDescriptor.fromCoin(resolutionPercentY(0.78), 46),
                        CoursePartDescriptor.fromLaser(createDefaultLaserDescriptor(resolutionPercentY(0.15)), 49),
                        CoursePartDescriptor.fromLaser(createDefaultLaserDescriptor(resolutionPercentY(0.65)), 56),
                        // Section 3: the missile is timed between compact rows.
                        CoursePartDescriptor.fromCoin(resolutionPercentY(0.45), 61),
                        CoursePartDescriptor.fromCoin(resolutionPercentY(0.50), 64),
                        CoursePartDescriptor.fromCoin(resolutionPercentY(0.55), 67),
                        CoursePartDescriptor.fromMissile(createDefaultMissileDescriptor(resolutionPercentY(0.5), -1000), 70),
                        CoursePartDescriptor.fromCoin(resolutionPercentY(0.35), 74),
                        CoursePartDescriptor.fromCoin(resolutionPercentY(0.45), 77),
                        CoursePartDescriptor.fromCoin(resolutionPercentY(0.55), 80),
                        CoursePartDescriptor.fromCoin(resolutionPercentY(0.65), 83),
                        // Section 4: a faster alternating passage.
                        CoursePartDescriptor.fromCoin(resolutionPercentY(0.25), 90),
                        CoursePartDescriptor.fromCoin(resolutionPercentY(0.30), 93),
                        CoursePartDescriptor.fromCoin(resolutionPercentY(0.35), 96),
                        CoursePartDescriptor.fromCoin(resolutionPercentY(0.75), 100),
                        CoursePartDescriptor.fromCoin(resolutionPercentY(0.80), 103),
                        CoursePartDescriptor.fromCoin(resolutionPercentY(0.85), 106),
                        CoursePartDescriptor.fromMissile(createDefaultMissileDescriptor(resolutionPercentY(0.18), -1000), 111),
                        // Section 5: final coins are followed by a long tail.
                        CoursePartDescriptor.fromCoin(resolutionPercentY(0.40), 117),
                        CoursePartDescriptor.fromCoin(resolutionPercentY(0.50), 120),
                        CoursePartDescriptor.fromCoin(resolutionPercentY(0.60), 123),
                        CoursePartDescriptor.fromLaser(createDefaultLaserDescriptor(resolutionPercentY(0.25)), 130),
                        CoursePartDescriptor.fromLaser(createDefaultLaserDescriptor(resolutionPercentY(0.65)), 138),
                        CoursePartDescriptor.fromMissile(createDefaultMissileDescriptor(resolutionPercentY(0.82), -1000), 150),
                },
                145, 12
        ),
        // Zapper staircase: five sections use rotating bars as metronomes for
        // tightly grouped coin rows. Extra coins provide leeway in every climb.
        new GameSceneRunScriptedDescriptor(
                new CoursePartDescriptor[]{
                        // Section 1: descend through the first alternating bars.
                        CoursePartDescriptor.fromCoin(resolutionPercentY(0.82), 5),
                        CoursePartDescriptor.fromCoin(resolutionPercentY(0.76), 7),
                        CoursePartDescriptor.fromZapper(createDefaultZapperDescriptor(resolutionPercentY(0.25), 260, 45, -900, 0.0, Math.PI / 2.0), 10),
                        CoursePartDescriptor.fromCoin(resolutionPercentY(0.68), 14),
                        CoursePartDescriptor.fromCoin(resolutionPercentY(0.62), 16),
                        CoursePartDescriptor.fromZapper(createDefaultZapperDescriptor(resolutionPercentY(0.75), 260, 45, -900, Math.PI, -Math.PI / 2.0), 20),
                        // Section 2: the diagonal pair rewards holding a steady lane.
                        CoursePartDescriptor.fromCoin(resolutionPercentY(0.52), 24),
                        CoursePartDescriptor.fromCoin(resolutionPercentY(0.46), 27),
                        CoursePartDescriptor.fromCoin(resolutionPercentY(0.40), 30),
                        CoursePartDescriptor.fromZapper(createDefaultZapperDescriptor(resolutionPercentY(0.25), 320, 50, -1000, Math.PI / 4.0, Math.PI / 3.0), 34),
                        CoursePartDescriptor.fromCoin(resolutionPercentY(0.36), 38),
                        CoursePartDescriptor.fromCoin(resolutionPercentY(0.30), 41),
                        CoursePartDescriptor.fromZapper(createDefaultZapperDescriptor(resolutionPercentY(0.75), 320, 50, -1000, -Math.PI / 4.0, -Math.PI / 3.0), 45),
                        // Section 3: center bar and a forgiving three-coin row.
                        CoursePartDescriptor.fromCoin(resolutionPercentY(0.22), 49),
                        CoursePartDescriptor.fromCoin(resolutionPercentY(0.32), 52),
                        CoursePartDescriptor.fromCoin(resolutionPercentY(0.42), 55),
                        CoursePartDescriptor.fromZapper(createDefaultZapperDescriptor(resolutionPercentY(0.5), 380, 55, -1100, 0.0, Math.PI), 59),
                        CoursePartDescriptor.fromCoin(resolutionPercentY(0.58), 63),
                        CoursePartDescriptor.fromCoin(resolutionPercentY(0.68), 66),
                        CoursePartDescriptor.fromCoin(resolutionPercentY(0.78), 69),
                        // Section 4: return climb, with a laser crossing between rows.
                        CoursePartDescriptor.fromZapper(createDefaultZapperDescriptor(resolutionPercentY(0.2), 300, 45, -900, Math.PI / 2.0, -Math.PI / 2.0), 74),
                        CoursePartDescriptor.fromCoin(resolutionPercentY(0.72), 78),
                        CoursePartDescriptor.fromCoin(resolutionPercentY(0.80), 81),
                        CoursePartDescriptor.fromLaser(createDefaultLaserDescriptor(resolutionPercentY(0.7)), 85),
                        CoursePartDescriptor.fromCoin(resolutionPercentY(0.62), 90),
                        CoursePartDescriptor.fromCoin(resolutionPercentY(0.54), 93),
                        CoursePartDescriptor.fromZapper(createDefaultZapperDescriptor(resolutionPercentY(0.8), 300, 45, -900, -Math.PI / 2.0, Math.PI / 2.0), 98),
                        // Section 5: final row precedes the distance-only tail.
                        CoursePartDescriptor.fromCoin(resolutionPercentY(0.46), 104),
                        CoursePartDescriptor.fromCoin(resolutionPercentY(0.38), 107),
                        CoursePartDescriptor.fromCoin(resolutionPercentY(0.30), 110),
                        CoursePartDescriptor.fromLaser(createDefaultLaserDescriptor(resolutionPercentY(0.35)), 124),
                        CoursePartDescriptor.fromZapper(createDefaultZapperDescriptor(resolutionPercentY(0.5), 340, 50, -1000, 0.0, Math.PI), 140),
                },
                135, 10
        ),
        // Missile corridor: alternating coin lanes are interrupted by missile
        // warnings, then lasers provide tail-room before the distance target.
        new GameSceneRunScriptedDescriptor(
                new CoursePartDescriptor[]{
                        CoursePartDescriptor.fromCoin(resolutionPercentY(0.2), 4),
                        CoursePartDescriptor.fromMissile(createDefaultMissileDescriptor(resolutionPercentY(0.75), -1000), 8),
                        CoursePartDescriptor.fromCoin(resolutionPercentY(0.35), 12),
                        CoursePartDescriptor.fromMissile(createDefaultMissileDescriptor(resolutionPercentY(0.2), -1000), 17),
                        CoursePartDescriptor.fromCoin(resolutionPercentY(0.5), 20),
                        CoursePartDescriptor.fromCoin(resolutionPercentY(0.7), 27),
                        CoursePartDescriptor.fromMissile(createDefaultMissileDescriptor(resolutionPercentY(0.45), -1000), 31),
                        CoursePartDescriptor.fromCoin(resolutionPercentY(0.82), 35),
                        CoursePartDescriptor.fromLaser(createDefaultLaserDescriptor(resolutionPercentY(0.05)), 40),
                        CoursePartDescriptor.fromCoin(resolutionPercentY(0.62), 43),
                        CoursePartDescriptor.fromMissile(createDefaultMissileDescriptor(resolutionPercentY(0.18), -1000), 48),
                        CoursePartDescriptor.fromCoin(resolutionPercentY(0.4), 52),
                        CoursePartDescriptor.fromCoin(resolutionPercentY(0.24), 60),
                        CoursePartDescriptor.fromLaser(createDefaultLaserDescriptor(resolutionPercentY(0.7)), 66),
                        CoursePartDescriptor.fromMissile(createDefaultMissileDescriptor(resolutionPercentY(0.8), -1000), 73),
                        CoursePartDescriptor.fromLaser(createDefaultLaserDescriptor(resolutionPercentY(0.35)), 81),
                },
                76, 5
        ),
        // Grand gauntlet: an introduction, three themed acts, and a finale.
        // Each act gives several coin routes, so the long course is forgiving
        // without removing the tightly timed obstacle-and-coin moments.
        new GameSceneRunScriptedDescriptor(
                new CoursePartDescriptor[]{
                        // Prelude: small samples of each obstacle establish the beat.
                        CoursePartDescriptor.fromCoin(resolutionPercentY(0.15), 3),
                        CoursePartDescriptor.fromCoin(resolutionPercentY(0.22), 5),
                        CoursePartDescriptor.fromCoin(resolutionPercentY(0.30), 7),
                        CoursePartDescriptor.fromZapper(createDefaultZapperDescriptor(resolutionPercentY(0.85), 220, 40, -800, 0.0, 0.0), 10),
                        CoursePartDescriptor.fromLaser(createDefaultLaserDescriptor(resolutionPercentY(0.2)), 15),
                        CoursePartDescriptor.fromMissile(createDefaultMissileDescriptor(resolutionPercentY(0.75), -1000), 20),
                        // Act 1: low-high coin chords around a static zapper.
                        CoursePartDescriptor.fromCoin(resolutionPercentY(0.50), 25),
                        CoursePartDescriptor.fromCoin(resolutionPercentY(0.58), 28),
                        CoursePartDescriptor.fromCoin(resolutionPercentY(0.66), 31),
                        CoursePartDescriptor.fromCoin(resolutionPercentY(0.74), 34),
                        CoursePartDescriptor.fromZapper(createDefaultZapperDescriptor(resolutionPercentY(0.2), 360, 50, -1000, Math.PI / 4.0, 0.0), 37),
                        CoursePartDescriptor.fromCoin(resolutionPercentY(0.82), 41),
                        CoursePartDescriptor.fromCoin(resolutionPercentY(0.74), 44),
                        CoursePartDescriptor.fromCoin(resolutionPercentY(0.66), 47),
                        // Act 2: laser duet and a missile crossing the middle row.
                        CoursePartDescriptor.fromLaser(createDefaultLaserDescriptor(resolutionPercentY(0.55)), 52),
                        CoursePartDescriptor.fromCoin(resolutionPercentY(0.30), 56),
                        CoursePartDescriptor.fromCoin(resolutionPercentY(0.38), 59),
                        CoursePartDescriptor.fromCoin(resolutionPercentY(0.46), 62),
                        CoursePartDescriptor.fromMissile(createDefaultMissileDescriptor(resolutionPercentY(0.25), -1000), 65),
                        CoursePartDescriptor.fromCoin(resolutionPercentY(0.54), 69),
                        CoursePartDescriptor.fromCoin(resolutionPercentY(0.62), 72),
                        CoursePartDescriptor.fromCoin(resolutionPercentY(0.70), 75),
                        CoursePartDescriptor.fromLaser(createDefaultLaserDescriptor(resolutionPercentY(0.1)), 79),
                        CoursePartDescriptor.fromLaser(createDefaultLaserDescriptor(resolutionPercentY(0.7)), 86),
                        // Act 3: rotating zapper and missile trade places between rows.
                        CoursePartDescriptor.fromCoin(resolutionPercentY(0.20), 91),
                        CoursePartDescriptor.fromCoin(resolutionPercentY(0.28), 94),
                        CoursePartDescriptor.fromCoin(resolutionPercentY(0.36), 97),
                        CoursePartDescriptor.fromZapper(createDefaultZapperDescriptor(resolutionPercentY(0.75), 400, 55, -1100, -Math.PI / 4.0, Math.PI / 4.0), 100),
                        CoursePartDescriptor.fromCoin(resolutionPercentY(0.44), 104),
                        CoursePartDescriptor.fromCoin(resolutionPercentY(0.52), 107),
                        CoursePartDescriptor.fromMissile(createDefaultMissileDescriptor(resolutionPercentY(0.8), -1000), 110),
                        CoursePartDescriptor.fromCoin(resolutionPercentY(0.60), 114),
                        CoursePartDescriptor.fromCoin(resolutionPercentY(0.68), 117),
                        CoursePartDescriptor.fromCoin(resolutionPercentY(0.76), 120),
                        // Finale: a last row, then hazards continue to the objective.
                        CoursePartDescriptor.fromLaser(createDefaultLaserDescriptor(resolutionPercentY(0.1)), 126),
                        CoursePartDescriptor.fromCoin(resolutionPercentY(0.35), 132),
                        CoursePartDescriptor.fromCoin(resolutionPercentY(0.45), 135),
                        CoursePartDescriptor.fromCoin(resolutionPercentY(0.55), 138),
                        CoursePartDescriptor.fromCoin(resolutionPercentY(0.65), 141),
                        CoursePartDescriptor.fromZapper(createDefaultZapperDescriptor(resolutionPercentY(0.35), 300, 45, -900, Math.PI / 2.0, Math.PI), 148),
                        CoursePartDescriptor.fromLaser(createDefaultLaserDescriptor(resolutionPercentY(0.45)), 160),
                        CoursePartDescriptor.fromMissile(createDefaultMissileDescriptor(resolutionPercentY(0.55), -1000), 174),
                        CoursePartDescriptor.fromZapper(createDefaultZapperDescriptor(resolutionPercentY(0.8), 340, 50, -1000, 0.0, -Math.PI / 2.0), 188),
                },
                180, 14
        ),
    };
}
