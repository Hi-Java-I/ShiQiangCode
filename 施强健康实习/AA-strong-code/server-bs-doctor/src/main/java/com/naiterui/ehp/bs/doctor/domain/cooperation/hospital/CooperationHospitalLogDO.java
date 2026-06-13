package com.naiterui.ehp.bs.doctor.domain.cooperation.hospital;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * @author lsx
 * @date 2024/03/19 14:40
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@TableName("cooperation_hospital_log")
public class CooperationHospitalLogDO implements Serializable {
    private static final long serialVersionUID = 72351581788830463L;

    /**
     * 主键
     **/
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 合作模式 0-医院合作 1-科室合作 2-个人合作
     */
    private Integer configType;

    /**
     * 操作类型：0-点击编辑 1-点击预览
     */
    private Integer optType;

    /**
     * 真实医院 id
     */
    private Long realHospitalId;

    /**
     * 操作数据json
     */
    private String optStr;

    /**
     * 操作人
     */
    private Long createdBy;

    /**
     * 操作时间
     */
    private LocalDateTime createdAt;


}
