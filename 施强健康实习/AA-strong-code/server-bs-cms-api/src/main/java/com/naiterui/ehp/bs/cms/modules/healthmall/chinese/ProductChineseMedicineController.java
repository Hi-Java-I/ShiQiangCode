package com.naiterui.ehp.bs.cms.modules.healthmall.chinese;

import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.excel.EasyExcel;
import com.drstrong.health.product.enums.DosageFormEnum;
import com.drstrong.health.product.model.request.chinese.ChineseMedicineSearchRequest;
import com.drstrong.health.product.model.response.chinese.ChineseMedicineInfoResponse;
import com.drstrong.health.product.model.response.chinese.ChineseMedicineResponse;
import com.drstrong.health.product.model.response.chinese.ChineseMedicineSearchVO;
import com.drstrong.health.product.model.response.chinese.ChineseMedicineVO;
import com.drstrong.health.product.model.response.result.ResultVO;
import com.drstrong.health.product.remote.api.chinese.ChineseMedicineRemoteApi;
import com.naiterui.ehp.bs.cms.modules.healthmall.model.ChineseMedicineExcel;
import com.naiterui.ehp.bs.cms.modules.security.security.JwtUser;
import com.naiterui.ehp.bs.cms.modules.security.utils.UserUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import java.io.IOException;
import java.net.URLEncoder;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @Author xieYueFeng
 * @Date 2022/08/06/18:00
 */
@RestController
@RequestMapping("/product/chinese/medicine")
@Slf4j
@Api(tags = {"中药管理"}, description = "安全用药中药材管理")
public class ProductChineseMedicineController {
    @Resource
    ChineseMedicineRemoteApi chineseMedicineRemoteApi;

    @ApiOperation("新建/编辑药材")
    @PostMapping("/save")
    @PreAuthorize("hasPermission(authenticated,'product:chinese:medicine:save')")
    ResultVO<String> addMedicine(@RequestBody @Valid ChineseMedicineVO chineseMedicineVO) {
        JwtUser user = UserUtils.getUser();
        Long id = user.getId();
        chineseMedicineVO.setUserId(id);
        return chineseMedicineRemoteApi.addMedicine(chineseMedicineVO);
    }

    @ApiOperation("删除药材")
    @DeleteMapping("/delete")
    @PreAuthorize("hasPermission(authenticated,'product:chinese:medicine:delete')")
    ResultVO<String> deleteMedicine(@RequestParam("medicineCode") @NotBlank(message = "药材编码不能为空") String medicineCode){
        JwtUser user = UserUtils.getUser();
        Long id = user.getId();
        return chineseMedicineRemoteApi.deleteMedicine(medicineCode,id);
    }

    @ApiOperation("药材信息分页展示")
    @PostMapping("/searchList")
    @PreAuthorize("hasPermission(authenticated,'product:chinese:medicine:searchList')")
    ResultVO<ChineseMedicineSearchVO> queryMedicinePage(@RequestBody ChineseMedicineSearchRequest chineseMedicineSearchRequest){
        return chineseMedicineRemoteApi.queryMedicinePage(chineseMedicineSearchRequest);
    }

    @ApiOperation("药材信息导出")
    @PostMapping("/searchList/export")
    @PreAuthorize("hasPermission(authenticated,'product:chinese:medicine:searchList:export')")
    public void queryMedicineExport(@RequestBody ChineseMedicineSearchRequest chineseMedicineSearchRequest, HttpServletResponse response) throws IOException {
        ResultVO<List<ChineseMedicineResponse>> listResultVO = chineseMedicineRemoteApi.queryMedicineExport(chineseMedicineSearchRequest);
        if (Objects.isNull(listResultVO) || CollectionUtils.isEmpty(listResultVO.getData())) {
            throw new RuntimeException("导出数据为空，无法导出！");
        }
        List<ChineseMedicineExcel> chineseMedicineExcelList = listResultVO.getData().stream().map(chineseMedicineResponse -> {
            ChineseMedicineExcel chineseMedicineExcel = ChineseMedicineExcel.builder()
                    .medicineCode(chineseMedicineResponse.getMedicineCode())
                    .medicineName(chineseMedicineResponse.getName())
                    .aliNames(chineseMedicineResponse.getAliNames())
                    .maxDosage(chineseMedicineResponse.getMaxDosage())
                    .dosageForm(DosageFormEnum.getValueByCode(chineseMedicineResponse.getDosageForm()).getValue())
                    .build();
            if (CollectionUtil.isNotEmpty(chineseMedicineResponse.getChineseConflictMedicineList())) {
                List<String> strList = chineseMedicineResponse.getChineseConflictMedicineList().stream().map(chineseConflictMedicine -> chineseConflictMedicine.getMedicineCode() + "(" + chineseConflictMedicine.getName() + ")").collect(Collectors.toList());
                String conflictMedicineName = String.join(",", strList);
                chineseMedicineExcel.setConflictMedicineName(conflictMedicineName);
            }
            return chineseMedicineExcel;
        }).collect(Collectors.toList());
        response.setContentType("application/vnd.ms-excel");
        response.setCharacterEncoding("utf-8");
        //可以防止中文乱码
        String fileName = URLEncoder.encode("中药材库导出明细", "UTF-8");
        response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
        EasyExcel.write(response.getOutputStream(), ChineseMedicineExcel.class).sheet("中药材库导出明细").doWrite(chineseMedicineExcelList);
    }

    @ApiOperation("所有药材查询")
    @PostMapping("/searchAll")
    ResultVO<List<ChineseMedicineInfoResponse>> queryMedicineAll(@RequestBody ChineseMedicineSearchRequest chineseMedicineSearchRequest){
        return chineseMedicineRemoteApi.queryMedicineAll(chineseMedicineSearchRequest);
    }

    @ApiOperation("相反药材信息分页展示")
    @GetMapping("/conflictList")
    @PreAuthorize("hasPermission(authenticated,'product:chinese:medicine:conflictList')")
    ResultVO<List<ChineseMedicineResponse>> queryConflictMedicine(@RequestParam("medicineCode") @NotBlank(message = "药材编码不能为空") String medicineCode){
        return chineseMedicineRemoteApi.queryConflictMedicine(medicineCode);
    }
}
