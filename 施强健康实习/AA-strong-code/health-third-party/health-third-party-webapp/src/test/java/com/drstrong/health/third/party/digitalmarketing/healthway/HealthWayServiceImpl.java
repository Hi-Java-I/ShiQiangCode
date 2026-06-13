package com.drstrong.health.third.party.digitalmarketing.healthway;

import cn.hutool.crypto.SecureUtil;
import cn.hutool.crypto.digest.DigestUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.product.util.DateUtil;
import com.drstrong.health.product.util.RedisKeyUtils;
import com.drstrong.health.redis.utils.RedisUtils;
import com.drstrong.health.third.party.digitalmarketing.healthway.properties.HealthWayProperties;
import com.drstrong.health.third.party.model.digitalmarketing.common.request.CommonRegisterRequest;
import com.drstrong.health.third.party.model.digitalmarketing.healthtask.request.AddBacklogRequest;
import com.drstrong.health.third.party.model.digitalmarketing.healthtask.request.ReviewUserStatusRequest;
import com.drstrong.health.user.constants.ActivityConstant;
import jodd.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.HttpEntity;
import org.apache.http.NameValuePair;
import org.apache.http.client.entity.UrlEncodedFormEntity;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.message.BasicNameValuePair;
import org.apache.http.util.EntityUtils;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import javax.annotation.Resource;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

import static cn.hutool.crypto.SecureUtil.sha1;

@SpringBootTest
@RunWith(SpringRunner.class)
@Slf4j
public class HealthWayServiceImpl {

    @Resource
    private HealthWayProperties healthWayProperties;

    @Resource
    private RedisUtils redisUtils;


    @Test
    public void testRegister() {
        String apiUrl = healthWayProperties.getRegisterUrl();
        String appId = healthWayProperties.getAppId();
        String secret = healthWayProperties.getSecret();

        CommonRegisterRequest commonRegisterRequest = new CommonRegisterRequest();
        commonRegisterRequest.setClientId(appId);
        commonRegisterRequest.setUserName("杜涛");
        commonRegisterRequest.setTelephone("17601614805");
        commonRegisterRequest.setRoleId("200");
        commonRegisterRequest.setRoleName("医生");
        CommonRegisterRequest.Account account = new CommonRegisterRequest.Account();
        account.setAccount("17601614805");
        account.setType("MOBILE");
        commonRegisterRequest.setAccount(account);
        CommonRegisterRequest.Hospital hospital = new CommonRegisterRequest.Hospital();
        hospital.setId("28");
        hospital.setName("泰兴市中医院");
        hospital.setDepartmentId("64");
        hospital.setDepartmentName("内科");
        hospital.setTitleId("1");
        hospital.setTitleName("主治医师");
        hospital.setProvinceName("福建");
        hospital.setCityName("福州");
        commonRegisterRequest.setHospital(hospital);
        CommonRegisterRequest.RealNameCert realNameCert = new CommonRegisterRequest.RealNameCert();
        realNameCert.setIdCardNo("350103201606225972");
        realNameCert.setFrontImageUrl("https://image-oss-prod.xiaoroujiankang.com/default/4/2.jpg");
        realNameCert.setVersoImageUrl("https://image-oss-prod.xiaoroujiankang.com/default/5/3.jpg");
        commonRegisterRequest.setRealNameCert(realNameCert);
        CommonRegisterRequest.PracticeCert practiceCert = new CommonRegisterRequest.PracticeCert();
        practiceCert.setEvidenceAttachment("");
        practiceCert.setProfessionalCertification(Arrays.asList("https://image-oss-prod.xiaoroujiankang.com/1.jpg", "https://image-oss-prod.xiaoroujiankang.com/default/12.jpg"));
        practiceCert.setQualificationCertification(Arrays.asList("https://image-oss-prod.xiaoroujiankang.com/1.jpg", "https://image-oss-prod.xiaoroujiankang.com/default/12.jpg"));
        practiceCert.setWorkCertification(Arrays.asList("https://image-oss-prod.xiaoroujiankang.com/1.jpg", "https://image-oss-prod.xiaoroujiankang.com/default/12.jpg"));
        commonRegisterRequest.setPracticeCert(practiceCert);
        commonRegisterRequest.setTimestamp(Long.toString(System.currentTimeMillis()));
        CommonRegisterRequest.BankInfo bankInfo = new CommonRegisterRequest.BankInfo();
        bankInfo.setBankNumber("1234654789");
        bankInfo.setBankType("102");
        bankInfo.setBankTypeName("中国工商银行");
        bankInfo.setBindMobile("17601614805");
        commonRegisterRequest.setBankInfo(bankInfo);
        //转化为jsonObject
        String json = JSON.toJSONString(commonRegisterRequest);
        JSONObject jsonObject = JSON.parseObject(json);
        Map<String, Object> paramMap = new HashMap<>();
        for (Object key : jsonObject.keySet()) {
            paramMap.put(key.toString(), jsonObject.get(key));
        }
        StringBuilder stringBuilder = new StringBuilder();
        String[] keyArray = paramMap.keySet().toArray(new String[0]);
        Arrays.sort(keyArray);
        stringBuilder.append(appId);
        for (String key : keyArray) {
            stringBuilder.append(key).append(paramMap.get(key));
        }
        String codes = stringBuilder.append(secret).toString();
        String sign = org.apache.commons.codec.digest.DigestUtils.shaHex(codes).toUpperCase();

        paramMap.put("appId", appId);
        paramMap.put("sign", sign);
        String rep = "";
        log.info("请求参数：{}", JSONObject.toJSONString(paramMap));
        try {
            rep = httpPost(apiUrl, paramMap);
        } catch (IOException e) {
            e.printStackTrace();
        }
        log.info("返回结果：{}", rep);
    }


