package com.naiterui.ehp.bs.doctor.domain.cooperation.hospital;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Created by IntelliJ IDEA
 * User: Administrator
 * Date: 2024/6/28
 * Time: 13:59
 * @author Administrator
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@TableName("cooperation_hospital_config_dict")
public class CooperationHospitalServiceConfigDictDO implements Serializable {

    /**
     * 主键
     **/
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 字典类型
     */
    private String dictType;

    /**
     * 字典编码
     */
    private String dictCode;

    /**
     * 字段名称
     */
    private String dictName;

    /**
     * 字典排序
     */
    private Integer dictSort;

    /**
     * 版本号
     */
    private Integer version;

    /**
     * 标记状态
     */
    private Integer delFlag;

    /**
     * 操作人
     */
    private Long createdBy;

    /**
     * 操作时间
     */
    private LocalDateTime createdAt;

    /**
     * 操作人
     */
    private Long changedBy;

    /**
     * 操作时间
     */
    private LocalDateTime changedAt;
}
