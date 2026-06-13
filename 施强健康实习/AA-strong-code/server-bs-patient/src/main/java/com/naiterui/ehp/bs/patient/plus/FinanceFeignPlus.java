package com.naiterui.ehp.bs.patient.plus;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.finance.model.request.EffectiveScanSaveRequest;
import com.drstrong.health.finance.model.request.SunshineScanEffectiveRequest;
import com.drstrong.health.finance.remote.api.DoctorSunshineIncomeRemoteApi;
import com.drstrong.health.finance.remote.api.EffectiveScanRemoteApi;
import com.drstrong.health.finance.remote.api.MyIncomeRemoteApi;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2023/11/11 11:18
 */
@Component
@Slf4j
public class FinanceFeignPlus {
    @Resource
    private MyIncomeRemoteApi myIncomeRemoteApi;

    @Resource
    private DoctorSunshineIncomeRemoteApi doctorSunshineIncomeRemoteApi;

    @Resource
    private EffectiveScanRemoteApi effectiveScanRemoteApi;


    public void scanInit(SunshineScanEffectiveRequest sunshineScanEffectiveRequest) {
        if (null == sunshineScanEffectiveRequest) {
            return;
        }

        try {
            log.info("扫码医生初始化参数，param:{}", sunshineScanEffectiveRequest);
            doctorSunshineIncomeRemoteApi.scanInit(sunshineScanEffectiveRequest);
        } catch (Exception e) {
            log.info("初始化模式二医生扫码失败", e);
        }
    }

    public void effectiveScanInit(EffectiveScanSaveRequest request) {
        if (null == request) {
            return;
        }

        try {
            log.info("全病程优化一期存储扫码信息，param:{}", request);
            effectiveScanRemoteApi.scanInit(request);
        } catch (Exception e) {
            log.info("全病程优化一期存储扫码信息", e);
        }
    }


    public void scanEffective(SunshineScanEffectiveRequest sunshineScanEffectiveRequest) {
        if (null == sunshineScanEffectiveRequest) {
            return;
        }

        try {
            log.info("扫码医生初始化参数，param:{}", sunshineScanEffectiveRequest);
            doctorSunshineIncomeRemoteApi.scanEffective(sunshineScanEffectiveRequest);
        } catch (Exception e) {
            log.info("生效模式二医生扫码失败", e);
        }
    }

    public Boolean judgeIsModelTwo(Long ucDoctorId) {
        if (null == ucDoctorId) {
            return false;
        }

        try {
            Result<Boolean> result = myIncomeRemoteApi.judgeIsModelTwo(ucDoctorId);
            if (null != result && result.isSuccess()) {
                return result.getData();
            }
        } catch (Exception e) {
            log.info("校验是否为模式二医生失败", e);
        }

        return false;
    }

    public void effectiveScan(SunshineScanEffectiveRequest sunshineScanEffectiveRequest) {
        if (null == sunshineScanEffectiveRequest) {
            return;
        }

        try {
            log.info("扫码医生初始化参数，param:{}", sunshineScanEffectiveRequest);
            doctorSunshineIncomeRemoteApi.scanInit(sunshineScanEffectiveRequest);
        } catch (Exception e) {
            log.info("初始化模式二医生扫码失败", e);
        }
    }

}
