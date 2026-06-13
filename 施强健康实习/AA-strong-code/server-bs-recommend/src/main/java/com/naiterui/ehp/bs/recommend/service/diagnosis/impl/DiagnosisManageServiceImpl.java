package com.naiterui.ehp.bs.recommend.service.diagnosis.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.drstrong.health.common.dto.prescription.ChineseDiagnosisDTO;
import com.drstrong.health.common.dto.prescription.DrStandardDiagnosisDTO;
import com.drstrong.health.common.exception.BusinessException;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.naiterui.ehp.bp.utils.beans.JacksonMapper;
import com.naiterui.ehp.bs.recommend.bean.DrStandardDiagnosis;
import com.naiterui.ehp.bs.recommend.enums.DiagnosisEnum;
import com.naiterui.ehp.bs.recommend.mapper.ChineseDiagnosisMapper;
import com.naiterui.ehp.bs.recommend.mapper.DrStandardDiagnosisMapper;
import com.naiterui.ehp.bs.recommend.service.IDrDiagnosisService;
import com.naiterui.ehp.bs.recommend.service.diagnosis.DiagnosisManageService;
import com.naiterui.ehp.bs.recommend.service.impl.BaseIndexService;
import com.naiterui.ehp.bs.recommend.service.impl.DrDiagnosisServiceImpl;
import com.naiterui.ehp.bs.recommend.vo.diagnosis.DiagnosisIndexVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.elasticsearch.action.admin.indices.delete.DeleteIndexRequest;
import org.elasticsearch.action.bulk.BulkRequest;
import org.elasticsearch.action.bulk.BulkResponse;
import org.elasticsearch.action.index.IndexRequest;
import org.elasticsearch.action.support.master.AcknowledgedResponse;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.common.unit.TimeValue;
import org.elasticsearch.common.xcontent.XContentType;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.io.InputStream;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author liuqiuyi
 * @date 2023/5/17 14:35
 */
@Slf4j
@Service
public class DiagnosisManageServiceImpl extends BaseIndexService implements DiagnosisManageService {

    @Resource
    IDrDiagnosisService drDiagnosisService;

    @Resource
    private ChineseDiagnosisMapper chineseDiagnosisMapper;
    @Resource
    private DrStandardDiagnosisMapper drStandardDiagnosisMapper;
    /**
     * 导入西医诊断
     *
     * @param file
     * @author liuqiuyi
     * @date 2023/5/17 14:36
     */
    @Override
    public void importWesternDiagnosis(MultipartFile file, Integer dataVersion) throws Exception {
        if (!DiagnosisEnum.checkDataVersionIsExist(dataVersion)) {
            log.info("传入的诊断版本号不存在，请检查！");
            return;
        }
        // 1、读取文件内容
        List<DrStandardDiagnosis> drStandardDiagnosisList = analysisWesternDiagnosisFile(file);
        if (CollectionUtil.isEmpty(drStandardDiagnosisList)) {
            log.info("上传的文件：{} 未解析出任何内容，不进行处理！", file.getOriginalFilename());
            return;
        }
        // 2.设置数据版本
        drStandardDiagnosisList.forEach(drStandardDiagnosis -> drStandardDiagnosis.setDataVersion(dataVersion));
        // 3.批量保存
        drDiagnosisService.batchSaveWesternDiagnosis(drStandardDiagnosisList);
    }

    /**
     * 解析西医编码的内容,直接套用之前的方法
     * <p>
     * 注意：第一行默认为表头，读取数据时将忽略第一行
     * </p>
     *
     * @author liuqiuyi
     * @date 2023/5/17 14:45
     */
    private List<DrStandardDiagnosis> analysisWesternDiagnosisFile(MultipartFile file) throws Exception {
        if (file == null) {
            log.error("file is null");
            return Lists.newArrayList();
        }
        // 读取文件到workbook,并关闭文件流
        log.info("start read file ...");
        InputStream is = file.getInputStream();
        Workbook wb = WorkbookFactory.create(is);
        is.close();

        Sheet sheet = wb.getSheetAt(0);
        // 获取文件的总行数(长度)
        int rowLength = sheet.getLastRowNum();
        List<DrStandardDiagnosis> standardDiagnosisList = new ArrayList<>(rowLength);
        // 迭代文件，读取文件内容...... 注意：第一行默认为表头，读取数据时将忽略第一行
        for (int rowNum = 1; rowNum <= rowLength; rowNum++) {
            Row row = sheet.getRow(rowNum);
            String diagCode = StrUtil.blankToDefault(row.getCell(0).getStringCellValue(), CharSequenceUtil.EMPTY);
            String diagName = StrUtil.blankToDefault(row.getCell(1).getStringCellValue(), CharSequenceUtil.EMPTY);
            if (StrUtil.isNotBlank(diagCode) && StrUtil.isNotBlank(diagName)) {
                standardDiagnosisList.add(new DrStandardDiagnosis(diagCode, diagName));
            }
        }
        log.info("end read file ... total size:{}", standardDiagnosisList.size());
        return standardDiagnosisList;
    }

