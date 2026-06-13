package com.naiterui.ehp.bs.cms.modules.recommend.vo;

import com.baomidou.mybatisplus.annotation.TableId;
import com.naiterui.ehp.bp.bo.recommend.drug.DrAddDrugsBO;
import com.naiterui.ehp.bp.bo.recommend.drug.DrDeleteDrugsBO;
import com.naiterui.ehp.bp.bo.recommend.drug.DrUpdateDrugsBO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;


@Data
public class DrModifyPrescriptionRecomLogVO {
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
    private Long recomId;

    /**
    * 推荐处方模板ID
    */
    @ApiModelProperty(value = "推荐处方模板ID",required = true)
    private Long prescriptionRecomId;

    /**
    * 新增药品
    */
    @ApiModelProperty(value = "新增药品",required = true)
    private List<DrAddDrugsBO> addDrugs;

    /**
    * 删除药品
    */
    @ApiModelProperty(value = "删除药品",required = true)
    private List<DrDeleteDrugsBO> deleteDrugs;

    /**
    * 修改药品
    */
    @ApiModelProperty(value = "修改药品",required = true)
    private List<DrUpdateDrugsBO> updateDrugs;
}