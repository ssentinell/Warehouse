package ru.student.warehouse;

import java.text.Collator;
import java.time.LocalDate;
import java.util.*;
import org.springframework.stereotype.Service;

@Service
public class EquipmentService {
    private final EquipmentRepository repository;

    public EquipmentService(EquipmentRepository repository) {
        this.repository = repository;
    }

    public List<Equipment> list(boolean sorted) {
        List<Equipment> rows = repository.findAll();
        var russian = Collator.getInstance(Locale.forLanguageTag("ru"));
        russian.setStrength(Collator.SECONDARY);
        Comparator<Equipment> order = Comparator.comparing(Equipment::getArrival)
                .thenComparing(Equipment::getВид_техники, russian)
                .thenComparing(Equipment::getId);
        rows.sort(sorted ? order : Comparator.comparing(Equipment::getId));
        return rows;
    }

    // Сначала заполняем нулями все 30 дней, включая последний день периода.
    public Map<LocalDate, Integer> histogram(List<Equipment> rows, LocalDate end) {
        Map<LocalDate, Integer> days = new LinkedHashMap<>();
        for (int i = 29; i >= 0; i--) {
            days.put(end.minusDays(i), 0);
        }
        for (Equipment row : rows) {
            LocalDate day = row.getDeparture();
            if (days.containsKey(day)) {
                days.put(day, days.get(day) + 1);
            }
        }
        return days;
    }
}
