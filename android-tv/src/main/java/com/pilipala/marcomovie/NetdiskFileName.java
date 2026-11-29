package com.pilipala.marcomovie;

import java.util.Locale;

/**
 * 网盘文件名的单一解析出口。
 *
 * <p>为什么单独一个类：站方常用「改后缀」躲扫描（视频改成 {@code .iso}/{@code .mp3}/{@code .jpg}），
 * 这类判断以前散在 {@link NetdiskLineLabels}、夸克/百度解析器里，各写一份、口径不一。显示名、
 * 可播名、伪装判定都从这里出，新的网盘只要复用，不再各补一处。
 */
final class NetdiskFileName {

    private NetdiskFileName() {}

    /** 站点拿来伪装视频的后缀；这些文件按视频对待，不按音频/压缩包。 */
    static boolean disguised(String name) {
        String v = lower(name);
        return v.endsWith(".iso")
                || v.endsWith(".img")
                || v.endsWith(".mp3")
                || v.endsWith(".jpg")
                || v.endsWith(".jpeg")
                || v.endsWith(".png");
    }

    /** 可播名：伪装后缀统一换成 {@code .mkv}；其它名字原样返回。 */
    static String playable(String name) {
        String v = name == null ? "" : name.trim();
        if (!disguised(v)) return v;
        int dot = v.lastIndexOf('.');
        String base = dot > 0 ? v.substring(0, dot) : v;
        return base + ".mkv";
    }

    private static String lower(String name) {
        return name == null ? "" : name.trim().toLowerCase(Locale.ROOT);
    }
}
