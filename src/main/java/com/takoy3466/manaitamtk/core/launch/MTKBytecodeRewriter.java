package com.takoy3466.manaitamtk.core.launch;

import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.*;

/**
 * 第2段階: 全クラスのバイトコードを書き換え、生死に関わる値を「見る」すべての場所に MTKHooks を挟みます。
 * <ul>
 *     <li>呼び出し側: {@code x.getHealth()} → {@code MTKHooks.health(x.getHealth(), x)}</li>
 *     <li>メソッドの中身: getHealth などを定義・上書きしているメソッドの return 直前に MTKHooks を挟む</li>
 * </ul>
 * 他Modが getHealth の中身をMixinで書き換えても、呼び出し側で最終的な値が決まるので負けません。
 * <p>
 * 注意: このクラスはMinecraftのクラスを一切参照してはいけません(クラス読み込みの最初期に使われるため)。
 */
public final class MTKBytecodeRewriter {
    static final String HOOKS = "com/takoy3466/manaitamtk/authority/MTKHooks";

    /** 書き換えないパッケージ(自分自身・Java本体・ローダー類) */
    private static final String[] EXCLUDED = {
            "com/takoy3466/manaitamtk/core/launch/",
            "com/takoy3466/manaitamtk/authority/",
            "com/takoy3466/manaitamtk/mixin/",
            "java/", "javax/", "jdk/", "sun/", "com/sun/",
            "org/objectweb/asm/", "org/spongepowered/", "cpw/mods/",
            "net/minecraftforge/fml/loading/", "net/minecraftforge/securemodules/", "net/minecraftforge/eventbus/",
            "org/slf4j/", "org/apache/logging/", "com/google/", "it/unimi/", "io/netty/", "org/lwjgl/",
            "kotlin/", "scala/"
    };

    /**
     * 対象メソッド。名前は SRG名(本番環境) と Mojang名(開発環境) の両方で照合します。
     * SRG名は build/createSrgToMcp/output.srg で確認済み(1.20.1)。
     */
    private static final Target[] TARGETS = {
            new Target("m_21223_", "getHealth", "()F", "health", "(FLjava/lang/Object;)F", Opcodes.FRETURN),
            new Target("m_21233_", "getMaxHealth", "()F", "maxHealth", "(FLjava/lang/Object;)F", Opcodes.FRETURN),
            new Target("m_21224_", "isDeadOrDying", "()Z", "deadOrDying", "(ZLjava/lang/Object;)Z", Opcodes.IRETURN),
            new Target("m_6084_", "isAlive", "()Z", "alive", "(ZLjava/lang/Object;)Z", Opcodes.IRETURN),
            new Target("m_213877_", "isRemoved", "()Z", "removed", "(ZLjava/lang/Object;)Z", Opcodes.IRETURN),
            new Target("m_146911_", "getRemovalReason", "()Lnet/minecraft/world/entity/Entity$RemovalReason;", "removalReason",
                    "(Lnet/minecraft/world/entity/Entity$RemovalReason;Ljava/lang/Object;)Lnet/minecraft/world/entity/Entity$RemovalReason;", Opcodes.ARETURN),
    };

    private MTKBytecodeRewriter() {
    }

    public static boolean isExcluded(String internalName) {
        if (internalName == null) {
            return true;
        }
        for (String prefix : EXCLUDED) {
            if (internalName.startsWith(prefix)) {
                return true;
            }
        }
        return false;
    }

    /**
     * @return 書き換えた場合 true
     */
    public static boolean rewrite(ClassNode node) {
        if (node == null || node.methods == null || isExcluded(node.name)) {
            return false;
        }
        boolean changed = false;
        for (MethodNode method : node.methods) {
            if (method.instructions == null || method.instructions.size() == 0) {
                continue;
            }
            if (rewriteMethod(method)) {
                method.maxStack += 2;
                changed = true;
            }
        }
        return changed;
    }

    private static boolean rewriteMethod(MethodNode method) {
        boolean changed = false;
        Target own = (method.access & Opcodes.ACC_STATIC) == 0 ? find(method.name, method.desc) : null;

        for (AbstractInsnNode insn : method.instructions.toArray()) {
            int opcode = insn.getOpcode();

            // 呼び出し側: x.getHealth() の直後に MTKHooks.health(値, x) を挟む
            if (insn instanceof MethodInsnNode call
                    && (opcode == Opcodes.INVOKEVIRTUAL || opcode == Opcodes.INVOKEINTERFACE || opcode == Opcodes.INVOKESPECIAL)) {
                Target target = find(call.name, call.desc);
                if (target == null || HOOKS.equals(call.owner) || isCallWrapped(call)) {
                    continue;
                }
                method.instructions.insertBefore(call, new InsnNode(Opcodes.DUP));          // [x, x]
                InsnList after = new InsnList();                                            // [x, 値]
                after.add(new InsnNode(Opcodes.SWAP));                                      // [値, x]
                after.add(new MethodInsnNode(Opcodes.INVOKESTATIC, HOOKS, target.hook, target.hookDesc, false));
                method.instructions.insert(call, after);                                    // [新しい値]
                changed = true;
                continue;
            }

            // メソッドの中身: getHealth 自体(とその上書き)の return 直前に MTKHooks を挟む
            if (own != null && opcode == own.returnOpcode && !isReturnWrapped(insn)) {
                InsnList before = new InsnList();                                           // [値]
                before.add(new VarInsnNode(Opcodes.ALOAD, 0));                              // [値, this]
                before.add(new MethodInsnNode(Opcodes.INVOKESTATIC, HOOKS, own.hook, own.hookDesc, false));
                method.instructions.insertBefore(insn, before);
                changed = true;
            }
        }
        return changed;
    }

    private static Target find(String name, String desc) {
        for (Target target : TARGETS) {
            if (target.desc.equals(desc) && (target.srg.equals(name) || target.mcp.equals(name))) {
                return target;
            }
        }
        return null;
    }

    /** 既に書き換え済みか(二重に挟まない) */
    private static boolean isCallWrapped(MethodInsnNode call) {
        AbstractInsnNode next = nextReal(call);
        if (next == null || next.getOpcode() != Opcodes.SWAP) {
            return false;
        }
        AbstractInsnNode hook = nextReal(next);
        return hook instanceof MethodInsnNode m && m.getOpcode() == Opcodes.INVOKESTATIC && HOOKS.equals(m.owner);
    }

    private static boolean isReturnWrapped(AbstractInsnNode returnInsn) {
        AbstractInsnNode previous = previousReal(returnInsn);
        return previous instanceof MethodInsnNode m && m.getOpcode() == Opcodes.INVOKESTATIC && HOOKS.equals(m.owner);
    }

    private static AbstractInsnNode nextReal(AbstractInsnNode insn) {
        AbstractInsnNode current = insn.getNext();
        while (current != null && current.getOpcode() < 0) {
            current = current.getNext();
        }
        return current;
    }

    private static AbstractInsnNode previousReal(AbstractInsnNode insn) {
        AbstractInsnNode current = insn.getPrevious();
        while (current != null && current.getOpcode() < 0) {
            current = current.getPrevious();
        }
        return current;
    }

    private record Target(String srg, String mcp, String desc, String hook, String hookDesc, int returnOpcode) {
    }
}