    /**
     * 将最新版本的西医诊断同步到 es 中
     *
     * @param needDelOldData
     * @param syncIds
     * @author liuqiuyi
     * @date 2023/5/17 16:26
     */
    @Override
    public Set<Long> westernDiagnosisSyncToEs(Integer needDelOldData, Set<Long> syncIds) throws Exception {
        // 1.判断是否需要删除老的诊断信息
        if (Objects.equals(1, needDelOldData)) {
            log.info("开始删除西医诊断，然后重新导入....");
            deleteDiagnosisIndex(DrDiagnosisServiceImpl.INDEX_NAME);
            // 重新在 es 中生成老的诊断数据
            long count = drDiagnosisService.createStardandDiagnosisIndex();
            log.info("重新导入了老的西医诊断，共计 {} 条数据", count);
        }
        // 2.重新生成最新的西医诊断信息
        List<DrStandardDiagnosis> standardDiagnosisList;
        if (CollectionUtils.isNotEmpty(syncIds)) {
            standardDiagnosisList = drDiagnosisService.findStandardByIds(syncIds);
        } else {
            standardDiagnosisList = drDiagnosisService.queryByDataVersion(DiagnosisEnum.WESTERN_DIAGNOSIS_ICD10.getDataVersion());
        }
        if (CollectionUtils.isEmpty(standardDiagnosisList)) {
            log.info("未找到最新的ICD-10西医诊断，不处理");
            return Sets.newHashSet();
        }
        // 3.将最新的西医诊断同步到es，每次处理 2000 条
        Set<Long> failDiagnosisIds = new HashSet<>();
        List<List<DrStandardDiagnosis>> partitionList = Lists.partition(standardDiagnosisList, 2000);
        partitionList.forEach(list -> {
            Set<Long> failIds = batchSaveWesternDiagnosis(list);
            if (CollectionUtils.isNotEmpty(failIds)) {
                failDiagnosisIds.addAll(failIds);
            }
        });
        log.info("重新导入了最新的西医诊断，共计 {} 条数据", standardDiagnosisList.size());
        return failDiagnosisIds;
    }

    private Set<Long> batchSaveWesternDiagnosis(List<DrStandardDiagnosis> standardDiagnosisList) {
        // 记录失败的主键id
        Set<Long> failDiagnosisIds = Sets.newHashSet();

        BulkRequest bulkRequest = new BulkRequest(DrDiagnosisServiceImpl.INDEX_NAME);
        standardDiagnosisList.forEach(diagnosis -> {
            try {
                DiagnosisIndexVO vo = new DiagnosisIndexVO(diagnosis.getId(), diagnosis.getName(), diagnosis.getAlias(),
                        diagnosis.getCommonKeywords(), diagnosis.getMainCode(), diagnosis.getAttachCode(), diagnosis.getWeightDef(),
                        diagnosis.getWeightCustom(), diagnosis.getDataVersion());

                IndexRequest request = new IndexRequest(DrDiagnosisServiceImpl.INDEX_NAME)
                        .id(String.valueOf(diagnosis.getId()))
                        .source(JacksonMapper.toJson(vo), XContentType.JSON);
                bulkRequest.add(request);
            } catch (Exception e) {
                log.error("保存西医诊断到es时出现数据组装错误，本条数据将被跳过，参数为：{}，错误信息为:", JSONUtil.toJsonStr(diagnosis), e);
                failDiagnosisIds.add(diagnosis.getId());
            }
        });
        try {
            BulkResponse bulkResponse = esClient.bulk(bulkRequest, RequestOptions.DEFAULT);
            if (bulkResponse.hasFailures()) {
                throw new BusinessException("西医诊断同步到es时，esClient返回错误,错误信息为：{}", bulkResponse.buildFailureMessage());
            }
        } catch (Exception e) {
            log.error("保存西医诊断到es时出现错误，错误信息为:", e);
            Set<Long> diagIds = standardDiagnosisList.stream().map(DrStandardDiagnosis::getId).collect(Collectors.toSet());
            failDiagnosisIds.addAll(diagIds);
        }
        return failDiagnosisIds;
    }

