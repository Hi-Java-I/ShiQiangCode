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
 * 枪手医生，上个月，客单价≥2000的医生
 * </p>
 *
 * @author liping
 * @since 2022-01-18
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("dl_doctor_unit_price")
public class DlDoctorUnitPriceEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
      @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 客单价
     */
    private BigDecimal unitPrice;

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
