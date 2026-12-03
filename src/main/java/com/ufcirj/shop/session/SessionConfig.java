package com.ufcirj.shop.session;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.serializer.GenericJacksonJsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializer;

import tools.jackson.databind.jsontype.BasicPolymorphicTypeValidator;

@Configuration
public class SessionConfig {

  @Bean
  RedisSerializer<Object> springSessionDefaultSerializer() {
    BasicPolymorphicTypeValidator validator = BasicPolymorphicTypeValidator.builder()
        .allowIfSubType("com.ufcirj.")
        .allowIfSubType("java.util.")
        .build();

    return GenericJacksonJsonRedisSerializer.builder()
        .enableDefaultTyping(validator)
        .build();
  }
}
