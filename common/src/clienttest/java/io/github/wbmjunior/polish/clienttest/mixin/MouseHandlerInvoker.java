package io.github.wbmjunior.polish.clienttest.mixin;

import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/** The window's mouse callbacks, which are private. */
@Mixin(MouseHandler.class)
public interface MouseHandlerInvoker {
    @Invoker("onMove")
    void test$onMove(long window, double x, double y);

    @Invoker("onScroll")
    void test$onScroll(long window, double x, double y);

    @Invoker("onPress")
    void test$onPress(long window, int button, int action, int modifiers);
}
