package com.serviceplus.authentication.service;

public interface RedisService {

	void addToRedisCache(Object user,String uuid);
	
	boolean addNonActivatedUser(String identifier,String uName);

	String fetchFromNonActivatedUsersList(String value);

	void removeFromList(String listName,String value);

	void revokeLoginKey(String key);
	
	 Object fetchFromRedisCache(String key,Class<?> clazz);

    void putValue(String key, String value,Long minutes);

    String getValue(String key);
}
