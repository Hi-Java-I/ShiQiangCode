package com.drstrong.ai.assistant.pojo.DO;

import cn.hutool.core.date.DateUtil;
import com.baomidou.mybatisplus.annotation.TableName;
import com.drstrong.ai.assistant.model.enums.SceneValidityEnum;
import com.drstrong.ai.assistant.model.enums.SceneValidityTypeEnum;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.util.Date;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * 医患场景DO
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 14:59 2025/7/3
 * @description ：医患场景DO
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
@TableName("ai_scene")
public class AiSceneDO extends BaseDO {

    private static final Map<String, Function<Date, Date>> timeCalculateHandlerMap = Map.of(
            SceneValidityEnum.SECOND_DAY_END.getName(), item -> DateUtil.endOfDay(DateUtil.offsetDay(item, 1)));

    /**
     * 场景编码
     */
    private String sceneCode;

    /**
     * 患者用户ID
     */
    private Long patientUserId;

    /**
     * 医生用户ID
     */
    private Long doctorUserId;

    /**
     * 场景关联业务
     */
    private String businessId;

    /**
     * 场景相关信息，json格式
     */
    private String sceneInfo;

    /**
     * service way
     */
    private String serviceWay;

    /**
     * 场景开始时间
     */
    private Date sceneStartTime;

    /**
     * 场景结束时间
     */
    private Date sceneEndTime;

    /**
     * 场景注册状态
     * @see com.drstrong.ai.assistant.model.enums.SceneStateEnum
     */
    private Integer sceneState;

    public void calculateEndTime(Integer sceneValidityType, String sceneValidity) {
        if (SceneValidityTypeEnum.SECOND_TIME.getCode().equals(sceneValidityType)) {
            Date endDate = DateUtil.offsetSecond(this.getSceneStartTime(), Integer.parseInt(sceneValidity)).toJdkDate();
            this.setSceneEndTime(endDate);
        }
        if (SceneValidityTypeEnum.SPECIAL_STRATEGY.getCode().equals(sceneValidityType)) {
            Optional.ofNullable(timeCalculateHandlerMap.get(sceneValidity))
                    .ifPresent(handler -> this.setSceneEndTime(handler.apply(this.getSceneStartTime())));
        }
    }

}
