package com.github.computer114514.user.controller;

import com.aliyun.oss.OSSClient;
import com.aliyun.oss.model.MatchMode;
import com.aliyun.oss.model.PolicyConditions;
import com.github.computer114514.common.entity.ResponseEntity;
import com.github.computer114514.user.config.OssProperties;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/oss")
@RequiredArgsConstructor
public class OssSignController {
    @Resource
    private OssProperties ossProperties;

//    @Value("${aliyun.oss.endpoint}")
//    private String endpoint;
//    @Value("${aliyun.oss.access-key-id}")
//    private String accessKeyId;
//    @Value("${aliyun.oss.access-key-secret}")
//    private String accessKeySecret;
//    @Value("${aliyun.oss.bucket-name}")
//    private String bucketName;
//    @Value("${aliyun.oss.dir-prefix}")
//    private String dirPrefix;

    /**
     * 获取 OSS 直传签名凭证
     */
    @GetMapping("/sign")
    public ResponseEntity<Map<String, String>> getOssSign() {
        String endpoint = ossProperties.getEndpoint();
        String accessKeyId = ossProperties.getAccessKeyId();
        String accessKeySecret = ossProperties.getAccessKeySecret();
        String bucketName = ossProperties.getBucketName();
        String dirPrefix = ossProperties.getDirPrefix();
        // 1. 设置签名过期时间（例如 30 秒后过期）
        long expireTime = 30;
        long expireEndTime = System.currentTimeMillis() + expireTime * 1000;
        Date expiration = new Date(expireEndTime);

        // 2. 生成按日期分类的目录，避免单文件夹文件过多
        String dir = dirPrefix + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd/"));

        // 3. 构建 Policy（限制只能上传到指定目录，且文件大小不超过 10MB）
        PolicyConditions policyConds = new PolicyConditions();
        policyConds.addConditionItem(PolicyConditions.COND_CONTENT_LENGTH_RANGE, 0, 10485760); // 10MB
        policyConds.addConditionItem(MatchMode.StartWith, PolicyConditions.COND_KEY, dir);

        // 4. 生成签名
        OSSClient ossClient = new OSSClient(endpoint, accessKeyId, accessKeySecret);
        String postPolicy = ossClient.generatePostPolicy(expiration, policyConds);
        byte[] binaryData = postPolicy.getBytes(StandardCharsets.UTF_8);
        String encodedPolicy = Base64.getEncoder().encodeToString(binaryData);
        String postSignature = ossClient.calculatePostSignature(postPolicy);
        String host = "https://" + bucketName + "." + endpoint;
        ossClient.shutdown();

        // 5. 组装返回给前端的数据
        Map<String, String> respMap = new LinkedHashMap<>();
        respMap.put("OSSAccessKeyId", accessKeyId);
        respMap.put("policy", encodedPolicy);
        respMap.put("signature", postSignature);
        respMap.put("dir", dir);
        respMap.put("host", host);
        respMap.put("expire", String.valueOf(expireEndTime / 1000));

        return ResponseEntity.success(respMap);
    }
}