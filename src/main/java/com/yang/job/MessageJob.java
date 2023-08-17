//package com.yang.job;
//
//import com.yang.service.MessageService;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.scheduling.annotation.Scheduled;
//import org.springframework.stereotype.Component;
//
//import javax.annotation.Resource;
//
///**
// * <p>
// * 本地消息表定时器
// * </p>
// * @author yang
// * @date 2023/8/16
// */
//@Component
//@Slf4j
//public class MessageJob {
//
//    @Resource
//    private MessageService messageService;
//
//    /**
//     * 消息确认功能，处理所有长时间未确认的消息，和上游业务系统确认是否发送该消息
//     */
//    @Scheduled(cron = "0 */1 * * * ? ")
//    public void checkUnConfirmMessageTask() {
//        log.info("");
//        log.info("定时任务：检查未确认的消息 begin");
//        messageService.checkWaitingMessage();
//        log.info("定时任务：检查未确认的消息 end");
//    }
//
//
//    /**
//     * 消息恢复功能，对于长时间未消费的消息，重新发送消息给下层业务系统
//     */
//    @Scheduled(cron = "0 */1 * * * ? ")
//    public void checkUnConsumeMessageTask() {
//        log.info("");
//        log.info("定时任务：检查未消费的消息 begin");
//        messageService.checkUnConsumeMessage();
//        log.info("定时任务：检查未消费的消息 end");
//    }
//
//    /**
//     * 标记消息死亡，对于到达重发次数上限的消息设置为死亡
//     */
//    @Scheduled(cron = "0 */1 * * * ? ")
//    public void updateMessageDead() {
//        log.info("");
//        log.info("定时任务：标记消息死亡 begin");
//        messageService.updateMessageDead();
//        log.info("定时任务：标记消息死亡 end");
//    }
//
//
//}
