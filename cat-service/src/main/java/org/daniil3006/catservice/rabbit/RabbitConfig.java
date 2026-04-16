package org.daniil3006.catservice.rabbit;

import org.springframework.amqp.core.Queue;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public Queue catsCreateQueue() {
        return new Queue("cat.create", true);
    }

    @Bean
    public Queue catsGetByIdQueue() {
        return new Queue("cat.getById", true);
    }

    @Bean
    public Queue catsUpdateQueue() {
        return new Queue("cat.update", true);
    }

    @Bean
    public Queue catsDeleteQueue() {
        return new Queue("cat.delete", true);
    }

    @Bean
    public Queue catsGetByOwnerIdQueue() {
        return new Queue("cat.getByOwnerId", true);
    }

    @Bean
    public Queue catsMakeFriendsQueue() {
        return new Queue("cat.makeFriends", true);
    }

    @Bean
    public Queue getFriendsQueue() {
        return new Queue("cat.getFriends", true);
    }

    @Bean
    public Queue makeCatsFriendsQueue() {
        return new Queue("cat.makeFriends", true);
    }

    @Bean
    public Queue getByFilter() {
        return new Queue("cat.getByFilter", true);
    }

    @Bean
    public Queue getByOwnerId() {
        return new Queue("cat.getByOwnerId", true);
    }
}
