package com.yang.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import static com.yang.Constants.RabbitMqConstants.*;

@Configuration
public class MqConfig {
    @Bean
    public TopicExchange topicExchange(){
        return new TopicExchange(SHOP_TOPIC,true,false);
    }

    @Bean
    public Queue editQueue(){
        return new Queue(EDIT_SHOP_QUEUE,true);
    }

    @Bean
    public Queue deleteQueue(){
        return new Queue(DELETE_SHOP_QUEUE,true);
    }


    @Bean
    public Binding insertQueueBinding(){
        return BindingBuilder.bind(editQueue()).to(topicExchange()).with(SHOP_EDIT_KEY);
    }

    @Bean
    public Binding deleteQueueBinding(){
        return BindingBuilder.bind(deleteQueue()).to(topicExchange()).with(SHOP_DELETE_KEY);
    }
}
