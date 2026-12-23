package bible.java25;

// JEP 511: one import replaces many package on-demand imports.
import module java.base;

/** Demonstrates module import declarations. */
public final class ModuleImportDemo {

    private ModuleImportDemo() {
    }

    public static List<String> sortedNames(String... names) {
        var copy = new ArrayList<>(Arrays.asList(names));
        copy.sort(Comparator.naturalOrder());
        return List.copyOf(copy);
    }
}
