package com.impossible;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;

public class ImpossibleTicTacToe extends ApplicationAdapter {
    private static final float WORLD_WIDTH = 720f;
    private static final float WORLD_HEIGHT = 900f;
    private static final Color BACKGROUND = new Color(0.965f, 0.973f, 0.988f, 1f);
    private static final Color INK = new Color(0.09f, 0.12f, 0.18f, 1f);
    private static final Color MUTED = new Color(0.45f, 0.49f, 0.56f, 1f);
    private static final Color PAPER = new Color(1f, 1f, 1f, 1f);
    private static final Color CELL = new Color(0.957f, 0.965f, 0.98f, 1f);
    private static final Color ORANGE = new Color(0.95f, 0.34f, 0.19f, 1f);
    private static final Color NAVY = new Color(0.15f, 0.23f, 0.43f, 1f);
    private static final Color BORDER = new Color(0.89f, 0.91f, 0.94f, 1f);

    private final char[] board = new char[9];
    private char human = 'X';
    private char ai = 'O';
    private char currentPlayer = 'X';
    private boolean aiFirst;
    private boolean gameOver;
    private String status = "Player X's turn";

    private OrthographicCamera camera;
    private Viewport viewport;
    private SpriteBatch batch;
    private ShapeRenderer shapes;
    private BitmapFont titleFont;
    private BitmapFont statusFont;
    private BitmapFont markFont;
    private BitmapFont buttonFont;
    private BitmapFont toggleFont;
    private FreeTypeFontGenerator regularFontGenerator;
    private FreeTypeFontGenerator boldFontGenerator;
    private GlyphLayout layout;
    private float boardSize;
    private float boardLeft;
    private float boardBottom;
    private float boardGap;
    private float cellSize;
    private float toggleX;
    private float toggleY;
    private float toggleWidth;
    private float toggleHeight;
    private float restartX;
    private float restartY;
    private float restartWidth;
    private float restartHeight;
    private float statusY;
    private float contentLeft;
    private float contentWidth;
    private boolean sideBySide;

    @Override
    public void create() {
        camera = new OrthographicCamera();
        viewport = new ExtendViewport(WORLD_WIDTH, WORLD_HEIGHT, camera);
        batch = new SpriteBatch();
        shapes = new ShapeRenderer();
        layout = new GlyphLayout();

        regularFontGenerator = new FreeTypeFontGenerator(Gdx.files.classpath("fonts/DM-Sans-Regular.ttf"));
        boldFontGenerator = new FreeTypeFontGenerator(Gdx.files.classpath("fonts/DM-Sans-Bold.ttf"));
        titleFont = createFont(boldFontGenerator, 64, 0.5f);
        titleFont.setColor(INK);
        statusFont = createFont(regularFontGenerator, 36, 0.5f);
        statusFont.setColor(MUTED);
        markFont = createFont(boldFontGenerator, 96, 0.5f);
        buttonFont = createFont(boldFontGenerator, 32, 0.5f);
        buttonFont.setColor(Color.WHITE);
        toggleFont = createFont(regularFontGenerator, 32, 0.5f);
        toggleFont.setColor(INK);

        resetBoard();

        Gdx.input.setInputProcessor(new InputAdapter() {
            @Override
            public boolean touchDown(int screenX, int screenY, int pointer, int button) {
                Vector3 world = viewport.unproject(new Vector3(screenX, screenY, 0f));
                handleTouch(world.x, world.y);
                return true;
            }
        });
    }

    private BitmapFont createFont(FreeTypeFontGenerator generator, int size, float scale) {
        FreeTypeFontGenerator.FreeTypeFontParameter parameters =
            new FreeTypeFontGenerator.FreeTypeFontParameter();
        parameters.size = size;
        parameters.minFilter = Texture.TextureFilter.Linear;
        parameters.magFilter = Texture.TextureFilter.Linear;
        BitmapFont font = generator.generateFont(parameters);
        font.getData().setScale(scale);
        font.setUseIntegerPositions(false);
        return font;
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
        updateLayout();
    }

