package com.drstrong.health.user.controller;

import cn.hutool.core.bean.BeanUtil;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.user.api.DaDoctorAssistantFacade;
import com.drstrong.health.user.service.doctorassistant.IDaDoctorAssistantService;
import com.drstrong.health.user.service.doctorassistant.IDaDoctorAssistantTypeService;
import com.drstrong.health.user.vo.doctorassistant.DaDoctorAssistantVO;
import io.swagger.annotations.Api;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/doctor-assistant")
@Api(tags = "医生助手")
public class DaDoctorAssistantController implements DaDoctorAssistantFacade {

    @Autowired
    private IDaDoctorAssistantService daDoctorAssistantService;

    @Autowired
    private IDaDoctorAssistantTypeService daDoctorAssistantTypeService;

    @Override
    public Result<Void> updateAccountStatus(@RequestParam("ucUserId") Long ucUserId, @RequestParam("accountStatus") Integer accountStatus, @RequestParam("workOrderType") Integer workOrderType) {
        daDoctorAssistantService.updateAccountStatus(ucUserId, accountStatus,workOrderType);
        return Result.success();
    }

    @Override
    public Result<DaDoctorAssistantVO> selectByErpId(@RequestParam("erpId") String erpId) {
        return Result.success(BeanUtil.toBean(daDoctorAssistantService.selectByErpId(erpId), DaDoctorAssistantVO.class));
    }

    @Override
    public Result<List<DaDoctorAssistantVO>> selectByErpIdList(@RequestParam("erpIdList") List<String> erpIdList) {
        return Result.success(daDoctorAssistantService.selectByErpIdList(erpIdList));
    }

    @Override
    public Result<List<DaDoctorAssistantVO>> batchSelectByErpIdList(@RequestBody List<String> erpIdList) {
        return Result.success(daDoctorAssistantService.selectByErpIdList(erpIdList));
    }

    @Override
    public Result<DaDoctorAssistantVO> selectDaUserInfo() {
        return Result.success(daDoctorAssistantService.selectDoctorAssistantByUcUserId(UserUtil.getUserId()));
    }

    @Override
    public Result<Integer> selectShiftStatusByUcUSerId(@RequestParam("ucUserId") Long ucUserId) {
        return Result.success(daDoctorAssistantService.selectShiftStatusByUcUSerId(ucUserId));
    }

    @Override
    public Result<Integer> updateShiftStatus(@RequestParam("ucUserId") Long ucUserId, @RequestParam("shiftStatus") Integer shiftStatus) {
        return Result.success(daDoctorAssistantService.updateShiftStatus(ucUserId, shiftStatus));
    }

    @Override
    public Result<List<Long>> selectUcUserIdByShiftStatus(@RequestParam("shiftStatus") Integer shiftStatus) {
        return Result.success(daDoctorAssistantService.selectUcUserIdByShiftStatus(shiftStatus));
    }

    @Override
    public Result<List<Long>> selectUcUserIdByAccountStatus(@RequestParam("accountStatus") Integer accountStatus) {
        return Result.success(daDoctorAssistantService.selectUcUserIdByAccountStatus(accountStatus));
    }

    @Override
    public Result<List<DaDoctorAssistantVO>> selectAllUser(@RequestParam("ucUserId") Long ucUserId) {
        return Result.success(daDoctorAssistantService.selectAllUser(ucUserId));
    }

    @Override
    public Result<DaDoctorAssistantVO> selectByUcUserId(@RequestParam("ucUserId") Long ucUserId) {
        return Result.success(BeanUtil.toBean(daDoctorAssistantService.selectByUcUserId(ucUserId), DaDoctorAssistantVO.class));
    }

    @Override
    public Result<List<DaDoctorAssistantVO>> selectByUcUserIds(List<Long> ucUserIds) {
        return Result.success(BeanUtil.copyToList(daDoctorAssistantService.selectByUcUserIds(ucUserIds), DaDoctorAssistantVO.class));
    }

    @Override
    public Result<DaDoctorAssistantVO> selectByUcUserIdAndAccountStatus(@RequestParam("ucUserId") Long ucUserId, @RequestParam("accountStatus") Integer accountStatus) {
        return Result.success(daDoctorAssistantService.selectByUcUserIdAndAccountStatus(ucUserId, accountStatus));
    }

    @Override
    public Result<List<DaDoctorAssistantVO>> selectByUcUserIdList(@RequestParam("ucUserIdList") List<Long> ucUserIdList) {
        return Result.success(daDoctorAssistantService.selectByUcUserIdList(ucUserIdList));
    }

    @Override
    public Result<List<Long>> selectAllocatableAssistantIdList(@RequestParam("shiftStatus") Integer shiftStatus) {
        return Result.success(daDoctorAssistantService.selectAllocatableAssistantIdList(shiftStatus));
    }

    @Override
    public Result<List<DaDoctorAssistantVO>> selectAssistantIdByAccountStatus(@RequestParam("accountStatus") Integer accountStatus) {
        return Result.success(daDoctorAssistantService.selectAssistantIdByAccountStatus(accountStatus));
    }

    @Override
    public Result<List<DaDoctorAssistantVO>> selectAssistantByUserIdList(@RequestParam("ucUserIdList")List<Long> ucUserIdList) {
        return Result.success(daDoctorAssistantService.selectAssistantByUserIdList(ucUserIdList));
    }

    @Override
    public Result<List<DaDoctorAssistantVO>> selectAllUserByWorkOrderType(@RequestParam("ucUserId") Long ucUserId, @RequestParam("workOrderType") Integer workOrderType) {
        return Result.success(daDoctorAssistantService.selectAllUserByWorkOrderType(ucUserId, workOrderType));
    }

    @Override
    public Result<DaDoctorAssistantVO> selectByUcUserIdAndNotDel(@RequestParam("ucUserId") Long ucUserId) {
        return Result.success(daDoctorAssistantService.selectByUcUserIdAndNotDel(ucUserId));
    }

    @Override
    public Result<List<DaDoctorAssistantVO>> selectAllNotDel() {
       return Result.success(daDoctorAssistantService.selectAllNotDel());
    }

    @Override
    public Result<Set<Long>> selectDaDoctorAssistantUcId(Integer type) {
        return Result.success(daDoctorAssistantTypeService.selectDaDoctorAssistantUcId(type));
    }

    @Override
    public Result<List<DaDoctorAssistantVO>> selectByShiftStatusAndType(Integer shiftStatus, Integer type) {
        return Result.success(daDoctorAssistantService.selectByShiftStatusAndType(shiftStatus, type));
    }

    @Override
    public Result<List<DaDoctorAssistantVO>> selectByShiftStatus(Integer shiftStatus) {
        return Result.success(daDoctorAssistantService.selectByShiftStatus(shiftStatus));
    }

    @Override
    public Result<List<DaDoctorAssistantVO>> selectByDepIds(List<Long> depIds) {
        return Result.success(daDoctorAssistantService.selectByDepIds(depIds));
    }

}
