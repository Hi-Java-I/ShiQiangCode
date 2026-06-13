package com.naiterui.ehp.bs.recommend.controller.recommend;

import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.common.vo.prescription.HistoryPrescriptionInfoVO;
import com.drstrong.health.common.vo.prescription.ImportHistoryPreInfoVO;
import com.naiterui.ehp.bs.recommend.controller.request.HistoryPrescriptionInfoRequest;
import com.naiterui.ehp.bs.recommend.controller.request.ImportPrescriptionRequest;
import com.naiterui.ehp.bs.recommend.controller.response.CheckPrescriptionVO;
import com.naiterui.ehp.bs.recommend.controller.response.SumImportPrescriptionVO;
import com.naiterui.ehp.bs.recommend.service.impl.ImportPrescriptionManage;
import com.naiterui.ehp.bs.recommend.util.PageUtil;
import com.naiterui.ehp.bs.recommend.vo.recom.res.PrescriptionVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.constraints.NotNull;
import java.util.List;

import static com.naiterui.ehp.bs.recommend.swagger.Tags.XIE_DING_FANG;

@Api(tags = "导入处方相关")
@RestController
@Slf4j
@RequestMapping("/recommend/importPrescriptionController/")
public class ImportPrescriptionController {

    @Resource
    private ImportPrescriptionManage importPrescriptionManage;

    @PostMapping("/history/page")
    @ApiOperation(value = "处方实例详情分页查询(历史处方)", tags = XIE_DING_FANG)
    @Deprecated
    public Result<PageResult<PrescriptionVO>> historyPage(@RequestBody ImportPrescriptionRequest request) {
        log.info("importPrescriptionController historyPage request:{}", JSONObject.toJSONString(request));
        return Result.success(PageUtil.newPageResult(importPrescriptionManage.historyPage(request)));
    }

    @PostMapping("/recommend/page")
    @ApiOperation(value = "推荐处方", tags = XIE_DING_FANG)
    public Result<PageResult<PrescriptionVO>> recommendPage(@RequestBody ImportPrescriptionRequest request) {
        log.info("importPrescriptionController recommendPage request:{}", JSONObject.toJSONString(request));
        return Result.success(PageUtil.newPageResult(importPrescriptionManage.recommendPage(request)));
    }

    @PostMapping("/common/page")
    @ApiOperation(value = "常用处方", tags = XIE_DING_FANG)
    public Result<PageResult<PrescriptionVO>> commendPage(@RequestBody ImportPrescriptionRequest request) {
        log.info("importPrescriptionController commendPage request:{}", JSONObject.toJSONString(request));
        return Result.success(importPrescriptionManage.commendPage(request));
    }

    @PostMapping("/common/sum-list")
    @ApiOperation(value = "合并列表", tags = XIE_DING_FANG)
    public Result<SumImportPrescriptionVO> sumList(@RequestBody ImportPrescriptionRequest request) {
        log.info("importPrescriptionController sumList request:{}", JSONObject.toJSONString(request));
        //安卓、ios调接口只是判断是否有数据，不展示，pageSize调最小
        SumImportPrescriptionVO sumImportPrescriptionVO = new SumImportPrescriptionVO();
        request.setUcDoctorId(UserUtil.getUserId());
        request.setPageSize(1);
        sumImportPrescriptionVO.setHistoryPrescriptions(PageUtil.newPageResult(importPrescriptionManage.historyPage(request)));
        sumImportPrescriptionVO.setRecommendPrescriptionsV2(importPrescriptionManage.recommendedPage(request));
        sumImportPrescriptionVO.setCommonPrescriptions(importPrescriptionManage.commendPage(request));
        return Result.success(sumImportPrescriptionVO);
    }

    @PostMapping("/common/sum-list/new")
    @ApiOperation(value = "合并列表", tags = XIE_DING_FANG)
    public Result<SumImportPrescriptionVO> sumListNew(@RequestBody ImportPrescriptionRequest request) {
        log.info("importPrescriptionController sumList request:{}", JSONObject.toJSONString(request));
        //安卓、ios调接口只是判断是否有数据，不展示，pageSize调最小
        SumImportPrescriptionVO sumImportPrescriptionVO = new SumImportPrescriptionVO();
        request.setUcDoctorId(UserUtil.getUserId());
        request.setPageSize(1);
        if ((ObjectUtil.isNotNull(request.getPatientId()) && ObjectUtil.notEqual(0L, request.getPatientId()))
                || (ObjectUtil.isNotNull(request.getUcPatientId()) && ObjectUtil.notEqual(0L, request.getUcPatientId()))) {
            sumImportPrescriptionVO.setHistoryPrescriptions(PageUtil.newPageResult(importPrescriptionManage.historyPage(request)));
        }
        sumImportPrescriptionVO.setRecommendPrescriptionsV2(importPrescriptionManage.recommendedPage(request));
        sumImportPrescriptionVO.setCommonPrescriptions(importPrescriptionManage.commendPage(request));
        return Result.success(sumImportPrescriptionVO);
    }

