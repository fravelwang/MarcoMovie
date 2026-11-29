package com.pilipala.marcomovie;

import android.content.Context;
import java.io.File;
import java.io.FileInputStream;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * 王二小系站点的域名表（App 自己的 {@code files/AiWex/siteconfig}，Go 代理也在读它）。
 *
 * <p>为什么需要：这些站的详情页地址是可以直接拼出来的（{@code /index.php/vod/detail/id/<数字>.html}），
 * 以前靠拦截插件请求记页面，插件换实现就断；直接读域名表更稳，也不碰插件内部。
 */
final class WexSiteConfig {

    private static volatile JSONObject cache;

    private WexSiteConfig() {}

    /** 站点 slug（如 huajuan）对应的第一个 https 域名，带结尾斜杠；找不到返回空串。 */
    static String firstHost(Context context, String slug) {
        String key = slug == null ? "" : slug.trim().toLowerCase(Locale.ROOT);
        if (key.isEmpty() || context == null) return "";
        JSONObject data = load(context);
        JSONArray hosts = data == null ? null : data.optJSONArray(key);
        if (hosts == null) return "";
        String http = "";
        for (int i = 0; i < hosts.length(); i++) {
            String host = hosts.optString(i, "").trim();
            if (host.startsWith("https://")) return host.endsWith("/") ? host : host + "/";
            if (http.isEmpty() && host.startsWith("http://")) http = host;
        }
        if (!http.isEmpty()) return http.endsWith("/") ? http : http + "/";
        return "";
    }

    /** 从插件类名推域名表的键：{@code csp_AiNewHuaJuanGuard → huajuan}。 */
    static String slugOf(String api) {
        String value = api == null ? "" : api.trim();
        if (value.startsWith("csp_")) value = value.substring(4);
        if (value.startsWith("AiNew")) value = value.substring(5);
        else if (value.startsWith("WexAi")) value = value.substring(5);
        else if (value.startsWith("Ai")) value = value.substring(2);
        if (value.endsWith("Guard")) value = value.substring(0, value.length() - 5);
        return value.toLowerCase(Locale.ROOT);
    }

    private static JSONObject load(Context context) {
        JSONObject data = cache;
        if (data != null) return data;
        synchronized (WexSiteConfig.class) {
            if (cache != null) return cache;
            File file = new File(context.getFilesDir(), "AiWex/siteconfig");
            if (!file.isFile()) return null;
            try (FileInputStream in = new FileInputStream(file);
                    ByteArrayOutputStream out = new ByteArrayOutputStream()) {
                byte[] buffer = new byte[8192];
                for (int n; (n = in.read(buffer)) != -1; ) out.write(buffer, 0, n);
                cache = new JSONObject(new String(out.toByteArray(), StandardCharsets.UTF_8));
                return cache;
            } catch (Exception error) {
                AppLog.w("WexConfig", "siteconfig unreadable: " + error);
                return null;
            }
        }
    }
}
