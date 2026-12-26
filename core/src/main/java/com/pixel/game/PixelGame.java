package com.pixel.game;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.graphics.*;
import com.badlogic.gdx.graphics.g3d.*;
import com.badlogic.gdx.graphics.g3d.attributes.ColorAttribute;
import com.badlogic.gdx.graphics.g3d.utils.*;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ScreenUtils;

/** First-person voxel survival prototype. Shared by desktop and Android launchers. */
public class PixelGame extends ApplicationAdapter {
    private ModelBatch batch;
    private PerspectiveCamera camera;
    private Environment environment;
    private Model grassModel, dirtModel, stoneModel;
    private final Array<ModelInstance> world = new Array<>();
    private float yaw = -90f, pitch = -12f;
    private float playerX = 0, playerZ = 0, feetY = 8;
    private float verticalVelocity = 0;
    private boolean grounded = false;
    private final Vector3 forward = new Vector3(), right = new Vector3();
    private final float worldSize = 24f;

    @Override public void create() {
        Gdx.gl.glEnable(GL20.GL_DEPTH_TEST);
        Gdx.gl.glEnable(GL20.GL_CULL_FACE);
        batch = new ModelBatch();
        environment = new Environment();
        environment.set(new ColorAttribute(ColorAttribute.AmbientLight, .72f, .72f, .78f, 1f));
        environment.add(new com.badlogic.gdx.graphics.g3d.environment.DirectionalLight()
            .set(.9f, .88f, .78f, -1f, -2f, -1f));

        ModelBuilder mb = new ModelBuilder();
        grassModel = makeBlock(mb, new Color(.24f, .58f, .25f, 1));
        dirtModel  = makeBlock(mb, new Color(.43f, .29f, .18f, 1));
        stoneModel = makeBlock(mb, new Color(.43f, .46f, .49f, 1));
        generateWorld();

        camera = new PerspectiveCamera(72, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        camera.near = .1f;
        camera.far = 120f;
        camera.position.set(playerX, feetY + 1.65f, playerZ);
        updateCamera();

        Gdx.input.setCursorCatched(true);
        Gdx.input.setInputProcessor(new InputAdapter() {
            @Override public boolean mouseMoved(int screenX, int screenY) {
                if (Gdx.input.isCursorCatched()) {
                    yaw += Gdx.input.getDeltaX() * .18f;
                    pitch = Math.max(-85f, Math.min(85f, pitch - Gdx.input.getDeltaY() * .18f));
                    updateCamera();
                }
                return true;
            }
            @Override public boolean keyDown(int keycode) {
                if (keycode == Input.Keys.ESCAPE) Gdx.input.setCursorCatched(!Gdx.input.isCursorCatched());
                if (keycode == Input.Keys.SPACE && grounded) { verticalVelocity = 7.2f; grounded = false; }
                return true;
            }
        });
    }

    private Model makeBlock(ModelBuilder builder, Color color) {
        return builder.createBox(1, 1, 1,
            new Material(ColorAttribute.createDiffuse(color)),
            VertexAttributes.Usage.Position | VertexAttributes.Usage.Normal);
    }

    private void generateWorld() {
        for (int x = -12; x < 12; x++) {
            for (int z = -12; z < 12; z++) {
                int h = terrainHeight(x, z);
                for (int y = 0; y <= h; y++) {
                    Model m = y == h ? grassModel : (y > h - 3 ? dirtModel : stoneModel);
                    world.add(new ModelInstance(m, x, y, z));
                }
            }
        }
        // A small landmark tree, built from the same reusable cube models.
        for (int y = 1; y <= 4; y++) world.add(new ModelInstance(dirtModel, 5, terrainHeight(5, 5) + y, 5));
        for (int x = 4; x <= 6; x++) for (int z = 4; z <= 6; z++)
            for (int y = 4; y <= 6; y++) world.add(new ModelInstance(grassModel, x, terrainHeight(5, 5) + y, z));
    }

    private int terrainHeight(int x, int z) {
        return 2 + (int)(1.5 * Math.sin(x * .34) + 1.2 * Math.cos(z * .29)
            + .8 * Math.sin((x + z) * .22));
    }

    private void updateCamera() {
        float yr = (float)Math.toRadians(yaw), pr = (float)Math.toRadians(pitch);
        forward.set((float)Math.cos(yr) * (float)Math.cos(pr),
                    (float)Math.sin(pr),
                    (float)Math.sin(yr) * (float)Math.cos(pr)).nor();
        camera.direction.set(forward);
        camera.up.set(Vector3.Y);
    }

    @Override public void render() {
        float dt = Math.min(Gdx.graphics.getDeltaTime(), .05f);
        movePlayer(dt);
        ScreenUtils.clear(.48f, .72f, .91f, 1f, true);
        camera.viewportWidth = Gdx.graphics.getWidth();
        camera.viewportHeight = Gdx.graphics.getHeight();
        camera.update();
        batch.begin(camera);
        for (ModelInstance block : world) batch.render(block, environment);
        batch.end();
    }

    private void movePlayer(float dt) {
        float speed = Gdx.input.isKeyPressed(Input.Keys.SHIFT_LEFT) ? 7f : 4.5f;
        right.set(forward).crs(Vector3.Y).nor();
        float dx = 0, dz = 0;
        if (Gdx.input.isKeyPressed(Input.Keys.W)) { dx += forward.x; dz += forward.z; }
        if (Gdx.input.isKeyPressed(Input.Keys.S)) { dx -= forward.x; dz -= forward.z; }
        if (Gdx.input.isKeyPressed(Input.Keys.D)) { dx -= right.x; dz -= right.z; }
        if (Gdx.input.isKeyPressed(Input.Keys.A)) { dx += right.x; dz += right.z; }
        float len = (float)Math.sqrt(dx*dx + dz*dz);
        if (len > .001f) { playerX += dx/len*speed*dt; playerZ += dz/len*speed*dt; }
        playerX = Math.max(-11.3f, Math.min(11.3f, playerX));
        playerZ = Math.max(-11.3f, Math.min(11.3f, playerZ));

        verticalVelocity -= 18f * dt;
        feetY += verticalVelocity * dt;
        float ground = terrainHeight(Math.round(playerX), Math.round(playerZ)) + 1f;
        if (feetY <= ground) { feetY = ground; verticalVelocity = 0; grounded = true; }
        camera.position.set(playerX, feetY + 1.65f, playerZ);
    }

    @Override public void resize(int width, int height) {
        if (camera != null) { camera.viewportWidth = width; camera.viewportHeight = height; camera.update(); }
    }

    @Override public void dispose() {
        batch.dispose();
        grassModel.dispose(); dirtModel.dispose(); stoneModel.dispose();
    }
}
