package com.drstrong.health.datasync.manage.sync;

import cn.hutool.core.annotation.AnnotationUtil;
import cn.hutool.core.bean.BeanUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.datasync.annotation.EhpJoin;
import com.drstrong.health.datasync.annotation.EhpJoins;
import com.drstrong.health.datasync.mq.model.SyncDataMessage;
import com.drstrong.health.datasync.mq.producer.BaseMqMessageHandler;
import com.drstrong.health.datasync.strategy.EhpSyncStrategy;
import com.drstrong.health.datasync.utils.FieldUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.lang.reflect.Field;
import java.lang.reflect.ParameterizedType;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
public abstract class BaseSyncManage <S,F,T> implements InitializingBean {
    @Resource
    protected BaseMqMessageHandler baseMqMessageHandler;
    /**
     * 来源数据Service
     */
    protected IService<F> fromService;

    /**
     * 目标数据Service
     */
    protected IService<T>  toService;

    /**
     * 监听数据class
     */
    protected  final Class<S> clazzS;

    /**
     * 来源数据class
     */
    protected  final Class<F> clazzF;
    /**
     * 目标数据class
     */
    protected  final Class<T> clazzT;

    protected  final String tableNameSource;

    protected  final String tableNameTo;

    @Value("${data.sync.rocketmq.producer.topic.dataCopySync}")
    public String dataCopySyncTopic;
    @Override
    public void afterPropertiesSet() throws Exception {
        EhpSyncStrategy.register(clazzS.getName()+clazzF.getName()+clazzT.getName(), this);
    }

    @SuppressWarnings("unchecked")
    public BaseSyncManage(IService<F>  d,IService<T> e) {
        fromService = d;
        toService = e;
        ParameterizedType parameterizedType = (ParameterizedType)this.getClass().getGenericSuperclass();
        clazzS = (Class<S>) parameterizedType.getActualTypeArguments()[0];
        clazzF = (Class<F>) parameterizedType.getActualTypeArguments()[1];
        clazzT = (Class<T>) parameterizedType.getActualTypeArguments()[2];
        tableNameSource = clazzF.getAnnotation(TableName.class).value();
        tableNameTo = clazzT.getAnnotation(TableName.class).value();
        log.info("\n生成同步处理器:\n当前类:{},\n模版类:{}\n来源类:{}\n目标类:{}\n来源Service:{}\n目标Service:{}\n",this.getClass().getName(),clazzS.getName(),clazzF.getName(),clazzT.getName(),fromService.getClass().getSuperclass().getName(),toService.getClass().getSuperclass().getName());
    }

    /**
     * 同步 插入/更新当前数据
     */
    @Deprecated
    public void syncThis(List<F> source){
        if (!Objects.equals(tableNameTo, tableNameSource)){
            log.warn("同步数据表名不同 tableNameTo:{},tableNameSource:{}", tableNameTo, tableNameSource);
        }
        doSaveOrUpdateByList(source);
    }

    public  void  sendCopyMq(F data){
        baseMqMessageHandler.sendMsg(dataCopySyncTopic,"",new SyncDataMessage<>(data));
    }

    /**
     * 查询EHP库 源数据
     */
    public  List<F> getSyncData(String dataF, String modelF ,S sourceData) throws NoSuchFieldException, IllegalAccessException {
        Field field = sourceData.getClass().getDeclaredField(modelF);
        field.setAccessible(true);
        List<F>  fList = fromService.list(new QueryWrapper<F>().eq(dataF,field.get(sourceData)));
        if (fList != null) fList.forEach(this::sendCopyMq);
        return fList;
    }

