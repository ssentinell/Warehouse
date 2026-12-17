package ru.student.warehouse;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:test;MODE=MySQL",
        "spring.datasource.username=sa", "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop", "app.examples=false"
})
@Transactional
class EquipmentTest {
    @Autowired EquipmentRepository repository;
    @Autowired EquipmentService service;
    private final LocalDate today = LocalDate.now().minusDays(2);

    private void add(String name, LocalDate day, int hour) {
        Equipment item = new Equipment();
        item.setВид_техники(name);
        item.setCategory("Бытовая техника");
        item.setArrival(day.minusDays(4));
        if (hour != 0) item.setDeparture(day);
        item.setDriver("Иванов Иван Иванович");
        repository.save(item);
    }

    @Test
    void sortByDayThenName() {
        add("Я", today, 9);
        add("А", today, 21);
        add("Б", today.minusDays(1), 15);
        var rows = service.list(true);
        assertEquals("Б", rows.get(0).getВид_техники());
        assertEquals("А", rows.get(1).getВид_техники());
        assertEquals("Я", rows.get(2).getВид_техники());
        assertEquals("Я", service.list(false).getFirst().getВид_техники());
    }

    @Test
    void countOnlyThirtyDays() {
        add("А", today.minusDays(30), 9);
        add("Б", today.minusDays(29), 10);
        add("В", today, 12);
        add("Г", today, 13);
        add("Д", today.plusDays(1), 14);
        add("На складе", today, 0);
        var days = service.histogram(service.list(true), today);
        assertEquals(30, days.size());
        assertEquals(1, days.get(today.minusDays(29)));
        assertEquals(0, days.get(today.minusDays(1)));
        assertEquals(2, days.get(today));
        assertEquals(3, days.values().stream().mapToInt(Integer::intValue).sum());
    }

    @Test
    void saveAndDelete() {
        add("Монитор", today, 12);
        var item = repository.findAll().getFirst();
        assertNotNull(item.getId());
        assertEquals("Монитор", item.getВид_техники());
        repository.delete(item);
        assertEquals(0, repository.count());
    }
}
