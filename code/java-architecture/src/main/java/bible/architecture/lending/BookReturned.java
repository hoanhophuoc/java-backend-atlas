package bible.architecture.lending;

import java.time.LocalDate;

public record BookReturned(BookId bookId, MemberId memberId, LocalDate returnedOn) {
}
