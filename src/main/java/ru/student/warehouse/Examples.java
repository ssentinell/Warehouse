package ru.student.warehouse;

import java.time.LocalDate;
import java.time.ZoneId;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@ConditionalOnProperty(name = "app.examples", havingValue = "true")
public class Examples implements CommandLineRunner {
    private final EquipmentRepository repository;

    public Examples(EquipmentRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (repository.count() > 0) return;
        LocalDate today = LocalDate.now(ZoneId.of("Europe/Moscow"));
        add(today, "Телевизор", "Видео", 2, 0, "Иванов Семён Олегович");
        add(today, "Ноутбук", "Компьютеры", 2, 1, "Соколов Пётр Ильич");
        add(today, "Монитор", "Компьютеры", 2, null, "Котов Максим Игоревич");
        add(today, "Кофемашина", "Кухня", 4, 0, "Иванов Семён Олегович");
        add(today, "Пылесос", "Уборка", 5, 4, "Кузнецов Глеб Олегович");
        add(today, "Планшет", "Компьютеры", 5, 2, "Котов Максим Игоревич");
        add(today, "Смартфон", "Связь", 7, 4, "Попов Алексей Петрович");
        add(today, "Холодильник", "Кухня", 9, 4, "Иванов Семён Олегович");
        add(today, "Наушники", "Аудио", 11, 8, "Соколов Пётр Ильич");
        add(today, "Телевизор", "Видео", 14, 12, "Орлов Илья Романович");
        add(today, "Колонка", "Аудио", 15, 12, "Попов Алексей Петрович");
        add(today, "Клавиатура", "Компьютеры", 19, 17, "Котов Максим Игоревич");
        add(today, "Чайник", "Кухня", 22, 20, "Орлов Илья Романович");
        add(today, "Принтер", "Оргтехника", 30, 29, "Соколов Пётр Ильич");
        add(today, "Ноутбук", "Компьютеры", 0, null, "Кузнецов Глеб Олегович");
    }

    private void add(LocalDate today, String type, String group, int in, Integer out, String driver) {
        Equipment item = new Equipment();
        item.setВид_техники(type);
        item.setCategory(group);
        item.setArrival(today.minusDays(in));
        if (out != null) item.setDeparture(today.minusDays(out));
        item.setDriver(driver);
        repository.save(item);
    }
}