    @PostMapping("/common/sum-list/BD")
    @ApiOperation(value = "【BD端】合并列表", tags = XIE_DING_FANG)
    public Result<SumImportPrescriptionVO> sumListForBd(@RequestBody ImportPrescriptionRequest request) {
        log.info("importPrescriptionController sumList request:{}", JSONObject.toJSONString(request));
        //安卓、ios调接口只是判断是否有数据，不展示，pageSize调最小
        SumImportPrescriptionVO sumImportPrescriptionVO = new SumImportPrescriptionVO();
        request.setPageSize(1);
        request.setCurrentRoleId(UserUtil.getRole());
        sumImportPrescriptionVO.setHistoryPrescriptions(PageUtil.newPageResult(importPrescriptionManage.historyPage(request)));
        sumImportPrescriptionVO.setRecommendPrescriptionsV2(importPrescriptionManage.recommendedPage(request));
        sumImportPrescriptionVO.setCommonPrescriptions(importPrescriptionManage.commendPage(request));
        return Result.success(sumImportPrescriptionVO);
    }

    @Deprecated
    @GetMapping("/check")
    @ApiOperation(value = "历史处方下架校验", tags = XIE_DING_FANG)
    private Result<CheckPrescriptionVO> checkAssociationPrescription(@NotNull(message = "ID不能为空") Long id, @NotNull(message = "businessType不能为空") Integer businessType) {
        return Result.success();
    }


    @PostMapping("/history/prescription/page")
    @ApiOperation(value = "历史处方列表分页查询")
    public Result<PageResult<HistoryPrescriptionInfoVO>> historyPrescriptionInfoPage(@RequestBody ImportPrescriptionRequest request) {
        log.info("importPrescriptionController historyPrescriptionInfoPage request:{}", JSONObject.toJSONString(request));
        return Result.success(PageUtil.newPageResult(importPrescriptionManage.historyPrescriptionPage(request)));
    }

    @PostMapping("/history/prescription/page/new")
    @ApiOperation(value = "历史处方列表分页查询")
    public Result<PageResult<HistoryPrescriptionInfoVO>> historyPrescriptionInfoPageNew(@RequestBody ImportPrescriptionRequest request) {
        log.info("importPrescriptionController historyPrescriptionInfoPageNew request:{}", JSONObject.toJSONString(request));
        if ((ObjectUtil.isNull(request.getPatientId()) || ObjectUtil.equals(0L, request.getPatientId()))
                && (ObjectUtil.isNull(request.getUcPatientId()) || ObjectUtil.equals(0L, request.getUcPatientId()))) {
            return Result.success(PageUtil.newPageResult(new Page<>(request.getPageNo(), request.getPageSize())));
        }
        return Result.success(PageUtil.newPageResult(importPrescriptionManage.historyPrescriptionPage(request)));
    }

    @PostMapping("/importHistoryPreInfo")
    @ApiOperation(value = "导入历史处方详情")
    public Result<ImportHistoryPreInfoVO> importHistoryPreInfoVO(@RequestBody HistoryPrescriptionInfoRequest request) {
        log.info("importPrescriptionController historyPrescriptionDetailInfo request:{}", JSONObject.toJSONString(request));
        Long userId = UserUtil.getUserId();
        request.setUcDoctorId(userId);
        return Result.success(importPrescriptionManage.importHistoryPreInfoVO(request));
    }

    @PostMapping("/prescription/listByLastCureConsult")
    @ApiOperation(value = "根据医患查询最近一次问诊的治疗方案")
    public Result<List<HistoryPrescriptionInfoVO>> listByLastCureConsult(@RequestBody ImportPrescriptionRequest request) {
        log.info("importPrescriptionController listByLastCureConsult request:{}", JSONObject.toJSONString(request));
        return Result.success(importPrescriptionManage.listByLastCureConsult(request));
    }


}
