package com.nabob;

import static org.assertj.core.api.Assertions.assertThat;

import com.nabob.component.RestStoreEngine;
import com.nabob.component.StoreEngine;
import com.nabob.config.StorageProperties;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class ApplicationTests {

	@Autowired
	private StoreEngine storeEngine;

	@Autowired
	private StorageProperties storageProperties;

	@Test
	void contextLoads() {
		assertThat(storageProperties.getType()).isEqualTo("rest");
		assertThat(storeEngine).isInstanceOf(RestStoreEngine.class);
	}

}
