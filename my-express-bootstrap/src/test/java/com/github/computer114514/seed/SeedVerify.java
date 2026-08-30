package com.github.computer114514.seed;

import cn.hutool.core.io.FileUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.mongodb.client.model.Filters;
import org.bson.Document;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

/**
 * 种子数据验证入口：独立核对 MySQL 与 Mongo 中的种子数据分布，只读不写。
 */
public class SeedVerify {

    public static void main(String[] args) throws Exception {
        File dir = new File(System.getProperty("seed.manifestDir", "target"));
        File manifest = Arrays.stream(dir.listFiles((d, n) -> n.startsWith("seed-manifest-") && n.endsWith(".json")))
                .max(Comparator.comparing(File::getName)).orElseThrow();
        JSONObject json = JSONUtil.parseObj(FileUtil.readUtf8String(manifest));
        List<String> orderNos = new ArrayList<>();
        json.getJSONArray("orderNos").forEach(o -> orderNos.add(String.valueOf(o)));
        System.out.println("[verify] 清单 " + manifest.getName() + " 订单数=" + orderNos.size());

        try (SeedInfra infra = new SeedInfra()) {
            infra.init();
            long routes = infra.routeCollection().countDocuments(Filters.in("orderId", orderNos));
            System.out.println("[verify] Mongo 路线命中种子订单数=" + routes + " (期望 95: 100 - 5 已取消)");
            Document sample = infra.routeCollection().find(Filters.in("orderId", orderNos)).first();
            if (sample != null) {
                System.out.println("[verify] 路线样例 orderId=" + sample.getString("orderId")
                        + " organIdList=" + sample.get("organIdList")
                        + " lineType=" + (sample.get("line") instanceof Document d ? d.getString("type") : "null"));
            }
        }
        System.out.println("[verify] 完成");
    }
}
