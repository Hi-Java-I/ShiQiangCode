package com.drstrong.health.third.party.digitalmarketing.feign.plus;

import cn.hutool.core.util.ObjectUtil;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.third.party.digitalmarketing.feign.IUserFeign;
import com.drstrong.health.third.party.model.digitalmarketing.healthtask.request.ReviewUserStatusRequest;
import com.drstrong.health.user.api.ActivityProjectManageFacade;
import com.drstrong.health.user.api.DoctorFacade;
import com.drstrong.health.user.vo.activity.DigitalMarketingProjectDetailVO;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;

/**
 * @Author Zan
 * @Create 2025/3/27 17:42
 * @ClassName: UserFeignPlus
 * @Description : 远程调用User服务FeignPlus封装类
 */
@Component
@Slf4j
public class UserFeignPlus {

    @Resource
    private DoctorFacade doctorFacade;

    @Resource
    private IUserFeign userFeign;

    @Resource
    private ActivityProjectManageFacade activityProjectManageFacade;

    public DoctorVO queryDoctorInfoByPhone(String phone) {
        log.info("根据手机号查询医生信息, phone:{}", phone);
        try {
            Result<DoctorVO> result = doctorFacade.queryDoctorInfoByPhone(phone);
            log.info("根据手机号查询医生信息，result:{}", result);
            if (ObjectUtil.isNull(result) || !result.isSuccess() || ObjectUtil.isNull(result.getData())) {
                return null;
            }
            return result.getData();
        } catch (Exception e) {
            log.error("根据手机号查询医生信息报错，e:", e);
            return null;
        }
    }

    public void reviewUserStatus(String apiKey, List<ReviewUserStatusRequest> reviewUserStatusRequestList) {
        log.info("三方调用健康用户审核接口，入参 apiKey:{}, reviewUserStatusRequestList:{}", apiKey, reviewUserStatusRequestList);
        try {
            userFeign.reviewUserStatus(apiKey, reviewUserStatusRequestList);
        } catch (Exception e) {
            log.error("三方调用健康用户审核接口报错，e:", e);
        }
    }

    public DigitalMarketingProjectDetailVO getActivityProjectDetailForDigital(Long project) {
        log.info("查询数字营销项目详情, project:{}", project);
        try {
            Result<DigitalMarketingProjectDetailVO> result = activityProjectManageFacade.getActivityProjectDetailForDigital(project);
            log.info("查询数字营销项目详情，result:{}", result);
            if (ObjectUtil.isNull(result) || !result.isSuccess() || ObjectUtil.isNull(result.getData())) {
                return null;
            }
            return result.getData();
        } catch (Exception e) {
            log.error("查询数字营销项目详情报错，e:", e);
            return null;
        }
    }

    public DoctorVO selectByUcUserId(Long ucUserId) {
        log.info("根据医生用户中心ID查询医生信息, ucUserId:{}", ucUserId);
        try {
            Result<DoctorVO> result = doctorFacade.selectByUcUserId(ucUserId);
            log.info("根据医生用户中心ID查询医生信息，result:{}", result);
            if (ObjectUtil.isNull(result) || !result.isSuccess() || ObjectUtil.isNull(result.getData())) {
                throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
            }
            return result.getData();
        } catch (Exception e) {
            log.error("根据医生用户中心ID查询医生信息报错，e:", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }
}
