package com.drstrong.health.cure.plus;

import cn.hutool.core.collection.CollUtil;
import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.dto.survey.BatchSurveySendDTO;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.vo.doctor.DoctorHospitalNumberSourceVO;
import com.drstrong.health.common.vo.doctor.DoctorSurveyVO;
import com.drstrong.health.cure.feign.DoctorFeign;
import com.drstrong.health.cure.feign.FileFeign;
import com.drstrong.health.message.mq.request.NoticePushMqRequest;
import com.drstrong.health.user.api.DoctorFacade;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;

@Service
@Slf4j
public class FileFeignPlus {


    @Resource
    private FileFeign fileFeign;

    /**
     * 上传图片
     * @param groupId
     * @param type
     * @param multipartFiles
     * @return
     */
    public List<String> uploadWithFiles(String groupId, Integer type, MultipartFile[] multipartFiles) {
        try {
            log.info("远程调用file服务 uploadWithFiles-groupId：{},type:{}", groupId,type);
            CommonResponse<List<String>> result = fileFeign.uploadWithFiles(groupId, type, multipartFiles);
            log.info("远程调用file服务 uploadWithFiles-result:{}", JSON.toJSONString(result));
            if (Objects.nonNull(result) && result.isSuccess()) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("远程调用file服务 uploadWithFiles-groupId:{}, type:{}", groupId,type, e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
        return null;
    }
}
