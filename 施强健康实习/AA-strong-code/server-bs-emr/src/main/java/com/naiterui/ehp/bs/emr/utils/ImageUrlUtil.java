package com.naiterui.ehp.bs.emr.utils;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import com.naiterui.ehp.bp.utils.lang.ConfigUtil;
import com.naiterui.ehp.bs.emr.entity.mongo.PatientDisease;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class ImageUrlUtil {

    /**
     * 原诊疗记录图片和系统默认图片
     * ImageUrlUtil.genFilePath()
     * @Author lichaopi
     * @Date 2018年5月31日
     * @since 1.0.0
     * @param path
     * @return
     */
    public static String genFilePath(String path) {
        return ConfigUtil.getString("img.file.url") + path;
    }

    /**
     * 患者病例图片
     * ImageUrlUtil.getCaseImgDomain()
     * @Author YongYang
     * @Date 2017年6月19日
     * @since 1.0.0
     * @param path
     * @return
     */
    public static String getCaseImgDomain(String path) {
        return ConfigUtil.getString("case.img.domain") + path;
    }

    /**
     * 医生病历图片
     * ImageUrlUtil.getMedicalRecordImg()
     * @Author lichaopi
     * @Date 2018年5月31日
     * @since 1.0.0
     * @param path
     * @return
     */
    public static String getMedicalRecordImg(String path) {
        return ConfigUtil.getString("emr.img.url") + path;
    }

    /**
     * 去前缀
     */
    public static void replaceUrlRemovePrefix(List<PatientDisease.FileVO> picUrls, String filePrefix) {
        if (CollUtil.isNotEmpty(picUrls)) {
            for (PatientDisease.FileVO urlFile : picUrls) {
                String url = urlFile.getFilePath();
                if (url.contains(filePrefix)) {
                    // 包含前缀  去除
                    urlFile.setFilePath(url.replace(filePrefix, ""));
                } else {
                    // 否则不处理
                    urlFile.setFilePath(url);
                }
            }
        }
    }

    /**
     * 加前缀
     */
    public static void replaceUrlAddPrefix(List<PatientDisease.FileVO> fileVOList, String filePrefix) {
        if (CollUtil.isEmpty(fileVOList) || CharSequenceUtil.isBlank(filePrefix)) {
            return;
        }
        for (PatientDisease.FileVO fileVO : fileVOList) {
            String url = fileVO.getFilePath();
            if (!url.contains(filePrefix)) {
                // 不包含前缀  为相对路径时，加上前缀
                fileVO.setFilePath(filePrefix + url);
            }
        }
    }

    /**
     * 兼容线下病历路径
     */
    public static List<String> getResultImgUrls(List<PatientDisease.FileVO> imgUrlList, List<String> imgUrls) {
        List<String> imgFileUrls = Optional.ofNullable(imgUrlList)
                .map(x -> x.stream().map(PatientDisease.FileVO::getFilePath).collect(Collectors.toList()))
                .orElse(new ArrayList<>());
        return CollUtil.isNotEmpty(imgFileUrls) ? imgFileUrls : imgUrls;
    }
}
