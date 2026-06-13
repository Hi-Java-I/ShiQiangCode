package com.drstrong.health.third.party.digitalmarketing.huiyidao;

import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.third.party.model.digitalmarketing.common.request.CommonRegisterRequest;
import com.drstrong.health.third.party.model.digitalmarketing.huiyidao.request.ProjectRewardInfoRequest;
import com.drstrong.health.third.party.model.digitalmarketing.huiyidao.request.ProjectUserInfoRequest;
import com.drstrong.health.third.party.model.digitalmarketing.huiyidao.request.RegisterCheckRequest;
import com.google.gson.*;
import org.apache.http.HttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.util.DigestUtils;

import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * @Author Zan
 * @Create 2025/3/25 16:06
 * @ClassName: HydServiceImplTest
 * @Description : 慧医道本地自测
 */
@SpringBootTest
@RunWith(SpringRunner.class)
public class HydServiceImplTest {

    private static final String SQ_AUTH_KEY = "sq_auth_key";

    private static final String SQ_AUTH_SECRET = "QV^Jg1K$UC3gzP7r";

    @Test
    public void testRegisterByHyd() {
        try {
            // 1. 创建请求对象
            CommonRegisterRequest request = new CommonRegisterRequest();
            request.setUserName("张子彦");
            request.setTelephone("15336905978");
            request.setRoleName("医生");
//            request.setProvince("浙江");
//            request.setCity("杭州市");
            CommonRegisterRequest.Hospital hospital = new CommonRegisterRequest.Hospital();
            hospital.setName("防城港市妇幼保健院");
            hospital.setDepartmentName("神经内科");
            hospital.setTitleName("主治医师");
            request.setHospital(hospital);
            CommonRegisterRequest.PracticeCert practiceCert = new CommonRegisterRequest.PracticeCert();
            practiceCert.setProfessionalCertification(Arrays.asList("https://image-oss-prod.com/1.jpg", "https://image-oss-prod.com/default/12.jpg"));
//            practiceCert.setQualificationCertification(Arrays.asList("https://image-oss-prod.com/1.jpg", "https://image-oss-prod.com/default/12.jpg"));
//            practiceCert.setWorkCertification(Arrays.asList("https://image-oss-prod.com/1.jpg", "https://image-oss-prod.com/default/12.jpg"));
            request.setPracticeCert(practiceCert);
            CommonRegisterRequest.RealNameCert realNameCert = new CommonRegisterRequest.RealNameCert();
            realNameCert.setIdCardNo("330781200305210017");
//            realNameCert.setFrontImageUrl("https://image-oss-prod.com/default/4/2.jpg");
//            realNameCert.setVersoImageUrl("https://image-oss-prod.com/default/5/3.jpg");
            request.setRealNameCert(realNameCert);
            request.setTimeStamp(Long.toString(System.currentTimeMillis()));

            // 2. 发送请求
            String responseStr;
            try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
                HttpPost httpPost = new HttpPost("https://szh-simcereresearch.aihuoshi.net/v1/register/");

                SortedMap<String, Object> params = new TreeMap<>();
                params.put("userName", request.getUserName());
                params.put("telephone", request.getTelephone());
                params.put("roleName", request.getRoleName());
                params.put("province", request.getProvince());
                params.put("city", request.getCity());
                params.put("hospital", request.getHospital());
                params.put("practiceCert", request.getPracticeCert());
                params.put("realNameCert", request.getRealNameCert());
                params.put("timeStamp", request.getTimeStamp());
                params.put("secret", SQ_AUTH_SECRET);

                // 生成签名
                System.out.println(params);
                String paramsJsonStr = JSONObject.toJSONString(params);
                System.out.println(paramsJsonStr);
                String sign = DigestUtils.md5DigestAsHex(paramsJsonStr.getBytes()).toUpperCase();
                System.out.println(sign);

                // 设置Headers
                httpPost.setHeader("API-SECRET-KEY", SQ_AUTH_KEY);
                httpPost.setHeader("SIGN", sign);
                httpPost.setHeader("Content-Type", "application/json");

                // 发送原始结构请求体
                Gson gson = new Gson();
                String requestJson = gson.toJson(request);
                httpPost.setEntity(new StringEntity(requestJson, StandardCharsets.UTF_8));

                HttpResponse response = httpClient.execute(httpPost);
                responseStr = EntityUtils.toString(response.getEntity());
            }
            System.out.println("Response: " + responseStr);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Test
    public void testRegisterCheckByHyd() {
        try {
            // 1. 创建请求对象
            RegisterCheckRequest request = new RegisterCheckRequest();
            request.setUserName("张子彦");
            request.setIdCardNo("330781200305210017");
            request.setTimeStamp(String.valueOf(System.currentTimeMillis()));

            // 2. 发送请求
            String responseStr;
            try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
                HttpPost httpPost = new HttpPost("https://szh-simcereresearch.aihuoshi.net/v1/register_check/");

                SortedMap<String, String> params = new TreeMap<>();
                params.put("userName", request.getUserName());
                params.put("idCardNo", request.getIdCardNo());
                params.put("timeStamp", request.getTimeStamp());
                params.put("secret", SQ_AUTH_SECRET);
                // 生成签名
                String paramsJsonStr = JSONObject.toJSONString(params);
                String sign = DigestUtils.md5DigestAsHex(paramsJsonStr.getBytes()).toUpperCase();
                System.out.println(sign);

                // 设置Headers
                httpPost.setHeader("API-SECRET-KEY", SQ_AUTH_KEY);
                httpPost.setHeader("SIGN", sign);
                httpPost.setHeader("Content-Type", "application/json");

                // 发送原始结构请求体
                Gson gson = new Gson();
                String requestJson = gson.toJson(request);
                httpPost.setEntity(new StringEntity(requestJson, StandardCharsets.UTF_8));

                HttpResponse response = httpClient.execute(httpPost);
                responseStr = EntityUtils.toString(response.getEntity());
            }
            System.out.println("Response: " + responseStr);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Test
    public void testProjectUserInfoByHyd() {
        try {
            // 1. 创建请求对象
            ProjectUserInfoRequest request = new ProjectUserInfoRequest();
            request.setUserName("张子彦");
            request.setMobile("18858411495");
            request.setTimeStamp(String.valueOf(System.currentTimeMillis()));

            // 2. 发送请求
            String responseStr;
            try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
                HttpPost httpPost = new HttpPost("https://szh-simcereresearch.aihuoshi.net/v1/project_user_info/");

                SortedMap<String, String> params = new TreeMap<>();
                params.put("userName", request.getUserName());
                params.put("mobile", request.getMobile());
                params.put("timeStamp", request.getTimeStamp());
                params.put("secret", SQ_AUTH_SECRET);
                // 生成签名
                System.out.println(params);
                String paramsJsonStr = JSONObject.toJSONString(params);
                System.out.println(paramsJsonStr);
                String sign = DigestUtils.md5DigestAsHex(paramsJsonStr.getBytes()).toUpperCase();
                System.out.println(sign);

                // 设置Headers
                httpPost.setHeader("API-SECRET-KEY", SQ_AUTH_KEY);
                httpPost.setHeader("SIGN", sign);
                httpPost.setHeader("Content-Type", "application/json");

                // 发送原始结构请求体
                Gson gson = new Gson();
                String requestJson = gson.toJson(request);
                httpPost.setEntity(new StringEntity(requestJson, StandardCharsets.UTF_8));

                HttpResponse response = httpClient.execute(httpPost);
                responseStr = EntityUtils.toString(response.getEntity());
            }
            System.out.println("Response: " + responseStr);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    @Test
    public void testProjectRewardInfo() {
        try {
            // 1. 创建请求对象
            ProjectRewardInfoRequest request = new ProjectRewardInfoRequest();
            request.setProjectId("1228");
            request.setMobile("18858411495");
            request.setTimeStamp(String.valueOf(System.currentTimeMillis()));

            // 2. 发送请求
            String responseStr;
            try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
                HttpPost httpPost = new HttpPost("https://szh-simcereresearch.aihuoshi.net/v1/project_reward_info/");

                SortedMap<String, String> params = new TreeMap<>();
                params.put("projectId", request.getProjectId());
                params.put("mobile", request.getMobile());
                params.put("timeStamp", request.getTimeStamp());
                params.put("secret", SQ_AUTH_SECRET);
                // 生成签名
                System.out.println(params);
                String paramsJsonStr = JSONObject.toJSONString(params);
                System.out.println(paramsJsonStr);
                String sign = DigestUtils.md5DigestAsHex(paramsJsonStr.getBytes()).toUpperCase();
                System.out.println(sign);

                // 设置Headers
                httpPost.setHeader("API-SECRET-KEY", SQ_AUTH_KEY);
                httpPost.setHeader("SIGN", sign);
                httpPost.setHeader("Content-Type", "application/json");

                // 发送原始结构请求体
                Gson gson = new Gson();
                String requestJson = gson.toJson(request);
                httpPost.setEntity(new StringEntity(requestJson, StandardCharsets.UTF_8));

                HttpResponse response = httpClient.execute(httpPost);
                responseStr = EntityUtils.toString(response.getEntity());
            }
            System.out.println("Response: " + responseStr);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
