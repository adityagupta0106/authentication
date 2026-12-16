package com.serviceplus.authentication.kafka;

import static com.serviceplus.authentication.util.Utility.stringToEntity;

import java.util.Optional;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.serviceplus.authentication.Entity.LoginDetails;
import com.serviceplus.authentication.Repository.LoginRepository;
import com.serviceplus.authentication.dto.UserCredentialUpdationDto;

@Service
public class KafkaService {

	@Autowired
	private LoginRepository loginRepository;
	
	private static final Logger KafkaLogger = LogManager.getLogger("KafkaLogger");
	
	public void updateUserCredential(String key, String message) {
		try {
			
			KafkaLogger.info("Data received to updateUserCredential with key {} and message {}",key,message);
			
			UserCredentialUpdationDto user = (UserCredentialUpdationDto) stringToEntity(message,
																			UserCredentialUpdationDto.class);
			
			Optional<LoginDetails> oLoginDetail = loginRepository.findById(user.getUserId());
			
			if(oLoginDetail.isPresent()) {
				LoginDetails credential = oLoginDetail.get();
				credential.setPasswd(user.getPassword());
				credential.setSignNo(user.getSignNo());
				credential.setSpdiStatus(user.getStatus());
				
				loginRepository.saveAndFlush(credential);
			}
            else{
                LoginDetails credential = new LoginDetails();
                credential.setPasswd(user.getPassword());
                credential.setUserId(user.getUserId());
                credential.setSignNo(user.getSignNo());
                credential.setSpdiStatus(user.getStatus());
                loginRepository.saveAndFlush(credential);
            }


            KafkaLogger.info("Credential updated successfully");
			
		}
		catch(Exception e) {
			e.printStackTrace();
			KafkaLogger.info("Unable to merge user credentials");
		}
	}

}