    @Override
    public void render() {
        viewport.apply();
        camera.update();
        Gdx.gl.glClearColor(BACKGROUND.r, BACKGROUND.g, BACKGROUND.b, BACKGROUND.a);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        batch.setProjectionMatrix(camera.combined);
        shapes.setProjectionMatrix(camera.combined);

        updateLayout();
        drawTitle();
        drawBoard();
        drawStatus();
        drawToggle();
        drawRestartButton();
    }

    private void drawTitle() {
        float top = viewport.getWorldHeight() - (sideBySide ? 50f : 58f);
        drawLeft(titleFont, "Impossible Tic Tac Toe", contentLeft, top);
    }

    private void drawToggle() {
        float rowHeight = sideBySide ? 108f : 88f;
        float rowX = contentLeft;
        float rowY = toggleY - 16f;
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        drawRoundedRect(rowX, rowY, contentWidth, rowHeight, 18f, PAPER);
        shapes.end();

        drawLeft(toggleFont, "AI opens", rowX + 18f, rowY + rowHeight - 29f);
        toggleFont.setColor(MUTED);
        toggleFont.getData().setScale(0.76f);
        drawLeft(toggleFont, "Let the computer take the first move", rowX + 18f, rowY + 27f);
        toggleFont.getData().setScale(1.0f);
        toggleFont.setColor(INK);

        float trackX = rowX + contentWidth - toggleWidth - 16f;
        float trackY = rowY + (rowHeight - toggleHeight) / 2f;
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        drawRoundedRect(trackX, trackY, toggleWidth, toggleHeight, toggleHeight / 2f,
            aiFirst ? ORANGE : BORDER);
        shapes.setColor(PAPER);
        float knobRadius = toggleHeight * 0.36f;
        float knobX = aiFirst ? trackX + toggleWidth - toggleHeight / 2f : trackX + toggleHeight / 2f;
        shapes.circle(knobX, trackY + toggleHeight / 2f, knobRadius);
        shapes.end();
    }

