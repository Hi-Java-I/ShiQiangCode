package com.naiterui.ehp.bs.cms.modules.dataCenter.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.ToString;

/**
 * @Auther: lw
 * @Date: 2020/5/31
 * @Description:
 */
@Data
@ToString
@ApiModel(value = "筛选员工运营数据首页")
public class EmployOperHomeVO {
    @ApiModelProperty(value = "新增绑定患者数筛选开始")
    private Long newBingingPatientNumStart;
    @ApiModelProperty(value = "新增绑定患者数筛选结束")
    private Long newBingingPatientNumEnd;
    
    @ApiModelProperty(value = "销售单数(开处方数)筛选开始")
    private Long recomNumStart;
    @ApiModelProperty(value = "销售单数(开处方数)筛选结束")
    private Long recomNumEnd;
    
    @ApiModelProperty(value = "付款销售单数筛选开始")
    private Long saleNumStart;
    @ApiModelProperty(value = "付款销售单数筛选结束")
    private Long saleNumEnd;
    
    @ApiModelProperty(value = "总绑定患者数筛选开始")
    private Long allBingingPatientNumStart;
    @ApiModelProperty(value = "总绑定患者数筛选结束")
    private Long allBingingPatientNumEnd;

    @ApiModelProperty(value = "部门Id")
    private Long deptId;

    /**
     * 是否有筛选条件
     * @return
     */
    public Boolean isFilter(){
        return newBingingPatientNumStart !=null || newBingingPatientNumEnd !=null || recomNumStart !=null || recomNumEnd !=null
                || saleNumStart !=null || saleNumEnd !=null || allBingingPatientNumStart !=null || allBingingPatientNumEnd !=null;
    }
}