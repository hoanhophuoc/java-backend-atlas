package bible.apidesign;

import java.util.List;

public record BookPageResponse(List<BookResponse> items, String nextCursor) {
}