    private void drawBoard() {
        float padding = boardSize * 0.035f;
        float gap = boardSize * 0.035f;
        float innerSize = boardSize - padding * 2f;
        cellSize = (innerSize - gap * 2f) / 3f;
        boardGap = gap;

        shapes.begin(ShapeRenderer.ShapeType.Filled);
        drawRoundedRect(boardLeft, boardBottom, boardSize, boardSize,
            boardSize * 0.065f, PAPER);
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                int index = row * 3 + col;
                float x = boardLeft + padding + col * (cellSize + boardGap);
                float y = boardBottom + boardSize - padding - cellSize - row * (cellSize + boardGap);

                Vector3 mouse = viewport.unproject(new Vector3(Gdx.input.getX(), Gdx.input.getY(), 0f));
                boolean hovered = mouse.x >= x && mouse.x <= x + cellSize
                    && mouse.y >= y && mouse.y <= y + cellSize;
                Color cellColor = hovered && board[index] == 0 && !gameOver
                    ? new Color(1f, 0.96f, 0.94f, 1f) : CELL;
                drawRoundedRect(x, y, cellSize, cellSize, cellSize * 0.14f, cellColor);
            }
        }
        shapes.end();

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                int index = row * 3 + col;
                if (board[index] == 0) continue;
                float x = boardLeft + boardSize * 0.035f + col * (cellSize + boardGap);
                float y = boardBottom + boardSize - boardSize * 0.035f - cellSize
                    - row * (cellSize + boardGap);
                markFont.setColor(board[index] == 'X' ? NAVY : ORANGE);
                drawCentered(markFont, String.valueOf(board[index]), x + cellSize / 2f,
                    y + cellSize / 2f - 2f);
            }
        }
    }

    private void drawStatus() {
        statusFont.setColor(status.contains("win") ? ORANGE : MUTED);
        drawCentered(statusFont, status, viewport.getWorldWidth() / 2f, statusY);
        statusFont.setColor(MUTED);
    }

    private void drawRestartButton() {
        Vector3 mouse = viewport.unproject(new Vector3(Gdx.input.getX(), Gdx.input.getY(), 0f));
        boolean hovered = mouse.x >= restartX && mouse.x <= restartX + restartWidth
            && mouse.y >= restartY && mouse.y <= restartY + restartHeight;

        shapes.begin(ShapeRenderer.ShapeType.Filled);
        drawRoundedRect(restartX, restartY, restartWidth, restartHeight, 14f,
            hovered ? new Color(0.07f, 0.10f, 0.15f, 1f) : INK);
        shapes.end();
        drawCentered(buttonFont, "RESTART GAME", restartX + restartWidth / 2f,
            restartY + restartHeight / 2f);
    }

    private void drawCentered(BitmapFont font, String text, float x, float y) {
        layout.setText(font, text);
        batch.begin();
        font.draw(batch, text, x - layout.width / 2f, y + layout.height / 2f);
        batch.end();
    }

    private void drawLeft(BitmapFont font, String text, float x, float top) {
        layout.setText(font, text);
        batch.begin();
        font.draw(batch, text, x, top);
        batch.end();
    }

    private void drawRoundedRect(float x, float y, float width, float height, float radius, Color color) {
        float r = Math.min(radius, Math.min(width, height) / 2f);
        shapes.setColor(color);
        shapes.rect(x + r, y, width - 2f * r, height);
        shapes.rect(x, y + r, width, height - 2f * r);
        shapes.circle(x + r, y + r, r);
        shapes.circle(x + width - r, y + r, r);
        shapes.circle(x + r, y + height - r, r);
        shapes.circle(x + width - r, y + height - r, r);
    }

    private void updateLayout() {
        float width = viewport.getWorldWidth();
        float height = viewport.getWorldHeight();
        sideBySide = width > height * 1.12f;
        contentLeft = 28f;
        contentWidth = Math.max(220f, width - contentLeft * 2f);

        if (sideBySide) {
            boardSize = Math.min(height * 0.62f, (width - 100f) * 0.52f);
            boardSize = Math.min(boardSize, 520f);
            contentWidth = Math.min(400f, width - boardSize - 100f);
            float groupWidth = boardSize + 42f + contentWidth;
            boardLeft = (width - groupWidth) / 2f;
            boardBottom = (height - boardSize) / 2f - 5f;
            contentLeft = boardLeft + boardSize + 42f;
            contentWidth = Math.max(220f, contentWidth);
            statusY = boardBottom - 32f;
            toggleWidth = 48f;
            toggleHeight = 27f;
            toggleY = height * 0.50f;
            restartWidth = contentWidth;
            restartHeight = 52f;
            restartX = contentLeft;
            restartY = toggleY - 100f;
        } else {
            boardSize = Math.min(width - 48f, Math.min(height * 0.46f, 460f));
            boardSize = Math.max(220f, boardSize);
            boardLeft = (width - boardSize) / 2f;
            boardBottom = Math.max(160f, height - boardSize - Math.min(205f, height * 0.23f));
            statusY = boardBottom - 36f;
            contentLeft = Math.max(24f, (width - Math.min(width - 48f, 480f)) / 2f);
            contentWidth = Math.min(width - 48f, 480f);
            toggleWidth = 46f;
            toggleHeight = 26f;
            toggleY = Math.max(110f, boardBottom - 145f);
            restartWidth = contentWidth;
            restartHeight = 52f;
            restartX = contentLeft;
            restartY = Math.max(28f, toggleY - 116f);
        }
    }

    private void handleTouch(float worldX, float worldY) {
        float toggleLeft = contentLeft + contentWidth - toggleWidth - 16f;
        float toggleBottom = toggleY - 16f
            + ((sideBySide ? 108f : 88f) - toggleHeight) / 2f;
        if (worldX >= toggleLeft - 8f && worldX <= toggleLeft + toggleWidth + 8f
            && worldY >= toggleBottom - 8f && worldY <= toggleBottom + toggleHeight + 8f) {
            aiFirst = !aiFirst;
            resetBoard();
            return;
        }

        if (worldX >= restartX && worldX <= restartX + restartWidth
            && worldY >= restartY && worldY <= restartY + restartHeight) {
            resetBoard();
            return;
        }

        if (gameOver || currentPlayer != human) return;

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                int index = row * 3 + col;
                float padding = boardSize * 0.035f;
                float x = boardLeft + padding + col * (cellSize + boardGap);
                float y = boardBottom + boardSize - padding - cellSize
                    - row * (cellSize + boardGap);
                if (worldX >= x && worldX <= x + cellSize
                    && worldY >= y && worldY <= y + cellSize
                    && board[index] == 0) {
                    makeMove(index, human);
                    if (!gameOver) {
                        makeAiMove();
                    }
                    return;
                }
            }
        }
    }

    private void resetBoard() {
        for (int i = 0; i < board.length; i++) board[i] = 0;
        gameOver = false;
        human = aiFirst ? 'O' : 'X';
        ai = aiFirst ? 'X' : 'O';
        currentPlayer = 'X';
        status = aiFirst ? "AI is thinking..." : "Your turn";
        if (aiFirst) makeAiMove();
    }

    private void makeMove(int index, char player) {
        board[index] = player;
        char winner = getWinner();
        if (winner != 0) {
            gameOver = true;
            status = winner == human ? "You win!" : "AI wins!";
        } else if (isDraw()) {
            gameOver = true;
            status = "It's a draw!";
        } else {
            currentPlayer = player == 'X' ? 'O' : 'X';
            status = currentPlayer == human ? "Your turn" : "AI is thinking...";
        }
    }

    private void makeAiMove() {
        int move = findBestMove();
        if (move >= 0) makeMove(move, ai);
    }

    private int findBestMove() {
        int bestMove = -1;
        int bestScore = Integer.MIN_VALUE;
        for (int i = 0; i < board.length; i++) {
            if (board[i] != 0) continue;
            board[i] = ai;
            int score = minimax(board, 0, false);
            board[i] = 0;
            if (score > bestScore) {
                bestScore = score;
                bestMove = i;
            }
        }
        return bestMove;
    }

    private int minimax(char[] position, int depth, boolean maximizing) {
        char winner = getWinner();
        if (winner == ai) return 10 - depth;
        if (winner == human) return depth - 10;
        if (isDraw()) return 0;

        if (maximizing) {
            int best = Integer.MIN_VALUE;
            for (int i = 0; i < position.length; i++) {
                if (position[i] != 0) continue;
                position[i] = ai;
                best = Math.max(best, minimax(position, depth + 1, false));
                position[i] = 0;
            }
            return best;
        }

        int best = Integer.MAX_VALUE;
        for (int i = 0; i < position.length; i++) {
            if (position[i] != 0) continue;
            position[i] = human;
            best = Math.min(best, minimax(position, depth + 1, true));
            position[i] = 0;
        }
        return best;
    }

    private char getWinner() {
        int[][] lines = {
            {0, 1, 2}, {3, 4, 5}, {6, 7, 8},
            {0, 3, 6}, {1, 4, 7}, {2, 5, 8},
            {0, 4, 8}, {2, 4, 6}
        };
        for (int[] line : lines) {
            char a = board[line[0]];
            if (a != 0 && a == board[line[1]] && a == board[line[2]]) return a;
        }
        return 0;
    }

    private boolean isDraw() {
        for (char cell : board) if (cell == 0) return false;
        return true;
    }

    @Override
    public void dispose() {
        batch.dispose();
        shapes.dispose();
        titleFont.dispose();
        statusFont.dispose();
        markFont.dispose();
        buttonFont.dispose();
        toggleFont.dispose();
        regularFontGenerator.dispose();
        boldFontGenerator.dispose();
    }
}
