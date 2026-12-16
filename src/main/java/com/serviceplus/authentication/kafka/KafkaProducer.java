package com.serviceplus.authentication.kafka;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class KafkaProducer{

	private static final Logger KafkaLogger = LogManager.getLogger("KafkaLogger");
	
	@Autowired
	private KafkaTemplate<String, String> kafkaTemplate;
    
    public boolean sendMessage(String topic,String key, String message) {
    	try {
    		KafkaLogger.info("Sending message to topic {} with key {} and message {}",topic,key,message);
    		kafkaTemplate.send(topic, key, message);
    		return true;
    	}
    	catch(Exception e) {
    		e.printStackTrace();
    		KafkaLogger.info("[1]Unable to send message for topic {} with key {} with error {}",topic,key,e.getMessage());
    		return false;
    	}
    }

}
