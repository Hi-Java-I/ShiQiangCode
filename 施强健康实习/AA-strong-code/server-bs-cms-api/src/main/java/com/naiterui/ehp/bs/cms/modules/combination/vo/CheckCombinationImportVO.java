package com.naiterui.ehp.bs.cms.modules.combination.vo;

import com.naiterui.ehp.bs.cms.modules.combination.constants.BaseCombinationConstant;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * @Author Zan
 * @Create 2025/1/14 17:04
 * @ClassName: CheckCombinationImportVO
 * @Description : 校验组合方导入VO类
 */
@Data
public class CheckCombinationImportVO {

    @ApiModelProperty("ID")
    private Long id;

    @ApiModelProperty("排序值")
    private Integer sort;

    @ApiModelProperty("西医诊断")
    private String westernDiagnosisList; // 逗号隔开的诊断

    @ApiModelProperty("中医证型")
    private String chineseDiagnosisList; // 逗号隔开的证型

    @ApiModelProperty("推荐方名称")
    private String combinationPrescriptionName;

    @ApiModelProperty("单疗程天数")
    private String singleTreatmentDays; // 几天

    @ApiModelProperty("推荐疗程数")
    private String recommendedTreatments; // 2-3 or 2

    @ApiModelProperty("互联网医院, 1海南，2桐庐")
    private String agencyName;

    @ApiModelProperty("产品一（sku编码）")
    private String skuCode1;

    @ApiModelProperty("产品一（产品名称）")
    private String skuName1;

    @ApiModelProperty("产品一数量")
    private Integer skuCount1;

    @ApiModelProperty("产品二（sku编码）")
    private String skuCode2;

    @ApiModelProperty("产品二（产品名称）")
    private String skuName2;

    @ApiModelProperty("产品二数量")
    private Integer skuCount2;

    @ApiModelProperty("产品三（sku编码）")
    private String skuCode3;

    @ApiModelProperty("产品三（产品名称）")
    private String skuName3;

    @ApiModelProperty("产品三数量")
    private Integer skuCount3;

    @ApiModelProperty("产品四（sku编码）")
    private String skuCode4;

    @ApiModelProperty("产品四（产品名称）")
    private String skuName4;

    @ApiModelProperty("产品四数量")
    private Integer skuCount4;

    @ApiModelProperty("产品五（sku编码）")
    private String skuCode5;

    @ApiModelProperty("产品五（产品名称）")
    private String skuName5;

    @ApiModelProperty("产品五数量")
    private Integer skuCount5;

    @ApiModelProperty("产品六（sku编码）")
    private String skuCode6;

    @ApiModelProperty("产品六（产品名称）")
    private String skuName6;

    @ApiModelProperty("产品六数量")
    private Integer skuCount6;

    @ApiModelProperty("返回产品List")
    private List<CombinationSkuInfoDTO> combinationSkuInfoDTOList;

    @ApiModelProperty(value = "校验结果标识 0-失败，1-成功，默认失败，校验成功修改为成功")
    private Integer checkType = BaseCombinationConstant.CHECK_TYPE_FAIL;

    @ApiModelProperty(value = "校验结果信息")
    private String checkResult;

    @ApiModelProperty(value = "导入结果 0-失败，1-成功，2-未导入，默认未导入")
    private Integer importResultType = BaseCombinationConstant.IMPORT_TYPE_DEFAULT;

    @ApiModelProperty(value = "导入结果信息")
    private String importResult;

    @ApiModelProperty(value = "操作人Id")
    private Long operationId;

    @ApiModelProperty("项目ID")
    private String projectIds;

    @ApiModelProperty("关联医生用户中心ID")
    private String ucDoctorIds;

    @ApiModelProperty("关联模板项目推荐方编码")
    private String relationCombinationSnList;

    public List<String> getAllSkuCode() {
        List<String> list = new ArrayList<>();
        list.add(this.skuCode1);
        list.add(this.skuCode2);
        list.add(this.skuCode3);
        list.add(this.skuCode4);
        list.add(this.skuCode5);
        list.add(this.skuCode6);
        return list;
    }
}

