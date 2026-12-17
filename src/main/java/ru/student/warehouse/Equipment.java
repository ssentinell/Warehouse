package ru.student.warehouse;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDate;

@Entity
@Table(name = "equipment")
public class Equipment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Заполните поле")
    @Size(max = 120, message = "Максимум 120 символов")
    @Column(name = "вид_техники")
    private String вид_техники;

    @NotBlank(message = "Заполните поле")
    @Size(max = 120, message = "Максимум 120 символов")
    private String category;

    @NotNull(message = "Заполните поле")
    @PastOrPresent(message = "Дата не может быть в будущем")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate arrival;

    @PastOrPresent(message = "Дата не может быть в будущем")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate departure;

    @NotBlank(message = "Заполните поле")
    @Size(max = 120, message = "Максимум 120 символов")
    private String driver;

    public Long getId() { return id; }

    public String getВид_техники() { return вид_техники; }
    public void setВид_техники(String value) { вид_техники = value == null ? null : value.strip(); }

    public String getCategory() { return category; }
    public void setCategory(String value) { category = value == null ? null : value.strip(); }

    public LocalDate getArrival() { return arrival; }
    public void setArrival(LocalDate value) { arrival = value; }

    public LocalDate getDeparture() { return departure; }
    public void setDeparture(LocalDate value) { departure = value; }

    public String getDriver() { return driver; }
    public void setDriver(String value) { driver = value == null ? null : value.strip(); }
}
