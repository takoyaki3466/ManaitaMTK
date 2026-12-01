package com.takoy3466.manaitamtk.core;

import com.takoy3466.manaitamtk.ManaitaMTK;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

import java.util.Objects;

/**
 * キー操作を表す値です。KeyMappingRegister#register でキーを登録すると自動で作られます(IDは "modid:キー名")。
 * <p>
 * KeyMapping はクライアント専用クラスなので、サーバー側(Capability)ではこのIDで判定します。
 * 同じIDなら同じ操作とみなします(サーバーは受け取ったIDを比べるだけで、一覧を持ちません)。
 */
public final class MTKKeyAction {
    private final ResourceLocation id;

    private MTKKeyAction(ResourceLocation id) {
        this.id = Objects.requireNonNull(id);
    }

    public static MTKKeyAction of(ResourceLocation id) {
        return new MTKKeyAction(id);
    }

    public static MTKKeyAction of(String modId, String keyName) {
        return new MTKKeyAction(new ResourceLocation(modId, keyName));
    }

    public ResourceLocation id() {
        return id;
    }

    /** このModの、指定したキー名の操作か(キー名は KeyMappingRegister#register に渡したもの) */
    public boolean is(String keyName) {
        return is(ManaitaMTK.MOD_ID, keyName);
    }

    public boolean is(String modId, String keyName) {
        return id.getNamespace().equals(modId) && id.getPath().equals(keyName);
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeResourceLocation(id);
    }

    public static MTKKeyAction decode(FriendlyByteBuf buf) {
        return new MTKKeyAction(buf.readResourceLocation());
    }

    @Override
    public boolean equals(Object object) {
        return object instanceof MTKKeyAction other && id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    @Override
    public String toString() {
        return "MTKKeyAction[" + id + "]";
    }
}
