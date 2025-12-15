package generators;

import entities.Author;

import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

public class AuthorGenerator {
    private static final String[] MALE_FIRST_NAMES = {
            "Александр", "Алексей", "Анатолий", "Андрей", "Антон", "Аркадий", "Арсений", "Артём",
            "Борис", "Вадим", "Валентин", "Валерий", "Василий", "Виктор", "Виталий", "Владимир",
            "Владислав", "Всеволод", "Вячеслав", "Геннадий", "Георгий", "Герман", "Глеб", "Григорий",
            "Даниил", "Денис", "Дмитрий", "Евгений", "Егор", "Иван", "Игорь", "Илья", "Константин",
            "Кирилл", "Лев", "Леонид", "Максим", "Марат", "Марк", "Матвей", "Михаил", "Никита",
            "Николай", "Олег", "Павел", "Пётр", "Роман", "Руслан", "Семён", "Сергей", "Станислав",
            "Степан", "Тимофей", "Фёдор", "Юрий", "Яков", "Ярослав"
    };
    private static final String[] FEMALE_FIRST_NAMES = {
            "Александра", "Алина", "Алиса", "Алла", "Анастасия", "Ангелина", "Анжела", "Анна",
            "Антонина", "Валентина", "Валерия", "Варвара", "Василиса", "Вера", "Вероника",
            "Виктория", "Галина", "Дарья", "Диана", "Ева", "Евгения", "Екатерина", "Елена",
            "Елизавета", "Жанна", "Зинаида", "Зоя", "Ирина", "Карина", "Кира", "Клавдия",
            "Ксения", "Лариса", "Лидия", "Любовь", "Людмила", "Маргарита", "Марина", "Мария",
            "Надежда", "Наталья", "Нина", "Оксана", "Олеся", "Ольга", "Полина", "Раиса",
            "Регина", "Римма", "Светлана", "София", "Таисия", "Тамара", "Татьяна", "Ульяна",
            "Юлия", "Яна"
    };
    private static final String[] MALE_LAST_NAMES = {
            "Иванов", "Петров", "Сидоров", "Смирнов", "Кузнецов", "Попов", "Васильев", "Соколов",
            "Михайлов", "Новиков", "Фёдоров", "Морозов", "Волков", "Алексеев", "Лебедев",
            "Семёнов", "Егоров", "Павлов", "Козлов", "Степанов", "Николаев", "Орлов", "Андреев",
            "Макаров", "Никитин", "Захаров", "Зайцев", "Соловьёв", "Борисов", "Яковлев",
            "Григорьев", "Романов", "Воробьёв", "Сергеев", "Фомин", "Филиппов", "Марков",
            "Белов", "Тимофеев", "Кириллов", "Максимов", "Владимиров", "Исаев", "Гусев",
            "Тихонов", "Кудрявцев", "Баранов", "Куликов", "Карпов", "Афанасьев", "Власов",
            "Ковальский", "Домбровский", "Сокольский", "Белинский", "Высоцкий", "Троицкий",
            "Савицкий", "Малиновский", "Янковский", "Островский", "Заславский", "Красовский",
            "Милославский", "Богуславский", "Ярославский", "Вяземский", "Оболенский", "Щербацкий"
    };

    private static final String[] FEMALE_LAST_NAMES = {
            "Иванова", "Петрова", "Сидорова", "Смирнова", "Кузнецова", "Попова", "Васильева", "Соколова",
            "Михайлова", "Новикова", "Фёдорова", "Морозова", "Волкова", "Алексеева", "Лебедева",
            "Семёнова", "Егорова", "Павлова", "Козлова", "Степанова", "Николаева", "Орлова", "Андреева",
            "Макарова", "Никитина", "Захарова", "Зайцева", "Соловьёва", "Борисова", "Яковлева",
            "Григорьева", "Романова", "Воробьёва", "Сергеева", "Фомина", "Филиппова", "Маркова",
            "Белова", "Тимофеева", "Кириллова", "Максимова", "Владимирова", "Исаева", "Гусева",
            "Тихонова", "Кудрявцева", "Баранова", "Куликова", "Карпова", "Афанасьева", "Власова",
            "Ковальская", "Домбровская", "Сокольская", "Белинская", "Высоцкая", "Троицкая",
            "Савицкая", "Малиновская", "Янковская", "Островская", "Заславская", "Красовская",
            "Милославская", "Богуславская", "Ярославская", "Вяземская", "Оболенская", "Щербацкая"
    };
    private static final String[] MALE_NATIONALITIES = {
            "русский", "украинец", "белорус", "казах", "армянин", "азербайджанец", "грузин",
            "узбек", "таджик", "киргиз", "туркмен", "молдаванин", "литовец", "латыш", "эстонец",
            "американец", "канадец", "британец", "француз", "немец", "итальянец", "испанец",
            "португалец", "голландец", "бельгиец", "швейцарец", "австриец", "швед", "норвежец",
            "финн", "данец", "поляк", "чех", "словак", "венгр", "румын", "болгарин", "серб",
            "хорват", "грек", "турок", "китаец", "японец", "кореец", "вьетнамец", "индиец",
            "араб", "египтянин", "израильтянин", "бразилец", "аргентинец", "мексиканец", "австралиец"
    };

