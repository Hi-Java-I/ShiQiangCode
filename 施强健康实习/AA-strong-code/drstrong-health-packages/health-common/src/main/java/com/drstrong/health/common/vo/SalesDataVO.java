package com.drstrong.health.common.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
@ApiModel(value = "销售数据VO")
public class SalesDataVO {
    @ApiModelProperty("id类型 1:部门 2:BD 3:医生")
    private Integer idType;
    @ApiModelProperty("组织部门id")
    private Long hId;
    @ApiModelProperty("组织人员/部门")
    private String hName;
    @ApiModelProperty("销售额")
    private BigDecimal sales;
    @ApiModelProperty("新特药销售额")
    private BigDecimal spSales;
    @ApiModelProperty("辅助品销售额")
    private BigDecimal hlSales;
    @ApiModelProperty("主推健康用品销售额")
    private BigDecimal mainHlSales;
    @ApiModelProperty("常规健康用品销售额")
    private BigDecimal routineHlSales;
    @ApiModelProperty("中药销售额")
    private BigDecimal cnSales;
    @ApiModelProperty("常用药销售额")
    private BigDecimal usSales;
    @ApiModelProperty("聊天数")
    private Integer interviewCnt;
    @ApiModelProperty("服务数（全病程5.1改为处方数）")
    private BigDecimal recomCnt;
    @ApiModelProperty("已购服务数（全病程5.1改为已购处方数）")
    private BigDecimal buyRecomCnt;
    @ApiModelProperty("处方总价")
    private BigDecimal recomSales;
    @ApiModelProperty("已购处方总价")
    private BigDecimal buyRecomSales;
    @ApiModelProperty("转化率")
    private BigDecimal conRate;
    @ApiModelProperty("客单价")
    private BigDecimal unitPrice;
    @ApiModelProperty("已购客单价")
    private BigDecimal buyUnitPrice;
    @ApiModelProperty("新增患者数（全病程5.1不展示，移动至服务数据展示，后续迭代可取消相关查询逻辑）")
    private Integer patientCnt;
    @ApiModelProperty("患者沟通数")
    private Integer chatCnt;

    @ApiModelProperty("新增客户数（全病程5.1不展示，移动至服务数据展示，后续迭代可取消相关查询逻辑）")
    private Integer authedCnt;

    @ApiModelProperty("聊天费")
    private BigDecimal interviewSales;

    @ApiModelProperty("已退服务数")
    private Integer cancelCnt;
    @ApiModelProperty("部分退服务数")
    private Integer partCancelCnt;

    @ApiModelProperty("推荐处方无修改开具数")
    private Integer recomNotModifyCnt;
    @ApiModelProperty("推荐处方修改开具数")
    private Integer recomModifyCnt;
    @ApiModelProperty("推荐处方无修改购买数")
    private Integer recomNotModifyBuyCnt;
    @ApiModelProperty("推荐处方修改购买数")
    private Integer recomModifyBuyCnt;
    @ApiModelProperty("推荐处方无修改开具金额")
    private BigDecimal recomNotModifyAmount;
    @ApiModelProperty("推荐处方修改开具金额")
    private BigDecimal recomModifyAmount;
    @ApiModelProperty("推荐处方无修改购买金额")
    private BigDecimal recomNotModifySales;
    @ApiModelProperty("推荐处方修改购买金额")
    private BigDecimal recomModifySales;

    @ApiModelProperty("当期推荐处方无修改销售额")
    private BigDecimal recomNotModifyXtyISales;

    @ApiModelProperty("销售代表id,组织架构id拼接")
    private String content;

    @ApiModelProperty("医生是否被收藏 0:被收藏 1:未被收藏")
    private Integer doctorBookFlag;

    @ApiModelProperty("销量")
    private BigDecimal salesCnt;
    @ApiModelProperty("临观处方线上结算数")
    private Integer recomAccountOnlineCnt;
    @ApiModelProperty("临观处方线下结算数")
    private Integer recomAccountOfflineCnt;
}
