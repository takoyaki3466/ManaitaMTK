package com.takoy3466.manaitamtk.core.keyMapping;

/**
 * キー名(KeyMappingRegister#register に渡す名前)。
 * クライアントのキー登録(MTKKeyMappings)と、サーバー側の判定(MTKKeyAction#is)の両方で使うため、
 * サーバーでも読み込める共通の場所に置いています。
 */
public final class MTKKeyNames {
    public static final String HELMET = "helmetsetting";
    public static final String FLY_SPEED = "flyspeedsetting";
    public static final String MAGNIFICATION = "magnification_key";
    public static final String SWITCHER_OPEN = "mtk_switcher_open_key";
    public static final String SWITCHER_SELECT = "mtk_switcher_select_key";
    public static final String SWITCH_EXTERMINATION = "mtk_switch_extermination";

    private MTKKeyNames() {
    }
}
