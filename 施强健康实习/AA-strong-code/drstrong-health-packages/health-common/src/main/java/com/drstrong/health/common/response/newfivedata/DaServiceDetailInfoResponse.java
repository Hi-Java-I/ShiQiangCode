package com.drstrong.health.common.response.newfivedata;

import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.vo.workBench.DaServiceObjectInfoVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Optional;

/**
 * @author cjh
 * @date 2024/11/16$ 16:13$
 * @description:
 */
@Data
@ApiModel("新五项数据-医助服务数据")
public class DaServiceDetailInfoResponse {

    @ApiModelProperty("BD服务医生次数")
    private Integer bdServiceDoctorCnt;

    @ApiModelProperty("患者工单数")
    private Integer bdPatientWorkOrderCnt;

    @ApiModelProperty("患者私聊小结数")
    private Integer patientChatSummaryCnt;

    @ApiModelProperty("拜访数")
    private Integer visitsCnt;

    @ApiModelProperty("陪诊数")
    private Integer accompanyConsultCnt;

    @ApiModelProperty("健管服务医生次数")
    private Integer daServiceDoctorCnt;

    @ApiModelProperty("健管患者工单数")
    private Integer daPatientWorkOrderCnt;

    @ApiModelProperty("医生工单数")
    private Integer doctorWorkOrderCnt;

    @ApiModelProperty("服务对象用户分页")
    private PageResult<DaServiceObjectInfoVO> serviceObjectDataList;

    @ApiModelProperty("bd服务医生")
    private BdServiceDoctor bdServiceDoctor;

    @ApiModelProperty("bd服务医生")
    private BdServicePatient bdServicePatient;

    @ApiModelProperty("健管服务医生")
    private DaServiceDoctor daServiceDoctor;

    @ApiModelProperty("健管服务患者")
    private DaServicePatient daServicePatient;


    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BdServiceDoctor {

        @ApiModelProperty("医生工单数")
        private Integer doctorWorkOrderCnt;

        @ApiModelProperty("沟通数")
        private Integer communicatCnt;

        @ApiModelProperty("其他数")
        private Integer other;

        @ApiModelProperty("总数")
        private Integer total;

        public Integer getTotal() {
            return Optional.ofNullable(this.doctorWorkOrderCnt).orElse(0) +
                    Optional.ofNullable(this.communicatCnt).orElse(0) +
                    Optional.ofNullable(this.other).orElse(0);
        }
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BdServicePatient {

        @ApiModelProperty("患者工单数")
        private Integer patientWorkOrderCnt;

        @ApiModelProperty("沟通数")
        private Integer communicatCnt;

        @ApiModelProperty("主动私聊小结数")
        private Integer activeChatSummaryCnt;

        @ApiModelProperty("其他数")
        private Integer other;

        @ApiModelProperty("总数")
        private Integer total;

        public Integer getTotal() {
            return Optional.ofNullable(this.patientWorkOrderCnt).orElse(0) +
                    Optional.ofNullable(this.communicatCnt).orElse(0) +
                    Optional.ofNullable(this.other).orElse(0) +
                    Optional.ofNullable(this.activeChatSummaryCnt).orElse(0);
        }

    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DaServiceDoctor {

        @ApiModelProperty("医生工单数")
        private Integer doctorWorkOrderCnt;

        @ApiModelProperty("沟通数")
        private Integer communicatCnt;

        @ApiModelProperty("总数")
        private Integer total;

        public Integer getTotal() {
            return Optional.ofNullable(this.doctorWorkOrderCnt).orElse(0) +
                    Optional.ofNullable(this.communicatCnt).orElse(0);
        }

    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DaServicePatient {

        @ApiModelProperty("医生工单数")
        private Integer patientWorkOrderCnt;

        @ApiModelProperty("沟通数")
        private Integer communicatCnt;

        @ApiModelProperty("总数")
        private Integer total;

        public Integer getTotal() {
            return Optional.ofNullable(this.patientWorkOrderCnt).orElse(0) +
                    Optional.ofNullable(this.communicatCnt).orElse(0);
        }

    }


}
