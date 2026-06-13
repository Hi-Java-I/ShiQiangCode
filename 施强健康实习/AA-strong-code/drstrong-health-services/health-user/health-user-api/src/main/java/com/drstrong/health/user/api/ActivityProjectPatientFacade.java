package com.drstrong.health.user.api;

import com.drstrong.health.common.dto.ProjectPatientInfoDTO;
import com.drstrong.health.common.dto.activity.ActivityProjectPatientDTO;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.vo.activityGroup.ActivityProjectDoctorInfoVO;
import com.drstrong.health.user.constants.ServiceConstant;
import com.drstrong.health.user.dto.request.DoctorJoinRequest;
import com.drstrong.health.user.dto.request.activity.ActivityJoinRequest;
import com.drstrong.health.user.dto.response.DoctorJoinProjectInfoDTO;
import com.drstrong.health.user.dto.response.activity.ActivityJoinResponse;
import com.drstrong.health.user.vo.UserJoinProjectInfoVO;
import io.swagger.annotations.Api;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;

/**
 * @ClassName ActivityProjectPatientFacade
 * @Description
 * @Author xuchenkang
 * @Date 2025/3/18 14:42
 */
@FeignClient(name = ServiceConstant.SERVICE_NAME, path = "/activityProject")
@Api(tags = "患者活动组API")
public interface ActivityProjectPatientFacade {

    /**
     * 查询医生和患者关联项目信息
     *
     * @param activityJoinRequest
     * @return
     */
    @PostMapping("/joinProjectDoctorAndPatient")
    Result<List<ActivityJoinResponse>> joinProjectDoctorAndPatient(@RequestBody ActivityJoinRequest activityJoinRequest);

    @PostMapping("/PatientPoolAndShareCase")
    Result<ProjectPatientInfoDTO> PatientPoolAndShareCase(@RequestParam("ucDoctorId") Long ucDoctorId, @RequestParam("ucPatientId") Long ucpatientId);

    @PostMapping("/patientPoolInfo")
    Result<List<ProjectPatientInfoDTO>> patientPoolInfo(@RequestParam("ucDoctorId") Long ucDoctorId, @RequestParam("ucPatientId") Long ucPatientId,
                                                          @RequestParam("projectId") Long projectId, @RequestParam("bindStatus") Integer bindStatus);

    /**
     * 查询医生加入项目时间
     *
     * @param doctorJoinRequest
     * @return
     */
    @PostMapping("/doctor/projectInfo")
    Result<DoctorJoinProjectInfoDTO> queryDoctorJoinProjectInfo(@RequestBody DoctorJoinRequest doctorJoinRequest);

    /**
     * 绑定医生
     *
     * @param activityJoinRequest
     * @return
     */
    @PostMapping("/mindBodyBindDoctor")
    Result<Void> mindBodyBindDoctor(@RequestBody ActivityJoinRequest activityJoinRequest);

    /**
     * 查询加入项目的医生
     *
     * @param request
     * @return
     */
    @PostMapping("/doctorInfos")
    Result<ActivityProjectDoctorInfoVO> projectDoctorInfos(@RequestBody ActivityProjectPatientDTO request);

    @PostMapping("/getDoctorPatientProjectLabelInfo")
    Result<Map<Long, Map<Long, UserJoinProjectInfoVO>>> getDoctorPatientProjectLabelInfo(Map<Long, List<Long>> ucIdList);

    /**
     * 获取该医生所属的项目ID（进行中的项目）
     */
    @GetMapping("/getProjectIdByUcDoctorId")
    Result<List<Long>> getProjectIdByUcDoctorId(@RequestParam("ucDoctorId") Long ucDoctorId);
}
