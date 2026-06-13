package com.naiterui.ehp.bs.patient.validation;

import com.naiterui.ehp.bp.domain.ConsultBill;
import com.naiterui.ehp.bs.patient.exception.ExceptionCodes;
import com.naiterui.ehp.bs.patient.utils.exception.PatientBusinessException;

/**
 * 账单信息校验工具类
 * @author Amber
 * @since 1.0.0
 */
public class ConsultBillVaidation {
    /**
     * 账单是否存在
     * ConsultBillVaidation.existValidate()
     * @Author Amber
     * @Date 2016年2月27日
     * @since 1.0.0
     * @param bill
     * @throws PatientBusinessException
     */
    public static void existValidate(ConsultBill bill) throws PatientBusinessException {
        if (bill == null || bill.getId() == null) {
            throw new PatientBusinessException(ExceptionCodes.BILL_NOT_EXIST);
        }
    }

    /**
     * 未支付状态校验，已支付的账单返回异常
     * ConsultBillVaidation.nopayValidate()
     * @Author Amber
     * @Date 2016年2月27日
     * @since 1.0.0
     * @param bill
     * @throws PatientBusinessException
     */
    public static void nopayValidate(ConsultBill bill) throws PatientBusinessException {
        if (bill.getPayStatus() == ConsultBill.PAY_STATUS_PAID) {
            throw new PatientBusinessException(ExceptionCodes.BILL_HAVE_PAID);
        }
    }

}
