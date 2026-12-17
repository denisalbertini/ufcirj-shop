package com.ufcirj.shop.session;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.serializer.GenericJacksonJsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializer;
import tools.jackson.databind.jsontype.BasicPolymorphicTypeValidator;

@Configuration
public class SessionConfig {
  @Bean
  RedisSerializer<Object> springSessionDefaultRedisSerializer() {
    BasicPolymorphicTypeValidator validator = BasicPolymorphicTypeValidator
      .builder()
      .allowIfSubType("com.ufcirj.")
      .allowIfSubType("java.util.")
      .allowIfSubType("java.math.")
      .build();

    return GenericJacksonJsonRedisSerializer.builder().enableDefaultTyping(validator).build();
  }
}
