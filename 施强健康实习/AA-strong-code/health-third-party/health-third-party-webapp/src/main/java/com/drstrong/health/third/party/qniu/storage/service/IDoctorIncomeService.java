package com.drstrong.health.third.party.qniu.storage.service;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.third.party.model.esign.asign.request.AddSignerRequest;
import com.drstrong.health.third.party.model.esign.asign.request.AsignNotifyResultRequest;
import com.drstrong.health.third.party.model.esign.asign.request.CeateEsignRequest;
import com.drstrong.health.third.party.model.esign.asign.request.CreateContractRequest;
import org.springframework.web.multipart.MultipartFile;

/**
 * @author lishixaun@cnstrong.cn
 * @since 2022/9/18
 */
public interface IDoctorIncomeService {


    Result<String> uploadDoctorIncome(MultipartFile file, Integer year, Integer month, Integer modelType);

}
