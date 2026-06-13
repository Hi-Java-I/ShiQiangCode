package com.naiterui.ehp.bs.cms.modules.doctorLabel.entity;

import java.math.BigDecimal;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import java.util.Date;
import com.baomidou.mybatisplus.annotation.TableId;
import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * 跑方率高医生，上个月转化率低于30%
 * </p>
 *
 * @author liping
 * @since 2022-01-18
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("dl_doctor_con_rate")
public class DlDoctorConRateEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
      @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 转化率
     */
    private BigDecimal conRate;

    /**
     * 标签id
     */
    private String labelId;

    /**
     * 医生id
     */
    private Long doctorId;

    /**
     * 获得标签日期: 2021-07-21
     */
    private Date labelDate;

    /**
     * 创建时间
     */
    private Date createdAt;


}
