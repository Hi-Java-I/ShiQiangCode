package com.drstrong.health.user.enums;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;

/**
 * 医生枚举类
 */
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class DoctorEnum {

    /**
     * 医生认证状态
     */
    public enum DoctorStatusEnum {

        //待审核
        PENDING_REVIEW(0),
        //审核通过
        EXAMINATION_PASSED(1),
        //审核不通过
        AUDIT_NOT_PASSED(2),
        //再次申请审核
        APPLY_FOR_REVIEW_AGAIN(3),
        //资料未提交
        INFORMATION_NOT_SUBMITTED(4),
        //资料未完善
        INFORMATION_IS_NOT_COMPLETE(5),
        ;

        private Integer doctorStatus;

        DoctorStatusEnum(Integer doctorStatus) {
            this.doctorStatus = doctorStatus;
        }

        public Integer getDoctorStatus() {
            return doctorStatus;
        }
    }

    /**
     * 医生备案状态
     */
    public enum DoctorRecordStatusEnum {
        //未申请备案
        NOT_APPLYING_FOR_FILING(0),
        //备案审核中
        UNDER_REVIEW(1),
        //备案成功
        FILING_SUCCESSFUL(2),
        //备案失败
        FILING_FAILED(3),
        ;

        private Integer recordStatus;

        DoctorRecordStatusEnum(Integer recordStatus) {
            this.recordStatus = recordStatus;
        }

        public Integer getRecordStatus() {
            return recordStatus;
        }
    }

    /**
     * 医生销售绑定状态
     */
    public enum DoctorUdStatusEnum {
        //正常
        NORMAL(0),
        //禁用
        DISABLED(1),
        //删除
        DELETE(2),
        ;

        private Integer udStatus;

        DoctorUdStatusEnum(Integer udStatus) {
            this.udStatus = udStatus;
        }

        public Integer getUdStatus() {
            return udStatus;
        }
    }

}
