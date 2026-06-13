package com.drstrong.health.user.api;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.constants.ServiceConstant;
import com.drstrong.health.user.vo.doctorassistant.DaDoctorAssistantVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Set;

@FeignClient(name = ServiceConstant.SERVICE_NAME, path = "/doctor-assistant")
@Api(tags = "医生助手")
public interface DaDoctorAssistantFacade {
    @PostMapping("/update-account-status")
    @ApiOperation(value = "更新账号状态")
    Result<Void> updateAccountStatus(@RequestParam("ucUserId") Long ucUserId, @RequestParam("accountStatus") Integer accountStatus, @RequestParam("workOrderType") Integer workOrderType);

    @PostMapping("/select-by-erp-id")
    @ApiOperation(value = "根据erpId获取医生助手")
    Result<DaDoctorAssistantVO> selectByErpId(@RequestParam("erpId") String erpId);

    @Deprecated
    @PostMapping("/select-by-erp-id-list")
    @ApiOperation(value = "根据erpId集合批量获取医生助手,已废弃,使用 DaDoctorAssistantFacade.batchSelectByErpIdList 方法")
    Result<List<DaDoctorAssistantVO>> selectByErpIdList(@RequestParam("erpIdList") List<String> erpIdList);

    @PostMapping("/batch-select-by-erp-id-list")
    @ApiOperation(value = "根据erpId集合批量获取医生助手-最新接口,使用 json 传参")
    Result<List<DaDoctorAssistantVO>> batchSelectByErpIdList(@RequestBody List<String> erpIdList);

    @GetMapping("/select-da-user-info")
    @ApiOperation(value = "根据token获取医生助手")
    Result<DaDoctorAssistantVO> selectDaUserInfo();

    @GetMapping("/select-shift-status-by-ucUserId")
    @ApiOperation(value = "根据ucUserId获取坐班状态")
    Result<Integer> selectShiftStatusByUcUSerId(@RequestParam("ucUserId") Long ucUserId);

    @PostMapping("/update-shift-status")
    @ApiOperation(value = "更新账号坐班状态")
    Result<Integer> updateShiftStatus(@RequestParam("ucUserId") Long ucUserId, @RequestParam("shiftStatus") Integer shiftStatus);

    @GetMapping("/select-ucUserId-by-shift-status")
    @ApiOperation(value = "根据坐班状态获取ucUserId")
    Result<List<Long>> selectUcUserIdByShiftStatus(@RequestParam("shiftStatus") Integer shiftStatus);

    @GetMapping("/select-ucUserId-by-account-status")
    @ApiOperation(value = "根据坐班状态获取ucUserId")
    Result<List<Long>> selectUcUserIdByAccountStatus(@RequestParam("accountStatus") Integer accountStatus);

    @GetMapping("/select-all-user")
    @ApiOperation(value = "获取非禁用医生助手")
    Result<List<DaDoctorAssistantVO>> selectAllUser(@RequestParam("ucUserId") Long ucUserId);

    @PostMapping("/select-by-ucUserId")
    @ApiOperation(value = "根据ucUserId获取医生助手")
    Result<DaDoctorAssistantVO> selectByUcUserId(@RequestParam("ucUserId") Long ucUserId);

    @PostMapping("/select-by-ucUserIds")
    @ApiOperation(value = "根据ucUserId获取医生助手")
    Result<List<DaDoctorAssistantVO>> selectByUcUserIds(@RequestParam("ucUserId") List<Long> ucUserIds);

    @PostMapping("/select-by-ucUserId-and-accountStatus")
    @ApiOperation(value = "根据ucUserId获取医生助手")
    Result<DaDoctorAssistantVO> selectByUcUserIdAndAccountStatus(@RequestParam("ucUserId") Long ucUserId, @RequestParam("accountStatus") Integer accountStatus);

    @PostMapping("/select-by-ucUserId-list")
    @ApiOperation(value = "根据ucUserId查询医助信息和工单类型")
    Result<List<DaDoctorAssistantVO>> selectByUcUserIdList(@RequestParam("ucUserIdList") List<Long> ucUserIdList);

    @PostMapping("/select-allocatable-assistantId-list")
    @ApiOperation(value = "查询坐班中的医助和测试医助")
    Result<List<Long>> selectAllocatableAssistantIdList(@RequestParam("shiftStatus") Integer shiftStatus);

    @PostMapping("/select-assistantId-by-accountStatus")
    @ApiOperation(value = "查询坐班中的医助和测试医助")
    Result<List<DaDoctorAssistantVO>> selectAssistantIdByAccountStatus(@RequestParam("accountStatus") Integer accountStatus);

    @PostMapping("/select-assistant-by-ucUserId-list")
    @ApiOperation(value = "根据销售id查询销售医助信息")
    Result<List<DaDoctorAssistantVO>> selectAssistantByUserIdList(@RequestParam("ucUserIdList") List<Long> ucUserIdList);

    @PostMapping("/select-all-user-by-workOrderType")
    @ApiOperation(value = "查询工单类型相同的医助")
    Result<List<DaDoctorAssistantVO>> selectAllUserByWorkOrderType(@RequestParam("ucUserId") Long ucUserId, @RequestParam("workOrderType") Integer workOrderType);

    @PostMapping("/select-by-ucUserId-and-delFlag")
    @ApiOperation(value = "根据ucUserId获取医生助手")
    Result<DaDoctorAssistantVO> selectByUcUserIdAndNotDel(@RequestParam("ucUserId") Long ucUserId);

    @PostMapping("/select-all-not-del")
    @ApiOperation(value = "获取所有医生助手")
    Result<List<DaDoctorAssistantVO>> selectAllNotDel();

    @GetMapping("/select-da-doctor-assistant-uc-id")
    @ApiOperation(value = "通过医生助手池类型搜索ucID")
    Result<Set<Long> > selectDaDoctorAssistantUcId(@RequestParam("type") Integer type);

    @GetMapping("/select-by-shiftStatus-and-type")
    @ApiOperation(value = "根据坐班状态及医生助手类型查询医生助手列表")
    Result<List<DaDoctorAssistantVO>> selectByShiftStatusAndType(@RequestParam("shiftStatus") Integer shiftStatus, @RequestParam("type") Integer type);

    @GetMapping("/select-by-shiftStatus")
    @ApiOperation(value = "根据坐班状态及医生助手类型查询医生助手列表")
    Result<List<DaDoctorAssistantVO>> selectByShiftStatus(@RequestParam("shiftStatus") Integer shiftStatus);

    @PostMapping("/select-by-depIds")
    @ApiOperation(value = "根据部门id查询健管信息")
    Result<List<DaDoctorAssistantVO>> selectByDepIds(@RequestBody List<Long> depIds);

}
