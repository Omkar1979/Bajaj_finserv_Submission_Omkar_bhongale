package com.bajaj_submission.Bajaj_Finserv_Submission.service.impl;

import com.bajaj_submission.Bajaj_Finserv_Submission.dto.BfhlRequest;
import com.bajaj_submission.Bajaj_Finserv_Submission.dto.BfhlResponse;
import com.bajaj_submission.Bajaj_Finserv_Submission.dto.SummaryDto;
import com.bajaj_submission.Bajaj_Finserv_Submission.service.BfhlService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Slf4j
@Service
public class BfhlServiceImpl implements BfhlService {

    private static final Pattern LETTER_PATTERN = Pattern.compile("[a-zA-Z]+");
    private static final Pattern SPECIAL_PATTERN = Pattern.compile("[^a-zA-Z0-9]+");
    private static final Set<Character> VOWELS = Set.of('a', 'e', 'i', 'o', 'u');

    @Override
    public BfhlResponse process(BfhlRequest request, String requestId) {
        long startTime = System.currentTimeMillis();
        log.info("Starting BFHL processing for requestId={}", requestId);

        List<String> rawData = request.getData() != null ? request.getData() : List.of();
        int totalElementsReceived = rawData.size();

        List<String> validElements = rawData.stream()
                .filter(this::isValidElement)
                .collect(Collectors.toList());

        int invalidElementsIgnored = totalElementsReceived - validElements.size();
        boolean containsDuplicates = validElements.size() != new HashSet<>(validElements).size();
        int validElementsProcessed = validElements.size();

        LinkedHashSet<String> uniqueElements = new LinkedHashSet<>(validElements);

        List<BigDecimal> allNumbers = new ArrayList<>();
        List<String> alphabets = new ArrayList<>();
        List<String> specialCharacters = new ArrayList<>();

        for (String element : uniqueElements) {
            processElement(element, allNumbers, alphabets, specialCharacters);
        }

        List<BigDecimal> oddNumbers = allNumbers.stream()
                .filter(this::isWholeNumber)
                .filter(this::isOdd)
                .sorted()
                .collect(Collectors.toList());

        List<BigDecimal> evenNumbers = allNumbers.stream()
                .filter(this::isWholeNumber)
                .filter(this::isEven)
                .sorted()
                .collect(Collectors.toList());

        List<BigDecimal> sortedNumbers = allNumbers.stream()
                .sorted()
                .collect(Collectors.toList());

        BigDecimal sum = allNumbers.stream()
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal largestNumber = sortedNumbers.isEmpty() ? null : sortedNumbers.get(sortedNumbers.size() - 1);
        BigDecimal smallestNumber = sortedNumbers.isEmpty() ? null : sortedNumbers.get(0);

        Map<String, Integer> alphabetFrequency = buildAlphabetFrequency(alphabets);
        int vowelCount = countVowels(alphabets);
        int consonantCount = countConsonants(alphabets);
        String longestAlphabeticValue = findLongestAlphabeticValue(alphabets);
        String shortestAlphabeticValue = findShortestAlphabeticValue(alphabets);

        long processingTimeMs = System.currentTimeMillis() - startTime;
        log.info("Completed BFHL processing for requestId={} in {}ms", requestId, processingTimeMs);

        return BfhlResponse.builder()
                .success(true)
                .requestId(requestId)
                .oddNumbers(toPlainStringList(oddNumbers))
                .evenNumbers(toPlainStringList(evenNumbers))
                .alphabets(alphabets)
                .specialCharacters(specialCharacters)
                .sum(formatNumber(sum))
                .largestNumber(largestNumber != null ? formatNumber(largestNumber) : null)
                .smallestNumber(smallestNumber != null ? formatNumber(smallestNumber) : null)
                .alphabetCount(alphabets.size())
                .numberCount(allNumbers.size())
                .specialCharacterCount(specialCharacters.size())
                .containsDuplicates(containsDuplicates)
                .processingTimeMs(processingTimeMs)
                .uniqueElementCount(uniqueElements.size())
                .sortedNumbers(toPlainStringList(sortedNumbers))
                .vowelCount(vowelCount)
                .consonantCount(consonantCount > 0 ? consonantCount : null)
                .longestAlphabeticValue(longestAlphabeticValue)
                .shortestAlphabeticValue(shortestAlphabeticValue)
                .alphabetFrequency(alphabetFrequency.isEmpty() ? null : alphabetFrequency)
                .summary(SummaryDto.builder()
                        .totalElementsReceived(totalElementsReceived)
                        .validElementsProcessed(validElementsProcessed)
                        .invalidElementsIgnored(invalidElementsIgnored)
                        .build())
                .build();
    }

