package com.drstrong.health.assistant.controller;

import com.drstrong.health.assistant.entity.DaDoctorAssistant;
import com.drstrong.health.assistant.enums.SwitchShiftTypeEnum;
import com.drstrong.health.assistant.model.response.AutoChangeStatusVO;
import com.drstrong.health.assistant.model.response.DoctorAssistantShiftStatusDetailVO;
import com.drstrong.health.assistant.service.IDaDoctorAssistantService;
import com.drstrong.health.assistant.service.IDaShiftStatusLogService;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.utils.UserUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

@RestController
@RequestMapping("/doctor-assistant")
@Api(tags = "医生助手")
public class DaDoctorAssistantController {

    @Autowired
    private IDaDoctorAssistantService daDoctorAssistantService;

    @Resource
    private IDaShiftStatusLogService daShiftStatusLogService;

    @PostMapping("/update-shift-status")
    @ApiOperation(value = "更新坐班状态")
    public Result<Void> updateShiftStatus(@RequestParam("shiftStatus") Integer shiftStatus, @RequestParam(name = "switchReason", required = false) String switchReason) {
        daDoctorAssistantService.switchShiftStatus(UserUtil.getUserId(), shiftStatus, switchReason, SwitchShiftTypeEnum.MANUAL_SWITCH_WORK_SHIFT.getValue());
        return Result.success();
    }

    @PostMapping("/update-shift-status-back")
    @ApiOperation(value = "更新坐班状态")
    public Result<Void> updateShiftStatus(@RequestParam("shiftStatus") Integer shiftStatus,@RequestParam("userId") Long userId, @RequestParam(name = "switchReason", required = false) String switchReason) {
        daDoctorAssistantService.switchShiftStatus(userId, shiftStatus, switchReason, SwitchShiftTypeEnum.MANUAL_SWITCH_WORK_SHIFT.getValue());
        return Result.success();
    }


    @GetMapping("/queryAllUser")
    @ApiOperation(value = "查询坐班中，休息中的医助")
    public Result<List<DaDoctorAssistant>> queryStaff() {
        List<DaDoctorAssistant> relist = daDoctorAssistantService.queryAllUser(UserUtil.getUserId());
        return Result.success(relist);
    }

    @GetMapping("/queryTransferUserList")
    @ApiOperation(value = "查询转交对象列表")
    public Result<List<DaDoctorAssistant>> queryTransferUserList() {
        List<DaDoctorAssistant> list = daDoctorAssistantService.queryTransferUserList(UserUtil.getUserId());
        return Result.success(list);
    }

    @GetMapping("/queryDoctorAssistantListByAllocateTag")
    @ApiOperation(value = "根据分配标签获取医助列表")
    public Result<List<DaDoctorAssistant>> queryDoctorAssistantListByAllocateTag(@RequestParam("allocateTag") Integer allocateTag) {
        List<DaDoctorAssistant> list = daDoctorAssistantService.queryDoctorAssistantListByAllocateTag(allocateTag);
        return Result.success(list);
    }

    @GetMapping("/queryIsPopUp")
    @ApiOperation(value = "根据场景获取是否需要弹框")
    public Result<Boolean> queryIsPopUp(@RequestParam("sceneType") Integer sceneType) {
        return Result.success(daDoctorAssistantService.queryIsPopUp(sceneType));
    }

    @GetMapping("/queryShiftDetail")
    @ApiOperation(value = "查询坐班详情和相关的一些配置（自动拒收数，自动休息）")
    public Result<DoctorAssistantShiftStatusDetailVO> queryShiftDetail() {
        return Result.success(daDoctorAssistantService.queryShiftDetail());
    }

    @PostMapping(value = "/autoUpdateShiftStatus")
    @ApiOperation(value = "自动更新坐班坐班状态")
    public Result<AutoChangeStatusVO> autoUpdateShiftStatus(@RequestParam("shiftStatus") Integer shiftStatus, @RequestParam(name = "switchReason", required = false) String switchReason) {
        return Result.success(daDoctorAssistantService.autoUpdateShiftStatus(shiftStatus, switchReason));
    }

    @GetMapping(value = "/getScheduledRestCount")
    @ApiOperation(value = "查询当前健管今天切换坐班状态休息次数")
    public Result<Integer> getScheduledRestCount() {
        return Result.success(daShiftStatusLogService.getScheduledRestCount(UserUtil.getUserId()));
    }

}
