/*
package com.drstrong.health.im.mq.msg;

import com.drstrong.health.common.mq.support.IMqMessage;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

*/
/**
 * @author xushaohua
 * @date 2021/11/10 16:24
 *//*

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AssistantSwitchMqMsg implements IMqMessage {

    */
/**
     * 群组ids
     *//*

    private List<String> groupIds;

    */
/**
     * 医生ucId
     *//*

    private Long ucDoctorId;

    */
/**
     * 医助id
     *//*

    private Long assistantId;

    @Override
    public String getSerialNumber() {
        return String.valueOf();
    }
}
*/
