package ru.urfu.student.project.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import ru.urfu.student.project.model.Athlete;
import ru.urfu.student.project.model.Patient;
import ru.urfu.student.project.model.Person;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Reads and writes people as a JSON collection. */
public class PeopleStorageService {
    private static final TypeReference<List<PersonData>> PEOPLE_TYPE = new TypeReference<>() {};

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final Path filePath;

    public PeopleStorageService(Path filePath) {
        this.filePath = filePath;
    }

    public List<Person> load() throws IOException {
        if (Files.notExists(filePath)) {
            return new ArrayList<>();
        }

        List<PersonData> records = objectMapper.readValue(filePath.toFile(), PEOPLE_TYPE);
        List<Person> people = new ArrayList<>(records.size());
        for (PersonData record : records) {
            people.add(toPerson(record));
        }
        return people;
    }

    public void save(List<Person> people) throws IOException {
        Path parent = filePath.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }

        List<PersonData> records = people.stream().map(PeopleStorageService::toRecord).toList();
        objectMapper.writerWithDefaultPrettyPrinter().writeValue(filePath.toFile(), records);
    }

    private static PersonData toRecord(Person person) {
        if (person instanceof Athlete athlete) {
            return new PersonData("athlete", athlete.getName(), athlete.getWeight(), athlete.getHeight(),
                    athlete.getMusclePercent(), null);
        }
        if (person instanceof Patient patient) {
            return new PersonData("patient", patient.getName(), patient.getWeight(), patient.getHeight(),
                    null, patient.getAge());
        }
        return new PersonData("person", person.getName(), person.getWeight(), person.getHeight(), null, null);
    }

    private static Person toPerson(PersonData record) {
        return switch (record.type()) {
            case "athlete" -> new Athlete(record.name(), record.weight(), record.height(), record.musclePercent());
            case "patient" -> new Patient(record.name(), record.weight(), record.height(), record.age());
            case "person" -> new Person(record.name(), record.weight(), record.height());
            default -> throw new IllegalArgumentException("Неизвестный тип человека в JSON: " + record.type());
        };
    }

    private record PersonData(String type, String name, double weight, double height,
                              Double musclePercent, Integer age) {}
}
