package com.naiterui.ehp.bs.cms.modules.healthmall.medicine;


import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ArrayUtil;
import com.alibaba.excel.EasyExcel;
import com.drstrong.health.product.model.request.medicine.AddOrUpdateMedicineRequest;
import com.drstrong.health.product.model.request.medicine.AddOrUpdateMedicineSpecRequest;
import com.drstrong.health.product.model.request.medicine.WesternMedicineRequest;
import com.drstrong.health.product.model.response.PageVO;
import com.drstrong.health.product.model.response.medicine.*;
import com.drstrong.health.product.model.response.result.ResultVO;
import com.drstrong.health.product.remote.api.medicine.WesternMedicineRemoteApi;
import com.naiterui.ehp.bs.cms.modules.healthmall.model.WesternMedicineExcel;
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
@Api(tags = "西药相关")
@RequestMapping("/product/western/medicine")
public class WesternMedicineController {

    @Autowired
    private WesternMedicineRemoteApi westernMedicineRemoteApi;

    @ApiOperation("保存/更新西药信息")
    @PostMapping("/save-or-update")
    @PreAuthorize("hasPermission(authenticated,'product:western:medicine:update')")
    public ResultVO<Long> saveOrUpdateMedicine(@RequestBody @Valid AddOrUpdateMedicineRequest request) {
        JwtUser user = UserUtils.getUser();
        request.setUserId(user.getId());
        request.setUserName(user.getUsername());
        return westernMedicineRemoteApi.saveOrUpdateMedicine(request);
    }

    @ApiOperation("西药详情信息")
    @GetMapping("/queryById")
    @PreAuthorize("hasPermission(authenticated,'product:western:medicine:queryById')")
    public ResultVO<WesternMedicineInfoVO> queryMedicineDetailInfo(@RequestParam("id") Long id) {
        return westernMedicineRemoteApi.queryMedicineDetailInfo(id);
    }

    @ApiOperation("西药分页列表")
    @PostMapping("/page/info")
    @PreAuthorize("hasPermission(authenticated,'product:western:medicine:list')")
    ResultVO<PageVO<WesternMedicineVO>> queryMedicinePageInfo(@RequestBody WesternMedicineRequest request) {
        return westernMedicineRemoteApi.queryMedicinePageInfo(request);
    }

    @ApiOperation("西药分操作日志详情")
    @GetMapping({"/log/detail"})
    @PreAuthorize("hasPermission(authenticated,'product:western:medicine:logDeltail')")
    ResultVO<WesternMedicineInfoVO> queryMedicineOperationLogDetail(@RequestParam("productType") Integer productType, @RequestParam("medicineCode") String medicineCode, @RequestParam("logId") String logId) {
        return westernMedicineRemoteApi.queryMedicineOperationLogDetail(productType, medicineCode, logId);
    }

    @ApiOperation("保存更新西药规格")
    @PostMapping("/spec/save-or-update")
    @PreAuthorize("hasPermission(authenticated,'product:western:medicine:spec:update')")
    ResultVO<Long> saveOrUpdateMedicineSpec(@RequestBody AddOrUpdateMedicineSpecRequest request) {
        JwtUser user = UserUtils.getUser();
        request.setUserId(user.getId());
        request.setUserName(user.getUsername());
        return westernMedicineRemoteApi.saveOrUpdateMedicineSpec(request);
    }

    @ApiOperation("获取规格详情")
    @GetMapping("/spec/queryById")
    @PreAuthorize("hasPermission(authenticated,'product:western:medicine:spec:queryById')")
    ResultVO<WesternMedicineSpecInfoVO> queryMedicineSpecInfo(@RequestParam("id") Long id) {
        return westernMedicineRemoteApi.queryMedicineSpecInfo(id);
    }

    @ApiOperation("获取规格分页列表")
    @PostMapping("/spec/page/list")
    @PreAuthorize("hasPermission(authenticated,'product:western:medicine:spec:list')")
    public ResultVO<WesternMedicineSimpleInfoVO> queryMedicineSpecByPage(@RequestBody WesternMedicineRequest westernMedicineRequest) {
        return westernMedicineRemoteApi.queryMedicineSpecByPage(westernMedicineRequest);
    }

    @ApiOperation("药品规格查询并导出")
    @PostMapping("/info/export")
    @PreAuthorize("hasPermission(authenticated,'product:western:medicine:export')")
    public void westernMedicineInfoExport(@RequestBody WesternMedicineRequest medicineRequest, HttpServletResponse response) throws IOException {
        ResultVO<List<WesternMedicineExcelVO>> listResultVO = westernMedicineRemoteApi.queryMedicineExcelData(medicineRequest);
        List<WesternMedicineExcel> westernMedicineExcels = new ArrayList<>();
        List<WesternMedicineExcelVO> medicineExcel = listResultVO.getData();
        if (ArrayUtil.isNotEmpty(medicineExcel)) {
            westernMedicineExcels = BeanUtil.copyToList(medicineExcel, WesternMedicineExcel.class);
        }
        response.setContentType("application/vnd.ms-excel");
        response.setCharacterEncoding("utf-8");
        //可以防止中文乱码
        String fileName = URLEncoder.encode("商品列表导出明细", "UTF-8");
        response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
        EasyExcel.write(response.getOutputStream(), WesternMedicineExcel.class).sheet("协定方列表导出明细").doWrite(westernMedicineExcels);
    }

    @ApiOperation("规格分页")
    @PostMapping("/spec/info/page")
    public ResultVO<PageVO<WesternMedicineSpecVO>> queryMedicineSpecInfoPage(@RequestBody WesternMedicineRequest westernMedicineRequest) {
        return westernMedicineRemoteApi.queryMedicineSpecInfoPage(westernMedicineRequest);
    }

    @ApiOperation("规格操作日志详情")
    @PreAuthorize("hasPermission(authenticated,'product:western:spec:logDeltail')")
    @GetMapping("/spec/log/detail")
    ResultVO<WesternMedicineSpecInfoVO> queryMedicineSpecOperationLogDetail(@RequestParam("productType") Integer productType, @RequestParam("specCode") String specCode, @RequestParam("logId") String logId) {
        return westernMedicineRemoteApi.queryMedicineSpecOperationLogDetail(productType, specCode, logId);
    }

}
