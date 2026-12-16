package um.lpm.rri.npc;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator.FreeTypeFontParameter;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator.Hinting;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.FloatArray;
import com.badlogic.gdx.utils.viewport.ScreenViewport;

/**
 * Belo polje z izogibanjem, legendo ob krogcih ter gumboma Start/Stop in Shake.
 */
public class NpcAvoidanceGame extends ApplicationAdapter {
    private static final float MARGIN = 18f;
    private static final float ROW_H = 46f;
    private static final float BUTTON_H = 46f;
    private static final float BUTTON_GAP = 10f;
    private static final String GLYPHS = " ČŠŽčšžĆĐćđ";
    private static final String HINT =
            "Levi klik v polje nastavi cilj vodje.\n"
                    + "Shake razmeče krogce in spremeni število posameznih ovir.\n"
                    + "Presledek ustavi ali sproži gibanje.";

    private static final Kind[] DRAW_ORDER = {
            Kind.LARGE, Kind.MEDIUM, Kind.SMALL, Kind.NPC, Kind.FOLLOWER, Kind.LEADER
    };

    private final Color tmp = new Color();
    private final Color ink = new Color(0.12f, 0.14f, 0.16f, 1f);
    private final Color mute = new Color(0.33f, 0.38f, 0.42f, 1f);
    private final Color startColor = new Color(0.180f, 0.490f, 0.196f, 1f);
    private final Color stopColor = new Color(0.776f, 0.157f, 0.157f, 1f);
    private final Color shakeColor = new Color(0.937f, 0.424f, 0.000f, 1f);
    private final GlyphLayout layout = new GlyphLayout();
    private final Vector3 pointer = new Vector3();
    private final TextButton stopButton = new TextButton();
    private final TextButton shakeButton = new TextButton();

    private ScreenViewport viewport;
    private ShapeRenderer shape;
    private SpriteBatch batch;
    private BitmapFont fontTitle;
    private BitmapFont fontUi;
    private BitmapFont fontTag;
    private AvoidanceModel model;

    private boolean running = true;
    private boolean ready;
    private float fieldX;
    private float fieldY;
    private float fieldSize;
    private float panelX;
    private float panelW;
    private float titleY;
    private float subtitleY;
    private float legendHeaderY;
    private float rowsTop;
    private float hintY;

    @Override
    public void create() {
        viewport = new ScreenViewport();
        shape = new ShapeRenderer();
        batch = new SpriteBatch();
        loadFonts();
        model = new AvoidanceModel();
        Gdx.input.setInputProcessor(new InputAdapter() {
            @Override
            public boolean touchDown(int screenX, int screenY, int pointer, int button) {
                if (button != Input.Buttons.LEFT || !ready) return false;
                unproject(screenX, screenY);
                return onClick(NpcAvoidanceGame.this.pointer.x, NpcAvoidanceGame.this.pointer.y);
            }

            @Override
            public boolean keyDown(int keycode) {
                if (!ready) return false;
                if (keycode == Input.Keys.SPACE) {
                    running = !running;
                    return true;
                }
                if (keycode == Input.Keys.S) {
                    model.shake();
                    return true;
                }
                return false;
            }
        });
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
        layout(viewport.getWorldWidth(), viewport.getWorldHeight());
        model.setFieldSize(fieldSize, fieldSize);
        if (!ready) {
            model.populate();
            ready = true;
        }
    }

