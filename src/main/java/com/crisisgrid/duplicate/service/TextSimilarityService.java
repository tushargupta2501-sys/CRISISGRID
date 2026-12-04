
package com.crisisgrid.duplicate.service;

import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class TextSimilarityService {

    public double calculateSimilarity(String first, String second) {

        if (first == null || second == null
                || first.isBlank() || second.isBlank()) {
            return 0.0;
        }

        Set<String> firstWords = extractWords(first);
        Set<String> secondWords = extractWords(second);

        if (firstWords.isEmpty() || secondWords.isEmpty()) {
            return 0.0;
        }

        Set<String> intersection = firstWords.stream()
                .filter(secondWords::contains)
                .collect(Collectors.toSet());

        Set<String> union = firstWords.stream()
                .collect(Collectors.toSet());

        union.addAll(secondWords);

        return (double) intersection.size() / union.size();
    }

    private Set<String> extractWords(String description) {

        return Arrays.stream(
                        description.toLowerCase(Locale.ROOT)
                                .replaceAll("[^a-z0-9\\s]", " ")
                                .split("\\s+")
                )
                .filter(word -> !word.isBlank())
                .collect(Collectors.toSet());
    }
}
