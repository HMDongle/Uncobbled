package holdmydongle.uncobbled.mixin;

import generations.gg.generations.core.generationscore.common.util.TaskQueue;
import holdmydongle.uncobbled.Models;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.concurrent.BlockingQueue;

/** The original checks for work in an endless loop, which keeps one processor core fully busy. This one sleeps
 *  until there is some, then lets several models load side by side. */
@Mixin(value = TaskQueue.class, remap = false)
abstract class TaskQueueMixin {
    @Shadow @Final private BlockingQueue<Runnable> taskQueue;

    @Inject(method = "processTasks", at = @At("HEAD"), cancellable = true)
    private void waitForWork(CallbackInfo info) {
        info.cancel();
        while (true) {
            try {
                Models.read(taskQueue.take());
            } catch (InterruptedException stop) {
                return;
            } catch (Throwable error) {
                error.printStackTrace();
            }
        }
    }
}
