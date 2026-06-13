package com.naiterui.ehp.bs.doctor.utils;


import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;


/**
 * Created by IntelliJ IDEA
 * User: Administrator
 * Date: 2024/7/16
 * Time: 14:44
 *
 * @author Administrator
 */
@Slf4j
public class HttpRequestUtil {

    /**
     * 调用其它的业务接口返回对象
     *
     * @param requestUrl 请求地址
     * @param jsonBody   请求参数
     * @param appId      密钥
     * @return String
     */
    public static String doPostRequest(String requestUrl, String jsonBody, String appId) {

        try {
            URL url = new URL(requestUrl);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("POST");
            connection.setDoOutput(true);
            connection.setRequestProperty("Content-type", "application/json");
            if (StringUtils.isNotEmpty(appId)) {
                connection.setRequestProperty("appId", appId);
            }
            connection.connect();

            bytesToOutputStream(jsonBody.getBytes(), connection.getOutputStream());

            if (connection.getResponseCode() == HttpURLConnection.HTTP_OK) {
                byte[] b = getBytesFromInputStream(connection.getInputStream());
                String responseMessage = new String(b);
                log.info("接口调用,请求参数:{},返回结果:{}", requestUrl, responseMessage);
                connection.disconnect();
                return responseMessage;
            } else {
                log.info("接口调用， post请求返回状态码:{}", connection.getResponseCode());
                return "";
            }
        } catch (Exception ex) {
            log.info("接口调用,请求参数:{}，异常信息:{}", requestUrl, ex.getMessage());
            return "";
        }
    }

    /**
     * 把字节数组写入输出流
     *
     * @param bytes
     * @throws IOException
     */
    private static void bytesToOutputStream(byte[] bytes, OutputStream out) throws IOException {
        ByteArrayInputStream in = new ByteArrayInputStream(bytes);
        byte[] b = new byte[1024];
        int len;
        while ((len = in.read(b)) != -1) {
            out.write(b, 0, len);
        }
        out.flush();
        in.close();
    }

    /**
     * 从输入流获取数据
     *
     * @param in 输入流
     * @return 字节流
     * @throws IOException
     */
    private static byte[] getBytesFromInputStream(InputStream in) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] b = new byte[1024];
        int len;
        while ((len = in.read(b)) != -1) {
            out.write(b, 0, len);
        }
        byte[] bytes = out.toByteArray();
        out.close();
        return bytes;
    }
}
