package com.takoy3466.manaitamtk.capability.api;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;

import java.util.function.BiConsumer;
import java.util.function.Function;

/**
 * Capabilityが扱う値の「型」を表します。
 * NBTへの読み書き(保存・クライアント同期に使用)と、FriendlyByteBufへの読み書き(独自パケット用)をまとめて持ちます。
 */
public class CapabilityDataType<T> {

    private final T defaultValue;

    private final TagWriter<T> tagWriter;
    private final TagReader<T> tagReader;

    private final BiConsumer<FriendlyByteBuf, T> encoder;
    private final Function<FriendlyByteBuf, T> decoder;

    public CapabilityDataType(T defaultValue, TagWriter<T> tagWriter, TagReader<T> tagReader, BiConsumer<FriendlyByteBuf, T> encoder, Function<FriendlyByteBuf, T> decoder) {
        this.defaultValue = defaultValue;
        this.tagWriter = tagWriter;
        this.tagReader = tagReader;
        this.encoder = encoder;
        this.decoder = decoder;
    }

    public T getDefaultValue() {
        return defaultValue;
    }

    public void write(CompoundTag tag, String key, T value) {
        tagWriter.write(tag, key, value);
    }

    public T read(CompoundTag tag, String key) {
        return tagReader.read(tag, key);
    }

    public void encode(FriendlyByteBuf buf, T value) {
        encoder.accept(buf, value);
    }

    public T decode(FriendlyByteBuf buf) {
        return decoder.apply(buf);
    }

    @FunctionalInterface
    public interface TagWriter<T> {
        void write(CompoundTag tag, String key, T value);
    }

    @FunctionalInterface
    public interface TagReader<T> {
        T read(CompoundTag tag, String key);
    }
}
