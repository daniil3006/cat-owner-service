package org.daniil3006.ownerservice.rabbit;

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
    public Queue ownersCreateQueue() {
        return new Queue("owner.create", true);
    }

    @Bean
    public Queue ownersGetByIdQueue() {
        return new Queue("owner.getById", true);
    }

    @Bean
    public Queue ownersFindAllQueue() {
        return new Queue("owner.findAll", true);
    }

    @Bean
    public Queue ownersUpdateQueue() {
        return new Queue("owner.update", true);
    }

    @Bean
    public Queue ownersDeleteQueue() {
        return new Queue("owner.delete", true);
    }
}
