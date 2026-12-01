package com.takoy3466.manaitamtk.core.launch;

import cpw.mods.modlauncher.Launcher;
import cpw.mods.modlauncher.serviceapi.ILaunchPluginService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Field;
import java.util.Map;

/**
 * MTKLaunchPlugin を modlauncher に差し込みます(リフレクションで内部の一覧に追加)。
 * <p>
 * modlauncher の内部構造に依存するため、Forgeの更新で失敗する可能性があります。
 * 失敗してもログに警告を出すだけで、第1段階(Mixin・自己修復ループ)の守りはそのまま動きます。
 */
public final class MTKLaunchPluginInstaller {
    private static final Logger LOGGER = LoggerFactory.getLogger("ManaitaMTK/Launch");
    private static boolean installed;

    private MTKLaunchPluginInstaller() {
    }

    @SuppressWarnings("unchecked")
    public static synchronized boolean install() {
        if (installed) {
            return true;
        }
        try {
            // 差し込む前に、プラグインが使うクラスをすべて読み込み・初期化しておく。
            // (差し込んだ後に初めて読み込むと、その読み込みにもプラグインが呼ばれて無限に再帰する)
            preload();

            Field handlerField = Launcher.class.getDeclaredField("launchPlugins");
            handlerField.setAccessible(true);
            Object handler = handlerField.get(Launcher.INSTANCE);

            Field pluginsField = handler.getClass().getDeclaredField("plugins");
            pluginsField.setAccessible(true);
            Map<String, ILaunchPluginService> plugins = (Map<String, ILaunchPluginService>) pluginsField.get(handler);

            plugins.put(MTKLaunchPlugin.NAME, new MTKLaunchPlugin());
            installed = true;
            LOGGER.info("[ManaitaMTK] Stage 2 (call-site rewriting) installed.");
        } catch (Throwable throwable) {
            LOGGER.warn("[ManaitaMTK] Stage 2 could not be installed. Stage 1 protections remain active.", throwable);
        }
        return installed;
    }

    private static void preload() throws ClassNotFoundException {
        ClassLoader loader = MTKLaunchPluginInstaller.class.getClassLoader();
        String[] classes = {
                "com.takoy3466.manaitamtk.core.launch.MTKLaunchPlugin",
                "com.takoy3466.manaitamtk.core.launch.MTKBytecodeRewriter",
                "com.takoy3466.manaitamtk.core.launch.MTKBytecodeRewriter$Target",
        };
        for (String name : classes) {
            Class.forName(name, true, loader);
        }
        // 処理の中で初めて通るコードも一度動かしておく
        MTKBytecodeRewriter.isExcluded("java/lang/Object");
        MTKBytecodeRewriter.rewrite(new org.objectweb.asm.tree.ClassNode());
    }

    public static boolean isInstalled() {
        return installed;
    }
}
