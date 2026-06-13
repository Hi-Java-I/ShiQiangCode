package com.naiterui.ehp.bs.cms.modules.baseSales.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import java.util.Date;
import com.baomidou.mybatisplus.annotation.TableId;
import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * 基础销售额导入信息表
 * </p>
 *
 * @author liping
 * @since 2023-02-08
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("base_sales_import")
public class BaseSalesImportEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * ERP编号
     */
    private String erpId;

    /**
     * 基础销售额
     */
    private String baseSales;

    /**
     * 基础销售额类型：1-个人，2-部门
     */
    private Boolean baseSalesType;

    /**
     * 部门编号（导入部门负责人基础销售额才有）
     */
    private String deptCode;

    /**
     * 部门名称（导入部门负责人基础销售额才有）
     */
    private String deptName;

    /**
     * 批次号
     */
    private String excelBatchId;

    /**
     * 行号
     */
    private Integer lineId;

    /**
     * 校验结果标识 0-失败，1-成功
     */
    private Integer checkType;

    /**
     * 校验结果信息
     */
    private String checkResult;

    /**
     * 导入结果 0-失败，1-成功，2-未导入
     */
    private Integer importResultType;

    /**
     * 导入结果信息
     */
    private String importResult;

    /**
     * 修改人
     */
    private String changedBy;

    /**
     * 修改时间
     */
    private Date changedAt;

    /**
     * 创建人
     */
    private String createdBy;

    /**
     * 创建时间
     */
    private Date createdAt;


}
