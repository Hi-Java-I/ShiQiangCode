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
 * Time: 14:57
 * @author Administrator
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder(toBuilder = true)
@TableName("cooperation_hospital_data_config")
public class CooperationHospitalDataConfigDO implements Serializable {

    /**
     * 主键
     **/
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 合作医院配置表关联id
     */
    private Long configId;

    /**
     * 合作模式 0-医院合作 1-科室合作 2-个人合作
     */
    private Integer configType;

    /**
     * 科室id
     */
    private Long departmentId;

    /**
     * 数据指标配置
     */
    private String normDataConfigJson;

    /**
     * 使用类型 启用状态 0：已停用,1:已启用
     */
    private Integer useType;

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
