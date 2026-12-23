package io.github.wbmjunior.polish.clienttest;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.NativeImage;
import io.github.wbmjunior.polish.clienttest.mixin.MouseHandlerInvoker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.events.ContainerEventHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import org.lwjgl.glfw.GLFW;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

/**
 * Drives a real 1.21.1 client from a test thread. Fabric's client game test API only exists for newer
 * versions, so this offers the parts of it the checks use, under the same names, which keeps the checks
 * close to the ones on the main branch. It needs no loader API, so the same checks run on NeoForge too.
 *
 * <p>The game and the test take turns: at the end of a client tick the game stops and runs what the test
 * asks for, until the test waits for more ticks.
 */
public final class ClientGameTestContext {
    /** Keys and modifiers the test holds down; the game asks the window for these, which a test can't press. */
    static final Set<Integer> HELD = ConcurrentHashMap.newKeySet();

    private static final Runnable YIELD = () -> {};
    private static ClientGameTestContext running;

    private final LinkedBlockingQueue<Runnable> tasks = new LinkedBlockingQueue<>();
    private final Semaphore go = new Semaphore(0);
    private int ticksLeft = 1;
    private boolean busy;
    private volatile boolean finished;
    private int shots;

    private ClientGameTestContext() {}

    // ---- The game's side ----------------------------------------------------------------------

    /** Called at the end of every client tick. Starts the test at the first title screen. */
    static void tick(Minecraft mc, Consumer<ClientGameTestContext> test) {
        if (running == null) {
            if (mc.getOverlay() != null || mc.screen == null) return;
            if (!(mc.screen instanceof TitleScreen)) {
                mc.options.onboardAccessibility = false;
                mc.setScreen(new TitleScreen());
                return;
            }
            mc.options.pauseOnLostFocus = false;
            running = new ClientGameTestContext();
            ClientGameTestContext context = running;
            Thread t = new Thread(() -> {
                context.go.acquireUninterruptibly();
                try {
                    test.accept(context);
                } finally {
                    context.finished = true;
                    context.tasks.add(YIELD);
                }
            }, "client-test");
            t.setDaemon(true);
            t.start();
        }
        running.takeTurn(mc);
    }

    private void takeTurn(Minecraft mc) {
        if (busy || finished) return; // busy: a task of ours is itself ticking the game, as making a world does
        mc.setWindowActive(true);
        if (--ticksLeft > 0) return;
        busy = true;
        go.release();
        try {
            for (Runnable r; (r = tasks.take()) != YIELD; ) r.run();
        } catch (InterruptedException e) {
            throw new IllegalStateException(e);
        } finally {
            busy = false;
        }
    }

    // ---- The test's side ----------------------------------------------------------------------

    public void waitTicks(int ticks) {
        if (ticks <= 0) return;
        ticksLeft = ticks;
        tasks.add(YIELD);
        go.acquireUninterruptibly();
    }

    public <T> T computeOnClient(Function<Minecraft, T> f) {
        Semaphore done = new Semaphore(0);
        Object[] result = new Object[1];
        Throwable[] error = new Throwable[1];
        tasks.add(() -> {
            try {
                result[0] = f.apply(Minecraft.getInstance());
            } catch (Throwable t) {
                error[0] = t;
            } finally {
                done.release();
            }
        });
        done.acquireUninterruptibly();
        if (error[0] != null) throw new AssertionError("on the client: " + error[0], error[0]);
        @SuppressWarnings("unchecked") T t = (T) result[0];
        return t;
    }

    public void runOnClient(Consumer<Minecraft> f) {
        computeOnClient(mc -> {
            f.accept(mc);
            return null;
        });
    }

    public void waitFor(Predicate<Minecraft> ready, int timeoutTicks) {
        for (int i = 0; i < timeoutTicks; i++) {
            if (computeOnClient(ready::test)) return;
            waitTicks(1);
        }
        throw new AssertionError("still waiting after " + timeoutTicks + " ticks, on screen " + computeOnClient(mc -> String.valueOf(mc.screen)));
    }

