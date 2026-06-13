package com.drstrong.health.third.party.digitalmarketing.test;

import cn.hutool.crypto.SecureUtil;
import cn.hutool.http.HttpResponse;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.third.party.digitalmarketing.healthtask.service.IHealthTaskService;
import com.drstrong.health.third.party.model.digitalmarketing.healthtask.request.AddBacklogRequest;
import com.drstrong.health.third.party.model.digitalmarketing.healthtask.response.AddBacklogResponse;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * @Author Zan
 * @Create 2025/4/9 9:06
 * @ClassName: TestController
 * @Description : 测试接口——三方回调生成待办类型
 */
@RestController
@RequestMapping("/healthtask")
@Slf4j
public class TestController {

    /**
     * 线上不用，只当作三方待办测试所用
     * @param apiKey
     * @param apiSecret
     * @param backlogRequest
     * @return
     * @throws Exception
     */
    @Deprecated
    @PostMapping("/backlog/add/test")
    @ApiOperation(value = "添加医生待办事项")
    public Result<AddBacklogResponse> addDoctorBacklogTest(@RequestHeader("apiKey") String apiKey,
                                                           @RequestHeader("apiSecret") String apiSecret,
                                                           @RequestBody @Valid AddBacklogRequest backlogRequest) throws Exception {
        /* ===================== 1、请求示例 =========================== */
        String url = "https://apitest4.drstrong.cn/health-third-party/healthtask/backlog/add";
        /* ===================== 2、签名 =========================== */
//        String apiKey = "KaxD4ipv";
//        String apiSecret = "767F81BA6E693C91FFC721AE4C20F50FC7BAE015";
//        String apiKey = "JCvbAskQ";
//        String apiSecret = "322D558D543814BD5697BFC4667442C9E7830D7B";
        String body = JSONObject.toJSONString(backlogRequest);
        String nonce = UUID.randomUUID().toString().replace("-", "");
        String timestamp = Long.toString(System.currentTimeMillis());

        Map<String, Object> params = new HashMap<>();
        if (body.startsWith("[")) {
            JSONArray jsonArray = JSONArray.parseArray(body);
            for (int i = 0; i < jsonArray.size(); i++) {
                JSONObject obj = jsonArray.getJSONObject(i);
                AtomicInteger index = new AtomicInteger(i);
                obj.forEach((key, value) -> {
                    String indexedKey = String.format("item%d_%s", index.get(), key);
                    params.put(indexedKey, value != null ? value.toString() : "");
                });
            }
        } else {
            JSONObject json = JSONObject.parseObject(body);
            json.forEach((key, value) -> params.put(key, value.toString()));
        }
        // 1. 按字典序排序参数
        Map<String, Object> sortedParams = new TreeMap<>(params);
        sortedParams.put("apiKey", apiKey); // 添加认证参数
        sortedParams.put("nonce", nonce);
        sortedParams.put("timestamp", timestamp);

        // 2. 拼接键值对
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, Object> entry : sortedParams.entrySet()) {
            if (entry.getValue() == null) continue; // 跳过空值
            sb.append(entry.getKey()).append("=").append(entry.getValue()).append("&");
        }
        if (sb.length() > 0) sb.deleteCharAt(sb.length() - 1); // 删除末尾的&

        // 3. 生成签名
        String sign = SecureUtil.hmacSha256(apiSecret).digestHex(sb.toString());

        /* ===================== 3、请求 =========================== */
        HttpResponse response = HttpUtil.createPost(url)
                .body(body)
                .header("X-Api-Key", apiKey)
                .header("X-Timestamp", timestamp)
                .header("X-Nonce", nonce)
                .header("X-Signature", sign)
                .execute();

        String responseBody = response.body();

        System.out.println("[响应] URL: " + url + ", 响应: " + responseBody);

        return Result.success(null, ResultStatus.SUCCEED.getCode(), ResultStatus.SUCCEED.getMessage());
    }
}
