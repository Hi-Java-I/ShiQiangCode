package com.drstrong.health.user.api;

import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.response.BatchOperationResponse;
import com.drstrong.health.common.vo.scaleCenter.*;
import com.drstrong.health.user.constants.ServiceConstant;
import com.drstrong.health.user.dto.UpdateScaleResultProfileDTO;
import com.drstrong.health.user.dto.request.scale.ScaleCenterBaseParam;
import com.drstrong.health.user.dto.request.scale.ScaleCenterResultPageRequest;
import com.drstrong.health.user.vo.scale.*;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;

/**
 * @Author Zan
 * @Create 2025/9/28 11:32
 * @ClassName: ScaleCenterFacade
 * @Description : 健康量表中心内部接口
 */
@FeignClient(name = ServiceConstant.SERVICE_NAME, path = "/inner/scale-center")
@Api(tags = "健康量表中心内部接口")
public interface ScaleCenterFacade {

    /**
     * 根据关键字搜索量表中心（按照主题、名称、首字母、全拼）
     *
     * @param searchKey 关键词
     * @return 量表简易VO
     */
    @GetMapping("/searchScaleCenterBySearchKey")
    @ApiOperation("根据关键字搜索量表中心（按照主题、名称、首字母、全拼）")
    Result<List<ScaleSimpleVO>> searchScaleCenterBySearchKey(@RequestParam(required = false) Integer roleId,
                                                             @RequestParam String searchKey);

    /**
     * 根据科室ID搜索关联量表数据（医生端配置）
     *
     * @param departmentId 科室ID
     * @return 量表简易VO
     */
    @GetMapping("/searchScaleCenterByDepartmentId")
    @ApiOperation("根据科室ID搜索关联量表数据")
    Result<List<ScaleSimpleVO>> searchScaleCenterByDepartmentId(@RequestParam Long departmentId);

    /**
     * 根据量表中心ID查询所属科室（医生端配置）
     *
     * @param scaleCenterIdList 量表中心ID列表
     * @return 量表简易VO
     */
    @PostMapping("/queryDepartmentIdByScaleCenterIds")
    @ApiOperation("根据量表中心ID查询所属科室")
    Result<Map<Long, List<Long>>> queryDepartmentIdByScaleCenterIds(@RequestBody List<Long> scaleCenterIdList);

    /**
     * 根据量表中心ID查询量表记录
     *
     * @param scaleCenterIdList 量表中心ID列表
     * @return 量表简易VO
     */
    @PostMapping("/queryScaleSimpleListByIds")
    @ApiOperation("根据量表中心ID查询量表记录")
    Result<List<ScaleSimpleVO>> queryScaleSimpleListByIds(@RequestBody List<Long> scaleCenterIdList);

    /**
     * 根据发送人类型和用户中心ID查询发送量表列表（获取量表发送次数）
     *
     * @param appType 端
     * @param ucUserId 用户中心ID
     * @return 量表简易VO
     */
    @GetMapping("/queryScaleCenterSendListByUserTypeAndUcUserId")
    @ApiOperation("根据发送人类型和用户中心ID查询发送量表列表（获取量表发送次数）")
    Result<List<ScaleSimpleVO>> queryScaleCenterSendListByUserTypeAndUcUserId(@RequestParam("appType") Integer appType,
                                                                              @RequestParam("ucUserId") Long ucUserId);

    /**
     * 根据量表类型和量表ID查询量表记录
     *
     * @param scaleType 量表类型
     * @param scaleId 量表ID（不是量表中心ID）
     * @return 量表简易VO
     */
    @GetMapping("/queryScaleSimpleByScaleTypeAndScaleId")
    @ApiOperation("根据量表类型和量表ID查询量表记录")
    Result<ScaleSimpleVO> queryScaleSimpleByScaleTypeAndScaleId(@RequestParam("scaleType") Integer scaleType,
                                                                 @RequestParam("scaleId") Long scaleId);


    /**
     * 根据医患关系、量表中心ID查询最近一次的量表发送记录
     *
     * @param scaleCenterBaseParam 量表基本参数
     * @return 量表发送VO
     */
    @PostMapping("/queryLastScaleCenterSendListByScaleCenterIdAndDoctorAndPatientRelation")
    @ApiOperation("根据医患关系、量表中心ID查询最近一次的量表发送记录")
    Result<List<ScaleCenterSendVO>> queryLastScaleCenterSendListByScaleCenterIdAndDoctorAndPatientRelation(@RequestBody ScaleCenterBaseParam scaleCenterBaseParam);

    /**
     * 推送量表中心量表
     *
     * @param scaleCenterSendVO 量表发送VO
     * @return 量表中心发送记录VO
     */
    @PostMapping("/pushScaleCenter")
    @ApiOperation("推送量表中心量表")
    Result<ScaleCenterSendRecordVO> pushScaleCenter(@RequestBody ScaleCenterSendVO scaleCenterSendVO);

    /**
     * 根据ID查询量表中心关联发送记录
     *
     * @param id
     * @return
     */
    @GetMapping("/queryScaleCenterSendById")
    @ApiOperation("根据ID查询量表中心关联发送记录")
    Result<ScaleCenterSendRecordVO> queryScaleCenterSendById(@RequestParam Long id);

