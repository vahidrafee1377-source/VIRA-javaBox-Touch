package com.vira.javabox;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.ScrollView;
import android.widget.Toast;
import android.app.AlertDialog;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;

public class MainActivity extends Activity {

    private LinearLayout root;
    private LinearLayout gameList;

    private final int BG = Color.rgb(12, 12, 20);
    private final int PURPLE = Color.rgb(145, 75, 255);
    private final int WHITE = Color.WHITE;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        buildInterface();
        loadGames();
    }

    private GradientDrawable shape(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(radius);
        return d;
    }

    private TextView text(String value, int size, int color) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        t.setGravity(Gravity.CENTER_VERTICAL);
        return t;
    }

    private void buildInterface() {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(20, 25, 20, 15);
        root.setBackgroundColor(BG);

        setContentView(root);

        TextView brand = text("VIRA", 34, PURPLE);
        brand.setGravity(Gravity.CENTER);
        root.addView(brand);

        TextView subtitle = text(
            "javaBox TOUCH  |  JAVA ME GAMING",
            12, Color.LTGRAY
        );
        subtitle.setGravity(Gravity.CENTER);
        root.addView(subtitle);

        TextView heading = text("YOUR GAME LIBRARY", 19, WHITE);
        heading.setPadding(5, 30, 5, 15);
        root.addView(heading);

        ScrollView scroll = new ScrollView(this);
        gameList = new LinearLayout(this);
        gameList.setOrientation(LinearLayout.VERTICAL);

        scroll.addView(gameList);
        root.addView(scroll,
            new LinearLayout.LayoutParams(
                LinearLayout.MATCH_PARENT, 0, 1
            )
        );

        TextView footer = text(
            "VIRA javaBox Touch • Gaming Edition",
            11, Color.GRAY
        );
        footer.setGravity(Gravity.CENTER);
        footer.setPadding(0, 15, 0, 5);
        root.addView(footer);
    }

    private void loadGames() {
        gameList.removeAllViews();

        ArrayList<String> games = new ArrayList<>();

        try {
            String[] files = getAssets().list("games");

            if (files != null) {
                for (String file : files) {
                    if (file.toLowerCase().endsWith(".jar")) {
                        games.add(file);
                    }
                }
            }
        } catch (Exception e) {
            Toast.makeText(this,
                "Game folder could not be read",
                Toast.LENGTH_LONG).show();
        }

        Collections.sort(games);

        if (games.isEmpty()) {
            TextView empty = text(
                "No JAR games found.\nAdd games to app/src/main/assets/games",
                14, Color.LTGRAY
            );
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(15, 35, 15, 35);
            gameList.addView(empty);
            return;
        }

        for (String game : games) {
            addGameCard(game);
        }
    }

    private void addGameCard(String filename) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(18, 15, 18, 15);
        card.setBackground(shape(
            Color.rgb(29, 25, 43), 22
        ));

        LinearLayout.LayoutParams params =
            new LinearLayout.LayoutParams(
                LinearLayout.MATCH_PARENT,
                LinearLayout.WRAP_CONTENT
            );
        params.setMargins(0, 0, 0, 14);

        TextView name = text(filename, 16, WHITE);
        card.addView(name);

        TextView type = text("JAVA ME GAME • JAR", 11, PURPLE);
        type.setPadding(0, 8, 0, 12);
        card.addView(type);

        TextView play = text("OPEN GAME  ›", 14, WHITE);
        play.setGravity(Gravity.CENTER);
        play.setPadding(12, 13, 12, 13);
        play.setBackground(shape(PURPLE, 14));
        card.addView(play);

        play.setOnClickListener(v -> showGameInfo(filename));

        gameList.addView(card, params);
    }

    private void showGameInfo(String filename) {
        new AlertDialog.Builder(this)
            .setTitle(filename)
            .setMessage(
                "This JAR game is in your library.\n\n" +
                "The Java ME execution engine must be " +
                "integrated before the game can run."
            )
            .setPositiveButton("OK", null)
            .show();
    }
}
