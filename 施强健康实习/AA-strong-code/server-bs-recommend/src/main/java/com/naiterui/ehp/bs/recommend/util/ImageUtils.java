package com.naiterui.ehp.bs.recommend.util;

import java.awt.image.BufferedImage;
import java.awt.image.RenderedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;

import javax.imageio.ImageIO;

import org.apache.commons.codec.binary.Base64;
import org.im4java.core.ConvertCmd;
import org.im4java.core.GMOperation;
import org.im4java.core.GraphicsMagickCmd;
import org.im4java.core.IM4JavaException;
import org.im4java.core.IMOperation;
import org.im4java.core.Stream2BufferedImage;
import org.im4java.process.StandardStream;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bs.recommend.exception.ExceptionCodes;
import com.naiterui.ehp.bs.recommend.vo.prescription.sign.SignatureTextVO;
import com.naiterui.ehp.bs.recommend.vo.prescription.sign.SignatureVO;

/**
 * 图片缩放,图片合成 工具
 * <P>File name : ImagesUtil.java </P>
 * <P>Author : liudelong </P>
 * <P>Date : 2017年08月10日 </P>
 */
public class ImageUtils {

    private static final Logger LOGGER = LoggerFactory.getLogger(ImageUtils.class);

    public static void drawImg(SignatureVO signatureVO)
            throws IOException,
            InterruptedException,
            IM4JavaException {

        // op.resize(width, height);
        // op.font("/usr/share/fonts/chinese/TrueType/MSYH.TTF").pointsize(24).gravity("center").fill("#E2231A").draw("text
        // 0,0 '" + signatureTextVO.getText() + "'");
        GraphicsMagickCmd cmd = new GraphicsMagickCmd("convert");
        // ConvertCmd cmd = new ConvertCmd(true);
        setGMOS(cmd);
        cmd.setErrorConsumer(StandardStream.STDERR);
        // GMOperation op = new GMOperation();
        IMOperation op = new IMOperation();
        op.size(signatureVO.getWidth(), signatureVO.getHeight());
        op.addImage("xc:none");
        op.fill("none").bordercolor("#ED7B75").border(4).fill("none");
        /*for (SignatureTextVO signatureText : signatureTextList) {
            op.quality(signatureVO.getQuality());
            
            StringBuilder textBuilder = new StringBuilder();
            textBuilder.append("text").append(" ").append(signatureText.getCoordinateX()).append(",").append(signatureText.getCoordinateY())
                    .append(" ").append("'").append(signatureText.getText()).append("'");
            op.font(signatureText.getFontType()).gravity(signatureText.getGravity()).pointsize(signatureText.getFontSize())
                    .fill(signatureText.getFontColor())
                    .draw(textBuilder.toString());

            orgPicPath = drawPicPath;
        }*/
        op.addImage("png:-");
        // op.dissolve();
        Stream2BufferedImage s2b = new Stream2BufferedImage();
        cmd.setOutputConsumer(s2b);
        cmd.run(op);
        BufferedImage img = s2b.getImage();
        LOGGER.info(imgToBase64String(img, "png"));

        /*ProcessTask proccessTask = cmd.getProcessTask(op);
        try {
            proccessTask.get();
        } catch (ExecutionException e) {
            e.printStackTrace();
        }
        if (proccessTask.isDone()) {
            LOGGER.info("已完成绘制,signatureTextVO:" + signatureTextList.get(2).toString());
        }*/
    }


    public static String drawSignatureInMem(List<SignatureTextVO> signatureTextList, String sourceCanvas)
            throws IOException, InterruptedException, IM4JavaException {
        GraphicsMagickCmd cmd = new GraphicsMagickCmd("convert");
        // ConvertCmd cmd = new ConvertCmd(true);
        setGMOS(cmd);
        GMOperation op = new GMOperation();
        // IMOperation op = new IMOperation();
        op.addImage();
        op.quality(100d);
        for (SignatureTextVO signatureText : signatureTextList) {
            StringBuilder textBuilder = new StringBuilder();
            textBuilder.append("text").append(" ").append(signatureText.getCoordinateX()).append(",").append(signatureText.getCoordinateY())
                       .append(" ").append("'").append(signatureText.getText()).append("'");
            op.font(signatureText.getFontType()).gravity(signatureText.getGravity()).pointsize(signatureText.getFontSize())
              .fill(signatureText.getFontColor()).draw(textBuilder.toString());
        }
        op.addImage("png:-");
        Stream2BufferedImage s2b = new Stream2BufferedImage();
        cmd.setOutputConsumer(s2b);
        cmd.run(op, generateImage(sourceCanvas));

        BufferedImage img = s2b.getImage();
        return imgToBase64String(img, "png");
    }


    // base64字符串转化成图片
    // 对字节数组字符串进行Base64解码并生成图片

    public static BufferedImage generateImage(String imgStr) {
        if (imgStr == null) {
            // 图像数据为空
            return null;
        }
        try {
            // Base64解码
            byte[] b = Base64.decodeBase64(imgStr);
            ByteArrayInputStream input = new ByteArrayInputStream(b);
            BufferedImage bufferImage = ImageIO.read(input);
            return bufferImage;
        } catch (Exception e) {
            return null;
        }

    }


    public static String imgToBase64String(final RenderedImage img, final String formatName) {
        final ByteArrayOutputStream os = new ByteArrayOutputStream();
        try {
            ImageIO.write(img, formatName, os);
        } catch (IOException e) {
            LOGGER.error("图片生产异常", e);
            return null;
        }
        byte[] bytes = os.toByteArray();
        return Base64.encodeBase64String(bytes);
    }

    /**
     * @return
     *
     * @throws BusinessException
     * @Description: 根据图片地址转换为base64编码字符串
     * @Author:
     * @CreateTime:
     */
    public static String getImageStr(String imgFile) throws BusinessException {
        InputStream inputStream = null;
        byte[] data = null;
        try {
            long readStart = System.currentTimeMillis();
            inputStream = new FileInputStream(imgFile);
            data = new byte[inputStream.available()];
            inputStream.read(data);
            LOGGER.info("[recom cost]处方图文件读取 , cost:{}", System.currentTimeMillis() - readStart);
        } catch (IOException e) {
            LOGGER.error("处方图片转换BASE64异常", e);
            throw new BusinessException(ExceptionCodes.IMAGE_BASE64_CONVERT_FAIL, e);
        } finally {
            if (inputStream != null) {
                try {
                    inputStream.close();
                } catch (IOException e) {
                    LOGGER.error("处方图片转换BASE64 IO异常", e);
                }

            }
        }

        long readStart = System.currentTimeMillis();
        // 加密
        String base64Str = Base64.encodeBase64String(data);
        LOGGER.info("[recom cost]处方图文件转base64 , cost:{}", System.currentTimeMillis() - readStart);
        return base64Str;
    }

    /**
     * 根据不同系统设置
     *
     * @param cmd
     */
    private static void setOS(ConvertCmd cmd) {
        String osName = System.getProperty("os.name").toLowerCase();
        if (osName.indexOf("win") != -1) {
            // linux下不要设置此值，不然会报错
            cmd.setSearchPath("D://Program Files//GraphicsMagick-1.3.26-Q8");
        }
    }

    /**
     * 根据不同系统设置
     *
     * @param cmd
     */
    private static void setGMOS(GraphicsMagickCmd cmd) {
        String osName = System.getProperty("os.name").toLowerCase();
        if (osName.indexOf("win") != -1) {
            // linux下不要设置此值，不然会报错
            cmd.setSearchPath("D://Program Files//GraphicsMagick-1.3.26-Q8");
        }
    }

}
