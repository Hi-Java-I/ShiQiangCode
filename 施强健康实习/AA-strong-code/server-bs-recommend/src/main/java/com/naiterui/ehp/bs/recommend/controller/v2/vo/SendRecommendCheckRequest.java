package com.naiterui.ehp.bs.recommend.controller.v2.vo;

import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2024/3/27 14:38
 */
@Data
public class SendRecommendCheckRequest implements Serializable {
    private Long recommendId;

    private Integer prescriptionNum;

    @ApiModelProperty(value = "药品")
    private List<WesternMedicineDTO> westernMedicineDTOList;

    @ApiModelProperty("协定方关联请求")
    private List<ProtocolPrescriptionDTO> protocolPrescriptionDTOList;

    public String getWestCode() {
        return westernMedicineDTOList.stream().sorted(Comparator.comparing(WesternMedicineDTO::getMedicineId)).map(x -> String.format("%s-%s-%s-%s", x.getMedicineId(), x.getMedicineNum(), x.getMedicineCycle(), x.getMedicineCycleUnit())).collect(Collectors.joining(";"));
    }

    public String getProtocolCode() {
        return protocolPrescriptionDTOList.stream().sorted(Comparator.comparing(ProtocolPrescriptionDTO::getPrescriptionSn)).map(x -> String.format("%s-%s", x.getPrescriptionSn(), x.getMedicineNum())).collect(Collectors.joining(";"));
    }

//    public static void main(String[] args) {
//        SendRecommendCheckRequest sendRecommendCheckRequest = new SendRecommendCheckRequest();
//        sendRecommendCheckRequest.setRecommendId(123213L);
//        sendRecommendCheckRequest.setPrescriptionNum(12);
//
//
//        WesternMedicineDTO westernMedicineDTO = new WesternMedicineDTO();
//        westernMedicineDTO.setMedicineId(1232L);
//        westernMedicineDTO.setMedicineNum(2);
//        westernMedicineDTO.setMedicineCycle(BigDecimal.TEN);
//        westernMedicineDTO.setMedicineCycleUnit("天");
//        sendRecommendCheckRequest.setWesternMedicineDTOList(Arrays.asList(westernMedicineDTO));
//
//        ProtocolPrescriptionDTO protocolPrescriptionDTO = new ProtocolPrescriptionDTO();
//        protocolPrescriptionDTO.setPrescriptionSn("XZsdsadas");
//        protocolPrescriptionDTO.setMedicineNum(2);
//        protocolPrescriptionDTO.setMedicineCycle(BigDecimal.TEN);
//        protocolPrescriptionDTO.setMedicineCycleUnit("天");
//        sendRecommendCheckRequest.setProtocolPrescriptionDTOList(Arrays.asList(protocolPrescriptionDTO));
//
//        System.out.println(JSON.toJSONString(sendRecommendCheckRequest));
//    }

}
