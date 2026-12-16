package dev.vitalii.dtekmonitor.core.config;

import dev.vitalii.dtekmonitor.core.model.OutageGroup;
import dev.vitalii.dtekmonitor.core.model.StreetBuildings;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.serializer.JacksonJsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext.SerializationPair;
import org.springframework.data.redis.serializer.StringRedisSerializer;
import tools.jackson.databind.JavaType;
import tools.jackson.databind.ObjectMapper;

import java.time.Duration;
import java.util.List;

@EnableCaching
@Configuration
public class RedisCacheConfig {

    public static final String GROUPS_CACHE = "groups";
    public static final String STREET_BUILDINGS_CACHE = "street-buildings";


    @Bean
    public RedisCacheManager cacheManager(
            RedisConnectionFactory connectionFactory,
            ObjectMapper objectMapper) {

        final RedisCacheConfiguration defaults = RedisCacheConfiguration.defaultCacheConfig()
                .computePrefixWith(cacheName -> "dtek:cache:" + cacheName + ":")
                .disableCachingNullValues()
                .serializeKeysWith(SerializationPair.fromSerializer(new StringRedisSerializer()));

        final JavaType groupType = objectMapper.getTypeFactory()
                .constructCollectionType(List.class, OutageGroup.class);

        final RedisCacheConfiguration groupsConfig = defaults
                .entryTtl(Duration.ofHours(12))
                .serializeValuesWith(
                        SerializationPair.fromSerializer(
                                new JacksonJsonRedisSerializer<>(objectMapper, groupType)
                        )
                );

        final RedisCacheConfiguration streetBuildingsConfig = defaults
                .entryTtl(Duration.ofHours(24))
                .serializeValuesWith(
                        SerializationPair.fromSerializer(
                                new JacksonJsonRedisSerializer<>(objectMapper, StreetBuildings.class)
                        )
                );

        return RedisCacheManager.builder(connectionFactory)
                .cacheDefaults(defaults)
                .withCacheConfiguration(GROUPS_CACHE, groupsConfig)
                .withCacheConfiguration(STREET_BUILDINGS_CACHE, streetBuildingsConfig)
                .build();
    }
}
