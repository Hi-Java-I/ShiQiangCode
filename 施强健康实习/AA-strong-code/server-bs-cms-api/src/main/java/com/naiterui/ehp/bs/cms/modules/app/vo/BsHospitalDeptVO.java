package com.naiterui.ehp.bs.cms.modules.app.vo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * 66 医院 部门 关联表
 * </p>
 *
 * @author cf
 * @since 2022-09-20
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("bs_hospital_dept")
public class BsHospitalDeptVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 医院id
     */
    private Long hospitalId;

    /**
     *  医院名字
     */
    private String hospitalName;


    /**
     * 医生数量
     */
    private Integer doctorCount;


    /**
     * 部门id
     */
    private Long deptId;


    /**
     * 部门名字
     */
    private String deptName;


    /**
     * 创建时间
     */
    private Date createdAt;


    /**
     * 操作人
     */
    private String operationName;



    /**
     * 创建人
     */
    private Long createdBy;

    /**
     * 修改时间
     */
    private Date changedAt;

    /**
     * 修改人
     */
    private Long changedBy;

    /**
     * 乐观锁
     */
    private Integer version;

    /**
     * 删除标记：0-未删除，1-已删除
     */
    @TableLogic
    private Integer deleteFlag;

    private Integer pageSize;

    private Integer currPage;


}
