package com.geniuslab.profiling.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.DefaultJackson2JavaTypeMapper;
import org.springframework.amqp.support.converter.Jackson2JavaTypeMapper;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

    @Bean
    public TopicExchange studygroupExchange(@Value("${app.messaging.exchange}") String name) {
        return new TopicExchange(name, true, false);
    }

    @Bean
    public Queue accountRegisteredQueue(@Value("${app.messaging.account-registered-queue}") String name) {
        return QueueBuilder.durable(name).build();
    }

    @Bean
    public Binding accountRegisteredBinding(Queue accountRegisteredQueue,
                                            TopicExchange studygroupExchange,
                                            @Value("${app.messaging.account-registered-key}") String key) {
        return BindingBuilder.bind(accountRegisteredQueue).to(studygroupExchange).with(key);
    }

    /**
     * JSON converter. Le type est deduit du parametre de la methode @RabbitListener
     * (et non de l'en-tete __TypeId__), ce qui permet a des services de packages differents
     * (ou de langages differents : FastAPI, Node) de communiquer.
     */
    @Bean
    public MessageConverter jsonMessageConverter() {
        Jackson2JsonMessageConverter converter = new Jackson2JsonMessageConverter();
        DefaultJackson2JavaTypeMapper mapper = new DefaultJackson2JavaTypeMapper();
        mapper.setTypePrecedence(Jackson2JavaTypeMapper.TypePrecedence.INFERRED);
        mapper.setTrustedPackages("*");
        converter.setJavaTypeMapper(mapper);
        return converter;
    }
}
