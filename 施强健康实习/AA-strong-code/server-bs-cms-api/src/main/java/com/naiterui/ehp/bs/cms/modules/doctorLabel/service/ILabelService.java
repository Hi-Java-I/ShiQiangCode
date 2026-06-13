package com.naiterui.ehp.bs.cms.modules.doctorLabel.service;


import com.naiterui.ehp.bs.cms.modules.doctorLabel.request.LabelJobRequest;

/**
 * 医生标签生成服务类
 *
 * @author gujiadi@cnstrong.cn
 * @date 2022/1/18
 */
public interface ILabelService {

    /**
     * 处理标签生成
     *
     * @param labelJobRequest
     */
    void processStat(LabelJobRequest labelJobRequest);
}
