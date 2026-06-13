package com.naiterui.ehp.bs.patient.service.impl;

import java.io.IOException;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.http.HttpStatus;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.task.TaskExecutor;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import org.slf4j.LoggerFactory;
import com.naiterui.common.redis.RedisUtil;
import com.naiterui.ehp.bp.utils.beans.JacksonMapper;
import com.naiterui.ehp.bp.utils.net.HttpClientUtil;
import com.naiterui.ehp.bs.patient.prodocl.PatienCaseDTO;
import com.naiterui.ehp.bs.patient.service.IAsyRecordService;
import com.naiterui.ehp.bs.patient.utils.ConfigKeyUtil;
import com.naiterui.ehp.bs.patient.utils.constants.PatientConstant;
import com.naiterui.ehp.bs.patient.vo.index.RecordIndexVo;

@Service
public class AsyRecordServiceImpl implements IAsyRecordService {
    private static final Logger LOGGER = LoggerFactory.getLogger(AsyRecordServiceImpl.class);

    private static final String ADD_URL = ConfigKeyUtil.getString(PatientConstant.RECORD_INDEX_ADD_URL);
    private static final String DEL_URL = ConfigKeyUtil.getString(PatientConstant.RECORD_INDEX_DEL_URL);
    @Autowired
    private TaskExecutor taskExecutor;

    /**
     * 添加病例到搜索服务
     * @Author YongYang
     * @Date 2017年6月15日
     * @since 1.0.0
     * @param recordIndex
     * @see com.naiterui.ehp.bs.patient.service.IAsyRecordService#add(com.naiterui.ehp.bs.patient.vo.index.RecordIndexVo)
     */
    @Override
    public void addToRecord(final RecordIndexVo recordIndex) {
        this.taskExecutor.execute(new Runnable() {
            @Override
            public void run() {
                addOrUpdate(recordIndex);
            }
        });
    }

    /**
     * 更新病例到搜索服务
     * @Author YongYang
     * @Date 2017年6月15日
     * @since 1.0.0
     * @param recordIndexVo
     * @see com.naiterui.ehp.bs.patient.service.IAsyRecordService#update(com.naiterui.ehp.bs.patient.vo.index.RecordIndexVo)
     */
    @Override
    public void updateToRecord(final RecordIndexVo recordIndex) {
        this.taskExecutor.execute(new Runnable() {
            @Override
            public void run() {
                addOrUpdate(recordIndex);
            }
        });
    }

    /**
     * 删除病例
     * @Author YongYang
     * @Date 2017年6月15日
     * @since 1.0.0
     * @param uuid
     * @param source
     * @see com.naiterui.ehp.bs.patient.service.IAsyRecordService#delToRecord(java.lang.String,
     *      java.lang.Integer)
     */
    @Override
    public void delToRecord(final String uuid, final Integer source) {
        this.taskExecutor.execute(new Runnable() {
            @Override
            public void run() {
                del(uuid, source);
            }
        });
    }

    /**
     * 添加、修改请求处理
     * AsyRecordServiceImpl.AddOrUpdate()
     * @Author YongYang
     * @Date 2017年6月15日
     * @since 1.0.0
     * @param recordIndex
     */
    public void addOrUpdate(RecordIndexVo recordIndex) {
        // 推搜索服务
        List<RecordIndexVo> recordIndexs = new ArrayList<>();
        recordIndexs.add(recordIndex);
        String body = "";
        try {
            body = JacksonMapper.toJson(recordIndexs);
        } catch (JsonProcessingException e1) {
            e1.printStackTrace();
        }
        LOGGER.info("【上行】：{}", body);
        HttpClientUtil.HttpVO response = HttpClientUtil.doPost(ADD_URL, body);
        LOGGER.info("【下行】：{}", response);

        // 请求失败
        if (null == response || response.getStatus() != HttpStatus.SC_OK) {
            // 入REDIS队列
            pushPtRecord(recordIndex, PatienCaseDTO.ADD_OR_UPDATE);
            return;
        }

        String data = response.getData();
        JsonNode node = null;
        try {
            node = JacksonMapper.toNode(data);
        } catch (IOException e) {
            pushPtRecord(recordIndex, PatienCaseDTO.ADD_OR_UPDATE);
            return;
        }
        // 判断业务状态
        JsonNode code = node.get("code");
        if (code == null || code.intValue() != 0) {
            pushPtRecord(recordIndex, PatienCaseDTO.ADD_OR_UPDATE);
            return;
        }

    }

