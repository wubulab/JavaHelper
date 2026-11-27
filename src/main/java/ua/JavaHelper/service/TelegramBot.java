package ua.JavaHelper.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.commands.SetMyCommands;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.methods.updatingmessages.EditMessageText;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.commands.BotCommand;
import org.telegram.telegrambots.meta.api.objects.commands.scope.BotCommandScopeDefault;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import ua.JavaHelper.config.BotConfig;
import ua.JavaHelper.model.Question;
import ua.JavaHelper.model.Topic;
import ua.JavaHelper.model.User;
import ua.JavaHelper.model.UserTopicState;
import ua.JavaHelper.repository.QuestionRepository;
import ua.JavaHelper.repository.TopicRepository;
import ua.JavaHelper.repository.UserRepository;
import ua.JavaHelper.repository.UserTopicStateRepository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;

@Slf4j
@Component
public class TelegramBot extends TelegramLongPollingBot {

    private final BotConfig config;
    private final UserRepository userRepository;
    private final QuestionRepository questionRepository;
    private final TopicRepository topicRepository;
    private final UserTopicStateRepository userTopicStateRepository;
    private final BKTService bktService;
    private final Random random = new Random();

    static final String HELP_TEXT = "Цей бот створений для того щоб розповісти вам про Java.\n\n" +
            "Ви можете виконувати команди з головного меню зліва або ввівши команду:\n\n" +
            "Введіть /start, щоб побачити привітання\n\n" +
            "Введіть /mydata, щоб переглянути збережені дані про вас\n\n" +
            "Введіть /deletemydata, щоб видалити збережені дані про вас \n\n" +
            "Введіть /settings, щоб встановити параметри бота \n\n" +
            "Введіть /java_help - переглянути список команд про Java\n\n" +
            "Введіть /help, щоб побачити це повідомлення знову \n\n";

    static final String JAVA_HELP_TEXT = "Ось список команд які стосуються Java :\n\n" +
            "Ви можете виконувати команди з головного меню зліва або ввівши команду:\n\n" +
            "Введіть /Roadmap - переглянути мапу розробника\n\n" +
            "Введіть /AboutJava - Що таке Java\n\n" +
            "Введіть /Links - переглянути корисні посилання";

    static final String ABOUT_JAVA_TEXT = "Java – це одна з найпопулярніших мов програмування. " +
            "Її розробила компанія Sun Microsystems під керівництвом Джеймса Гослінга в 1995 році. Гослінг прагнув створити інструмент," +
            " який дасть змогу розробникам писати код один раз і запускати його на будь-якій платформі без необхідності перекомпіляції (принцип WORA – Write Once and Run Anywhere). І в нього вийшло!\n" +
            "\n" +
            "Завдяки широким можливостям, бібліотекам і портативності Java дозволяє створювати ПЗ для різних компаній і сфер: ігри, мобільні застосунки, корпоративні рішення тощо. " + "\n" +
            "\n" +
            "Більше про джава можна прочитати в статті: " + "\n" + "https://goit.global/ua/articles/shcho-take-java-i-de-vona-vykorystovuietsia/";

    static final String ROADMAP_TEXT = "https://medium.com/javarevisited/the-java-programmer-roadmap-f9db163ef2c2";

    static final String LINKS_TEXT = "Сайт з більшістю основної інформації про джаву, для новачків і не тільки: " + "https://www.javatpoint.com/java-tutorial" + "\n" +
            "Сайт з переліком залежностей для maven: " + "\n" + "https://mvnrepository.com/" + "\n" +
            "Офіційний сайт Spring: " + "\n" + "https://spring.io/projects/spring-framework" + "\n" +
            "Туторіал по Java на github: " + "\n" + "https://github.com/in28minutes/java-tutorial-for-beginners" + "\n" +
            "Туторіал по Java на youtube для новачків: " + "\n" + "https://www.youtube.com/watch?v=eIrMbAQSU34&ab_channel=ProgrammingwithMosh" + "\n" +
            "Туторіал по Java на youtube для новачків (довший): " + "\n" + "https://www.youtube.com/watch?v=A74TOX803D0&ab_channel=freeCodeCamp.org";

