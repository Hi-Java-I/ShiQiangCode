package com.naiterui.ehp.bs.doctor.utils;

import com.naiterui.ehp.bp.utils.lang.ConfigUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

@Slf4j
public class ImageUrlUtil {

    public static String genFilePath(String path) {
        String  config = ConfigUtil.getString("img.file.url");
        if (StringUtils.isBlank(config)){
            log.error("config img.file.url is blank,please check config");
        }
        return config + path;
    }

    /**
     * 打赏物品域名
     *
     * @param path
     *
     * @return
     *
     * @Throws
     * @History 2016年7月27日 下午3:28:22 by wangchuan
     */
    public static String getRewardImgDomain(String path) {
        return ConfigUtil.getString("reward.img.domain") + path;
    }

    /**
     * 获取银行图片url
     * ImageUrlUtil.genBankPath()
     *
     * @param path
     *
     * @return
     *
     * @Date 2016年1月29日
     * @since 2.0.0
     */
    public static String genBankPath(String path) {
        return ImageUrlUtil.getAssetsPath() + path;
    }

    /**
     * 获取焦点图url
     * ImageUrlUtil.genBannerPath()
     *
     * @param path
     *
     * @return
     *
     * @Date 2016年1月29日
     * @since 2.0.0
     */
    public static String genBannerPath(String path) {
        String assetsPath = ImageUrlUtil.getAssetsPath();
        return assetsPath + path;
    }

    /**
     * 获取系统通知、公告（2.0IM首页通知头像）
     * ImageUrlUtil.genNoticePath()
     *
     * @param path
     *
     * @return
     *
     * @Date 2016年1月29日
     * @since 2.0.0
     */
    public static String genNoticePath(String path) {
        return ImageUrlUtil.getAssetsPath() + path;
    }

    /**
     * 获取患者上传的完整URL路径
     *
     * @param path
     *
     * @return
     *
     * @Author 王泽浩
     */
    public static String getRatientReservationPath(String path) {
        return ConfigUtil.getString("reward.img.domain") + path;
    }

    public static String getAssetsPath() {
        return ConfigUtil.getString("assets.file.url");
    }

    /**
     * 个人通知图片域名-- 患者端个人消息使用
     * ImgUtil.getNoticeImgDomain()
     *
     * @param type
     *
     * @return
     *
     * @Author chenlin
     * @Date 2016年7月25日
     * @since 1.0.0
     */
    public static String getNoticeImgDomain(int type) {
        return ConfigUtil.getString(ConfigUtil.getString("notice.img.key") + type);
    }

    /**
     * 荔湾互联网医院PC端前端域名
     *
     * @History 2016年9月2日 下午2:03:36 by wangchuan
     */
    public static String getHospitalPCPath(String path) {
        return ConfigUtil.getString("yy.pc.url") + path;
    }

    /**
     * 银川互联网医院PC端前端域名
     *
     * @param path
     *
     * @return
     *
     * @Description
     * @History 2017年7月18日 by wangchuan
     * @since
     */
    public static String getYinChuanHospitalPCPath(String path) {
        return ConfigUtil.getString("yy.pc.url.yinchuan") + path;
    }

    /**
     * 患者病例图片
     * ImageUrlUtil.getCaseImgDomain()
     *
     * @param path
     *
     * @return
     *
     * @Author YongYang
     * @Date 2017年6月19日
     * @since 1.0.0
     */
    public static String getCaseImgDomain(String path) {
        return ConfigUtil.getString("case.img.domain") + path;
    }
}
