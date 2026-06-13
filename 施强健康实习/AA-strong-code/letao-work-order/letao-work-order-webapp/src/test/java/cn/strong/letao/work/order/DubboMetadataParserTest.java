package cn.strong.letao.work.order;

import cn.strong.dubbo.metadata.finder.DubboMetadataFinder;
import cn.strong.dubbo.metadata.finder.NacosDubboMetadataFinder;
import cn.strong.dubbo.metadata.model.DubboUrlInfo;
import cn.strong.dubbo.metadata.model.SelectRequest;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

/**
 * @author <a href="mailto:wf2311@163.com">wf2311</a>
 * @since 2022/7/22 15:18.
 */
@Slf4j
public class DubboMetadataParserTest {
    private static DubboMetadataFinder finder;

    @BeforeAll
    public static void init() {
        finder = new NacosDubboMetadataFinder();
    }

    @Test
    void test1() {
        SelectRequest request = SelectRequest.builder()
                .serverAddress("http://192.168.40.56:8848")
                .namespace("test20-2")
                .serviceName("letao-org-center")
//                .ip("192.168.150.78")
//                .ip("192.168.150.78")
                .build();

        Map<String, List<DubboUrlInfo>> metadata = finder.getDubboMetadata(request);

        System.out.println(JSON.toJSONString(metadata));
    }

}