    public TelegramBot(BotConfig config,
                       UserRepository userRepository,
                       QuestionRepository questionRepository,
                       TopicRepository topicRepository,
                       UserTopicStateRepository userTopicStateRepository,
                       BKTService bktService) {
        this.config = config;
        this.userRepository = userRepository;
        this.questionRepository = questionRepository;
        this.topicRepository = topicRepository;
        this.userTopicStateRepository = userTopicStateRepository;
        this.bktService = bktService;
        log.info("=== Створення TelegramBot ===");
        log.info("Bot name: {}", config.getBotName());
        List<BotCommand> listOfCommands = new ArrayList<>();
        // ВАЖЛИВО: Telegram очікує команди БЕЗ символу '/'
        listOfCommands.add(new BotCommand("start", "отримати вітальне повідомлення"));
        listOfCommands.add(new BotCommand("help", "показати доступні команди"));
        listOfCommands.add(new BotCommand("learn", "почати адаптивне навчання"));
        listOfCommands.add(new BotCommand("mydata", "отримати дані про мене"));
        listOfCommands.add(new BotCommand("deletemydata", "видалити дані про мене"));
        listOfCommands.add(new BotCommand("java_help", "переглянути список команд про java"));
        listOfCommands.add(new BotCommand("roadmap", "переглянути мапу java розробника"));
        listOfCommands.add(new BotCommand("aboutjava", "Що таке Java"));
        listOfCommands.add(new BotCommand("links", "переглянути корисні посилання"));
        listOfCommands.add(new BotCommand("settings", "встановити мої параметри"));

        try {
            this.execute(new SetMyCommands(listOfCommands, new BotCommandScopeDefault(), null));
            log.info("Команди бота успішно налаштовані");
        } catch (TelegramApiException e) {
            log.error("Помилка налаштування списку команд бота: {}", e.getMessage(), e);
        }
    }

    private void handleMyDataCommand(long chatId) {
        userRepository.findById(chatId).ifPresentOrElse(user -> {
            String info = String.format("Ваші дані:%n- Ім'я: %s%n- ChatId: %d%n- Зареєстрований: %s",
                    user.getFirstName() != null ? user.getFirstName() : "(немає)",
                    user.getChatId(),
                    user.getRegisteredAt() != null ? user.getRegisteredAt() : "(невідомо)");
            sendMessage(chatId, info);
        }, () -> sendMessage(chatId, "Дані не знайдені. Спробуйте команду /start або /learn для створення профілю."));
    }

    private void handleDeleteMyDataCommand(long chatId) {
        boolean existed = userRepository.existsById(chatId);
        if (existed) {
            // Видаляємо залежні стани знань користувача перед видаленням акаунта
            try {
                // Ліниво: пройдемося по всіх темах і видалимо стани, якщо існують
                topicRepository.findAll().forEach(topic ->
                        userTopicStateRepository.findByUserAndTopic(
                                        userRepository.findById(chatId).orElse(null), topic)
                                .ifPresent(state -> userTopicStateRepository.deleteById(state.getId()))
                );
            } catch (Exception e) {
                log.warn("Не вдалося почистити стани знань користувача {}: {}", chatId, e.getMessage());
            }
            userRepository.deleteById(chatId);
            sendMessage(chatId, "Ваші дані успішно видалені.");
        } else {
            sendMessage(chatId, "Дані не знайдені.");
        }
    }


    @Override
    public String getBotUsername() {
        return config.getBotName();
    }

    @Override
    public String getBotToken() {
        return config.getToken();
    }

    @Override
    public void onUpdateReceived(Update update) {
        log.debug("Отримано update: {}", update.getUpdateId());
        if (update.hasMessage() && update.getMessage().hasText()) {
            String messageText = update.getMessage().getText();
            String command = messageText == null ? "" : messageText.trim().toLowerCase();
            long chatId = update.getMessage().getChatId();
            log.info("Отримано повідомлення від chatId={}: {}", chatId, messageText);

            switch (command) {
                case "/start":
                    startCommandReceived(chatId, update.getMessage().getChat().getFirstName());
                    break;

                case "/help":
                    sendMessage(chatId, HELP_TEXT);
                    break;

                case "/learn":
                    handleLearnCommand(update);
                    break;

                case "/mydata":
                    handleMyDataCommand(chatId);
                    break;

                case "/deletemydata":
                    handleDeleteMyDataCommand(chatId);
                    break;

                case "/java_help":
                    sendMessage(chatId, JAVA_HELP_TEXT);
                    break;

                case "/links":
                    sendMessage(chatId, LINKS_TEXT);
                    break;

                case "/aboutjava":
                    sendMessage(chatId, ABOUT_JAVA_TEXT);
                    break;

                case "/roadmap":
                    sendMessage(chatId, ROADMAP_TEXT);
                    break;


                default:
                    sendMessage(chatId, "Вибачте, команда не знайдена");
                    break;
            }
        } else if (update.hasCallbackQuery()) {
            handleCallbackQuery(update.getCallbackQuery());
        }
    }

