package com.takoy3466.manaitamtk.capability.api;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;

import java.util.function.Supplier;

/**
 * ItemStackのNBTを読み書きする「窓口」としてのCapabilityです。
 * <p>
 * 値は stack.tag.MTKCapability.&lt;tagName&gt; に保存されます。
 * ItemStackのNBTなので、ワールドへの保存とクライアントへの同期はバニラが自動で行います。
 * そのため独自の同期パケットは不要です。
 * <p>
 * インスタンスは必ず ItemStack ごとに作り(Item#initCapabilities内で new する)、
 * {@link CapabilityProviders#of} で提供してください。
 */
public abstract class AbstractCapability<T> {
    public static final String ROOT_TAG = "MTKCapability";

    protected final ItemStack stack;
    private final String tagName;
    private final CapabilityDataType<T> dataType;
    private final Supplier<T> defaultValue;

    protected AbstractCapability(ItemStack stack, String tagName, CapabilityDataType<T> dataType, Supplier<T> defaultValue) {
        this.stack = stack;
        this.tagName = tagName;
        this.dataType = dataType;
        this.defaultValue = defaultValue;
    }

    protected AbstractCapability(ItemStack stack, String tagName, CapabilityDataType<T> dataType, T defaultValue) {
        this(stack, tagName, dataType, () -> defaultValue);
    }

    public ItemStack getStack() {
        return stack;
    }

    public String getTagName() {
        return tagName;
    }

    public CapabilityDataType<T> getDataType() {
        return dataType;
    }

    /**
     * NBTから値を読みます。まだ保存されていなければデフォルト値を返します。
     */
    public T getData() {
        CompoundTag root = stack.getTagElement(ROOT_TAG);
        if (root == null || !root.contains(tagName)) {
            return defaultValue.get();
        }
        return dataType.read(root, tagName);
    }

    /**
     * NBTに値を書き込みます。サーバー側で呼べば次のインベントリ同期でクライアントにも反映されます。
     */
    public void setData(T value) {
        dataType.write(stack.getOrCreateTagElement(ROOT_TAG), tagName, value);
    }

    public boolean hasStoredData() {
        CompoundTag root = stack.getTagElement(ROOT_TAG);
        return root != null && root.contains(tagName);
    }
}
