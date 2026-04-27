package com.readna.common.config;

import com.readna.password_reset.cache.PasswordResetCache;
import com.readna.common.constants.CacheName;
import com.readna.common.constants.Expiration;
import com.readna.common.security.principal.AuthUserPrincipal;
import com.readna.user.model.UserProfile;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.serializer.JacksonJsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;

import java.util.HashMap;
import java.util.Map;

@Configuration
@EnableCaching
public class RedisConfig {

    @Bean
    public RedisCacheManager cacheManager(RedisConnectionFactory connectionFactory) {

        Map<String, RedisCacheConfiguration> cacheConfigs = new HashMap<>();

        RedisCacheConfiguration userProfileCache = RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(Expiration.REFRESH_TOKEN)
                .disableCachingNullValues()
                .serializeValuesWith(
                        RedisSerializationContext.SerializationPair.fromSerializer(new JacksonJsonRedisSerializer<>(AuthUserPrincipal.class)));
        cacheConfigs.put(CacheName.REFRESH_TOKENS, userProfileCache);

        RedisCacheConfiguration passwordResetTokenCache = RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(Expiration.PASSWORD_RESET_TOKEN)
                .disableCachingNullValues()
                .serializeValuesWith(
                        RedisSerializationContext.SerializationPair.fromSerializer(new JacksonJsonRedisSerializer<>(PasswordResetCache.class)));
        cacheConfigs.put(CacheName.PASSWORD_RESET_TOKENS, passwordResetTokenCache);

        RedisCacheConfiguration userCache = RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(Expiration.REFRESH_TOKEN)
                .disableCachingNullValues()
                .serializeValuesWith(
                        RedisSerializationContext.SerializationPair.fromSerializer(new JacksonJsonRedisSerializer<>(UserProfile.class)));
        cacheConfigs.put(CacheName.USERS, userCache);

        return RedisCacheManager
                .builder(connectionFactory)
                .withInitialCacheConfigurations(cacheConfigs)
                .build();
    }
}
