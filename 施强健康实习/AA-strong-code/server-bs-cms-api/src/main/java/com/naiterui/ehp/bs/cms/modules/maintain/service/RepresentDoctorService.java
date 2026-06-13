package com.naiterui.ehp.bs.cms.modules.maintain.service;

import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

/**
 * @Auther: lw
 * @Date: 2020/5/19
 * @Description:
 */
public interface RepresentDoctorService {
    /**
     * 上传医药代表和医生的关系
     * @param file
     */
    void saveRepresentDoctor(MultipartFile file) throws IOException, BusinessException;
}
