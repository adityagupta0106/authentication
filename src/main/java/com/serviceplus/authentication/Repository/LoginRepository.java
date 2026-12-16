package com.serviceplus.authentication.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.serviceplus.authentication.Entity.LoginDetails;

@Repository
public interface LoginRepository extends JpaRepository<LoginDetails, Long>{

	@Query(value = "SELECT model FROM LoginDetails model WHERE model.signNo=?1",nativeQuery = false)
	public LoginDetails getUser(String signNo);
 
}