    @Override
    public void render() {
        if (!ready) return;
        if (running) model.update(Gdx.graphics.getDeltaTime());

        viewport.apply();
        Gdx.gl.glClearColor(1f, 1f, 1f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        unproject(Gdx.input.getX(), Gdx.input.getY());
        stopButton.label = running ? "Ustavi" : "Začni";
        stopButton.color.set(running ? stopColor : startColor);
        shakeButton.label = "Premešaj";
        shakeButton.color.set(shakeColor);

        shape.setProjectionMatrix(viewport.getCamera().combined);
        drawLines();
        drawFilled();

        batch.setProjectionMatrix(viewport.getCamera().combined);
        batch.begin();
        drawTags();
        drawLegendText();
        drawButtonLabel(stopButton);
        drawButtonLabel(shakeButton);
        drawHint();
        if (!running) drawPaused();
        batch.end();
    }

    @Override
    public void dispose() {
        if (shape != null) shape.dispose();
        if (batch != null) batch.dispose();
        if (fontTitle != null) fontTitle.dispose();
        if (fontUi != null) fontUi.dispose();
        if (fontTag != null) fontTag.dispose();
    }

    private void layout(float width, float height) {
        float panelSlot = 330f;
        fieldSize = Math.min(height - 2f * MARGIN, width - panelSlot - MARGIN);
        fieldSize = Math.max(220f, fieldSize);
        fieldX = MARGIN;
        fieldY = (height - fieldSize) * 0.5f;
        panelX = fieldX + fieldSize + MARGIN;
        panelW = Math.min(360f, width - panelX - MARGIN);

        titleY = height - 26f;
        subtitleY = titleY - 34f;
        legendHeaderY = subtitleY - 36f;
        rowsTop = legendHeaderY - 28f;

        float rowsBottom = rowsTop - Kind.values().length * ROW_H;
        float buttonTop = rowsBottom - 26f;
        stopButton.set(panelX, buttonTop - BUTTON_H, panelW, BUTTON_H);
        shakeButton.set(panelX, stopButton.y - BUTTON_GAP - BUTTON_H, panelW, BUTTON_H);
        hintY = shakeButton.y - 18f;
    }

    private void drawLines() {
        Agent leader = model.leader();
        shape.begin(ShapeRenderer.ShapeType.Line);
        if (leader != null) {
            shape.setColor(leader.kind.color.r, leader.kind.color.g, leader.kind.color.b, 0.35f);
            shape.line(
                    fieldX + leader.x, fieldY + leader.y,
                    fieldX + leader.targetX, fieldY + leader.targetY);
        }
        shape.end();
    }

    private void drawFilled() {
        shape.begin(ShapeRenderer.ShapeType.Filled);
        drawFrame();
        drawTrail();
        drawTarget();
        for (Kind kind : DRAW_ORDER) {
            for (int i = 0; i < model.agents.size; i++) {
                Agent agent = model.agents.get(i);
                if (agent.kind != kind) continue;
                drawMarker(fieldX + agent.x, fieldY + agent.y, kind, kind.radius);
            }
        }
        drawLegendMarkers();
        drawButton(stopButton, stopButton.contains(pointer.x, pointer.y));
        drawButton(shakeButton, shakeButton.contains(pointer.x, pointer.y));
        shape.end();
    }

    private void drawFrame() {
        shape.setColor(0.69f, 0.75f, 0.77f, 1f);
        float x = fieldX;
        float y = fieldY;
        float s = fieldSize;
        shape.rect(x, y, s, 2f);
        shape.rect(x, y + s - 2f, s, 2f);
        shape.rect(x, y, 2f, s);
        shape.rect(x + s - 2f, y, 2f, s);
    }

    private void drawTrail() {
        Agent leader = model.leader();
        if (leader == null) return;
        FloatArray trail = leader.trail;
        int points = trail.size / 2;
        for (int i = 0; i < points; i++) {
            float t = points == 1 ? 1f : i / (float) (points - 1);
            tmp.set(leader.kind.color);
            tmp.a = 0.12f + 0.55f * t;
            shape.setColor(tmp);
            shape.circle(fieldX + trail.get(i * 2), fieldY + trail.get(i * 2 + 1), 3.1f, 12);
        }
    }

    private void drawTarget() {
        Agent leader = model.leader();
        if (leader == null) return;
        float x = fieldX + leader.targetX;
        float y = fieldY + leader.targetY;
        shape.setColor(leader.kind.color);
        shape.circle(x, y, 8f, 18);
        shape.setColor(Color.WHITE);
        shape.circle(x, y, 3.6f, 14);
    }

    private void drawMarker(float x, float y, Kind kind, float radius) {
        int segments = radius < 8f ? 14 : radius < 16f ? 20 : 28;
        float outline = Math.max(1.4f, radius * 0.07f);
        tmp.set(kind.color).lerp(Color.BLACK, 0.42f);
        shape.setColor(tmp);
        shape.circle(x, y, radius + outline, segments);
        shape.setColor(kind.color);
        shape.circle(x, y, radius, segments);
        if (!kind.mobile) {
            shape.setColor(tmp);
            shape.circle(x, y, radius * 0.34f, segments);
        }
    }

    private void drawLegendMarkers() {
        Kind[] kinds = Kind.values();
        for (int i = 0; i < kinds.length; i++) {
            Kind kind = kinds[i];
            float radius = legendRadius(kind);
            drawMarker(panelX + 4f + radius, legendCenterY(i), kind, radius);
        }
        float lineY = legendCenterY(Kind.NPC.ordinal()) - ROW_H * 0.5f;
        shape.setColor(0.82f, 0.85f, 0.88f, 1f);
        shape.rect(panelX, lineY - 0.75f, panelW, 1.5f);
    }

    private void drawButton(TextButton button, boolean hover) {
        tmp.set(button.color).lerp(Color.BLACK, 0.28f);
        shape.setColor(tmp);
        shape.rect(button.x, button.y, button.w, button.h);
        if (hover) tmp.set(button.color).lerp(Color.WHITE, 0.16f);
        else tmp.set(button.color);
        shape.setColor(tmp);
        shape.rect(button.x, button.y + 3f, button.w, button.h - 3f);
    }

    private void drawTags() {
        fontTag.setColor(Color.WHITE);
        for (int i = 0; i < model.agents.size; i++) {
            Agent agent = model.agents.get(i);
            if (agent.kind.tag == null) continue;
            layout.setText(fontTag, agent.kind.tag);
            float x = fieldX + agent.x + agent.kind.radius + 4f;
            float y = fieldY + agent.y + layout.height * 0.35f;
            if (x + layout.width > fieldX + fieldSize - 6f) {
                x = fieldX + agent.x - agent.kind.radius - 4f - layout.width;
            }
            y = MathUtils.clamp(y, fieldY + layout.height + 2f, fieldY + fieldSize - 4f);
            //fontTag.draw(batch, layout, x, y);
        }
    }

    private void drawLegendText() {
        fontTitle.setColor(ink);
        fontTitle.draw(batch, "Izogibanje", panelX, titleY);

        fontUi.setColor(mute);
        fontUi.draw(batch, "Odbijanje od sosedov in ovir", panelX, subtitleY);
        fontUi.setColor(ink);
        fontUi.draw(batch, "Legenda", panelX, legendHeaderY);

        Kind[] kinds = Kind.values();
        for (int i = 0; i < kinds.length; i++) {
            Kind kind = kinds[i];
            float textY = legendCenterY(i) + fontUi.getCapHeight() * 0.5f;
            fontUi.setColor(ink);
            fontUi.draw(batch, kind.name, panelX + 44f, textY);

            String count = Integer.toString(model.count(kind));
            layout.setText(fontUi, count);
            fontUi.setColor(kind.color);
            fontUi.draw(batch, layout, panelX + panelW - layout.width, textY);
        }
    }

    private void drawButtonLabel(TextButton button) {
        layout.setText(fontUi, button.label);
        fontUi.setColor(Color.WHITE);
        float x = button.x + (button.w - layout.width) * 0.5f;
        float y = button.y + (button.h + layout.height) * 0.5f + 1f;
        fontUi.draw(batch, layout, x, y);
    }

    private void drawHint() {
        fontUi.setColor(mute);
        fontUi.draw(batch, HINT, panelX, hintY, panelW, Align.left, true);
    }

    private void drawPaused() {
        fontUi.setColor(stopColor);
        fontUi.draw(batch, "Ustavljeno", fieldX + 12f, fieldY + fieldSize - 12f);
    }

    private float legendCenterY(int index) {
        return rowsTop - (index + 0.5f) * ROW_H;
    }

    private float legendRadius(Kind kind) {
        return Math.max(6.5f, kind.radius * 0.5f);
    }

    private boolean onClick(float x, float y) {
        if (stopButton.contains(x, y)) {
            running = !running;
            return true;
        }
        if (shakeButton.contains(x, y)) {
            model.shake();
            return true;
        }
        if (x >= fieldX && x <= fieldX + fieldSize && y >= fieldY && y <= fieldY + fieldSize) {
            model.setLeaderTarget(x - fieldX, y - fieldY);
            return true;
        }
        return false;
    }

    private void unproject(int screenX, int screenY) {
        pointer.set(screenX, screenY, 0f);
        viewport.unproject(pointer);
    }

    private void loadFonts() {
        FileHandle file = Gdx.files.internal("fonts/Roboto-Regular.ttf");
        if (!file.exists()) file = Gdx.files.classpath("fonts/Roboto-Regular.ttf");
        FreeTypeFontGenerator generator = new FreeTypeFontGenerator(file);
        fontTitle = generate(generator, 28, Color.WHITE, 0f);
        fontUi = generate(generator, 18, Color.WHITE, 0f);
        fontTag = generate(generator, 15, ink, 1.15f);
        generator.dispose();
    }

    private BitmapFont generate(FreeTypeFontGenerator generator, int size, Color color, float border) {
        FreeTypeFontParameter parameter = new FreeTypeFontParameter();
        parameter.size = size;
        parameter.color = color;
        parameter.characters = FreeTypeFontGenerator.DEFAULT_CHARS + GLYPHS;
        parameter.minFilter = Texture.TextureFilter.Linear;
        parameter.magFilter = Texture.TextureFilter.Linear;
        parameter.hinting = Hinting.Full;
        if (border > 0f) {
            parameter.borderWidth = border;
            parameter.borderColor = Color.WHITE;
            parameter.borderStraight = false;
        }
        BitmapFont font = generator.generateFont(parameter);
        font.setUseIntegerPositions(true);
        return font;
    }

    private static final class TextButton {
        float x;
        float y;
        float w;
        float h;
        String label = "";
        final Color color = new Color();

        void set(float x, float y, float w, float h) {
            this.x = x;
            this.y = y;
            this.w = w;
            this.h = h;
        }

        boolean contains(float px, float py) {
            return px >= x && px <= x + w && py >= y && py <= y + h;
        }
    }
}
