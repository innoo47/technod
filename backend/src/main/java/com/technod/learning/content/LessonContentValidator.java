package com.technod.learning.content;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import com.technod.learning.domain.Lesson;
import com.technod.learning.domain.Quiz;
import org.springframework.stereotype.Component;

/** 해석한 콘텐츠 전체를 검사한다. 한 번에 고칠 수 있도록 처음 오류에서 멈추지 않고 모두 모은다. */
@Component
public class LessonContentValidator {

	private static final Pattern SLUG = Pattern.compile("[a-z0-9]+(-[a-z0-9]+)*");
	/** {@code /api/lessons/} 바로 아래에서 이미 쓰는 주소. */
	private static final Set<String> RESERVED_SLUGS = Set.of("summary", "progress");
	private static final Pattern BASIC_LINK = Pattern.compile("]\\(basic:([^)\\s]*)");
	private static final int MIN_QUIZZES = 2;
	private static final int MAX_QUIZZES = 3;
	private static final int MIN_OPTIONS = 2;
	/** MySQL TEXT의 한계. H2에는 이 제한이 없어 여기서 먼저 막는다. */
	private static final int BODY_MAX_BYTES = 65_535;

	/** 오류를 {@code 파일 경로: 이유} 형식으로 돌려준다. 문제가 없으면 빈 목록이다. */
	public List<String> validate(List<LessonContent> contents, Set<String> stackNames, Set<String> questionCodes) {
		Set<String> basicSlugs = contents.stream().filter(content -> !content.isMain()).map(LessonContent::slug)
				.collect(Collectors.toSet());
		Map<String, String> pathsBySlug = new HashMap<>();
		Map<String, String> pathsByOrder = new HashMap<>();
		List<String> errors = new ArrayList<>();
		for (LessonContent content : contents) {
			Errors found = new Errors(content.path(), errors);
			checkSlug(content, pathsBySlug, found);
			checkCommon(content, stackNames, found);
			if (content.type() == null) {
				found.add("type은 MAIN 또는 BASIC이어야 한다");
			} else if (content.isMain()) {
				checkMain(content, basicSlugs, questionCodes, pathsByOrder, found);
			} else {
				checkBasic(content, found);
			}
			checkBasicLinks(content, found);
		}
		checkUnitsAreContiguous(contents, errors);
		return errors;
	}

	private void checkSlug(LessonContent content, Map<String, String> pathsBySlug, Errors errors) {
		String slug = content.slug();
		if (!SLUG.matcher(slug).matches() || slug.length() > Lesson.SLUG_MAX_LENGTH) {
			errors.add("파일 이름은 영어 소문자, 숫자, 하이픈으로 %d자까지 쓴다".formatted(Lesson.SLUG_MAX_LENGTH));
		}
		if (RESERVED_SLUGS.contains(slug)) {
			errors.add("파일 이름으로 쓸 수 없는 말이다: " + slug);
		}
		String other = pathsBySlug.putIfAbsent(slug, content.path());
		if (other != null) {
			errors.add("파일 이름이 겹친다: " + other);
		}
	}

	private void checkCommon(LessonContent content, Set<String> stackNames, Errors errors) {
		if (content.stack() == null || !stackNames.contains(content.stack())) {
			errors.add("없는 스택이다: " + content.stack());
		} else if (!content.path().startsWith(folder(content.stack()) + "/")) {
			errors.add("%s의 글은 %s 폴더에 둔다".formatted(content.stack(), folder(content.stack())));
		}
		checkText("title", content.title(), Lesson.TITLE_MAX_LENGTH, errors);
		checkText("summary", content.summary(), Lesson.SUMMARY_MAX_LENGTH, errors);
		if (content.body().isBlank()) {
			errors.add("본문이 비어 있다");
		}
		if (content.body().getBytes(StandardCharsets.UTF_8).length > BODY_MAX_BYTES) {
			errors.add("본문이 너무 길다(UTF-8 %d바이트까지)".formatted(BODY_MAX_BYTES));
		}
	}

