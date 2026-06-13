package com.naiterui.ehp.bs.cms.modules.maintain.po;

import com.drstrong.health.mybatis.crypt.EncryptField;
import lombok.Data;

/**
 * @Auther: lw
 * @Date: 2020/5/20
 * @Description:
 */
@Data
public class ExcelDoctorPO {
    private Long id;
    @EncryptField
    private String phone;
}