package org.example.issue_service.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

@Configuration
public class RabbitMQConfig {

    public static final String EXCHANGE = "ai.verification.exchange";
    public static final String QUEUE = "ai.verification.queue";
    public static final String ROUTING_KEY = "ai.verify.issue";

    public static final String ISSUE_RESPONSE_QUEUE = "ai.issue.response.queue";
    public static final String COMPLETION_RESPONSE_QUEUE = "ai.completion.response.queue";
    public static final String RESPONSE_EXCHANGE = "ai.response.exchange";

    //Queue beans declaration
    @Bean
    public Queue queue() {
        return new Queue(QUEUE, true);
    }
    @Bean
    public Queue issueResponsequeue() {
        return new Queue(ISSUE_RESPONSE_QUEUE, true);
    }
    @Bean
    public Queue completionResponsequeue() {
        return new Queue(COMPLETION_RESPONSE_QUEUE, true);
    }

//    Exchange's declaration AI response exchange is been declared in the AI agent consumer
    @Bean
    public TopicExchange exchange() {
        return new TopicExchange(EXCHANGE);
    }


    @Bean
    public Binding bindIssueQueue(Queue issueResponsequeue, TopicExchange aiResponseExchange) {
        return BindingBuilder.bind(issueResponsequeue).to(aiResponseExchange).with("ai.response.issue");
    }

    @Bean
    public Binding bindCompletionQueue(Queue completionResponsequeue, TopicExchange aiResponseExchange) {
        return BindingBuilder.bind(completionResponsequeue).to(aiResponseExchange).with("ai.response.completion");
    }

    @Bean
    public JacksonJsonMessageConverter messageConverter() {
        return new JacksonJsonMessageConverter();
    }

//    @Bean
//    public RabbitTemplate rabbitTemplate(
//            ConnectionFactory connectionFactory,
//            JacksonJsonMessageConverter messageConverter
//    ) {
//        RabbitTemplate template = new RabbitTemplate(connectionFactory);
//        template.setMessageConverter(messageConverter);
//        return template;
//    }

}

