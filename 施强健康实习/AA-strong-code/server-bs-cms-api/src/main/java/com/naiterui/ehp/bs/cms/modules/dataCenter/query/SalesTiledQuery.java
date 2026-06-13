package com.naiterui.ehp.bs.cms.modules.dataCenter.query;

import com.naiterui.ehp.bs.cms.modules.dataCenter.vo.EmployOperComVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Auther: lw
 * @Date: 2021/1/21
 * @Description:
 */
@Data
@Api(value = "医生销售数据平铺")
public class SalesTiledQuery extends EmployOperComVO {
    @ApiModelProperty(value = "新增绑定患者数筛选开始")
    private Long newBingingPatientNumStart;
    @ApiModelProperty(value = "新增绑定患者数筛选结束")
    private Long newBingingPatientNumEnd;

    @ApiModelProperty(value = "销售单数筛选开始")
    private String recomNumStart;
    @ApiModelProperty(value = "销售单数筛选开始")
    private String recomNumEnd;
    
    @ApiModelProperty(value = "付款销售单数筛选开始")
    private String buyRecomNumStart;
    @ApiModelProperty(value = "付款销售单数筛选开始")
    private String buyRecomNumEnd;

    @ApiModelProperty(value = "是否认证")
    private Boolean isAuthenticate;
    @ApiModelProperty(value = "总绑定患者数筛选开始")
    private Long allBingingPatientNumStart;
    @ApiModelProperty(value = "总绑定患者数筛选结束")
    private Long allBingingPatientNumEnd;

    /**
     * 是否有范围筛选
     * @return
     */
    public Boolean hasRangeFilter(){
        return newBingingPatientNumStart != null || newBingingPatientNumEnd !=null || recomNumStart !=null || recomNumEnd!=null 
                || buyRecomNumStart!=null || buyRecomNumEnd!=null || allBingingPatientNumStart!=null || allBingingPatientNumEnd!=null;
    }
}