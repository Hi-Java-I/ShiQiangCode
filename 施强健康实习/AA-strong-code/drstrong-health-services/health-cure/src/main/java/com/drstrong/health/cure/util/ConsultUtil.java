package com.drstrong.health.cure.util;

import cn.hutool.core.util.ObjectUtil;
import com.drstrong.health.cure.entity.ConsultReservationInfo;
import com.drstrong.health.cure.properties.ConsultReservationProperties;
import io.swagger.models.auth.In;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;


@Slf4j
@Component
public class ConsultUtil {

    @Resource
    private ConsultReservationProperties consultReservationProperties;


    /**
     * 校验视频问诊是否失效（realStartTime距离当前时间大于6秒则返回true）
     *
     * @param reservationInfo 预约信息
     * @param time            当前时间（入参保留，若无需外部传参可改为LocalDateTime.now()）
     * @return 大于6秒返回true，否则false
     */
    public static Boolean checkVideoConsultEffective(ConsultReservationInfo reservationInfo, LocalDateTime time, Integer duration) {
        if (reservationInfo.getRealStartTime() != null && ObjectUtil.equals(reservationInfo.getCommunicationStatus(), 1)) {
            //直接判断：realStartTime到当前时间的秒数差 > 6秒
            if (ChronoUnit.SECONDS.between(reservationInfo.getRealStartTime(), time) > duration) {
                return Boolean.TRUE;
            }
        }
        return Boolean.FALSE;
    }

}
