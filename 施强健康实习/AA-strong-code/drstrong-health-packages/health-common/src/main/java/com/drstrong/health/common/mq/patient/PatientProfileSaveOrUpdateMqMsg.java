package com.drstrong.health.common.mq.patient;

import com.drstrong.health.common.mq.BaseMessage;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Data
@Accessors(chain = true)
@ApiModel("患者为本人的就诊人保存或更新MQ消息")
public class PatientProfileSaveOrUpdateMqMsg extends BaseMessage {

    @ApiModelProperty("ucPatientId")
    private Long ucPatientId;

    @ApiModelProperty("ucPatientId")
    private List<Long> ucPatientIds = new ArrayList<>();

    @ApiModelProperty("患者数据实体类  当有值时  不通过mq异步  直接同步更新")
    public PatientSynSimpleEntity patientSynSimple;

    public void init() {
        if (ucPatientIds == null) {
            ucPatientIds = new ArrayList<>();
        }
        if (ucPatientId != null) {
            ucPatientIds.add(ucPatientId);
        }
        ucPatientIds = ucPatientIds.stream().filter(ucPatientId -> ucPatientId != null && ucPatientId > 0).distinct().collect(Collectors.toList());
    }

    /**
     * 重写set方法
     */
    public PatientProfileSaveOrUpdateMqMsg setUcPatientId(Long ucPatientId) {
        this.ucPatientId = ucPatientId;
        init();
        return this;
    }

    /**
     * 重写set方法
     */
    public PatientProfileSaveOrUpdateMqMsg setUcPatientIds(List<Long> ucPatientIds) {
        this.ucPatientIds = ucPatientIds;
        init();
        return this;
    }

}
