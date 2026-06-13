package com.naiterui.ehp.bs.cms.modules.drugblacklist.entity;

import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;

import java.util.Date;

/**
 * @author zws
 * 患者药瓶黑名单中的药品
 */
@Data
@Builder
@TableName("patient_drug_blacklist_item")
public class PatientDrugBlacklistItem {
    @ApiModelProperty("id")
    private Long id;

    @ApiModelProperty("患者黑名单id")
    private Long patientDrugBlacklistId;

    @ApiModelProperty("商品id")
    private Long productId;

    @ApiModelProperty("产品编号")
    private String productNumber;

    @ApiModelProperty("商品名")
    private String productName;

    @ApiModelProperty("通用名")
    private String productCommonName;

    @ApiModelProperty("药品类型：1西药 2中药")
    private Integer drugType;

    @ApiModelProperty("创建时间")
    private Date createdAt;

    @ApiModelProperty("创建人id")
    private Long createdBy;

    @ApiModelProperty("修改时间")
    private Date changedAt;

    @ApiModelProperty("修改人id")
    private Long changedBy;

    @ApiModelProperty("删除标记：0-未删除，1-已删除")
    @TableLogic
    private Integer deleteFlag;
}