    private void startCommandReceived(long chatId, String userName) {
        String answer = "Привіт, " + userName + " " + ", приємно познайомитись!" + "\n" + "Я твій бот-помічкник JavaHelper," +
                " який розповість тобі про Java, та поділиться цікавими матеріалами про цю мову програмування";
        log.info("Replied to user {}", userName);

        sendMessage(chatId, answer);
    }

    private void sendMessage(long chatId, String textToSend) {
        SendMessage sendMessage = new SendMessage();
        sendMessage.setChatId(String.valueOf(chatId));
        sendMessage.setText(textToSend);
        try {
            execute(sendMessage);
        } catch (TelegramApiException e) {
            log.error("Сталася помилка: {}", e.getMessage());
        }
    }

    private void handleLearnCommand(Update update) {
        long chatId = update.getMessage().getChatId();
        String firstName = update.getMessage().getChat().getFirstName();
        log.info("Команда /learn від користувача: chatId={}, firstName={}", chatId, firstName);

        User user = findOrCreateUser(chatId, firstName);
        sendNextQuestion(chatId, user);
    }

    private User findOrCreateUser(long chatId, String firstName) {
        return userRepository.findById(chatId).orElseGet(() -> {
            User newUser = new User();
            newUser.setChatId(chatId);
            newUser.setFirstName(firstName);
            newUser.setRegisteredAt(LocalDateTime.now());
            User savedUser = userRepository.save(newUser);
            log.info("Created new user: chatId={}, firstName={}", chatId, firstName);
            return savedUser;
        });
    }

    private void sendNextQuestion(long chatId, User user) {
        log.debug("Пошук наступної теми для користувача: {}", user.getChatId());
        Topic nextTopic = findNextTopicForUser(user);

        if (nextTopic == null) {
            log.info("Користувач {} засвоїв усі теми!", user.getChatId());
            sendMessage(chatId, "🎉 Вітаю! Ти засвоїв увесь курс!");
            return;
        }
        log.info("Наступна тема для користувача {}: {} (id={})", user.getChatId(), nextTopic.getName(), nextTopic.getId());

        List<Question> topicQuestions = questionRepository.findAll().stream()
                .filter(q -> q.getTopic() != null && q.getTopic().getId().equals(nextTopic.getId()))
                .toList();

        if (topicQuestions.isEmpty()) {
            sendMessage(chatId, "На жаль, для теми '" + nextTopic.getName() + "' немає питань.");
            return;
        }

        Question question = topicQuestions.get(random.nextInt(topicQuestions.size()));
        log.info("Відправка питання id={} користувачу chatId={}", question.getId(), chatId);
        sendQuestionWithButtons(chatId, question);
    }

    private Topic findNextTopicForUser(User user) {
        List<Topic> allTopics = topicRepository.findAll();
        allTopics.sort((t1, t2) -> {
            int order1 = t1.getOrderIndex() != null ? t1.getOrderIndex() : Integer.MAX_VALUE;
            int order2 = t2.getOrderIndex() != null ? t2.getOrderIndex() : Integer.MAX_VALUE;
            return Integer.compare(order1, order2);
        });

        for (Topic topic : allTopics) {
            Optional<UserTopicState> stateOpt = userTopicStateRepository.findByUserAndTopic(user, topic);
            double probability = stateOpt.map(UserTopicState::getProbability).orElse(0.0);

            if (probability < 0.95) {
                return topic;
            }
        }

        return null;
    }

