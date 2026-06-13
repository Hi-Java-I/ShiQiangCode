package com.drstrong.health.cure.properties;

import com.ctrip.framework.apollo.spring.annotation.ApolloJsonValue;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Data
@Slf4j
public class AiComparisonGroupConfigProperties {

    @ApolloJsonValue("${use.ai.bdUcId.list:[]}")
    private List<Long> useAiBdUcIdList;

    @ApolloJsonValue("${not.use.ai.bdUcId.list:[]}")
    private List<Long> notUseAiBdUcIdList;


    public Boolean checkInUseAiBdUcId(Long bdUcId) {
        return useAiBdUcIdList.contains(bdUcId);
    }

}
