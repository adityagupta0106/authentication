package com.serviceplus.authentication.Repository;

import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import org.springframework.transaction.annotation.Transactional;

@Repository
public class CustomQueryRepository  extends JPADao<Long, Object>{

    @PersistenceContext
    private EntityManager em;

    @Transactional
	public void mergeEntity(Object entity) {
		try {
			em.merge(entity);
		}
		catch(Exception e) {
            e.printStackTrace();
			throw e;
		}
	}

}
