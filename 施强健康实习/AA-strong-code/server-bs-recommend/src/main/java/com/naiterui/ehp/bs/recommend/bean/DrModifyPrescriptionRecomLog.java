package com.naiterui.ehp.bs.recommend.bean;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
* 医生修改推荐处方日志
*
* @author zzw
* @date 2021-11-01 10:09:26
*/
@Data
@TableName("dr_modify_prescription_recom_log")
public class DrModifyPrescriptionRecomLog {
    /**
    * 主键
    */
    @ApiModelProperty(value = "主键" ,required = true)
    @TableId
    private Long id;

    /**
    * 处方ID
    */
    @ApiModelProperty(value = "处方ID",required = true)
    @TableField("recom_id")
    private Long recomId;

    /**
    * 推荐处方模板ID
    */
    @ApiModelProperty(value = "推荐处方模板ID",required = true)
    @TableField("prescription_recom_id")
    private Long prescriptionRecomId;

    /**
    * 新增药品
    */
    @ApiModelProperty(value = "新增药品",required = true)
    @TableField("addDrugs")
    private String addDrugs;

    /**
    * 删除药品
    */
    @ApiModelProperty(value = "删除药品",required = true)
    @TableField("deleteDrugs")
    private String deleteDrugs;

    /**
    * 修改药品
    */
    @ApiModelProperty(value = "修改药品",required = true)
    @TableField("updateDrugs")
    private String updateDrugs;

}