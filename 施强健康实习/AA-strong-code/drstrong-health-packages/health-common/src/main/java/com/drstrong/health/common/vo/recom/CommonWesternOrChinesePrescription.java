package com.drstrong.health.common.vo.recom;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class CommonWesternOrChinesePrescription {
    @ApiModelProperty("常用方类型 0常用西药方 1常用中药方")
    private Integer prescriptionType;
    @ApiModelProperty("常用方ID")
    private Long id;
    @ApiModelProperty("常用方名称")
    private String name;
    @ApiModelProperty("诊断")
    private List<String> diagnosis;
    @ApiModelProperty("分组名")
    private String groupName;
    @ApiModelProperty("创建时间")
    private Date createdAt;
    @ApiModelProperty("西药方药品信息")
    private List<HotRecomSkuVO> westernMedicineDetails;
    @ApiModelProperty("中药方药品信息")
    private List<MedicineDetail> chineseMedicineDetails;

}