    public  List<F> getSyncData(S sourceData) throws NoSuchFieldException, IllegalAccessException {
        Field[] fields = clazzS.getDeclaredFields();
        boolean emptyQuery = true;
        boolean noJoinQuery = true;
        QueryWrapper<F> queryWrapper = new QueryWrapper<F>();
        StringBuffer lastString = new StringBuffer("");
        for (Field field : fields) {
            field.setAccessible(true);
            Set<EhpJoin> ehpJoinList;
            if (AnnotationUtil.getAnnotation(field, EhpJoins.class) == null) {
                ehpJoinList = new HashSet<>();
            }else {
                ehpJoinList = Arrays.stream(AnnotationUtil.getAnnotation(field, EhpJoins.class).value()).collect(Collectors.toSet());
            }
            if (AnnotationUtil.getAnnotation(field, EhpJoin.class)!=null)ehpJoinList.add(AnnotationUtil.getAnnotation(field, EhpJoin.class));
            for (EhpJoin i:ehpJoinList){
                if (i.clazz() == clazzT) {
                    emptyQuery = false;
                    if (field.get(sourceData) == null) continue;
                    queryWrapper.eq(i.value(),field.get(sourceData));
                    if (!StringUtils.isEmpty(i.last())) lastString.append(i.last());
                    noJoinQuery = false;
                }
            }
        }
        if (!StringUtils.isEmpty(lastString)) queryWrapper.last(lastString.toString());
        if (emptyQuery) throw  new BusinessException("你的筛选条件是空的请检查 EhpJoins 是否配置正确");
        if (noJoinQuery) {
            log.warn("空的查询条件 ClassT:{} , ClassF:{} ,sourceData:{}",clazzT.getName(),clazzF.getName(),JSONObject.toJSONString(sourceData));
            return Collections.emptyList();
        }
        List<F>  fList =  fromService.list(queryWrapper);
        if (fList != null) fList.forEach(this::sendCopyMq);
        return fList;
    }


    /**
     * 覆盖海南EHP 库数据
     */
    public List<T> saveOrUpdateBySource(S sourceData){
        List<F> updateSaveData = null;
        try {
            updateSaveData = getSyncData(sourceData);
            if (CollectionUtils.isEmpty(updateSaveData)){
                log.warn("无数据同步  clazzT:{} ,source data :{} ",clazzT.getName(),sourceData);
                return Collections.emptyList();
            }
            return doSaveOrUpdateByList((List<F>) updateSaveData);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            log.error("获取字段失败 clazzName:{} message:{}",this.getClass().getName(),e.getMessage());
            return Collections.emptyList();
        }catch (Exception e){
            log.error("同步数据异常 sourceData:{}, clazzT:{},message:{}",sourceData,clazzT.getName(),e.getMessage());
            return Collections.emptyList();
        }
    }

    /**
     * 覆盖海南EHP 库数据
     */
    public List<T> saveBySource(S sourceData){
        List<F> updateSaveData = null;
        try {
            updateSaveData = getSyncData(sourceData);
            if (CollectionUtils.isEmpty(updateSaveData)){
                log.warn("无数据同步  clazzT:{} ,source data :{} ",clazzT.getName(),sourceData);
                return Collections.emptyList();
            }
            return doSaveByList((List<F>) updateSaveData);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            log.error("获取字段失败 clazzName:{} message:{}",this.getClass().getName(),e.getMessage());
            return Collections.emptyList();
        }catch (Exception e){
            log.error("同步数据异常 sourceData:{}, message:{}",e.getMessage(),sourceData);
            return Collections.emptyList();
        }
    }

    /**
     * 覆盖海南EHP 库数据
     */
    public List<T>  saveOrUpdateBySource(String dataF, String modelF, S sourceData){
        List<F> updateSaveData = null;
        try {
            updateSaveData = getSyncData(dataF,modelF,sourceData);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            log.error("获取字段失败 clazzName:{} message:{}",this.getClass().getName(),e.getMessage());
            throw new BusinessException("获取字段失败");
        }
        if (CollectionUtils.isEmpty(updateSaveData)){
            log.warn("无数据同步 source data :{}",sourceData);
            return Collections.emptyList();
        }
        return doSaveOrUpdateByList((List<F>) updateSaveData);
    }

    private List<T> doSaveOrUpdateByList(List<F> updateSaveData) {
        log.info("==========开始写入 saveOrUpdate======== data:{}", JSONObject.toJSONString(updateSaveData));
        List<T> tList = BeanUtil.copyToList(updateSaveData,clazzT);
        for (T t : tList){
            log.info("save or update table:{},data:{}",t.getClass().getAnnotation(TableName.class).value(),JSONObject.toJSONString(t));
            QueryWrapper queryWrapper = FieldUtil.getPrimaryQuery(t);
            toService.saveOrUpdate(t,queryWrapper);
        }
        return tList;
    }
    @Transactional(rollbackFor = Exception.class)
    public List<T> doSaveByList(List<F> updateData) {
        log.info("==========开始写入 update======== data:{}", JSONObject.toJSONString(updateData));
        List<T> tList = BeanUtil.copyToList(updateData,clazzT);
        for (T t : tList){
            log.info("update table:{},data:{}",t.getClass().getAnnotation(TableName.class).value(),JSONObject.toJSONString(t));
            QueryWrapper queryWrapper = FieldUtil.getPrimaryQuery(t);
            if (Objects.isNull(toService.getOne(queryWrapper)))toService.save(t);
        }
        return tList;
    }
}
