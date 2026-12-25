package com.enterprise.rag;

import com.enterprise.rag.util.CosineSimilarityUtils;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.ArrayList;
import java.util.List;


@SpringBootTest
class EnterpriseRagApplicationTests {

	@Test
	void contextLoads() {

		System.out.println(
				CosineSimilarityUtils.cosineSimilarity(
						List.of(1.0, 0.0),
						List.of(1.0, 0.0)
				)
		);

		System.out.println(
				CosineSimilarityUtils.cosineSimilarity(
						List.of(1.0, 0.0),
						List.of(0.0, 1.0)
				)
		);

		System.out.println(
				CosineSimilarityUtils.cosineSimilarity(
						List.of(1.0, 0.0),
						List.of(-1.0, 0.0)
				)
		);
	}

}
