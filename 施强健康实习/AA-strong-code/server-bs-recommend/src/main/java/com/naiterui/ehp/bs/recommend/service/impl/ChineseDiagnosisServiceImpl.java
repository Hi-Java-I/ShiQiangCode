package com.naiterui.ehp.bs.recommend.service.impl;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import com.drstrong.health.common.web.RequestContextHolderUtil;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.naiterui.ehp.bp.utils.biz.VersionUtil;
import com.naiterui.ehp.bs.recommend.constant.DiagnosisConstant;
import com.naiterui.ehp.bs.recommend.util.Constants;
import com.naiterui.ehp.bs.recommend.util.RecomUtil;
import com.naiterui.ehp.bs.recommend.vo.diagnosis.ChineseDiagnosisIndexVO;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.elasticsearch.action.admin.indices.delete.DeleteIndexRequest;
import org.elasticsearch.action.bulk.BulkRequest;
import org.elasticsearch.action.bulk.BulkResponse;
import org.elasticsearch.action.index.IndexRequest;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.action.support.master.AcknowledgedResponse;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.common.unit.TimeValue;
import org.elasticsearch.common.xcontent.XContentType;
import org.elasticsearch.index.query.MatchQueryBuilder;
import org.elasticsearch.index.query.MultiMatchQueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.search.SearchHit;
import org.elasticsearch.search.SearchHits;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.elasticsearch.search.sort.SortBuilders;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.naiterui.common.redis.RedisUtil;
import com.naiterui.common.repository.page.Page;
import com.naiterui.common.repository.page.PageParamVO;
import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bp.constants.CommonConstant;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.utils.beans.JacksonMapper;
import com.naiterui.ehp.bs.recommend.bean.ChineseDiagnosis;
import com.naiterui.ehp.bs.recommend.dao.IChineseDiagnosisDao;
import com.naiterui.ehp.bs.recommend.service.IChineseDiagnosisService;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.sub.Diagnosis;
import com.naiterui.ehp.bs.recommend.vo.diagnosis.DiagnosisIndexVO;
import com.naiterui.ehp.bs.recommend.vo.diagnosis.DiagnosisVO;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class ChineseDiagnosisServiceImpl extends BaseIndexService implements IChineseDiagnosisService {

	// 默认读取数据页码
    private static final int PAGE = 1;
    // 默认读取数据每页条数
    private static final int NUM = Page.MAX_PAGESIZE;

    // 诊断索引的名称
    private static final String INDEX_NAME = "chinese_diagnosis";
    
    @Autowired
    private IChineseDiagnosisDao chineseDiagnosisDao;

    @Override
    public List<DiagnosisVO> updateCommonDiagnosis(Long doctorId, List<Diagnosis> diagnoses) throws BusinessException {
        // 1 从标准诊断中查询
        Set<Long> standardIds = new HashSet<>();
        List<DiagnosisVO> resultList = new ArrayList<>();

        // 获取 诊断名称和备注的 map，备注可能为空，不要使用 stream 的 toMap
        Map<String, String> nameRemarkMap = Maps.newHashMapWithExpectedSize(diagnoses.size());
        diagnoses.forEach(diagnosis -> nameRemarkMap.put(diagnosis.getName(), diagnosis.getRemark()));
        List<String> diagnosisList = Lists.newArrayList(nameRemarkMap.keySet());
        Set<Long> idSet = diagnoses.stream().map(Diagnosis::getId).collect(Collectors.toSet());
        List<ChineseDiagnosis> standardList = this.chineseDiagnosisDao.findByIds(idSet);
        for (ChineseDiagnosis diagnosis : standardList) {
            String name = diagnosis.getGb21Name();
            DiagnosisVO vo = new DiagnosisVO(diagnosis.getId(), name, DiagnosisVO.TYPE_STANDARD, nameRemarkMap.get(name));
            resultList.add(vo);
            standardIds.add(diagnosis.getId());
        }

        // 4.计算出自定义+标准的诊断，将其标识为id+type的字符串
        Set<String> diagnosisRedisValue = new HashSet<>();
        this.addDiagnosisRedisKey(diagnosisRedisValue, DiagnosisVO.TYPE_STANDARD, standardIds);

        // 5 更新redis中常用诊断数据
        Map<String, Double> diagnosisScoreMap = new HashMap<>();
        double now = (double) System.currentTimeMillis();
        for (String idType : diagnosisRedisValue) {
            diagnosisScoreMap.put(idType, now);
        }
        if (!diagnosisScoreMap.isEmpty()) {
            String key = this.getTopDiagnosisKey(doctorId);
            RedisUtil.zsetOps().zadd(key, diagnosisScoreMap);
            Long mapSize = RedisUtil.zsetOps().zcard(key);
            //超过100个的值删除
            //修改原有逻辑bug
            if (mapSize > DrDiagnosisServiceImpl.TOP_100) {
                Long stop = mapSize - 100;
                //按照排名范围删除元素，按照分数从小到大的顺序删除所指定的排名范围内的所有元素
                RedisUtil.zsetOps().zremrangeByRank(key, 0, stop - 1);
            }
        }

        return resultList;
    }

    private String getTopDiagnosisKey(Long doctorId) {
        return CommonConstant.REDIS_PRE_DR + "top_chinese_diagnosis_" + doctorId;
    }

    private void addDiagnosisRedisKey(Set<String> diagnosisRedisValue, int type, Set<Long> diagnosisId) {
        for (Long id : diagnosisId) {
            diagnosisRedisValue.add(id + "-" + type);
        }
    }

    @Override
    public long createDiagnosisIndexData() throws IOException {
        // 判断索引是否存在，如果不存在则创建索引
        createIndexIfNecessary(INDEX_NAME);

        // 分页查询标准库数据，并创建记录
        int count = 0;
        Page<ChineseDiagnosis> chineseStandardVO = chineseDiagnosisDao.findByPage(PAGE, NUM);
        for (int i = PAGE; i <= chineseStandardVO.getTotalPages(); i++) {
            // 创建索引记录
            this.createOrUpdateStandardIndex(chineseStandardVO.getResult());
            log.info("分页创建中医标准诊断库索引P1:" + i + "/" + chineseStandardVO.getTotalPages());
            count += chineseStandardVO.getResult().size();
            if (i < chineseStandardVO.getTotalPages()) {
                chineseStandardVO = chineseDiagnosisDao.findByPage(i + 1, NUM);
            }
        }
        return count;
    }

    private int createOrUpdateStandardIndex(final List<ChineseDiagnosis> chineseStandardVO) throws IOException {
        if (CollectionUtils.isEmpty(chineseStandardVO)) {
            log.info("中医标准诊断数据结果集为空");
            return 0;
        }

        BulkRequest bulkRequest = new BulkRequest(INDEX_NAME);
        // 逐条组装记录
        chineseStandardVO.forEach(diagnosis -> {
        	try {
	        	ChineseDiagnosisIndexVO vo = new ChineseDiagnosisIndexVO(diagnosis.getId(), diagnosis.getName(), diagnosis.getGb21Name(), diagnosis.getSynonym(),
	                    null, diagnosis.getCode(), diagnosis.getGb21Code(), "", 0, 0);
	            IndexRequest request = new IndexRequest(INDEX_NAME)
	            		.id(String.valueOf(diagnosis.getId()))
	            		.source(JacksonMapper.toJson(vo), XContentType.JSON);
	            bulkRequest.add(request);
	        } catch (JsonProcessingException e) {
	            log.error(e.getMessage(), e);
	        }
        });

        BulkResponse bulkResponse = esClient.bulk(bulkRequest, RequestOptions.DEFAULT);
        log.info("中医标准索引创建结果：" + bulkResponse.buildFailureMessage());
        if (bulkResponse.hasFailures()) {
            log.error("中医标准诊断索引插入数据失败！");
        }
        return chineseStandardVO.size();
    }

    @Override
    public PageVO<DiagnosisVO> searchDiagnosisList(Long doctorId, String key, List<Long> skuIds, PageParamVO paramVo) {
        boolean isGb21Diagnosis = true;
        SearchSourceBuilder sourceBuilder = getSearchSourceBuilder(key, isGb21Diagnosis);
        SearchRequest request = new SearchRequest(INDEX_NAME);

        int start = (paramVo.getPage() - 1) * paramVo.getNum();
        sourceBuilder.from(start);
        sourceBuilder.size(paramVo.getNum());
        sourceBuilder.sort(SortBuilders.scoreSort());
        sourceBuilder.timeout(new TimeValue(60, TimeUnit.SECONDS));
        request.source(sourceBuilder);
        log.debug("search query: {}", sourceBuilder.toString());
        // 获取返回值，并进行处理
        SearchResponse response;
		try {
			response = esClient.search(request, RequestOptions.DEFAULT);
		} catch (IOException e) {
			throw new RuntimeException(e.getMessage(), e);
		}
        log.debug("search response: {}", response.toString());
        SearchHits shs = response.getHits();
        List<DiagnosisVO> list = new ArrayList<>();
        for (SearchHit hit : shs) {
            DiagnosisVO vo = new DiagnosisVO();
            vo.setId(new Long((Integer) (hit.getSourceAsMap().get("id"))));
            vo.setName(isGb21Diagnosis ? (String) hit.getSourceAsMap().get("gb21Name") : (String) hit.getSourceAsMap().get("name"));
            vo.setType(Integer.parseInt(hit.getSourceAsMap().get("idType").toString().split("-")[1]));
            String mainCode = isGb21Diagnosis ?(String) hit.getSourceAsMap().get("gb21Code"):(String) hit.getSourceAsMap().get("mainCode");
            String attachCode = (String) hit.getSourceAsMap().get("attachCode");
            vo.setAlias((String) hit.getSourceAsMap().get("alias"));
            vo.setMainCode(mainCode == null ? "" : mainCode);
            vo.setAttachCode(attachCode == null ? "" : attachCode);
            vo.setScore(hit.getScore());
            Integer weightCustom = (Integer) hit.getSourceAsMap().get("weightCustom");
            vo.setWeightCustom(weightCustom);
            Integer weightDef = (Integer) hit.getSourceAsMap().get("weightDef");
            vo.setWeightDef(weightDef);
            vo.setDiagnosisType(DiagnosisConstant.CHINESE_DIAGNOSIS);
            list.add(vo);
        }
        // 拼装分页返回值
        return PageVO.newBuilder().pageNo(paramVo.getPage()).pageSize(paramVo.getNum()).totalCount((int) shs.getTotalHits().value).result(list).build();
    }

    private SearchSourceBuilder getSearchSourceBuilder(String key, boolean isGb21Diagnosis){
        if(StringUtils.isEmpty(key)) {
            throw new IllegalArgumentException("搜索中药诊断关键字不能为空");
        }
        SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();

        // 关键字匹配（中文字符）
        Pattern chinesePattern = Pattern.compile("[\\u4e00-\\u9fa5]+");
        Matcher match = chinesePattern.matcher(key);

        if(isGb21Diagnosis){
            //gb21诊断可以名称和别名同时检索
            String searchNameFiled = "gb21Name.name";
            String searchAilasFiled = "alias.name";
            if (match.find() && match.group(0).equals(key)) {
                if (key.length() > 1){
                    searchNameFiled = "gb21Name.primitive";
                    searchAilasFiled = "alias.primitive";
                }else {
                    searchNameFiled = "gb21Name";
                    searchAilasFiled = "alias";
                }
            }
            MultiMatchQueryBuilder builder = QueryBuilders.multiMatchQuery(key, searchNameFiled, searchAilasFiled);
            sourceBuilder.query(builder);
            return sourceBuilder;
        }

        String searchFiled = "name.name";
        if (match.find() && match.group(0).equals(key)) {
            if (key.length() > 1){
                searchFiled = "name.primitive";
            }else {
                searchFiled = "name";
            }
        }
        MatchQueryBuilder builder = QueryBuilders.matchQuery(searchFiled,key);
        sourceBuilder.query(builder);

        return sourceBuilder;
    }
    @Override
    public void deleteDiagnosisIndex() {
        try {
            DeleteIndexRequest request = new DeleteIndexRequest(INDEX_NAME);
            request.timeout(TimeValue.timeValueMinutes(2));
            request.timeout("2m");
            AcknowledgedResponse delete = esClient.indices().delete(request,RequestOptions.DEFAULT);
            log.info("delete diagnosis isAcknowledged:{}", delete.isAcknowledged());
        } catch (Exception e){
            log.error("删除索引异常e:{}", e.getMessage());
        }
    }
}
