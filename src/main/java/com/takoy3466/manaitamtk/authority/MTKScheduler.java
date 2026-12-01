package com.takoy3466.manaitamtk.authority;

import com.takoy3466.manaitamtk.ManaitaMTK;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/** サーバーtickで数tick後に処理を実行する簡易スケジューラーです */
@Mod.EventBusSubscriber(modid = ManaitaMTK.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class MTKScheduler {
    private static final List<Task> TASKS = new ArrayList<>();

    private MTKScheduler() {
    }

    public static void schedule(int delayTicks, Runnable runnable) {
        synchronized (TASKS) {
            TASKS.add(new Task(Math.max(1, delayTicks), runnable));
        }
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        List<Runnable> due = new ArrayList<>();
        synchronized (TASKS) {
            Iterator<Task> iterator = TASKS.iterator();
            while (iterator.hasNext()) {
                Task task = iterator.next();
                if (--task.remaining <= 0) {
                    due.add(task.runnable);
                    iterator.remove();
                }
            }
        }
        for (Runnable runnable : due) {
            try {
                runnable.run();
            } catch (Throwable ignored) {
            }
        }
    }

    private static final class Task {
        private int remaining;
        private final Runnable runnable;

        private Task(int remaining, Runnable runnable) {
            this.remaining = remaining;
            this.runnable = runnable;
        }
    }
}