    /**
     * 删除索引
     *
     * @author liuqiuyi
     * @date 2023/5/17 17:22
     */
    private void deleteDiagnosisIndex(String indexName) throws Exception {
        DeleteIndexRequest request = new DeleteIndexRequest(indexName);
        request.timeout(TimeValue.timeValueMinutes(2));
        AcknowledgedResponse delete = esClient.indices().delete(request, RequestOptions.DEFAULT);
        log.info("delete diagnosis isAcknowledged:{}", delete.isAcknowledged());
    }

    /**
     * 根据诊断id和名称，去获取最新的诊断信息
     *
     * @param westernDiagnosisIdList
     * @author liuqiuyi
     * @date 2023/5/18 19:18
     */
    @Override
    public Map<String, Long> queryLatestWesternDiagnosisByIds(Set<Long> westernDiagnosisIdList) {
        Map<String, Long> resultMap = Maps.newHashMapWithExpectedSize(westernDiagnosisIdList.size());
        if (CollectionUtil.isEmpty(westernDiagnosisIdList)) {
            return resultMap;
        }
        // 1.根据id查询诊断信息,筛选出不是最新版本的诊断名称
        Set<String> oldDiagnosisNameSet = Sets.newHashSet();
        List<DrStandardDiagnosis> drStandardDiagnosisList = drDiagnosisService.findStandardByIds(westernDiagnosisIdList);
        drStandardDiagnosisList.forEach(drStandardDiagnosis -> {
            if (ObjectUtil.equal(drStandardDiagnosis.getDataVersion(), DiagnosisEnum.WESTERN_DIAGNOSIS_ICD10.getDataVersion())) {
                resultMap.put(drStandardDiagnosis.getName(), drStandardDiagnosis.getId());
            } else {
                oldDiagnosisNameSet.add(drStandardDiagnosis.getName());
            }
        });
        if (CollectionUtil.isEmpty(oldDiagnosisNameSet)) {
            return resultMap;
        }
        // 2.根据名称进行全匹配，查询最新的诊断id
        List<DrStandardDiagnosis> standardDiagnosisList = drDiagnosisService.queryLatestDiagnosisByName(oldDiagnosisNameSet);
        if (CollectionUtil.isEmpty(standardDiagnosisList)) {
            log.info("根据老的西医诊断名称未获取到新的ICD-10的诊断，不处理。。老的诊断名称为：{}", JSONUtil.toJsonStr(oldDiagnosisNameSet));
            return resultMap;
        }
        // 3.返回最新的名称和诊断id
        standardDiagnosisList.forEach(drStandardDiagnosis -> resultMap.put(drStandardDiagnosis.getName(), drStandardDiagnosis.getId()));
        return resultMap;
    }

    /**
     * 根据诊断名称，判断最新的诊断库中是否存在
     * <p>
     * 主要是为了兼容之前一些场景下通过名称查询诊断的场景。。。。之后的新逻辑不推荐根据名称关联
     * </>
     *
     * @author liuqiuyi
     * @date 2023/5/18 19:18
     */
    @Override
    public Set<String> queryLatestWesternDiagnosisByNames(Set<String> westernDiagnosisNameList) {
        if (CollectionUtil.isEmpty(westernDiagnosisNameList)) {
            return Sets.newHashSet();
        }
        return drDiagnosisService.queryLatestDiagnosisByName(westernDiagnosisNameList).stream().map(DrStandardDiagnosis::getName).collect(Collectors.toSet());
    }

    @Override
    public List<DrStandardDiagnosisDTO> selectDrStandardDiagnosisDTOByIds(Collection<Long> ids) {
        if (CollectionUtils.isEmpty(ids)){
            return Collections.emptyList();
        }
        return drStandardDiagnosisMapper.selectDrStandardDiagnosisDTOByIds(ids);
    }

    @Override
    public List<ChineseDiagnosisDTO> selectChineseDiagnosisDTOByIds(Collection<Long> ids) {
        if (CollectionUtils.isEmpty(ids)){
            return Collections.emptyList();
        }
        return chineseDiagnosisMapper.selectChineseDiagnosisDTOByIds(ids);
    }

    @Override
    public List<Long> selectIdByDiagnosisName(String diagnosisName) {
        if (StrUtil.isBlank(diagnosisName)){
            return Collections.emptyList();
        }
        return drStandardDiagnosisMapper.selectIdByDiagnosisName(diagnosisName);
    }
}
