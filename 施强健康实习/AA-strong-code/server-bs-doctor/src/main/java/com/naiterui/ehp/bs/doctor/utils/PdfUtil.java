package com.naiterui.ehp.bs.doctor.utils;

import cn.hutool.core.util.StrUtil;
import com.itextpdf.html2pdf.ConverterProperties;
import com.itextpdf.html2pdf.HtmlConverter;
import com.itextpdf.io.font.PdfEncodings;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.kernel.geom.PageSize;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.font.FontProvider;
import lombok.extern.slf4j.Slf4j;

import java.io.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;


/**
 * @author zhangwenshe
 * pdf工具类
 */
@Slf4j
public class PdfUtil {

    private static final String FONT_PATH = "font/微软雅黑.ttf";


    /**
     * html转pdf
     *
     * @param inputStream  输入流
     * @param outputStream 输出流
     */
    public static void convertToPdf(InputStream inputStream, OutputStream outputStream) throws IOException {
        PdfWriter pdfWriter = new PdfWriter(outputStream);
        PdfDocument pdfDocument = new PdfDocument(pdfWriter);
        //设置为A4大小
        pdfDocument.setDefaultPageSize(PageSize.A4);

        //添加中文字体支持
        ConverterProperties properties = new ConverterProperties();
        FontProvider fontProvider = new FontProvider();

        //添加自定义字体，例如微软雅黑
        PdfFont microsoft = PdfFontFactory.createFont(FONT_PATH, PdfEncodings.IDENTITY_H, false);
        fontProvider.addFont(microsoft.getFontProgram(), PdfEncodings.IDENTITY_H);
        properties.setFontProvider(fontProvider);

        //读取Html文件流，查找出当中的&nbsp;或出现类似的符号空格字符
        inputStream = readInputStrem(inputStream);
        if (inputStream != null) {
            //生成pdf文档
            HtmlConverter.convertToPdf(inputStream, pdfDocument, properties);
            pdfDocument.close();
            pdfWriter.close();
        } else {
            log.error("html转pdf失败");
        }
    }

    /**
     * 读取HTML 流文件，并查询当中的&nbsp;或类似符号直接替换为空格
     */
    private static InputStream readInputStrem(InputStream inputStream) {
        // 定义一些特殊字符的正则表达式 如：
        String regExSpecial = "\\&[a-zA-Z]{1,10};";
        try {
            //<1>创建字节数组输出流，用来输出读取到的内容
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            //<2>创建缓存大小 1KB
            byte[] buffer = new byte[1024];
            //每次读取到内容的长度
            int len = -1;
            //<3>开始读取输入流中的内容
            //当等于-1说明没有数据可以读取了
            while ((len = inputStream.read(buffer)) != -1) {
                //把读取到的内容写到输出流中
                outputStream.write(buffer, 0, len);
            }
            //<4> 把字节数组转换为字符串
            String content = outputStream.toString();
            //<5>关闭输入流和输出流
            //            inputStream.close();
            outputStream.close();
            //            log.info("读取的内容：{}", content);
            //            判断HTML内容是否具有HTML的特殊字符标记
            Pattern compile = Pattern.compile(regExSpecial, Pattern.CASE_INSENSITIVE);
            Matcher matcher = compile.matcher(content);
            String replaceAll = matcher.replaceAll("");
            //            log.info("替换后的内容：{}", replaceAll);
            //            将字符串转化为输入流返回
            //<6>返回结果
            return getStringStream(replaceAll);
        } catch (Exception e) {
            log.error("错误信息：{}", e.getMessage());
            return null;
        }
    }

    /**
     * 将一个字符串转化为输入流
     *
     * @param sInputString 字符串
     */
    public static InputStream getStringStream(String sInputString) {
        if (StrUtil.isNotBlank(sInputString)) {
            try {
                return new ByteArrayInputStream(sInputString.getBytes());
            } catch (Exception e) {
                log.error("字符串转化为输入流失败", e);
            }
        }
        return null;
    }

    public static void main(String[] args) throws IOException {
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        FileInputStream inputStream = new FileInputStream("知情同意书.html");
        PdfUtil.convertToPdf(inputStream, byteArrayOutputStream);
        FileOutputStream fileOutputStream = new FileOutputStream("test.pdf");
        fileOutputStream.write(byteArrayOutputStream.toByteArray());
        System.out.println(1);
    }
}
