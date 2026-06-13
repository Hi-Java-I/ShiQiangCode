package com.naiterui.ehp.bs.cms.modules.dataCenter.dto;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.google.common.collect.Lists;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @Auther: lw
 * @Date: 2020/11/5
 * @Description:
 */
@Data
@ApiModel(value = "员工运营数据首页DTO")
public class OperHomeDTO {
    
    @ExcelIgnore
    @ApiModelProperty(value = "部门Id(区域)")
    private Long id;
    
    @ExcelIgnore
    @ApiModelProperty(value = "部门Id(区域)")
    private Long parentId;

    @ColumnWidth(35)
    @ExcelProperty(value = "区域", index = 0)
    @ApiModelProperty(value = "部门名称(区域)")
    private String name;
    
    @ColumnWidth(18)
    @ExcelProperty(value = "新增绑定患者数", index = 1)
    @ApiModelProperty(value = "新增绑定患者数")
    private Long newBingingPatientNum = 0L;

    @ColumnWidth(18)
    @ExcelProperty(value = "销售单数", index = 2)
    @ApiModelProperty(value = "销售单数(开处方数)")
    private Long recomNum = 0L;

    @ColumnWidth(18)
    @ExcelProperty(value = "付款销售单数", index = 3)
    @ApiModelProperty(value = "付款销售单数")
    private Long saleNum = 0L;

    @ColumnWidth(18)
    @ExcelProperty(value = "总绑定患者数", index = 4)
    @ApiModelProperty(value = "总绑定患者数")
    private Long allBingingPatientNum = 0L;

    @ExcelIgnore
    @ApiModelProperty(value = "部门下是否有代表")
    private Boolean hasRepresent = false;

    @ExcelIgnore
    @ApiModelProperty(value = "下级")
    private List<OperHomeDTO> children = Lists.newArrayList();

    public OperHomeDTO() {
    }

    public OperHomeDTO(Long id, Long parentId, String name, Long newBingingPatientNum, Long recomNum, Long saleNum, Long allBingingPatientNum, Boolean hasRepresent) {
        this.id = id;
        this.parentId = parentId;
        this.name = name;
        this.newBingingPatientNum = newBingingPatientNum;
        this.recomNum = recomNum;
        this.saleNum = saleNum;
        this.allBingingPatientNum = allBingingPatientNum;
        this.hasRepresent = hasRepresent;
    }
}