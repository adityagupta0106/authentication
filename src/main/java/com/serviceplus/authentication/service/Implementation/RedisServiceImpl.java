package com.serviceplus.authentication.service.Implementation;

import java.time.Duration;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Primary;
import org.springframework.data.redis.connection.RedisConnection;
import org.springframework.data.redis.connection.RedisServerCommands;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.serviceplus.authentication.Entity.UserSessionObject;
import com.serviceplus.authentication.ExceptionHandler.SPRuntimeError;
import com.serviceplus.authentication.service.RedisService;
import static com.serviceplus.authentication.util.Utility.entityToString;
import static com.serviceplus.authentication.util.ApplicationConstants.REDIS_KEY_EXIPRATION_DURATION_IN_MINUTES;

@Service
@Primary
public class RedisServiceImpl implements RedisService{

	@Autowired
	private RedisTemplate<String, String> template;
	
	
	@Override
	public void addToRedisCache(Object user,String key) {
		String finalJson;
		try {
			finalJson = entityToString(user);
			template.opsForValue().set(key, finalJson,Duration.ofMinutes(REDIS_KEY_EXIPRATION_DURATION_IN_MINUTES));
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	
	@Override
	public boolean addNonActivatedUser(String identifier,String uName) {
		try {
			template.opsForList().leftPush("NonActivatedUsers",identifier + ":" + uName);
		}
		catch(Exception e) {
			e.printStackTrace();
			return false;
		}
		return true;
	}

	@Override
	public String fetchFromNonActivatedUsersList(String value) {
		String returnValue = "";
		try {
			List<String> listValues = template.opsForList().range("NonActivatedUsers", 0, -1);
			if(listValues.contains(value)) {
				returnValue = value; 
			}
		}
		catch(Exception e) {
			e.printStackTrace();
			throw new SPRuntimeError("RDERROR -- 002" , HttpStatus.INTERNAL_SERVER_ERROR);
		}
		return returnValue;
	}

	@Override
	public void removeFromList(String listName,String value) {
		try {
			template.opsForList().remove(listName, 0, value);
		}
		catch(Exception e) {
			e.printStackTrace();
			throw new SPRuntimeError("RDERROR -- 003" , HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	@Override
	public void revokeLoginKey(String key) {
		try {
			template.opsForValue().getAndDelete(key);
		}
		catch(Exception e) {
			e.printStackTrace();
			//throw new SPRuntimeError("RDERROR -- 003" , HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}
	
	@Override
	public Object fetchFromRedisCache(String key,Class<?> clazz) {
		ObjectMapper mapper = new ObjectMapper();
		try {
			String json = template.opsForValue().get(key);			
			Object map = mapper.readValue(json, clazz);
			return map;
		} catch (Exception e) {
			e.printStackTrace();
		}
		
		return null;
	}

    @Override
    public void putValue(String key, String value,Long minutes) {

        template.opsForValue().set(
                key,
                value,
                Duration.ofMinutes(minutes)
        );
    }

    @Override
    public String getValue(String key) {
        return template.opsForValue().get(key);
    }

}
