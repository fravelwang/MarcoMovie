package com.pilipala.marcomovie;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Drive browser for 阿里云盘: list a directory with {@code /adrive/v3/file/list} and turn a file in
 * that listing into a playable direct link through {@link AliShareResolver#downloadUrl}.
 *
 * <p>Protocol measured on the host on 2026-11-30 with the credential the box had just saved:
 *
 * <ul>
 *   <li>list: {@code POST https://api.aliyundrive.com/adrive/v3/file/list}, headers
 *       {@code Authorization: Bearer <access_token>} + {@code x-device-id}, body
 *       {@code {"drive_id":…,"parent_file_id":"root","limit":100,"order_by":"name",
 *       "order_direction":"ASC","marker":…}} → {@code {"items":[…],"next_marker":…}}. The
 *       response carries no {@code total}, so the browser treats {@code -1} as "unknown" and
 *       pages by {@code next_marker} only.</li>
 *   <li>play: {@code POST https://bj29.api.aliyunpds.com/v2/file/get_download_url} with
 *       {@code {"drive_id":…,"file_id":…,"expire_sec":14400}} → {@code url}; the fallback is the
 *       transcoded variants from {@link AliShareResolver#previewUrl}. Both live in the share
 *       resolver so login-expiry and error wording stay in one place.</li>
 * </ul>
 *
 * <p>{@link NetdiskEntry#fid} is the drive's own {@code file_id}; folders use it as the next
 * {@code parent_file_id}, files use it for {@code get_download_url}. The player only needs the
 * public media headers ({@code User-Agent} / {@code Referer}), never the account token.
 *
 * <p>Threading: synchronous, throws {@link IOException}, caller runs it off the UI thread.
 */
final class AliDriveClient implements NetdiskDrive {

    private static final String TAG = "AliDrive";

    private static final String LIST_URL = "https://api.aliyundrive.com/adrive/v3/file/list";

    /** Root file id every 阿里 account uses (same value the share side uses). */
    static final String ROOT_DIR = "root";

    /** One page, the size the measured URL asks for. */
    private static final int LIST_PAGE_SIZE = 100;

    private final AliLogin.Credential credential;

    AliDriveClient(AliLogin.Credential credential) {
        this.credential = credential;
    }

    @Override
    public String label() {
        return "阿里";
    }

    @Override
    public String rootDir() {
        return ROOT_DIR;
    }

    @Override
    public Page listPage(String dir, String cursor) throws IOException {
        String parent = NetdiskShareHttp.text(dir).trim();
        if (parent.isEmpty()) parent = ROOT_DIR;
        String marker = NetdiskShareHttp.text(cursor).trim();
        if (credential == null) throw new IOException(AliLogin.LOGIN_REQUIRED);
        AliLogin.Session session = AliLogin.session();
        JsonObject payload = new JsonObject();
        payload.addProperty("drive_id", session.driveId);
        payload.addProperty("parent_file_id", parent);
        payload.addProperty("limit", LIST_PAGE_SIZE);
        payload.addProperty("order_by", "name");
        payload.addProperty("order_direction", "ASC");
        if (!marker.isEmpty()) payload.addProperty("marker", marker);
        JsonObject body;
        try {
            body = AliShareResolver.post(LIST_URL, payload, session.headers());
        } catch (IOException error) {
            String reason = NetdiskShareHttp.describe(error);
            if (AliLogin.LOGIN_REQUIRED.equals(reason) || AliLogin.LOGIN_EXPIRED.equals(reason)) {
                throw error;
            }
            throw new IOException("阿里云盘列目录失败：" + reason, error);
        }
        List<NetdiskEntry> out = new ArrayList<>();
        JsonElement items = body.get("items");
        if (items != null && items.isJsonArray()) {
            for (JsonElement item : items.getAsJsonArray()) {
                if (item == null || !item.isJsonObject()) continue;
                JsonObject row = item.getAsJsonObject();
                String fid = NetdiskShareHttp.optString(row, "file_id").trim();
                String name = NetdiskShareHttp.optString(row, "name").trim();
                if (fid.isEmpty() || name.isEmpty()) continue;
                boolean isDir = "folder".equals(NetdiskShareHttp.optString(row, "type").trim());
                boolean video = "video".equals(NetdiskShareHttp.optString(row, "category").trim());
                out.add(
                        new NetdiskEntry(
                                fid,
                                name,
                                isDir,
                                NetdiskShareHttp.optLong(row, "size", 0L),
                                video));
            }
        }
        String next = NetdiskShareHttp.optString(body, "next_marker").trim();
        AppLog.w(
                TAG,
                "page ok dir="
                        + parent
                        + " cursor="
                        + (marker.isEmpty() ? "-" : marker)
                        + " n="
                        + out.size()
                        + " next="
                        + (next.isEmpty() ? "-" : next));
        return new Page(out, next, -1);
    }

    /**
     * {@link NetdiskDrive#play(String, int)}: 阿里直链只有原文件一档，{@code maxRank} 不参与选择
     * （{@link Play#rank} 恒为 0，画质守卫不会对阿里做降档）。
     */
    @Override
    public Play play(String fileId, int maxRank) throws IOException {
        String fid = NetdiskShareHttp.text(fileId).trim();
        if (fid.isEmpty()) throw new IOException("文件 id 为空，无法获取播放地址");
        if (credential == null) throw new IOException(AliLogin.LOGIN_REQUIRED);
        AliLogin.Session session = AliLogin.session();
        String url = AliShareResolver.downloadUrl(session, fid);
        if (url.isEmpty()) url = AliShareResolver.previewUrl(session, fid);
        if (url.isEmpty()) throw new IOException("阿里云盘没有给出播放地址，请稍后重试");
        AppLog.w(TAG, "play ok file=" + fid + " host=" + NetdiskShareHttp.hostOf(url));
        return new Play(url, "", 0, "", AliShareResolver.UA, AliShareResolver.REFERER);
    }
}
