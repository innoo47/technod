package com.technod.attempt.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class ScoreTest {

	@ParameterizedTest
	@ValueSource(ints = {0, 100})
	void 점수는_0부터_100까지다(int value) {
		assertThat(Score.of(value).value()).isEqualTo(value);
	}

	@ParameterizedTest
	@ValueSource(ints = {-1, 101})
	void 범위를_벗어난_점수는_만들_수_없다(int value) {
		assertThatIllegalArgumentException().isThrownBy(() -> Score.of(value));
	}

	@ParameterizedTest
	@CsvSource({"69, true", "70, false", "71, false"})
	void 기준_점수와_같으면_미만이_아니다(int value, boolean below) {
		assertThat(Score.of(value).isBelow(70)).isEqualTo(below);
	}

}