    public void setScreen(Supplier<Screen> screen) {
        runOnClient(mc -> mc.setScreen(screen.get()));
        waitTicks(1);
    }

    public void waitForScreen(Class<? extends Screen> type) {
        waitFor(mc -> type.isInstance(mc.screen), 200);
    }

    /** Draws the current state once more and saves the picture. */
    public Path takeScreenshot(String name) {
        return computeOnClient(mc -> {
            RenderTarget target = mc.getMainRenderTarget();
            target.setClearColor(0, 0, 0, 1);
            target.clear(Minecraft.ON_OSX);
            target.bindWrite(true);
            mc.gameRenderer.render(mc.getTimer(), true);
            target.unbindWrite();
            Path file = mc.gameDirectory.toPath().resolve("screenshots").resolve(String.format("%02d-%s.png", shots++, name));
            try (NativeImage image = Screenshot.takeScreenshot(target)) {
                Files.createDirectories(file.getParent());
                image.writeToFile(file);
            } catch (java.io.IOException e) {
                throw new java.io.UncheckedIOException(e);
            }
            return file;
        });
    }

    /** Clicks the button with this translation key, with the mouse. */
    public void clickScreenButton(String key) {
        double[] at = computeOnClient(mc -> {
            AbstractWidget w = find(mc.screen, key);
            if (w == null) throw new AssertionError("no button " + key + " on " + mc.screen);
            double scale = mc.getWindow().getGuiScale();
            return new double[] {(w.getX() + w.getWidth() / 2.0) * scale, (w.getY() + w.getHeight() / 2.0) * scale};
        });
        getInput().setCursorPos(at[0], at[1]);
        getInput().pressMouse(InputConstants.MOUSE_BUTTON_LEFT);
        waitTicks(1);
    }

    private static AbstractWidget find(ContainerEventHandler in, String key) {
        for (GuiEventListener child : in.children()) {
            if (child instanceof AbstractWidget w && w.visible && w.getMessage().getContents() instanceof TranslatableContents t && t.getKey().equals(key)) return w;
            if (child instanceof ContainerEventHandler c) {
                AbstractWidget w = find(c, key);
                if (w != null) return w;
            }
        }
        return null;
    }

    // ---- Worlds -------------------------------------------------------------------------------

    /** Makes a new creative world with cheats on and waits until the player stands in it. */
    public TestSingleplayerContext createWorld(String name) {
        tasks.add(() -> {
            Minecraft mc = Minecraft.getInstance();
            LevelSettings settings = new LevelSettings(name, GameType.CREATIVE, false, Difficulty.EASY, true, new GameRules(),
                    WorldDataConfiguration.DEFAULT);
            mc.createWorldOpenFlows().createFreshLevel(name + "-" + System.currentTimeMillis(), settings,
                    new WorldOptions(1L, false, false),
                    r -> r.registryOrThrow(net.minecraft.core.registries.Registries.WORLD_PRESET)
                            .getHolderOrThrow(WorldPresets.FLAT).value().createWorldDimensions(), mc.screen);
        });
        waitTicks(1);
        waitFor(mc -> mc.player != null && mc.level != null && mc.screen == null && mc.getOverlay() == null, 2400);
        return new TestSingleplayerContext(this);
    }

    /** Joins a dedicated server and waits until the player stands in its world. */
    public void joinServer(String address) {
        runOnClient(mc -> net.minecraft.client.gui.screens.ConnectScreen.startConnecting(new TitleScreen(), mc,
                net.minecraft.client.multiplayer.resolver.ServerAddress.parseString(address),
                new net.minecraft.client.multiplayer.ServerData("test", address, net.minecraft.client.multiplayer.ServerData.Type.OTHER),
                false, null));
        waitFor(mc -> mc.player != null && mc.level != null && mc.screen == null, 2400);
    }

