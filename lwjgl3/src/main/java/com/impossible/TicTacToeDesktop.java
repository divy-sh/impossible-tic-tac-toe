package com.impossible;

import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import com.badlogic.gdx.graphics.glutils.HdpiMode;

public class TicTacToeDesktop {
    public static void main(String[] args) {
        Lwjgl3ApplicationConfiguration config = new Lwjgl3ApplicationConfiguration();
        config.setTitle("Impossible Tic Tac Toe");
        config.setWindowedMode(720, 900);
        config.setResizable(true);
        config.setHdpiMode(HdpiMode.Pixels);
        new Lwjgl3Application(new ImpossibleTicTacToe(), config);
    }
}
