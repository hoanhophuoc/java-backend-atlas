package atlas.architecture.lending;

import java.time.LocalDate;

public record BookBorrowed(BookId bookId, MemberId memberId, LocalDate borrowedOn, LocalDate dueOn) {
}