    private static final String[] FEMALE_NATIONALITIES = {
            "русская", "украинка", "белоруска", "казашка", "армянка", "азербайджанка", "грузинка",
            "узбечка", "таджичка", "киргизка", "туркменка", "молдаванка", "литовка", "латышка", "эстонка",
            "американка", "канадка", "британка", "француженка", "немка", "итальянка", "испанка",
            "португалка", "голландка", "бельгийка", "швейцарка", "австрийка", "шведка", "норвежка",
            "финка", "датчанка", "полька", "чешка", "словачка", "венгерка", "румынка", "болгарка", "сербка",
            "хорватка", "гречанка", "турчанка", "китаянка", "японка", "кореянка", "вьетнамка", "индианка",
            "арабка", "египтянка", "израильтянка", "бразильянка", "аргентинка", "мексиканка", "австралийка"
    };

    public List<Author> generateAuthors(int count) {
        List<Author> authors = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            authors.add(generateAuthor());
        }
        return authors;
    }

    public List<Author> generateAuthorsOptimized(int count) {
        List<Author> authors = new ArrayList<>(count);
        int progressInterval = Math.max(1, count / 10);

        for (int i = 0; i < count; i++) {
            authors.add(generateAuthorOptimized(i));


        }

        return authors;
    }

    private Author generateAuthor() {
        int authorId = generateUniqueId();
        boolean isMale = random.nextBoolean();

        String firstName = isMale ?
                MALE_FIRST_NAMES[random.nextInt(MALE_FIRST_NAMES.length)] :
                FEMALE_FIRST_NAMES[random.nextInt(FEMALE_FIRST_NAMES.length)];

        String lastName = isMale ?
                MALE_LAST_NAMES[random.nextInt(MALE_LAST_NAMES.length)] :
                FEMALE_LAST_NAMES[random.nextInt(FEMALE_LAST_NAMES.length)];

        String nationality = isMale ?
                MALE_NATIONALITIES[random.nextInt(MALE_NATIONALITIES.length)] :
                FEMALE_NATIONALITIES[random.nextInt(FEMALE_NATIONALITIES.length)];

        LocalDate birthDate = generateRandomDate(1920, 2000);
        boolean isAlive = random.nextDouble() > 0.3;

        return new Author(authorId, firstName, lastName, birthDate, nationality, isAlive);
    }

    private Author generateAuthorOptimized(int index) {
        int authorId = 1000 + index;
        boolean isMale = index % 2 == 0;

        String firstName = isMale ?
                MALE_FIRST_NAMES[index % MALE_FIRST_NAMES.length] :
                FEMALE_FIRST_NAMES[index % FEMALE_FIRST_NAMES.length];

        String lastName = isMale ?
                MALE_LAST_NAMES[index % MALE_LAST_NAMES.length] :
                FEMALE_LAST_NAMES[index % FEMALE_LAST_NAMES.length];

        String nationality = isMale ?
                MALE_NATIONALITIES[index % MALE_NATIONALITIES.length] :
                FEMALE_NATIONALITIES[index % FEMALE_NATIONALITIES.length];

        int year = 1920 + (index % 80);
        int month = 1 + (index % 12);
        int day = 1 + (index % 28);
        LocalDate birthDate = LocalDate.of(year, month, day);

        boolean isAlive = (index % 4) != 0;

        return new Author(authorId, firstName, lastName, birthDate, nationality, isAlive);
    }

    private final Random random = new Random();
    private final Set<Integer> generatedIds = new HashSet<>();

    private int generateUniqueId() {
        int id;
        do {
            id = 1000 + random.nextInt(9000);
        } while (generatedIds.contains(id));
        generatedIds.add(id);
        return id;
    }

    private LocalDate generateRandomDate(int startYear, int endYear) {
        long minDay = LocalDate.of(startYear, 1, 1).toEpochDay();
        long maxDay = LocalDate.of(endYear, 12, 31).toEpochDay();
        long randomDay = ThreadLocalRandom.current().nextLong(minDay, maxDay);
        return LocalDate.ofEpochDay(randomDay);
    }
}