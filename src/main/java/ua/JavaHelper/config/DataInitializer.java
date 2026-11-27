package ua.JavaHelper.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import ua.JavaHelper.model.Question;
import ua.JavaHelper.model.Topic;
import ua.JavaHelper.repository.QuestionRepository;
import ua.JavaHelper.repository.TopicRepository;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final TopicRepository topicRepository;
    private final QuestionRepository questionRepository;

    @Override
    public void run(String... args) throws Exception {
        if (topicRepository.count() == 0) {
            log.info("База даних порожня. Ініціалізація тестових даних...");
            initializeTestData();
            log.info("Тестові дані успішно створені!");
        } else {
            log.info("База даних вже містить дані. Пропускаємо ініціалізацію.");
        }
    }

    private void initializeTestData() {
        Topic topic1 = new Topic();
        topic1.setName("Основи Java");
        topic1.setDescription("Базові концепції мови Java");
        topic1.setOrderIndex(1);
        topicRepository.save(topic1);

        Topic topic2 = new Topic();
        topic2.setName("ООП");
        topic2.setDescription("Об'єктно-орієнтоване програмування");
        topic2.setOrderIndex(2);
        topicRepository.save(topic2);

        Topic topic3 = new Topic();
        topic3.setName("Винятки");
        topic3.setDescription("Обробка винятків в Java");
        topic3.setOrderIndex(3);
        topicRepository.save(topic3);

        Question q1 = new Question();
        q1.setTopic(topic1);
        q1.setText("Який тип даних використовується для цілих чисел в Java?");
        q1.setOptionA("String");
        q1.setOptionB("int");
        q1.setOptionC("float");
        q1.setOptionD("boolean");
        q1.setCorrectAnswer("B");
        questionRepository.save(q1);

        Question q2 = new Question();
        q2.setTopic(topic1);
        q2.setText("Яке ключове слово використовується для створення константи?");
        q2.setOptionA("const");
        q2.setOptionB("constant");
        q2.setOptionC("final");
        q2.setOptionD("static");
        q2.setCorrectAnswer("C");
        questionRepository.save(q2);

        Question q3 = new Question();
        q3.setTopic(topic1);
        q3.setText("Який метод використовується для виведення тексту в консоль?");
        q3.setOptionA("console.log()");
        q3.setOptionB("print()");
        q3.setOptionC("System.out.println()");
        q3.setOptionD("echo()");
        q3.setCorrectAnswer("C");
        questionRepository.save(q3);

        Question q4 = new Question();
        q4.setTopic(topic2);
        q4.setText("Який принцип ООП дозволяє приховувати внутрішню реалізацію?");
        q4.setOptionA("Поліморфізм");
        q4.setOptionB("Інкапсуляція");
        q4.setOptionC("Наслідування");
        q4.setOptionD("Абстракція");
        q4.setCorrectAnswer("B");
        questionRepository.save(q4);

        Question q5 = new Question();
        q5.setTopic(topic2);
        q5.setText("Яке ключове слово використовується для наслідування класу?");
        q5.setOptionA("implements");
        q5.setOptionB("inherits");
        q5.setOptionC("extends");
        q5.setOptionD("super");
        q5.setCorrectAnswer("C");
        questionRepository.save(q5);

        Question q6 = new Question();
        q6.setTopic(topic2);
        q6.setText("Який модифікатор доступу робить поле доступним тільки в межах класу?");
        q6.setOptionA("public");
        q6.setOptionB("protected");
        q6.setOptionC("default");
        q6.setOptionD("private");
        q6.setCorrectAnswer("D");
        questionRepository.save(q6);

        Question q7 = new Question();
        q7.setTopic(topic3);
        q7.setText("Який блок використовується для обробки винятків?");
        q7.setOptionA("if-else");
        q7.setOptionB("try-catch");
        q7.setOptionC("do-while");
        q7.setOptionD("switch-case");
        q7.setCorrectAnswer("B");
        questionRepository.save(q7);

        Question q8 = new Question();
        q8.setTopic(topic3);
        q8.setText("Яке ключове слово використовується для генерації винятку?");
        q8.setOptionA("raise");
        q8.setOptionB("throw");
        q8.setOptionC("error");
        q8.setOptionD("exception");
        q8.setCorrectAnswer("B");
        questionRepository.save(q8);

        Question q9 = new Question();
        q9.setTopic(topic3);
        q9.setText("Який блок виконується завжди, незалежно від винятку?");
        q9.setOptionA("catch");
        q9.setOptionB("try");
        q9.setOptionC("finally");
        q9.setOptionD("else");
        q9.setCorrectAnswer("C");
        questionRepository.save(q9);
    }
}