	private void checkMain(LessonContent content, Set<String> basicSlugs, Set<String> questionCodes,
			Map<String, String> pathsByOrder, Errors errors) {
		checkText("unit", content.unit(), Lesson.UNIT_MAX_LENGTH, errors);
		if (content.order() == null) {
			errors.add("order가 없다");
		} else {
			String other = pathsByOrder.putIfAbsent(content.stack() + "/" + content.order(), content.path());
			if (other != null) {
				errors.add("order가 겹친다: " + other);
			}
		}
		checkNoDuplicates("basics", content.basics(), errors);
		checkNoDuplicates("questions", content.questions(), errors);
		content.basics().stream().filter(slug -> !basicSlugs.contains(slug))
				.forEach(slug -> errors.add("없는 기초다: " + slug));
		content.questions().stream().filter(code -> !questionCodes.contains(code))
				.forEach(code -> errors.add("없는 질문 코드다: " + code));
		if (content.quizzes().size() < MIN_QUIZZES || content.quizzes().size() > MAX_QUIZZES) {
			errors.add("확인 문제는 %d~%d개여야 한다".formatted(MIN_QUIZZES, MAX_QUIZZES));
		}
		for (int index = 0; index < content.quizzes().size(); index++) {
			checkQuiz("확인 문제 %d번 ".formatted(index + 1), content.quizzes().get(index), content.basics(), errors);
		}
	}

	private void checkQuiz(String label, QuizContent quiz, List<String> basics, Errors errors) {
		if (quiz == null) {
			errors.add(label + "내용이 비어 있다");
			return;
		}
		checkText(label + "question", quiz.question(), Quiz.TEXT_MAX_LENGTH, errors);
		checkText(label + "correct", quiz.correct(), Quiz.TEXT_MAX_LENGTH, errors);
		checkText(label + "hint", quiz.hint(), Quiz.TEXT_MAX_LENGTH, errors);
		List<String> options = Objects.requireNonNullElse(quiz.options(), List.of());
		if (options.size() < MIN_OPTIONS || options.stream().anyMatch(LessonContentValidator::isBlank)) {
			errors.add(label + "보기는 %d개 이상이고 비어 있지 않아야 한다".formatted(MIN_OPTIONS));
		} else if (quiz.answer() < 1 || quiz.answer() > options.size()) {
			errors.add(label + "정답 번호는 1~%d이어야 한다: %d".formatted(options.size(), quiz.answer()));
		}
		if (quiz.basic() == null || !basics.contains(quiz.basic())) {
			errors.add(label + "추천 기초가 basics에 없다: " + quiz.basic());
		}
	}

	private void checkBasic(LessonContent content, Errors errors) {
		if (content.unit() != null || content.order() != null || !content.basics().isEmpty()
				|| !content.questions().isEmpty() || !content.quizzes().isEmpty()) {
			errors.add("기초에는 unit, order, basics, questions, quizzes를 쓰지 않는다");
		}
	}

	/** 본문에서 여는 기초는 응답에 함께 담기도록 {@code basics}에 있어야 한다. */
	private void checkBasicLinks(LessonContent content, Errors errors) {
		BASIC_LINK.matcher(content.body()).results()
				.map(link -> link.group(1))
				.distinct()
				.filter(slug -> !content.basics().contains(slug))
				.forEach(slug -> errors.add("본문에서 연결한 기초가 basics에 없다: " + slug));
	}

	/** 목차는 단원으로 묶어 보여 주므로, 한 단원이 떨어져 있으면 목차와 다음 본문의 순서가 어긋난다. */
	private void checkUnitsAreContiguous(List<LessonContent> contents, List<String> errors) {
		Map<String, List<LessonContent>> mainsByStack = contents.stream()
				.filter(content -> content.isMain() && content.stack() != null && content.order() != null
						&& content.unit() != null)
				.sorted(Comparator.comparing(LessonContent::order))
				.collect(Collectors.groupingBy(LessonContent::stack));
		for (List<LessonContent> mains : mainsByStack.values()) {
			Set<String> seen = new HashSet<>();
			String current = null;
			for (LessonContent main : mains) {
				if (!main.unit().equals(current) && !seen.add(main.unit())) {
					new Errors(main.path(), errors).add("같은 단원의 order는 이어져야 한다: " + main.unit());
				}
				current = main.unit();
			}
		}
	}

	private void checkNoDuplicates(String name, List<String> values, Errors errors) {
		if (new HashSet<>(values).size() != values.size()) {
			errors.add(name + "에 같은 값이 두 번 있다");
		}
	}

	/** 스택의 콘텐츠 폴더 이름. 예: {@code Spring Boot → spring-boot}, {@code HTML·CSS → html-css} */
	private static String folder(String stack) {
		return stack.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "-");
	}

	private void checkText(String name, String value, int maxLength, Errors errors) {
		if (isBlank(value) || value.length() > maxLength) {
			errors.add("%s은(는) 1~%d자로 써야 한다".formatted(name, maxLength));
		}
	}

	private static boolean isBlank(String value) {
		return value == null || value.isBlank();
	}

	/** 오류마다 파일 경로를 붙여 모은다. */
	private record Errors(String path, List<String> all) {

		void add(String reason) {
			all.add(path + ": " + reason);
		}

	}

}