    public void leaveWorld() {
        tasks.add(() -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.level != null) mc.level.disconnect();
            mc.disconnect(new TitleScreen());
        });
        waitTicks(1);
        waitFor(mc -> mc.level == null && mc.screen instanceof TitleScreen, 1200);
    }

    // ---- Input --------------------------------------------------------------------------------

    public TestInput getInput() {
        return input;
    }

    private final TestInput input = new TestInput();

    /** Input through the same handlers the window's own events go through. */
    public final class TestInput {
        private double cursorX = Double.NaN;
        private double cursorY;

        public void setCursorPos(double x, double y) {
            cursorX = x;
            cursorY = y;
            runOnClient(mc -> mouse(mc).test$onMove(window(mc), x, y));
        }

        public void scroll(double amount) {
            runOnClient(mc -> {
                if (!Double.isNaN(cursorX)) mouse(mc).test$onMove(window(mc), cursorX, cursorY);
                mouse(mc).test$onScroll(window(mc), 0.0, amount);
            });
        }

        public void pressMouse(int button) {
            mouseButton(button, true);
            waitTicks(1);
            mouseButton(button, false);
        }

        public void pressKey(int key) {
            key(key, true);
            waitTicks(1);
            key(key, false);
        }

        public void holdKey(int key) {
            key(key, true);
        }

        public void releaseKey(int key) {
            key(key, false);
        }

        public void pressKey(Function<Options, KeyMapping> mapping) {
            holdKey(mapping);
            waitTicks(1);
            releaseKey(mapping);
        }

        public void holdKey(Function<Options, KeyMapping> mapping) {
            send(mapping, true);
        }

        public void releaseKey(Function<Options, KeyMapping> mapping) {
            send(mapping, false);
        }

        private void send(Function<Options, KeyMapping> mapping, boolean down) {
            InputConstants.Key k = computeOnClient(mc -> InputConstants.getKey(mapping.apply(mc.options).saveString()));
            if (k.getType() == InputConstants.Type.MOUSE) mouseButton(k.getValue(), down);
            else key(k.getValue(), down);
        }

        private void mouseButton(int button, boolean down) {
            runOnClient(mc -> {
                // The display's own pointer can report a move of its own in between, so put the cursor back first.
                if (!Double.isNaN(cursorX)) mouse(mc).test$onMove(window(mc), cursorX, cursorY);
                mouse(mc).test$onPress(window(mc), button, down ? GLFW.GLFW_PRESS : GLFW.GLFW_RELEASE, mods());
            });
        }

        private void key(int key, boolean down) {
            if (down) HELD.add(key); else HELD.remove(key);
            runOnClient(mc -> mc.keyboardHandler.keyPress(window(mc), key, GLFW.glfwGetKeyScancode(key),
                    down ? GLFW.GLFW_PRESS : GLFW.GLFW_RELEASE, mods()));
        }

        private static int mods() {
            return (HELD.contains(InputConstants.KEY_LSHIFT) ? GLFW.GLFW_MOD_SHIFT : 0)
                    | (HELD.contains(InputConstants.KEY_LCONTROL) ? GLFW.GLFW_MOD_CONTROL : 0);
        }

        private static long window(Minecraft mc) {
            return mc.getWindow().getWindow();
        }

        private static MouseHandlerInvoker mouse(Minecraft mc) {
            return (MouseHandlerInvoker) mc.mouseHandler;
        }
    }

    /** The world a check runs in, and its built-in server. */
    public static final class TestSingleplayerContext implements AutoCloseable {
        private final ClientGameTestContext context;

        TestSingleplayerContext(ClientGameTestContext context) {
            this.context = context;
        }

        public TestSingleplayerContext getServer() {
            return this;
        }

        public void runCommand(String command) {
            runOnServer(s -> s.getCommands().performPrefixedCommand(s.createCommandSourceStack(), command));
        }

        public void runOnServer(Consumer<MinecraftServer> f) {
            computeOnServer(s -> {
                f.accept(s);
                return null;
            });
        }

        public <T> T computeOnServer(Function<MinecraftServer, T> f) {
            MinecraftServer server = Minecraft.getInstance().getSingleplayerServer();
            try {
                return server.submit(() -> f.apply(server)).get(60, TimeUnit.SECONDS);
            } catch (Exception e) {
                throw new AssertionError("on the server: " + e, e);
            }
        }

        @Override
        public void close() {
            context.leaveWorld();
        }
    }
}
