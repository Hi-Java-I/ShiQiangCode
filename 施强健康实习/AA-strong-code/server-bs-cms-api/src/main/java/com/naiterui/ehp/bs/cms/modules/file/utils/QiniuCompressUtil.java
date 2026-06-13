package com.naiterui.ehp.bs.cms.modules.file.utils;

import lombok.Getter;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * @author JiaoYuSheng
 * @date 2022-03-14 15:38
 * @program server-bs-b2c
 */
@Component
@Getter
public class QiniuCompressUtil {
    /**
     *  等比缩放，比例值为宽缩放比和高缩放比的较小值，Width 和 Height 取值范围1-9999。
     *  注意： 宽缩放比：目标宽/原图宽 高缩放比：目标高/原图高
     */
    @Value("${strong.storage.pram.quality}")
    private String baseQuality;

    /**
     * 新图的图片质量
     * 取值范围是[1, 100]，默认75。
     * 七牛会根据原图质量算出一个修正值，取修正值和指定值中的小值。
     * 注意：
     * ● 指定值后面可以增加 !，表示强制使用指定值，如100!。
     * ● 只支持原图类型：jpg。
     */
    @Value("${strong.storage.pram.thumbnail}")
    private String baseThumbSize;

    /**
     * 大图尺寸
     */
    public  String typeBigSize =  "800x800";
    /**
     * 缩略图尺寸
     */
    public  String typeThumbSize =  "400x400";
    /**
     * ICON尺寸
     */
    public  String typeIconSize =  "100x100";

    /**
     * 生成 七牛云压缩 URL
     * @param baseUrl
     * @param thumbnailPram
     * @param qualityPram
     * @return
     */
    public String generateCompressURL(String baseUrl,String thumbnailPram,String qualityPram){
        if (StringUtils.isBlank(thumbnailPram) && StringUtils.isBlank(qualityPram)){
            return baseUrl;
        }
        StringBuilder stringBuilder = new StringBuilder(baseUrl);
        stringBuilder.append("?imageMogr2");
        stringBuilder.append(StringUtils.isNotBlank(thumbnailPram) ? "/"+ baseThumbSize  +"/"+thumbnailPram :"");
        stringBuilder.append(StringUtils.isNotBlank(qualityPram) ? "/"+ baseQuality +"/"+qualityPram :"");
        return stringBuilder.toString();
    }

}
