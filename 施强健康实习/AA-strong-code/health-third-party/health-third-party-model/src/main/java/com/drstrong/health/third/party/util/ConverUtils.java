package com.drstrong.health.third.party.util;

import cn.hutool.core.codec.Base64;
import com.google.common.base.Strings;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;


/**
 * @author zhujialin
 * @date 2020/7/28
 */
public class ConverUtils {
    /**
     * 根据文件url获取文件并转换为base64编码
     *
     * @param srcUrl 文件地址
     * @param requestMethod 请求方式（"GET","POST"）
     * @return 文件base64编码
     */
    public static String netSourceToBase64(String srcUrl,String requestMethod) {
        ByteArrayOutputStream outPut = new ByteArrayOutputStream();
        byte[] data = new byte[1024 * 8];
        try {
            // 创建URL
            URL url = new URL(srcUrl);
            // 创建链接
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod(requestMethod);
            conn.setConnectTimeout(10 * 1000);

            if (conn.getResponseCode() != HttpURLConnection.HTTP_OK) {
                //连接失败/链接失效/文件不存在
                return null;
            }
            InputStream inStream = conn.getInputStream();
            int len = -1;
            while (-1 != (len = inStream.read(data))) {
                outPut.write(data, 0, len);
            }
            inStream.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
        // 对字节数组Base64编码
        Base64 encoder = new Base64();
        return encoder.encode(outPut.toByteArray());
    }

    /**
     * 将MultipartFile 图片文件编码为base64
     * @param file
     * @return
     * @throws Exception
     */
    public static String multipartFileToBase64(MultipartFile file){
        if (file == null || file.isEmpty()) {
            throw new RuntimeException("图片不能为空！");
        }
        byte[] imageBytes = null;
        String base64EncoderImg="";
        try {
            imageBytes = file.getBytes();
            base64EncoderImg = Base64.encode(imageBytes);
        } catch (IOException e) {
            e.printStackTrace();
        }
        return base64EncoderImg;
    }

    /**
     * 把base64转化文件流
     *
     * @param base64 base64
     * @return byte[] 文件流
     */
    public static byte[] decryptByBase64(String base64) {

        if (Strings.isNullOrEmpty(base64)) {
            return null;
        }
        return Base64.decode(base64.substring(base64.indexOf(",") + 1));
    }

    /**
     * inputStream转化为byte[]数组
     * @param input InputStream
     * @return byte[]
     * @throws IOException
     */
    public static byte[] toByteArray(InputStream input) throws IOException {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        byte[] buffer = new byte[4096];
        int n = 0;
        while (-1 != (n = input.read(buffer))) {
            output.write(buffer, 0, n);
        }
        return output.toByteArray();
    }


    public static void main(String[] args) {
      String base64font=  netSourceToBase64("https://qiniu.lejiehuo.com/FtlBTXYZoD-WzmqySzyGADxY3JSU","GET");
      String base64Back=netSourceToBase64("https://qiniu.lejiehuo.com/FvSnRiuAyyHdcYZOE02DP-teME_9","GET");
        System.out.println("----"+base64font);
        System.out.println(">>>>>>"+base64Back);
    }
}

