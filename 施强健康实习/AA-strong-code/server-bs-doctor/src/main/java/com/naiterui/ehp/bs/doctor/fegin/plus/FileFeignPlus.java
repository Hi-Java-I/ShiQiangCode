package com.naiterui.ehp.bs.doctor.fegin.plus;

import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.CommonResponse;
import com.google.common.collect.Lists;
import com.naiterui.ehp.bs.doctor.fegin.FileFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.util.List;
import java.util.Optional;

@Component
@Slf4j
public class FileFeignPlus {

    @Resource
    private FileFeignClient fileFeignClient;

    public List<String> uploadWithFilesCommon(String businessId, Integer type, MultipartFile[] multipartFiles) {
        log.info("开始上传文件 医生businessId:{},type:{}", businessId, type);
        try {
            CommonResponse<List<String>> listCommonResponse = fileFeignClient.uploadWithFilesCommonForFeign(businessId, type, multipartFiles);
            log.info("上传文件结束 结果返回:{}", JSONObject.toJSONString(listCommonResponse));
            return Optional.ofNullable(listCommonResponse).map(CommonResponse::getData).orElse(Lists.newArrayList());
        } catch (Exception e) {
            log.error("上传文件异常 医生businessId:{},type:{}", businessId, type, e);
            throw new BusinessException("上传文件失败!");
        }
    }
}
