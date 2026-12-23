package vn.com.unit.springframework.data.mirage.repository.query;

import static org.assertj.core.api.Assertions.assertThat;

import java.lang.reflect.Method;
import java.util.Arrays;

import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.projection.SpelAwareProxyProjectionFactory;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.core.support.DefaultRepositoryMetadata;
import org.springframework.data.repository.query.Param;

/**
 * Regression test: a normal parameter declared after {@link Pageable} must not hide the pageable parameter.
 */
class MirageQueryMethodParametersTest {

	static class Dto {
	}

	interface SampleRepository extends Repository<Dto, Long> {

		Page<Dto> pageableOnly(Pageable pageable);

		Page<Dto> normalBeforePageable(@Param("s") Dto search, Pageable pageable);

		Page<Dto> normalAfterPageable(@Param("s") Dto search, Pageable pageable, @Param("lang") String lang);

		Page<Dto> pageableFirst(Pageable pageable, String lang);
	}

	private static MirageQueryMethod queryMethod(String name) {
		Method method = Arrays.stream(SampleRepository.class.getMethods()).filter(m -> m.getName().equals(name))
				.findFirst().orElseThrow();
		return new MirageQueryMethod(method, new DefaultRepositoryMetadata(SampleRepository.class),
				new SpelAwareProxyProjectionFactory());
	}

	@Test
	void pageableOnly() {
		assertThat(queryMethod("pageableOnly").getParameters().getPageableIndex()).isEqualTo(0);
	}

	@Test
	void normalBeforePageable() {
		assertThat(queryMethod("normalBeforePageable").getParameters().getPageableIndex()).isEqualTo(1);
	}

	@Test
	void normalAfterPageable() {
		assertThat(queryMethod("normalAfterPageable").getParameters().getPageableIndex()).isEqualTo(1);
	}

	@Test
	void pageableFirstWithNormalAfter() {
		assertThat(queryMethod("pageableFirst").getParameters().getPageableIndex()).isEqualTo(0);
	}
}