    /**
     * 根据结果ID列表查询量表中心关联结果记录
     *
     * @param resultIdList
     * @return
     */
    @GetMapping("/queryScaleCenterResultByResultIds")
    @ApiOperation("根据结果ID列表查询量表中心关联结果记录")
    Result<List<ScaleCenterResultVO>> queryScaleCenterResultByResultIds(@RequestBody List<Long> resultIdList);

    /**
     * 根据填写人名称和首字母拼音查询量表中心关联结果记录
     *
     * @param keyStr
     * @return
     */
    @GetMapping("/queryScaleCenterResultByNameAndFirstPinyin")
    @ApiOperation("根据填写人名称和首字母拼音查询量表中心关联结果记录")
    Result<List<ScaleCenterResultVO>> queryScaleCenterResultByNameAndFirstPinyin(@RequestParam String keyStr);

    /**
     * 根据量表模板ID和对应的量表类型查询对应的量表信息
     *
     * @param scaleCenterBaseParam
     * @return
     */
    @PostMapping("/queryScaleCenterByScaleTypeAndScaleIdList")
    @ApiOperation("根据量表模板ID和对应的量表类型查询对应的量表信息")
    Result<List<ScaleSimpleVO>> queryScaleCenterByScaleTypeAndScaleIdList(@RequestBody ScaleCenterBaseParam scaleCenterBaseParam);

    /**
     * 根据医患关系查找填写记录
     * （如果没有医生，按照患者维度查询）
     * （如果有就诊人信息，需要按照就诊人维度查询）
     *
     * @param scaleCenterResultPageRequest
     * @return
     */
    @PostMapping("/queryScaleCenterResultPageByUcPatientIdAndUcDoctorId")
    @ApiOperation("根据医患关系查找填写记录")
    Result<PageResult<ScaleCenterResultVO>> queryScaleCenterResultPageByUcPatientIdAndUcDoctorId(@RequestBody ScaleCenterResultPageRequest scaleCenterResultPageRequest);

    /**
     * 修改量表填写结果就诊人信息
     *
     * @param updateScaleResultProfileDTO
     * @return
     */
    @PostMapping("/updateScaleCenterResultProfileInfo")
    @ApiOperation("修改量表填写结果就诊人信息")
    Result<Void> updateScaleCenterResultProfileInfo(@RequestBody UpdateScaleResultProfileDTO updateScaleResultProfileDTO);

    /**
     * 导入量表模板数据
     *
     * @param importScaleCenterTemplateVOList
     * @return
     */
    @PostMapping("/importScaleCenterTemplateExcel")
    @ApiOperation("导入量表模板数据")
    Result<Void> importScaleCenterTemplateExcel(@RequestBody List<ImportScaleCenterTemplateVO> importScaleCenterTemplateVOList);

    /**
     * 导入量表数据
     *
     * @param importScaleCenterVOList
     * @return
     */
    @PostMapping("/importScaleCenterExcel")
    @ApiOperation("导入量表中心数据")
    Result<Void> importScaleCenterExcel(@RequestBody List<ImportScaleCenterVO> importScaleCenterVOList);

    /**
     * 导入量表分类数据
     *
     * @param importScaleCenterCategoryVOList
     * @return
     */
    @PostMapping("/importScaleCenterCategoryExcel")
    @ApiOperation("导入量表分类数据")
    Result<Void> importScaleCenterCategoryExcel(@RequestBody List<ImportScaleCenterCategoryVO> importScaleCenterCategoryVOList);

    /**
     * 导入量表科室数据
     *
     * @param importScaleCenterDepartmentVOList
     * @return
     */
    @PostMapping("/importScaleCenterDepartmentExcel")
    @ApiOperation("导入量表科室数据")
    Result<Void> importScaleCenterDepartmentExcel(@RequestBody List<ImportScaleCenterDepartmentVO> importScaleCenterDepartmentVOList);

    /**
     * 导入量表推药数据
     *
     * @param importScaleCenterPushDrugVOList
     * @return
     */
    @PostMapping("/importScaleCenterPushDrugExcel")
    @ApiOperation("导入量表推药数据")
    Result<Void> importScaleCenterPushDrugExcel(@RequestBody List<ImportScaleCenterPushDrugVO> importScaleCenterPushDrugVOList);

    /**
     * 导入量表推送药品配置数据
     *
     * @param importScaleCenterDrugSettingVOList
     * @return
     */
    @PostMapping("/importScaleCenterDrugSettingExcel")
    @ApiOperation("导入量表推送药品配置数据")
    Result<Void> importScaleCenterDrugSettingExcel(@RequestBody List<ImportScaleCenterDrugSettingVO> importScaleCenterDrugSettingVOList);

    /**
     * 查询医患关系下最近一条量表填写结果数据
     */
    @GetMapping("/queryLastScaleCenterResultByUcPatientIdAndUcDoctorId")
    @ApiOperation("查询医患关系下最近一条量表填写结果数据")
    Result<ScaleCenterFillVO> queryLastScaleCenterResultByUcPatientIdAndUcDoctorId(@RequestParam("ucDoctorId") Long ucDoctorId,
                                                                                   @RequestParam("ucPatientId") Long ucPatientId);
}
