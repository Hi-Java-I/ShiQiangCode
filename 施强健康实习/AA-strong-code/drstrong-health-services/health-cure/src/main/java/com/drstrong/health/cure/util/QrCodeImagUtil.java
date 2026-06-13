package com.drstrong.health.cure.util;


import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * @author wuheng
 * 生成二维码图片
 */
public class QrCodeImagUtil {

    public static MultipartFile generateQRCode(String content,Integer width,Integer height,String name) throws WriterException, IOException {
        // 设置编码参数
        Map<EncodeHintType, Object> hints = new HashMap<>();
        hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");
        hints.put(EncodeHintType.MARGIN, 0);  // 设置边距为 0，去掉白色边框
        // 生成二维码
        BitMatrix bitMatrix = new MultiFormatWriter().encode(content, BarcodeFormat.QR_CODE, width, height, hints);
        // 将二维码转换为图片并保存到字节数组中
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        MatrixToImageWriter.writeToStream(bitMatrix, "PNG", byteArrayOutputStream);
        // 将字节数组封装成 MultipartFile
        byte[] byteArray = byteArrayOutputStream.toByteArray();
        MultipartFile multipartFile = new MockMultipartFile(name, name+".png", "image/png", byteArray);
        return multipartFile;
    }

}
