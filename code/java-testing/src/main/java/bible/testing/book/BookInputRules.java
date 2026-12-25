package bible.testing.book;

public final class BookInputRules {

    private BookInputRules() {
    }

    public static String normalizeTitle(String title) {
        return title == null ? "" : title.trim();
    }

    public static String normalizeAuthor(String author) {
        return author == null ? "" : author.trim();
    }

    public static boolean isValidPages(int pages) {
        return pages >= 1 && pages <= 5000;
    }
}
