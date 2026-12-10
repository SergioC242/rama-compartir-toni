package com.nihongohomebase.app_android;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import android.view.SurfaceView;


import com.google.android.libraries.ads.mobile.sdk.MobileAds;
import com.google.android.libraries.ads.mobile.sdk.initialization.InitializationConfig;
import com.nihongohomebase.engine_android.EngineAndroid;
import com.nihongohomebase.game_javipackjoseride.Game;
import com.nihongohomebase.game_javipackjoseride.game_scene.GameSceneTitle;
import com.nihongohomebase.game_javipackjoseride.game_scene.GameSceneType;

public class MainActivity extends AppCompatActivity {
    EngineAndroid engine = null;
    private boolean activityResumed;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        SurfaceView surfaceView = new SurfaceView(this);
        setContentView(surfaceView);

                Game game = new Game(GameSceneType.TitleMenu);
                engine = new EngineAndroid(game, surfaceView);
                //engine.getMonetizationEngine().initAds()
                game.init(engine.getTime(), engine);
                // TODO: change
//        new Thread(() -> {
//            MobileAds.initialize(
//                    getApplicationContext(),
//                    new InitializationConfig.Builder("ca-app-pub-3940256099942544~3347511713").build(),
//                    initializationStatus -> {
//                        // Adapter initialization is complete.
//                    });
//            runOnUiThread(() -> {
//                if (isFinishing() || isDestroyed()) {
//                    return;
//                }
//                if (activityResumed) {
//                    engine.resume();
//                }
//            });
//        }, "MobileAdsInitialization").start();
    }

    @Override
    protected void onPause() {
        activityResumed = false;
        super.onPause();
        if (engine != null) {
            engine.pause();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        activityResumed = true;
        if (engine != null) {
            engine.resume();
        }
    }

}