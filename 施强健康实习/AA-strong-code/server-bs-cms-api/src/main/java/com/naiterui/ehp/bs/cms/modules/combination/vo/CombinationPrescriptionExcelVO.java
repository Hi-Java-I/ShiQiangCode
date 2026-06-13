package com.naiterui.ehp.bs.cms.modules.combination.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * @Author Zan
 * @Create 2025/1/2 15:18
 * @ClassName: CombinationPrescriptionExcelVO
 * @Description : 组合方导入模板VO类
 */
@Data
public class CombinationPrescriptionExcelVO {

    @ExcelProperty(value = "ID", index = 0)
    private Long id;

    @ExcelProperty(value = "排序值", index = 1)
    private Integer sort;

    @ExcelProperty(value = "西医诊断", index = 2)
    private String westernDiagnosisList; // 逗号隔开的诊断

    @ExcelProperty(value = "中医证型", index = 3)
    private String chineseDiagnosisList; // 逗号隔开的证型

    @ExcelProperty(value = "推荐方名称", index = 4)
    private String combinationPrescriptionName;

    @ExcelProperty(value = "单疗程天数", index = 5)
    private String singleTreatmentDays; // 几天

    @ExcelProperty(value = "推荐疗程数", index = 6)
    private String recommendedTreatments; // 2-3 or 2

    @ExcelProperty(value = "互联网医院", index = 7)
    private String agencyName;

    @ExcelProperty(value = "产品1（sku编码）", index = 8)
    private String skuCode1;

    @ExcelProperty(value = "产品1（产品名称）", index = 9)
    private String skuName1;

    @ExcelProperty(value = "产品1数量", index = 10)
    private Integer skuCount1;

    @ExcelProperty(value = "产品2（sku编码）", index = 11)
    private String skuCode2;

    @ExcelProperty(value = "产品2（产品名称）", index = 12)
    private String skuName2;

    @ExcelProperty(value = "产品2数量", index = 13)
    private Integer skuCount2;

    @ExcelProperty(value = "产品3（sku编码）", index = 14)
    private String skuCode3;

    @ExcelProperty(value = "产品3（产品名称）", index = 15)
    private String skuName3;

    @ExcelProperty(value = "产品3数量", index = 16)
    private Integer skuCount3;

    @ExcelProperty(value = "产品4（sku编码）", index = 17)
    private String skuCode4;

    @ExcelProperty(value = "产品4（产品名称）", index = 18)
    private String skuName4;

    @ExcelProperty(value = "产品4数量", index = 19)
    private Integer skuCount4;

    @ExcelProperty(value = "产品5（sku编码）", index = 20)
    private String skuCode5;

    @ExcelProperty(value = "产品5（产品名称）", index = 21)
    private String skuName5;

    @ExcelProperty(value = "产品5数量", index = 22)
    private Integer skuCount5;

    @ExcelProperty(value = "产品6（sku编码）", index = 23)
    private String skuCode6;

    @ExcelProperty(value = "产品6（产品名称）", index = 24)
    private String skuName6;

    @ExcelProperty(value = "产品6数量", index = 25)
    private Integer skuCount6;

    @ExcelProperty("产品7（sku编码）")
    private String skuCode7;

    @ExcelProperty("项目ID")
    private String projectIds;

    @ExcelProperty("关联医生用户中心ID")
    private String ucDoctorIds;

    @ExcelProperty("关联模板项目推荐方编码")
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
