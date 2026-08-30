package com.github.computer114514.seed;

import cn.hutool.core.io.FileUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.mongodb.client.model.Filters;

import java.io.File;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * 种子数据清理入口：读取最新一份 seed-manifest-*.json，仅反向删除清单内的数据，
 * 绝不改动/删除任何已有数据行。
 * 删除顺序：task_waybill → transport_task → waybill → courier_task → user_order → Mongo 路线 → 补齐的基础数据。
 */
public class SeedCleaner {

    public static void main(String[] args) throws Exception {
        File manifest = latestManifest();
        if (manifest == null) {
            System.out.println("[终止] 未找到任何 seed-manifest-*.json，无需清理");
            return;
        }
        System.out.println("[清单] 使用 " + manifest.getAbsolutePath());
        JSONObject json = JSONUtil.parseObj(FileUtil.readUtf8String(manifest));

        List<String> orderNos = toStrList(json.getJSONArray("orderNos"));
        List<Long> courierTaskIds = toLongList(json.getJSONArray("courierTaskIds"));
        List<Long> waybillIds = toLongList(json.getJSONArray("waybillIds"));
        List<Long> transportTaskIds = toLongList(json.getJSONArray("transportTaskIds"));
        List<Long> taskWaybillIds = toLongList(json.getJSONArray("taskWaybillIds"));

        try (SeedInfra infra = new SeedInfra()) {
            infra.init();
            try (Connection conn = infra.jdbcConnection()) {
                long n = 0;
                n += deleteIn(conn, "DELETE FROM task_waybill WHERE id IN", taskWaybillIds);
                n += deleteIn(conn, "DELETE FROM transport_task WHERE id IN", transportTaskIds);
                n += deleteIn(conn, "DELETE FROM waybill WHERE id IN", waybillIds);
                n += deleteIn(conn, "DELETE FROM courier_task WHERE id IN", courierTaskIds);
                n += deleteIn(conn, "DELETE FROM user_order WHERE id IN", orderNos);
                n += deleteIn(conn, "DELETE FROM user WHERE id IN", toLongList(json.getJSONArray("supplementUserIds")));
                n += deleteIn(conn, "DELETE FROM courier WHERE id IN", toLongList(json.getJSONArray("supplementCourierIds")));
                n += deleteIn(conn, "DELETE FROM driver WHERE id IN", toLongList(json.getJSONArray("supplementDriverIds")));
                n += deleteIn(conn, "DELETE FROM truck WHERE id IN", toLongList(json.getJSONArray("supplementTruckIds")));
                System.out.println("[清理] MySQL 共删除 " + n + " 行");
            }
            if (!orderNos.isEmpty()) {
                long deleted = infra.routeCollection().deleteMany(Filters.in("orderId", orderNos)).getDeletedCount();
                System.out.println("[清理] Mongo 路线删除 " + deleted + " 条");
            }
        }
        System.out.println("[完成] 种子数据已清理，可用 IDEA 删除清单文件: " + manifest.getName());
    }

    private static File latestManifest() {
        File dir = new File(System.getProperty("seed.manifestDir", "target"));
        if (!dir.isDirectory()) {
            return null;
        }
        File[] files = dir.listFiles((d, name) -> name.startsWith("seed-manifest-") && name.endsWith(".json"));
        if (files == null || files.length == 0) {
            return null;
        }
        return Arrays.stream(files).max(Comparator.comparing(File::getName)).orElse(null);
    }

    /** 按 500 个一批拼接 IN 条件执行物理删除 */
    private static long deleteIn(Connection conn, String sqlPrefix, List<?> ids) throws Exception {
        if (ids == null || ids.isEmpty()) {
            return 0;
        }
        long total = 0;
        for (int i = 0; i < ids.size(); i += 500) {
            List<?> chunk = ids.subList(i, Math.min(i + 500, ids.size()));
            String marks = String.join(",", Collections.nCopies(chunk.size(), "?"));
            try (PreparedStatement ps = conn.prepareStatement(sqlPrefix + " (" + marks + ")")) {
                for (int j = 0; j < chunk.size(); j++) {
                    ps.setObject(j + 1, chunk.get(j));
                }
                total += ps.executeUpdate();
            }
        }
        return total;
    }

    private static List<Long> toLongList(JSONArray arr) {
        List<Long> list = new ArrayList<>();
        if (arr != null) {
            arr.forEach(o -> {
                if (o != null) {
                    list.add(Long.valueOf(String.valueOf(o)));
                }
            });
        }
        return list;
    }

    private static List<String> toStrList(JSONArray arr) {
        List<String> list = new ArrayList<>();
        if (arr != null) {
            arr.forEach(o -> {
                if (o != null) {
                    list.add(String.valueOf(o));
                }
            });
        }
        return list;
    }
}
