package com.yang.cannal;
// Canal 功能依赖 starter-canal (SNAPSHOT) 不可用，暂时注释
// 如需启用 Canal 同步，请确保 starter-canal 依赖可用并取消注释
/*
import com.alibaba.otter.canal.protocol.CanalEntry;
import com.xpand.starter.canal.annotation.*;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;

import javax.annotation.Resource;
import java.util.List;

@CanalEventListener
public class ShopDataBinLog {

    @Resource
    private StringRedisTemplate stringRedisTemplate;
    @Resource
    private RabbitTemplate rabbitTemplate;

    @UpdateListenPoint(schema = "hmdp",table = "tb_shop")
    public void shopUpdateListening(CanalEntry.EventType eventType, CanalEntry.RowData rowData){
        List<CanalEntry.Column> beforeColumnsList = rowData.getBeforeColumnsList();
        System.out.println(beforeColumnsList);
    }

    @DeleteListenPoint(schema = "hmdp",table = "tb_shop")
    public void shopRemoveListening(CanalEntry.EventType eventType, CanalEntry.RowData rowData){
    }

}
*/
