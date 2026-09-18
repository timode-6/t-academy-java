package academy.fiveletters.game;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Random;
import java.util.Set;

public final class Dictionary {

    public static final int WORD_LENGTH = 5;

    private final List<String> words;
    private final Set<String> lookup;

    public Dictionary(Collection<String> words) {
        Objects.requireNonNull(words, "words");
        if (words.isEmpty()) {
            throw new IllegalArgumentException("Словарь пуст, ничего не угадать :(");
        }
        List<String> ordered = new ArrayList<>(words.size());
        for (String word : words) {
            ordered.add(validated(word));
        }
        this.words = List.copyOf(ordered);
        this.lookup = Set.copyOf(ordered);
    }

    private static String validated(String word) {
        Objects.requireNonNull(word, "word");
        if (word.length() != WORD_LENGTH) {
            throw new IllegalArgumentException(
                    "Слово \"" + word + "\": " + word.length() + " вместо символов" + WORD_LENGTH);
        }
        for (int i = 0; i < word.length(); i++) {
            if (!Character.isLetter(word.charAt(i))) {
                throw new IllegalArgumentException("Слово \"" + word + "\" содержит небуквенный литерал!");
            }
        }
        return word;
    }

    public int size() {
        return words.size();
    }

    public boolean contains(String word) {
        return lookup.contains(word);
    }

    public List<String> words() {
        return words;
    }

    public String pick(Random random) {
        Objects.requireNonNull(random, "random");
        return words.get(random.nextInt(words.size()));
    }
}
