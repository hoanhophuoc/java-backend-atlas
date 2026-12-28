package atlas.java27.persistence;

import java.time.LocalDate;

public record NewBook(String title, String isbn, LocalDate publishedOn) {
}