    private void sendQuestionWithButtons(long chatId, Question question) {
        SendMessage message = new SendMessage();
        message.setChatId(String.valueOf(chatId));
        message.setText("❓ " + question.getText());

        InlineKeyboardMarkup markup = new InlineKeyboardMarkup();
        List<List<InlineKeyboardButton>> keyboard = new ArrayList<>();

        keyboard.add(createButtonRow("A) " + question.getOptionA(), "ANS:" + question.getId() + ":1"));
        keyboard.add(createButtonRow("B) " + question.getOptionB(), "ANS:" + question.getId() + ":2"));
        keyboard.add(createButtonRow("C) " + question.getOptionC(), "ANS:" + question.getId() + ":3"));
        keyboard.add(createButtonRow("D) " + question.getOptionD(), "ANS:" + question.getId() + ":4"));

        markup.setKeyboard(keyboard);
        message.setReplyMarkup(markup);

        try {
            execute(message);
        } catch (TelegramApiException e) {
            log.error("Помилка відправки питання: {}", e.getMessage());
        }
    }

    private List<InlineKeyboardButton> createButtonRow(String text, String callbackData) {
        InlineKeyboardButton button = new InlineKeyboardButton();
        button.setText(text);
        button.setCallbackData(callbackData);
        List<InlineKeyboardButton> row = new ArrayList<>();
        row.add(button);
        return row;
    }

    private void handleCallbackQuery(CallbackQuery callbackQuery) {
        String callbackData = callbackQuery.getData();
        long chatId = callbackQuery.getMessage().getChatId();
        int messageId = callbackQuery.getMessage().getMessageId();
        String firstName = callbackQuery.getFrom().getFirstName();
        log.info("CallbackQuery від chatId={}: {}", chatId, callbackData);

        if (callbackData == null || !callbackData.startsWith("ANS:")) {
            log.warn("Невідомий callbackData: {}", callbackData);
            return;
        }

        try {
            String[] parts = callbackData.split(":");
            if (parts.length != 3) {
                log.error("Invalid callback data format: {}", callbackData);
                return;
            }

            long questionId = Long.parseLong(parts[1]);
            int optionIndex = Integer.parseInt(parts[2]);

            Optional<Question> questionOpt = questionRepository.findById(questionId);
            if (questionOpt.isEmpty()) {
                editMessage(chatId, messageId, "❌ Питання не знайдено.");
                return;
            }

            Question question = questionOpt.get();
            if (question.getTopic() == null) {
                editMessage(chatId, messageId, "❌ Тема питання не знайдена.");
                return;
            }

            User user = findOrCreateUser(chatId, firstName);
            String userAnswer = getAnswerLetter(optionIndex);
            boolean isCorrect = userAnswer.equalsIgnoreCase(question.getCorrectAnswer());

            bktService.updateKnowledge(user, question.getTopic(), isCorrect);

            Optional<UserTopicState> stateOpt = userTopicStateRepository.findByUserAndTopic(user, question.getTopic());
            double newProbability = stateOpt.map(UserTopicState::getProbability).orElse(0.0);

            log.info("User answer processed: userId={}, topicId={}, topicName={}, isCorrect={}, newProbability={}",
                    user.getChatId(),
                    question.getTopic().getId(),
                    question.getTopic().getName(),
                    isCorrect,
                    newProbability);

            String resultMessage = isCorrect
                    ? "✅ Правильно!\n"
                    : "❌ Помилка. Правильна відповідь: " + question.getCorrectAnswer() + "\n";

            resultMessage += String.format("\n📊 Рівень знань теми '%s': %.1f%%",
                    question.getTopic().getName(),
                    newProbability * 100);

            editMessage(chatId, messageId, resultMessage);

            sendNextQuestion(chatId, user);

        } catch (NumberFormatException e) {
            log.error("Error parsing callback data: {}", callbackData, e);
        } catch (Exception e) {
            log.error("Error handling callback query", e);
        }
    }

    private String getAnswerLetter(int optionIndex) {
        return switch (optionIndex) {
            case 1 -> "A";
            case 2 -> "B";
            case 3 -> "C";
            case 4 -> "D";
            default -> "";
        };
    }

    private void editMessage(long chatId, int messageId, String text) {
        EditMessageText editMessage = new EditMessageText();
        editMessage.setChatId(String.valueOf(chatId));
        editMessage.setMessageId(messageId);
        editMessage.setText(text);

        try {
            execute(editMessage);
        } catch (TelegramApiException e) {
            log.error("Помилка редагування повідомлення: {}", e.getMessage());
        }
    }

}


