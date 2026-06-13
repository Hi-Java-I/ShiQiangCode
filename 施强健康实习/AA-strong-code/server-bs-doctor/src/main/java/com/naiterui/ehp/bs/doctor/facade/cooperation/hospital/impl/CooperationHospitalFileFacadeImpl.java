package com.naiterui.ehp.bs.doctor.facade.cooperation.hospital.impl;

import cn.hutool.core.text.CharSequenceUtil;
import cn.strong.storage.client.StorageClient;
import com.drstrong.health.common.exception.BusinessException;
import com.naiterui.ehp.bs.doctor.facade.cooperation.hospital.CooperationHospitalFileFacade;
import com.naiterui.ehp.bs.doctor.utils.PdfUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.Objects;

/**
 * @author zhangwenshe
 * 合作医院文件
 */
@Slf4j
@Component
public class CooperationHospitalFileFacadeImpl implements CooperationHospitalFileFacade {

    private static final String COOPERATION_HOSPITAL_PDF = "cooperationHospital/pdf/%s.pdf";

    @Resource
    private StorageClient storageClient;

    @Value("${cooperation.hospital.informed.consent.template:}")
    private String html;

    @Value("${cooperation.hospital.manual:}")
    private String manualPath;

    @Value("${file.url}")
    private String filePrefix;

    /**
     * 返回无域名
     */
    @Override
    public String uploadPdfFileByHtml(String html, Long hospitalId) {
        //html字符串转为流
        InputStream inputStream = PdfUtil.getStringStream(html);
        if (Objects.isNull(inputStream)) {
            return null;
        }

        //转为pdf
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        try {
            PdfUtil.convertToPdf(inputStream, byteArrayOutputStream);
        } catch (Exception e) {
            throw new BusinessException("html转pdf失败");
        }
        if (byteArrayOutputStream.size() == 0) {
            return null;
        }

        //上传文件
        String filePath = String.format(COOPERATION_HOSPITAL_PDF, hospitalId);
        storageClient.upload(filePath, byteArrayOutputStream.toByteArray());
        return filePath;
    }

    @Override
    public String uploadPdfFileByDefaultHtml(Long hospitalId, String hospitalName) {
        if (CharSequenceUtil.isBlank(html)) {
            return null;
        }
        String format = String.format(html, hospitalName, hospitalName);
        return this.uploadPdfFileByHtml(format, hospitalId);
    }

    @Override
    public String getAllPath(String path) {
        return filePrefix + "/" + path;
    }

    @Override
    public String getOfficialAccountDocking() {
        return manualPath;
    }

}