    private boolean isValidElement(String element) {
        return element != null && !element.isBlank();
    }

    private void processElement(String element, List<BigDecimal> numbers,
                                List<String> alphabets, List<String> specialCharacters) {
        if (isPureNumeric(element)) {
            numbers.add(new BigDecimal(element));
        } else if (isPureAlphabetic(element)) {
            alphabets.add(element.toUpperCase());
        } else if (isPureSpecial(element)) {
            specialCharacters.add(element);
        } else {
            extractFromMixedElement(element, alphabets, specialCharacters);
        }
    }

    private boolean isPureNumeric(String value) {
        return value.matches("-?\\d+(?:\\.\\d+)?");
    }

    private boolean isPureAlphabetic(String value) {
        return value.matches("[a-zA-Z]+");
    }

    private boolean isPureSpecial(String value) {
        for (char character : value.toCharArray()) {
            if (Character.isLetter(character) || Character.isDigit(character)) {
                return false;
            }
        }
        return true;
    }

    private void extractFromMixedElement(String element, List<String> alphabets,
                                         List<String> specialCharacters) {
        Matcher letterMatcher = LETTER_PATTERN.matcher(element);
        while (letterMatcher.find()) {
            String letterRun = letterMatcher.group();
            for (char character : letterRun.toCharArray()) {
                alphabets.add(String.valueOf(Character.toUpperCase(character)));
            }
        }

        Matcher specialMatcher = SPECIAL_PATTERN.matcher(element);
        while (specialMatcher.find()) {
            specialCharacters.add(specialMatcher.group());
        }
    }

    private boolean isWholeNumber(BigDecimal value) {
        return value.stripTrailingZeros().scale() <= 0;
    }

    private boolean isOdd(BigDecimal value) {
        return value.toBigInteger().mod(BigInteger.TWO).equals(BigInteger.ONE);
    }

    private boolean isEven(BigDecimal value) {
        return value.toBigInteger().mod(BigInteger.TWO).equals(BigInteger.ZERO);
    }

    private List<String> toPlainStringList(List<BigDecimal> values) {
        return values.stream()
                .map(this::formatNumber)
                .collect(Collectors.toList());
    }

    private String formatNumber(BigDecimal value) {
        return value.stripTrailingZeros().toPlainString();
    }

    private Map<String, Integer> buildAlphabetFrequency(List<String> alphabets) {
        Map<String, Integer> frequency = new LinkedHashMap<>();
        for (String alphabet : alphabets) {
            for (char character : alphabet.toCharArray()) {
                if (Character.isLetter(character)) {
                    String key = String.valueOf(Character.toUpperCase(character));
                    frequency.merge(key, 1, Integer::sum);
                }
            }
        }
        return frequency;
    }

    private int countVowels(List<String> alphabets) {
        int count = 0;
        for (String alphabet : alphabets) {
            for (char character : alphabet.toCharArray()) {
                if (Character.isLetter(character) && VOWELS.contains(Character.toLowerCase(character))) {
                    count++;
                }
            }
        }
        return count;
    }

    private int countConsonants(List<String> alphabets) {
        int count = 0;
        for (String alphabet : alphabets) {
            for (char character : alphabet.toCharArray()) {
                if (Character.isLetter(character) && !VOWELS.contains(Character.toLowerCase(character))) {
                    count++;
                }
            }
        }
        return count;
    }

    private String findLongestAlphabeticValue(List<String> alphabets) {
        return alphabets.stream()
                .max(Comparator.comparingInt(String::length).thenComparing(Comparator.naturalOrder()))
                .orElse(null);
    }

    private String findShortestAlphabeticValue(List<String> alphabets) {
        return alphabets.stream()
                .min(Comparator.comparingInt(String::length).thenComparing(Comparator.naturalOrder()))
                .orElse(null);
    }
}