    public String httpPost(String url, Map<String, Object> params) throws IOException {
        CloseableHttpClient httpclient = HttpClients.createDefault();
        try {
            HttpPost httpPost = new HttpPost(url);
            if (params != null && params.size() > 0) {
                List<NameValuePair> valuePairs = new ArrayList<NameValuePair>(
                        params.size());
                for (Map.Entry<String, Object> entry : params.entrySet()) {
                    NameValuePair nameValuePair = new BasicNameValuePair(
                            entry.getKey(), String.valueOf(entry.getValue()));
                    valuePairs.add(nameValuePair);
                }
                UrlEncodedFormEntity formEntity = new UrlEncodedFormEntity(
                        valuePairs, "UTF-8");
                httpPost.setEntity(formEntity);
                log.info("请求参数：{}", formEntity);
            }

            CloseableHttpResponse resp = httpclient.execute(httpPost);
            try {
                HttpEntity entity = resp.getEntity();
                String respContent = EntityUtils.toString(entity, "UTF-8").trim();
                return respContent;
            } finally {
                resp.close();
            }

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        } finally {
            httpclient.close();
        }

    }

    @Test
    public void testApiSecret() {
        String uuid = UUID.randomUUID().toString().replace("-", "");
        String client_secret = sha1(uuid + "cnstrong");
        System.out.println(client_secret.toUpperCase());
    }

    @Test
    public void testApiKey() {
        String chars = "0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ";

        // 1. 生成UUID并移除连字符
        UUID uuid = UUID.randomUUID();
        String uuidStr = uuid.toString().replaceAll("-", "");

        // 2. 分段处理字符串
        StringBuilder appKey = new StringBuilder();
        for (int i = 0; i < 8; i++) {
            String str = uuidStr.substring(i * 4, i * 4 + 4);
            // 3. 解析十六进制字符串
            long x = Long.parseLong(str, 16);
            // 4. 模运算获取字符索引
            int index = (int) (x % 0x3E);
            appKey.append(chars.charAt(index));
        }
        System.out.println(appKey);
    }

    @Test
    public void testCode() {
        String prefix = "TP";
        StringBuilder number = new StringBuilder();
        number.append(prefix);
        number.append(DateUtil.formatDate(new Date(), "yyMMdd"));
        long serialNumber = redisUtils.incr(RedisKeyUtils.getSerialNum(), 1L);
        number.append(String.format("%05d", serialNumber));
        System.out.println(number);
    }

    @Test
    public void testRequest() {
        /* ===================== 1、请求示例 =========================== */
//        String url = "http://localhost:9001/healthtask/backlog/add";
        String url = "http://localhost:9001/healthtask/user/status";
//        AddBacklogRequest backlogRequest = new AddBacklogRequest();
//        backlogRequest.setOperation(1);
//        backlogRequest.setOwnerPhone("18858411495");
//        backlogRequest.setBacklogType(101);
//        backlogRequest.setExpiredTime("2025-10-31 23:59:59");
//        backlogRequest.setBacklogTitle("慧医道待办");
//        backlogRequest.setBacklogSubTitle("您参加的数字营销项目中发布的内容审核被驳回，请前往查看。");
//        backlogRequest.setBacklogContent("数字营销项目任务审核驳回");
//        backlogRequest.setBacklogUrl("https://discoverer.aihuoshi.net/#/pages/list/listDetail?id=1228");
//        backlogRequest.setBacklogOwnerType(0);
//        backlogRequest.setProjectId("1228");

        List<ReviewUserStatusRequest> userStatusRequestList = new ArrayList<>();
        ReviewUserStatusRequest reviewUserStatusRequest = new ReviewUserStatusRequest();
        reviewUserStatusRequest.setOwnerStatus(3);
        reviewUserStatusRequest.setOwnerPhone("18857896722");
        reviewUserStatusRequest.setOwnerRemarks("自测慧医道三要素校验不通过，注册失败");
        ReviewUserStatusRequest reviewUserStatusRequest1 = new ReviewUserStatusRequest();
        reviewUserStatusRequest1.setOwnerStatus(4);
        reviewUserStatusRequest1.setOwnerPhone("18758326713");
        reviewUserStatusRequest1.setOwnerRemarks("自测慧医道三要素校验不通过，注册失败");
        userStatusRequestList.add(reviewUserStatusRequest);
        userStatusRequestList.add(reviewUserStatusRequest1);


        /* ===================== 2、签名 =========================== */
        String apiKey = "KaxD4ipv";
        String apiSecret = "767F81BA6E693C91FFC721AE4C20F50FC7BAE015";
//        String apiKey = "JCvbAskQ";
//        String apiSecret = "322D558D543814BD5697BFC4667442C9E7830D7B";
//        String body = JSONObject.toJSONString(backlogRequest);
        String body = JSONObject.toJSONString(userStatusRequestList);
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
                .header("env", String.valueOf(6))
                .execute();

        String responseBody = response.body();

        System.out.println("[响应] URL: " + url + ", 响应: " + responseBody);

    }

    @Test
    public void testRequestHandshake() {
        String url = "http://localhost:9001/healthtask/healthWayHandshake?thirdPartyUserId=13774503568&ts=1744015312000&sign=0dee3d2421d8f791903b298d831ae9a087c97002";
        HttpResponse response = HttpUtil.createGet(url).execute();
        String responseBody = response.body();
        System.out.println("[响应] URL: " + url + ", 响应: " + responseBody);
    }

}
