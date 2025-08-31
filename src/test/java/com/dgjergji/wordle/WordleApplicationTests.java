package com.dgjergji.wordle;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = "wordle.cli.enabled=false") // disabled the CLI runner during tests because it waited for user input and got stuck
class WordleApplicationTests {

	@Test
	void contextLoads() {
	}

}
