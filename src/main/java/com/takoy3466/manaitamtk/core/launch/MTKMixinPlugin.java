package com.takoy3466.manaitamtk.core.launch;

import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.List;
import java.util.Set;

/**
 * Mixin設定のプラグイン。
 * <ul>
 *     <li>onLoad: Minecraftのクラスが読み込まれる前に、第2段階(MTKLaunchPlugin)を差し込む</li>
 *     <li>postApply: Mixinを適用したクラスにも確実に書き換えを入れる(他の変換との順序に左右されないため)</li>
 * </ul>
 */
public class MTKMixinPlugin implements IMixinConfigPlugin {

    @Override
    public void onLoad(String mixinPackage) {
        MTKLaunchPluginInstaller.install();
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        return true;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
    }

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
        try {
            MTKBytecodeRewriter.rewrite(targetClass);
        } catch (Throwable ignored) {
        }
    }
}
