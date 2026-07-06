package com.fooddelivery.config;

import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.jcache.JCacheCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.cache.Caching;
import javax.cache.spi.CachingProvider;
import java.net.URISyntaxException;

@Configuration
@EnableCaching
@org.springframework.context.annotation.Profile("!dev")
public class EhcacheConfig {

    private static final String EHCACHE_PROVIDER = "org.ehcache.jsr107.EhcacheCachingProvider";

    @Bean
    public JCacheCacheManager cacheManager() throws URISyntaxException {
        CachingProvider cachingProvider = Caching.getCachingProvider(EHCACHE_PROVIDER);
        javax.cache.CacheManager jCacheManager =
            cachingProvider.getCacheManager(
                getClass().getResource("/ehcache.xml").toURI(),
                getClass().getClassLoader()
            );
        return new JCacheCacheManager(jCacheManager);
    }
}