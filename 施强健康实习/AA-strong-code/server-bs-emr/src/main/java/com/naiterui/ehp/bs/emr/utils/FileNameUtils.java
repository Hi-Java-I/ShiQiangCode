package com.naiterui.ehp.bs.emr.utils;

import cn.hutool.core.text.CharSequenceUtil;
import com.drstrong.health.common.utils.FileUtil;
import com.naiterui.ehp.bs.emr.entity.mongo.PatientDisease;
import com.naiterui.ehp.bs.emr.entity.mysql.PhrFile;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class FileNameUtils {
    public static String generateName(MultipartFile multipartFile) {
        if (multipartFile == null) {
            throw new IllegalArgumentException("multipartFile can not be null");
        }
        String originalFilename = multipartFile.getOriginalFilename();
        if (StringUtils.isEmpty(originalFilename)) {
            throw new IllegalArgumentException("invalid multipartFile");
        }
        String[] strArray = originalFilename.split("\\.");
        String suffix = strArray[strArray.length - 1];
        String uuidStr = UUID.randomUUID().toString().replace("-", "");
        return uuidStr + "." + suffix;
    }

    public static String getFileNameFormUrlStr(String urlStr) {
        if (StringUtils.isEmpty(urlStr)) {
            throw new IllegalArgumentException("urlStr can not be null or '' ");
        }
        String[] strArray = urlStr.split("/");
        return strArray[strArray.length - 1];
    }

    public static List<PatientDisease.FileVO> getUrlFileListByPhrFileList(List<PhrFile> phrFileList) {
        phrFileList = Optional.ofNullable(phrFileList).orElse(new ArrayList<>());
        List<PatientDisease.FileVO> fileVoList = new ArrayList<>();
        for (PhrFile phrFile : phrFileList) {
            PatientDisease.FileVO fileVO = new PatientDisease.FileVO();
            String remark = phrFile.getRemark();
            remark = CharSequenceUtil.isNotBlank(remark) ? remark : FileUtil.getDefaultName(phrFile.getFileUrl());
            fileVO.setFileName(remark);
            fileVO.setFilePath(phrFile.getFileUrl());
            fileVO.setBusinessId(phrFile.getId());
            fileVoList.add(fileVO);
        }
        return fileVoList;
    }

    public static List<PatientDisease.FileVO> getUrlFileListByUrlList(List<String> urlList) {
        urlList = Optional.ofNullable(urlList).orElse(new ArrayList<>());
        List<PatientDisease.FileVO> fileVoList = new ArrayList<>();
        for (String url : urlList) {
            PatientDisease.FileVO fileVO = new PatientDisease.FileVO();
            String remark = FileUtil.getDefaultName(url);
            fileVO.setFileName(remark);
            fileVO.setFilePath(url);
            fileVoList.add(fileVO);
        }
        return fileVoList;
    }

}
