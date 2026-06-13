package com.drstrong.health.user.api;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.vo.user.ActivityItemBusinessVO;
import com.drstrong.health.user.constants.ServiceConstant;
import com.drstrong.health.user.dto.request.activity.ActivityProjectPatientBatchQueryRequest;
import com.drstrong.health.user.dto.request.activity.ActivityProjectPatientGroupQueryRequest;
import com.drstrong.health.user.vo.DiagnosisGroupVO;
import com.drstrong.health.user.vo.activity.ActivityProjectPatientGroupDetailVO;
import com.drstrong.health.user.vo.activity.ActivityProjectPatientGroupSimpleVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * @ClassName ActivityProjectOrgGroupFacade
 * @Description
 * @Author xuchenkang
 * @Date 2025/3/14 18:37
 */
@FeignClient(name = ServiceConstant.SERVICE_NAME, path = "/activity/patient/group")
@Api(tags = "活动项目患者入组API")
public interface ActivityProjectPatientGroupFacade {

    @PostMapping("/getPatientGroupPost")
    @ApiOperation(value = "查询入组通用接口", httpMethod = "POST")
    Result<List<ActivityProjectPatientGroupSimpleVO>> getPatientGroupPost(@RequestBody ActivityProjectPatientGroupQueryRequest queryDTO);

    @PostMapping("/savePatientGroup")
    @ApiOperation(value = "保存入组", httpMethod = "POST")
    Result<Long> savePatientGroup(@RequestBody ActivityProjectPatientGroupSimpleVO saveSimple);

    @GetMapping("/queryPatientGroup")
    @ApiOperation(value = "根据id查入组信息", httpMethod = "GET")
    Result<ActivityProjectPatientGroupSimpleVO> getPatienGroupById(@RequestParam("id") Long id);

    @PostMapping("/batch/getPatientGroupPost")
    @ApiOperation(value = "批量查询入组通用接口", httpMethod = "POST")
    Result<List<ActivityProjectPatientGroupSimpleVO>> getPatientGroupBatchPost(@RequestBody ActivityProjectPatientBatchQueryRequest queryDTO);

    @GetMapping("/getBusinessByPatientGroupId")
    @ApiOperation(value = "根据入组id，查询配置的sku信息", httpMethod = "GET")
    Result<ActivityItemBusinessVO> getBusinessByPatientGroupId(@RequestParam("id") Long id);

    @GetMapping("/getJoinPatientGroupValue")
    @ApiOperation(value = "根据入组id，医生、患者获取符合的诊断、商品、名称", httpMethod = "GET")
    Result<ActivityProjectPatientGroupDetailVO> getJoinPatientGroupValue(@RequestParam("id") Long id, @RequestParam("ucDoctorId") Long ucDoctorId, @RequestParam("ucPatientId") Long ucPatientId);

    @GetMapping("/getDiagnosisGroup")
    @ApiOperation(value = "获取诊断组信息", httpMethod = "GET")
    Result<List<DiagnosisGroupVO>> getDiagnosisGroup(@RequestParam("projectCode") String projectCode);

    @PostMapping("/initBusinessJoinTime")
    @ApiOperation(value = "初始化 业务结算统计入组时间 字段", httpMethod = "POST")
    Result<List<DiagnosisGroupVO>> initBusinessJoinTime(@RequestParam("permission") String permission,
                                                        @RequestParam(value = "updateFlag", required = false, defaultValue = "0") Integer updateFlag);
}
