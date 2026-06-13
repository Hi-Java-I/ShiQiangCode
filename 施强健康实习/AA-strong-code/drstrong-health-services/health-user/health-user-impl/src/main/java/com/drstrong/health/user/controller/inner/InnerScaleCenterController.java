package com.drstrong.health.user.controller.inner;

import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.vo.scaleCenter.*;
import com.drstrong.health.user.api.ScaleCenterFacade;
import com.drstrong.health.user.dto.UpdateScaleResultProfileDTO;
import com.drstrong.health.user.dto.request.scale.ScaleCenterBaseParam;
import com.drstrong.health.user.dto.request.scale.ScaleCenterResultPageRequest;
import com.drstrong.health.user.enums.ScaleCenterStatusEnum;
import com.drstrong.health.user.service.scale.center.IScaleCenterBaseService;
import com.drstrong.health.user.service.scale.center.IScaleCenterService;
import com.drstrong.health.user.vo.scale.*;
import io.swagger.annotations.Api;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * @Author Zan
 * @Create 2025/9/28 11:31
 * @ClassName: InnerScaleCenterController
 * @Description : 量表中心内部Controller
 */
@RestController
@RequestMapping("/inner/scale-center")
@Api("量表中心Controller")
public class InnerScaleCenterController implements ScaleCenterFacade {

    @Resource
    private IScaleCenterBaseService scaleCenterBaseService;

    @Resource
    private IScaleCenterService scaleCenterService;

    @Override
    public Result<List<ScaleSimpleVO>> searchScaleCenterBySearchKey(Integer roleId, String searchKey) {
        return Result.success(scaleCenterBaseService.searchScaleCenterBySearchKey(roleId, searchKey));
    }

    @Override
    public Result<List<ScaleSimpleVO>> searchScaleCenterByDepartmentId(Long departmentId) {
        return Result.success(scaleCenterBaseService.searchScaleCenterByDepartmentId(departmentId));
    }

    @Override
    public Result<Map<Long, List<Long>>> queryDepartmentIdByScaleCenterIds(List<Long> scaleCenterIdList) {
        return Result.success(scaleCenterBaseService.queryDepartmentIdByScaleCenterIds(scaleCenterIdList));
    }

    @Override
    public Result<List<ScaleSimpleVO>> queryScaleSimpleListByIds(List<Long> scaleCenterIdList) {
        return Result.success(scaleCenterBaseService.queryScaleSimpleListByIds(scaleCenterIdList, ScaleCenterStatusEnum.ENABLE.getValue()));
    }

    @Override
    public Result<List<ScaleSimpleVO>> queryScaleCenterSendListByUserTypeAndUcUserId(Integer appType, Long ucUserId) {
        return Result.success(scaleCenterBaseService.queryScaleCenterSendListByUserTypeAndUcUserId(appType, ucUserId));
    }

    @Override
    public Result<ScaleSimpleVO> queryScaleSimpleByScaleTypeAndScaleId(Integer scaleType, Long scaleId) {
        return Result.success(scaleCenterBaseService.queryScaleSimpleByScaleTypeAndScaleId(scaleType, scaleId));
    }

    @Override
    public Result<List<ScaleCenterSendVO>> queryLastScaleCenterSendListByScaleCenterIdAndDoctorAndPatientRelation(ScaleCenterBaseParam scaleCenterBaseParam) {
        return Result.success(scaleCenterBaseService.queryLastScaleCenterSendListByScaleCenterIdAndDoctorAndPatientRelation(scaleCenterBaseParam));
    }

    @Override
    public Result<ScaleCenterSendRecordVO> pushScaleCenter(ScaleCenterSendVO scaleCenterSendVO) {
        return Result.success(scaleCenterBaseService.pushScaleCenter(scaleCenterSendVO));
    }

    @Override
    public Result<ScaleCenterSendRecordVO> queryScaleCenterSendById(Long id) {
        return Result.success(scaleCenterBaseService.queryScaleCenterSendById(id));
    }

    @Override
    public Result<List<ScaleCenterResultVO>> queryScaleCenterResultByResultIds(List<Long> idList) {
        return Result.success(scaleCenterBaseService.queryScaleCenterResultByResultIds(idList));
    }

    @Override
    public Result<List<ScaleCenterResultVO>> queryScaleCenterResultByNameAndFirstPinyin(String keyStr) {
        return Result.success(scaleCenterBaseService.queryScaleCenterResultByNameAndFirstPinyin(keyStr));
    }

    @Override
    public Result<List<ScaleSimpleVO>> queryScaleCenterByScaleTypeAndScaleIdList(ScaleCenterBaseParam scaleCenterBaseParam) {
        return Result.success(scaleCenterBaseService.queryScaleCenterByScaleTypeAndScaleIdList(scaleCenterBaseParam));
    }

    @Override
    public Result<PageResult<ScaleCenterResultVO>> queryScaleCenterResultPageByUcPatientIdAndUcDoctorId(ScaleCenterResultPageRequest scaleCenterResultPageRequest) {
        return Result.success(scaleCenterBaseService.queryScaleCenterResultPageByUcPatientIdAndUcDoctorId(scaleCenterResultPageRequest));
    }

    @Override
    public Result<Void> updateScaleCenterResultProfileInfo(UpdateScaleResultProfileDTO updateScaleResultProfileDTO) {
        scaleCenterBaseService.updateScaleCenterResultProfileInfo(updateScaleResultProfileDTO);
        return Result.success();
    }

    @Override
    public Result<Void> importScaleCenterTemplateExcel(List<ImportScaleCenterTemplateVO> importScaleCenterTemplateVOList) {
        scaleCenterBaseService.importScaleCenterTemplateExcel(importScaleCenterTemplateVOList);
        return Result.success();
    }

    @Override
    public Result<Void> importScaleCenterExcel(List<ImportScaleCenterVO> importScaleCenterVOList) {
        scaleCenterBaseService.importScaleCenterExcel(importScaleCenterVOList);
        return Result.success();
    }

    @Override
    public Result<Void> importScaleCenterCategoryExcel(List<ImportScaleCenterCategoryVO> importScaleCenterCategoryVOList) {
        scaleCenterBaseService.importScaleCenterCategoryExcel(importScaleCenterCategoryVOList);
        return Result.success();
    }

    @Override
    public Result<Void> importScaleCenterDepartmentExcel(List<ImportScaleCenterDepartmentVO> importScaleCenterDepartmentVOList) {
        scaleCenterBaseService.importScaleCenterDepartmentExcel(importScaleCenterDepartmentVOList);
        return Result.success();
    }

    @Override
    public Result<Void> importScaleCenterPushDrugExcel(List<ImportScaleCenterPushDrugVO> importScaleCenterPushDrugVOList) {
        scaleCenterBaseService.importScaleCenterPushDrugExcel(importScaleCenterPushDrugVOList);
        return Result.success();
    }

    @Override
    public Result<Void> importScaleCenterDrugSettingExcel(List<ImportScaleCenterDrugSettingVO> importScaleCenterDrugSettingVOList) {
        scaleCenterBaseService.importScaleCenterDrugSettingExcel(importScaleCenterDrugSettingVOList);
        return Result.success();
    }

    @Override
    public Result<ScaleCenterFillVO> queryLastScaleCenterResultByUcPatientIdAndUcDoctorId(Long ucDoctorId, Long ucPatientId) {
        return Result.success(scaleCenterService.queryLastScaleCenterResultByUcPatientIdAndUcDoctorId(ucDoctorId, ucPatientId));
    }
}
