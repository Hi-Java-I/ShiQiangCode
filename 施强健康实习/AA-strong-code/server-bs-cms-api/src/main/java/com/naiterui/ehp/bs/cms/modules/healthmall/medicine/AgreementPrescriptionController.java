package com.naiterui.ehp.bs.cms.modules.healthmall.medicine;


import cn.hutool.core.bean.BeanUtil;
import com.alibaba.excel.EasyExcel;
import com.drstrong.health.product.model.request.medicine.AddOrUpdateAgreementRequest;
import com.drstrong.health.product.model.request.medicine.WesternMedicineRequest;
import com.drstrong.health.product.model.response.PageVO;
import com.drstrong.health.product.model.response.medicine.AgreementPrescriptionInfoVO;
import com.drstrong.health.product.model.response.medicine.AgreementPrescriptionSimpleInfoVO;
import com.drstrong.health.product.model.response.result.ResultVO;
import com.drstrong.health.product.remote.api.medicine.AgreementPrescriptionRemoteApi;
import com.naiterui.ehp.bs.cms.modules.healthmall.model.AgreementPrescriptionExcel;
import com.naiterui.ehp.bs.cms.modules.security.security.JwtUser;
import com.naiterui.ehp.bs.cms.modules.security.utils.UserUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.io.IOException;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;


/**
 * 西药
 *
 * @author zzw
 */
@Slf4j
@RestController
@Api(tags = "协定方相关")
@RequestMapping("/product/agreement/prescription/medicine")
public class AgreementPrescriptionController {

    @Autowired
    private AgreementPrescriptionRemoteApi prescriptionRemoteApi;

    @ApiOperation("保存/更新协定方")
    @PostMapping("/save-or-update")
    @PreAuthorize("hasPermission(authenticated,'product:agreement:prescription:update')")
    public ResultVO<Long> saveOrUpdateMedicine(@RequestBody @Valid AddOrUpdateAgreementRequest request) {
        JwtUser user = UserUtils.getUser();
        request.setUserId(user.getId());
        request.setUserName(user.getUsername());
        return prescriptionRemoteApi.saveOrUpdateAgreementPrescription(request);
    }

    @ApiOperation("协定方详情信息")
    @GetMapping("/queryById")
    public ResultVO<AgreementPrescriptionInfoVO> queryDetailInfo(@RequestParam("id") Long id) {
        return prescriptionRemoteApi.queryAgreementPrescriptionInfo(id);
    }


    @ApiOperation("协定方分页列表")
    @PostMapping("/page/info")
    @PreAuthorize("hasPermission(authenticated,'product:agreement:prescription:list')")
    ResultVO<PageVO<AgreementPrescriptionSimpleInfoVO>> queryPageInfo(@RequestBody WesternMedicineRequest request) {
        return prescriptionRemoteApi.queryAgreementPrescriptionPageInfo(request);
    }


    @ApiOperation("协定方查询并导出")
    @PostMapping("/list/export")
    @PreAuthorize("hasPermission(authenticated,'product:agreement:prescription:export')")
    public void chineseManagerSkuInfoExport(@RequestBody WesternMedicineRequest request, HttpServletResponse response) throws IOException {
        //失效分页
        request.setPageSize(-1);
        ResultVO<PageVO<AgreementPrescriptionSimpleInfoVO>> pageVOResultVO = prescriptionRemoteApi.queryAgreementPrescriptionPageInfo(request);
        List<AgreementPrescriptionSimpleInfoVO> result = pageVOResultVO.getData().getResult();
        List<AgreementPrescriptionExcel> agreementPrescriptionExcels = new ArrayList<>();
        result.forEach(s -> agreementPrescriptionExcels.add(BeanUtil.copyProperties(s, AgreementPrescriptionExcel.class)));

        response.setContentType("application/vnd.ms-excel");
        response.setCharacterEncoding("utf-8");
        //可以防止中文乱码
        String fileName = URLEncoder.encode("商品列表导出明细", "UTF-8");
        response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
        EasyExcel.write(response.getOutputStream(), AgreementPrescriptionExcel.class).sheet("商品列表导出明细").doWrite(agreementPrescriptionExcels);
    }

    @ApiOperation("协定方操作日志详情")
    @GetMapping({"/log/detail"})
    @PreAuthorize("hasPermission(authenticated,'product:agreement:medicine:logDeltail')")
    public ResultVO<AgreementPrescriptionInfoVO> queryAgreementOperationLogDetail(@RequestParam("medicineCode") String medicineCode, @RequestParam("logId") String logId) {
        return prescriptionRemoteApi.queryAgreementOperationLogDetail(medicineCode, logId);
    }
}
