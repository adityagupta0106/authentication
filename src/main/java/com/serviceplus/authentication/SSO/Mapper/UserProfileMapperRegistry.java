package com.serviceplus.authentication.SSO.Mapper;

import com.serviceplus.authentication.SSO.Provider.SSOProvider;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Component
public class UserProfileMapperRegistry {

    private final Map<SSOProvider, UserProfileMapper<?>> registry = new EnumMap<>(SSOProvider.class);

    public UserProfileMapperRegistry(List<UserProfileMapper<?>> mappers) {

        for (UserProfileMapper<?> mapper : mappers) {
            registry.put(mapper.getProvider(), mapper);
        }
    }

    @SuppressWarnings("unchecked")
    public <T> UserProfileMapper<T> getMapper(SSOProvider provider) {
        return (UserProfileMapper<T>) registry.get(provider);
    }
}