    /**
     * 删除的处理
     * AsyRecordServiceImpl.AddOrUpdate()
     * @Author YongYang
     * @Date 2017年6月15日
     * @since 1.0.0
     * @param recordIndex
     */
    public void del(String uuid, Integer source) {
        RecordIndexVo recordIndex = new RecordIndexVo();
        recordIndex.setUuid(uuid);
        recordIndex.setSource(source);

        Map<String, String> params = new HashMap<>();
        params.put("uuid", uuid);
        params.put("source", source + "");
        LOGGER.info("【上行】：{\"uuid\":{},\"source\":{}}", uuid, source);
        HttpClientUtil.HttpVO response = HttpClientUtil.doMapParamPost(DEL_URL, params);
        LOGGER.info("【下行】：{}", response);

        // 请求失败
        if (null == response || response.getStatus() != HttpStatus.SC_OK) {
            pushPtRecord(recordIndex, PatienCaseDTO.DEL);
            return;
        }

        String data = response.getData();
        JsonNode node = null;
        try {
            node = JacksonMapper.toNode(data);
        } catch (IOException e) {
            pushPtRecord(recordIndex, PatienCaseDTO.DEL);
            return;
        }
        // 判断业务状态
        JsonNode code = node.get("code");
        if (code == null || code.intValue() != 0) {
            pushPtRecord(recordIndex, PatienCaseDTO.DEL);
            return;
        }

    }

    /**
     * 推失败记录到REDIS
     * AsyRecordServiceImpl.pushRecord()
     * @Author YongYang
     * @Date 2017年6月17日
     * @since 1.0.0
     * @param recordIndex
     */
    public void pushPtRecord(RecordIndexVo recordIndex, Integer type) {
        PatienCaseDTO patienCaseDTO = new PatienCaseDTO();
        patienCaseDTO.setRecordIndex(recordIndex);
        patienCaseDTO.setType(type);
        String value = null;
        try {
            value = JacksonMapper.toJson(patienCaseDTO);
        } catch (JsonProcessingException e) {
            LOGGER.error("pushPtRecord patientRecor json exp:{}", recordIndex,e);
        }
        LOGGER.info("pushPtRecord patientRecor json{}", value);
        RedisUtil.listOps().rpush(PatientConstant.PT_RECORD_KEY, value);
    }

    /**
     * 添加失败诊疗记录
     * @Author YongYang
     * @Date 2017年6月17日
     * @since 1.0.0
     * @see com.naiterui.ehp.bs.patient.service.IAsyRecordService#addFaildRecord()
     */
    @Override
    public void addFaildRecord() {
        // 获取队列长度
        Long len = RedisUtil.listOps().llen(PatientConstant.PT_RECORD_KEY);
        LOGGER.info("{} len:{}", PatientConstant.PT_RECORD_KEY, len);
        for (int i = 0; i < len; i++) {
            String reString = RedisUtil.listOps().lpop(PatientConstant.PT_RECORD_KEY);
            LOGGER.info("{} reString:{}", PatientConstant.PT_RECORD_KEY, reString);
            PatienCaseDTO patienCaseDTO = null;
            try {
                patienCaseDTO = JacksonMapper.toObj(reString, PatienCaseDTO.class);
            } catch (IOException e) {
                LOGGER.error("addFaildRecord patientRecordDTO json exp:" + reString,e);
                e.printStackTrace();
                continue;
            }
            if (patienCaseDTO == null) {
                LOGGER.error("addFaildRecord patientRecordDTO exp:" + reString);
                continue;
            }
            RecordIndexVo recordIndex = patienCaseDTO.getRecordIndex();
            Integer type = patienCaseDTO.getType();
            if (type == PatienCaseDTO.ADD_OR_UPDATE) {
                addOrUpdate(recordIndex);
            } else {
                String uuid = recordIndex.getUuid();
                Integer source = recordIndex.getSource();
                del(uuid, source);
            }

        }

    }

}
