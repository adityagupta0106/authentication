package com.serviceplus.authentication.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.serviceplus.authentication.Config.UserPreLoginSession;


public interface UserPreLoginSessionRepository  extends JpaRepository<UserPreLoginSession, String>{

	@Query(value = "SELECT model FROM UserPreLoginSession model WHERE model.sid=?1",nativeQuery = false)
	public UserPreLoginSession fetchUserPreLoginSession(String sid);
}
