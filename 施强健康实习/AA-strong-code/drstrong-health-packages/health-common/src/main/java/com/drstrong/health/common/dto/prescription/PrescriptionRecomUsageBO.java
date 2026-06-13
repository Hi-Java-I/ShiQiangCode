package com.drstrong.health.common.dto.prescription;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

@Accessors(chain = true)
@Data
@ApiModel(value = "推荐处方中的用法用量")
public class PrescriptionRecomUsageBO implements Serializable {

    private static final long serialVersionUID = 1;

    @ApiModelProperty(value = "用量次数")
    private String dosageCount;

    @ApiModelProperty(value = "用量周期单位")
    private String dosageCycleUnit;

    @ApiModelProperty(value = "用法用量")
    private String usages;

    //
    @ApiModelProperty(value = "用药周期")
    private String drugCycle;

    @ApiModelProperty(value = "用药时间")
    @NotBlank(message = "用药时间不能为空")
    private String usageTime;

    //
    @ApiModelProperty(value = "推荐购买数量单位")
    private String quantityUnit;

    @ApiModelProperty(value = "每次用量单位")
    private String eachDoseUnit;

    //
    @ApiModelProperty("用法用量文案")
    private String usageFullName;

    @ApiModelProperty(value = "用量周期")
    private String dosageCycle;

    @ApiModelProperty(value = "每次用量")
    private String eachDosageCount;

    @ApiModelProperty(value = "用药方式")
    @NotBlank(message = "用药方式不能为空")
    private String usageMethod;

    //
    @ApiModelProperty(value = "用药周期单位")
    private String drugCycleUnit;

    public boolean checkEmpty() {
        if (StrUtil.isEmpty(dosageCount)
                || StrUtil.isEmpty(dosageCycleUnit)
                || StrUtil.isEmpty(usages)
                || StrUtil.isEmpty(drugCycle)
                || StrUtil.isEmpty(usageTime)
//                || StrUtil.isEmpty(quantityUnit)
                || StrUtil.isEmpty(eachDoseUnit)
                // || StrUtil.isEmpty(usageFullName)
                || StrUtil.isEmpty(dosageCycle)
                || StrUtil.isEmpty(eachDosageCount)
                || StrUtil.isEmpty(usageMethod)
                || StrUtil.isEmpty(drugCycleUnit)) {
            return false;
        }
        return true;
    }

    public static void main(String[] args) {
//        String usageJson = "{\n" +
//                "  \"dosageCount\" : \"2\",\n" +
//                "  \"dosageCycleUnit\" : \"日\",\n" +
//                "  \"usages\" : \"每日2次，每次1支，饭后咀嚼，周期23天\",\n" +
//                "  \"drugCycle\" : \"23\",\n" +
//                "  \"usageTime\" : \"饭后\",\n" +
//                "  \"quantityUnit\" : \"盒\",\n" +
//                "  \"eachDoseUnit\" : \"支\",\n" +
//                "  \"usageFullName\" : \"每日2次\",\n" +
//                "  \"dosageCycle\" : 1,\n" +
//                "  \"eachDosageCount\" : \"1\",\n" +
//                "  \"usageMethod\" : \"咀嚼\",\n" +
//                "  \"drugCycleUnit\" : \"天\"\n" +
//                "}";

        String usageJson = "{\n" +
                "    \"dosageCount\": \"1\",\n" +
                "    \"dosageCycleUnit\": \"日\",\n" +
                "    \"usage\": \"每日1次，每次5粒，饭后口服，周期24天\",\n" +
                "    \"drugCycle\": \"24\",\n" +
                "    \"usageTime\": \"饭后\",\n" +
                "    \"quantityUnit\": \"盒\",\n" +
                "    \"eachDoseUnit\": \"粒\",\n" +
                "    \"usageFullName\": \"每日1次\",\n" +
                "    \"dosageCycle\": 1,\n" +
                "    \"eachDosageCount\": \"5\",\n" +
                "    \"usageMethod\": \"口服\",\n" +
                "    \"drugCycleUnit\": \"天\"\n" +
                "}";
        PrescriptionRecomUsageBO bo = JSONUtil.toBean(usageJson, PrescriptionRecomUsageBO.class);
        System.out.println(bo);
        System.out.println(JSONUtil.toJsonStr(bo));
    }

}
