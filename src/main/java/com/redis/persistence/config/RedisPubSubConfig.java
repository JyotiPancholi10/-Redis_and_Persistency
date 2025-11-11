package com.redis.persistence.config;


import com.redis.persistence.service.CacheMessageSubscriber;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.listener.ChannelTopic;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;
import org.springframework.data.redis.listener.adapter.MessageListenerAdapter;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.*;

@Configuration
public class RedisPubSubConfig {

    public static final String TOPIC = "cache-invalidate";

    @Bean
    public ChannelTopic channelTopic() {
        return new ChannelTopic(TOPIC);
    }

    @Bean
    public RedisMessageListenerContainer container(RedisConnectionFactory connectionFactory,
                                                   CacheMessageSubscriber subscriber,
                                                   ChannelTopic topic) {
        RedisMessageListenerContainer container = new RedisMessageListenerContainer();
        container.setConnectionFactory(connectionFactory);
        // register the subscriber directly
        container.addMessageListener(subscriber, topic);
        return container;
    }

    @Bean
    public RedisTemplate<String, String> redisTemplate(RedisConnectionFactory connectionFactory) {
        // Use String serializers for pub/sub messages to avoid JSON-quoted payloads
        RedisTemplate<String, String> rt = new RedisTemplate<>();
        rt.setConnectionFactory(connectionFactory);
        StringRedisSerializer stringSerializer = new StringRedisSerializer();
        rt.setKeySerializer(stringSerializer);
        rt.setValueSerializer(stringSerializer);
        rt.afterPropertiesSet();
        return rt;
    }
}
