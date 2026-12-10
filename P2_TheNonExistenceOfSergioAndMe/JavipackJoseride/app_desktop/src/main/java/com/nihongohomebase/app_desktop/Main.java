package com.nihongohomebase.app_desktop;

import com.nihongohomebase.engine_desktop.EngineDesktop;
import com.nihongohomebase.game_javipackjoseride.Game;
import com.nihongohomebase.game_javipackjoseride.game_scene.GameSceneTitle;
import com.nihongohomebase.game_javipackjoseride.game_scene.GameSceneType;

import java.net.URL;

import javax.swing.ImageIcon;
import javax.swing.JFrame;

public class Main {
    static final String title = "Javipack Joseride";
    static final int initial_width = 800;
    static final int initial_height = 600;

    public static void main(String[] args) {
        JFrame window = new JFrame(title);
        // Load the image from your project's resources directory
        URL iconURL = Main.class.getResource("/image/icon/kaminari.png");
        if (iconURL != null) {
            ImageIcon icon = new ImageIcon(iconURL);
            // Set the icon on the window frame
            window.setIconImage(icon.getImage());
        }

        window.setSize(initial_width, initial_height);
        window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        window.setVisible(true);
        window.createBufferStrategy(2);

        Game game = new Game(GameSceneType.TitleMenu);
        EngineDesktop engine = new EngineDesktop(game, window);

        game.init(engine.getTime(), engine);
        engine.resume();
    }
}