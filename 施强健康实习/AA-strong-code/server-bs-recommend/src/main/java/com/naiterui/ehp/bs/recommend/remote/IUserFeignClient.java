package com.naiterui.ehp.bs.recommend.remote;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.dto.ProjectPatientInfoDTO;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.vo.bd.BdAccompanyExtInfoVO;
import com.drstrong.health.user.dto.request.activity.ActivityJoinRequest;
import com.drstrong.health.user.dto.response.activity.ActivityJoinResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * @Author Zan
 * @Create 2025/3/19 14:25
 * @ClassName: IUserFeignClient
 * @Description : user服务调用
 */
@FeignClient(name = ServiceNameConstants.HEALTH_USER)
public interface IUserFeignClient {

    @PostMapping("/activityProject/joinProjectDoctorAndPatient")
    Result<List<ActivityJoinResponse>> joinProjectDoctorAndPatient(@RequestBody ActivityJoinRequest activityJoinRequest);

    @PostMapping("/user/accompany/syncRemarkFromRecom")
    Result<Void> syncRemarkFromRecom(@RequestBody List<BdAccompanyExtInfoVO> bdAccompanyExtInfoVOList);

    @PostMapping("/activityProject/PatientPoolAndShareCase")
     Result<ProjectPatientInfoDTO> PatientPoolAndShareCase(@RequestParam("ucDoctorId") Long ucDoctorId, @RequestParam("ucPatientId") Long ucpatientId);
}
