package com.drstrong.health.user.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import java.time.LocalDateTime;
import java.io.Serializable;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * 医院表
 * </p>
 *
 * @author zhaoyingjie@cnstrong.cn
 * @since 2021-09-24
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("dr_hospital")
public class DrHospitalEntity implements Serializable {
    private static final long serialVersionUID = 1511622627012934318L;

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 城市ID
     */
    private Integer cityId;

    /**
     * 医院名称
     */
    private String name;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 创建人
     */
    private String createdBy;

    /**
     * 修改时间
     */
    private LocalDateTime changedAt;

    /**
     * 修改人
     */
    private String changedBy;

    /**
     * 地址信息
     */
    private String address;

    /**
     * 级别
     */
    private String level;

    private String phone;

    /**
     * 特色专科
     */
    private String specDepartment;

    /**
     * 主要设备
     */
    private String equipment;

    /**
     * 网址
     */
    private String website;

    /**
     * 巴士路线
     */
    private String busRoute;

    /**
     * 等级类型 0：无；1：一级甲等；2：一级乙等；3：一级丙等；4：二级甲等；5：二级乙等；6：二级丙等；7：三甲特等；8：三级甲等；9：三级乙等；10：三级丙等
     */
    private Integer levelType;

    /**
     * 屏蔽状态 0：正常；1：屏蔽
     */
    private Integer hide;
    /**
     * HIS对接情况
     */
    private String hisIntegrations;


}
