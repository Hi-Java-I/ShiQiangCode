package com.drstrong.health.third.party.middle.feign.plus;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONUtil;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.third.party.middle.feign.TutorFeignApi;
import com.drstrong.health.third.party.model.middle.AddStudentWithDoctorRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * @author liuqiuyi
 * @date 2025/5/8 16:16
 */
@Slf4j
@Component
public class TutorFeignApiPlus {
    @Resource
    TutorFeignApi tutorFeignApi;

    /**
     * 通过健康医生添加学生
     *
     * @author liuqiuyi
     * @date 2025/5/8 16:23
     */
    public void addStudentWithDoctor(AddStudentWithDoctorRequest addStudentWithDoctorRequest) {
        log.info("invoke tutor.addStudentWithDoctor() param:{}", JSONUtil.toJsonStr(addStudentWithDoctorRequest));
        try {
            Result<Void> voidResult = tutorFeignApi.addStudentWithDoctor(addStudentWithDoctorRequest);
            if (ObjectUtil.isNull(voidResult) || !voidResult.isSuccess()) {
                log.error("invoke tutor.addStudentWithDoctor() 返回失败,返回值为:{}", JSONUtil.toJsonStr(voidResult));
                throw new BusinessException("同步医生信息至中台失败");
            }
        } catch (Exception e) {
            log.error("invoke tutor.addStudentWithDoctor() an error occurred!", e);
            throw e;
        }
    }
}
