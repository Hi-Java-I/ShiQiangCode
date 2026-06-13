package com.naiterui.ehp.bs.cms.modules.doctorLabel.job;

import com.naiterui.ehp.bs.cms.common.enums.LabelEnum;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.request.LabelJobRequest;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.service.DoctorLabelService;
import com.xxl.job.core.biz.model.ReturnT;
import com.xxl.job.core.context.XxlJobHelper;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2022/1/18
 */
@Slf4j
public class DoctorLabelJob {

    @Autowired
    private DoctorLabelService doctorLabelService;

    /**
     * 尾部/腰部/头部/名医医生标签数据 dl_doctor_sales
     * @return
     */
    @XxlJob("startLabelSalesMonth")
    public ReturnT<String> startLabelSalesMonth() {
        XxlJobHelper.log("xxl-job, startLabelSalesMonth start.");
        LabelJobRequest labelJobRequest = new LabelJobRequest();
        labelJobRequest.setLabelType(LabelEnum.LabelTypeEnum.MONTH.getLabelType());
        labelJobRequest.setTableNameType(LabelEnum.LabelTableTypeEnum.DL_DOCTOR_SALES.getTableNameType());
        labelJobRequest.setLabelName("尾部/腰部/头部/名医医生标签");
        doctorLabelService.startProcessLabel(labelJobRequest);
        XxlJobHelper.log("xxl-job, startLabelSalesMonth end.");
        return ReturnT.SUCCESS;
    }

    /**
     * 跑方率高医生 dl_doctor_con_rate
     * @return
     */
    @XxlJob("startLabelConRateMonth")
    public ReturnT<String> startLabelConRateMonth() {
        XxlJobHelper.log("xxl-job, startLabelConRateMonth start.");
        LabelJobRequest labelJobRequest = new LabelJobRequest();
        labelJobRequest.setLabelType(LabelEnum.LabelTypeEnum.MONTH.getLabelType());
        labelJobRequest.setTableNameType(LabelEnum.LabelTableTypeEnum.DL_DOCTOR_CON_RATE.getTableNameType());
        labelJobRequest.setLabelName(LabelEnum.DoctorLabelEnum.CONVERSION.getMsg());
        doctorLabelService.startProcessLabel(labelJobRequest);
        XxlJobHelper.log("xxl-job, startLabelConRateMonth end.");
        return ReturnT.SUCCESS;
    }

    /**
     * 不活跃医生 dl_inactive_doctor
     * @return
     */
    @XxlJob("startLabelInactiveDay")
    public ReturnT<String> startLabelInactiveDay() {
        XxlJobHelper.log("xxl-job, startLabelInactiveDay start.");
        LabelJobRequest request = new LabelJobRequest();
        request.setLabelType(LabelEnum.LabelTypeEnum.TODAY.getLabelType());
        request.setTableNameType(LabelEnum.LabelTableTypeEnum.DL_INACTIVE_DOCTOR.getTableNameType());
        request.setLabelName(LabelEnum.DoctorLabelEnum.INACTIVE.getMsg());
        doctorLabelService.startProcessLabel(request);
        XxlJobHelper.log("xxl-job, startLabelInactiveDay end.");
        return ReturnT.SUCCESS;
    }

    /**
     * 需召回医生 dl_need_recall_doctor
     * @return
     */
    @XxlJob("startLabelRecallDay")
    public ReturnT<String> startLabelRecallDay() {
        XxlJobHelper.log("xxl-job, startLabelRecallDay start.");
        LabelJobRequest request = new LabelJobRequest();
        request.setLabelType(LabelEnum.LabelTypeEnum.TODAY.getLabelType());
        request.setTableNameType(LabelEnum.LabelTableTypeEnum.DL_NEED_RECALL_DOCTOR.getTableNameType());
        request.setLabelName(LabelEnum.DoctorLabelEnum.RECALL.getMsg());
        doctorLabelService.startProcessLabel(request);
        XxlJobHelper.log("xxl-job, startLabelRecallDay end.");
        return ReturnT.SUCCESS;
    }

    /**
     * 枪手医生 dl_doctor_unit_price
     * @return
     */
    @XxlJob("startLabelGunnerMonth")
    public ReturnT<String> startLabelGunnerMonth() {
        XxlJobHelper.log("xxl-job, startLabelGunnerMonth start.");
        LabelJobRequest request = new LabelJobRequest();
        request.setLabelType(LabelEnum.LabelTypeEnum.MONTH.getLabelType());
        request.setTableNameType(LabelEnum.LabelTableTypeEnum.DL_DOCTOR_UNIT_PRICE.getTableNameType());
        request.setLabelName(LabelEnum.DoctorLabelEnum.GUNNER.getMsg());
        doctorLabelService.startProcessLabel(request);
        XxlJobHelper.log("xxl-job, startLabelGunnerMonth end.");
        return ReturnT.SUCCESS;
    }

}
