package com.tontine.userTontineservice;

import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@Slf4j
class UserTontineServiceApplicationTests {

	@Test
	void contextLoads() {
		log.warn("Test............. ");
	}

	@Test
	@Transactional
	public void givenTransactional_whenCheckingForActiveTransaction_thenReceiveTrue() {

		log.info("Test value: ...... "+TransactionSynchronizationManager.isCurrentTransactionReadOnly());

		assertTrue(TransactionSynchronizationManager.isActualTransactionActive());
	}

}
