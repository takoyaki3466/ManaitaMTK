package com.takoy3466.manaitamtk.core.launch;

import cpw.mods.modlauncher.api.ITransformerActivity;
import cpw.mods.modlauncher.serviceapi.ILaunchPluginService;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.ClassNode;

import java.util.EnumSet;

/**
 * 第2段階の本体。modlauncher に差し込まれ、ゲーム側で読み込まれるすべてのクラスを MTKBytecodeRewriter に通します。
 * Phase.AFTER(Mixin などの変換の後)で処理します。
 * <p>
 * 注意: このクラスの処理中に、まだ読み込まれていない自Modのクラスを使ってはいけません。
 * そのクラスの読み込みにもこのプラグインが呼ばれ、無限に再帰します(StackOverflowError)。
 * 使うクラスは MTKLaunchPluginInstaller が登録前にすべて読み込みます。
 */
public class MTKLaunchPlugin implements ILaunchPluginService {
    public static final String NAME = "manaitamtk_authority";
    private static final String OWN_PACKAGE = "com/takoy3466/manaitamtk/core/launch/";

    private static final EnumSet<Phase> NONE = EnumSet.noneOf(Phase.class);
    private static final EnumSet<Phase> AFTER = EnumSet.of(Phase.AFTER);

    /** 再入防止(処理中に別クラスの読み込みが起きても、そのクラスは素通りさせる) */
    private static final ThreadLocal<boolean[]> BUSY = ThreadLocal.withInitial(() -> new boolean[1]);

    @Override
    public String name() {
        return NAME;
    }

    @Override
    public EnumSet<Phase> handlesClass(Type classType, boolean isEmpty) {
        if (isEmpty) {
            return NONE;
        }
        String name = classType.getInternalName();
        // 自分自身は文字列比較だけで除外する(ここで他のクラスを読み込まない)
        if (name.startsWith(OWN_PACKAGE)) {
            return NONE;
        }
        boolean[] busy = BUSY.get();
        if (busy[0]) {
            return NONE;
        }
        busy[0] = true;
        try {
            return MTKBytecodeRewriter.isExcluded(name) ? NONE : AFTER;
        } finally {
            busy[0] = false;
        }
    }

    @Override
    public int processClassWithFlags(Phase phase, ClassNode classNode, Type classType, String reason) {
        if (!ITransformerActivity.CLASSLOADING_REASON.equals(reason)) {
            return ComputeFlags.NO_REWRITE;
        }
        boolean[] busy = BUSY.get();
        if (busy[0]) {
            return ComputeFlags.NO_REWRITE;
        }
        busy[0] = true;
        try {
            return MTKBytecodeRewriter.rewrite(classNode) ? ComputeFlags.SIMPLE_REWRITE : ComputeFlags.NO_REWRITE;
        } catch (Throwable throwable) {
            // 1クラスの失敗でゲームを止めない(第1段階の守りは残る)
            return ComputeFlags.NO_REWRITE;
        } finally {
            busy[0] = false;
        }
    }
}
