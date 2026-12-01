package com.takoy3466.manaitamtk.util;

import net.minecraft.Util;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.util.Mth;

public class ManaitaTextUtil {
    private static final float COLOR_SPACING = 0.075F;
    /** 虹が1周する時間(ミリ秒) */
    private static final long CYCLE_MILLIS = 4000L;

    /** 濃くはっきりした虹色(名前・説明文用) */
    public static Component toRainbow(Component original) {
        return toRainbow(original, 1.0F, 1.0F);
    }

    /** 明るく白っぽく輝く虹色(「攻撃力 ∞」用) */
    public static Component toBrightRainbow(Component original) {
        return toRainbow(original, 0.45F, 1.0F);
    }

    /**
     * 文字ごとに色をずらした虹色にします。時間とともに右から左へ滑らかに流れます。
     * @param saturation 彩度(0で白、1で最も鮮やか)
     * @param brightness 明るさ
     */
    public static Component toRainbow(Component original, float saturation, float brightness) {
        String text = original.getString();
        MutableComponent result = Component.empty();

        // ミリ秒をそのまま float にすると(約1.7兆)小数部分が失われて色が変わらない/カクつくので、
        // 1周分の余りだけを使って 0〜1 の値にする
        float timeOffset = (float) (Util.getMillis() % CYCLE_MILLIS) / CYCLE_MILLIS;

        int index = 0;
        for (int offset = 0; offset < text.length(); ) {
            int codePoint = text.codePointAt(offset);
            offset += Character.charCount(codePoint);

            float hue = timeOffset + index * COLOR_SPACING;
            hue -= Mth.floor(hue);
            int color = Mth.hsvToRgb(hue, saturation, brightness);

            result = result.append(Component.literal(new String(Character.toChars(codePoint))).setStyle(Style.EMPTY.withColor(color & 0xFFFFFF)));
            index++;
        }

        return result;
    }
}
